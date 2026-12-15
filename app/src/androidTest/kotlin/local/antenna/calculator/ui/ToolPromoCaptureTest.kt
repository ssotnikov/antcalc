package local.antenna.calculator.ui

import androidx.compose.ui.test.*
import androidx.test.platform.app.InstrumentationRegistry
import local.antenna.calculator.state.*
import org.junit.Test
import org.junit.Assume.assumeTrue

class ToolPromoCaptureTest : CalculatorUiFixture() {
    @Test fun converterRu() = capture(AppLanguage.RUSSIAN, true)
    @Test fun converterEn() = capture(AppLanguage.ENGLISH, true)
    @Test fun scalingRu() = capture(AppLanguage.RUSSIAN, false)
    @Test fun scalingEn() = capture(AppLanguage.ENGLISH, false)

    private fun capture(lang: AppLanguage, converter: Boolean) {
        assumeTrue(InstrumentationRegistry.getArguments().getString("toolPromo") == "1")
        val draft = CalculatorDraft.defaults()
        start(draft.copy(settings = draft.settings.copy(language = lang, theme = if (converter) AppTheme.DARK else AppTheme.LIGHT)))
        fun click(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.onNodeWithTag("nav-TOOLS").performClick()
        click("open-additional-tools")
        if (converter) click("open-unit-converter") else {
            click("open-yagi-scaling")
            click("ys-examples")
            click("ys-example")
            compose.onNodeWithTag("ys-tab-2").performClick()
            compose.mainClock.advanceTimeBy(1200)
        }
        compose.waitForIdle()
        if (converter) compose.onAllNodesWithText("145").onFirst().assertIsDisplayed()
        else compose.onNodeWithTag("ys-result-diagram").assertIsDisplayed()
        // UiAutomation captures the compositor after the Compose frame is submitted.
        android.os.SystemClock.sleep(650)
        val inst = InstrumentationRegistry.getInstrumentation()
        val file = java.io.File(inst.targetContext.getExternalFilesDir("promo"), "$lang-$converter.png")
        val bitmap = checkNotNull(inst.uiAutomation.takeScreenshot())
        file.outputStream().use { check(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)) }
        bitmap.recycle()
    }
}
