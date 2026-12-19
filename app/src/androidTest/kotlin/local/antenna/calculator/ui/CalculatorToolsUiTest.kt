package local.antenna.calculator.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsActions
import local.antenna.calculator.state.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class CalculatorToolsUiTest : CalculatorUiFixture() {
    @Test fun lengthTableOpensFromToolsAndShowsOneBandAtATime() {
        start(maxWidth = androidx.compose.ui.unit.Dp(320f))
        openToolsSection()
        compose.onNodeWithTag("open-length-table").performScrollTo().performClick()
        compose.onNodeWithTag("length-band-40").performScrollTo().performClick()
        compose.onNodeWithText("40\u00a0м · 7,0\u00a0МГц").assertExists()
        compose.onNodeWithText("Inverted V 90°, каждое плечо").assertExists()
        compose.onNodeWithTag("length-band-70").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithText("40\u00a0м · 7,0\u00a0МГц").assertDoesNotExist()
        compose.onNodeWithText("70\u00a0см · 432,0\u00a0МГц").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("length-band-70").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("length-details").assertDoesNotExist()
        back()
        compose.onNodeWithTag("open-length-table").assertExists()
    }

    @Test fun lengthTableEnglishUnitsAndLargeText() {
        val draft = CalculatorDraft.defaults()
        start(draft.copy(settings = draft.settings.copy(language = AppLanguage.ENGLISH)), fontScale = 1.5f)
        openToolsSection()
        compose.onNodeWithTag("open-length-table").performScrollTo().performClick()
        compose.onNodeWithTag("length-band-20").performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithText("20\u00a0m · 14.0\u00a0MHz").assertExists()
        compose.onNodeWithText("90° inverted V, each leg").assertExists()
    }

    @Test fun vehicleMarkersAndDropdownStayInSyncWithIncompleteMeasurements() {
        val draft = CalculatorDraft.defaults()
        start(draft.copy(settings = draft.settings.copy(language = AppLanguage.ENGLISH)))
        openToolsSection()
        compose.onNodeWithTag("open-additional-tools").performScrollTo().performClick()
        compose.onNodeWithTag("open-mobile-antenna-placement").performScrollTo().performClick()
        compose.onNodeWithTag("mount-marker-0").performScrollTo().performClick()
        compose.onNodeWithTag("mount-option-1").performClick()
        compose.onNodeWithTag("mount-marker-0").assertIsSelected()
        compose.onNodeWithTag("mount-dropdown").assertTextContains("Roof center · Magnetic")
        compose.onNodeWithTag("mount-marker-3").performClick()
        compose.onNodeWithTag("mount-marker-3").assertIsSelected()
        compose.onNodeWithTag("mount-option-5").performClick()
        compose.onNodeWithTag("mount-dropdown").assertTextContains("Middle rear window · On glass")
        compose.onNodeWithTag("mount-marker-4").performClick()
        compose.onNodeWithTag("mount-marker-4").assertIsSelected()
        compose.onNodeWithTag("mount-option-9").performClick()
        compose.onNodeWithTag("mount-dropdown").assertTextContains("Trunk · Permanent")
        compose.onNodeWithText("Level difference", substring = true).assertDoesNotExist()
        compose.onNodeWithTag("mount-reference").performScrollTo().performTextReplacement("-85")
        compose.onNodeWithTag("mount-measured").performScrollTo().performTextReplacement("-88")
        compose.onNodeWithText("Level difference", substring = true).assertExists()
        compose.onNodeWithTag("mount-dropdown").performScrollTo().performClick()
        compose.onNodeWithTag("mount-option-2").performClick()
        compose.onNodeWithTag("mount-marker-1").assertIsSelected()
        compose.onNodeWithText("Level difference", substring = true).assertDoesNotExist()
    }

    @Test fun nijChartsUseTheirOwnFrequenciesAndKeepManualMeasurements() {
        val draft = CalculatorDraft.defaults()
        start(draft.copy(settings = draft.settings.copy(language = AppLanguage.ENGLISH)))
        openToolsSection()
        compose.onNodeWithTag("open-additional-tools").performScrollTo().performClick()
        compose.onNodeWithTag("open-mobile-antenna-placement").performScrollTo().performClick()
        compose.onNodeWithTag("mount-reference").performScrollTo().performTextReplacement("-85")
        compose.onNodeWithTag("mount-tab-nij").performScrollTo().performClick()
        compose.onNodeWithTag("nij-band-150").assertIsSelected()
        compose.onNodeWithTag("mount-reference").assertDoesNotExist()
        compose.onNodeWithTag("nij-chart").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("−1.6 / −1.3 dB", substring = true).assertExists()
        compose.onNodeWithTag("nij-band-460").performScrollTo().performClick()
        compose.onNodeWithText("+6.2 / +6.7 dB", substring = true).assertExists()
        compose.onNodeWithTag("nij-equipment").performScrollTo().performClick()
        compose.onNodeWithTag("nij-equipment-1").performClick()
        compose.onNodeWithText("+5.9 / +6.1 dB", substring = true).assertExists()
        compose.onNodeWithTag("nij-mount-b").performScrollTo().performClick()
        compose.onNodeWithTag("nij-mount-b-0").performClick()
        compose.onAllNodes(hasText("+5.9 / +6.1 dB", substring = true) and
            hasAnyAncestor(hasTestTag("nij-readout"))).assertCountEquals(2)
        compose.onNodeWithTag("mount-tab-manual").performScrollTo().performClick()
        compose.onNodeWithTag("mount-band-145").assertIsSelected()
        compose.onNodeWithTag("mount-reference").performScrollTo().assertTextContains("-85")
        compose.onNodeWithTag("mount-band-430").performScrollTo().performClick()
        compose.onNodeWithTag("mount-band-430").assertIsSelected()
        compose.onNodeWithTag("mount-tab-nij").performScrollTo().performClick()
        compose.onNodeWithTag("nij-band-460").assertIsSelected()
        compose.onNodeWithTag("nij-equipment").assertTextContains("Without lights and siren")
    }

    @Test fun larsenGuidesOpenAndReturnToCatalog() {
        val draft = CalculatorDraft.defaults()
        start(draft.copy(settings = draft.settings.copy(language = AppLanguage.ENGLISH)))
        openToolsSection()
        compose.onNodeWithTag("open-additional-tools").performScrollTo().performClick()
        compose.onNodeWithTag("open-mobile-antenna-placement").performScrollTo().performClick()
        compose.onNodeWithTag("mount-guide-mounting").assertDoesNotExist()
        compose.onNodeWithTag("mount-band-800").performClick()
        compose.onNodeWithTag("mount-guide-mounting").performScrollTo().performClick()
        compose.onNodeWithText("Mirror bracket").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("mount-guide-roof").performScrollTo().performClick()
        compose.onNodeWithText("107 cm", substring = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("mount-open-radiation-guide").performScrollTo().performClick()
        compose.onNodeWithTag("handbook-vehicle-radiation-guide").assertExists()
        compose.onNodeWithText("Quarter-wave whip").performScrollTo().assertIsDisplayed()
        back()
        compose.onNodeWithTag("mount-band-800").assertIsSelected()
        compose.onNodeWithTag("mount-guide-roof").assertExists()
    }

    @Test fun rcGraphScaleReturnsWhenTimeShrinksAndPreservesShortTimePrecision() {
        val draft = CalculatorDraft.defaults()
        start(draft.copy(settings = draft.settings.copy(language = AppLanguage.ENGLISH)))
        openToolsSection()
        compose.onNodeWithTag("open-additional-tools").performScrollTo().performClick()
        compose.onNodeWithTag("open-rc-chain").performScrollTo().performClick()
        val time = compose.onNodeWithTag("rc-time")
        time.performScrollTo().performTextReplacement("600")
        compose.onNodeWithTag("rc-range").assertTextContains("Time from 0 to 600 s")
        compose.onNodeWithTag("rc-reset-scale").performScrollTo().performClick()
        compose.onNodeWithTag("rc-answer").assertTextContains("5 V after 600 s")
        compose.onNodeWithTag("rc-range").assertTextContains("Time from 0 to 5 s")
        time.performScrollTo().performTextReplacement("1")
        compose.onNodeWithTag("rc-range").assertTextContains("Time from 0 to 5 s")
        compose.onNodeWithContentDescription("Resistance").performScrollTo().performTextReplacement("0.01")
        compose.onNodeWithTag("rc-sample-1").performScrollTo().performClick()
        compose.onNodeWithTag("rc-slider").performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) {
            it(0.25f)
        }
        compose.onNodeWithTag("rc-answer").assertTextContains("3.567 V after 1.25 ms")
    }

    @Test fun haloOpensWithRussianPercentHint() {
        assertHaloPercentHint(AppLanguage.RUSSIAN, "2% больше")
    }

    @Test fun haloOpensWithEnglishPercentHint() {
        assertHaloPercentHint(AppLanguage.ENGLISH, "2% longer")
    }

    private fun assertHaloPercentHint(language: AppLanguage, hint: String) {
        val draft = CalculatorDraft.defaults()
        start(draft.copy(settings = draft.settings.copy(language = language)))
        openToolsSection()
        compose.onNodeWithTag("open-antenna-parameter-tools").performScrollTo().performClick()
        compose.scrollToAntennaTool("open-halo").performClick()
        compose.onNodeWithTag("halo-cb-screen").assertExists()
        compose.onNodeWithText(hint, substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test fun jPoleCableExampleReturnsToConstructionVariants() {
        start()
        compose.onNodeWithTag("nav-TOOLS").performClick()
        compose.onNodeWithTag("open-antenna-parameter-tools").performScrollTo().performClick()
        compose.scrollToAntennaTool("open-jpole").performClick()
        compose.onNodeWithText("Варианты конструкции", substring = true).performScrollTo().performClick()
        compose.onNodeWithText("Длина кабеля").performScrollTo().performClick()
        compose.onNodeWithTag("cable-copy").assertExists()
        back()
        compose.onNodeWithTag("screen-title").assertTextContains("J-антенна")
        compose.onNodeWithText("Длина кабеля").assertIsDisplayed()
    }

    @Test fun cableEnglishDarkLargeTextKeepsActionsReachable() {
        val draft = CalculatorDraft.defaults()
        start(draft.copy(settings = draft.settings.copy(language = AppLanguage.ENGLISH, theme = AppTheme.DARK)), fontScale = 2f)
        openToolsSection()
        compose.onNodeWithTag("open-cable").performScrollTo().performClick()
        compose.onNodeWithTag("cable-vf-reciprocal").assertDoesNotExist()
        compose.onNodeWithTag("cable-copy").performScrollTo().assertIsEnabled()
        compose.onNodeWithTag("cable-details").performScrollTo().performClick()
        compose.onNodeWithText("One wavelength").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Phase velocity equals cable velocity factor times the speed of light in vacuum.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("back").performClick()
        compose.onNodeWithTag("open-matching").performScrollTo().assertExists()
    }

    @Test fun cableRussianLightLargeTextKeepsInputsReachable() {
        val draft = CalculatorDraft.defaults()
        start(draft.copy(settings = draft.settings.copy(language = AppLanguage.RUSSIAN, theme = AppTheme.LIGHT)), fontScale = 2f)
        openToolsSection()
        compose.onNodeWithTag("open-cable").performScrollTo().performClick()
        compose.onNodeWithText("Длина кабеля").assertIsDisplayed()
        compose.onNodeWithTag("cable-VELOCITY").performScrollTo().assertTextContains("0,66")
        compose.onNodeWithTag("cable-vf-reciprocal").performScrollTo().assertIsDisplayed()
            .assertTextContains("VF = 1/Kу", substring = true)
        compose.onNodeWithTag("cable-copy").performScrollTo().assertIsEnabled()
        compose.onNodeWithTag("cable-diagram").performScrollTo().assertIsDisplayed()
    }

    @Test fun matchingToolsKeepCalculatorDraftAndRejectStaleResults() {
        start()
        compose.onNodeWithTag("field-SIZING_FREQUENCY").performTextReplacement("146,")
        compose.onNodeWithTag("nav-TOOLS").performClick()
        compose.onNodeWithTag("open-matching").performClick()
        compose.onNodeWithTag("matching-SWR").assertTextContains("2")
        compose.onNodeWithTag("matching-SWR").performTextReplacement("0")
        compose.onNodeWithTag("matching-copy").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithTag("matching-SWR").performScrollTo().performTextReplacement("2")
        compose.onNodeWithTag("matching-copy").performScrollTo().assertIsEnabled()
        compose.onNodeWithTag("nav-SIZING").performClick()
        compose.onNodeWithTag("field-SIZING_FREQUENCY").assertTextContains("146,")
    }

    @Test fun matchingImpedanceAndMagnitudeHaveIndependentInputs() {
        start()
        compose.onNodeWithTag("nav-TOOLS").performClick()
        compose.onNodeWithTag("open-matching").performClick()
        fun chooseMode(mode: String) {
            compose.onNodeWithTag("matching-mode").performScrollTo().performClick()
            compose.onNodeWithTag("matching-mode-$mode").performClick()
        }
        compose.onNodeWithText("КСВ 2 : 1").assertIsDisplayed()
        compose.onNodeWithTag("matching-SWR").performTextReplacement("3")
        compose.onNodeWithText("КСВ 3 : 1").assertIsDisplayed()
        compose.onNodeWithTag("matching-SWR").performTextReplacement("3,")
        compose.onNodeWithText("КСВ 3 : 1").assertDoesNotExist()
        chooseMode("IMPEDANCE")
        compose.onNodeWithTag("matching-REACTANCE").performTextReplacement("-50")
        compose.onNodeWithText("Zₗ = 100 − j50 Ом · Z₀ = 50 Ом").assertExists()
        compose.onNodeWithTag("matching-copy").performScrollTo().assertIsEnabled()
        chooseMode("SWR")
        compose.onNodeWithTag("matching-SWR").assertTextContains("3,")
        compose.onNodeWithTag("matching-copy").performScrollTo().assertIsNotEnabled()
        chooseMode("GAMMA")
        compose.onNodeWithTag("matching-GAMMA").performTextReplacement("1")
        compose.onNodeWithText("|Γ| = 1").assertExists()
        compose.onNodeWithText("∞ : 1").assertExists()
    }

    @Test fun matchingLargeFontEnglishAndDetailsRemainReachable() {
        val draft = CalculatorDraft.defaults()
        start(draft.copy(settings = draft.settings.copy(language = AppLanguage.ENGLISH)), fontScale = 2f)
        openToolsSection()
        compose.onNodeWithTag("open-matching").performScrollTo().performClick()
        compose.onNodeWithTag("matching-copy").performScrollTo().assertIsEnabled()
        compose.onNodeWithTag("matching-details").performScrollTo().performClick()
        compose.onNodeWithText("Mismatch loss (ML)").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Power balance at an SWR of 2:1").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("back").performClick()
        compose.onNodeWithTag("open-matching").assertExists()
    }
}
