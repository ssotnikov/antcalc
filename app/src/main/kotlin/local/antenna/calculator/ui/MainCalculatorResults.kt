package local.antenna.calculator.ui

import androidx.compose.foundation.Canvas
import androidx.compose.ui.semantics.*
import androidx.compose.foundation.text.selection.SelectionContainer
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

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer

@Composable
internal fun MainResult(
    state: CalculatorUiState, group: ResultGroup, event: (CalculatorEvent) -> Unit,
    leave: () -> Unit, estimated: Boolean,
    dipole: Boolean, selectDipole: (Boolean) -> Unit, checkAntenna: @Composable () -> Unit,
) {
    val settings = state.draft.settings
    val sizing = group.diagrams
    val unit = if (sizing) settings.sizingLengthUnit else settings.trimmingLengthUnit
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val resources = androidx.compose.ui.platform.LocalResources.current
    Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(group.title), style = MaterialTheme.typography.titleMedium)
            ToolTabs(LengthUnit.entries.map { stringResource(it.labelResource()) }, unit.ordinal,
                modifierForTab = { i ->
                    val choice = LengthUnit.entries[i]
                    Modifier.testTag("output-unit-$choice").semantics {
                        contentDescription = resources.getString(R.string.result_units) + ": " + resources.getString(choice.labelResource())
                    }
                }) {
                val next = LengthUnit.entries[it]
                event(CalculatorEvent.Settings(if (sizing) settings.copy(sizingLengthUnit = next)
                    else settings.copy(trimmingLengthUnit = next)))
            }
            group.warning?.let { Text(stringResource(it), color = colors.error) }
            if (sizing) {
                val model = checkNotNull(state.sizing.result)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    group.rows.take(2).forEachIndexed { index, row ->
                        val active = dipole == (index == 1)
                        Surface(selected = active, onClick = { selectDipole(index == 1) },
                            modifier = Modifier.weight(1f).testTag(row.tag), shape = MaterialTheme.shapes.medium,
                            color = if (active) colors.secondaryContainer else colors.surfaceContainer) {
                            Column(Modifier.padding(10.dp)) {
                                Text(stringResource(row.label),
                                    style = MaterialTheme.typography.labelLarge)
                                SelectionContainer { Text(row.value, color = colors.primary, style = MaterialTheme.typography.titleLarge) }
                            }
                        }
                    }
                }
                Column(Modifier.fillMaxWidth()) {
                    val ideal = checkNotNull(state.sizing.ideal)
                    Text(stringResource(R.string.mc_ideal) + " · " +
                        formatLength(context, if (dipole) ideal.dipoleTotalMeters else ideal.monopoleMeters, unit),
                        style = MaterialTheme.typography.bodySmall)
                    Conductor(dipole, model.monopoleMeters / ideal.monopoleMeters,
                        group.rows[if (dipole) 2 else 0].value)
                }
                if (dipole) {
                    val arm = group.rows.last()
                    Column(Modifier.testTag(arm.tag).semantics(mergeDescendants = true) {}) {
                        Text(stringResource(arm.label))
                        Text(arm.value)
                    }
                }
                Text(stringResource(R.string.wavelength) + " · " + formatLength(context, checkNotNull(state.sizing.ideal).wavelengthMeters, unit))
                Button(onClick = {
                    leave()
                    event(CalculatorEvent.Settings(settings.copy(section = Section.TRIMMING,
                        antennaType = if (dipole) AntennaType.SYMMETRIC_DIPOLE else AntennaType.MONOPOLE)))
                }, modifier = Modifier.fillMaxWidth().testTag("tune-selected")) {
                    Text(stringResource(if (dipole) R.string.mc_tune_dipole else R.string.mc_tune_whip))
                }
                checkAntenna()
            } else {
                val result = checkNotNull(state.trimming.result)
                val symmetric = result.dipoleArmAdjustment != null
                val first = group.rows.first()
                Text(stringResource(if (estimated) R.string.mc_estimate else R.string.mc_measured),
                    style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                Column(Modifier.testTag(first.tag).semantics(mergeDescendants = true) {}) {
                    Text(stringResource(if (symmetric) R.string.mc_each else R.string.mc_whip))
                    Text(first.value, color = if (group.warning == null) colors.primary else colors.error,
                        style = MaterialTheme.typography.headlineSmall)
                }
                val old = result.input.actualLength.nanometers / 1e9
                val new = result.newLengthMeters
                Text("ΔL = " + matchingNumber(context, result.deltaMeters / old * 100, 2) + " %")
                LengthBar(old / max(old, new), symmetric, stringResource(R.string.mc_before), formatLength(context, old, unit), false)
                LengthBar(new / max(old, new), symmetric, stringResource(R.string.mc_after), formatLength(context, new, unit), true)
                group.rows.drop(1).forEach { row ->
                    Column(Modifier.testTag(row.tag).semantics(mergeDescendants = true) {}) {
                        Text(stringResource(row.label))
                        Text(row.value)
                    }
                }
                group.notes.filter { it == R.string.large_change_note || it == R.string.outside_length_note }
                    .forEach { Text(stringResource(it), color = colors.error) }
                HelpText(R.string.trimming_note)
            }
            HelpText(R.string.approximate)
            ScalingDetails(R.string.mc_formula) {
                Text(if (sizing) "λ = c / f    ·    L = k × λ/4    ·    2L = k × λ/2" else "L₂ = L₁ × f₁ / f₂")
                group.notes.filterNot { it in listOf(R.string.approximate, R.string.trimming_note, R.string.large_change_note, R.string.outside_length_note) }
                    .forEach { HelpText(it) }
                if (sizing) HelpText(R.string.model_dipole_example)
            }
        }
    }
}

