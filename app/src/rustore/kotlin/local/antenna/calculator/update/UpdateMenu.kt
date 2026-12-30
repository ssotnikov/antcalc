package local.antenna.calculator.update

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import local.antenna.calculator.BuildConfig
import local.antenna.calculator.R
import local.antenna.calculator.ui.RUSTORE_APP_URL
import local.antenna.calculator.ui.openSourceWithFeedback
import local.antenna.calculator.update.RuStoreUpdateController.State

internal val LocalRuStoreUpdateController = staticCompositionLocalOf<RuStoreUpdateController?> { null }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun rememberUpdateMenuActions(
    allowOffer: Boolean, allowAutomaticOffer: Boolean, snackbar: SnackbarHostState,
): List<UpdateMenuAction> {
    val activity = LocalActivity.current as? ComponentActivity ?: return emptyList()
    val supplied = if (BuildConfig.DEBUG) LocalRuStoreUpdateController.current else null
    val controller = supplied ?: remember(activity) {
        val factory = viewModelFactory { initializer { RuStoreUpdateModel(activity.applicationContext) } }
        ViewModelProvider(activity, factory)[RuStoreUpdateModel::class.java].controller
    }
    val lifecycle by activity.lifecycle.currentStateFlow.collectAsState()
    val state by controller.state.collectAsState()
    val prepare = LocalPrepareForUpdate.current
    val eligible = allowOffer && lifecycle == Lifecycle.State.RESUMED
    val safe by rememberUpdatedState(eligible)
    var panel by rememberSaveable { mutableStateOf(false) }
    var inlineVisible by remember { mutableStateOf(false) }
    DisposableEffect(activity, controller) {
        val monitor = if (supplied == null) NetworkMonitor(activity, controller) else null
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    monitor?.start()
                    controller.foreground(monitor?.connected() ?: true)
                }
                Lifecycle.Event.ON_STOP -> {
                    monitor?.stop()
                    controller.background()
                }
                else -> Unit
            }
        }
        activity.lifecycle.addObserver(observer)
        onDispose {
            activity.lifecycle.removeObserver(observer)
            monitor?.stop()
            controller.background()
        }
    }

    val actionable = state in setOf(State.OFFER, State.READY, State.SAVE_FAILED, State.BLOCKED, State.FAILED, State.RECOVERY)
    val install = state in setOf(State.READY, State.SAVE_FAILED, State.BLOCKED)
    val showPanel = panel && state != State.IDLE
    LaunchedEffect(state) { if (state == State.IDLE) panel = false }
    val close = { panel = false }
    val card: @Composable (Boolean) -> Unit = { sheet ->
        UpdateCard(state, controller, sheet, eligible, onAction = {
            when {
                install -> controller.install(prepare) { safe }
                state == State.OFFER -> controller.offerDownload { safe }
                else -> {
                    panel = true
                    controller.manual()
                }
            }
        }, onOpenStore = {
            openSourceWithFeedback(activity, RUSTORE_APP_URL)
        }, onDismiss = {
            if (install || state == State.OFFER || !sheet) controller.postpone()
            close()
        })
    }
    if (showPanel) {
        ModalBottomSheet(onDismissRequest = close, containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            card(true)
        }
    }
    val notice = UpdateNotice(actionable && !inlineVisible) { atTop ->
        var inserted by remember { mutableStateOf(false) }
        val visible = actionable || state in setOf(
            State.DOWNLOADING, State.ASKING, State.PREPARING, State.WAITING, State.INSTALLING,
        )
        LaunchedEffect(atTop, eligible, visible, showPanel) {
            if (!visible) inserted = false
            else if (atTop && eligible && !showPanel) inserted = true
        }
        DisposableEffect(inserted, atTop, visible) {
            inlineVisible = inserted && visible && atTop
            onDispose { inlineVisible = false }
        }
        if (inserted && visible && !showPanel) card(false)
    }
    val label = when (state) {
        State.READY, State.OFFER, State.DOWNLOADING, State.PREPARING, State.CHECKING, State.RECHECKING -> state.title()
        State.WAITING, State.INSTALLING, State.RECOVERY -> R.string.ru_check_status
        else -> R.string.ru_check
    }
    return listOf(UpdateMenuAction("rustore-update", stringResource(label), notice = notice) {
        panel = true
        controller.manual()
    })
}

private class NetworkMonitor(context: Context, private val controller: RuStoreUpdateController) {
    private val manager = context.getSystemService(ConnectivityManager::class.java)
    private var registered = false
    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = refresh()
        override fun onLost(network: Network) = refresh()
        private fun refresh() {
            if (registered) controller.networkChanged(connected())
        }
    }

    fun connected(): Boolean = runCatching {
        manager?.getNetworkCapabilities(manager.activeNetwork)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    }.getOrDefault(true)

    fun start() {
        if (manager == null || registered) return
        registered = runCatching { manager.registerDefaultNetworkCallback(callback, Handler(Looper.getMainLooper())) }.isSuccess
    }

    fun stop() {
        if (!registered) return
        registered = false
        runCatching { manager?.unregisterNetworkCallback(callback) }
    }
}

private class RuStoreUpdateModel(context: Context) : ViewModel() {
    private val preferences = context.getSharedPreferences("rustore_update", Context.MODE_PRIVATE)
    private val version = BuildConfig.VERSION_CODE
    val controller = RuStoreUpdateController(
        scope = viewModelScope,
        updates = RuStoreSdkUpdates(context),
        now = System::currentTimeMillis,
        history = {
            val sameBuild = preferences.getInt("installed_version", -1) == version
            RuStoreUpdateHistory(
                version = preferences.getLong("target_version", -1L),
                declinedAt = preferences.getLong("declined_at", -1L).takeIf { it >= 0 && sameBuild },
                active = sameBuild && preferences.getBoolean("active", false),
                installPending = sameBuild && preferences.getBoolean("install_pending", false),
            )
        },
        save = {
            preferences.edit()
                .putInt("installed_version", version)
                .putLong("target_version", it.version)
                .putLong("declined_at", it.declinedAt ?: -1L)
                .putBoolean("active", it.active)
                .putBoolean("install_pending", it.installPending)
                .apply()
        },
    )

    override fun onCleared() = controller.close()
}
