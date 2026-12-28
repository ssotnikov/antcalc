package local.antenna.calculator.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import local.antenna.calculator.R
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import local.antenna.calculator.state.FieldKey
import local.antenna.calculator.state.Section
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AntennaHandbookTest : CalculatorUiFixture() {
    @Test fun catalogScrollbarSeeksAndHidesWhenResultsFit() {
        start(maxWidth = 320.dp)
        openHandbook()
        val scrollbar = compose.onNodeWithTag("handbook-vertical-scrollbar")
        scrollbar.assertIsDisplayed()
        // The initial composition must not inflate off-screen cards.
        compose.onNodeWithTag("handbook-open-beverage").assertDoesNotExist()
        scrollbar.performTouchInput { swipeDown(startY = top + height * 0.02f, endY = height * 0.65f) }
        scrollbar.assert(SemanticsMatcher("scrolled beyond halfway") {
            it.config[SemanticsProperties.ProgressBarRangeInfo].current > 0.5f
        })

        compose.onNodeWithTag("screen-title").performClick()
        scrollbar.assert(SemanticsMatcher("returned to the top") {
            it.config[SemanticsProperties.ProgressBarRangeInfo].current == 0f
        })
        enterSearch("нет такой антенны")
        scrollbar.assertDoesNotExist()
        compose.onNodeWithTag("antenna-handbook").performScrollToKey("empty")
        compose.onNodeWithTag("handbook-empty").assertExists()
    }

    @Test fun dipoleCalculatorKeepsDraftAndReturnsToTheFilteredCatalog() {
        start(fontScale = 2f, maxWidth = 320.dp)
        edit(FieldKey.SIZING_FREQUENCY, "146,125")
        selectSection(Section.TRIMMING)

        compose.onNodeWithTag("menu").performClick()
        compose.onNodeWithTag("open-antenna-handbook").assertDoesNotExist()
        pressBack()
        openHandbook()
        val clearSearch = compose.onNodeWithTag("journal-clear-search")
        clearSearch.assertDoesNotExist()
        enterSearch("нет такой антенны")
        compose.onNodeWithTag("antenna-handbook").performScrollToKey("empty")
        compose.onNodeWithTag("handbook-empty").assertExists()
        compose.onNodeWithTag("handbook-open-dipole").assertDoesNotExist()
        compose.onNodeWithTag("antenna-handbook").performScrollToKey("filters")
        clearSearch.performScrollTo().assertIsDisplayed().performClick()
        clearSearch.assertDoesNotExist()
        revealEntry("dipole")
        compose.onNodeWithTag("handbook-open-dipole").assertExists()
        compose.onNodeWithTag("antenna-handbook").performScrollToKey("filters")
        enterSearch("диполь")
        revealEntry("dipole")
        compose.onNodeWithTag("handbook-open-dipole").performScrollTo().performClick()

        compose.onNodeWithTag("handbook-dipole-illustration").assertIsDisplayed()
        compose.onNodeWithTag("handbook-book-source").performScrollTo().assertTextContains("Ротхаммель", substring = true)
        compose.onNodeWithTag("handbook-wikipedia").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-sizing").performScrollTo().performClick()
        field(FieldKey.SIZING_FREQUENCY).assertTextContains("146,125")
        back()
        compose.onNodeWithTag("handbook-dipole").assertExists()
        back()
        assertRestoredSearch("диполь")
        back()
        assertSelectedSection(Section.TOOLS)
    }

    @Test fun windomAndZeppDisplayAssemblyStepsAndOriginalSources() {
        start(maxWidth = 320.dp)
        openHandbook()

        enterSearch("W8GZ")
        revealEntry("windom")
        compose.onNodeWithTag("handbook-open-windom").performScrollTo().performClick()
        compose.onNodeWithText("1. Выберите схему питания", substring = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("handbook-windom-qst").performScrollTo().assertIsDisplayed()
        back()

        assertRestoredSearch("W8GZ")
        enterSearch("zepp")
        revealEntry("end-fed-zepp")
        compose.onNodeWithTag("handbook-open-end-fed-zepp").performScrollTo().performClick()
        compose.onNodeWithText("1. Разметьте полотно и линию", substring = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("handbook-end-fed-zepp-arrl").performScrollTo().assertIsDisplayed()
    }

    @Test fun hexbeamViewsStayInSyncWithTheFullScreenImageAndUseOriginalSources() {
        start(maxWidth = 320.dp)
        openHandbook()
        enterSearch("G3TXQ")
        revealEntry("hexbeam")
        compose.onNodeWithTag("handbook-open-hexbeam").performScrollTo().performClick()
        compose.onNodeWithTag("handbook-hexbeam-top").performScrollTo().assertIsSelected()
        compose.onNodeWithTag("handbook-hexbeam-side").performClick()
        compose.onNodeWithTag("handbook-hexbeam-illustration").performScrollTo().performClick()
        compose.onNodeWithTag("fullscreen-hexbeam-side").assertIsSelected()
        compose.onNodeWithTag("fullscreen-hexbeam-top").performClick()
        compose.onNodeWithTag("yagi-illustration-fullscreen-close").performClick()
        compose.onNodeWithTag("handbook-hexbeam-top").assertIsSelected()
        compose.onNodeWithTag("handbook-book-source").assertDoesNotExist()
        compose.onNodeWithTag("handbook-hexbeam-g3txq").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("handbook-hexbeam-specs").performScrollTo().assertIsDisplayed()
        back()
        assertRestoredSearch("G3TXQ")
    }

    @Test fun groundPlaneOpensIllustrationAndCalculatorFromItsCard() {
        start(fontScale = 2f, maxWidth = 320.dp)
        openHandbook()
        enterSearch("ground plane")
        compose.onNodeWithTag("handbook-open-dipole").assertDoesNotExist()
        revealEntry("ground-plane")
        compose.onNodeWithTag("handbook-open-ground-plane").performScrollTo().performClick()

        compose.onNodeWithTag("handbook-ground-plane-illustration").assertIsDisplayed().performClick()
        compose.onNodeWithTag("yagi-illustration-fullscreen").assertIsDisplayed()
        compose.onNodeWithTag("yagi-illustration-fullscreen-close").performClick()
        compose.onNodeWithTag("handbook-nij").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-sizing").performScrollTo().performClick()
        compose.onNodeWithTag("ground-plane-screen").assertIsDisplayed()
        back()
        compose.onNodeWithTag("handbook-ground-plane").assertExists()
        back()
        assertRestoredSearch("ground plane")
    }

    @Test fun jPoleCalculatorReturnsToItsCardAndKeepsTheSearch() {
        start(fontScale = 2f, maxWidth = 320.dp)
        openHandbook()
        enterSearch("j-pole")
        compose.onNodeWithTag("handbook-open-ground-plane").assertDoesNotExist()
        revealEntry("j-pole")
        compose.onNodeWithTag("handbook-open-j-pole").performScrollTo().performClick()

        compose.onNodeWithTag("handbook-j-pole-illustration").assertIsDisplayed()
        compose.onNodeWithTag("handbook-book-source").performScrollTo().assertTextContains("25.4", substring = true)
        compose.onNodeWithTag("handbook-jpole-dbj").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-sizing").performScrollTo().performClick()
        compose.onNodeWithTag("jpole-screen").assertIsDisplayed()
        back()
        compose.onNodeWithTag("handbook-j-pole").assertExists()
        back()
        assertRestoredSearch("j-pole")
    }

    @Test fun slimJimThumbnailOpensItsCardAndExistingCalculator() {
        start(fontScale = 2f, maxWidth = 320.dp)
        openHandbook()
        enterSearch("slim jim")
        revealEntry("slim-jim")
        compose.onNodeWithTag("handbook-open-slim-jim").performScrollTo()
        compose.onNodeWithTag("handbook-thumbnail-slim-jim", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-slim-jim").performClick()

        compose.onNodeWithTag("handbook-slim-jim-illustration").assertIsDisplayed().performClick()
        compose.onNodeWithTag("yagi-illustration-fullscreen").assertIsDisplayed()
        compose.onNodeWithTag("yagi-illustration-fullscreen-close").performClick()
        compose.onNodeWithTag("handbook-slim-jim-du1anv").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-sizing").performScrollTo().performClick()
        compose.onNodeWithTag("slim-jim-screen").assertIsDisplayed()
        back()
        compose.onNodeWithTag("handbook-slim-jim").assertExists()
        back()
        assertRestoredSearch("slim jim")
    }

    @Test fun quadCardOpensTheSquareCalculatorAndKeepsTheFrequency() {
        start(fontScale = 2f, maxWidth = 320.dp)
        selectSection(Section.TOOLS)
        compose.onNodeWithTag("open-antenna-parameter-tools").performScrollTo().performClick()
        compose.scrollToAntennaTool("open-full-wave-loop").performClick()
        compose.onNodeWithTag("loop-shape-TRIANGLE").performScrollTo().performClick()
        compose.onNodeWithTag("loop-FREQUENCY").performScrollTo().performTextReplacement("14,35")
        back()
        back()

        openHandbook()
        enterSearch("квадрат")
        revealEntry("quad")
        compose.onNodeWithTag("handbook-open-quad").performScrollTo().performClick()
        compose.onNodeWithTag("handbook-quad-illustration").assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-sizing").performScrollTo().performClick()

        compose.onNodeWithTag("loop-square-image").assertExists()
        compose.onNodeWithTag("loop-FREQUENCY").performScrollTo().assertTextContains("14,35")
        back()
        compose.onNodeWithTag("handbook-quad").assertExists()
    }

    @Test fun deltaCardOpensTriangleAndReturnsToTheCorrectCard() {
        start(fontScale = 2f, maxWidth = 320.dp)
        openHandbook()
        enterSearch("delta loop")
        revealEntry("delta")
        compose.onNodeWithTag("handbook-open-delta").performScrollTo().performClick()

        compose.onNodeWithTag("handbook-delta-illustration").assertIsDisplayed()
        compose.onNodeWithTag("handbook-delta-cebik-feed").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-sizing").performScrollTo().performClick()
        compose.onNodeWithTag("loop-triangle-image").assertExists()
        back()
        compose.onNodeWithTag("handbook-delta").assertExists()
        back()
        assertRestoredSearch("delta loop")
    }

    @Test fun hb9cvCardOpensTheCalculatorAndReturnsToTheCatalog() {
        start(fontScale = 2f, maxWidth = 320.dp)
        openHandbook()
        enterSearch("hb9cv")
        revealEntry("hb9cv")
        compose.onNodeWithTag("handbook-open-hb9cv").performScrollTo().performClick()

        compose.onNodeWithTag("handbook-hb9cv-illustration").assertIsDisplayed()
        compose.onNodeWithTag("handbook-book-source").performScrollTo().assertTextContains("23.1.2", substring = true)
        compose.onNodeWithTag("handbook-hb9cv-aerial").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-sizing").performScrollTo().performClick()
        compose.onNodeWithTag("hb9cv-screen").assertIsDisplayed()
        back()
        compose.onNodeWithTag("handbook-hb9cv").assertExists()
        back()
        assertRestoredSearch("hb9cv")
    }

    @Test fun yagiCardReturnsFromItsCalculatorAndKeepsTheSearch() {
        start(fontScale = 2f, maxWidth = 320.dp)
        openHandbook()
        enterSearch("волновой канал")
        revealEntry("yagi")
        compose.onNodeWithTag("handbook-open-yagi").performScrollTo().performClick()

        compose.onNodeWithTag("handbook-yagi-illustration").assertIsDisplayed()
        compose.onNodeWithTag("handbook-yagi-original").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-sizing").performScrollTo().performClick()
        compose.onNodeWithTag("yagi-calculator").assertIsDisplayed()
        back()
        compose.onNodeWithTag("handbook-yagi").assertExists()
        back()
        assertRestoredSearch("волновой канал")
    }

    @Test fun invertedVCardReturnsFromItsGeometryCalculator() {
        start(fontScale = 2f, maxWidth = 320.dp)
        openHandbook()
        enterSearch("наклонный диполь")
        revealEntry("inverted-v")
        compose.onNodeWithTag("handbook-open-inverted-v").performScrollTo().performClick()

        compose.onNodeWithTag("handbook-inverted-v-illustration").assertIsDisplayed()
        compose.onNodeWithTag("handbook-inverted-patterns").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-sizing").performScrollTo().performClick()
        compose.onNodeWithTag("inverted-v-screen").assertIsDisplayed()
        back()
        compose.onNodeWithTag("handbook-inverted-v").assertExists()
        back()
        assertRestoredSearch("наклонный диполь")
    }

    @Test fun moxonCardReturnsFromItsCalculator() {
        start(fontScale = 2f, maxWidth = 320.dp)
        openHandbook()
        enterSearch("моксон")
        revealEntry("moxon")
        compose.onNodeWithTag("handbook-open-moxon").performScrollTo().performClick()

        compose.onNodeWithTag("handbook-moxon-illustration").assertIsDisplayed()
        compose.onNodeWithTag("handbook-moxon-review").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-sizing").performScrollTo().performClick()
        compose.onNodeWithTag("moxon-screen").assertIsDisplayed()
        back()
        compose.onNodeWithTag("handbook-moxon").assertExists()
        back()
        assertRestoredSearch("моксон")
    }

    @Test fun filteredHaloHasOneFamilyAndReturnsFromItsCalculator() {
        start(fontScale = 2f, maxWidth = 320.dp)
        openHandbook()
        val wireHeading = compose.onNodeWithText("Диполи и проволочные (", substring = true)
        val verticalHeading = compose.onNodeWithText("Вертикальные и шлейфовые (", substring = true)
        val list = compose.onNodeWithTag("antenna-handbook")
        list.performScrollToKey(R.string.handbook_wire)
        wireHeading.assertExists()
        list.performScrollToKey(R.string.handbook_vertical)
        verticalHeading.assertExists()
        list.performScrollToKey("filters")

        enterSearch("Halo CB")
        list.performScrollToKey(R.string.handbook_wire)
        wireHeading.assertExists()
        verticalHeading.assertDoesNotExist()
        compose.onNodeWithTag("handbook-open-dipole").assertDoesNotExist()
        revealEntry("halo")
        compose.onNodeWithTag("handbook-open-halo").performScrollTo().performClick()
        compose.onNodeWithTag("handbook-halo-illustration").assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-sizing").performScrollTo().performClick()
        compose.onNodeWithTag("halo-cb-screen").assertIsDisplayed()
        back()
        compose.onNodeWithTag("handbook-halo").assertExists()
        back()
        assertRestoredSearch("Halo CB")
        list.performScrollToKey(R.string.handbook_wire)
        wireHeading.assertExists()
        verticalHeading.assertDoesNotExist()
    }

    @Test fun w3dzzAliasOpensTheTrapCardAndReturnsFromItsCalculator() {
        start(fontScale = 2f, maxWidth = 320.dp)
        openHandbook()
        enterSearch("W3DZZ")
        revealEntry("trap")
        compose.onNodeWithTag("handbook-open-trap").performScrollTo().performClick()
        compose.onNodeWithTag("handbook-trap-illustration").assertIsDisplayed()
        compose.onNodeWithTag("handbook-trap-original").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-sizing").performScrollTo().performClick()
        compose.onNodeWithTag("trap-dipole-screen").assertIsDisplayed()
        back()
        compose.onNodeWithTag("handbook-trap").assertExists()
        back()
        assertRestoredSearch("W3DZZ")
    }

    @Test fun beverageAppearsForReceptionAndIsExcludedForTransmission() {
        start(fontScale = 2f, maxWidth = 320.dp)
        openHandbook()
        enterSearch("beverage")
        val entry = compose.onNodeWithTag("handbook-open-beverage")
        revealEntry("beverage")
        entry.assertExists()
        compose.onNodeWithTag("antenna-handbook").performScrollToKey("filters")

        compose.onNodeWithText("Любое назначение").performScrollTo().performClick()
        compose.onNodeWithText("Передача").performClick()
        entry.assertDoesNotExist()
        compose.onNodeWithTag("antenna-handbook").performScrollToKey("empty")
        compose.onNodeWithTag("handbook-empty").assertExists()

        compose.onNodeWithText("Передача").performScrollTo().performClick()
        compose.onNodeWithText("Прием").performClick()
        revealEntry("beverage")
        entry.performScrollTo().performClick()
        compose.onNodeWithTag("handbook-beverage-illustration").assertIsDisplayed()
        compose.onNodeWithTag("handbook-open-sizing").assertDoesNotExist()
    }

    private fun enterSearch(query: String) {
        val search = compose.onNodeWithTag("handbook-search")
        search.performTextReplacement(query)
        search.performImeAction()
    }

    private fun assertRestoredSearch(query: String) {
        compose.onNodeWithTag("antenna-handbook").performScrollToKey("filters")
        compose.onNodeWithTag("handbook-search").assertTextContains(query)
    }

    private fun revealEntry(id: String) {
        compose.onNodeWithTag("antenna-handbook").performScrollToKey("antenna-$id")
    }

    private fun openHandbook() {
        selectSection(Section.TOOLS)
        compose.onNodeWithTag("open-antenna-handbook").performScrollTo().performClick()
    }
}
