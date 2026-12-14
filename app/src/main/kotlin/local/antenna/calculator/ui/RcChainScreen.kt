@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package local.antenna.calculator.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.core.input.PositiveDecimalParser
import local.antenna.calculator.core.rc.RcMode
import local.antenna.calculator.core.rc.RcTargetTime
import local.antenna.calculator.core.rc.RcTransient
import local.antenna.calculator.state.boundedNumericText
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.max

private enum class RcUnit(val label: Int, val exponent: Int) {
    OHM(R.string.rc_ohm, 0), KOHM(R.string.rc_kohm, 3),
    MOHM(R.string.rc_megohm, 6), GOHM(R.string.rc_gohm, 9),
    FARAD(R.string.rc_farad, 0), MFARAD(R.string.rc_mfarad, -3),
    UFARAD(R.string.rc_ufarad, -6), NFARAD(R.string.rc_nfarad, -9),
    VOLT(R.string.rc_volt, 0), MVOLT(R.string.rc_mvolt, -3),
}

private val resistanceUnits = listOf(RcUnit.OHM, RcUnit.KOHM, RcUnit.MOHM, RcUnit.GOHM)
private val capacitanceUnits = listOf(RcUnit.FARAD, RcUnit.MFARAD, RcUnit.UFARAD, RcUnit.NFARAD)
private val voltageUnits = listOf(RcUnit.VOLT, RcUnit.MVOLT)
private val rcSamples = listOf(1, 3, 5)
private val rcNumber = Regex("""(?:\d+(?:[.,]\d+)?|[.,]\d+)(?:[eE][+-]?\d{1,3})?""")

private fun rcValue(text: String, unit: RcUnit? = null): Double? {
    val trimmed = text.trim()
    if (trimmed.length > PositiveDecimalParser.MAX_CHARACTERS || !rcNumber.matches(trimmed)) return null
    val decimal = trimmed.replace(',', '.').toBigDecimalOrNull()?.scaleByPowerOfTen(unit?.exponent ?: 0)
        ?: return null
    return decimal.toDouble().takeIf { it.isFinite() && (it != 0.0 || decimal.signum() == 0) }
}

