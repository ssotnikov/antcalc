package local.antenna.calculator.ui

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import local.antenna.calculator.state.*
import org.junit.Rule
import org.junit.Test

class VerticalNecLayoutTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private data class Viewport(val width: Int, val font: Float, val theme: AppTheme, val language: AppLanguage)

    private fun capture(name: String) {
        if (InstrumentationRegistry.getArguments().getString("captureVertical") != "true") return
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        File(compose.activity.cacheDir, "vertical-$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun verticalChecksSupportBothLanguagesAndLargeText() {
        val state = CalculatorUiState(loading = false)
        val check = VerticalCheckViewModel(SavedStateHandle())
        var gp by mutableStateOf(false)
        var frame by mutableStateOf(Viewport(360, 1f, AppTheme.LIGHT, AppLanguage.RUSSIAN))
        compose.setContent {
            val widthPx = compose.activity.resources.displayMetrics.widthPixels
            val density = minOf(LocalDensity.current.density, widthPx / 390f)
            CompositionLocalProvider(LocalDensity provides Density(density, frame.font)) {
                LocalizedContent(frame.language) {
                    CalculatorTheme(frame.theme) {
                        Surface {
                            Box(Modifier.width(frame.width.dp).fillMaxHeight()) {
                                VerticalCheckScreen(state, gp, check) {}
                            }
                        }
                    }
                }
            }
        }
        fun node(tag: String) = compose.onNodeWithTag("vnec-$tag")
        for (ground in listOf(false, true)) {
            compose.runOnIdle { gp = ground }
            node("run").performScrollTo().assertIsEnabled().performClick()
            compose.waitUntil(60_000) { check.result != null || check.failure != null }
            node("results").assertExists()
            val model = if (ground) "gp" else "whip"
            for (width in listOf(320, 360, 390)) for (scale in listOf(1f, 1.5f, 2f)) {
                for (language in AppLanguage.entries) for (theme in AppTheme.entries) {
                    compose.runOnIdle { frame = Viewport(width, scale, theme, language) }
                    val name = "$model-$width-$scale-$theme-$language"
                    val snapshot = width == 360 && scale == 1f && theme != AppTheme.SYSTEM ||
                        width == 320 && scale == 2f && theme == AppTheme.SYSTEM
                    val expected = if (language == AppLanguage.RUSSIAN) "145,000" else "145.000"
                    node("frequency").assertTextContains(expected, substring = true)
                    node("chart").performScrollTo().assertIsDisplayed()
                    if (snapshot) capture("$name-chart")
                    node("tab-2").performScrollTo().performClick()
                    node("elevation").performScrollTo().assertIsDisplayed()
                    if (snapshot) capture("$name-pattern")
                    node("tab-0").performScrollTo().performClick()
                    node("from").performScrollTo().assertIsDisplayed()
                    node("run").assertIsEnabled()
                    if (snapshot) capture("$name-inputs")
                    node("tab-1").performScrollTo().performClick()
                }
            }
        }
    }
}
