package local.antenna.calculator.update

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalPrepareForUpdate = staticCompositionLocalOf<suspend () -> Boolean> { { false } }

internal data class UpdateMenuAction(
    val tag: String,
    val title: String,
    val enabled: Boolean = true,
    val notice: UpdateNotice? = null,
    val onClick: () -> Unit,
)

internal class UpdateNotice(
    val badge: Boolean,
    val content: @Composable (atTop: Boolean) -> Unit,
)
