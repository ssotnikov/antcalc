package local.antenna.calculator.core.rc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RcTransientTest {
    @Test
    fun referenceChargeAndDischarge() {
        val circuit = requireNotNull(RcTransient.create(100_000.0, 0.00005, 3000.0))
        assertEquals(5.0, circuit.tau, 1e-12)
        val charge = listOf(1896.3616765, 2850.6387949, 2979.7861590)
        val discharge = listOf(1103.6383235, 149.3612051, 20.2138410)
        for ((index, time) in listOf(5.0, 15.0, 25.0).withIndex()) {
            assertEquals(charge[index], requireNotNull(circuit.voltage(RcMode.CHARGE, time)), 1e-7)
            assertEquals(discharge[index], requireNotNull(circuit.voltage(RcMode.DISCHARGE, time)), 1e-7)
        }
    }

    @Test
    fun halfVoltageAndBoundaryCases() {
        val circuit = requireNotNull(RcTransient.create(10_000.0, 0.0001, 5.0))
        for (mode in RcMode.entries) {
            assertEquals(0.69314718056, (circuit.timeTo(mode, 2.5) as RcTargetTime.Reached).seconds, 1e-11)
        }
        assertEquals(RcTargetTime.Reached(0.0), circuit.timeTo(RcMode.CHARGE, 0.0))
        assertEquals(RcTargetTime.Reached(0.0), circuit.timeTo(RcMode.DISCHARGE, 5.0))
        assertEquals(RcTargetTime.Asymptotic, circuit.timeTo(RcMode.CHARGE, 5.0))
        assertEquals(RcTargetTime.Asymptotic, circuit.timeTo(RcMode.DISCHARGE, 0.0))
        assertEquals(RcTargetTime.OutsideRange, circuit.timeTo(RcMode.CHARGE, 5.01))
        assertNull(circuit.voltage(RcMode.CHARGE, Double.POSITIVE_INFINITY))
    }

    @Test
    fun zeroVoltageAndInvalidCircuit() {
        val zero = requireNotNull(RcTransient.create(1.0, 1.0, 0.0))
        for (mode in RcMode.entries) {
            assertEquals(RcTargetTime.Reached(0.0), zero.timeTo(mode, 0.0))
            assertEquals(0.0, zero.voltage(mode, 4.0))
        }
        assertNull(RcTransient.create(0.0, 1.0, 1.0))
        assertNull(RcTransient.create(1.0, -1.0, 1.0))
        assertNull(RcTransient.create(1.0, 1.0, Double.NaN))
        assertNull(RcTransient.create(Double.MAX_VALUE, 2.0, 1.0))
    }
}
