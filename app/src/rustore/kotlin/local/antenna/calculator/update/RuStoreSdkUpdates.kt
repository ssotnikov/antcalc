package local.antenna.calculator.update

import android.app.Activity
import ru.rustore.sdk.appupdate.errors.RuStoreInstallException
import ru.vk.store.sdk.lib.errors.InstallErrorCode
import android.content.Context
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import local.antenna.calculator.BuildConfig
import ru.rustore.sdk.appupdate.listener.InstallStateUpdateListener
import ru.rustore.sdk.appupdate.manager.factory.RuStoreAppUpdateManagerFactory
import ru.rustore.sdk.appupdate.model.AppUpdateOptions
import ru.rustore.sdk.appupdate.model.AppUpdateType
import ru.rustore.sdk.appupdate.model.InstallStatus
import ru.rustore.sdk.appupdate.model.UpdateAvailability
import ru.rustore.sdk.core.tasks.Task

internal class RuStoreSdkUpdates(context: Context) : RuStoreUpdates {
    private val packageName = context.packageName
    private val manager by lazy { RuStoreAppUpdateManagerFactory.create(context.applicationContext) }
    private val flexible = AppUpdateOptions.Builder().appUpdateType(AppUpdateType.FLEXIBLE).build()

    override suspend fun check(): RuStoreUpdate {
        val info = withTimeoutOrNull(15_000) { manager.getAppUpdateInfo().awaitResult() }
            ?: error("RuStore update check timed out")
        check(info.packageName == packageName)
        if (info.updateAvailability == UpdateAvailability.UPDATE_NOT_AVAILABLE &&
            info.installStatus !in setOf(InstallStatus.DOWNLOADED, InstallStatus.DOWNLOADING,
                InstallStatus.PENDING, InstallStatus.INSTALLING)) return RuStoreUpdate(DownloadStatus.IDLE)
        if (info.availableVersionCode <= BuildConfig.VERSION_CODE) {
            check(info.updateAvailability != UpdateAvailability.UNKNOWN)
            return RuStoreUpdate(DownloadStatus.IDLE)
        }
        val status = downloadStatus(info.installStatus)
        if (status in setOf(DownloadStatus.READY, DownloadStatus.RUNNING, DownloadStatus.INSTALLING)) {
            return RuStoreUpdate(status, info.availableVersionCode)
        }
        return when (info.updateAvailability) {
            UpdateAvailability.UPDATE_AVAILABLE -> RuStoreUpdate(status, info.availableVersionCode) {
                when (manager.startUpdateFlow(info, flexible).awaitResult()) {
                    Activity.RESULT_OK -> true
                    Activity.RESULT_CANCELED -> false
                    else -> error("RuStore did not start the download")
                }
            }
            UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> RuStoreUpdate(DownloadStatus.RUNNING, info.availableVersionCode)
            UpdateAvailability.UNKNOWN -> error("RuStore update status unavailable")
            else -> RuStoreUpdate(status, info.availableVersionCode)
        }
    }

    override suspend fun install() {
        manager.completeUpdate(flexible).awaitResult()
    }

    override fun observe(onStatus: (DownloadStatus, Int?) -> Unit): () -> Unit {
        val listener = InstallStateUpdateListener { state ->
            if (state.packageName == packageName) {
                val percent = state.totalBytesToDownload.takeIf { it > 0 }?.let {
                    (100.0 * state.bytesDownloaded / it).toInt().coerceIn(0, 100)
                }
                onStatus(downloadStatus(state.installStatus), percent)
            }
        }
        manager.registerListener(listener)
        return { runCatching { manager.unregisterListener(listener) } }
    }

    private fun downloadStatus(status: Int): DownloadStatus = when (status) {
        InstallStatus.PENDING, InstallStatus.DOWNLOADING -> DownloadStatus.RUNNING
        InstallStatus.DOWNLOADED -> DownloadStatus.READY
        InstallStatus.INSTALLING -> DownloadStatus.INSTALLING
        InstallStatus.FAILED -> DownloadStatus.FAILED
        InstallStatus.DOWNLOAD_INTERRUPTED -> DownloadStatus.INTERRUPTED
        else -> DownloadStatus.IDLE
    }

    private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { continuation.resume(it) }
        addOnFailureListener {
            val aborted = it is RuStoreInstallException && it.code == InstallErrorCode.ERROR_ABORTED
            continuation.resumeWithException(if (aborted) UpdateAborted() else it)
        }
        continuation.invokeOnCancellation { cancel() }
    }
}