@Composable
private fun Conductor(dipole: Boolean, factor: Double, value: String) {
    val c = MaterialTheme.colorScheme
    val measure = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelLarge.copy(color = c.primary)
    val description = stringResource(if (dipole) R.string.diagram_dipole else R.string.diagram_monopole)
    Canvas(Modifier.fillMaxWidth().height(120.dp).semantics { contentDescription = description }) {
        val x = center.x
        val h = size.height
        val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
        fun caption(cx: Float, y: Float) {
            val label = measure.measure(value, style)
            drawText(label, topLeft = Offset((cx - label.size.width / 2f).coerceIn(0f, max(0f, size.width - label.size.width)), y))
        }
        if (dipole) {
            val a = x * .94f
            val b = a * factor.toFloat()
            val y = h * .38f
            drawLine(c.outline, Offset(x-a, y), Offset(x+a, y), 2.dp.toPx(), pathEffect = dash)
            drawLine(c.secondary, Offset(x-b,y), Offset(x+b,y), 5.dp.toPx())
            drawLine(c.outline, Offset(x,y), Offset(x,h*.94f), 3.dp.toPx())
            drawCircle(c.primary, 6.dp.toPx(), Offset(x,y))
            for (sign in listOf(-1,1)) {
                val end = x + sign*b
                drawLine(c.primary, Offset(end,y+8), Offset(end,h*.82f), pathEffect = dash)
                caption(x + sign*x*.5f, h*.58f)
            }
        } else {
            val base = Offset(x,h*.76f)
            drawLine(c.outline, Offset(x,h*.04f), base, 2.dp.toPx(), pathEffect = dash)
            drawLine(c.secondary, base, Offset(x,h*(.76f-.72f*factor.toFloat())), 5.dp.toPx())
            for (s in listOf(-.65f,-.27f,.27f,.65f))
                drawLine(c.secondary, base, Offset(x*(1+s),h*.97f), 2.dp.toPx())
            drawCircle(c.primary, 6.dp.toPx(), base)
            caption(x*1.52f,h*.31f)
        }
    }
}

@Composable
private fun LengthBar(fraction: Double, symmetric: Boolean, title: String, text: String, updated: Boolean) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(title); Text(text) }
    Canvas(Modifier.fillMaxWidth().height(12.dp)) {
        val length = size.width * fraction.toFloat()
        val left = if (symmetric) (size.width-length)/2 else 0f
        drawLine(c.outlineVariant, Offset(0f,center.y), Offset(size.width,center.y), 2.dp.toPx())
        drawLine(if (updated) c.primary else c.secondary, Offset(left,center.y), Offset(left+length,center.y), 5.dp.toPx())
        if (symmetric) drawCircle(c.onSurface, 4.dp.toPx(), center)
    }
}

@Composable
internal fun LengthCurve(state: CalculatorUiState, event: (CalculatorEvent) -> Unit) {
    val model = state.sizing.result ?: return
    val hz = model.input.frequency.hertz
    val lo = max(Frequency.MIN_HERTZ, hz * 85 / 100)
    val hi = min(Frequency.MAX_HERTZ, hz * 115 / 100)
    val unit = state.draft.settings.sizingLengthUnit
    val context = LocalContext.current
    val c = MaterialTheme.colorScheme
    ScalingDetails(R.string.mc_curve) {
        var marker by rememberSaveable(hz) { mutableLongStateOf(hz) }
        val ratio = (marker-lo).toFloat()/(hi-lo)
        val quarter = model.monopoleMeters * hz / marker
        Text(stringResource(R.string.mc_whip) + " · " + formatLength(context, quarter, unit), color = c.secondary)
        Text(stringResource(R.string.mc_dipole) + " · " + formatLength(context, quarter*2, unit), color = c.primary)
        fun select(v: Float) { marker = lo + ((hi-lo).toDouble() * v.coerceIn(0f,1f)).roundToLong() }
        Canvas(Modifier.fillMaxWidth().height(148.dp)
            .pointerInput(hz) { detectTapGestures { select(it.x/size.width) } }
            .pointerInput(hz) { detectHorizontalDragGestures { change, _ -> select(change.position.x/size.width) } }) {
            fun y(v: Float, scale: Float) = size.height * (.97f - .9f * scale * lo / (lo+(hi-lo)*v))
            repeat(5) { val t = it*size.height/4; drawLine(c.outlineVariant,Offset(0f,t),Offset(size.width,t)) }
            drawLine(c.outline, Offset(size.width*ratio,0f), Offset(size.width*ratio,size.height))
            for (scale in listOf(.5f,1f)) {
                val color = if (scale == .5f) c.secondary else c.primary
                fun point(v: Float) = Offset(size.width*v,y(v,scale))
                repeat(100) { drawLine(color, point(it/100f), point((it+1)/100f), 2.dp.toPx()) }
                drawCircle(color, 5.dp.toPx(), point(ratio))
            }
        }
        Slider(ratio, { select(it) })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf(lo, marker, hi).forEach { Text(context.frequencyWithUnit(it, FrequencyUnit.MEGAHERTZ), style = MaterialTheme.typography.labelSmall) }
        }
        OutlinedButton(onClick = {
            val source = FrequencyUnit.valueOf(state.draft[FieldKey.SIZING_FREQUENCY].unit)
            event(CalculatorEvent.Edit(FieldKey.SIZING_FREQUENCY, Frequency.ofHertz(marker).inUnit(source).inputText()))
        }) { Text(stringResource(R.string.mc_select)) }
    }
}
