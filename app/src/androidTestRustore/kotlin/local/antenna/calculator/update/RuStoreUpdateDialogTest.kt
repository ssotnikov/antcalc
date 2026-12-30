package local.antenna.calculator.update

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.espresso.Espresso.pressBack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import local.antenna.calculator.state.AppLanguage
import local.antenna.calculator.state.AppTheme
import local.antenna.calculator.state.CalculatorDraft
import local.antenna.calculator.state.CalculatorUiState
import local.antenna.calculator.ui.CalculatorApp
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RuStoreUpdateDialogTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val updates = DownloadedUpdate()
    private var history = RuStoreUpdateHistory()
    private val controller = RuStoreUpdateController(
        scope, updates, System::currentTimeMillis, { history }, { history = it },
    )

    @After
    fun stopController() {
        scope.cancel()
    }

    @Test
    fun lightRussianCardCanBePostponedAndReopenedManually() {
        show(AppLanguage.RUSSIAN, AppTheme.LIGHT)
        compose.onNodeWithTag("menu").performClick()
        completeDownload()
        compose.onNodeWithTag("update-panel").assertDoesNotExist()
        assertEquals(0, updates.installations)
        pressBack()
        compose.onNodeWithText("Обновление готово").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Установить").performScrollTo().assertIsDisplayed().assertHasClickAction()
        compose.onNodeWithText("Позже").performScrollTo().assertIsDisplayed().assertHasClickAction().performClick()

        compose.runOnIdle {
            controller.background()
            controller.foreground()
        }
        compose.onNodeWithText("Обновление готово").assertDoesNotExist()
        assertEquals(0, updates.installations)

        compose.runOnIdle {
            controller.background()
            controller.foreground()
        }
        compose.onNodeWithText("Обновление готово").assertDoesNotExist()
        compose.onNodeWithTag("menu").performClick()
        compose.onNodeWithTag("rustore-update").performScrollTo().performClick()
        compose.onNodeWithTag("update-panel").assertIsDisplayed()
        compose.onNodeWithText("Установить").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun darkEnglishCardWaitsForCalculatorAndInstallsOnlyAfterTap() {
        show(AppLanguage.ENGLISH, AppTheme.DARK)
        compose.onNodeWithTag("menu").performClick()
        compose.onNodeWithTag("open-settings").performClick()
        completeDownload()
        compose.onNodeWithText("Update ready").assertDoesNotExist()
        compose.onNodeWithTag("update-dot", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithTag("menu").performClick()
        compose.onNodeWithTag("rustore-update").performScrollTo().performClick()
        compose.onNodeWithTag("update-panel").assertIsDisplayed()
        pressBack()
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText("Update ready").assertIsDisplayed()
        compose.onNodeWithText("Later").performScrollTo().assertIsDisplayed().assertHasClickAction()
        assertEquals(0, updates.installations)
        compose.onNodeWithText("Install").performScrollTo().assertIsDisplayed().assertHasClickAction().performClick()
        compose.waitUntil(5_000) { updates.installations == 1 }
        compose.onNodeWithText("Update ready").assertDoesNotExist()
        compose.onNodeWithText("Installing update").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("install-progress").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun lightRussianRecoveryChecksOnlyStatus() {
        checkRecovery(AppLanguage.RUSSIAN, AppTheme.LIGHT, "Установить", "Проверить статус", "Открыть RuStore")
    }

    @Test
    fun darkEnglishRecoveryChecksOnlyStatus() {
        checkRecovery(AppLanguage.ENGLISH, AppTheme.DARK, "Install", "Check status", "Open RuStore")
    }

    private fun checkRecovery(
        language: AppLanguage, theme: AppTheme, install: String, checkStatus: String, store: String,
    ) {
        updates.loseStatus = true
        show(language, theme)
        completeDownload()
        compose.onNodeWithText(install).performScrollTo().performClick()
        compose.onNodeWithText(store).performScrollTo().assertIsDisplayed().assertHasClickAction()
        compose.onNodeWithText(install).assertDoesNotExist()
        compose.runOnIdle { updates.status = DownloadStatus.READY }
        compose.onNodeWithText(checkStatus).performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("update-panel").assertIsDisplayed()
        compose.onNodeWithText(install).performScrollTo().assertIsDisplayed()
        assertEquals(1, updates.installations)
        assertEquals(null, history.declinedAt)
    }

    @Test
    fun trimmingShowsOnlyBadgeUntilUserOpensPanel() {
        show(AppLanguage.RUSSIAN, AppTheme.DARK, trimming = true)
        completeDownload()
        compose.onNodeWithTag("update-card").assertDoesNotExist()
        compose.onNodeWithTag("update-dot", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithTag("menu").performClick()
        compose.onNodeWithTag("rustore-update").performScrollTo().performClick()
        compose.onNodeWithTag("update-panel").assertIsDisplayed()
        pressBack()
        compose.onNodeWithTag("update-panel").assertDoesNotExist()
        compose.onNodeWithTag("update-dot", useUnmergedTree = true).assertIsDisplayed()
        assertEquals(0, updates.installations)
    }

    @Test
    fun downloadRequiresTapAndProgressCanBeHidden() {
        updates.status = DownloadStatus.IDLE
        show(AppLanguage.ENGLISH, AppTheme.LIGHT)
        compose.onNodeWithText("Update available").assertIsDisplayed()
        assertEquals(0, updates.downloads)
        compose.onNodeWithText("Update").performScrollTo().performClick()
        compose.waitUntil(5_000) { updates.downloads == 1 }
        compose.runOnIdle { checkNotNull(updates.listener)(DownloadStatus.RUNNING, 42) }
        compose.onNodeWithText("42%").assertIsDisplayed()
        compose.onNodeWithText("Hide").performScrollTo().performClick()
        compose.onNodeWithTag("update-card").assertDoesNotExist()
        completeDownload()
        compose.onNodeWithText("Update ready").assertIsDisplayed()
        assertEquals(0, updates.installations)
    }

    private fun completeDownload() {
        compose.waitUntil(5_000) { updates.listener != null }
        compose.runOnIdle { updates.completeDownload() }
    }

    private fun show(language: AppLanguage, theme: AppTheme, trimming: Boolean = false) {
        val draft = CalculatorDraft.defaults()
        val state = CalculatorUiState(
            draft = draft.copy(settings = draft.settings.copy(language = language, theme = theme,
                section = if (trimming) local.antenna.calculator.state.Section.TRIMMING else draft.settings.section)),
            loading = false,
        )
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalActivity provides compose.activity,
                LocalActivityResultRegistryOwner provides compose.activity,
                LocalDensity provides Density(density.density, fontScale = 2f),
                LocalRuStoreUpdateController provides controller,
                LocalPrepareForUpdate provides { true },
            ) {
                CalculatorApp(state, {}) { state }
            }
        }
    }

    private class DownloadedUpdate : RuStoreUpdates {
        var status = DownloadStatus.RUNNING
        var loseStatus = false
        @Volatile var downloads = 0
        @Volatile var listener: ((DownloadStatus, Int?) -> Unit)? = null
            private set
        @Volatile var installations = 0
            private set

        override suspend fun check() = if (status == DownloadStatus.IDLE) {
            RuStoreUpdate(status) {
                downloads++
                status = DownloadStatus.RUNNING
                true
            }
        } else RuStoreUpdate(status)

        override suspend fun install() {
            installations++
            if (loseStatus) error("No reply from the store")
            status = DownloadStatus.INSTALLING
        }

        override fun observe(onStatus: (DownloadStatus, Int?) -> Unit): () -> Unit {
            listener = onStatus
            return { listener = null }
        }

        fun completeDownload() {
            status = DownloadStatus.READY
            checkNotNull(listener)(status, null)
        }
    }
}
