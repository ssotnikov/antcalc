package local.antenna.calculator.update

import android.app.Activity
import android.content.Context
import android.util.Log
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicReference
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import local.antenna.calculator.BuildConfig
import ru.rustore.sdk.appupdate.errors.RuStoreInstallException
import ru.rustore.sdk.appupdate.listener.InstallStateUpdateListener
import ru.rustore.sdk.appupdate.manager.factory.RuStoreAppUpdateManagerFactory
import ru.rustore.sdk.appupdate.model.AppUpdateOptions
import ru.rustore.sdk.appupdate.model.AppUpdateType
import ru.rustore.sdk.appupdate.model.InstallStatus
import ru.rustore.sdk.appupdate.model.UpdateAvailability
import ru.rustore.sdk.core.tasks.Task
import ru.vk.store.sdk.lib.errors.InstallErrorCode

internal const val RUSTORE_UPDATE_LOG_TAG = "AntCalcRuStore"

internal class RuStoreSdkUpdates(context: Context) : RuStoreUpdates {
    private val packageName = context.packageName
    private val manager by lazy { RuStoreAppUpdateManagerFactory.create(context.applicationContext) }
    private val flexible = AppUpdateOptions.Builder().appUpdateType(AppUpdateType.FLEXIBLE).build()

    override suspend fun check(): RuStoreUpdate = sdkCall("check") {
        val info = withTimeoutOrNull(15_000) { manager.getAppUpdateInfo().awaitResult() }
            ?: throw TimeoutException("RuStore update check timed out")
        check(info.packageName == packageName)
        if (info.updateAvailability == UpdateAvailability.UPDATE_NOT_AVAILABLE &&
            info.installStatus !in setOf(InstallStatus.DOWNLOADED, InstallStatus.DOWNLOADING,
                InstallStatus.PENDING, InstallStatus.INSTALLING)) return@sdkCall RuStoreUpdate(DownloadStatus.IDLE)
        if (info.availableVersionCode <= BuildConfig.VERSION_CODE) {
            check(info.updateAvailability != UpdateAvailability.UNKNOWN)
            return@sdkCall RuStoreUpdate(DownloadStatus.IDLE)
        }
        val status = downloadStatus(info.installStatus)
        if (status in setOf(DownloadStatus.READY, DownloadStatus.RUNNING, DownloadStatus.INSTALLING)) {
            return@sdkCall RuStoreUpdate(status, info.availableVersionCode)
        }
        when (info.updateAvailability) {
            UpdateAvailability.UPDATE_AVAILABLE -> RuStoreUpdate(status, info.availableVersionCode) {
                sdkCall("start") {
                    when (manager.startUpdateFlow(info, flexible).awaitResult(cancelTask = false)) {
                        Activity.RESULT_OK -> true
                        Activity.RESULT_CANCELED -> false
                        else -> error("RuStore did not start the download")
                    }
                }
            }
            UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> RuStoreUpdate(DownloadStatus.RUNNING, info.availableVersionCode)
            UpdateAvailability.UNKNOWN -> error("RuStore update status unavailable")
            else -> RuStoreUpdate(status, info.availableVersionCode)
        }
    }

    override suspend fun install() = sdkCall("complete") {
        // The installer can outlive our wait for its result.
        manager.completeUpdate(flexible).awaitResult(cancelTask = false)
    }

    override fun observe(onStatus: (DownloadStatus, Int?) -> Unit): () -> Unit {
        val listener = InstallStateUpdateListener { state ->
            if (state.packageName == packageName) {
                val percent = state.totalBytesToDownload.takeIf { it > 0 }?.let {
                    (100.0 * state.bytesDownloaded / it).toInt().coerceIn(0, 100)
                }
                val status = downloadStatus(state.installStatus)
                if (status == DownloadStatus.FAILED || status == DownloadStatus.INTERRUPTED) {
                    Log.w(RUSTORE_UPDATE_LOG_TAG, "status=$status code=${state.installErrorCode}")
                }
                onStatus(status, percent)
            }
        }
        sdkCall("register") { manager.registerListener(listener) }
        return { runCatching { sdkCall("unregister") { manager.unregisterListener(listener) } } }
    }

    private fun downloadStatus(status: Int): DownloadStatus = when (status) {
        InstallStatus.PENDING, InstallStatus.DOWNLOADING -> DownloadStatus.RUNNING
        InstallStatus.DOWNLOADED -> DownloadStatus.READY
        InstallStatus.INSTALLING -> DownloadStatus.INSTALLING
        InstallStatus.FAILED -> DownloadStatus.FAILED
        InstallStatus.DOWNLOAD_INTERRUPTED -> DownloadStatus.INTERRUPTED
        else -> DownloadStatus.IDLE
    }

    private inline fun <T> sdkCall(stage: String, block: () -> T): T = try {
        block()
    } catch (failure: Exception) {
        if (failure is CancellationException && failure !is TimeoutCancellationException) throw failure
        val code = (failure as? RuStoreInstallException)?.code
        if (code == InstallErrorCode.ERROR_ABORTED) throw UpdateAborted()
        // SDK exception messages may contain external data. Only record the stage, type and code.
        val detail = code?.let { " code=$it" }.orEmpty()
        Log.w(RUSTORE_UPDATE_LOG_TAG, "stage=$stage type=${failure.javaClass.simpleName}$detail")
        throw failure
    }

    private suspend fun <T> Task<T>.awaitResult(cancelTask: Boolean = true): T =
        suspendCancellableCoroutine { continuation ->
            // Only the first callback or cancellation owns the continuation.
            val pending = AtomicReference<CancellableContinuation<T>?>(continuation)
            addOnSuccessListener { pending.getAndSet(null)?.resume(it) }
            addOnFailureListener { pending.getAndSet(null)?.resumeWithException(it) }
            continuation.invokeOnCancellation {
                if (pending.getAndSet(null) != null && cancelTask) runCatching { sdkCall("cancel") { cancel() } }
            }
        }
}
