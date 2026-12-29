package local.antenna.calculator.nec

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import local.antenna.calculator.core.input.FieldState
import local.antenna.calculator.core.input.PositiveDecimalParser
import local.antenna.calculator.core.input.QuantityInput
import local.antenna.calculator.core.units.Frequency
import local.antenna.calculator.core.units.FrequencyUnit

internal object VerticalNec {
    private const val INTERVALS = 20
    private val allowedHz = Frequency.MIN_HERTZ..Frequency.MAX_HERTZ

    fun defaults(centerHz: Long): LongRange {
        // The inverse estimate from a manually measured whip can be outside the solver range.
        val center = centerHz.coerceIn(0L, 2 * allowedHz.last)
        fun limit(percent: Int) = ((center * percent + 50) / 100).coerceIn(allowedHz)
        return limit(95)..limit(105)
    }

    private fun decimal(text: String) = (PositiveDecimalParser.parse(text) as? FieldState.Valid)?.value

    private fun mhzToHz(text: String) =
        (QuantityInput.frequency(text, FrequencyUnit.MEGAHERTZ) as? FieldState.Valid)?.value?.hertz

    fun validate(model: VerticalModel, diameterMm: String, fromMhz: String, toMhz: String): VerticalValidation {
        val diameter = decimal(diameterMm)?.movePointLeft(3)?.toDouble()
            ?: return VerticalValidation(issue = VerticalIssue.DIAMETER)
        val lower = mhzToHz(fromMhz) ?: return VerticalValidation(issue = VerticalIssue.FROM)
        val upper = mhzToHz(toMhz) ?: return VerticalValidation(issue = VerticalIssue.TO)
        if (upper - lower < INTERVALS) return VerticalValidation(issue = VerticalIssue.RANGE)
        // Round each position independently in integer hertz. The two grids use identical endpoints.
        val grid = (0..INTERVALS).map { lower + ((upper - lower) * it + INTERVALS / 2) / INTERVALS }
        return planVerticalSweep(model, diameter, grid)
    }

    suspend fun sweep(request: VerticalRequest, onProgress: (Int) -> Unit = {}): VerticalSweep? {
        if (!OpenNec.available) return null
        val model = request.model
        return runVerticalSweep(request, onProgress) { mesh, frequency ->
            VerticalNative.point(
                model.groundPlane, model.whipMeters, model.radialMeters, model.angleTenths,
                request.diameterMeters, mesh.whip, mesh.radial, frequency,
            )
        }
    }
}

/** The native call for one frequency is serialized off the UI thread by VerticalNative. */
internal suspend fun runVerticalSweep(
    request: VerticalRequest,
    onProgress: (Int) -> Unit,
    solve: suspend (VerticalMesh, Long) -> DoubleArray?,
): VerticalSweep? {
    val context = currentCoroutineContext()
    var completed = 0
    suspend fun series(mesh: VerticalMesh): List<VerticalPoint>? = request.frequenciesHz.map { frequency ->
        context.ensureActive()
        val raw = solve(mesh, frequency)
        context.ensureActive()
        val point = decodeVerticalPoint(request.model.groundPlane, frequency, raw ?: return null) ?: return null
        onProgress(++completed)
        point
    }
    val base = series(request.coarse) ?: return null
    val refined = series(request.fine) ?: return null
    context.ensureActive()
    return VerticalSweep(request, base, refined)
}
