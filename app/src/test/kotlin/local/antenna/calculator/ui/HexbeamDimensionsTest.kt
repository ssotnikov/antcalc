package local.antenna.calculator.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HexbeamDimensionsTest {
    @Test fun finishedDimensionsMatchK4kioForBothWireTypes() {
        assertEquals(listOf(20, 17, 15, 12, 10), hexbeamBands.map { it.bandMeters })
        assertEquals(listOf(14.175, 18.118, 21.225, 24.94, 28.85), hexbeamBands.map { it.frequencyMHz })
        val rows = hexbeamBands.map { band ->
            listOf(
                band.legInches(false), band.reflectorInches(false), band.legInches(true),
                band.reflectorInches(true), band.gapInches, band.clampInches, band.terminalInches,
            ).joinToString(" ") { hexbeamMetric(it) }
        }
        assertEquals(listOf(
            "553.7 1046.5 542.3 1023.6 61.0 341.6 96.5",
            "430.5 815.3 420.4 796.3 47.0 256.5 50.8",
            "367.0 697.0 358.1 680.7 40.6 212.1 40.6",
            "309.1 589.3 301.6 574.7 34.3 179.1 30.5",
            "271.3 519.2 264.2 506.1 30.5 154.9 20.3",
        ), rows)
        assertEquals("101.6", hexbeamMetric(HEXBEAM_POST_INCHES))
    }

    @Test fun totalsUseTwoLegsAndOneReflectorPerBandWithNoIntermediateRounding() {
        assertEquals("75.31", hexbeamMetric(hexbeamBands.sumOf { it.wireInches(false) }, meters = true))
        assertEquals("73.55", hexbeamMetric(hexbeamBands.sumOf { it.wireInches(true) }, meters = true))
        assertEquals("4.27", hexbeamMetric(hexbeamBands.sumOf { 2 * it.gapInches }, meters = true))
    }

    @Test fun exactSourceAddressesOnly() {
        for (url in hexbeamSourceAddresses) {
            assertEquals(url, validatedSourceAddress(url))
            assertNull(validatedSourceAddress(url.replaceFirst("https:", "http:")))
            assertNull(validatedSourceAddress("$url/other"))
        }
    }
}
