package local.antenna.calculator.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.core.trimming.*
import local.antenna.calculator.core.units.*
import local.antenna.calculator.state.*
import kotlin.math.*

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import local.antenna.calculator.measurements.MeasurementTrace

internal fun resonanceCrossings(trace: MeasurementTrace): List<Double> {
    val result = mutableListOf<Double>()
    var last: Double? = null
    var frequency = 0.0
    for (point in trace.sweep.points) {
        val x = point.impedance(trace.sweep.referenceOhms)?.second?.takeIf { it.isFinite() }
        val prev = last
        if (x == 0.0 && prev != 0.0) result.add(point.hertz)
        else if (x != null && prev != null && prev * x < 0) {
            result.add(frequency + (point.hertz-frequency) * (-prev / (x-prev)))
        }
        last = x
        frequency = point.hertz
    }
    return result
}

@Composable
internal fun VnaFrequencyPicker(
    traces: List<MeasurementTrace>, state: CalculatorUiState,
    event: (CalculatorEvent) -> Unit, openMeasurements: () -> Unit,
) {
    var show by remember { mutableStateOf(false) }
    var slot by remember(traces) { mutableIntStateOf(0) }
    val context = LocalContext.current
    val current = state.draft[FieldKey.MEASURED]
    var source by rememberSaveable(state.draft.settings.antennaType) { mutableStateOf("") }
    var previous by rememberSaveable(state.draft.settings.antennaType) { mutableStateOf("") }
    LaunchedEffect(current.text) { if (previous != current.text) source = "" }
    TextButton(onClick = { if (traces.isEmpty()) openMeasurements() else show = true },
        modifier = Modifier.testTag("tuning-vna")) { Text(stringResource(if (traces.isEmpty()) R.string.mc_load else R.string.mc_vna)) }
    if (source.isNotEmpty()) Text(source, style = MaterialTheme.typography.bodySmall)
    val trace = traces.getOrNull(slot) ?: return
    if (!show) return
    val points = trace.sweep.points
    val zeros = remember(trace) { resonanceCrossings(trace) }
    val minimum = remember(trace) { points.filter { it.swr?.isFinite() == true }.minByOrNull { it.swr!! } }
    var method by remember(trace) { mutableIntStateOf(if (zeros.isEmpty()) 1 else 0) }
    var index by remember(trace, method) { mutableIntStateOf(0) }
    val choices = listOf(stringResource(R.string.mc_zero), stringResource(R.string.mc_minimum), stringResource(R.string.mc_point))
    val count = when (method) { 0 -> zeros.size; 1 -> if (minimum == null) 0 else 1; else -> points.size }
    val selected = when (method) {
        0 -> zeros.getOrNull(index)
        1 -> minimum?.hertz
        else -> points.getOrNull(index)?.hertz
    }?.roundToLong()
    val hz = selected?.takeIf { it in Frequency.MIN_HERTZ..Frequency.MAX_HERTZ }
    AppAlertDialog(onDismissRequest = { show = false }, title = { Text(stringResource(R.string.mc_source)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (traces.size > 1) ToolTabs(traces.map { it.name }, slot) { slot = it }
                Text(trace.name)
                choices.forEachIndexed { i, label ->
                    FilterChip(method == i, { method = i }, label = { Text(label) })
                }
                if (count > 1) {
                    Slider(index.toFloat(), { index = it.roundToInt() }, valueRange = 0f..(count-1).toFloat())
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton({ index-- }, enabled = index > 0) { Text("−") }
                        Text("${index+1} / $count")
                        TextButton({ index++ }, enabled = index < count-1) { Text("+") }
                    }
                }
                Text(hz?.let { context.frequencyWithUnit(it, FrequencyUnit.MEGAHERTZ) } ?: "—",
                    style = MaterialTheme.typography.titleLarge)
                HelpText(R.string.mc_cross)
            }
        },
        confirmButton = { TextButton(enabled = hz != null, onClick = {
            val value = Frequency.ofHertz(checkNotNull(hz)).inUnit(FrequencyUnit.valueOf(current.unit)).inputText()
            previous = value
            source = trace.name + " · " + choices[method]
            event(CalculatorEvent.Edit(FieldKey.MEASURED, value))
            show = false
        }) { Text(stringResource(R.string.mc_select)) } },
        dismissButton = { TextButton({ show = false }) { Text(stringResource(R.string.lab_close)) } })
}

@Composable
internal fun FrequencyShift(state: CalculatorUiState) {
    val r = state.trimming.measured.frequency().validValue()?.hertz ?: return
    val target = state.trimming.target.frequency().validValue()?.hertz ?: return
    if (target == r) {
        Text(stringResource(R.string.mc_equal), color = MaterialTheme.colorScheme.primary)
        return
    }
    val context = LocalContext.current
    val c = MaterialTheme.colorScheme
    val delta = target - r
    Text("Δf = " + context.frequencyWithUnit(abs(delta), FrequencyUnit.MEGAHERTZ).let { if (delta > 0) "+$it" else "−$it" } +
        "  (" + matchingNumber(context, 100.0*delta/r, 2) + " %)", color = c.primary)
    Canvas(Modifier.fillMaxWidth().height(22.dp)) {
        drawLine(c.outline,Offset(0f,center.y),Offset(size.width,center.y))
        repeat(25) {
            val x = size.width*it/24
            drawLine(c.outline, Offset(x,center.y-4), Offset(x,center.y+4))
        }
        drawCircle(c.secondary,6.dp.toPx(),Offset(size.width * if (r < target) .12f else .88f,center.y))
        drawCircle(c.primary,6.dp.toPx(),Offset(size.width * if (r < target) .88f else .12f,center.y))
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        listOf(r,target).sorted().forEach {
            Text(context.frequencyWithUnit(it,FrequencyUnit.MEGAHERTZ),
                color = if (it == r) c.secondary else c.primary, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
internal fun TuningSteps(state: CalculatorUiState, event: (CalculatorEvent) -> Unit, estimated: Boolean, onNext: () -> Unit) {
    var whip by rememberSaveable { mutableStateOf(longArrayOf()) }
    var dipole by rememberSaveable { mutableStateOf(longArrayOf()) }
    val symmetric = state.draft.settings.antennaType == AntennaType.SYMMETRIC_DIPOLE
    val values = if (symmetric) dipole else whip
    val result = state.trimming.result
    val context = LocalContext.current
    val unit = state.draft.settings.trimmingLengthUnit
    ScalingDetails(R.string.mc_steps) {
        HelpText(R.string.mc_history)
        values.toList().chunked(3).forEachIndexed { i, (l,r,t) ->
            Text("${i+1}. " + formatLength(context, l / 1e9, unit) + " · " +
                context.frequencyWithUnit(r, FrequencyUnit.MEGAHERTZ) + " → " +
                context.frequencyWithUnit(t, FrequencyUnit.MEGAHERTZ))
        }
        OutlinedButton(onClick = {
            val data = checkNotNull(result).input
            val next = (values + longArrayOf(data.actualLength.nanometers, data.measuredFrequency.hertz,
                data.targetFrequency.hertz)).takeLast(60).toLongArray()
            if (symmetric) dipole = next else whip = next
        }, enabled = !estimated && result != null, modifier = Modifier.testTag("record-step")) {
            Text(stringResource(R.string.mc_log))
        }
        if (!estimated && values.isNotEmpty()) TextButton(onClick = {
            event(CalculatorEvent.Edit(FieldKey.MEASURED, ""))
            onNext()
        }) { Text(stringResource(R.string.mc_next)) }
    }
}
