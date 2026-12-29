package local.antenna.calculator.ui

import androidx.lifecycle.SavedStateHandle
import kotlin.coroutines.Continuation
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import local.antenna.calculator.nec.*
import local.antenna.calculator.state.GroundPlaneDraft
import local.antenna.calculator.state.GroundPlaneField
import local.antenna.calculator.state.GroundPlaneMode
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VerticalCheckViewModelTest {
    private val source = checkNotNull(GroundPlaneDraft().verticalModel())
    private val saved = SavedStateHandle()

    @Before fun setup() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun reset() = Dispatchers.resetMain()

    private fun answer(request: VerticalRequest): VerticalSweep {
        val samples = request.frequenciesHz.map {
            VerticalPoint(it, 50.0, 0.0, 1.0, List(if (request.model.groundPlane) 37 else 19) { 0.0 })
        }
        return VerticalSweep(request, samples, samples)
    }

    @Test fun cancelAndRetryIgnoreLateProgressAndLateAnswersEvenForIdenticalRequests() = runTest {
        val pending = mutableListOf<Continuation<VerticalSweep?>>()
        val updates = mutableListOf<(Int) -> Unit>()
        val check = VerticalCheckViewModel(saved, { true }) { _, progress ->
            updates.add(progress)
            suspendCoroutine { pending.add(it) }
        }
        check.bind(source)
        val request = checkNotNull(check.validation.request)
        check.runCheck()
        check.runCheck()
        assertEquals(1, pending.size)
        updates[0](3)
        assertEquals(3, check.progress)
        check.cancel()
        check.runCheck()
        updates[0](40)
        assertEquals(0, check.progress)
        val result = answer(request)
        pending[1].resume(result)
        pending[0].resume(answer(request))
        assertSame(result, check.result)
        assertEquals(VerticalTab.SWEEP, check.tab)
        check.runCheck()
        check.edit(check.fields.copy(from = "140,0"))
        pending[2].resume(result)
        assertNull(check.result)
        assertNull(check.progress)
        assertEquals(VerticalTab.PARAMETERS, check.tab)
    }

    @Test fun changeOnlyHeightKeepsResultAndProcessRestartKeepsOnlyInputs() = runTest {
        var calls = 0
        val check = VerticalCheckViewModel(saved, { true }) { request, _ -> calls++; answer(request) }
        check.bind(source)
        check.edit(VerticalFields("4", "140,0", "150.000001"))
        check.runCheck()
        val result = checkNotNull(check.result)
        check.select(9)
        check.show(VerticalTab.PATTERN)
        check.bind(checkNotNull(GroundPlaneDraft().edit(GroundPlaneField.HEIGHT, "3").verticalModel()))
        assertSame(result, check.result)
        assertEquals(9, check.selectedIndex)
        assertEquals(VerticalTab.PATTERN, check.tab)
        val restored = VerticalCheckViewModel(saved, { true }) { _, _ -> error("no automatic run") }
        restored.bind(source)
        assertEquals(check.fields, restored.fields)
        assertNull(restored.result)
        assertEquals(VerticalTab.PARAMETERS, restored.tab)
        check.bind(source.copy(angleTenths = 300))
        assertNull(check.result)
        assertEquals(1, calls)
    }

    @Test fun manualLayoutUsesExactWiresAndNeverReappliesShortening() {
        val draft = GroundPlaneDraft(mode = GroundPlaneMode.MANUAL)
            .edit(GroundPlaneField.WHIP, "0.4999123")
            .edit(GroundPlaneField.RADIAL, "0,50124")
            .edit(GroundPlaneField.WHIP_FACTOR, "0.9")
        val model = checkNotNull(draft.verticalModel())
        assertEquals(.4999123, model.whipMeters, 1e-12)
        assertEquals(.50124, model.radialMeters, 1e-12)
        assertEquals(299792458.0 * .9 / (4 * .4999123), model.centerHz.toDouble(), .5)
        assertNull(draft.edit(GroundPlaneField.HEIGHT, "0").verticalModel())
        assertNull(draft.edit(GroundPlaneField.WHIP_FACTOR, "").verticalModel())
        assertNull(draft.edit(GroundPlaneField.ANGLE, "90").verticalModel())
        assertNotNull(draft.edit(GroundPlaneField.ANGLE, "0").edit(GroundPlaneField.HEIGHT, "0").verticalModel())
    }

    @Test fun libraryAndSolverFailuresAreDistinctAndRecoverable() = runTest {
        var available = false
        var attempted = false
        val check = VerticalCheckViewModel(saved, { available }) { request, _ ->
            if (attempted) answer(request) else { attempted = true; null }
        }
        check.bind(source)
        check.runCheck()
        assertEquals(VerticalFailure.LIBRARY, check.failure)
        assertFalse(attempted)
        available = true
        check.runCheck()
        assertEquals(VerticalFailure.SOLVER, check.failure)
        assertNull(check.result)
        check.runCheck()
        assertNotNull(check.result)
        assertNull(check.failure)
    }
}
