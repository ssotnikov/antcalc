package local.antenna.calculator.core.units

import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.PI
import kotlin.math.abs

enum class RadioUnit(val factor: Double = 1.0) {
    HZ, KHZ(1e3), MHZ(1e6), GHZ(1e9),
    MM(0.001), CM(0.01), M, INCH(0.0254), FOOT(0.3048), FEET_INCHES(0.0254),
    WATT, MILLIWATT, DBM, DBW, DBI, DBD,
    DB_PER_M, DB_PER_100_M(100.0), DB_PER_100_FT(30.48),
    MICROVOLT(1e-6), MILLIVOLT(1e-3), VOLT, DB_MICROVOLT, AWG, SQUARE_MM,
}

object RadioUnitConversions {
    private const val LIGHT_SPEED = 299_792_458.0
    private val decimal = Regex("""[+-]?(?:\d+(?:[.,]\d+)?|[.,]\d+)(?:[eE][+-]?\d+)?""")
    private val fraction = Regex("""(?:(\d+)\s+)?(\d+)/(\d+)""")
    private val feetAndInches = Regex(
        """(\d+)\s*(?:ft|фут\.?|['′])\s*(\d+(?:[.,]\d+)?|\d+/\d+|\d+\s+\d+/\d+)\s*(?:in|дюйм\.?|["″])?""",
        RegexOption.IGNORE_CASE,
    )
    private val wireGauge = Regex("""(?:AWG\s*)?([1-4]/0|0{2,4}|\d{1,2})(?:\s*AWG)?""", RegexOption.IGNORE_CASE)

    fun parse(text: String, unit: RadioUnit): Double? {
        val input = text.trim().replace('−', '-')
        val number = when (unit) {
            RadioUnit.AWG -> {
                val gauge = wireGauge.matchEntire(input)?.groupValues?.get(1) ?: return null
                when {
                    gauge.endsWith("/0") -> 1.0 - gauge[0].digitToInt()
                    gauge.all { it == '0' } -> 1.0 - gauge.length
                    else -> gauge.toDouble()
                }
            }
            RadioUnit.FEET_INCHES -> {
                val match = feetAndInches.matchEntire(input) ?: return null
                val inches = parseNumber(match.groupValues[2], allowFraction = true) ?: return null
                if (inches >= 12) return null
                match.groupValues[1].toDouble() * 12 + inches
            }
            else -> parseNumber(input, allowFraction = unit == RadioUnit.INCH || unit == RadioUnit.FOOT)
        }
        return number?.takeIf(Double::isFinite)
    }

    private fun parseNumber(input: String, allowFraction: Boolean): Double? {
        if (decimal.matches(input)) return input.replace(',', '.').toDoubleOrNull()
        if (!allowFraction) return null
        val match = fraction.matchEntire(input) ?: return null
        val denominator = match.groupValues[3].toDouble()
        if (denominator == 0.0) return null
        return (match.groupValues[1].toDoubleOrNull() ?: 0.0) + match.groupValues[2].toDouble() / denominator
    }

    fun frequencyWavelength(value: Double, source: RadioUnit, target: RadioUnit): Double =
        (LIGHT_SPEED / (source.factor * target.factor)) / value

    fun length(value: Double, source: RadioUnit, target: RadioUnit): Double =
        value * (source.factor / target.factor)

    fun power(value: Double, source: RadioUnit, target: RadioUnit): Double {
        return powerFromDbw(powerInDbw(value, source), target)
    }

    private fun powerInDbw(value: Double, source: RadioUnit): Double =
        when (source) {
            RadioUnit.WATT -> 10 * log10(value)
            RadioUnit.MILLIWATT -> 10 * log10(value) - 30
            RadioUnit.DBM -> value - 30
            RadioUnit.DBW -> value
            else -> error("Expected a power unit")
        }
    private fun powerFromDbw(dbw: Double, target: RadioUnit): Double =
        when (target) {
            RadioUnit.WATT -> 10.0.pow(dbw / 10)
            RadioUnit.MILLIWATT -> 10.0.pow((dbw + 30) / 10)
            RadioUnit.DBM -> dbw + 30
            RadioUnit.DBW -> dbw
            else -> error("Expected a power unit")
        }
    fun antennaGain(value: Double, source: RadioUnit): Double =
        value + if (source == RadioUnit.DBD) 2.15 else -2.15

    fun cableLoss(value: Double, source: RadioUnit, target: RadioUnit): Double =
        value * (target.factor / source.factor)

    fun signalLevel(value: Double, source: RadioUnit, target: RadioUnit, resistance: Double): Double {
        val resistanceDb = 10 * log10(resistance)
        val voltageDb = when (source) {
            RadioUnit.DB_MICROVOLT -> value - 120
            RadioUnit.MICROVOLT, RadioUnit.MILLIVOLT, RadioUnit.VOLT ->
                20 * (log10(value) + log10(source.factor))
            else -> powerInDbw(value, source) + resistanceDb
        }
        return when (target) {
            RadioUnit.DB_MICROVOLT -> voltageDb + 120
            RadioUnit.MICROVOLT, RadioUnit.MILLIVOLT, RadioUnit.VOLT ->
                10.0.pow(voltageDb / 20 - log10(target.factor))
            else -> powerFromDbw(voltageDb - resistanceDb, target)
        }
    }
}

object WireGauge {
    val supportedGauges = -3..40

    fun diameterMm(gauge: Int): Double = 0.127 * 92.0.pow((36 - gauge) / 39.0)

    fun areaSquareMm(gauge: Int): Double = PI * diameterMm(gauge).pow(2) / 4

    fun closest(value: Double, unit: RadioUnit): Int? {
        val dimension: (Int) -> Double = when (unit) {
            RadioUnit.MM -> ::diameterMm
            RadioUnit.SQUARE_MM -> ::areaSquareMm
            else -> error("Expected wire diameter or area")
        }
        val min = dimension(supportedGauges.last)
        val max = dimension(supportedGauges.first)
        // Keep the displayed, rounded endpoints usable as inputs.
        if (value !in min * (1 - 1e-8)..max * (1 + 1e-8)) return null
        return supportedGauges.minByOrNull { abs(dimension(it) - value) }
    }
}
