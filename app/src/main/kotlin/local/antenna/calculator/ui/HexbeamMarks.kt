package local.antenna.calculator.ui

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import local.antenna.calculator.R
import kotlin.math.abs

private const val MARK_WIDTH = 334f

@Composable
internal fun HexbeamSpreader(bandIndex: Int, onBand: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val bands = hexbeamBands.map { it.bandLabel() }
    val distances = hexbeamBands.map { it.clampInches.cmLabel() }
    val positions = hexbeamBands.map { 16f + 295f * (it.clampInches / hexbeamBands.first().clampInches).toFloat() }
    val description = "${bands[bandIndex]} · ≈ ${distances[bandIndex]}"
    Canvas(Modifier.fillMaxWidth().aspectRatio(MARK_WIDTH / 120f)
        .semantics { contentDescription = description }
        .pointerInput(onBand) {
            detectTapGestures { point ->
                val x = point.x * MARK_WIDTH / size.width
                val y = point.y * MARK_WIDTH / size.width
                if (y < 69f) positions.indices.minBy { abs(positions[it] - x) }
                    .takeIf { abs(positions[it] - x) < 20f }?.let(onBand)
            }
        },
    ) {
        scale(size.width / MARK_WIDTH, pivot = Offset.Zero) {
            val ink = Paint(Paint.ANTI_ALIAS_FLAG)
            drawLine(colors.outlineVariant, Offset(16f, 52f), Offset(315f, 52f), 11f)
            drawLine(colors.outline, Offset(16f, 52f), Offset(114f, 52f), 12f)
            drawLine(colors.outline, Offset(114f, 52f), Offset(225f, 52f), 8f)
            drawLine(colors.outline, Offset(225f, 52f), Offset(319f, 52f), 5f)
            val end = positions[bandIndex]
            drawLine(colors.outline, Offset(16f, 52f), Offset(16f, 97f))
            drawLine(colors.primary, Offset(16f, 90f), Offset(end, 90f), 1.7f)
            drawLine(colors.primary, Offset(end, 53f), Offset(end, 98f), 1.5f)
            label(ink, "0", 16f, 112f, colors.onSurfaceVariant)
            label(ink, "≈ " + distances[bandIndex], (16f + end) / 2f, 84f, colors.primary)
            positions.forEachIndexed { index, x ->
                val active = bandIndex == index
                val color = if (active) colors.primary else colors.onSurface
                val baseline = if (index % 2 == 0) 32f else 14f
                label(ink, bands[index], x, baseline, color)
                drawLine(color, Offset(x, baseline + 4f), Offset(x, 45f))
                drawLine(color, Offset(x, 44f), Offset(x, 60f), if (active) 8f else 4f)
            }
        }
    }
}

@Composable
internal fun HexbeamPost(bandIndex: Int, onBand: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val labels = hexbeamBands.map { it.bandLabel() + " · " + it.terminalInches.cmLabel() }
    val heights = hexbeamBands.map { 188f - 170f * (it.terminalInches / HEXBEAM_POST_INCHES).toFloat() }
    val height = HEXBEAM_POST_INCHES.cmLabel()
    val origin = stringResource(R.string.hx_bottom)
    val description = labels.joinToString(", ")
    Canvas(Modifier.fillMaxWidth().aspectRatio(MARK_WIDTH / 222f)
        .semantics { contentDescription = description }
        .pointerInput(onBand) {
            detectTapGestures { point ->
                val y = point.y * MARK_WIDTH / size.width
                if (point.x * MARK_WIDTH / size.width > 132f) heights.indices.minBy { abs(heights[it] - y) }
                    .takeIf { abs(heights[it] - y) <= 12f }?.let(onBand)
            }
        },
    ) {
        scale(size.width / MARK_WIDTH, pivot = Offset.Zero) {
            val ink = Paint(Paint.ANTI_ALIAS_FLAG)
            val edge = colors.outline
            drawLine(colors.outlineVariant, Offset(152f, 18f), Offset(152f, 188f), 20f)
            drawLine(edge, Offset(152f, 18f), Offset(152f, 188f), 7f)
            drawLine(edge, Offset(124f, 188f), Offset(180f, 188f), 5f)
            drawLine(edge, Offset(134f, 18f), Offset(170f, 18f), 3f)
            drawLine(edge, Offset(89f, 18f), Offset(89f, 188f))
            drawLine(edge, Offset(80f, 18f), Offset(98f, 18f))
            drawLine(edge, Offset(80f, 188f), Offset(98f, 188f))
            label(ink, height, 79f, 106f, colors.onSurface, Paint.Align.RIGHT)
            label(ink, origin, 186f, 205f, colors.onSurfaceVariant, Paint.Align.LEFT)
            heights.forEachIndexed { index, y ->
                val active = index == bandIndex
                val color = if (active) colors.primary else colors.onSurface
                drawLine(color, Offset(166f, y), Offset(204f, y), 1.5f)
                drawCircle(color, if (active) 6f else 4f, Offset(152f, y))
                label(ink, labels[index], 209f, y + 4f, color, Paint.Align.LEFT)
            }
        }
    }
}

private fun DrawScope.label(
    paint: Paint, text: String, x: Float, y: Float, tint: Color, align: Paint.Align = Paint.Align.CENTER,
) {
    paint.color = tint.toArgb()
    paint.textAlign = align
    paint.textSize = 13f
    drawContext.canvas.nativeCanvas.drawText(text, x, y, paint)
}
