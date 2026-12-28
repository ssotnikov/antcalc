package local.antenna.calculator.ui

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import local.antenna.calculator.R
import kotlin.math.cos
import kotlin.math.sin

internal class HexbeamNavigation(
    val band: Int, val pvc: Boolean, val onBand: (Int) -> Unit, val onPvc: (Boolean) -> Unit,
    val open: (Page) -> Unit,
)

internal val LocalHexbeam = compositionLocalOf<HexbeamNavigation> { error("Missing Hexbeam navigation") }

@Composable
internal fun HexbeamHandbookPanel() {
    val state = LocalHexbeam.current
    Text(stringResource(R.string.hx_scheme), style = MaterialTheme.typography.titleMedium)
    HexbeamDiagram(state.band, state.onBand, pvc = state.pvc)
    Text(stringResource(R.string.hx_diagram_reading, hexbeamBands[state.band].bandLabel()),
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    TextButton({ state.open(Page.LENGTH_TABLE) }, Modifier.testTag("hexbeam-guide-table")) {
        Text(stringResource(R.string.length_table_title))
    }
    TextButton({ state.open(Page.CONSTRUCTION_HEXBEAM) }, Modifier.testTag("hexbeam-guide-build")) {
        Text(stringResource(R.string.hx_build))
    }
}

@Composable
internal fun HexbeamDiagram(bandIndex: Int, onBand: (Int) -> Unit, showBands: Boolean = true, pvc: Boolean = false) {
    var profile by rememberSaveable { mutableStateOf(false) }
    var large by rememberSaveable { mutableStateOf(false) }
    val labels = hexbeamBands.map { it.bandLabel() }
    @Composable fun Chart(expanded: Boolean) {
        val colors = MaterialTheme.colorScheme
        if (showBands || expanded) {
            ToolTabs(labels, bandIndex, { Modifier.testTag("hexbeam-band-" + hexbeamBands[it].bandMeters) }, onBand)
        }
        Surface(color = colors.surfaceContainerLow, shape = MaterialTheme.shapes.large) {
            Column(Modifier.fillMaxWidth().padding(10.dp)) {
                val angle = stringResource(if (profile) R.string.hx_profile else R.string.hx_plan)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton({ profile = !profile }, Modifier.weight(1f, fill = false).testTag("hexbeam-flip")) {
                        Text("$angle ⇄")
                    }
                    TextButton({ large = !expanded }, Modifier.testTag("hexbeam-expand")) {
                        Text(stringResource(if (expanded) R.string.lab_close else R.string.lab_expand))
                    }
                }
                val front = stringResource(R.string.hx_front)
                val rear = stringResource(R.string.hx_rear)
                val traces = remember(profile, pvc) { hexbeamBands.map { wireTrace(it, profile, pvc) } }
                val description = "Hexbeam · $angle · " + labels[bandIndex]
                Canvas(Modifier.fillMaxWidth().aspectRatio(340f / 210f)
                    .semantics { contentDescription = description }
                    .pointerInput(traces, onBand) {
                        detectTapGestures { tap ->
                            val point = tap * (340f / size.width)
                            val distances = traces.map { segments -> segments.minOf { it.distance(point) } }
                            distances.indices.minBy { distances[it] }.takeIf { distances[it] <= 9f }?.let(onBand)
                        }
                    }) {
                    scale(size.width / 340f, pivot = Offset.Zero) {
                        drawFrame(profile, colors.outline)
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 12f }
                        fun label(text: String, x: Float, y: Float, ink: Color) {
                            paint.color = ink.toArgb()
                            drawContext.canvas.nativeCanvas.drawText(text, x, y, paint)
                        }
                        if (!profile) {
                            val arrow = Offset(170f, 9f)
                            drawLine(colors.primary, Offset(170f, 58f), arrow, 2f)
                            for (dx in listOf(-6f, 6f)) drawLine(colors.primary, arrow, arrow + Offset(dx, 8f), 2f)
                            label(front, 181f, 16f, colors.primary)
                            label(rear, 332f - paint.measureText(rear), 204f, colors.onSurfaceVariant)
                            label(labels[bandIndex], 8f, 204f, colors.primary)
                        }
                        for (index in traces.indices.filter { it != bandIndex } + bandIndex) {
                            val selected = index == bandIndex
                            val faint = colors.outline.copy(alpha = if (profile) .7f else .45f)
                            for (wire in traces[index]) {
                                val ink = if (!selected) faint else when (wire.kind) {
                                    Part.DRIVER -> colors.primary
                                    Part.REFLECTOR -> colors.secondary
                                    Part.GAP -> colors.tertiary
                                }
                                val gap = wire.kind == Part.GAP
                                drawLine(ink, wire.start, wire.end, if (!selected) 1.5f else if (gap) 2f else 3.6f,
                                    pathEffect = if (gap) PathEffect.dashPathEffect(floatArrayOf(3f, 3f)) else null)
                                if (gap && selected) {
                                    drawCircle(ink, 2.8f, wire.start)
                                    drawCircle(ink, 2.8f, wire.end)
                                }
                            }
                            if (profile) {
                                val terminal = traces[index].first().start
                                val ink = if (selected) colors.primary else colors.onSurfaceVariant
                                drawCircle(ink, if (selected) 4f else 2.5f, terminal)
                                label(labels[index], 180f, terminal.y - 4f, ink)
                            }
                        }
                        if (!profile) {
                            drawCircle(colors.onSurface, 6f, hub)
                            drawCircle(colors.surfaceContainerLow, 3f, hub)
                        }
                    }
                }
                if (profile) Text(stringResource(R.string.hx_terminal_note), style = MaterialTheme.typography.bodySmall)
                else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    for ((id, color) in listOf(R.string.hx_radiator to colors.primary,
                        R.string.hx_mirror to colors.secondary, R.string.hx_break to colors.tertiary)) {
                        Text((if (id == R.string.hx_break) "┄ " else "━ ") + stringResource(id),
                            Modifier.weight(1f, fill = false), style = MaterialTheme.typography.labelMedium, color = color)
                    }
                }
            }
        }
    }
    Chart(false)
    if (large) Dialog({ large = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) { Chart(true) }
        }
    }
}

