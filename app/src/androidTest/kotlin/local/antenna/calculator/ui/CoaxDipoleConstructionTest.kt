package local.antenna.calculator.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.UUID
import kotlinx.coroutines.runBlocking
import local.antenna.calculator.CalculatorApplication
import local.antenna.calculator.MainActivity
import local.antenna.calculator.core.trimming.AntennaType
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CoaxDipoleConstructionTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun displaysBothAuthorSwrRegionsAndKeepsTheSelectedBand() {
        openGuide()
        scrollTo("coax-section-TUNE").performClick()
        scrollTo("coax-smith-toggle").performClick()
        scrollTo("coax-smith-145").assertIsSelected()
        scrollTo("coax-smith-chart").assert(
            hasContentDescription("SWR 1.15–1.20", substring = true) or
                hasContentDescription("КСВ 1,15–1,20", substring = true),
        )
        scrollTo("coax-smith-433").performClick().assertIsSelected()
        scrollTo("coax-smith-zoom").performClick().assertIsSelected()
        scrollTo("coax-smith-chart").assert(
            hasContentDescription("SWR below 2.5", substring = true) or hasContentDescription("КСВ ниже 2,5", substring = true),
        )
        compose.activityRule.scenario.recreate()
        waitFor("coax-guide")
        scrollTo("coax-smith-433").assertIsSelected()
        scrollTo("coax-smith-zoom").assertIsSelected()
    }

    @Test fun opensToolsAndReturnsToTheExpandedTuningSection() {
        openGuide()
        scrollTo("coax-section-TUNE").performClick()
        scrollTo("coax-guide-open-measurements").performClick()
        compose.onNodeWithTag("measurement-screen").assertExists()
        back()
        compose.onNodeWithTag("coax-guide-open-measurements").assertExists()
        scrollTo("coax-guide-open-feedline").performClick()
        compose.onNodeWithTag("feedline-scroll").assertExists()
        back()
        compose.onNodeWithTag("coax-guide-open-feedline").assertExists()
        back()
        compose.onNodeWithTag("open-construction-yagi").assertExists()
        compose.onNodeWithTag("open-construction-coax-dipole").assertExists()
    }

    @Test fun addsBothBandsAndReferenceDimensionsToAProjectAndReopensTheGuide() {
        openGuide()
        scrollTo("coax-guide-add-to-project").performClick()
        compose.onNodeWithTag("project-transfer-create").performSemanticsAction(SemanticsActions.OnClick)
        val name = "Coax " + UUID.randomUUID().toString().take(6)
        compose.onNodeWithTag("project-transfer-name").performScrollTo().performTextReplacement(name)
        compose.onNodeWithTag("project-transfer-save-new").assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitFor("coax-guide")

        val app = compose.activity.application as CalculatorApplication
        val project = runBlocking { app.projectsRepository.read().single { it.title == name } }
        assertEquals(AntennaType.COAX_DIPOLE, project.antennaType)
        val record = project.records.single()
        val snapshot = requireNotNull(record.calculation)
        assertEquals(listOf(145_000_000.0, 433_000_000.0), snapshot.inputs.map { it.value })
        assertEquals(0.457, snapshot.outputs.single { it.key == "unshielded_length" }.value, 0.0)
        assertEquals(0.447, snapshot.outputs.single { it.key == "shielded_length" }.value, 0.0)

        repeat(2) { back() }
        compose.onNodeWithTag("open-journal").performScrollTo().performClick()
        val projectRow = hasTestTag("journal-project") and hasText(name)
        compose.onNodeWithTag("journal-projects").performScrollToNode(projectRow)
        compose.onNode(projectRow).performSemanticsAction(SemanticsActions.OnClick)
        waitFor("journal-history")
        val recordRow = hasText(record.title) and hasClickAction()
        compose.onNodeWithTag("journal-history").performScrollToNode(recordRow)
        compose.onAllNodes(recordRow).onFirst().performSemanticsAction(SemanticsActions.OnClick)
        waitFor("journal-record-details")
        compose.onNodeWithTag("journal-open-calculator").performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitFor("coax-guide")
        back()
        compose.onNodeWithTag("journal-record-details").assertExists()
    }

    private fun openGuide() {
        waitFor("nav-TOOLS")
        compose.onNodeWithTag("nav-TOOLS").performClick()
        compose.onNodeWithTag("open-antenna-construction").performScrollTo().performClick()
        compose.onNodeWithTag("antenna-construction-tools").performScrollToNode(hasTestTag("open-construction-coax-dipole"))
        val alias = hasText("Так же известный как Бомж-Диполь") or hasText("Also known as the Hobo Dipole")
        compose.onNodeWithTag("open-construction-coax-dipole").assert(alias)
        compose.onNodeWithTag("open-construction-coax-dipole").performClick()
        compose.onNode(alias).assertExists()
    }

    private fun scrollTo(tag: String): SemanticsNodeInteraction {
        compose.onNodeWithTag("coax-guide").performScrollToNode(hasTestTag(tag))
        return compose.onNodeWithTag(tag)
    }

    private fun back() = compose.onNodeWithTag("back").performClick()

    private fun waitFor(tag: String) {
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
