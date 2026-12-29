package local.antenna.calculator.nec

import kotlin.math.roundToLong
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import local.antenna.calculator.core.layout.GroundPlaneResult
import local.antenna.calculator.core.sizing.SizingInput
import local.antenna.calculator.core.sizing.calculateSizing
import local.antenna.calculator.core.units.Frequency
import local.antenna.calculator.state.GroundPlaneDraft
import local.antenna.calculator.state.GroundPlaneField
import local.antenna.calculator.state.GroundPlaneMode
import org.junit.Assert.*
import org.junit.Test

class VerticalNecTest {
    private val sizing = calculateSizing(SizingInput(Frequency.ofHertz(145_000_000L)))
    private val whip = VerticalModel.whip(sizing)
    private val layout = GroundPlaneDraft().result() as GroundPlaneResult.Layout
    private val gp = VerticalModel.groundPlane(layout, whip.centerHz)

    private fun validate(
        model: VerticalModel = whip, diameter: String = "8", from: String = "137,75", to: String = "152.25",
    ) = VerticalNec.validate(model, diameter, from, to)

    @Test fun physicalDimensionsPassThroughWithoutASecondCorrection() {
        assertEquals(491.039370862, whip.whipMeters * 1000, 1e-9)
        assertEquals(982.078741724, sizing.dipoleTotalMeters * 1000, 1e-9)
        assertFalse(whip.groundPlane)
        assertTrue(gp.groundPlane)
        assertEquals(whip.whipMeters, gp.whipMeters, 0.0)
        assertEquals(whip.whipMeters, gp.radialMeters, 0.0)
        assertEquals(450, gp.angleTenths)
        val higher = GroundPlaneDraft().edit(GroundPlaneField.HEIGHT, "3").result() as GroundPlaneResult.Layout
        assertEquals(1.0, higher.endHeightMeters - layout.endHeightMeters, 1e-12)
        assertEquals(gp, VerticalModel.groundPlane(higher, whip.centerHz))

        val manual = GroundPlaneDraft(mode = GroundPlaneMode.MANUAL)
            .edit(GroundPlaneField.WHIP, "0.499").edit(GroundPlaneField.RADIAL, "0,53")
        val estimate = checkNotNull(manual.estimatedFundamentalHertz()).roundToLong()
        val actual = VerticalModel.groundPlane(manual.result() as GroundPlaneResult.Layout, estimate)
        assertEquals(VerticalModel(.499, estimate, .53, 450), actual)
        val low = manual.edit(GroundPlaneField.HEIGHT, "0")
        assertEquals(GroundPlaneResult.RadialsBelowGround, low.result())
        assertEquals(GroundPlaneResult.RadialsOverlap, low.edit(GroundPlaneField.ANGLE, "90").result())
        val touching = low.edit(GroundPlaneField.ANGLE, "0").result() as GroundPlaneResult.Layout
        assertEquals(0.0, touching.endHeightMeters, 0.0)
        assertNotNull(validate(VerticalModel.groundPlane(touching, estimate)).request)
    }

    @Test fun wholeHertzIntervalsRoundPerPointAndIncludeBothLimits() {
        assertEquals(137_750_000L..152_250_000L, VerticalNec.defaults(whip.centerHz))
        assertEquals(100_000L..105_000L, VerticalNec.defaults(100_000L))
        assertEquals(5_700_000_000L..6_000_000_000L, VerticalNec.defaults(6_000_000_000L))
        val grid = checkNotNull(validate().request).frequenciesHz
        assertEquals((0..20).map { 137_750_000L + it * 725_000L }, grid)
        val narrow = checkNotNull(validate(from = "0,100000", to = "0.100021").request).frequenciesHz
        assertEquals(21, narrow.distinct().size)
        assertEquals(100_011L, narrow[10])
        assertEquals(100_021L, narrow.last())
        val high = validate(VerticalModel(.012, 6_000_000_000L), "0,2", "5999.99998", "6000")
        assertEquals((5_999_999_980L..6_000_000_000L).toList(), high.request?.frequenciesHz)
    }

    @Test fun invalidFieldsNeverStartASweep() {
        for (d in listOf("", "8.", "0", "-1", "nan", "1e10", "0".repeat(33))) {
            assertEquals(VerticalIssue.DIAMETER, validate(diameter = d).issue)
        }
        assertEquals(VerticalIssue.FROM, validate(from = "0.099999").issue)
        assertEquals(VerticalIssue.FROM, validate(from = "1.0000001").issue)
        assertEquals(VerticalIssue.TO, validate(to = "6000.000001").issue)
        assertEquals(VerticalIssue.RANGE, validate(from = "145", to = "145.000019").issue)
        assertEquals(VerticalIssue.RANGE, validate(from = "150", to = "140").issue)
        assertEquals(VerticalIssue.MODEL, validate(whip.copy(whipMeters = Double.NaN)).issue)
        assertEquals(VerticalIssue.MODEL, validate(gp.copy(angleTenths = 900)).issue)
        assertEquals(VerticalIssue.MODEL, validate(gp.copy(radialMeters = Double.POSITIVE_INFINITY)).issue)
        assertEquals(VerticalIssue.OVERLAP, validate(gp.copy(angleTenths = 899)).issue)
        assertEquals(VerticalIssue.SEGMENTATION, validate(whip.copy(whipMeters = 100.0)).issue)
        assertEquals(VerticalIssue.SEGMENTATION, validate(gp, "15").issue)
        assertEquals(VerticalIssue.REFINEMENT, validate(gp, "14").issue)
    }

