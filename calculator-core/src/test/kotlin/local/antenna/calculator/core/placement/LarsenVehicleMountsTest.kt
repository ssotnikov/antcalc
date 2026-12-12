package local.antenna.calculator.core.placement

import org.junit.Test
import org.junit.Assert.assertEquals

class LarsenVehicleMountsTest {
    @Test
    fun catalogOptionsAndReferencePowerArePreserved() {
        val options = LarsenVehicleMounts.options
        assertEquals(800, LarsenVehicleMounts.FREQUENCY_MHZ)
        assertEquals(listOf(0.0, 0.02, 0.02, 2.4, 0.5, 1.2, 3.0, 2.1, 2.8, 2.8, 3.4), options.map { it.lossDb })
        assertEquals(options.size, options.map { it.position to it.type }.toSet().size)
        assertEquals(VehicleMountPosition.entries.toSet(), options.map { it.position }.toSet())
        assertEquals(0.0, LarsenVehicleMounts.reference.levelDifferenceDb, 0.0)
        assertEquals(100.0, LarsenVehicleMounts.reference.relativePowerPercent, 0.0)
        assertEquals(57.5, options.single { it.position == VehicleMountPosition.HOOD_CORNER }.relativePowerPercent, 0.05)
        assertEquals(45.7, options.single { it.position == VehicleMountPosition.TRUNK_CORNER }.relativePowerPercent, 0.05)
    }
}
