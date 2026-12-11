package local.antenna.calculator.update

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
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
import local.antenna.calculator.ui.AppAlertDialog

internal val LocalRuStoreUpdateController = staticCompositionLocalOf<RuStoreUpdateController?> { null }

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
    val mayOffer = allowOffer && allowAutomaticOffer
    val latestMayOffer by rememberUpdatedState(mayOffer)
    val errorMessage = stringResource(R.string.rustore_update_failed)
    DisposableEffect(activity, controller) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> controller.foreground()
                Lifecycle.Event.ON_STOP -> controller.background(activity.isChangingConfigurations)
                else -> Unit
            }
        }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(controller, errorMessage) {
        controller.failure.collect { snackbar.showSnackbar(errorMessage) }
    }
    val eligible = mayOffer && lifecycle == Lifecycle.State.RESUMED
    LaunchedEffect(controller, state, eligible) {
        if (eligible && state == RuStoreUpdateController.State.OFFER) controller.offerDownload()
    }
    if (eligible && state == RuStoreUpdateController.State.READY) {
        AppAlertDialog(
            onDismissRequest = controller::postpone,
            title = { Text(stringResource(R.string.rustore_update_ready)) },
            text = { Text(stringResource(R.string.rustore_update_restart)) },
            confirmButton = {
                TextButton(onClick = {
                    controller.install(prepare) {
                        latestMayOffer && activity.lifecycle.currentState == Lifecycle.State.RESUMED
                    }
                }) { Text(stringResource(R.string.rustore_update_install)) }
            },
            dismissButton = {
                TextButton(onClick = controller::postpone) { Text(stringResource(R.string.rustore_update_later)) }
            },
        )
    }
    return emptyList()
}

private class RuStoreUpdateModel(context: Context) : ViewModel() {
    private val preferences = context.getSharedPreferences("rustore_update", Context.MODE_PRIVATE)
    private val version = BuildConfig.VERSION_CODE
    val controller = RuStoreUpdateController(
        scope = viewModelScope,
        updates = RuStoreSdkUpdates(context),
        now = System::currentTimeMillis,
        history = {
            RuStoreUpdateHistory(
                checkedAt = preferences.getLong("checked_at", -1L).takeIf { it >= 0 },
                declinedAt = preferences.getLong("declined_at", -1L).takeIf { it >= 0 },
                active = preferences.getInt("installed_version", -1) == version &&
                    preferences.getBoolean("active", false),
            )
        },
        save = {
            preferences.edit()
                .putInt("installed_version", version)
                .putLong("checked_at", it.checkedAt ?: -1L)
                .putLong("declined_at", it.declinedAt ?: -1L)
                .putBoolean("active", it.active)
                .apply()
        },
    )

    override fun onCleared() = controller.close()
}
