package local.antenna.calculator.core.feedline

import java.math.BigDecimal
import org.junit.Assert.*
import org.junit.Test

class FeedlineLossTest {
    @Test fun metricAndImperialInputsGiveTheSameResult() {
        val length = BigDecimal("10")
        val input = BigDecimal("100")
        val metric = calculateFeedlineLoss(length, BigDecimal("12.8"), AttenuationUnit.PER_100_METRES, input)
        val imperial = calculateFeedlineLoss(length, BigDecimal("3.90144"), AttenuationUnit.PER_100_FEET, input)
        assertEquals(metric, imperial)
        assertEquals(1.28, metric.decibels, 1e-9)
        assertEquals(74.4731973906, metric.outputWatts!!, 1e-9)
        assertEquals(25.5268026094, metric.lostWatts!!, 1e-9)
    }

    @Test fun acceptsZeroAndKeepsPowerOptional() {
        val zero = calculateFeedlineLoss(BigDecimal.ZERO, BigDecimal.TEN, AttenuationUnit.PER_100_METRES, BigDecimal.TEN)
        assertEquals(1.0, zero.transmittedFraction, 0.0)
        assertEquals(10.0, zero.outputWatts!!, 0.0)
        assertEquals(0.0, zero.lostWatts!!, 0.0)
        val optional = calculateFeedlineLoss(BigDecimal.TEN, BigDecimal.ZERO, AttenuationUnit.PER_100_METRES)
        assertEquals(1.0, optional.transmittedFraction, 0.0)
        assertNull(optional.outputWatts)
        assertNull(optional.lostWatts)
    }

    @Test fun calculatesLossAndBalancesNetPowerForReferenceInputs() {
        val first = calculateMismatchedFeedlineLoss(0.8, 3.0, BigDecimal("100"))
        assertEquals(0.8, first.matchedDecibels, 0.0)
        assertEquals(0.424664367659779, first.additionalDecibels, 1e-9)
        assertEquals(1.224664367659779, first.transmission.decibels, 1e-9)
        assertEquals(0.7542816861450244, first.transmission.transmittedFraction, 1e-9)
        assertEquals(75.42816861450244, first.transmission.outputWatts!!, 1e-9)
        assertEquals(24.57183138549755, first.transmission.lostWatts!!, 1e-9)
        val second = calculateMismatchedFeedlineLoss(3.0, 3.0, BigDecimal("50"))
        assertEquals(0.9677233221008162, second.additionalDecibels, 1e-9)
        assertEquals(3.967723322100816, second.transmission.decibels, 1e-9)
        assertEquals(20.053845842827275, second.transmission.outputWatts!!, 1e-9)
        assertEquals(29.94615415717272, second.transmission.lostWatts!!, 1e-9)
    }

    @Test fun mismatchHasExactZeroCasesAndKeepsPowerOptional() {
        val matched = calculateMismatchedFeedlineLoss(0.8, 1.0, BigDecimal.TEN)
        assertEquals(0.0, matched.additionalDecibels, 0.0)
        assertEquals(transmissionAtFeedlineLoss(BigDecimal("0.8"), BigDecimal.TEN), matched.transmission)
        val lossless = calculateMismatchedFeedlineLoss(0.0, 1e6, BigDecimal.TEN)
        assertEquals(FeedlineLoss(0.0, 1.0, 10.0, 0.0), lossless.transmission)
        val optional = calculateMismatchedFeedlineLoss(0.8, 3.0).transmission
        assertNull(optional.outputWatts)
        assertNull(optional.lostWatts)
        val zero = calculateMismatchedFeedlineLoss(0.8, 3.0, BigDecimal.ZERO).transmission
        assertEquals(0.0, zero.outputWatts!!, 0.0)
        assertEquals(0.0, zero.lostWatts!!, 0.0)
    }

    @Test fun mismatchUsesEquivalentCableUnitsAndStaysStableAtBounds() {
        val metric = calculateFeedlineLoss(BigDecimal("100"), BigDecimal("0.8"), AttenuationUnit.PER_100_METRES)
        val imperial = calculateFeedlineLoss(BigDecimal("100"), BigDecimal("0.24384"), AttenuationUnit.PER_100_FEET)
        assertEquals(calculateMismatchedFeedlineLoss(metric.decibels, 3.0),
            calculateMismatchedFeedlineLoss(imperial.decibels, 3.0))
        val limit = calculateMismatchedFeedlineLoss(0.8, 1e6)
        assertEquals(48.86733767228361, limit.additionalDecibels, 1e-9)
        assertEquals(49.66733767228361, limit.transmission.decibels, 1e-9)
        assertTrue(calculateMismatchedFeedlineLoss(1e-15, Math.nextUp(1.0)).additionalDecibels > 0.0)
        for (swr in listOf(1.0, 3.0, 1e6)) {
            val sweep = listOf(0.0, 1e-15, 0.8, 3.0, 328084.0).map {
                calculateMismatchedFeedlineLoss(it, swr, BigDecimal.TEN)
            }
            assertTrue(sweep.zipWithNext().all { (a, b) -> a.additionalDecibels <= b.additionalDecibels })
            for (result in sweep.map { it.transmission }) {
                assertTrue(result.decibels.isFinite())
                assertTrue(result.transmittedFraction in 0.0..1.0)
                assertEquals(10.0, result.outputWatts!! + result.lostWatts!!, 1e-12)
            }
        }
        assertTrue(calculateMismatchedFeedlineLoss(0.8, 3.0).additionalDecibels < limit.additionalDecibels)
        for (swr in listOf(0.99, 1e6 + 1, Double.NaN, Double.POSITIVE_INFINITY)) {
            assertThrows(IllegalArgumentException::class.java) { calculateMismatchedFeedlineLoss(0.8, swr) }
        }
        for (loss in listOf(-1.0, Double.NaN, Double.POSITIVE_INFINITY)) {
            assertThrows(IllegalArgumentException::class.java) { calculateMismatchedFeedlineLoss(loss, 3.0) }
        }
    }

    @Test fun boundsAndVerySmallLoss() {
        val small = calculateFeedlineLoss(BigDecimal.ONE, BigDecimal("1e-15"), AttenuationUnit.PER_100_METRES, BigDecimal.ONE)
        assertTrue(small.lostWatts!! > 0)
        assertThrows(IllegalArgumentException::class.java) {
            calculateFeedlineLoss(BigDecimal("10001"), BigDecimal.ONE, AttenuationUnit.PER_100_METRES)
        }
    }
}
