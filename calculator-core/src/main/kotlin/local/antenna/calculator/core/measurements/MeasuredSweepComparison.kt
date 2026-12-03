package local.antenna.calculator.core.measurements

data class MeasuredSwrMaximum(val hertz: Double, val swr: Double)

data class MeasuredImpedanceChange(val hertz: Double, val resistance: Double?, val reactance: Double?)

data class MeasuredSweepComparison(
    val before: MeasuredSwrMaximum,
    val after: MeasuredSwrMaximum,
    val changes: List<MeasuredImpedanceChange>,
) {
    val deltaMaximumSwr: Double? get() = (after.swr - before.swr).takeUnless(Double::isNaN)
}

/** Maximum on actual samples inside [bandHz], with the lower frequency first on a tie. */
fun S11Sweep.measuredSwrMaximum(bandHz: ClosedFloatingPointRange<Double>): MeasuredSwrMaximum? =
    maximumOnSamples(points.filter { it.hertz in bandHz })

/** Caller confirms the common physical reference plane. Frequencies are matched in hertz without resampling. */
fun compareMeasuredSweeps(
    before: S11Sweep,
    after: S11Sweep,
    bandHz: ClosedFloatingPointRange<Double>,
    sameReferencePlane: Boolean,
): MeasuredSweepComparison? {
    if (!sameReferencePlane || before.referenceOhms != after.referenceOhms) return null
    val afterByFrequency = after.points.associateBy { it.hertz }
    val pairs = before.points.filter { it.hertz in bandHz }.mapNotNull { point ->
        afterByFrequency[point.hertz]?.let { point to it }
    }

    val maximumBefore = maximumOnSamples(pairs.map { it.first }) ?: return null
    val maximumAfter = maximumOnSamples(pairs.map { it.second }) ?: return null
    val changes = pairs.map { (first, second) ->
        val zBefore = first.impedance(before.referenceOhms)
        val zAfter = second.impedance(after.referenceOhms)
        if (zBefore == null || zAfter == null) {
            MeasuredImpedanceChange(first.hertz, null, null)
        } else {
            MeasuredImpedanceChange(
                first.hertz,
                zAfter.first - zBefore.first,
                zAfter.second - zBefore.second,
            )
        }
    }
    return MeasuredSweepComparison(maximumBefore, maximumAfter, changes)
}

private fun maximumOnSamples(points: List<S11Point>): MeasuredSwrMaximum? {
    val values = points.map { MeasuredSwrMaximum(it.hertz, it.swr ?: return null) }
    return values.minWithOrNull(compareByDescending<MeasuredSwrMaximum> { it.swr }.thenBy { it.hertz })
}
