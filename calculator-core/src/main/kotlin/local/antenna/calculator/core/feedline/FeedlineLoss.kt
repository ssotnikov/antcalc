package local.antenna.calculator.core.feedline

import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.exp
import kotlin.math.expm1
import kotlin.math.ln
import kotlin.math.ln1p
import local.antenna.calculator.core.matching.MatchingField

enum class AttenuationUnit(val referenceMetres: BigDecimal) {
    PER_100_METRES(BigDecimal("100")),
    PER_100_FEET(BigDecimal("30.48")),
}

data class FeedlineLoss(
    val decibels: Double,
    val transmittedFraction: Double,
    val outputWatts: Double?,
    val lostWatts: Double?,
)

data class MismatchedFeedlineLoss(
    val matchedDecibels: Double,
    val additionalDecibels: Double,
    val transmission: FeedlineLoss,
)

/** Loss from the net power accepted at the input of a uniform line to the load terminals. */
fun calculateMismatchedFeedlineLoss(
    matchedDecibels: Double,
    loadSwr: Double,
    acceptedWatts: BigDecimal? = null,
): MismatchedFeedlineLoss {
    require(matchedDecibels.isFinite() && matchedDecibels >= 0.0)
    require(loadSwr.isFinite() && loadSwr in MatchingField.SWR.minimum..MatchingField.SWR.maximum)
    val additional = if (matchedDecibels == 0.0 || loadSwr == 1.0) {
        0.0
    } else {
        val sum = loadSwr + 1
        val reflection = (loadSwr - 1) / sum
        val loadAccepted = 4 * loadSwr / (sum * sum)
        val roundTripLoss = -expm1(-matchedDecibels * (ln(10.0) / 5))
        10 / ln(10.0) * ln1p(reflection * reflection * roundTripLoss / loadAccepted)
    }
    val transmission = transmissionAtFeedlineLoss(BigDecimal.valueOf(matchedDecibels + additional), acceptedWatts)
    return MismatchedFeedlineLoss(matchedDecibels, additional, transmission)
}

/** One-way loss in a uniform, matched line. The result excludes connectors and mismatch. */
fun calculateFeedlineLoss(
    lengthMetres: BigDecimal,
    attenuation: BigDecimal,
    unit: AttenuationUnit,
    inputWatts: BigDecimal? = null,
): FeedlineLoss {
    require(lengthMetres in BigDecimal.ZERO..BigDecimal("10000"))
    require(attenuation in BigDecimal.ZERO..BigDecimal("1000"))
    require(inputWatts == null || inputWatts in BigDecimal.ZERO..BigDecimal("100000"))
    val decibels = (attenuation * lengthMetres).divide(unit.referenceMetres, MathContext.DECIMAL128).toDouble()
    return transmissionAtFeedlineLoss(BigDecimal.valueOf(decibels), inputWatts)
}

/** Power transfer at an already calculated matched-line insertion loss, including specified connections. */
fun transmissionAtFeedlineLoss(lossDecibels: BigDecimal, inputWatts: BigDecimal? = null): FeedlineLoss {
    val decibels = lossDecibels.toDouble()
    require(lossDecibels.signum() >= 0 && decibels.isFinite())
    require(inputWatts == null || inputWatts in BigDecimal.ZERO..BigDecimal("100000"))
    val exponent = -decibels * ln(10.0) / 10
    val transmitted = exp(exponent)
    val lost = if (decibels == 0.0) 0.0 else -expm1(exponent)
    return FeedlineLoss(decibels, transmitted, inputWatts?.toDouble()?.times(transmitted),
        inputWatts?.toDouble()?.times(lost))
}
