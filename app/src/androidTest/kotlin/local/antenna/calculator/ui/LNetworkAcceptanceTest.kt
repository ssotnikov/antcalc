package local.antenna.calculator.ui

import android.app.Activity
import android.app.Instrumentation
import android.content.ContentValues
import android.content.Intent
import android.os.Build
import android.provider.MediaStore
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import local.antenna.calculator.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LNetworkAcceptanceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun manualResultsDistinguishComponentsAndShowShuntOrientation() {
        selectLanguage("ENGLISH")
        openNetwork()
        compose.onNodeWithText("Series inductor · Shunt capacitor")
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Series capacitor · Shunt inductor")
            .performScrollTo().assertIsDisplayed()
        compose.onAllNodesWithText("Shunt on load side").assertCountEquals(2)
        compose.onNodeWithTag("l-network-examples").performScrollTo().performClick()
        compose.onNodeWithText("36 → 50 Ω, 14.15 MHz").performClick()
        compose.onAllNodesWithText("Shunt on input side").assertCountEquals(2)
        compose.onAllNodesWithTag("l-network-diagram").assertCountEquals(2)
        compose.onNodeWithTag("back").performClick()
        selectLanguage("RUSSIAN")
        openNetwork()
        compose.onNodeWithTag("l-network-examples").performScrollTo().performClick()
        compose.onNodeWithText("36 → 50 Ом, 14,15 МГц").performClick()
        compose.onNodeWithText("Катушка последовательно · Конденсатор параллельно").performScrollTo().assertIsDisplayed()
        compose.onAllNodesWithText("Шунт со стороны входа").assertCountEquals(2)
    }

    @SdkSuppress(minSdkVersion = Build.VERSION_CODES.Q)
    @Test fun transferPreservesTargetAndUsesTheSignedPointAtTheActiveReference() {
        val resolver = compose.activity.contentResolver
        val name = "l-network-" + UUID.randomUUID() + ".s1p"
        val uri = checkNotNull(resolver.insert(MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
            ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream")
            },
        ))
        val monitor = object : Instrumentation.ActivityMonitor() {
            override fun onStartActivity(intent: Intent): Instrumentation.ActivityResult? =
                if (intent.action == Intent.ACTION_OPEN_DOCUMENT)
                    Instrumentation.ActivityResult(Activity.RESULT_OK, Intent().setData(uri))
                else null
        }
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        try {
            checkNotNull(resolver.openOutputStream(uri)).use {
                it.write("# MHz S RI R 75\n145.125 0.08 -0.04\n145.75 1 0\n".toByteArray())
            }
            instrumentation.addMonitor(monitor)
            openNetwork()
            val target = compose.onNodeWithTag("l-network-field-target")
            target.performScrollTo().performTextReplacement("60")
            compose.onNodeWithTag("l-network-open-measurements").performScrollTo().performClick()
            waitFor("open-sweep-0")
            compose.onNodeWithTag("open-sweep-0").performScrollTo().performClick()
            compose.waitUntil(15_000) { compose.onAllNodesWithText(name).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("sweep-match-point").performScrollTo().performClick()
            waitFor("l-network-cancel-point")
            compose.onNodeWithTag("l-network-cancel-point").performClick()
            target.assertTextContains("60")
            compose.onNodeWithTag("l-network-field-frequency").assertTextContains("10")
            compose.onNodeWithTag("l-network-open-measurements").performScrollTo().performClick()
            compose.onNodeWithTag("sweep-match-point").performScrollTo().performClick()
            compose.onNodeWithTag("l-network-confirm-point").performClick()
            target.assertTextContains("60")
            compose.onNodeWithTag("l-network-field-frequency").assertTextContains("145.125")
            fun input(key: String): Double = compose.onNodeWithTag("l-network-field-" + key)
                .fetchSemanticsNode().config[SemanticsProperties.EditableText].text.toDouble()
            val denominator = 0.92 * 0.92 + 0.04 * 0.04
            assertEquals(75.0 * (1.0 - 0.08 * 0.08 - 0.04 * 0.04) / denominator, input("resistance"), 1e-10)
            assertEquals(150.0 * -0.04 / denominator, input("reactance"), 1e-10)
            val source = compose.onNodeWithTag("l-network-source").performScrollTo()
            source.assertTextContains("75", substring = true)
            source.assertTextContains("− j", substring = true)
            source.assertTextContains(name, substring = true)
            source.assert(hasText("Unspecified", substring = true) or hasText("Не указана", substring = true))
            compose.activityRule.scenario.recreate()
            waitFor("l-network-source")
            target.assertTextContains("60")
            compose.onNodeWithTag("l-network-open-measurements").performScrollTo().performClick()
            compose.onNode(hasContentDescription("Next frequency") or hasContentDescription("Следующая частота"))
                .performScrollTo().performClick()
            compose.onNodeWithTag("sweep-match-point").performScrollTo().performClick()
            compose.onNodeWithTag("measurement-screen").assertExists()
            compose.onNodeWithTag("l-network-confirm-point").assertDoesNotExist()
        } finally {
            instrumentation.removeMonitor(monitor)
            resolver.delete(uri, null, null)
        }
    }

    private fun openNetwork() {
        waitFor("nav-TOOLS")
        compose.onNodeWithTag("nav-TOOLS").performClick()
        compose.onNodeWithTag("open-l-network").performScrollTo().performClick()
        waitFor("l-network")
    }

    private fun selectLanguage(language: String) {
        waitFor("menu")
        compose.onNodeWithTag("menu").performClick()
        compose.onNodeWithTag("open-settings").performClick()
        compose.onNodeWithTag("language-" + language).performScrollTo().performClick()
        compose.onNodeWithTag("back").performClick()
    }

    private fun waitFor(tag: String) {
        compose.waitUntil(15_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    }
}
