package local.antenna.calculator.update

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.update.RuStoreUpdateController.State

internal fun State.title() = when (this) {
    State.OFFER -> R.string.ru_offer
    State.READY -> R.string.rustore_update_ready
    State.DOWNLOADING -> R.string.ru_download
    State.PREPARING -> R.string.ru_preparing
    State.WAITING -> R.string.ru_waiting
    State.INSTALLING -> R.string.ru_installing
    State.RECOVERY -> R.string.ru_recovery
    State.CURRENT -> R.string.ru_current
    State.OFFLINE -> R.string.ru_offline
    State.SAVE_FAILED -> R.string.ru_save
    State.FAILED -> R.string.rustore_update_failed
    State.BLOCKED -> R.string.ru_busy
    State.ASKING -> R.string.ru_confirm
    else -> R.string.ru_checking
}

@Composable
internal fun UpdateCard(
    state: State, controller: RuStoreUpdateController, sheet: Boolean, eligible: Boolean,
    onAction: () -> Unit, onOpenStore: () -> Unit, onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val ready = state in setOf(State.READY, State.SAVE_FAILED, State.BLOCKED)
    val failed = state in setOf(State.FAILED, State.SAVE_FAILED, State.OFFLINE, State.BLOCKED)
    val loading = state == State.DOWNLOADING
    val recovery = state == State.RECOVERY
    val installing = state == State.WAITING || state == State.INSTALLING || state == State.PREPARING
    val primary = when {
        recovery -> R.string.ru_check_status
        ready -> R.string.rustore_update_install
        state == State.OFFER -> R.string.ru_update
        failed -> R.string.ru_retry
        else -> null
    }
    val secondary = when {
        recovery -> R.string.ru_open_store
        ready || state == State.OFFER -> R.string.rustore_update_later
        loading -> R.string.ru_hide
        sheet -> R.string.ru_close
        failed -> R.string.ru_hide
        else -> null
    }
    Surface(
        modifier = Modifier.fillMaxWidth().testTag(if (sheet) "update-panel" else "update-card"),
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLow,
        border = if (sheet) null else androidx.compose.foundation.BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(
            if (sheet) Modifier.verticalScroll(rememberScrollState()).padding(16.dp) else Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val progress by controller.progress.collectAsState()
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val ink = if (failed) colors.error else colors.primary
                Canvas(Modifier.size(40.dp).background(if (failed) colors.errorContainer else colors.primaryContainer, CircleShape)) {
                    fun line(x: Int, y: Int, a: Int, b: Int) = drawLine(ink,
                        Offset(x.dp.toPx(), y.dp.toPx()), Offset(a.dp.toPx(), b.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
                    when {
                        installing || recovery -> {
                            drawCircle(ink, 10.dp.toPx(), style = Stroke(2.dp.toPx()))
                            line(20, 14, 20, 20)
                            line(20, 20, 24, 22)
                        }
                        failed -> { line(20, 12, 20, 22); line(20, 26, 20, 27) }
                        ready || state == State.CURRENT -> { line(12, 20, 17, 25); line(17, 25, 28, 14) }
                        else -> {
                            line(20, 11, 20, 23); line(15, 18, 20, 23); line(25, 18, 20, 23)
                            line(12, 24, 12, 28); line(12, 28, 28, 28); line(28, 28, 28, 24)
                        }
                    }
                }
                Text(stringResource(state.title()), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                if (loading) progress?.let { Text("$it%", color = colors.primary) }
            }
            val description = when {
                recovery -> R.string.ru_recovery_text
                !eligible && ready -> R.string.ru_busy
                ready -> R.string.rustore_update_restart
                state == State.OFFER -> R.string.ru_offer_text
                loading -> R.string.ru_download_text
                state == State.OFFLINE -> R.string.ru_offline_text
                else -> null
            }
            description?.let { Text(stringResource(it), color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium) }
            if (installing) {
                LinearProgressIndicator(Modifier.fillMaxWidth().testTag("install-progress"))
            } else if (loading || state == State.CHECKING || state == State.RECHECKING) {
                val value = progress
                if (loading && value != null) LinearProgressIndicator({ value / 100f }, Modifier.fillMaxWidth())
                else LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            if (secondary != null || primary != null) {
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                    secondary?.let {
                        TextButton(onClick = if (recovery) onOpenStore else onDismiss, enabled = !recovery || eligible) {
                            Text(stringResource(it))
                        }
                    }
                    primary?.let { Button(onClick = onAction, enabled = eligible) { Text(stringResource(it)) } }
                }
            }
        }
    }
}
