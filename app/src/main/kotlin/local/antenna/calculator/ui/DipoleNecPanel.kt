@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package local.antenna.calculator.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.core.input.FieldState
import local.antenna.calculator.core.input.PositiveDecimalParser
import local.antenna.calculator.core.layout.YagiScaling.Element
import local.antenna.calculator.nec.OpenNec
import local.antenna.calculator.state.boundedNumericText
import java.math.BigDecimal
import kotlin.math.abs
import kotlin.math.roundToInt

private const val DIP_STEP_COUNT = 20
private const val DIP_LOW_HZ = 100_000L
private const val DIP_HIGH_HZ = 6_000_000_000L

private data class DipoleRequest(
    val element: Element,
    val frequencies: List<Long>,
    val coarse: List<Int>,
    val fine: List<Int>?,
)

private data class DipoleSweep(val base: List<OpenNec.Point>, val refined: List<OpenNec.Point>?)

private enum class DipoleMetric(val label: Int, val extract: (OpenNec.Point) -> Double) {
    RESISTANCE(R.string.dipnec_r, OpenNec.Point::resistance),
    REACTANCE(R.string.dipnec_x, OpenNec.Point::reactance),
    SWR(R.string.dipnec_swr, OpenNec.Point::swr),
}

@Composable
internal fun DipoleNecPanel(lengthMeters: Double, centerHz: Long, onLeaveInput: () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    if (!expanded) {
        OutlinedButton(onClick = { onLeaveInput(); expanded = true },
            modifier = Modifier.fillMaxWidth().testTag("dipnec-open")) {
            Text(stringResource(R.string.dipnec_open))
        }
        return
    }

    var length by rememberSaveable(lengthMeters) {
        mutableStateOf(BigDecimal.valueOf(lengthMeters).movePointRight(3).stripTrailingZeros().toPlainString())
    }
    var diameter by rememberSaveable { mutableStateOf("8") }
    val halfSpan = (centerHz / 20).coerceAtLeast(DIP_STEP_COUNT.toLong())
    var from by rememberSaveable(centerHz) {
        mutableStateOf(dipoleMhzInput((centerHz - halfSpan).coerceIn(DIP_LOW_HZ, DIP_HIGH_HZ - DIP_STEP_COUNT)))
    }
    var to by rememberSaveable(centerHz) {
        mutableStateOf(dipoleMhzInput((centerHz + halfSpan).coerceIn(DIP_LOW_HZ + DIP_STEP_COUNT, DIP_HIGH_HZ)))
    }
    var metric by rememberSaveable { mutableStateOf(DipoleMetric.SWR) }
    var selection by rememberSaveable { mutableIntStateOf(DIP_STEP_COUNT / 2) }

    val element = remember(length, diameter) {
        val lengthValue = dipoleNumber(length)?.movePointLeft(3)?.toDouble()
        val diameterValue = dipoleNumber(diameter)?.movePointLeft(3)?.toDouble()
        if (lengthValue != null && diameterValue != null) Element(0.0, lengthValue, diameterValue) else null
    }
    val lowerHz = remember(from) { dipoleFrequency(from) }
    val upperHz = remember(to) { dipoleFrequency(to) }
    val validRange = lowerHz != null && upperHz != null && upperHz - lowerHz >= DIP_STEP_COUNT
    val plan = if (element != null && upperHz != null && validRange) OpenNec.segmentation(listOf(element), upperHz) else null
    val candidate = if (element != null && lowerHz != null && upperHz != null && plan != null && plan.issue == null) {
        val grid = (0..DIP_STEP_COUNT).map { lowerHz + (upperHz - lowerHz) * it / DIP_STEP_COUNT }
        DipoleRequest(element, grid, plan.counts, OpenNec.finerSegments(listOf(element), plan.counts))
    } else null

    var pending by remember(length, diameter, from, to) { mutableStateOf<DipoleRequest?>(null) }
    var result by remember(length, diameter, from, to) { mutableStateOf<DipoleSweep?>(null) }
    var failed by remember(length, diameter, from, to) { mutableStateOf(false) }
    LaunchedEffect(pending) {
        val request = pending ?: return@LaunchedEffect
        val geometry = listOf(request.element)
        val base = OpenNec.sweep(geometry, request.coarse, 0, request.frequencies)
        val fine = if (base != null && request.fine != null) OpenNec.sweep(geometry, request.fine, 0, request.frequencies) else null
        result = base?.let { DipoleSweep(it, fine) }
        failed = result == null
        selection = DIP_STEP_COUNT / 2
        pending = null
    }

    OutlinedCard(Modifier.fillMaxWidth().testTag("dipnec-panel")) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.dipnec_open), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.dipnec_conditions, OpenNec.VERSION))
            DipoleField(length, R.string.dipnec_length, "dipnec-length") { length = it }
            DipoleField(diameter, R.string.dipnec_diameter, "dipnec-diameter") { diameter = it }
            DipoleField(from, R.string.dipnec_from, "dipnec-from") { from = it }
            DipoleField(to, R.string.dipnec_to, "dipnec-to") { to = it }
            val issue = when {
                !OpenNec.available -> R.string.dipnec_unavailable
                !validRange -> R.string.dipnec_bad_range
                element == null || plan?.issue != null -> R.string.dipnec_bad_wire
                failed -> R.string.dipnec_failed
                else -> null
            }
            if (issue != null) Text(stringResource(issue), color = MaterialTheme.colorScheme.error)

            if (pending == null) {
                Button(onClick = {
                    onLeaveInput()
                    result = null
                    failed = false
                    pending = candidate
                }, enabled = candidate != null && OpenNec.available, modifier = Modifier.testTag("dipnec-run")) {
                    Text(stringResource(R.string.dipnec_run))
                }
            } else {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                OutlinedButton(onClick = { pending = null }) { Text(stringResource(R.string.dipnec_cancel)) }
            }

            val sweep = result
            if (sweep != null && candidate != null) {
                if (sweep.refined == null) Text(stringResource(R.string.dipnec_no_refinement))
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    DipoleMetric.entries.forEachIndexed { index, item ->
                        SegmentedButton(metric == item, { metric = item },
                            SegmentedButtonDefaults.itemShape(index, DipoleMetric.entries.size), icon = {}) {
                            Text(stringResource(item.label))
                        }
                    }
                }
                DipoleGraph(sweep, metric, selection) { selection = it }
                val context = LocalContext.current
                val point = sweep.base[selection]
                val frequency = stringResource(R.string.dipnec_frequency, matchingNumber(context, point.frequencyHz / 1e6, 6))
                Text(frequency, modifier = Modifier.testTag("dipnec-marker"))
                val selector = stringResource(R.string.dipnec_frequency_picker)
                Slider(selection.toFloat(), { selection = it.roundToInt() },
                    valueRange = 0f..sweep.base.lastIndex.toFloat(), steps = sweep.base.lastIndex - 1,
                    modifier = Modifier.semantics { contentDescription = selector })
                val heading = stringResource(metric.label)
                val baseValue = metric.extract(point)
                Text(stringResource(R.string.dipnec_count_value, candidate.coarse.single(), heading,
                    matchingNumber(context, baseValue, 4)), color = MaterialTheme.colorScheme.primary)
                val fine = sweep.refined?.get(selection)
                if (fine != null && candidate.fine != null) {
                    val fineValue = metric.extract(fine)
                    Text(stringResource(R.string.dipnec_count_value, candidate.fine.single(), heading,
                        matchingNumber(context, fineValue, 4)), color = MaterialTheme.colorScheme.tertiary)
                    Text(stringResource(R.string.dipnec_delta, heading,
                        matchingNumber(context, fineValue - baseValue, 4)))
                }
            }
            OutlinedButton(onClick = { expanded = false }) { Text(stringResource(R.string.dipnec_close)) }
        }
    }
}

