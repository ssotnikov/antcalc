package local.antenna.calculator.core.units

import local.antenna.calculator.core.units.RadioUnit.*
import org.junit.Assert.*
import org.junit.Test

class RadioUnitConversionsTest {
    @Test
    fun frequencyAndWavelengthAcrossScales() {
        val wavelength = RadioUnitConversions.frequencyWavelength(145.0, MHZ, CM)
        assertEquals(206.7534193103, wavelength, 1e-8)
        assertEquals(145_000.0, RadioUnitConversions.frequencyWavelength(wavelength, CM, KHZ), 1e-7)
    }

    @Test
    fun mixedLengthAndFractions() {
        val inches = requireNotNull(RadioUnitConversions.parse("6 ft 3 1/2 in", FEET_INCHES))
        val meters = RadioUnitConversions.length(inches, FEET_INCHES, M)
        assertEquals(1.9177, meters, 1e-12)
        assertEquals(inches, RadioUnitConversions.length(meters, M, FEET_INCHES), 1e-12)
        assertEquals(0.375, requireNotNull(RadioUnitConversions.parse("3/8", INCH)), 0.0)
        assertNull(RadioUnitConversions.parse("6 ft 12 in", FEET_INCHES))
        assertNull(RadioUnitConversions.parse("3/0", INCH))
        assertNull(RadioUnitConversions.parse("1,2.3", M))
    }

    @Test
    fun powerGainAndCableLossRoundTrip() {
        val dbm = RadioUnitConversions.power(5.0, WATT, DBM)
        assertEquals(36.9897000434, dbm, 1e-9)
        assertEquals(5.0, RadioUnitConversions.power(dbm, DBM, WATT), 1e-12)
        assertEquals(Double.NEGATIVE_INFINITY, RadioUnitConversions.power(0.0, WATT, DBM), 0.0)
        val dbi = RadioUnitConversions.antennaGain(-1.0, DBD)
        assertEquals(1.15, dbi, 1e-12)
        assertEquals(-1.0, RadioUnitConversions.antennaGain(dbi, DBI), 1e-12)
        val loss = RadioUnitConversions.cableLoss(10.0, DB_PER_100_FT, DB_PER_100_M)
        assertEquals(32.8083989501, loss, 1e-9)
        assertEquals(10.0, RadioUnitConversions.cableLoss(loss, DB_PER_100_M, DB_PER_100_FT), 1e-12)
    }

    @Test
    fun signalLevelsFollowLoadResistanceAndConvertBothWays() {
        val units = listOf(MICROVOLT, MILLIVOLT, VOLT, DB_MICROVOLT, DBM, MILLIWATT, WATT)
        for (resistance in listOf(25.0, 50.0, 75.0, 600.0)) {
            val voltages = units.associateWith { RadioUnitConversions.signalLevel(0.0, DBM, it, resistance) }
            assertEquals(kotlin.math.sqrt(resistance * 0.001), voltages.getValue(VOLT), 1e-12)
            for (source in units) for (target in units.filterNot { it == source }) {
                assertEquals(voltages.getValue(target), RadioUnitConversions.signalLevel(
                    voltages.getValue(source), source, target, resistance), 1e-8)
            }
        }
        assertEquals(-106.9897000434, RadioUnitConversions.signalLevel(1.0, MICROVOLT, DBM, 50.0), 1e-9)
        assertEquals(Double.NEGATIVE_INFINITY, RadioUnitConversions.signalLevel(0.0, VOLT, DBM, 50.0), 0.0)
    }

    @Test
    fun allNominalWireGaugesRoundTripAndOutOfRangeValuesAreRejected() {
        assertEquals(-3.0, requireNotNull(RadioUnitConversions.parse("4/0", AWG)), 0.0)
        assertEquals(-3.0, requireNotNull(RadioUnitConversions.parse("0000 AWG", AWG)), 0.0)
        assertNull(RadioUnitConversions.parse("5/0", AWG))
        assertEquals(1.0236873428, WireGauge.diameterMm(18), 1e-9)
        for (gauge in WireGauge.supportedGauges) {
            assertEquals(gauge, WireGauge.closest(WireGauge.diameterMm(gauge), MM))
            assertEquals(gauge, WireGauge.closest(WireGauge.areaSquareMm(gauge), SQUARE_MM))
        }
        assertEquals(18, WireGauge.closest(1.02, MM))
        assertEquals(18, WireGauge.closest(0.82, SQUARE_MM))
        assertNull(WireGauge.closest(100.0, MM))
        assertNull(WireGauge.closest(0.0, SQUARE_MM))
    }
}
