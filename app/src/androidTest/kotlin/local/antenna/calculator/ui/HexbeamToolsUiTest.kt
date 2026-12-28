package local.antenna.calculator.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import local.antenna.calculator.state.AppLanguage
import local.antenna.calculator.state.AppTheme
import local.antenna.calculator.state.CalculatorDraft
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HexbeamToolsUiTest : CalculatorUiFixture() {
    private fun click(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
    }

    @Test fun classicIsDefaultAndWireAndBandFollowAllThreeScreens() {
        val draft = CalculatorDraft.defaults()
        start(draft.copy(settings = draft.settings.copy(language = AppLanguage.RUSSIAN, theme = AppTheme.LIGHT)),
            maxWidth = 320.dp)
        openToolsSection()
        click("open-length-table")
        compose.onNodeWithTag("length-band-40").assertExists()
        click("length-hexbeam")
        compose.onNodeWithTag("hexbeam-total").assertTextEquals("75,31\u00a0м")
        click("hexbeam-row-12")
        click("hexbeam-pvc")
        compose.onNodeWithTag("hexbeam-row-12").assertIsSelected().assertTextContains("301,6")
        compose.onNodeWithTag("hexbeam-total").assertTextEquals("73,55\u00a0м")
        click("hexbeam-build")
        compose.onNodeWithTag("hexbeam-band-12").assertIsSelected()
        compose.onNodeWithTag("hexbeam-pvc").assertIsSelected()
        click("hexbeam-flip")
        compose.onNodeWithTag("hexbeam-expand").assertHasClickAction()
        click("hexbeam-band-17")
        click("hexbeam-guide")
        compose.onNodeWithTag("handbook-hexbeam").assertExists()
        compose.onNodeWithTag("hexbeam-band-17").assertIsSelected()
        click("hexbeam-guide-table")
        compose.onNodeWithTag("hexbeam-row-17").assertIsSelected().assertTextContains("420,4")
        click("length-classic")
        compose.onNodeWithTag("length-band-40").assertExists()
    }

    @Test fun constructionEntryOpensEnglishFiveBandModelInDarkTheme() {
        val draft = CalculatorDraft.defaults()
        start(draft.copy(settings = draft.settings.copy(language = AppLanguage.ENGLISH, theme = AppTheme.DARK)),
            fontScale = 1.4f)
        openToolsSection()
        click("open-antenna-construction")
        compose.onNodeWithTag("antenna-construction-tools")
            .performScrollToNode(hasTestTag("open-construction-hexbeam"))
        compose.onNodeWithTag("open-construction-hexbeam").performClick()
        compose.onNodeWithText("Spreader marks").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Center post terminals").performScrollTo().assertIsDisplayed()
        click("hexbeam-table")
        compose.onNodeWithTag("hexbeam-row-20").assertIsSelected().assertTextContains("553.7")
        compose.onNodeWithTag("hexbeam-total").assertTextEquals("75.31\u00a0m")
    }
}
