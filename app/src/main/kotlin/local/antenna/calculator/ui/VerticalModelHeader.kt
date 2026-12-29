package local.antenna.calculator.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.nec.VerticalModel
import kotlin.math.*

@Composable
internal fun VerticalModelHeader(model: VerticalModel, diameter: String) {
    val context = LocalContext.current
    val isGp = model.groundPlane
    val colors = MaterialTheme.colorScheme
    val title = if (isGp) stringResource(R.string.vnec_radials, matchingNumber(context, model.angleTenths / 10.0, 1))
        else stringResource(R.string.vnec_ideal)
    val whip = stringResource(R.string.vnec_whip, matchingNumber(context, model.whipMeters * 1000))
    val diameterValue = diameter.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
    val suffix = if (diameterValue == null) "" else " · " + stringResource(R.string.vnec_diam, diameter)
    val detail = @Composable {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(whip + suffix, style = MaterialTheme.typography.bodyMedium)
            if (isGp) Text(stringResource(R.string.vnec_each, matchingNumber(context, model.radialMeters * 1000)),
                style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(if (isGp) R.string.vnec_gp_hint else R.string.vnec_ideal_hint),
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
    VerticalCard {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth < 266.dp * LocalDensity.current.fontScale) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    VerticalGeometry(model, Modifier.align(Alignment.CenterHorizontally).size(124.dp))
                    detail()
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    VerticalGeometry(model, Modifier.width(minOf(150.dp, this@BoxWithConstraints.maxWidth * .4f)).aspectRatio(1f))
                    detail()
                }
            }
        }
    }
}

@Composable
private fun VerticalGeometry(model: VerticalModel, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier) {
        val centerX = size.width / 2f
        val stroke = 2.5.dp.toPx()
        val feed: Offset
        if (model.groundPlane) {
            val slope = Math.toRadians(model.angleTenths / 10.0)
            val radius = model.radialMeters * cos(slope)
            val drop = model.radialMeters * sin(slope)
            // Oblique projection. All four radials share the same origin, slope and length.
            val offsets = List(4) { i ->
                val azimuth = PI * (.075 + .5 * i)
                Offset((radius * cos(azimuth)).toFloat(), (drop + .33 * radius * sin(azimuth)).toFloat())
            }
            val top = minOf(-model.whipMeters.toFloat(), offsets.minOf { it.y })
            val bottom = offsets.maxOf { it.y }
            val scale = .88f * min(size.width / (2 * offsets.maxOf { abs(it.x) }), size.height / (bottom - top))
            feed = Offset(centerX, (size.height - scale * (bottom + top)) / 2)
            for (end in offsets) {
                drawLine(colors.primary, feed, feed + end * scale, stroke, StrokeCap.Round)
            }
            drawLine(colors.secondary, feed, feed - Offset(0f, model.whipMeters.toFloat() * scale),
                stroke * 1.6f, StrokeCap.Round)
        } else {
            fun p(x: Float, y: Float) = Offset(size.width * x, size.height * y)
            val plane = Path().apply {
                moveTo(size.width * .04f, size.height * .9f)
                lineTo(size.width * .27f, size.height * .62f)
                lineTo(size.width * .96f, size.height * .62f)
                lineTo(size.width * .73f, size.height * .9f)
                close()
            }
            drawPath(plane, colors.secondaryContainer)
            drawPath(plane, colors.outline, style = Stroke(1.dp.toPx()))
            for (i in 1..5) {
                val x = .115f * i
                drawLine(colors.outlineVariant, p(.04f + x, .9f), p(.27f + x, .62f), 1.dp.toPx())
            }
            for (i in 1..3) {
                val x = .0575f * i
                val y = .9f - .07f * i
                drawLine(colors.outlineVariant, p(.04f + x, y), p(.73f + x, y), 1.dp.toPx())
            }
            feed = p(.5f, .76f)
            drawLine(colors.secondary, feed, p(.5f, .08f), stroke * 1.6f, StrokeCap.Round)
        }
        drawCircle(colors.surfaceContainerLow, 5.dp.toPx(), feed)
        drawCircle(colors.feedMarker, 5.dp.toPx(), feed, style = Stroke(2.dp.toPx()))
        drawCircle(colors.feedMarker, 1.6.dp.toPx(), feed)
    }
}
