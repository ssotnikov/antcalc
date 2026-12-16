package local.antenna.calculator.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import local.antenna.calculator.state.AppTheme

private val LightColors = lightColorScheme(
    primary = Color(0xFF14645E), onPrimary = Color.White,
    secondary = Color(0xFF123C54), onSecondary = Color.White,
    primaryContainer = Color(0xFFD5ECE7), onPrimaryContainer = Color(0xFF073D38),
    secondaryContainer = Color(0xFFD8E7ED), onSecondaryContainer = Color(0xFF123C54),
    background = Color(0xFFF4F7FA), onBackground = Color(0xFF152B36),
    surface = Color(0xFFF4F7FA), onSurface = Color(0xFF152B36),
    surfaceVariant = Color(0xFFE3ECEF), onSurfaceVariant = Color(0xFF40555F),
    tertiary = Color(0xFF824410), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE6C7), onTertiaryContainer = Color(0xFF512C08),
    inverseSurface = Color(0xFF2B3E48), inverseOnSurface = Color(0xFFDFEAF0),
    inversePrimary = Color(0xFF8DD3C6), surfaceTint = Color(0xFF14645E),
    surfaceBright = Color.White, surfaceDim = Color(0xFFD8E4EA),
    surfaceContainerLowest = Color.White, surfaceContainerHigh = Color(0xFFE3ECEF),
    surfaceContainerHighest = Color(0xFFD8E7ED),
    surfaceContainerLow = Color.White, surfaceContainer = Color(0xFFEAF0F4),
    outline = Color(0xFF657B84), outlineVariant = Color(0xFFC4D4DB),
    error = Color(0xFFAB2427), onError = Color.White,
    errorContainer = Color(0xFFF9E1E3), onErrorContainer = Color(0xFF68212A),
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF8DD3C6), onPrimary = Color(0xFF003731),
    secondary = Color(0xFFA7CEE4), onSecondary = Color(0xFF0A3348),
    primaryContainer = Color(0xFF164E48), onPrimaryContainer = Color(0xFFBCF0E5),
    secondaryContainer = Color(0xFF24495D), onSecondaryContainer = Color(0xFFD4ECFA),
    background = Color(0xFF101D26), onBackground = Color(0xFFDFEAF0),
    surface = Color(0xFF101D26), onSurface = Color(0xFFDFEAF0),
    surfaceVariant = Color(0xFF2B3E48), onSurfaceVariant = Color(0xFFBDCDD6),
    tertiary = Color(0xFFF3BA80), onTertiary = Color(0xFF472800),
    tertiaryContainer = Color(0xFF493620), onTertiaryContainer = Color(0xFFFFE6C7),
    inverseSurface = Color(0xFFDFEAF0), inverseOnSurface = Color(0xFF152B36),
    inversePrimary = Color(0xFF14645E), surfaceTint = Color(0xFF8DD3C6),
    surfaceBright = Color(0xFF344C58), surfaceDim = Color(0xFF101D26),
    surfaceContainerLowest = Color(0xFF0B171F), surfaceContainerHigh = Color(0xFF223744),
    surfaceContainerHighest = Color(0xFF2B3E48),
    error = Color(0xFFFFB3B7), onError = Color(0xFF600F1D),
    errorContainer = Color(0xFF532832), onErrorContainer = Color(0xFFFFDADD),
    surfaceContainerLow = Color(0xFF172932), surfaceContainer = Color(0xFF1B303C),
    outline = Color(0xFF8BA2AC), outlineVariant = Color(0xFF3F535D),
)

@Composable
internal fun inputExampleColor(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) Color(0xFF7A8993) else Color(0xFF68727C)

@Composable
fun CalculatorTheme(theme: AppTheme, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = calculatorColors(theme), content = content)
}

@Composable
internal fun calculatorColors(theme: AppTheme): ColorScheme = when (theme) {
    AppTheme.SYSTEM -> if (isSystemInDarkTheme()) DarkColors else LightColors
    AppTheme.LIGHT -> LightColors
    AppTheme.DARK -> DarkColors
}

// Feed and gap markers have a dedicated tone shared by the antenna drawings.
internal val ColorScheme.feedMarker: Color
    get() = if (surface.luminance() < .5f) Color(0xFFF7C879) else Color(0xFF805000)
