package local.antenna.calculator.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.math.BigDecimal
import kotlin.math.roundToLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import local.antenna.calculator.core.layout.GroundPlaneResult
import local.antenna.calculator.nec.*
import local.antenna.calculator.state.GroundPlaneDraft
import local.antenna.calculator.state.GroundPlaneField
import local.antenna.calculator.state.GroundPlaneMode
import local.antenna.calculator.state.boundedNumericText

internal fun GroundPlaneDraft.verticalModel(): VerticalModel? {
    val layout = result() as? GroundPlaneResult.Layout ?: return null
    val center = when (mode) {
        GroundPlaneMode.ESTIMATED -> value(GroundPlaneField.FREQUENCY)
        GroundPlaneMode.MANUAL -> estimatedFundamentalHertz()?.roundToLong()
    } ?: return null
    return VerticalModel.groundPlane(layout, center)
}

internal enum class VerticalTab { PARAMETERS, SWEEP, PATTERN }
internal enum class VerticalFailure { LIBRARY, SOLVER }
internal data class VerticalFields(val diameter: String, val from: String, val to: String)

// Each antenna has a separate instance. Only the small input draft survives process death.
internal class VerticalCheckViewModel(
    private val saved: SavedStateHandle,
    private val available: suspend () -> Boolean = { withContext(Dispatchers.IO) { OpenNec.available } },
    private val solve: suspend (VerticalRequest, (Int) -> Unit) -> VerticalSweep? = VerticalNec::sweep,
) : ViewModel() {
    var fields by mutableStateOf(VerticalFields("", "", ""))
        private set
    var validation by mutableStateOf(VerticalValidation())
        private set
    var tab by mutableStateOf(VerticalTab.PARAMETERS)
        private set
    var result by mutableStateOf<VerticalSweep?>(null)
        private set
    var failure by mutableStateOf<VerticalFailure?>(null)
        private set
    var progress by mutableStateOf<Int?>(null)
        private set
    var selectedIndex by mutableIntStateOf(0)
        private set
    var bound by mutableStateOf<VerticalModel?>(null)
        private set
    private var generation = 0L
    private var job: Job? = null

    fun bind(model: VerticalModel) {
        if (bound == model) return
        val limits = VerticalNec.defaults(model.centerHz)
        fun mhz(hz: Long) = BigDecimal.valueOf(hz, 6).stripTrailingZeros().toPlainString()
        val sameCenter = saved.get<Long>("center") == model.centerHz
        bound = model
        saved["center"] = model.centerHz
        edit(VerticalFields(
            saved["diameter"] ?: "8",
            if (sameCenter) saved["from"] ?: mhz(limits.first) else mhz(limits.first),
            if (sameCenter) saved["to"] ?: mhz(limits.last) else mhz(limits.last),
        ))
    }

    fun edit(input: VerticalFields) {
        val model = bound ?: return
        val next = VerticalFields(input.diameter.boundedNumericText(), input.from.boundedNumericText(), input.to.boundedNumericText())
        val checked = VerticalNec.validate(model, next.diameter, next.from, next.to)
        if (checked.request != validation.request || checked.issue != null) {
            cancel()
            result = null
        }
        fields = next
        saved["diameter"] = next.diameter
        saved["from"] = next.from
        saved["to"] = next.to
        validation = checked
    }

    fun select(index: Int) {
        if (index in (result?.base?.indices ?: return)) selectedIndex = index
    }

    fun show(target: VerticalTab) {
        if (target != VerticalTab.PARAMETERS && result == null) return
        tab = target
        failure = null
    }

    fun cancel() {
        generation++
        job?.cancel()
        job = null
        progress = null
        show(VerticalTab.PARAMETERS)
    }

    fun runCheck() {
        val request = validation.request ?: return
        if (progress != null) return
        val token = ++generation
        result = null
        failure = null
        progress = 0
        job = viewModelScope.launch {
            try {
                if (!available()) {
                    if (token == generation) failure = VerticalFailure.LIBRARY
                    return@launch
                }
                // The JNI adapter performs each solve on a worker and resumes here on Main.
                val answer = solve(request) { count -> if (token == generation) progress = count }
                if (token != generation || validation.request != request) return@launch
                if (answer == null || answer.request != request) {
                    failure = VerticalFailure.SOLVER
                } else {
                    selectedIndex = answer.initialIndex
                    result = answer
                    tab = VerticalTab.SWEEP
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: LinkageError) {
                if (token == generation) failure = VerticalFailure.LIBRARY
            } catch (_: RuntimeException) {
                if (token == generation) failure = VerticalFailure.SOLVER
            } finally {
                if (token == generation) progress = null
            }
        }
    }
}