@Composable
internal fun RcChainScreen() {
    var mode by rememberSaveable { mutableStateOf(RcMode.CHARGE) }
    var reverse by rememberSaveable { mutableStateOf(false) }
    var r by rememberSaveable { mutableStateOf("10") }
    var c by rememberSaveable { mutableStateOf("100") }
    var u by rememberSaveable { mutableStateOf("5") }
    var t by rememberSaveable { mutableStateOf("1") }
    var target by rememberSaveable { mutableStateOf("1") }
    var rUnit by rememberSaveable { mutableStateOf(RcUnit.KOHM) }
    var cUnit by rememberSaveable { mutableStateOf(RcUnit.UFARAD) }
    var uUnit by rememberSaveable { mutableStateOf(RcUnit.VOLT) }
    var pickedTime by rememberSaveable { mutableStateOf<Double?>(null) }
    var timeUnit by rememberSaveable { mutableStateOf(RcTimeUnit.SECONDS) }
    var standardScale by rememberSaveable { mutableStateOf(false) }
    var showTable by rememberSaveable { mutableStateOf(false) }
    var showFormula by rememberSaveable { mutableStateOf(false) }
    val resistance = rcValue(r, rUnit)
    val capacitance = rcValue(c, cUnit)
    val reference = rcValue(u, uUnit)
    val circuit = if (resistance != null && capacitance != null && reference != null) {
        RcTransient.create(resistance, capacitance, reference)
    } else null
    val targetValue = rcValue(target)
    val inverse = if (reverse && targetValue != null) circuit?.timeTo(mode, targetValue) else null
    val selectedTime = if (reverse) (inverse as? RcTargetTime.Reached)?.seconds else {
        pickedTime ?: rcValue(t)?.div(timeUnit.factor)?.takeIf(Double::isFinite)
    }
    val selectedVoltage = selectedTime?.let { time ->
        if (reverse) targetValue else circuit?.voltage(mode, time)
    }
    val extent = circuit?.let {
        if (standardScale) it.defaultDuration else max(it.defaultDuration, selectedTime ?: 0.0)
    }

    val locale = LocalConfiguration.current.locales[0]
    val volts = stringResource(R.string.rc_volt)
    val roomy = LocalConfiguration.current.let { it.screenWidthDp / it.fontScale >= 360 }
    val timeUnitLabel = stringResource(timeUnit.label)
    val resistanceError = R.string.rc_bad_resistance.takeIf { r.isNotBlank() && (resistance == null || resistance <= 0) }
    val capacitanceError = R.string.rc_bad_capacitance.takeIf { c.isNotBlank() && (capacitance == null || capacitance <= 0) }
    val pickTime: (Double) -> Unit = { time ->
        pickedTime = time
        timeUnit = RcTimeUnit.forSeconds(time)
        t = formatRc(time * timeUnit.factor, locale)
    }
    val voltageLabel = if (mode == RcMode.CHARGE) R.string.rc_supply else R.string.rc_initial

    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberPageScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            RcMode.entries.forEachIndexed { index, candidate ->
                SegmentedButton(
                    selected = mode == candidate,
                    onClick = { mode = candidate },
                    shape = SegmentedButtonDefaults.itemShape(index, RcMode.entries.size),
                    icon = {},
                ) { Text(stringResource(if (candidate == RcMode.CHARGE) R.string.rc_charge else R.string.rc_discharge)) }
            }
        }

        if (roomy) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RcInput(r, { r = it; standardScale = false }, R.string.rc_resistance, Modifier.weight(1f), rUnit, resistanceUnits,
                    error = resistanceError) {
                    rUnit = it; standardScale = false
                }
                RcInput(c, { c = it; standardScale = false }, R.string.rc_capacitance, Modifier.weight(1f), cUnit, capacitanceUnits,
                    error = capacitanceError) {
                    cUnit = it; standardScale = false
                }
            }
        } else {
            RcInput(r, { r = it; standardScale = false }, R.string.rc_resistance, Modifier.fillMaxWidth(), rUnit, resistanceUnits,
                    error = resistanceError) {
                rUnit = it; standardScale = false
            }
            RcInput(c, { c = it; standardScale = false }, R.string.rc_capacitance, Modifier.fillMaxWidth(), cUnit, capacitanceUnits,
                    error = capacitanceError) {
                cUnit = it; standardScale = false
            }
        }
        RcInput(u, { u = it; standardScale = false }, voltageLabel, Modifier.fillMaxWidth(), uUnit, voltageUnits,
            error = R.string.rc_bad_voltage.takeIf { u.isNotBlank() && reference == null }) {
            uUnit = it; standardScale = false
        }
        if (circuit == null && resistance != null && resistance > 0 &&
            capacitance != null && capacitance > 0 && reference != null
        ) {
            RcError(R.string.rc_invalid_inputs)
        }

        val choice: @Composable (Modifier) -> Unit = { modifier ->
            RcChoice(
                stringResource(R.string.rc_find), reverse,
                listOf(false to stringResource(R.string.rc_find_voltage), true to stringResource(R.string.rc_find_time)),
                { reverse = it; standardScale = false }, modifier,
            )
        }
        val point: @Composable (Modifier) -> Unit = { modifier ->
            if (reverse) RcInput(target, { target = it; standardScale = false }, R.string.rc_target, modifier, tag = "rc-target")
            else RcInput(
                t, { t = it; pickedTime = null; standardScale = false }, R.string.rc_time, modifier,
                tag = "rc-time", labelOverride = stringResource(R.string.rc_time_unit, timeUnitLabel),
            )
        }
        if (roomy) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                choice(Modifier.weight(1.35f))
                point(Modifier.weight(1f))
            }
        } else {
            choice(Modifier.fillMaxWidth())
            point(Modifier.fillMaxWidth())
        }
        val queryError = when {
            inverse is RcTargetTime.Asymptotic -> R.string.rc_asymptotic
            inverse is RcTargetTime.OutsideRange -> R.string.rc_outside
            inverse is RcTargetTime.Unrepresentable -> R.string.rc_bad_point
            reverse && target.isNotBlank() && targetValue == null -> R.string.rc_bad_point
            !reverse && t.isNotBlank() && selectedTime == null -> R.string.rc_bad_point
            else -> null
        }
        if (queryError != null) RcError(queryError)
        if (reverse && circuit != null) {
            val limit = rcQuantity(circuit.referenceVolts, volts, locale)
            Text(
                if (circuit.referenceVolts == 0.0) stringResource(R.string.rc_only_zero, limit)
                else stringResource(if (mode == RcMode.CHARGE) R.string.rc_charge_limit else R.string.rc_discharge_limit, limit),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val answer = if (selectedVoltage != null) {
                    val voltage = rcQuantity(selectedVoltage, volts, locale)
                    val time = rcTimeQuantity(selectedTime, locale)
                    stringResource(if (reverse) R.string.rc_result_until else R.string.rc_result_at, time, voltage)
                } else "—"
                Text(answer, Modifier.testTag("rc-answer"), style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary)
                if (circuit != null) {
                    Text(stringResource(R.string.rc_time_constant, rcTimeQuantity(circuit.tau, locale)),
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (circuit != null && extent != null) {
            val mark = selectedTime?.takeIf { it <= extent }
            val axisUnit = RcTimeUnit.forSeconds(extent)
            val axisLabel = stringResource(axisUnit.label)
            val sectorTime = mark?.let { rcTimeQuantity(it, locale) }
            val readout = if (sectorTime != null && selectedVoltage != null) {
                stringResource(R.string.rc_graph_point, sectorTime, rcQuantity(selectedVoltage, volts, locale))
            } else if (selectedTime != null) stringResource(R.string.rc_graph_outside) else null
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.rc_voltage_result), Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall)
                if (selectedTime != null && selectedTime > circuit.defaultDuration && !standardScale) {
                    TextButton(onClick = { standardScale = true }, modifier = Modifier.testTag("rc-reset-scale")) {
                        Text(stringResource(R.string.rc_reset_scale))
                    }
                }
            }
            RcPlot(
                circuit, mode, extent, mark, axisUnit.factor, axisLabel, volts, locale, readout,
                if (reverse) null else pickTime,
            )
            Text(
                stringResource(R.string.rc_graph_range, rcTimeQuantity(extent, locale)),
                Modifier.testTag("rc-range"), style = MaterialTheme.typography.labelMedium,
            )
            if (readout != null) Text(readout, style = MaterialTheme.typography.bodySmall)
            if (!reverse) {
                val timeLabel = stringResource(R.string.rc_pick_time)
                Slider(
                    value = ((selectedTime ?: 0.0) / extent).toFloat().coerceIn(0f, 1f),
                    onValueChange = { pickTime(extent * it) },
                    modifier = Modifier.fillMaxWidth().testTag("rc-slider").semantics { contentDescription = timeLabel },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    rcSamples.forEach { factor ->
                        TextButton(onClick = { pickTime(factor * circuit.tau) }, modifier = Modifier.weight(1f).testTag("rc-sample-$factor")) {
                            Text("${factor}τ")
                        }
                    }
                }
            }
        }
        TextButton(onClick = { showTable = !showTable }, enabled = circuit != null) {
            Text(stringResource(if (showTable) R.string.rc_hide_points else R.string.rc_show_points))
        }
        if (showTable && circuit != null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                RcPointRow(listOf(
                    stringResource(R.string.rc_table_point), stringResource(R.string.rc_table_time),
                    stringResource(R.string.rc_graph_axis_voltage), stringResource(R.string.rc_table_share),
                ))
                HorizontalDivider()
                rcSamples.forEach { factor ->
                    val time = factor * circuit.tau
                    val voltage = circuit.voltage(mode, time) ?: 0.0
                    val percent = if (circuit.referenceVolts == 0.0) "—"
                    else formatRc(100 * (voltage / circuit.referenceVolts), locale) + "%"
                    RcPointRow(listOf("${factor}τ", rcTimeQuantity(time, locale),
                        rcQuantity(voltage, volts, locale), percent))
                }
            }
        }
        TextButton(onClick = { showFormula = !showFormula }) {
            Text(stringResource(if (showFormula) R.string.rc_hide_formula else R.string.rc_show_formula))
        }
        if (showFormula) {
            Text(stringResource(if (mode == RcMode.CHARGE) R.string.rc_charge_formula else R.string.rc_discharge_formula))
            Text(stringResource(R.string.rc_assumptions))
        }
    }
}

