package local.antenna.calculator.update

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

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
)

internal class RuStoreUpdateController(
    private val scope: CoroutineScope,
    private val updates: RuStoreUpdates,
    private val now: () -> Long,
    private val history: () -> RuStoreUpdateHistory,
    private val save: (RuStoreUpdateHistory) -> Unit,
) {
    enum class State { IDLE, CHECKING, OFFER, ASKING, DOWNLOADING, READY, INSTALLING,
        CURRENT, OFFLINE, FAILED, SAVE_FAILED, BLOCKED }

    private val current = MutableStateFlow(State.IDLE)
    val state = current.asStateFlow()
    private val percent = MutableStateFlow<Int?>(null)
    val progress = percent.asStateFlow()
    private var operation: Job? = null
    private var retry: Job? = null
    private var checked = false
    private var resumed = false
    private var online = true
    private var stop: (() -> Unit)? = null
    private var generation = 0
    private var version = 0L
    private var hidden = false

    fun foreground(connected: Boolean = true) {
        resumed = true
        online = connected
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
        } else if (resumed) {
            if (current.value == State.OFFLINE) manual() else foreground()
        }
    }

    fun manual() {
        if (operation?.isActive == true) {
            // Join the automatic check so that a manual request always gets visible feedback.
            if (current.value == State.IDLE) current.value = State.CHECKING
            return
        }
        if (current.value == State.DOWNLOADING && stop != null) return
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
        } else {
            save(history().copy(declinedAt = now(), version = version))
        }
        current.value = State.IDLE
    }

    private fun deferred(): Boolean {
        val saved = history()
        return saved.version == version && saved.declinedAt?.let { now() - it in 0 until DAY } == true
    }

    private fun refresh(manual: Boolean = false, retryAllowed: Boolean = true) {
        operation = scope.launch {
            try {
                val info = updates.check()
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
                running(info.status)
                listen()
            }
            DownloadStatus.READY -> ready(manual)
            else -> {
                stopListening()
                save(history().copy(active = false))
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
            if (!info.requestDownload()) {
                stopListening()
                save(history().copy(active = false))
                postpone()
            } else if (current.value == State.ASKING) {
                running(DownloadStatus.RUNNING)
                listen()
            }
        }
    }

    fun install(prepare: suspend () -> Boolean, stillEligible: () -> Boolean) {
        if (current.value !in setOf(State.READY, State.SAVE_FAILED, State.BLOCKED)) return
        act(State.INSTALLING, stillEligible) { info ->
            if (info.status != DownloadStatus.READY) {
                applyInfo(info, true)
            } else if (!prepare()) {
                current.value = State.SAVE_FAILED
            } else if (!resumed || !stillEligible()) {
                current.value = State.BLOCKED
            } else {
                updates.install()
                // If Android returns with this APK still downloaded, do not immediately prompt again.
                postpone()
                if (resumed) applyInfo(updates.check(), false)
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
        operation = scope.launch {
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
                save(history().copy(active = busy == State.INSTALLING))
                postpone()
            } catch (_: Exception) {
                stopListening()
                current.value = State.FAILED
            }
        }
    }

    private fun listen() {
        if (stop != null || !resumed) return
        val ticket = ++generation
        val remove = updates.observe { status, progress ->
            scope.launch {
                if (generation != ticket) return@launch
                when (status) {
                    DownloadStatus.READY -> ready(false)
                    DownloadStatus.RUNNING, DownloadStatus.INSTALLING -> {
                        percent.value = progress
                        running(status)
                    }
                    else -> if (current.value != State.ASKING || status != DownloadStatus.IDLE) {
                        stopListening()
                        save(history().copy(active = false))
                        if (status == DownloadStatus.FAILED) current.value = State.FAILED else postpone()
                    }
                }
            }
        }
        if (generation == ticket) stop = remove else remove()
    }

    private fun running(status: DownloadStatus) {
        if (!history().active) save(history().copy(active = true))
        current.value = when {
            status == DownloadStatus.INSTALLING -> State.INSTALLING
            hidden -> State.IDLE
            else -> State.DOWNLOADING
        }
    }

    private fun ready(manual: Boolean) {
        stopListening()
        save(history().copy(active = true))
        current.value = if (!manual && deferred()) State.IDLE else State.READY
    }

    private fun stopListening() {
        generation++
        stop?.invoke()
        stop = null
    }

    fun close() {
        background()
        operation?.cancel()
    }

    private companion object {
        const val DAY = 86_400_000L
    }
}

internal class UpdateAborted : Exception()
