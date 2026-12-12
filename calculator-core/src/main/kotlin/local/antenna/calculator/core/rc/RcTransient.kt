package local.antenna.calculator.core.rc

import kotlin.math.exp
import kotlin.math.expm1
import kotlin.math.ln
import kotlin.math.ln1p

enum class RcMode { CHARGE, DISCHARGE }

sealed interface RcTargetTime {
    data class Reached(val seconds: Double) : RcTargetTime
    data object OutsideRange : RcTargetTime
    data object Asymptotic : RcTargetTime
    data object Unrepresentable : RcTargetTime
}

class RcTransient private constructor(val tau: Double, val referenceVolts: Double) {
    val defaultDuration = 5 * tau

    fun fraction(mode: RcMode, seconds: Double): Double? {
        if (!seconds.isFinite() || seconds < 0) return null
        val ratio = seconds / tau
        return when (mode) {
            RcMode.CHARGE -> if (seconds == 0.0) 0.0 else -expm1(-ratio)
            RcMode.DISCHARGE -> exp(-ratio)
        }
    }

    fun voltage(mode: RcMode, seconds: Double): Double? =
        fraction(mode, seconds)?.let { it * referenceVolts }

    fun timeTo(mode: RcMode, targetVolts: Double): RcTargetTime {
        if (!targetVolts.isFinite() || targetVolts < 0 || targetVolts > referenceVolts) {
            return RcTargetTime.OutsideRange
        }
        val charging = mode == RcMode.CHARGE
        val initial = if (charging) 0.0 else referenceVolts
        val limit = if (charging) referenceVolts else 0.0
        if (targetVolts == initial) return RcTargetTime.Reached(0.0)
        if (targetVolts == limit) return RcTargetTime.Asymptotic

        val ratio = targetVolts / referenceVolts
        val timeConstants = if (charging) {
            if (ratio < 0.5) -ln1p(-ratio) else ln(referenceVolts) - ln(referenceVolts - targetVolts)
        } else {
            if (ratio > 0.5) -ln1p((targetVolts - referenceVolts) / referenceVolts)
            else ln(referenceVolts) - ln(targetVolts)
        }
        val seconds = tau * timeConstants
        return if (seconds.isFinite() && seconds > 0) RcTargetTime.Reached(seconds)
        else RcTargetTime.Unrepresentable
    }

    companion object {
        fun create(resistanceOhms: Double, capacitanceFarads: Double, referenceVolts: Double): RcTransient? {
            if (!resistanceOhms.isFinite() || resistanceOhms <= 0 ||
                !capacitanceFarads.isFinite() || capacitanceFarads <= 0 ||
                !referenceVolts.isFinite() || referenceVolts < 0
            ) return null
            val tau = resistanceOhms * capacitanceFarads
            return if (tau > 0 && (5 * tau).isFinite()) RcTransient(tau, referenceVolts) else null
        }
    }
}
