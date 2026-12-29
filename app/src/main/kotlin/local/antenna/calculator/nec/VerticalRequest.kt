package local.antenna.calculator.nec

import kotlin.math.cos
import local.antenna.calculator.core.layout.GroundPlaneResult
import local.antenna.calculator.core.sizing.SizingResult

/** Electrical inputs only. The mounting height and the clearance stay in the layout calculator. */
internal data class VerticalModel(
    val whipMeters: Double,
    val centerHz: Long,
    val radialMeters: Double = 0.0,
    val angleTenths: Int = 0,
) {
    val groundPlane: Boolean get() = radialMeters != 0.0

    companion object {
        fun whip(sizing: SizingResult) = VerticalModel(sizing.monopoleMeters, sizing.input.frequency.hertz)

        fun groundPlane(layout: GroundPlaneResult.Layout, centerHz: Long): VerticalModel {
            require(layout.radialMeters > 0 && layout.endHeightMeters >= 0)
            return VerticalModel(layout.whipMeters, centerHz, layout.radialMeters, layout.angleTenths)
        }
    }
}

/** All four radials share a count to preserve the rotational symmetry of the junction. */
internal data class VerticalMesh(val whip: Int, val radial: Int = 0) {
    val total: Int get() = whip + 4 * radial
}

internal data class VerticalRequest(
    val model: VerticalModel,
    val diameterMeters: Double,
    val frequenciesHz: List<Long>,
    val coarse: VerticalMesh,
    val fine: VerticalMesh,
)

internal enum class VerticalIssue { MODEL, DIAMETER, FROM, TO, RANGE, SEGMENTATION, OVERLAP, REFINEMENT }

internal data class VerticalValidation(
    val request: VerticalRequest? = null,
    val issue: VerticalIssue? = null,
)

private const val MAX_SEGMENTS = 241
private const val MIN_SEGMENTS = 11
private const val MAX_LENGTH_M = 1000.0

internal fun planVerticalSweep(
    model: VerticalModel, diameterMeters: Double, frequenciesHz: List<Long>,
): VerticalValidation {
    fun invalid(issue: VerticalIssue) = VerticalValidation(issue = issue)
    if (model.centerHz <= 0 || model.whipMeters !in Double.MIN_VALUE..MAX_LENGTH_M ||
        model.radialMeters !in 0.0..MAX_LENGTH_M || model.angleTenths !in 0..899 ||
        (!model.groundPlane && model.angleTenths != 0)
    ) return invalid(VerticalIssue.MODEL)
    if (diameterMeters !in Double.MIN_VALUE..MAX_LENGTH_M) return invalid(VerticalIssue.DIAMETER)

    val maxStep = 0.05 * 299_792_458.0 / frequenciesHz.last()
    // At a wire junction the tighter Δ >= 6a condition applies to every branch (a = D/2).
    val minStep = if (model.groundPlane) 3 * diameterMeters else 2 * diameterMeters
    fun counts(length: Double) = (MIN_SEGMENTS..MAX_SEGMENTS step 2).filter { length / it in minStep..maxStep }

    val whips = counts(model.whipMeters)
    val radials = if (model.groundPlane) counts(model.radialMeters) else listOf(0)
    if (whips.isEmpty() || radials.isEmpty()) return invalid(VerticalIssue.SEGMENTATION)

    // Distance between corresponding ends of the first segments on two adjacent radials.
    val separation = kotlin.math.sqrt(2.0) * model.radialMeters * cos(Math.toRadians(model.angleTenths / 10.0))
    if (model.groundPlane && separation / radials.first() < diameterMeters) return invalid(VerticalIssue.OVERLAP)

    fun validPair(w: Int, r: Int): Boolean {
        if (w + 4 * r > MAX_SEGMENTS) return false
        if (!model.groundPlane) return true
        val ratio = (model.whipMeters / w) / (model.radialMeters / r)
        return ratio in 0.5..2.0 && separation / r >= diameterMeters
    }

    // Minimize the first mesh, then maximize refinement without changing the model.
    val coarse = whips.firstNotNullOfOrNull { w ->
        radials.firstOrNull { r -> validPair(w, r) }?.let { VerticalMesh(w, it) }
    } ?: return invalid(VerticalIssue.SEGMENTATION)
    val fine = whips.asReversed().firstNotNullOfOrNull { w ->
        if (w <= coarse.whip || w > 2 * coarse.whip - 1) return@firstNotNullOfOrNull null
        radials.asReversed().firstOrNull { r ->
            (r == 0 || r > coarse.radial && r <= 2 * coarse.radial - 1) && validPair(w, r)
        }?.let { VerticalMesh(w, it) }
    } ?: return invalid(VerticalIssue.REFINEMENT)
    return VerticalValidation(VerticalRequest(model, diameterMeters, frequenciesHz, coarse, fine))
}
