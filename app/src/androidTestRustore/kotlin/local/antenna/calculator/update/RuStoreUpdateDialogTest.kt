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
    fun lightRussianDialogWaitsForMenuToCloseAndCanBePostponed() {
        show(AppLanguage.RUSSIAN, AppTheme.LIGHT)
        compose.onNodeWithTag("menu").performClick()
        completeDownload()
        compose.onNodeWithText("Обновление готово").assertDoesNotExist()
        pressBack()
        compose.onNodeWithText("Обновление готово").assertIsDisplayed()
        compose.onNodeWithText("Установить").assertIsDisplayed().assertHasClickAction()
        compose.onNodeWithText("Позже").assertIsDisplayed().assertHasClickAction().performClick()

        compose.runOnIdle {
            controller.background(changingConfiguration = true)
            controller.foreground()
        }
        compose.onNodeWithText("Обновление готово").assertDoesNotExist()
        assertEquals(0, updates.installations)

        compose.runOnIdle {
            controller.background(changingConfiguration = false)
            controller.foreground()
        }
        compose.onNodeWithText("Обновление готово").assertIsDisplayed()
    }

    @Test
    fun darkEnglishDialogWaitsForCalculatorAndInstallsOnlyAfterTap() {
        show(AppLanguage.ENGLISH, AppTheme.DARK)
        compose.onNodeWithTag("menu").performClick()
        compose.onNodeWithTag("open-settings").performClick()
        completeDownload()
        compose.onNodeWithText("Update ready").assertDoesNotExist()
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText("Update ready").assertIsDisplayed()
        compose.onNodeWithText("Later").assertIsDisplayed().assertHasClickAction()
        assertEquals(0, updates.installations)
        compose.onNodeWithText("Install").assertIsDisplayed().assertHasClickAction().performClick()
        compose.waitUntil(5_000) { updates.installations == 1 }
        compose.onNodeWithText("Update ready").assertDoesNotExist()
    }

    private fun completeDownload() {
        compose.waitUntil(5_000) { updates.listener != null }
        compose.runOnIdle { updates.completeDownload() }
    }

    private fun show(language: AppLanguage, theme: AppTheme) {
        val draft = CalculatorDraft.defaults()
        val state = CalculatorUiState(
            draft = draft.copy(settings = draft.settings.copy(language = language, theme = theme)),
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
        private var status = DownloadStatus.RUNNING
        @Volatile var listener: ((DownloadStatus) -> Unit)? = null
            private set
        @Volatile var installations = 0
            private set

        override suspend fun check() = RuStoreUpdate(status)

        override suspend fun install() {
            installations++
        }

        override fun observe(onStatus: (DownloadStatus) -> Unit): () -> Unit {
            listener = onStatus
            return { listener = null }
        }

        fun completeDownload() {
            status = DownloadStatus.READY
            checkNotNull(listener)(status)
        }
    }
}
