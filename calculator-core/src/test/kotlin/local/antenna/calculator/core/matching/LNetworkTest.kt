package local.antenna.calculator.core.matching

import local.antenna.calculator.core.units.Frequency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LNetworkTest {
    @Test fun matchesTheBookExamplesFromTheirMeasuredPlane() {
        assertBookExample(14.15e6, 36.0, 0.0, listOf(
            0.25251e-6 to 140.28e-12,
            501.01e-12 to 0.90182e-6,
        ))
        assertBookExample(28.5e6, 13.36, -5.88, listOf(
            0.15639e-6 to 184.96e-12,
            343.76e-12 to 0.16861e-6,
        ))
    }

    @Test fun matchesBothSidesOfTheTargetWithTheShuntOnTheCorrectSide() {
        val high = checkNotNull(LNetwork.solve(10e6, 100.0, 0.0, 50.0))
        assertEquals(2, high.size)
        for (s in high) {
            assertEquals(LNetworkShunt.LOAD, s.shunt)
            assertEquals(50.0, kotlin.math.abs(s.seriesReactance), 1e-10)
            assertEquals(0.01, kotlin.math.abs(s.shuntSusceptance), 1e-12)
            assertInput(s, 10e6, 100.0, 0.0, 50.0)
        }
        val low = checkNotNull(LNetwork.solve(10e6, 25.0, 0.0, 50.0))
        assertEquals(2, low.size)
        for (s in low) {
            assertEquals(LNetworkShunt.INPUT, s.shunt)
            assertInput(s, 10e6, 25.0, 0.0, 50.0)
        }
    }

    @Test fun distinguishesAnAlreadyMatchedLoadAndASingleSeriesElement() {
        assertTrue(checkNotNull(LNetwork.solve(10e6, 50.0, 0.0, 50.0)).isEmpty())
        val result = checkNotNull(LNetwork.solve(10e6, 50.0, 10.0, 50.0))
        val onlySeries = result.single { it.shuntComponent == null }
        assertEquals(LNetworkComponentType.CAPACITOR, onlySeries.seriesComponent?.type)
        result.forEach { assertInput(it, 10e6, 50.0, 10.0, 50.0) }
    }

    @Test fun rejectsInvalidInputsAndKeepsSimpleBoundaryCasesFinite() {
        val min = Frequency.MIN_HERTZ.toDouble()
        val max = Frequency.MAX_HERTZ.toDouble()
        assertNull(LNetwork.solve(10e6, 0.0, 25.0, 50.0))
        assertNull(LNetwork.solve(10e6, Double.NaN, 25.0, 50.0))
        assertNull(LNetwork.solve(10e6, 50.0, Double.POSITIVE_INFINITY, 50.0))
        assertNull(LNetwork.solve(min - 1, 100.0, 0.0, 50.0))
        assertNull(LNetwork.solve(max + 1, 100.0, 0.0, 50.0))
        assertNull(LNetwork.solve(10e6, 100.0, 0.0, LNetwork.MAX_TARGET + 1))
        for (f in listOf(min, max)) {
            for (r in listOf(LNetwork.MIN_RESISTANCE, LNetwork.MAX_RESISTANCE)) {
                val solutions = checkNotNull(LNetwork.solve(f, r, 0.0, 50.0))
                assertEquals(2, solutions.size)
                solutions.forEach { assertInput(it, f, r, 0.0, 50.0) }
            }
        }
    }

    private fun assertBookExample(f: Double, r: Double, x: Double, expected: List<Pair<Double, Double>>) {
        val solutions = checkNotNull(LNetwork.solve(f, r, x, 50.0)).sortedBy { it.seriesComponent?.type }
        assertEquals(2, solutions.size)
        for ((s, references) in solutions.zip(expected)) {
            assertEquals(LNetworkShunt.INPUT, s.shunt)
            assertNotNull(s.seriesComponent)
            assertNotNull(s.shuntComponent)
            assertEquals(references.first, s.seriesComponent!!.siValue, references.first * 0.005)
            assertEquals(references.second, s.shuntComponent!!.siValue, references.second * 0.005)
            assertInput(s, f, r, x, 50.0)
        }
    }

    private fun assertInput(s: LNetworkSolution, f: Double, r: Double, x: Double, target: Double) {
        val omega = 2.0 * Math.PI * f
        val seriesX = when (val c = s.seriesComponent) {
            null -> 0.0
            else -> if (c.type == LNetworkComponentType.INDUCTOR) omega * c.siValue else -1.0 / (omega * c.siValue)
        }
        val shuntB = when (val c = s.shuntComponent) {
            null -> 0.0
            else -> if (c.type == LNetworkComponentType.CAPACITOR) omega * c.siValue else -1.0 / (omega * c.siValue)
        }
        val load = Impedance(r, x)
        val series = Impedance(0.0, seriesX)
        val shunt = Impedance(0.0, shuntB)
        val input = if (s.shunt == LNetworkShunt.INPUT) {
            ((load + series).reciprocal() + shunt).reciprocal()
        } else {
            (load.reciprocal() + shunt).reciprocal() + series
        }
        assertEquals(target, input.real, 0.01)
        assertEquals(0.0, input.imaginary, 0.01)
        assertEquals(input.real, s.inputResistance, 0.01)
        assertEquals(input.imaginary, s.inputReactance, 0.01)
    }

    private data class Impedance(val real: Double, val imaginary: Double) {
        operator fun plus(other: Impedance) = Impedance(real + other.real, imaginary + other.imaginary)
        fun reciprocal(): Impedance {
            val square = real * real + imaginary * imaginary
            return Impedance(real / square, -imaginary / square)
        }
    }
}
