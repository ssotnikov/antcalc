package local.antenna.calculator.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import local.antenna.calculator.state.FieldKey
import local.antenna.calculator.state.Section
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AntennaHandbookTest : CalculatorUiFixture() {
    @Test fun dipoleCalculatorKeepsDraftAndReturnsToTheFilteredCatalog() {
        start(fontScale = 2f, maxWidth = 320.dp)
        edit(FieldKey.SIZING_FREQUENCY, "146,125")
        selectSection(Section.TRIMMING)

        compose.onNodeWithTag("menu").performClick()
        compose.onNodeWithTag("open-antenna-handbook").performClick()
        val search = compose.onNodeWithTag("handbook-search")
        val clearSearch = compose.onNodeWithTag("journal-clear-search")
        clearSearch.assertDoesNotExist()
        search.performTextReplacement("нет такой антенны")
        compose.onNodeWithTag("handbook-empty").assertExists()
        compose.onNodeWithTag("handbook-open-dipole").assertDoesNotExist()
        clearSearch.performClick()
        clearSearch.assertDoesNotExist()
        compose.onNodeWithTag("handbook-open-dipole").assertExists()
        search.performTextReplacement("диполь")
        compose.onNodeWithTag("handbook-open-dipole").performScrollTo().performClick()

        compose.onNodeWithTag("handbook-dipole-illustration").assertIsDisplayed()
        compose.onNodeWithTag("handbook-toggle-sources").performScrollTo().performClick()
        compose.onNodeWithTag("handbook-book-source").performScrollTo().assertTextContains("Ротхаммель", substring = true)
        compose.onNodeWithTag("handbook-open-sizing").performScrollTo().performClick()
        field(FieldKey.SIZING_FREQUENCY).assertTextContains("146,125")
        back()
        compose.onNodeWithTag("handbook-dipole").assertExists()
        back()
        search.assertTextContains("диполь")
        back()
        assertSelectedSection(Section.TRIMMING)
    }
}
