package local.antenna.calculator.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.nec.VerticalPoint
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val ANGLE_STEP = 5

@Composable
internal fun VerticalElevation(
    point: VerticalPoint, groundPlane: Boolean, numbers: VerticalNumbers, elevation: Int, onElevation: (Int) -> Unit,
) {
    val lower = if (groundPlane) -90 else 0
    val index = (90 - elevation) / ANGLE_STEP
    val maximum = point.peakIndex
    val peak = checkNotNull(point.gainDbi[maximum])
    val angle = stringResource(R.string.vnr_elevation)
    val selected = point.gainDbi[index]?.let { numbers.gain(it) + " dBi" } ?: stringResource(R.string.vnr_null)
    val text = "$elevation° · $selected"
    val card = MaterialTheme.colorScheme
    val label = MaterialTheme.typography.labelMedium
    val hint = MaterialTheme.typography.bodySmall
    Text(stringResource(R.string.vnr_cut), style = label, color = card.onSurfaceVariant)
    ElevationChart(point.gainDbi, index, peak, groundPlane)
    Text(text, style = MaterialTheme.typography.titleLarge, color = card.primary,
        modifier = Modifier.testTag("vnec-selected-gain"))
    Slider(value = elevation.toFloat(), onValueChange = { onElevation((it / ANGLE_STEP).roundToInt() * ANGLE_STEP) },
        valueRange = lower.toFloat()..90f, steps = point.gainDbi.size - 2,
        modifier = Modifier.fillMaxWidth().testTag("vnec-elevation").semantics {
            contentDescription = angle
            stateDescription = text
        })
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("$lower°", style = label)
        if (groundPlane) Text("0°", style = label)
        Text("90°", style = label)
    }
    VerticalReadout(stringResource(R.string.vnr_maximum), numbers.gain(peak) + " dBi · ${point.elevation(maximum)}°")
    Text(stringResource(R.string.vnr_pattern_note), style = hint, color = card.onSurfaceVariant)
    Text(stringResource(if (groundPlane) R.string.vnr_gp_cut else R.string.vnr_whip_cut),
        style = hint, color = card.onSurfaceVariant)
}

@Composable
private fun ElevationChart(gains: List<Double?>, index: Int, peak: Double, groundPlane: Boolean) {
    val colors = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelSmall.copy(color = colors.onSurfaceVariant)
    val description = stringResource(R.string.vnr_pattern)
    Canvas(Modifier.widthIn(max = 440.dp).fillMaxWidth().aspectRatio(if (groundPlane) 1.08f else 1.88f)
        .semantics { contentDescription = description }) {
        val xInset = measurer.measure("0°", style).size.width + 10.dp.toPx()
        val yInset = measurer.measure("−90°", style).size.height + 5.dp.toPx()
        val origin = if (groundPlane) center else Offset(center.x, size.height - yInset / 2)
        val radius = minOf(center.x - xInset, origin.y - yInset)
        fun coords(degrees: Int, length: Float): Offset {
            val a = Math.toRadians(degrees.toDouble())
            return origin + Offset(cos(a).toFloat(), -sin(a).toFloat()) * length
        }
        fun label(value: String, at: Offset) {
            val glyph = measurer.measure(value, style)
            drawText(glyph, topLeft = at - Offset(glyph.size.width / 2f, glyph.size.height / 2f))
        }
        val outline = Stroke(1.dp.toPx())
        for (ring in 1..4) {
            val r = radius * ring / 4
            if (groundPlane) drawCircle(colors.outlineVariant, r, origin, style = outline)
            else drawArc(colors.outlineVariant, 180f, 180f, false, origin - Offset(r, r), Size(2 * r, 2 * r), style = outline)
        }
        for (a in 30 until (if (groundPlane) 360 else 180) step 30)
            drawLine(colors.outlineVariant, origin, coords(a, radius), 1.dp.toPx())
        val margin = yInset / 2 + 3.dp.toPx()
        label("0°", coords(0, radius + xInset / 2))
        label("0°", coords(180, radius + xInset / 2))
        label("90°", coords(90, radius + margin))
        if (groundPlane) label("−90°", coords(-90, radius + margin))
        if (measurer.measure("−30°", style).size.width < radius / 2) {
            for (a in listOf(30, 60)) {
                label("$a°", coords(a, radius + margin))
                if (groundPlane) label("−$a°", coords(-a, radius + margin))
            }
        }
        if (measurer.measure("−10", style).size.height < radius / 4) {
            for (i in 1..3) label("−${i * 10}", coords(90, radius * (4 - i) / 4) - Offset(14.dp.toPx(), 0f))
        }

        // The opposite half of this cut is symmetric for the two supported geometries.
        fun sample(i: Int): Offset {
            val gain = gains[i] ?: return origin
            val relative = (1 + (gain - peak) / 40).coerceIn(0.0, 1.0)
            return coords(90 - i * ANGLE_STEP, radius * relative.toFloat())
        }
        val line = Path().apply {
            moveTo(origin.x, origin.y)
            for (i in gains.indices) sample(i).let { lineTo(it.x, it.y) }
            for (i in gains.indices.reversed()) sample(i).let { lineTo(2 * origin.x - it.x, it.y) }
            close()
        }
        drawPath(line, colors.primary.copy(alpha = .09f))
        drawPath(line, colors.primary, style = Stroke(2.dp.toPx()))
        drawLine(colors.outline, coords(180, radius), coords(0, radius), 1.dp.toPx())
        drawLine(colors.feedMarker, origin, coords(90 - index * ANGLE_STEP, radius), 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())))
        drawCircle(colors.surfaceContainerLow, 6.dp.toPx(), sample(index))
        drawCircle(colors.feedMarker, 4.5.dp.toPx(), sample(index))
    }
}
