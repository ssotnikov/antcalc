package local.antenna.calculator

import android.os.Bundle
import android.graphics.drawable.ColorDrawable
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.SideEffect
import android.app.UiModeManager
import android.os.Build
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import local.antenna.calculator.ui.calculatorColors
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import local.antenna.calculator.journal.JournalViewModel
import local.antenna.calculator.measurements.MeasurementViewModel
import local.antenna.calculator.state.*
import local.antenna.calculator.ui.CalculatorApp
import local.antenna.calculator.update.LocalPrepareForUpdate

class MainActivity : ComponentActivity() {
    private lateinit var calculator: CalculatorViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        val container = application as CalculatorApplication
        calculator = ViewModelProvider(this, viewModelFactory {
            initializer { CalculatorViewModel(container.settingsRepository, createSavedStateHandle(), container.persistenceScope) }
        })[CalculatorViewModel::class.java]
        val journal = ViewModelProvider(this, viewModelFactory {
            initializer { JournalViewModel(container.projectsRepository) }
        })[JournalViewModel::class.java]
        val measurements = ViewModelProvider(this, viewModelFactory {
            initializer { MeasurementViewModel(container.measurementStorage) }
        })[MeasurementViewModel::class.java]
        splash.setKeepOnScreenCondition { calculator.state.value.loading }
        setContent {
            val state by calculator.state.collectAsState()
            val theme = if (state.loading) AppTheme.SYSTEM else state.draft.settings.theme
            val surface = calculatorColors(theme).surface
            val dark = surface.luminance() < 0.5f
            LaunchedEffect(state.loading, theme) {
                if (!state.loading && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    // Persist the splash mode for the next process start. AUTO clears the app override.
                    getSystemService(UiModeManager::class.java)?.setApplicationNightMode(when (theme) {
                        AppTheme.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
                        AppTheme.LIGHT -> UiModeManager.MODE_NIGHT_NO
                        AppTheme.DARK -> UiModeManager.MODE_NIGHT_YES
                    })
                }
            }
            SideEffect {
                window.setBackgroundDrawable(ColorDrawable(surface.toArgb()))
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(0xE6FFFFFF.toInt(), 0x80101D26.toInt()) { dark },
                )
            }
            CompositionLocalProvider(
                LocalActivity provides this@MainActivity,
                LocalActivityResultRegistryOwner provides this@MainActivity,
                LocalPrepareForUpdate provides {
                    !journal.state.value.busy && calculator.persistBeforeUpdate() && !journal.state.value.busy
                },
            ) {
                CalculatorApp(state, calculator::onEvent, journal, measurements) { calculator.state.value }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (BuildConfig.COUNT_ANDROID_LAUNCH && !BuildConfig.DEBUG) {
            val context = applicationContext
            lifecycleScope.launch(Dispatchers.IO) { DailyLaunchCount.record(context) }
        }
    }

    override fun onStop() {
        super.onStop()
        calculator.onEvent(CalculatorEvent.Background)
    }
}