@Composable
private fun RcInput(
    text: String, change: (String) -> Unit, label: Int, modifier: Modifier,
    unit: RcUnit? = null, units: List<RcUnit> = emptyList(),
    tag: String? = null, labelOverride: String? = null, error: Int? = null, selectUnit: (RcUnit) -> Unit = {},
) {
    Column(modifier) {
        val fieldLabel = labelOverride ?: stringResource(label)
        Text(fieldLabel, style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            OutlinedTextField(text, { change(it.boundedNumericText()) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = error != null,
                label = null,
                modifier = Modifier.weight(1f).then(if (tag == null) Modifier else Modifier.testTag(tag))
                    .semantics { contentDescription = fieldLabel },
            )
            if (unit != null) {
                RcUnitChoice(unit, units, fieldLabel, selectUnit)
            }
        }
        if (error != null) RcError(error)
    }
}

@Composable
private fun RcUnitChoice(unit: RcUnit, units: List<RcUnit>, fieldLabel: String, select: (RcUnit) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val description = stringResource(R.string.rc_change_unit, fieldLabel, stringResource(unit.label))
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 56.dp)
                .semantics { contentDescription = description },
            shape = OutlinedTextFieldDefaults.shape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
            contentPadding = PaddingValues(horizontal = 10.dp),
        ) {
            Text(stringResource(unit.label), style = MaterialTheme.typography.bodyLarge)
            ExposedDropdownMenuDefaults.TrailingIcon(expanded)
        }
        DropdownMenu(expanded, { expanded = false }) {
            units.forEach { option ->
                DropdownMenuItem(text = { Text(stringResource(option.label)) }, onClick = { select(option); expanded = false })
            }
        }
    }
}

