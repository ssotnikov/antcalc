package local.antenna.calculator.update

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class DownloadStatus { IDLE, RUNNING, READY, INSTALLING, INTERRUPTED, FAILED }

internal data class RuStoreUpdate(
    val status: DownloadStatus,
    val requestDownload: (suspend () -> Boolean)? = null,
)

internal interface RuStoreUpdates {
    suspend fun check(): RuStoreUpdate
    suspend fun install()
    fun observe(onStatus: (DownloadStatus) -> Unit): () -> Unit
}

internal data class RuStoreUpdateHistory(
    val checkedAt: Long? = null,
    val declinedAt: Long? = null,
    val active: Boolean = false,
)

internal class RuStoreUpdateController(
    private val scope: CoroutineScope,
    private val updates: RuStoreUpdates,
    private val now: () -> Long,
    private val history: () -> RuStoreUpdateHistory,
    private val save: (RuStoreUpdateHistory) -> Unit,
) {
    enum class State { IDLE, OFFER, ASKING, DOWNLOADING, READY, INSTALLING }

    private val current = MutableStateFlow(State.IDLE)
    val state = current.asStateFlow()
    private val failures = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val failure = failures.asSharedFlow()

    private var requestDownload: (suspend () -> Boolean)? = null
    private var stopObserving: (() -> Unit)? = null
    private var observation = 0
    private var operation: Job? = null
    private var postponed = false
    private var returningFromInstaller = false

    fun foreground() {
        returningFromInstaller = false
        if (operation?.isActive == true || current.value == State.OFFER) return
        val saved = history()
        if (!saved.active && (recent(saved.checkedAt) || recent(saved.declinedAt))) return
        if (!saved.active) save(saved.copy(checkedAt = now()))
        operation = scope.launch { reconcile(saved.active) }
    }

    fun background(changingConfiguration: Boolean) {
        if (!changingConfiguration && !returningFromInstaller &&
            current.value != State.INSTALLING && current.value != State.ASKING
        ) {
            postponed = false
        }
    }

    fun offerDownload() {
        if (current.value != State.OFFER || operation?.isActive == true) return
        val request = requestDownload ?: return
        requestDownload = null
        current.value = State.ASKING
        val saved = history()
        save(saved.copy(active = true))
        operation = scope.launch {
            sdkCall(reportFailure = true) {
                observe()
                if (current.value != State.ASKING) return@sdkCall
                if (!request()) {
                    save(history().copy(declinedAt = now()))
                    finish()
                } else if (current.value == State.ASKING) {
                    current.value = State.DOWNLOADING
                }
            }
        }
    }

    fun postpone() {
        postponed = true
        current.value = State.IDLE
    }

    fun install(prepare: suspend () -> Boolean, stillEligible: () -> Boolean) {
        if (current.value != State.READY || operation?.isActive == true) return
        current.value = State.INSTALLING
        operation = scope.launch {
            if (!sdkCall(reportFailure = true, preserveAttempt = true) {
                    check(prepare()) { "Calculator data could not be saved" }
                }) {
                postponed = true
                return@launch
            }
            if (!stillEligible()) {
                current.value = State.READY
                return@launch
            }
            postponed = true
            returningFromInstaller = true
            // Canceling the system confirmation can leave the downloaded APK ready in RuStore.
            if (sdkCall(reportFailure = true, preserveAttempt = true) { updates.install() }) {
                reconcile(recovering = true)
            } else if (stillEligible()) {
                returningFromInstaller = false
            }
        }
    }

    fun close() {
        operation?.cancel()
        stopListening()
    }

    private suspend fun reconcile(recovering: Boolean) {
        sdkCall(reportFailure = false, preserveAttempt = recovering) {
            val update = updates.check()
            when (update.status) {
                DownloadStatus.READY -> ready()
                DownloadStatus.RUNNING, DownloadStatus.INSTALLING -> {
                    save(history().copy(active = true))
                    current.value = State.DOWNLOADING
                    observe()
                }
                DownloadStatus.IDLE, DownloadStatus.INTERRUPTED, DownloadStatus.FAILED -> {
                    finish()
                    if (!recovering && update.requestDownload != null) {
                        requestDownload = update.requestDownload
                        current.value = State.OFFER
                    }
                }
            }
        }
    }

    private fun observe() {
        if (stopObserving != null) return
        val subscription = ++observation
        val stop = updates.observe { status ->
            scope.launch {
                if (subscription != observation) return@launch
                when (status) {
                    DownloadStatus.READY -> ready()
                    DownloadStatus.RUNNING, DownloadStatus.INSTALLING -> {
                        if (current.value != State.ASKING) current.value = State.DOWNLOADING
                    }
                    DownloadStatus.FAILED -> {
                        finish()
                        failures.tryEmit(Unit)
                    }
                    DownloadStatus.INTERRUPTED -> finish()
                    DownloadStatus.IDLE -> if (current.value == State.DOWNLOADING) finish()
                }
            }
        }
        if (subscription == observation) stopObserving = stop else stop()
    }

    private fun ready() {
        save(history().copy(active = true))
        current.value = if (postponed) State.IDLE else State.READY
        stopListening()
    }

    private fun finish(preserveAttempt: Boolean = false) {
        if (!preserveAttempt) save(history().copy(active = false))
        requestDownload = null
        current.value = State.IDLE
        stopListening()
    }

    private fun stopListening() {
        observation++
        val stop = stopObserving
        stopObserving = null
        stop?.invoke()
    }

    private suspend fun sdkCall(
        reportFailure: Boolean,
        preserveAttempt: Boolean = false,
        action: suspend () -> Unit,
    ): Boolean = try {
        action()
        true
    } catch (failure: CancellationException) {
        throw failure
    } catch (_: Exception) {
        finish(preserveAttempt)
        if (reportFailure) failures.tryEmit(Unit)
        false
    }

    private fun recent(time: Long?): Boolean =
        time != null && now() - time in 0 until CHECK_INTERVAL

    private companion object {
        const val CHECK_INTERVAL = 24 * 60 * 60 * 1000L
    }
}
