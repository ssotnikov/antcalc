package local.antenna.calculator.nec

import kotlin.math.abs
import local.antenna.calculator.core.matching.MatchingMeasure
import local.antenna.calculator.core.matching.matchingFromImpedance

/** Gain in dBi in order of increasing NEC theta, with null for radiation nulls. */
internal data class VerticalPoint(
    val frequencyHz: Long,
    val resistance: Double,
    val reactance: Double,
    val swr: Double,
    val gainDbi: List<Double?>,
) {
    val peakIndex: Int = gainDbi.indices.maxBy { gainDbi[it] ?: Double.NEGATIVE_INFINITY }
    fun elevation(index: Int): Int = 90 - index * 5
}

internal fun decodeVerticalPoint(
    groundPlane: Boolean, frequencyHz: Long, values: DoubleArray,
): VerticalPoint? {
    val angles = if (groundPlane) 37 else 19
    if (values.size != 2 + angles || values.any { !it.isFinite() }) return null
    val r = values[0]
    val x = values[1]
    if (r !in 0.0..1e6 || x !in -1e6..1e6) return null
    val swr = when (val value = matchingFromImpedance(r, x, 50.0).swr) {
        is MatchingMeasure.Finite -> value.value
        MatchingMeasure.Infinite -> Double.POSITIVE_INFINITY
    }
    val gains = List(angles) { index ->
        // Both models have an axial null. Do not display a solver floor such as −999.99 dBi.
        values[index + 2].takeUnless { index == 0 || index == 36 || it <= -999.0 }
    }
    if (gains.all { it == null }) return null
    return VerticalPoint(frequencyHz, r, x, swr, gains)
}

internal data class VerticalResonance(
    val fromHz: Double,
    val toHz: Double = fromHz,
    val interpolated: Boolean = false,
)

/** Only adjacent valid samples may bracket a zero. Collapse runs of exact zeros into one interval. */
internal fun verticalResonances(points: List<VerticalPoint?>, centerHz: Long): List<VerticalResonance> {
    val found = mutableListOf<VerticalResonance>()
    var index = 0
    while (index < points.size) {
        val p = points[index]
        val next = points.getOrNull(index + 1)
        if (p != null && p.reactance == 0.0) {
            var end: VerticalPoint = p
            while (points.getOrNull(index + 1)?.reactance == 0.0) {
                end = checkNotNull(points[++index])
            }
            found += VerticalResonance(p.frequencyHz.toDouble(), end.frequencyHz.toDouble())
        } else if (p != null && next != null && next.reactance != 0.0 &&
            (p.reactance < 0) != (next.reactance < 0)
        ) {
            val position = -p.reactance / (next.reactance - p.reactance)
            found += VerticalResonance(p.frequencyHz + position * (next.frequencyHz - p.frequencyHz), interpolated = true)
        }
        index++
    }
    return found.sortedWith(compareBy<VerticalResonance> {
        maxOf(it.fromHz - centerHz, centerHz - it.toHz, 0.0)
    }.thenBy { it.fromHz })
}

internal data class VerticalSweep(
    val request: VerticalRequest,
    val base: List<VerticalPoint>,
    val refined: List<VerticalPoint>,
) {
    private val byDistance = compareBy<Int> { abs(base[it].frequencyHz - request.model.centerHz) }
        .thenBy { base[it].frequencyHz }
    val initialIndex: Int = base.indices.minWith(byDistance)
    private val minimum = base.minOf { it.swr }
    val minimumIndices: List<Int> = base.indices.filter { base[it].swr == minimum }
    val minimumIndex: Int = minimumIndices.minWith(byDistance)
    val resonances: List<VerticalResonance> = verticalResonances(base, request.model.centerHz)
}
