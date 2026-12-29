package local.antenna.calculator.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.nec.VerticalSweep
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private class VerticalSeries(result: VerticalSweep, metric: VerticalMetric) {
    val base = result.base.map(metric.value)
    val refined = result.refined.map(metric.value)
    private val values = (base + refined).filter { it.isFinite() }
    val hasInfinite = values.size != base.size + refined.size
    private val max = values.maxOrNull() ?: 2.0
    val low = if (metric == VerticalMetric.SWR) 1.0 else floor(values.min() / 5) * 5
    val high = if (metric == VerticalMetric.SWR) ceil(maxOf(2.0, max) * 2) / 2 else maxOf(low + 5, ceil(max / 5) * 5)
    val ticks = (0..4).map { low + it * (high - low) / 4 }
    private val frequencies = result.request.frequenciesHz
    private val span = (frequencies.last() - frequencies.first()).toDouble()
    val positions = frequencies.map { ((it - frequencies.first()) / span).toFloat() }
    fun nearest(fraction: Float): Int = positions.indices.minBy { abs(fraction - positions[it]) }
}

@Composable
internal fun VerticalSweepChart(
    result: VerticalSweep, metric: VerticalMetric, index: Int, numbers: VerticalNumbers,
    frequency: String, onSelect: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val series = remember(result, metric) { VerticalSeries(result, metric) }
    val style = MaterialTheme.typography.labelSmall.copy(color = colors.onSurfaceVariant)
    val measurer = rememberTextMeasurer()
    val scale = series.ticks.map { measurer.measure(numbers.axis(it), style) }
    val inset = scale.maxOf { it.size.width } + with(LocalDensity.current) { 6.dp.toPx() }
    val right = with(LocalDensity.current) { 7.dp.toPx() }
    val label = stringResource(metric.label)
    val description = stringResource(R.string.dipnec_graph, label)
    val readout = stringResource(R.string.vnr_cursor, frequency, label, numbers.format(metric, result.base[index]),
        numbers.format(metric, result.refined[index]))
    val last = result.base.lastIndex
    val select by rememberUpdatedState(onSelect)
    fun choose(x: Float, width: Int) = select(series.nearest((x - inset) / (width - inset - right)))
    val dashes = with(LocalDensity.current) { PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())) }
    val frequencies = result.request.frequenciesHz
    val ticks = listOf(0, last / 2, last).map { measurer.measure(numbers.frequency(frequencies[it]), style) }
    Canvas(Modifier.fillMaxWidth().height(166.dp * LocalDensity.current.fontScale.coerceAtMost(1.35f))
        .testTag("vnec-chart").semantics {
            contentDescription = description
            stateDescription = readout
            progressBarRangeInfo = ProgressBarRangeInfo(index.toFloat(), 0f..last.toFloat(), last - 1)
            setProgress { requested ->
                val next = requested.roundToInt().coerceIn(0, last)
                if (index != next) select(next)
                next != index
            }
        }
        .pointerInput(series, inset, right) { detectTapGestures { choose(it.x, size.width) } }
        .pointerInput(series, inset, right) {
            detectHorizontalDragGestures(onDragStart = { choose(it.x, size.width) }) { change, _ ->
                change.consume()
                choose(change.position.x, size.width)
            }
        },
    ) {
        val width = size.width - right - inset
        val top = scale.first().size.height / 2f
        val bottom = size.height - top - ticks.first().size.height - 2.dp.toPx()
        val dashed = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 3.dp.toPx()))
        fun x(i: Int) = inset + series.positions[i] * width
        fun y(value: Double) = bottom - (bottom - top) * ((value - series.low) / (series.high - series.low)).toFloat()
        series.ticks.forEachIndexed { i, tick ->
            val tickY = y(tick)
            val text = scale[i]
            drawText(text, topLeft = Offset(inset - 6.dp.toPx() - text.size.width, tickY - text.size.height / 2f))
            drawLine(colors.outlineVariant, Offset(inset, tickY), Offset(inset + width, tickY), 1.dp.toPx())
            val tickX = inset + width * i / 4
            drawLine(colors.outlineVariant, Offset(tickX, top), Offset(tickX, bottom), 1.dp.toPx(), pathEffect = dashed)
        }
        val tickY = size.height - ticks.first().size.height
        val space = size.width - ticks.first().size.width - ticks.last().size.width
        if (space >= 4.dp.toPx()) {
            drawText(ticks.first(), topLeft = Offset(0f, tickY))
            drawText(ticks.last(), topLeft = Offset(size.width - ticks.last().size.width, tickY))
            if (ticks.maxOf { it.size.width } * 3 + 12.dp.toPx() < size.width)
                drawText(ticks[1], topLeft = Offset((size.width - ticks[1].size.width) / 2, tickY))
        }
        if (metric == VerticalMetric.X_OHM && series.low < 0 && series.high > 0) {
            drawLine(colors.outline, Offset(inset, y(0.0)), Offset(inset + width, y(0.0)), 1.5.dp.toPx(), pathEffect = dashes)
        }
        fun trace(values: List<Double>, color: Color, effect: PathEffect?) {
            val path = Path()
            values.forEachIndexed { i, value ->
                if (!value.isFinite()) return@forEachIndexed
                if (i == 0 || !values[i - 1].isFinite()) path.moveTo(x(i), y(value))
                else path.lineTo(x(i), y(value))
                if (series.hasInfinite) drawCircle(color, 2.dp.toPx(), Offset(x(i), y(value)))
            }
            drawPath(path, color, style = Stroke(width = 2.dp.toPx(), pathEffect = effect))
        }
        trace(series.refined, colors.tertiary, dashes)
        trace(series.base, colors.primary, null)
        drawLine(colors.secondary, Offset(x(index), top), Offset(x(index), bottom), 1.3.dp.toPx())
        if (series.base[index].isFinite()) {
            val marker = Offset(x(index), y(series.base[index]))
            drawCircle(colors.surfaceContainerLow, 6.dp.toPx(), marker)
            drawCircle(colors.primary, 4.5.dp.toPx(), marker)
        }
    }
    val coarse = result.request.coarse
    val fine = result.request.fine
    val mixed = listOf(coarse, fine).any { it.radial != 0 && it.radial != it.whip }
    val compact = LocalDensity.current.fontScale <= 1.25f && !mixed
    @Composable fun Key(caption: String, color: Color, dashed: Boolean) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(24.dp, 3.dp)) {
                drawLine(color, Offset(0f, center.y), Offset(size.width, center.y), 2.dp.toPx(), pathEffect = if (dashed) dashes else null)
            }
            Text(caption, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        }
    }
    if (compact) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Key(coarse.segmentLabel(), colors.primary, false)
        Key(fine.segmentLabel(), colors.tertiary, true)
        Text(stringResource(R.string.vnr_axis), style = MaterialTheme.typography.labelMedium)
    } else {
        Text(stringResource(R.string.vnr_range, numbers.frequency(frequencies.first()), numbers.frequency(frequencies.last())),
            style = MaterialTheme.typography.labelMedium)
        Key(coarse.segmentLabel(), colors.primary, false)
        Key(fine.segmentLabel(), colors.tertiary, true)
    }
    if (series.hasInfinite) Text(stringResource(R.string.vnr_infinite), style = MaterialTheme.typography.bodySmall)
}
