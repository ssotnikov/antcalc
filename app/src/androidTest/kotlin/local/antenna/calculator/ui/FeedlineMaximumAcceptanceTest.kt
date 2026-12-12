package local.antenna.calculator.ui

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import java.io.File
import local.antenna.calculator.MainActivity
import local.antenna.calculator.R
import local.antenna.calculator.state.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class FeedlineMaximumAcceptanceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private lateinit var model: CalculatorViewModel

    private fun prepare(language: AppLanguage = AppLanguage.RUSSIAN, theme: AppTheme = AppTheme.DARK,
        draft: FeedlineDraft = FeedlineDraft(profileId = null, frequency = "150", attenuation = "6,3",
            attenuationHertz = 150_000_000, task = FeedlineTask.MAXIMUM_LENGTH, length = "11", power = "100")) {
        compose.runOnUiThread { model = ViewModelProvider(compose.activity)[CalculatorViewModel::class.java] }
        compose.waitUntil(15000) { !model.state.value.loading && compose.activity.hasWindowFocus() }
        compose.runOnIdle {
            model.onEvent(CalculatorEvent.Settings(model.state.value.draft.settings.copy(
                section = Section.TOOLS, language = language, theme = theme)))
            model.onEvent(CalculatorEvent.Feedline(draft))
        }
        compose.onNodeWithTag("nav-TOOLS").performClick()
        compose.onNodeWithTag("open-feedline").performScrollTo().performClick()
    }

    @Test fun limitsConnectionsCopyAndRecreationUseCurrentInputs() {
        prepare()
        val maximum = compose.onNodeWithTag("feedline-max-length")
        maximum.performScrollTo().assertTextContains("47,61", substring = true)
        compose.onNodeWithTag("feedline-allowed-loss").performScrollTo().performTextReplacement("2")
        compose.onNodeWithTag("feedline-connection-loss").performScrollTo().performTextReplacement("0,4")
        maximum.performScrollTo().assertTextContains("25,39", substring = true)
        compose.onNodeWithTag("feedline-copy").performScrollTo().performClick()
        compose.runOnIdle {
            val clipboard = compose.activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val copied = clipboard.primaryClip!!.getItemAt(0).coerceToText(compose.activity).toString()
            assertTrue(copied.contains("25,39"))
            assertTrue(copied.contains("0,4"))
            assertTrue(copied.contains("Допустимые потери"))
        }
        compose.onNodeWithTag("feedline-frequency").performScrollTo().performTextReplacement("450")
        compose.onNodeWithTag("feedline-copy").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithTag("feedline-attenuation").performScrollTo().performTextReplacement("12,1")
        maximum.performScrollTo().assertTextContains("13,22", substring = true)
        compose.onNodeWithTag("feedline-copy").performScrollTo().assertIsEnabled()
        compose.activityRule.scenario.recreate()
        maximum.performScrollTo().assertTextContains("13,22", substring = true)
        compose.onNodeWithTag("feedline-details").performScrollTo().performClick()
        compose.onNodeWithTag("feedline-limit-definitions").performScrollTo().assertExists()
        compose.onNodeWithText("Aдоп —", substring = true, useUnmergedTree = true).assertExists()
    }

    @Test fun noFiniteLengthAndImpossibleAllowanceAreDifferentStates() {
        prepare()
        compose.onNodeWithTag("feedline-attenuation").performScrollTo().performTextReplacement("0")
        compose.onNodeWithTag("feedline-max-length").performScrollTo()
            .assertTextContains("Конечного предела", substring = true)
        compose.onNodeWithTag("feedline-connection-loss").performScrollTo().performTextReplacement("4")
        compose.onNodeWithTag("feedline-limit-error").performScrollTo().assertExists()
        compose.onNodeWithTag("feedline-max-length").assertDoesNotExist()
        compose.onNodeWithTag("feedline-copy").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithTag("feedline-connection-loss").performScrollTo().performTextReplacement("3")
        compose.onNodeWithTag("feedline-attenuation").performScrollTo().performTextReplacement("10")
        compose.onNodeWithTag("feedline-max-length").performScrollTo().assertTextContains("0 м", substring = true)
        compose.onNodeWithTag("feedline-allowed-loss").performScrollTo().performTextClearance()
        compose.onNodeWithTag("feedline-result").assertDoesNotExist()
    }

    @Test fun illustrationsAndModeSwitchKeepDraftsSeparate() {
        prepare()
        val guide = compose.onNodeWithTag("open-tool-guide")
        val taskPicker = compose.onNodeWithTag("feedline-task")
        val maximumModel = compose.onNodeWithText("Оценка по затуханию", substring = true, useUnmergedTree = true)
        val lossModel = compose.onNodeWithText("Модель согласованной линии.", substring = true, useUnmergedTree = true)
        fun assertModelUnderGuide(model: SemanticsNodeInteraction) {
            model.performScrollTo().assertIsDisplayed()
            val modelBounds = model.getUnclippedBoundsInRoot()
            assertTrue(guide.getUnclippedBoundsInRoot().bottom <= modelBounds.top)
            assertTrue(modelBounds.bottom < taskPicker.getUnclippedBoundsInRoot().top)
        }
        assertModelUnderGuide(maximumModel)
        lossModel.assertDoesNotExist()
        val heading = compose.onNodeWithTag("feedline-result-heading")
        val values = compose.onNodeWithTag("feedline-result")
        val power = compose.onNodeWithTag("feedline-power")
        for (view in listOf("CABLE", "LINK", "CHART")) {
            val choice = compose.onNodeWithTag("feedline-illustration-$view").performScrollTo().performClick()
            choice.assertIsSelected()
            val illustration = compose.onNodeWithTag(
                if (view == "CABLE") "feedline-diagram-length" else "feedline-limit-illustration"
            )
            assertTrue(power.getUnclippedBoundsInRoot().bottom < heading.getUnclippedBoundsInRoot().top)
            assertTrue(heading.getUnclippedBoundsInRoot().bottom < choice.getUnclippedBoundsInRoot().top)
            assertTrue(choice.getUnclippedBoundsInRoot().bottom < illustration.getUnclippedBoundsInRoot().top)
            assertTrue(illustration.getUnclippedBoundsInRoot().bottom < values.getUnclippedBoundsInRoot().top)
        }
        selectTask(FeedlineTask.LOSS)
        assertModelUnderGuide(lossModel)
        maximumModel.assertDoesNotExist()
        compose.onNodeWithTag("feedline-length").performScrollTo().assertTextContains("11")
        compose.onNodeWithTag("feedline-allowed-loss").assertDoesNotExist()
        compose.onNodeWithTag("feedline-illustration-CHART").assertDoesNotExist()
        heading.performScrollTo()
        val explanation = compose.onNodeWithText("Согласованная линия.", substring = true, useUnmergedTree = true)
        assertTrue(power.getUnclippedBoundsInRoot().bottom < heading.getUnclippedBoundsInRoot().top)
        assertTrue(heading.getUnclippedBoundsInRoot().bottom < explanation.getUnclippedBoundsInRoot().top)
        assertTrue(explanation.getUnclippedBoundsInRoot().bottom < values.getUnclippedBoundsInRoot().top)
        selectTask(FeedlineTask.MAXIMUM_LENGTH)
        compose.onNodeWithTag("feedline-allowed-loss").performScrollTo().assertTextContains("3")
        compose.onNodeWithTag("feedline-max-length").performScrollTo().assertTextContains("47,61", substring = true)
    }

    @Test fun capturesGuideInBothLanguagesAndThemes() {
        for (language in listOf(AppLanguage.RUSSIAN, AppLanguage.ENGLISH)) {
            for (theme in listOf(AppTheme.DARK, AppTheme.LIGHT)) {
                prepare(language, theme)
                val value = if (language == AppLanguage.RUSSIAN) "47,61" else "47.61"
                compose.onNodeWithTag("feedline-max-length").performScrollTo().assertTextContains(value, substring = true)
                capture("${language.name}-${theme.name}-maximum-result")
                if (compose.onAllNodesWithTag("feedline-limit-definitions").fetchSemanticsNodes().isEmpty()) {
                    compose.onNodeWithTag("feedline-details").performScrollTo().performClick()
                }
                compose.onNodeWithTag("feedline-limit-definitions").performScrollTo().assertExists()
                capture("${language.name}-${theme.name}-definitions")
                compose.onNodeWithTag("screen-title").performClick()
                compose.waitForIdle()
                compose.onNodeWithTag("feedline-task").assertIsDisplayed()
                compose.onNodeWithTag("feedline-illustration-CHART").assertIsNotDisplayed()
                compose.onNodeWithTag("feedline-limit-illustration").performScrollTo().assertIsDisplayed()
                capture("${language.name}-${theme.name}-maximum")
                selectTask(FeedlineTask.LOSS)
                compose.onNodeWithTag("feedline-result-heading").performScrollTo()
                capture("${language.name}-${theme.name}-loss")
            }
        }
    }


    @Test fun mismatchRequiresCurrentInputsAndCopiesTheCurrentBalance() {
        prepare(draft = FeedlineDraft(profileId = null, frequency = "145", length = "100",
            power = "100", attenuation = "0,8", attenuationHertz = 145_000_000))
        selectTask(FeedlineTask.MISMATCH_LOSS)
        val swr = compose.onNodeWithTag("feedline-load-swr")
        val copy = compose.onNodeWithTag("feedline-copy")
        val result = compose.onNodeWithTag("feedline-result")
        copy.performScrollTo().assertIsNotEnabled()
        swr.performScrollTo().performTextReplacement("3")
        result.performScrollTo()
        compose.onNodeWithText("1,225 дБ", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("75,43 Вт", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag("feedline-frequency").performScrollTo().performTextReplacement("146")
        result.assertDoesNotExist()
        compose.onNodeWithTag("feedline-confirm-load-swr").performScrollTo().performClick()
        result.assertDoesNotExist()
        copy.performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText("Подтвердить затухание").performScrollTo().performClick()
        copy.performScrollTo().performClick()
        compose.runOnIdle {
            val clipboard = compose.activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val copied = clipboard.primaryClip!!.getItemAt(0).coerceToText(compose.activity).toString()
            for (expected in listOf("146", "1,225 дБ", "75,43 Вт")) assertTrue(copied.contains(expected))
        }
        compose.activityRule.scenario.recreate()
        compose.waitUntil(15000) { !model.state.value.loading && compose.activity.hasWindowFocus() }
        compose.onNodeWithText("75,43 Вт", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("feedline-power").performScrollTo().performTextClearance()
        result.performScrollTo()
        compose.onNodeWithText("75,43 Вт", useUnmergedTree = true).assertDoesNotExist()
        swr.performScrollTo().performTextReplacement("0,8")
        result.assertDoesNotExist()
    }


    @Test fun mismatchOnlyUsesConfirmedCatalogFrequency() {
        prepare(draft = FeedlineDraft(frequency = "145", length = "11", power = "3",
            task = FeedlineTask.MISMATCH_LOSS, loadSwr = "3", loadSwrHertz = 145_000_000))
        compose.onNodeWithTag("feedline-profile").performScrollTo().performClick()
        compose.onNodeWithText("Radiolab RG-213 C/U", useUnmergedTree = true).performClick()
        val result = compose.onNodeWithTag("feedline-result")
        val copy = compose.onNodeWithTag("feedline-copy")
        result.assertDoesNotExist()
        copy.performScrollTo().assertIsNotEnabled()
        compose.onNodeWithTag("feedline-use-preview-frequency").performScrollTo().performClick()
        compose.onNodeWithTag("feedline-frequency").performScrollTo().assertTextContains("150", substring = true)
        result.assertDoesNotExist()
        compose.onNodeWithTag("feedline-confirm-load-swr").performScrollTo().performClick()
        copy.performScrollTo().assertIsEnabled()
    }

    @Test fun capturesMismatchGuideInBothLanguages() {
        for (language in listOf(AppLanguage.RUSSIAN, AppLanguage.ENGLISH)) {
            prepare(language, draft = FeedlineDraft(profileId = null, frequency = "145", length = "100",
                power = "100", attenuation = "0,8", attenuationHertz = 145_000_000,
                task = FeedlineTask.MISMATCH_LOSS, loadSwr = "3", loadSwrHertz = 145_000_000))
            compose.onNodeWithTag("feedline-result").performScrollTo()
            val expected = if (language == AppLanguage.RUSSIAN) "75,43 Вт" else "75.43 W"
            compose.onNodeWithText(expected, useUnmergedTree = true).assertExists()
            capture(language.name + "-mismatch")
        }
    }

    private fun selectTask(task: FeedlineTask) {
        compose.onNodeWithTag("feedline-task").performScrollTo().performClick()
        compose.onNodeWithTag("feedline-task-${task.name}").performClick()
    }

    private fun capture(name: String) {
        val target = File(compose.activity.getExternalFilesDir(null), "feedline-limit-guide").apply { mkdirs() }
        File(target, "$name.png").outputStream().use {
            compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
