package local.antenna.calculator.nec

import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import local.antenna.calculator.core.sizing.SizingInput
import local.antenna.calculator.core.sizing.calculateSizing
import local.antenna.calculator.core.units.Frequency
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VerticalNecAcceptanceTest {
    private val whip = VerticalModel.whip(calculateSizing(SizingInput(Frequency.ofHertz(145_000_000L))))
    private val gp = whip.copy(radialMeters = whip.whipMeters, angleTenths = 450)

    private suspend fun runCheck(model: VerticalModel): VerticalSweep {
        val request = checkNotNull(VerticalNec.validate(model, "8", "137.75", "152.25").request)
        val progress = mutableListOf<Int>()
        val sweep = checkNotNull(VerticalNec.sweep(request) { progress += it })
        assertEquals((1..42).toList(), progress)
        assertEquals(request.frequenciesHz, sweep.base.map { it.frequencyHz })
        assertEquals(request.frequenciesHz, sweep.refined.map { it.frequencyHz })
        assertEquals(10, sweep.initialIndex)
        return sweep
    }

    // Desktop OpenNEC reference, 145 MHz, k = 0.95, 8 mm round wires, EX on segment 1.
    @Test fun verticalSweepsMatchIndependentDecks() = runBlocking {
        assertTrue(OpenNec.available)
        val single = runCheck(whip)
        val wire = single.base[10]
        assertEquals(37.34694, wire.resistance, .01)
        assertEquals(4.95432, wire.reactance, .01)
        assertEquals(1.36776, wire.swr, .001)
        assertEquals(19, wire.gainDbi.size)
        assertNull(wire.gainDbi.first())
        assertEquals(0, wire.elevation(wire.peakIndex))
        assertEquals(5.15104, checkNotNull(wire.gainDbi[18]), .05)
        assertEquals(143.16998, single.resonances.single().fromHz / 1e6, .005)
        assertEquals(145_000_000L, single.base[single.minimumIndex].frequencyHz)

        val four = runCheck(gp)
        val point = four.base[10]
        assertEquals(53.54551, point.resistance, .01)
        assertEquals(15.26663, point.reactance, .01)
        assertEquals(1.35223, point.swr, .001)
        assertEquals(37, point.gainDbi.size)
        assertNull(point.gainDbi.first())
        assertNull(point.gainDbi.last())
        assertEquals(-90, point.elevation(36))
        assertEquals(0, point.elevation(point.peakIndex))
        assertEquals(2.2608, checkNotNull(point.gainDbi[18]), .05)
        assertEquals(140.42481, four.resonances.single().fromHz / 1e6, .005)
        assertEquals(140_650_000L, four.base[four.minimumIndex].frequencyHz)
        assertEquals(1.02947, four.base[four.minimumIndex].swr, .001)
        assertEquals(95, four.request.fine.total)
        assertEquals(53.92395, four.refined[10].resistance, .01)
        assertEquals(15.71631, four.refined[10].reactance, .01)

        val horizontal = runCheck(gp.copy(angleTenths = 0))
        assertEquals(horizontal.base.lastIndex, horizontal.minimumIndex)
        assertEquals(2.006, horizontal.base.last().swr, .001)
        assertTrue(horizontal.resonances.single().fromHz < horizontal.base.last().frequencyHz)
    }

    @Test fun nativeBoundaryRejectsInvalidModelsAndKeepsTheNextSolveUsable() = runBlocking {
        suspend fun solve(
            groundPlane: Boolean = true, whipMeters: Double = gp.whipMeters, radials: Int = 11,
            diameter: Double = .008, tilt: Int = 300, count: Int = 11,
        ) = VerticalNative.point(groundPlane, whipMeters, gp.radialMeters, tilt, diameter, count, radials, gp.centerHz)
        assertNull(solve(groundPlane = false))
        assertNull(solve(whipMeters = Double.NaN))
        assertNull(solve(diameter = Double.POSITIVE_INFINITY))
        assertNull(solve(diameter = .016))
        assertNull(solve(tilt = 899))
        assertNull(solve(tilt = 900))
        assertNull(solve(count = 0))
        assertNull(solve(radials = 12))
        assertNull(solve(radials = Int.MAX_VALUE))
        val response = checkNotNull(solve())
        assertEquals(39, response.size)
        assertEquals(43.06747, response[0], .01)
        assertEquals(5.50753, response[1], .01)
        assertEquals(1.84954, response[2 + 18], .05)
    }
}