@Composable
private fun <T> RcChoice(
    label: String, value: T, options: List<Pair<T, String>>, select: (T) -> Unit, modifier: Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded, { expanded = it }, modifier) {
        OutlinedTextField(
            options.first { it.first == value }.second, {}, readOnly = true, maxLines = 2,
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .semantics { contentDescription = label },
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
        )
        ExposedDropdownMenu(expanded, { expanded = false }) {
            options.forEach { (key, title) ->
                DropdownMenuItem(text = { Text(title) }, onClick = { select(key); expanded = false })
            }
        }
    }
}

@Composable
private fun RcPointRow(cells: List<String>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        cells.forEach { Text(it, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall) }
    }
}

private enum class RcTimeUnit(val factor: Double, val label: Int) {
    SECONDS(1.0, R.string.rc_second),
    MILLIS(1e3, R.string.rc_millisecond),
    MICROS(1e6, R.string.rc_microsecond);

    companion object {
        fun forSeconds(seconds: Double) = when {
            seconds == 0.0 || seconds >= 1.0 -> SECONDS
            seconds >= .001 -> MILLIS
            else -> MICROS
        }
    }
}

@Composable
private fun rcTimeQuantity(seconds: Double, locale: Locale): String {
    val unit = RcTimeUnit.forSeconds(seconds)
    return rcQuantity(seconds * unit.factor, stringResource(unit.label), locale)
}

