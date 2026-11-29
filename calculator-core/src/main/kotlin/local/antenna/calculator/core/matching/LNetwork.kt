package local.antenna.calculator.core.matching

import local.antenna.calculator.core.units.Frequency
import kotlin.math.abs
import kotlin.math.sqrt

enum class LNetworkShunt { INPUT, LOAD }
enum class LNetworkComponentType { INDUCTOR, CAPACITOR }
data class LNetworkComponent(val type: LNetworkComponentType, val siValue: Double)

data class LNetworkSolution(
    val shunt: LNetworkShunt,
    val seriesReactance: Double,
    val shuntSusceptance: Double,
    val seriesComponent: LNetworkComponent?,
    val shuntComponent: LNetworkComponent?,
    val inputResistance: Double,
    val inputReactance: Double,
)

object LNetwork {
    const val MIN_RESISTANCE = .001
    const val MAX_RESISTANCE = 1e6
    const val MAX_REACTANCE = 1e6
    const val MIN_TARGET = 1.0
    const val MAX_TARGET = 1e3

    fun acceptsLoad(hertz: Double, resistance: Double, reactance: Double): Boolean =
        hertz in Frequency.MIN_HERTZ.toDouble()..Frequency.MAX_HERTZ.toDouble() &&
            resistance in MIN_RESISTANCE..MAX_RESISTANCE && reactance in -MAX_REACTANCE..MAX_REACTANCE

    /** An empty list means the load is already matched. Null denotes invalid input. */
    fun solve(hertz: Double, resistance: Double, reactance: Double, target: Double): List<LNetworkSolution>? {
        if (!acceptsLoad(hertz, resistance, reactance) || target !in MIN_TARGET..MAX_TARGET) return null
        if (resistance == target && reactance == 0.0) return emptyList()
        val omega = 2 * Math.PI * hertz
        val result = mutableListOf<LNetworkSolution>()
        val impedanceSquared = resistance * resistance + reactance * reactance
        val loadConductance = resistance / impedanceSquared
        val loadSusceptance = -reactance / impedanceSquared

        fun add(shunt: LNetworkShunt, series: Double, parallel: Double) {
            // A single physical component can be represented by either placement of an empty branch.
            if (result.any { previous ->
                val samePosition = previous.shunt == shunt || series == 0.0 || parallel == 0.0
                samePosition && previous.seriesReactance == series && previous.shuntSusceptance == parallel
            }) return
            val conductance: Double
            val susceptance: Double
            if (shunt == LNetworkShunt.LOAD) {
                conductance = loadConductance
                susceptance = loadSusceptance + parallel
            } else {
                val totalReactance = reactance + series
                val squared = resistance * resistance + totalReactance * totalReactance
                conductance = resistance / squared
                susceptance = -totalReactance / squared + parallel
            }
            val squared = conductance * conductance + susceptance * susceptance
            val inputR = conductance / squared
            val inputX = -susceptance / squared + if (shunt == LNetworkShunt.LOAD) series else 0.0
            val tolerance = 1e-7 * target
            if (!(abs(inputR - target) <= tolerance && abs(inputX) <= tolerance)) return
            result += LNetworkSolution(shunt, series, parallel,
                when {
                    series > 0 -> LNetworkComponent(LNetworkComponentType.INDUCTOR, series / omega)
                    series < 0 -> LNetworkComponent(LNetworkComponentType.CAPACITOR, -1 / (omega * series))
                    else -> null
                },
                when {
                    parallel > 0 -> LNetworkComponent(LNetworkComponentType.CAPACITOR, parallel / omega)
                    parallel < 0 -> LNetworkComponent(LNetworkComponentType.INDUCTOR, -1 / (omega * parallel))
                    else -> null
                },
                inputR, if (inputX == 0.0) 0.0 else inputX,
            )
        }

        val loadRadicand = impedanceSquared - resistance * target
        if (loadRadicand >= 0.0) {
            val magnitude = sqrt(target * loadRadicand / resistance)
            for (series in listOf(magnitude, -magnitude)) {
                val parallel = (series * resistance / target + reactance) / impedanceSquared
                add(LNetworkShunt.LOAD, series, zeroResidual(parallel, loadSusceptance))
            }
        }
        if (target >= resistance) {
            val magnitude = sqrt(resistance * (target - resistance))
            for (total in listOf(magnitude, -magnitude)) {
                add(LNetworkShunt.INPUT, zeroResidual(total - reactance, reactance), total / (resistance * target))
            }
        }
        return result.takeIf { it.isNotEmpty() }
    }

    private fun zeroResidual(value: Double, reference: Double): Double =
        if (abs(value) <= 4 * Math.ulp(reference)) 0.0 else value
}