private val hub = Offset(170f, 111f)
private fun vertex(n: Int, radius: Float): Offset {
    val angle = n * Math.PI / 3
    return hub + Offset(cos(angle).toFloat(), sin(angle).toFloat()) * radius
}

private enum class Part { DRIVER, REFLECTOR, GAP }

private data class Trace(val start: Offset, val end: Offset, val kind: Part) {
    fun distance(point: Offset): Float {
        val v = end - start
        val w = point - start
        val t = ((v.x * w.x + v.y * w.y) / v.getDistanceSquared()).coerceIn(0f, 1f)
        return (point - lerp(start, end, t)).getDistance()
    }
}

// Schematic projections only. The table retains the published dimensions.
private fun wireTrace(band: HexbeamBand, profile: Boolean, pvc: Boolean): List<Trace> = buildList {
    if (profile) {
        val f = (band.clampInches / hexbeamBands.first().clampInches).toFloat()
        val terminal = Offset(170f, 182f - 4.25f * band.terminalInches.toFloat())
        for (side in listOf(-1, 1)) {
            add(Trace(terminal, Offset(170f + side * (236f * f - 82f * f * f), 182f - 158f * f * f), Part.DRIVER))
        }
    } else {
        val radius = (100 * band.wireInches(pvc) / hexbeamBands.first().wireInches(pvc)).toFloat()
        val halfGap = (3 * band.gapInches / (band.wireInches(pvc) + 2 * band.gapInches)).toFloat()
        for (left in listOf(true, false)) {
            val a = vertex(if (left) 4 else 5, radius)
            val b = vertex(if (left) 3 else 0, radius)
            val c = vertex(if (left) 2 else 1, radius)
            val tip = lerp(a, b, .81f - halfGap)
            val tail = lerp(a, b, .81f + halfGap)
            add(Trace(hub, a, Part.DRIVER))
            add(Trace(a, tip, Part.DRIVER))
            add(Trace(tip, tail, Part.GAP))
            add(Trace(tail, b, Part.REFLECTOR))
            add(Trace(b, c, Part.REFLECTOR))
            add(Trace(c, Offset(170f, c.y), Part.REFLECTOR))
        }
    }
}

private fun DrawScope.drawFrame(profile: Boolean, ink: Color) {
    if (profile) {
        val arms = Path().apply {
            moveTo(16f, 24f)
            quadraticTo(52f, 182f, 170f, 182f)
            quadraticTo(288f, 182f, 324f, 24f)
        }
        drawPath(arms, ink, style = Stroke(3f))
        drawLine(ink, Offset(170f, 10f), Offset(170f, 198f), 4f)
        for (x in listOf(16f, 324f)) drawLine(ink, Offset(170f, 10f), Offset(x, 24f), 1f)
    } else for (n in 0..5) {
        val tip = vertex(n, 107f)
        drawLine(ink, hub, tip, 3f)
        drawCircle(ink, 3f, tip)
    }
}