    @Test fun equalRadialsAndSharedJunctionKeepBothMeshesPhysical() {
        val single = checkNotNull(validate().request)
        assertEquals(VerticalMesh(11), single.coarse)
        assertEquals(VerticalMesh(21), single.fine)
        for (angle in listOf(0, 300, 450)) {
            val request = checkNotNull(validate(gp.copy(angleTenths = angle)).request)
            assertEquals(VerticalMesh(11, 11), request.coarse)
            assertEquals(55, request.coarse.total)
            assertEquals(VerticalMesh(19, 19), request.fine)
            assertEquals(95, request.fine.total)
        }
        val asymmetric = checkNotNull(validate(gp.copy(radialMeters = 1.4)).request)
        assertNotEquals(asymmetric.coarse.radial, asymmetric.coarse.whip)
        assertEquals(asymmetric.fine.whip + 4 * asymmetric.fine.radial, asymmetric.fine.total)
        assertTrue(asymmetric.fine.total <= 241)
        val short = VerticalModel.whip(calculateSizing(SizingInput(Frequency.ofHertz(430_000_000L))))
        assertEquals(VerticalIssue.SEGMENTATION, validate(short, "8", "408.5", "451.5").issue)
        assertNotNull(validate(short, "4", "408.5", "451.5").request)
    }

    private fun sample(frequency: Long, x: Double, swr: Double = 2.0) =
        VerticalPoint(frequency, 50.0, x, swr, listOf(null, 3.0))

    @Test fun zeroCrossingsAreSeparateFromMinimaAndNeverBridgeGaps() {
        val trace = listOf(
            sample(100, -1.0), sample(102, 0.0), sample(104, 1.0), sample(106, -3.0),
            null, sample(110, 1.0), sample(112, 0.0), sample(114, -0.0), sample(116, 0.0),
        )
        assertEquals(listOf(
            VerticalResonance(112.0, 116.0), VerticalResonance(104.5, interpolated = true),
            VerticalResonance(102.0),
        ), verticalResonances(trace, 115))
        assertTrue(verticalResonances(listOf(sample(100, 1.0), sample(101, 2.0)), 100).isEmpty())
    }

    @Test fun tiedMinimaPreferTheNearestThenTheLowerFrequencyWithoutDisplayRounding() {
        val request = checkNotNull(validate().request)
        val trace = request.frequenciesHz.mapIndexed { i, f ->
            sample(f, 1.0, if (i in listOf(0, 9, 11)) 1.01 else 1.010001)
        }
        val sweep = VerticalSweep(request, trace, trace)
        assertEquals(10, sweep.initialIndex)
        assertEquals(listOf(0, 9, 11), sweep.minimumIndices)
        assertEquals(9, sweep.minimumIndex)
        assertTrue(sweep.resonances.isEmpty())
        val edge = sweep.copy(request = request.copy(model = whip.copy(centerHz = 100_000L)))
        assertEquals(0, edge.minimumIndex)
        assertEquals(0, edge.initialIndex)
    }

    private fun raw(r: Double = 50.0, x: Double = 0.0) = doubleArrayOf(r, x) + DoubleArray(19) { it.toDouble() }

    @Test fun distinguishesInfiniteSwrAndAxialNullFromMalformedOutput() {
        val point = checkNotNull(decodeVerticalPoint(false, 145_000_000L, raw(0.0, 3.0)))
        assertTrue(point.swr.isInfinite())
        assertNull(point.gainDbi.first())
        assertEquals(18, point.peakIndex)
        assertEquals(0, point.elevation(point.peakIndex))
        assertEquals(90, point.elevation(0))
        assertNull(decodeVerticalPoint(true, 1L, raw()))
        assertNull(decodeVerticalPoint(false, 1L, raw(-1.0)))
        assertNull(decodeVerticalPoint(false, 1L, raw(x = Double.NaN)))
        assertNull(decodeVerticalPoint(false, 1L, raw().apply { this[5] = Double.POSITIVE_INFINITY }))
        assertNull(decodeVerticalPoint(false, 1L, raw().apply { fill(-999.99, 2) }))
    }

    @Test fun interruptedAndInvalidResultsAreDiscardedAndNextRunStillWorks() = runBlocking {
        val request = checkNotNull(validate().request)
        val progress = mutableListOf<Int>()
        val job = launch {
            var n = 0
            runVerticalSweep(request, { progress += it }) { _, _ ->
                if (++n == 3) cancel()
                raw()
            }
            fail("A late response escaped cancellation")
        }
        job.join()
        assertTrue(job.isCancelled)
        assertEquals(listOf(1, 2), progress)
        assertNull(runVerticalSweep(request, {}) { _, _ -> null })
        assertNull(runVerticalSweep(request, {}) { mesh, _ -> if (mesh == request.fine) doubleArrayOf(1.0) else raw() })
        progress.clear()
        val result = checkNotNull(runVerticalSweep(request, { progress += it }) { _, _ -> raw() })
        assertEquals((1..42).toList(), progress)
        assertEquals(request.frequenciesHz, result.base.map { it.frequencyHz })
        assertEquals(request.frequenciesHz, result.refined.map { it.frequencyHz })
    }
}
