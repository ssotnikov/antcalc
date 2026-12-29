package local.antenna.calculator.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import local.antenna.calculator.state.AppLanguage
import local.antenna.calculator.state.AppTheme
import local.antenna.calculator.state.CalculatorDraft
import local.antenna.calculator.state.FieldKey
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VerticalNecNavigationTest : CalculatorUiFixture() {
    private fun node(tag: String) = compose.onNodeWithTag(tag)
    private fun click(tag: String) = node(tag).performScrollTo().assertIsEnabled().performClick()
    private fun change(tag: String, text: String) = node(tag).performScrollTo().performTextReplacement(text)

    private fun openGroundPlane() {
        openToolsSection()
        click("open-antenna-parameter-tools")
        compose.scrollToAntennaTool("open-ground-plane").performClick()
    }

    private fun runSweep() {
        click("vnec-run")
        compose.waitUntil(60_000) {
            compose.onAllNodesWithTag("vnec-results").fetchSemanticsNodes().isNotEmpty()
        }
        node("vnec-chart").performScrollTo().assertIsDisplayed()
    }

    private fun unavailable(tag: String) {
        if (compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()) node(tag).assertIsNotEnabled()
    }

    @Test fun selectedSizingResultControlsModelAndBackRetainsInputs() {
        start()
        node("dipnec-open").assertExists()
        node("vnec-whip-open").assertDoesNotExist()
        click("monopole-result")
        node("dipnec-open").assertDoesNotExist()
        click("vnec-whip-open")
        node("vnec-screen").assertExists()
        node("open-tool-guide").assertIsDisplayed()
        node("vnec-tab-1").assertIsNotEnabled()
        node("vnec-tab-2").assertIsNotEnabled()

        change("vnec-diameter", "4")
        change("vnec-from", "140")
        change("vnec-to", "150")
        runSweep()
        node("vnec-frequency").assertTextContains("145", substring = true)
        click("vnec-x")
        node("vnec-x").assertIsSelected()
        click("vnec-next")
        node("vnec-frequency").assertTextContains("145,5", substring = true)
        click("vnec-tab-2")
        node("vnec-pattern").assertExists()
        node("vnec-frequency").assertTextContains("145,5", substring = true)
        node("vnec-elevation").performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) { it(90f) }
        node("vnec-selected-gain").assertTextContains("90°", substring = true)
        click("vnec-tab-1")
        node("vnec-frequency").assertTextContains("145,5", substring = true)

        back()
        node("monopole-result").assertIsSelected()
        node("vnec-whip-open").assertIsDisplayed()
        field(FieldKey.SIZING_FREQUENCY).assertTextContains("145", substring = true)
        click("vnec-whip-open")
        node("vnec-diameter").assertTextContains("4", substring = true)
        node("vnec-from").assertTextContains("140", substring = true)
        node("vnec-to").assertTextContains("150", substring = true)
        click("vnec-tab-1")
        node("vnec-results").assertExists()
        click("vnec-tab-0")
        change("vnec-to", "140.000019")
        node("vnec-run").assertIsNotEnabled()
        node("vnec-tab-1").assertIsNotEnabled()
        node("vnec-tab-2").assertIsNotEnabled()
        change("vnec-to", "149.5")
        node("vnec-run").assertIsEnabled()
        node("vnec-tab-1").assertIsNotEnabled()
        back()
        click("dipole-total")
        node("vnec-whip-open").assertDoesNotExist()
        click("dipnec-open")
        node("dipnec-panel").assertExists()
    }

    @Test fun groundPlaneHasItsOwnResonanceMinimumAndLowerHemisphere() {
        val draft = CalculatorDraft.defaults()
        start(draft.copy(settings = draft.settings.copy(language = AppLanguage.ENGLISH, theme = AppTheme.LIGHT)))
        openGroundPlane()
        click("vnec-gp-open")
        node("vnec-screen").assertExists()
        runSweep()
        node("vnec-frequency").assertTextContains("145", substring = true)
        node("vnec-resonance").assertTextContains("140.425", substring = true)
        click("vnec-minimum")
        node("vnec-frequency").assertTextContains("140.65", substring = true)
        node("vnec-swr").assertTextContains("1.029", substring = true)
        click("vnec-segments")
        compose.onNodeWithText("5 × 11 = 55", substring = true).assertExists()
        compose.onNodeWithText("5 × 19 = 95", substring = true).assertExists()
        click("vnec-tab-2")
        node("vnec-frequency").assertTextContains("140.65", substring = true)
        node("vnec-elevation").performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) { it(-45f) }
        node("vnec-selected-gain").assertTextContains("-45°", substring = true)
        click("vnec-previous")
        node("vnec-frequency").assertTextContains("139.925", substring = true)
        back()
        node("ground-plane-ANGLE").assertTextContains("45", substring = true)
        change("ground-plane-ANGLE", "30")
        click("vnec-gp-open")
        node("vnec-tab-1").assertIsNotEnabled()
        node("vnec-tab-2").assertIsNotEnabled()
    }

    @Test fun invalidLayoutCannotUseOldGeometryAndManualLengthsSurviveReturn() {
        start(fontScale = 1.5f, maxWidth = 320.dp)
        openGroundPlane()
        change("ground-plane-ANGLE", "90")
        node("ground-plane-notice").assertExists()
        unavailable("vnec-gp-open")
        change("ground-plane-ANGLE", "45")
        change("ground-plane-HEIGHT", "0")
        node("ground-plane-notice").assertExists()
        unavailable("vnec-gp-open")
        change("ground-plane-HEIGHT", "2")
        click("ground-plane-mode-MANUAL")
        change("ground-plane-WHIP", "0,49")
        change("ground-plane-RADIAL", "0,51")
        change("ground-plane-WHIP_FACTOR", "")
        node("vnec-gp-open").assertIsNotEnabled()
        change("ground-plane-WHIP_FACTOR", "0,95")
        click("vnec-gp-open")
        node("vnec-run").performScrollTo().assertIsEnabled()
        change("vnec-diameter", "0")
        node("vnec-run").assertIsNotEnabled()
        back()
        node("ground-plane-WHIP").assertTextContains("0,49")
        node("ground-plane-RADIAL").assertTextContains("0,51")
    }
}