@Composable
private fun DipoleField(value: String, label: Int, tag: String, change: (String) -> Unit) {
    AppTextField(value, { change(it.boundedNumericText()) }, Modifier.fillMaxWidth().testTag(tag),
        label = stringResource(label), singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
}

@Composable
private fun DipoleGraph(sweep: DipoleSweep, metric: DipoleMetric, selection: Int, select: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(R.string.dipnec_graph, stringResource(metric.label))
    val latestSelect by rememberUpdatedState(select)
    val context = LocalContext.current
    val values = remember(sweep, metric) {
        listOfNotNull(sweep.base, sweep.refined).map { points -> points.map(metric.extract) }
    }
    val low = values.minOf { it.min() }
    val high = values.maxOf { it.max() }
    val spread = (high - low).coerceAtLeast(maxOf(abs(high) * .00001, .00001))
    val lastIndex = sweep.base.lastIndex
    Text(stringResource(R.string.dipnec_y_range, matchingNumber(context, low), matchingNumber(context, high)),
        style = MaterialTheme.typography.labelMedium)
    Canvas(Modifier.fillMaxWidth().height(132.dp).semantics { contentDescription = label }
        .pointerInput(lastIndex) {
            detectTapGestures { latestSelect(((it.x / size.width) * lastIndex).roundToInt().coerceIn(0, lastIndex)) }
        }) {
        fun x(index: Int) = size.width * index / lastIndex
        fun y(value: Double) = size.height * (1f - ((value - low) / spread).toFloat()) * .9f + size.height * .05f
        for (i in 0..4) {
            val py = i * size.height / 4
            drawLine(colors.outlineVariant, Offset(0f, py), Offset(size.width, py))
        }
        drawLine(colors.outline, Offset(x(selection), 0f), Offset(x(selection), size.height))
        values.forEachIndexed { index, series ->
            val color = if (index == 0) colors.primary else colors.tertiary
            val path = Path().apply {
                moveTo(0f, y(series.first()))
                for (i in 1..series.lastIndex) lineTo(x(i), y(series[i]))
            }
            val dash = if (index == 0) null else PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 5.dp.toPx()))
            drawPath(path, color, style = Stroke(width = 2.dp.toPx(), pathEffect = dash))
            drawCircle(color, 3.5.dp.toPx(), Offset(x(selection), y(series[selection])))
        }
    }
}

private fun dipoleNumber(value: String): BigDecimal? =
    (PositiveDecimalParser.parse(value) as? FieldState.Valid)?.value

private fun dipoleMhzInput(hertz: Long): String = BigDecimal.valueOf(hertz, 6).stripTrailingZeros().toPlainString()
private fun dipoleFrequency(text: String): Long? = dipoleNumber(text)?.movePointRight(6)?.let { frequency ->
    runCatching { frequency.longValueExact() }.getOrNull()?.takeIf { it in DIP_LOW_HZ..DIP_HIGH_HZ }
}
