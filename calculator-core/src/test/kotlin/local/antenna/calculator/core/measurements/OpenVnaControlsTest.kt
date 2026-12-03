package local.antenna.calculator.core.measurements

import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assume.assumeNotNull
import org.junit.Test

class OpenVnaControlsTest {
    @Test fun exactCommonFrequenciesAndSignedChanges() {
        val before = parse("# MHz S RI R 50\n144 .9 0\n145 0 .5\n146 0 -.5\n147 0 0")
        val after = parse("# kHz S RI R 50\n145000 0 0\n145500 .95 0\n146000 .2 0\n147000 .6 0")
        val comparison = requireNotNull(compareMeasuredSweeps(before, after, 144e6..147e6, true))

        assertEquals(listOf(145e6, 146e6, 147e6), comparison.changes.map { it.hertz })
        assertPeak(comparison.before, 145e6, 3.0)
        assertPeak(comparison.after, 147e6, 4.0)
        assertEquals(1.0, comparison.deltaMaximumSwr!!, TOLERANCE)
        assertEquals(45.0, comparison.changes[1].resistance!!, TOLERANCE)
        assertEquals(40.0, comparison.changes[1].reactance!!, TOLERANCE)
        assertEquals(-40.0, comparison.changes[0].reactance!!, TOLERANCE)
        assertPeak(before.measuredSwrMaximum(145e6..147e6)!!, 145e6, 3.0)
    }

    @Test fun missingSamplesAndIncompatibleReference() {
        val before = parse("# MHz S RI R 50\n145 0 0\n147 0 0")
        val shifted = parse("# MHz S RI R 50\n146 0 0\n148 0 0")
        assertNull(compareMeasuredSweeps(before, shifted, 145e6..147e6, true))
        assertNull(compareMeasuredSweeps(before, before, 145e6..147e6, false))
        assertNull(compareMeasuredSweeps(before, before.copy(referenceOhms = 75.0), 145e6..147e6, true))
        assertNull(before.measuredSwrMaximum(145.5e6..146.5e6))
    }

    @Test fun aigaPublishedVhfTrace() {
        val trace = original("aiga-vhf", "994724eab4d7f0a540688fdadd993f48305bff4ed9da45aaa4c63ec42baa06c0")
        assertGrid(trace, 101, 130e6, 160e6, .3e6)
        val sample = trace.points.single { it.hertz == 145e6 }
        val (r, x) = sample.impedance(trace.referenceOhms)!!
        assertEquals(49.614422, r, TOLERANCE)
        assertEquals(5.337139, x, TOLERANCE)
        assertEquals(1.113362, sample.swr!!, TOLERANCE)
        val band = 143e6..147e6
        assertEquals(13, trace.points.count { it.hertz in band })
        assertPeak(trace.measuredSwrMaximum(band)!!, 146.8e6, 1.177239)
    }

    @Test fun ioannidisPublishedPair() {
        val a = original("ioannidis-a", "2785ceffd25d28192128a5169d5087475d2bdf05826a166d8ad299599bdffdfb")
        val b = original("ioannidis-b", "b7d7c575fb503031203f2e8768faf55fe83db6b0ef10ab31aba456ee6e690003")
        assertGrid(a, 101, 100e6, 190e6, .9e6)
        assertGrid(b, 101, 160e6, 310e6, 1.5e6)
        val comparison = requireNotNull(compareMeasuredSweeps(a, b, 160e6..190e6, true))

        assertEquals(List(7) { 163e6 + it * 4.5e6 }, comparison.changes.map { it.hertz })
        val change = comparison.changes.single { it.hertz == 172e6 }
        assertEquals(-31.405547, change.resistance!!, TOLERANCE)
        assertEquals(42.329667, change.reactance!!, TOLERANCE)
        assertPeak(comparison.before, 190e6, 6.147759)
        assertPeak(comparison.after, 163e6, 12.293847)
        assertEquals(6.146088, comparison.deltaMaximumSwr!!, TOLERANCE)
        assertNull(compareMeasuredSweeps(a, b, 143e6..147e6, true))
    }

    @Test fun sirioNormalizedPublishedPair() {
        val a = original("sirio-384-30", "1b545330cb5724ddfc89e71e3ad9973fbb18f0e6e540e96e3b153896875bc7aa")
        val b = original("sirio-384-40", "deb13728e0e01fe6549e2fbada751d3471a38f52112a34d3e5bef5eb8795d682")
        assertGrid(a, 401, 65e6, 95e6, 75e3)
        assertGrid(b, 401, 65e6, 95e6, 75e3)
        // Both traces represent the declared input of the same experiment.
        val comparison = requireNotNull(compareMeasuredSweeps(a, b, 68e6..78e6, true))
        assertEquals(134, comparison.changes.size)
        assertPeak(comparison.before, 68e6, 1.32671350235)
        assertPeak(comparison.after, 68e6, 2.31606566278)
        assertEquals(0.98935216043, comparison.deltaMaximumSwr!!, TOLERANCE)
    }

    private fun original(name: String, sha256: String): S11Sweep {
        val directory = System.getenv("ANTCALC_VNA_FIXTURES")
        assumeNotNull(directory)
        val path = Path.of(directory!!).resolve("$name.s1p")
        val bytes = Files.readAllBytes(path)
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        assertEquals(name, sha256, digest.joinToString("") { "%02x".format(it) })
        return Touchstone.read(bytes.inputStream())
    }

    private fun assertGrid(sweep: S11Sweep, count: Int, first: Double, last: Double, step: Double) {
        assertEquals(50.0, sweep.referenceOhms, 0.0)
        assertEquals(count, sweep.points.size)
        assertEquals(last, sweep.points.last().hertz, 0.0)
        sweep.points.forEachIndexed { index, point ->
            assertEquals(first + index * step, point.hertz, 0.0)
        }
    }

    private fun assertPeak(peak: MeasuredSwrMaximum, hertz: Double, swr: Double) {
        assertEquals(hertz, peak.hertz, 0.0)
        assertEquals(swr, peak.swr, TOLERANCE)
    }

    private fun parse(text: String) = Touchstone.read(text.byteInputStream())

    private companion object {
        const val TOLERANCE = 1e-5
    }
}
