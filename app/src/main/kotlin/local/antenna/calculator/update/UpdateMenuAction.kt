package local.antenna.calculator.update

import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalPrepareForUpdate = staticCompositionLocalOf<suspend () -> Boolean> { { false } }

internal data class UpdateMenuAction(
    val tag: String,
    val title: String,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)