@Composable
private fun RcPlot(
    circuit: RcTransient, mode: RcMode, extent: Double, mark: Double?,
    timeFactor: Double, axisUnit: String, volts: String, locale: Locale,
    readout: String?, pick: ((Double) -> Unit)?,
) {
    val primary = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val measurer = rememberTextMeasurer()
    val caption = listOfNotNull(stringResource(R.string.rc_graph_caption), readout).joinToString(". ")
    val latestPick by rememberUpdatedState(pick)
    val ticks = (0..4).map { tick ->
        measurer.measure(formatRc(circuit.referenceVolts * (tick / 4.0), locale), style)
    }
    val leftInset = ticks.maxOf { it.size.width }.toFloat()
    val touch = if (pick == null) Modifier else Modifier.pointerInput(extent, leftInset) {
        detectTapGestures {
            val left = leftInset + 7.dp.toPx()
            val right = size.width - 4.dp.toPx()
            if (right > left && it.x in left..right && it.y in 18.dp.toPx()..(size.height - 34.dp.toPx())) {
                latestPick?.invoke(extent * ((it.x - left) / (right - left)))
            }
        }
    }
    Canvas(Modifier.fillMaxWidth().height(174.dp).semantics { contentDescription = caption }.then(touch)) {
        val left = leftInset + 7.dp.toPx()
        val right = size.width - 4.dp.toPx()
        val top = 18.dp.toPx()
        val bottom = size.height - 34.dp.toPx()
        if (right <= left) return@Canvas
        fun x(fraction: Double) = left + fraction.toFloat() * (right - left)
        fun y(seconds: Double): Float {
            val fraction = if (circuit.referenceVolts == 0.0) 0.0 else circuit.fraction(mode, seconds) ?: 0.0
            return bottom - (bottom - top) * fraction.toFloat()
        }
        for (i in 0..4) {
            val xx = x(i / 4.0)
            val yy = bottom - (bottom - top) * i / 4f
            drawLine(grid, Offset(xx, top), Offset(xx, bottom))
            drawLine(grid, Offset(left, yy), Offset(right, yy))
            val tick = ticks[i]
            if (circuit.referenceVolts > 0.0 || i == 0) {
                drawText(tick, topLeft = Offset(leftInset - tick.size.width, yy - tick.size.height / 2f))
            }
            val timeTick = measurer.measure(formatRc(extent * (i / 4.0) * timeFactor, locale), style)
            val labelX = (xx - timeTick.size.width / 2f).coerceIn(0f, (size.width - timeTick.size.width).coerceAtLeast(0f))
            if (i % 2 == 0 || (right - left) / 4 > timeTick.size.width + 4.dp.toPx()) {
                drawText(timeTick, topLeft = Offset(labelX, bottom + 3.dp.toPx()))
            }
        }
        val voltageAxis = measurer.measure("U, $volts", style)
        val timeAxis = measurer.measure("t, $axisUnit", style)
        drawText(voltageAxis, topLeft = Offset(left, 0f))
        drawText(timeAxis, topLeft = Offset(right - timeAxis.size.width, size.height - timeAxis.size.height))
        val samples = ((0..128).map { extent * (it / 128.0) } +
            (1..40).map { circuit.tau * (it / 8.0) }.filter { it < extent }).sorted()
        val path = Path().apply {
            moveTo(left, y(0.0))
            samples.forEach { lineTo(x(it / extent), y(it)) }
        }
        drawPath(path, primary, style = Stroke(2.dp.toPx()))
        if (mark != null) {
            val point = Offset(x(mark / extent), y(mark))
            drawLine(primary, point, Offset(point.x, bottom))
            drawCircle(primary, 4.dp.toPx(), point)
        }
    }
}

@Composable
private fun RcError(message: Int) {
    Text(stringResource(message), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}

private fun rcQuantity(value: Double, unit: String, locale: Locale) = formatRc(value, locale) + " " + unit

private fun formatRc(value: Double, locale: Locale): String {
    val pattern = if (value != 0.0 && (value < 0.001 || value >= 1e7)) "0.###E0" else "0.###"
    return DecimalFormat(pattern, DecimalFormatSymbols.getInstance(locale)).format(value)
}
