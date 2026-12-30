package local.antenna.calculator.update

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import local.antenna.calculator.update.RuStoreUpdateController.State
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RuStoreUpdateControllerTest {
    @Test
    fun declinedOfferUsesFreshRequestAfterCooldown() = runTest {
        val fixture = Fixture(backgroundScope)
        val controller = fixture.controller()
        controller.foreground()
        runCurrent()
        assertEquals(State.OFFER, controller.state.value)
        controller.offerDownload()
        controller.offerDownload()
        runCurrent()
        assertEquals(State.IDLE, controller.state.value)
        assertEquals(1, fixture.sdk.downloads)
        assertEquals(1, fixture.sdk.removals)
        val restarted = fixture.controller()
        restarted.foreground()
        runCurrent()
        assertEquals(3, fixture.sdk.checks)
        fixture.time += 24 * 60 * 60 * 1000L
        restarted.foreground()
        runCurrent()
        restarted.offerDownload()
        runCurrent()
        assertEquals(5, fixture.sdk.checks)
        assertEquals(2, fixture.sdk.downloads)
    }

    @Test
    fun restoredDownloadAndInstallationRequireConfirmationAndSavedData() = runTest {
        val fixture = Fixture(backgroundScope)
        fixture.sdk.acceptDownload = true
        val initial = fixture.controller()
        initial.foreground()
        runCurrent()
        initial.offerDownload()
        runCurrent()
        assertEquals(State.DOWNLOADING, initial.state.value)
        assertTrue(fixture.history.active)
        initial.close()

        fixture.sdk.status = DownloadStatus.RUNNING
        val restarted = fixture.controller()
        restarted.foreground()
        runCurrent()
        assertEquals(State.DOWNLOADING, restarted.state.value)
        assertEquals(1, fixture.sdk.downloads)
        fixture.sdk.report(DownloadStatus.READY)
        runCurrent()
        assertEquals(State.READY, restarted.state.value)
        assertEquals(0, fixture.sdk.installations)
        restarted.postpone()
        restarted.background()
        restarted.foreground()
        runCurrent()
        assertEquals(State.IDLE, restarted.state.value)

        restarted.background()
        restarted.foreground()
        runCurrent()
        assertEquals(State.IDLE, restarted.state.value)
        restarted.manual()
        runCurrent()
        assertEquals(State.READY, restarted.state.value)
        restarted.install(prepare = { false }, stillEligible = { true })
        runCurrent()
        assertEquals(0, fixture.sdk.installations)
        assertEquals(State.SAVE_FAILED, restarted.state.value)
        restarted.manual()
        runCurrent()
        assertEquals(State.READY, restarted.state.value)
        restarted.install(prepare = { true }, stillEligible = { true })
        restarted.install(prepare = { true }, stillEligible = { true })
        runCurrent()
        assertEquals(1, fixture.sdk.installations)
        assertEquals(State.READY, restarted.state.value)
        assertEquals(null, fixture.history.declinedAt)
        assertTrue(fixture.history.active)
    }

    @Test
    fun unknownAndInterruptedDownloadsClearTheAttempt() = runTest {
        for (status in listOf(DownloadStatus.IDLE, DownloadStatus.INTERRUPTED, DownloadStatus.FAILED)) {
            val fixture = Fixture(backgroundScope)
            fixture.history = RuStoreUpdateHistory(active = true)
            fixture.sdk.available = false
            fixture.sdk.status = status
            val controller = fixture.controller()
            controller.foreground()
            runCurrent()
            assertEquals(State.IDLE, controller.state.value)
            assertFalse(fixture.history.active)
            assertEquals(0, fixture.sdk.downloads)
        }
    }

    @Test
    fun unavailableStoreDoesNotShowAnOffer() = runTest {
        val fixture = Fixture(backgroundScope)
        fixture.sdk.unavailable = true
        val controller = fixture.controller()
        controller.foreground()
        runCurrent()
        controller.foreground()
        runCurrent()
        assertEquals(State.IDLE, controller.state.value)
        assertEquals(1, fixture.sdk.checks)
        assertFalse(fixture.history.active)
    }

    @Test
    fun offlineLaunchWaitsForValidatedNetworkAndChecksOnce() = runTest {
        val fixture = Fixture(backgroundScope)
        fixture.sdk.available = false
        val controller = fixture.controller()
        controller.foreground(false)
        controller.manual()
        runCurrent()
        assertEquals(State.OFFLINE, controller.state.value)
        assertEquals(0, fixture.sdk.checks)
        controller.networkChanged(true)
        runCurrent()
        assertEquals(State.CURRENT, controller.state.value)
        controller.background()
        controller.foreground()
        runCurrent()
        assertEquals(1, fixture.sdk.checks)
    }

    @Test
    fun failedCheckRetriesOnceAfterOneMinute() = runTest {
        val fixture = Fixture(backgroundScope)
        fixture.sdk.unavailable = true
        fixture.controller().foreground()
        testScheduler.advanceTimeBy(59_999)
        assertEquals(1, fixture.sdk.checks)
        testScheduler.advanceTimeBy(120_000)
        assertEquals(2, fixture.sdk.checks)
    }

    @Test
    fun newVersionBypassesDeferralAndRequiresFreshConsent() = runTest {
        val fixture = Fixture(backgroundScope)
        val controller = fixture.controller()
        controller.foreground()
        runCurrent()
        controller.postpone()
        fixture.sdk.version++
        val restarted = fixture.controller()
        restarted.foreground()
        runCurrent()
        assertEquals(State.OFFER, restarted.state.value)
        fixture.sdk.version++
        restarted.offerDownload()
        runCurrent()
        assertEquals(0, fixture.sdk.downloads)
        assertEquals(State.OFFER, restarted.state.value)
    }

    @Test
    fun hidingProgressDoesNotSuppressReadiness() = runTest {
        val fixture = Fixture(backgroundScope)
        fixture.sdk.status = DownloadStatus.RUNNING
        val controller = fixture.controller()
        controller.foreground()
        runCurrent()
        controller.postpone()
        fixture.sdk.report(DownloadStatus.RUNNING)
        runCurrent()
        assertEquals(State.IDLE, controller.state.value)
        fixture.sdk.report(DownloadStatus.READY)
        runCurrent()
        assertEquals(State.READY, controller.state.value)
    }

    @Test
    fun noUpdateDoesNotPollOnEveryResume() = runTest {
        val fixture = Fixture(backgroundScope)
        fixture.sdk.available = false
        val controller = fixture.controller()
        repeat(3) {
            controller.foreground()
            runCurrent()
            controller.background()
        }
        assertEquals(1, fixture.sdk.checks)
    }

    @Test
    fun changedStatusPreventsStaleInstall() = runTest {
        val fixture = Fixture(backgroundScope)
        fixture.sdk.status = DownloadStatus.READY
        val controller = fixture.controller()
        controller.foreground()
        runCurrent()
        fixture.sdk.status = DownloadStatus.RUNNING
        controller.install({ error("Must not save") }, { true })
        runCurrent()
        assertEquals(State.DOWNLOADING, controller.state.value)
        assertEquals(0, fixture.sdk.installations)
    }

    @Test
    fun manualRequestJoinsStartupCheckAndGetsFeedback() = runTest {
        val fixture = Fixture(backgroundScope)
        fixture.sdk.available = false
        val controller = fixture.controller()
        controller.foreground()
        controller.manual()
        assertEquals(State.CHECKING, controller.state.value)
        runCurrent()
        assertEquals(State.CURRENT, controller.state.value)
        assertEquals(1, fixture.sdk.checks)
    }

    @Test
    fun missingInstallCallbackRechecksWithoutRetryingInstallation() = runTest {
        val f = Fixture(backgroundScope)
        f.sdk.status = DownloadStatus.READY
        f.sdk.onInstall = { awaitCancellation() }
        val c = f.controller()
        c.foreground()
        runCurrent()
        c.install({ true }, { true })
        runCurrent()
        assertEquals(1, f.sdk.installations)
        testScheduler.advanceTimeBy(30_001)
        assertEquals(State.READY, c.state.value)
        assertEquals(null, f.history.declinedAt)
        assertEquals(1, f.sdk.installations)
    }

    @Test
    fun resumeOrManualCheckCanRecoverWhileInstallCallbackIsPending() = runTest {
        for (manual in listOf(false, true)) {
            val f = Fixture(backgroundScope)
            f.sdk.status = DownloadStatus.READY
            f.sdk.onInstall = { awaitCancellation() }
            val c = f.controller()
            c.foreground()
            runCurrent()
            c.install({ true }, { true })
            runCurrent()
            if (manual) c.manual() else {
                c.background()
                c.foreground()
            }
            runCurrent()
            assertEquals(State.READY, c.state.value)
            assertEquals(1, f.sdk.installations)
            assertEquals(null, f.history.declinedAt)
            c.close()
        }
    }

    @Test
    fun coldStartReconcilesAChangedStatusEvenIfListenerIsSilent() = runTest {
        val f = Fixture(backgroundScope)
        f.sdk.status = DownloadStatus.READY
        f.sdk.onInstall = { f.sdk.status = DownloadStatus.INSTALLING }
        val c = f.controller()
        c.foreground()
        runCurrent()
        c.install({ true }, { true })
        runCurrent()
        assertEquals(State.INSTALLING, c.state.value)
        c.close()
        val restarted = f.controller()
        restarted.foreground()
        runCurrent()
        assertEquals(State.INSTALLING, restarted.state.value)
        f.sdk.status = DownloadStatus.READY
        testScheduler.advanceTimeBy(10_001)
        assertEquals(State.READY, restarted.state.value)
        assertEquals(null, f.history.declinedAt)
        assertEquals(1, f.sdk.installations)
    }

    @Test
    fun cancelledInstallationDoesNotDeferTheDownloadedPackage() = runTest {
        val f = Fixture(backgroundScope)
        f.sdk.status = DownloadStatus.READY
        f.sdk.onInstall = { throw UpdateAborted() }
        val c = f.controller()
        c.foreground()
        runCurrent()
        c.install({ true }, { true })
        runCurrent()
        assertEquals(State.READY, c.state.value)
        c.close()
        val restarted = f.controller()
        restarted.foreground()
        runCurrent()
        assertEquals(State.READY, restarted.state.value)
        assertEquals(1, f.sdk.installations)
    }

    @Test
    fun persistentInstallingStopsPollingAndRetainsManualRecovery() = runTest {
        val f = Fixture(backgroundScope)
        f.sdk.status = DownloadStatus.INSTALLING
        val c = f.controller()
        c.foreground()
        runCurrent()
        testScheduler.advanceTimeBy(29_999)
        assertEquals(State.INSTALLING, c.state.value)
        testScheduler.advanceTimeBy(300_000)
        assertEquals(State.RECOVERY, c.state.value)
        assertEquals(4, f.sdk.checks)
        c.manual()
        runCurrent()
        assertEquals(State.RECOVERY, c.state.value)
        f.sdk.report(DownloadStatus.READY)
        runCurrent()
        assertEquals(State.READY, c.state.value)
        assertEquals(0, f.sdk.installations)
    }

    @Test
    fun offlineAndBackgroundSuspendPollingAndResumeReconciles() = runTest {
        val f = Fixture(backgroundScope)
        f.sdk.status = DownloadStatus.INSTALLING
        val c = f.controller()
        c.foreground()
        runCurrent()
        c.background()
        testScheduler.advanceTimeBy(60_000)
        assertEquals(1, f.sdk.checks)
        c.foreground(false)
        c.manual()
        runCurrent()
        assertEquals(State.OFFLINE, c.state.value)
        f.sdk.status = DownloadStatus.READY
        c.networkChanged(true)
        runCurrent()
        assertEquals(State.READY, c.state.value)
        assertEquals(0, f.sdk.installations)
    }

    @Test
    fun installationDoesNotRegressOnLateProgressOrAnAmbiguousStatusCheck() = runTest {
        val f = Fixture(backgroundScope)
        f.sdk.status = DownloadStatus.INSTALLING
        val c = f.controller()
        c.foreground()
        runCurrent()
        f.sdk.report(DownloadStatus.RUNNING)
        runCurrent()
        assertEquals(State.INSTALLING, c.state.value)
        testScheduler.advanceTimeBy(30_001)
        assertEquals(State.RECOVERY, c.state.value)
        f.sdk.status = DownloadStatus.IDLE
        f.sdk.available = false
        c.manual()
        runCurrent()
        assertEquals(State.CURRENT, c.state.value)
    }

    @Test
    fun replayedDownloadedEventDoesNotInterruptTheInstallRequest() = runTest {
        val f = Fixture(backgroundScope)
        f.sdk.status = DownloadStatus.READY
        f.sdk.onInstall = { awaitCancellation() }
        val c = f.controller()
        c.foreground()
        runCurrent()
        c.install({ true }, { true })
        runCurrent()
        f.sdk.report(DownloadStatus.READY)
        runCurrent()
        assertEquals(State.WAITING, c.state.value)
        f.sdk.report(DownloadStatus.INSTALLING)
        runCurrent()
        assertEquals(State.INSTALLING, c.state.value)
        assertEquals(1, f.sdk.installations)
    }

    @Test
    fun readyEventSupersedesLostDownloadConsentCallback() = runTest {
        val f = Fixture(backgroundScope)
        f.sdk.onDownload = { awaitCancellation() }
        val c = f.controller()
        c.foreground()
        runCurrent()
        c.offerDownload()
        runCurrent()
        f.sdk.report(DownloadStatus.READY)
        runCurrent()
        assertEquals(State.READY, c.state.value)
        c.install({ true }, { true })
        runCurrent()
        assertEquals(1, f.sdk.installations)
    }

    @Test
    fun failedRecheckExposesRecoveryAndManualCheckRestoresReady() = runTest {
        val f = Fixture(backgroundScope)
        f.sdk.status = DownloadStatus.INSTALLING
        val c = f.controller()
        c.foreground()
        runCurrent()
        f.sdk.unavailable = true
        testScheduler.advanceTimeBy(10_001)
        assertEquals(State.RECOVERY, c.state.value)
        f.sdk.unavailable = false
        f.sdk.status = DownloadStatus.READY
        c.manual()
        runCurrent()
        assertEquals(State.READY, c.state.value)
        assertEquals(0, f.sdk.installations)
    }

    @Test
    fun coldStartWithIncompleteStoreInformationNeverRetriesInstallation() = runTest {
        for (unavailable in listOf(false, true)) {
            val f = Fixture(backgroundScope)
            f.sdk.status = DownloadStatus.READY
            f.sdk.onInstall = { awaitCancellation() }
            val first = f.controller()
            first.foreground()
            runCurrent()
            first.install({ true }, { true })
            runCurrent()
            first.close()
            f.sdk.unavailable = unavailable
            f.sdk.status = DownloadStatus.RUNNING
            val restarted = f.controller()
            restarted.foreground()
            runCurrent()
            assertEquals(State.RECOVERY, restarted.state.value)
            f.sdk.unavailable = false
            f.sdk.status = DownloadStatus.READY
            restarted.manual()
            runCurrent()
            assertEquals(State.READY, restarted.state.value)
            assertEquals(1, f.sdk.installations)
            restarted.close()
        }
    }

    @Test
    fun freshConsentOverridesLaterEvenWhenKilledBeforeTheCallback() = runTest {
        val f = Fixture(backgroundScope)
        f.sdk.status = DownloadStatus.READY
        val c = f.controller()
        c.foreground()
        runCurrent()
        c.postpone()
        c.manual()
        runCurrent()
        f.sdk.onInstall = { awaitCancellation() }
        c.install({ true }, { true })
        runCurrent()
        c.close()
        val restarted = f.controller()
        restarted.foreground()
        runCurrent()
        assertEquals(State.READY, restarted.state.value)
        assertEquals(1, f.sdk.installations)
        f.sdk.available = false
        f.sdk.status = DownloadStatus.IDLE
        restarted.manual()
        runCurrent()
        assertEquals(State.CURRENT, restarted.state.value)
        assertFalse(f.history.active)
    }

    private class Fixture(private val scope: CoroutineScope) {
        val sdk = FakeUpdates()
        var time = 100L
        var history = RuStoreUpdateHistory()

        fun controller() = RuStoreUpdateController(scope, sdk, { time }, { history }, { history = it })
    }

    private class FakeUpdates : RuStoreUpdates {
        var status = DownloadStatus.IDLE
        var acceptDownload = false
        var unavailable = false
        var available = true
        var version = 200L
        var checks = 0
        var downloads = 0
        var installations = 0
        var onInstall: suspend () -> Unit = {}
        var onDownload: suspend () -> Unit = {}
        var removals = 0
        private var listener: ((DownloadStatus, Int?) -> Unit)? = null

        override suspend fun check(): RuStoreUpdate {
            checks++
            check(!unavailable)
            var used = false
            if (!available) return RuStoreUpdate(status)
            return RuStoreUpdate(status, version) {
                check(!used)
                used = true
                downloads++
                onDownload()
                acceptDownload
            }
        }

        override suspend fun install() {
            installations++
            onInstall()
        }

        override fun observe(onStatus: (DownloadStatus, Int?) -> Unit): () -> Unit {
            check(listener == null)
            listener = onStatus
            return { listener = null; removals++ }
        }

        fun report(newStatus: DownloadStatus) {
            status = newStatus
            listener?.invoke(newStatus, null)
        }
    }
}
