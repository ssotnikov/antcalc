package local.antenna.calculator.ui

import java.math.BigDecimal
import java.math.RoundingMode

internal const val HEXBEAM_SPECS_URL = "https://www.hex-beam.com/specs/"
internal const val HEXBEAM_BROADBAND_URL = "https://www.karinya.net/g3txq/hexbeam/broadband/"
internal const val HEXBEAM_ASSEMBLY_URL = "https://www.hex-beam.com/assembly/"
internal const val HEXBEAM_FREQUENCIES_URL = "https://g3txq-hexbeam.com/index.php/what-is-a-hex-beam/swr-gain-figures.html"
internal const val HEXBEAM_MANUAL_URL = "https://hex-beam.com/wp-content/uploads/2014/08/HEXBeam_by_K4KIO.pdf"
internal val hexbeamSourceAddresses = setOf(
    HEXBEAM_SPECS_URL, HEXBEAM_BROADBAND_URL, HEXBEAM_ASSEMBLY_URL, HEXBEAM_FREQUENCIES_URL,
    "$HEXBEAM_MANUAL_URL#page=12", "$HEXBEAM_MANUAL_URL#page=17", "$HEXBEAM_MANUAL_URL#page=21",
)

// K4KIO, pp. 12, 14 and 17. Keep original inches until display, including quarter inches.
// Frequencies are MW0JZE interval midpoints and are deliberately independent of the wire lengths.
internal data class HexbeamBand(
    val bandMeters: Int,
    val frequencyMHz: Double,
    val clampInches: Double,
    val terminalInches: Double,
    val gapInches: Double,
    private val bareLeg: Double,
    private val bareReflector: Double,
    private val pvcLeg: Double,
    private val pvcReflector: Double,
) {
    fun legInches(pvc: Boolean) = if (pvc) pvcLeg else bareLeg
    fun reflectorInches(pvc: Boolean) = if (pvc) pvcReflector else bareReflector
    fun wireInches(pvc: Boolean) = 2 * legInches(pvc) + reflectorInches(pvc)
}

internal const val HEXBEAM_POST_INCHES = 40.0
internal val hexbeamBands = listOf(
    HexbeamBand(20, 14.175, 134.5, 38.0, 24.0, 218.0, 412.0, 213.5, 403.0),
    HexbeamBand(17, 18.118, 101.0, 20.0, 18.5, 169.5, 321.0, 165.5, 313.5),
    HexbeamBand(15, 21.225, 83.5, 16.0, 16.0, 144.5, 274.4, 141.0, 268.0),
    HexbeamBand(12, 24.940, 70.5, 12.0, 13.5, 121.7, 232.0, 118.75, 226.25),
    HexbeamBand(10, 28.850, 61.0, 8.0, 12.0, 106.8, 204.4, 104.0, 199.25),
)

internal fun hexbeamMetric(inches: Double, meters: Boolean = false): String {
    val cm = BigDecimal.valueOf(inches).multiply(BigDecimal("2.54"))
    return if (meters) cm.movePointLeft(2).setScale(2, RoundingMode.HALF_UP).toPlainString()
    else cm.setScale(1, RoundingMode.HALF_UP).toPlainString()
}
