package local.antenna.calculator.update

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

internal enum class DownloadStatus { IDLE, RUNNING, READY, INSTALLING, INTERRUPTED, FAILED }

internal data class RuStoreUpdate(
    val status: DownloadStatus,
    val version: Long = 0,
    val requestDownload: (suspend () -> Boolean)? = null,
)

internal interface RuStoreUpdates {
    suspend fun check(): RuStoreUpdate
    suspend fun install()
    fun observe(onStatus: (DownloadStatus, Int?) -> Unit): () -> Unit
}

internal data class RuStoreUpdateHistory(
    val declinedAt: Long? = null,
    val version: Long = 0,
    val active: Boolean = false,
    val installPending: Boolean = false,
)

internal class RuStoreUpdateController(
    private val scope: CoroutineScope,
    private val updates: RuStoreUpdates,
    private val now: () -> Long,
    private val history: () -> RuStoreUpdateHistory,
    private val save: (RuStoreUpdateHistory) -> Unit,
) {
    enum class State { IDLE, CHECKING, OFFER, ASKING, DOWNLOADING, READY,
        PREPARING, WAITING, INSTALLING, RECHECKING, RECOVERY,
        CURRENT, OFFLINE, FAILED, SAVE_FAILED, BLOCKED }

    private val current = MutableStateFlow(State.IDLE)
    val state = current.asStateFlow()
    private val percent = MutableStateFlow<Int?>(null)
    val progress = percent.asStateFlow()
    private var operation: Job? = null
    private var retry: Job? = null
    private var installWatch: Job? = null
    private var checked = false
    private var resumed = false
    private var online = true
    private var stop: (() -> Unit)? = null
    private var generation = 0
    private var version = 0L
    private var hidden = false

    private val trackingInstall: Boolean
        get() = current.value == State.WAITING || current.value == State.INSTALLING ||
            current.value == State.RECHECKING || current.value == State.RECOVERY

    // Main.immediate can run an SDK listener synchronously. Publish the job before calling the SDK.
    private fun startOperation(block: suspend () -> Unit) {
        val job = scope.launch(start = CoroutineStart.LAZY) { block() }
        operation = job
        job.start()
    }

    fun foreground(connected: Boolean = true) {
        resumed = true
        online = connected
        // After process death the flag requests reconciliation, never permission to install.
        if (!checked && current.value == State.IDLE && history().installPending) {
            version = history().version
            current.value = State.WAITING
        }
        if (trackingInstall) {
            recheckInstall()
            return
        }
        if (operation?.isActive == true && history().active) {
            // RuStore can cover the activity before the consent task returns.
            if (current.value == State.ASKING || current.value == State.DOWNLOADING) {
                runCatching { listen() }
            }
        }
        if (!connected || operation?.isActive == true || retry?.isActive == true) return
        val saved = history()
        val expired = current.value == State.IDLE && saved.declinedAt != null && !deferred()
        if (!checked || saved.active || expired || current.value == State.OFFLINE) {
            refresh(manual = current.value == State.OFFLINE)
        }
    }

    fun background() {
        resumed = false
        retry?.cancel()
        stopListening()
    }

    fun networkChanged(connected: Boolean) {
        if (online == connected) return
        online = connected
        if (!connected) {
            retry?.cancel()
            checked = false
            if (trackingInstall) recheckInstall()
        } else if (resumed) {
            if (current.value == State.OFFLINE) manual() else foreground()
        }
    }

    fun manual() {
        if (trackingInstall) {
            recheckInstall(manual = true)
            return
        }
        if (operation?.isActive == true) {
            // Join the automatic check so that a manual request always gets visible feedback.
            if (current.value == State.IDLE) current.value = State.CHECKING
            return
        }
        retry?.cancel()
        if (!online) {
            current.value = State.OFFLINE
            return
        }
        current.value = State.CHECKING
        refresh(manual = true)
    }

    fun postpone() {
        if (current.value == State.DOWNLOADING) {
            hidden = true
        } else if (current.value in setOf(State.OFFER, State.READY, State.SAVE_FAILED, State.BLOCKED)) {
            save(history().copy(declinedAt = now(), version = version))
        }
        current.value = State.IDLE
    }

    private fun deferred(): Boolean {
        val saved = history()
        return saved.version == version && saved.declinedAt?.let { now() - it in 0 until DAY } == true
    }

    private fun refresh(manual: Boolean = false, retryAllowed: Boolean = true) {
        startOperation {
            try {
                val info = updates.check()
                currentCoroutineContext().ensureActive()
                checked = true
                applyInfo(info, manual || current.value == State.CHECKING)
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                if (manual || current.value == State.CHECKING) {
                    current.value = State.FAILED
                } else if (retryAllowed && resumed && online) {
                    retry = scope.launch {
                        delay(60_000)
                        if (resumed && online && operation?.isActive != true) refresh(retryAllowed = false)
                    }
                }
            }
        }
    }

    private fun applyInfo(info: RuStoreUpdate, manual: Boolean) {
        version = info.version
        val saved = history()
        if (saved.version != version) {
            hidden = false
            save(RuStoreUpdateHistory(version = version))
        }
        when (info.status) {
            DownloadStatus.RUNNING, DownloadStatus.INSTALLING -> {
                if (manual) hidden = false
                if (info.status == DownloadStatus.RUNNING && saved.version == version && saved.installPending) {
                    // The SDK can report generic "in progress" after the APK was already downloaded.
                    current.value = State.RECOVERY
                } else running(info.status)
                listen()
            }
            DownloadStatus.READY -> ready(manual)
            else -> {
                stopListening()
                save(history().copy(active = false, installPending = false))
                current.value = when {
                    !manual && deferred() -> State.IDLE
                    info.requestDownload != null -> State.OFFER
                    info.status in setOf(DownloadStatus.FAILED, DownloadStatus.INTERRUPTED) ->
                        if (manual) State.FAILED else State.IDLE
                    manual -> State.CURRENT
                    else -> State.IDLE
                }
            }
        }
    }

    fun offerDownload(stillEligible: () -> Boolean = { true }) {
        if (current.value != State.OFFER) return
        act(State.ASKING, stillEligible) { info ->
            if (info.status == DownloadStatus.READY || info.requestDownload == null) {
                applyInfo(info, true)
                return@act
            }
            hidden = false
            percent.value = null
            save(RuStoreUpdateHistory(version = version, active = true))
            listen()
            if (current.value != State.ASKING) return@act
            val approved = withTimeoutOrNull(STORE_RESPONSE_TIMEOUT) { info.requestDownload() }
            currentCoroutineContext().ensureActive()
            if (approved == null) {
                if (online && resumed) applyInfo(updates.check(), true)
                else current.value = if (online) State.IDLE else State.OFFLINE
            } else if (!approved) {
                stopListening()
                declineDownload()
            } else if (current.value == State.ASKING) {
                running(DownloadStatus.RUNNING)
                listen()
            }
        }
    }

    fun install(prepare: suspend () -> Boolean, stillEligible: () -> Boolean) {
        if (current.value !in setOf(State.READY, State.SAVE_FAILED, State.BLOCKED)) return
        act(State.PREPARING, stillEligible) { info ->
            if (info.status != DownloadStatus.READY) {
                applyInfo(info, true)
            } else if (!prepare()) {
                current.value = State.SAVE_FAILED
            } else if (!resumed || !stillEligible()) {
                current.value = State.BLOCKED
            } else {
                // Choosing Install overrides an earlier Later for this version, including after process death.
                save(RuStoreUpdateHistory(version = version, active = true, installPending = true))
                current.value = State.WAITING
                listen()
                currentCoroutineContext().ensureActive()
                val timedOut = try {
                    withTimeoutOrNull(STORE_RESPONSE_TIMEOUT) { updates.install() } == null
                } catch (_: UpdateAborted) {
                    false
                }
                // A returned activity may mean cancellation. Only fresh store data can settle this.
                currentCoroutineContext().ensureActive()
                if (timedOut) current.value = State.RECOVERY
                if (resumed && online) reconcileInstall()
                else if (!online) current.value = State.RECOVERY
            }
        }
    }

    private fun act(busy: State, eligible: () -> Boolean, action: suspend (RuStoreUpdate) -> Unit) {
        if (operation?.isActive == true) return
        retry?.cancel()
        if (!online && busy == State.ASKING) {
            current.value = State.OFFLINE
            return
        }
        current.value = busy
        startOperation {
            try {
                val info = updates.check()
                when {
                    info.version != version -> applyInfo(info, true)
                    !resumed || !eligible() -> current.value = if (busy == State.ASKING) State.OFFER else State.BLOCKED
                    else -> action(info)
                }
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: UpdateAborted) {
                stopListening()
                if (busy == State.ASKING) declineDownload() else current.value = State.RECOVERY
            } catch (_: Exception) {
                stopListening()
                current.value = if (trackingInstall) State.RECOVERY else State.FAILED
            }
        }
    }

    private fun declineDownload() {
        save(RuStoreUpdateHistory(declinedAt = now(), version = version))
        current.value = State.IDLE
    }

    // Supersede the old wait, never the Android installer. A status check cannot start a second install.
    private fun recheckInstall(manual: Boolean = false) {
        operation?.cancel()
        if (!online) {
            stopListening()
            current.value = if (manual) State.OFFLINE else State.RECOVERY
            return
        }
        startOperation { reconcileInstall(manual) }
    }

    private suspend fun reconcileInstall(manual: Boolean = false) {
        val delayed = current.value == State.RECOVERY
        if (manual) current.value = State.RECHECKING
        try {
            val info = updates.check()
            currentCoroutineContext().ensureActive()
            checked = true
            if (delayed && info.status == DownloadStatus.INSTALLING) current.value = State.RECOVERY
            applyInfo(info, manual)
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (_: Exception) {
            current.value = State.RECOVERY
        }
    }

    private fun watchInstallation() {
        if (!resumed || !online || installWatch?.isActive == true) return
        installWatch = scope.launch {
            repeat(INSTALL_CHECKS) {
                delay(INSTALL_CHECK_INTERVAL)
                if (!resumed || !online || current.value != State.INSTALLING) return@launch
                if (operation?.isActive != true) startOperation { reconcileInstall() }
            }
            if (current.value == State.INSTALLING) current.value = State.RECOVERY
        }
    }

    private fun listen() {
        if (stop != null || !resumed) return
        val ticket = ++generation
        val remove = updates.observe { status, progress ->
            scope.launch {
                if (generation != ticket) return@launch
                // A definitive event supersedes any pending callback or older status snapshot.
                if (trackingInstall) {
                    if (status == DownloadStatus.RUNNING || status == DownloadStatus.IDLE) return@launch
                    // Registering a listener can replay the previous download before completeUpdate.
                    if (current.value == State.WAITING && status == DownloadStatus.READY) return@launch
                    operation?.cancel()
                } else if ((current.value == State.ASKING && status != DownloadStatus.IDLE) ||
                    current.value == State.CHECKING) {
                    operation?.cancel()
                }
                when (status) {
                    DownloadStatus.READY -> ready(false)
                    DownloadStatus.RUNNING, DownloadStatus.INSTALLING -> {
                        percent.value = progress
                        running(status)
                    }
                    else -> if (current.value != State.ASKING || status != DownloadStatus.IDLE) {
                        stopListening()
                        save(history().copy(active = false, installPending = false))
                        if (status == DownloadStatus.FAILED) current.value = State.FAILED else postpone()
                    }
                }
            }
        }
        if (generation == ticket) stop = remove else remove()
    }

    private fun running(status: DownloadStatus) {
        val saved = history()
        val installing = status == DownloadStatus.INSTALLING
        if (!saved.active || saved.installPending != installing) {
            save(RuStoreUpdateHistory(version = version, active = true, installPending = installing))
        }
        current.value = when {
            status == DownloadStatus.INSTALLING && current.value == State.RECOVERY -> State.RECOVERY
            status == DownloadStatus.INSTALLING -> State.INSTALLING
            hidden -> State.IDLE
            else -> State.DOWNLOADING
        }
        if (current.value == State.INSTALLING) watchInstallation()
    }

    private fun ready(manual: Boolean) {
        stopListening()
        save(history().copy(active = true, installPending = false))
        current.value = if (!manual && deferred()) State.IDLE else State.READY
    }

    private fun stopListening() {
        installWatch?.cancel()
        installWatch = null
        generation++
        stop?.invoke()
        stop = null
    }

    fun close() {
        background()
        operation?.cancel()
    }

    private companion object {
        const val STORE_RESPONSE_TIMEOUT = 30_000L
        const val INSTALL_CHECKS = 3
        const val INSTALL_CHECK_INTERVAL = 10_000L
        const val DAY = 86_400_000L
    }
}

internal class UpdateAborted : Exception()
