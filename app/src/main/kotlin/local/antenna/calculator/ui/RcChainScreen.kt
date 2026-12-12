@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package local.antenna.calculator.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.core.input.PositiveDecimalParser
import local.antenna.calculator.core.rc.RcMode
import local.antenna.calculator.core.rc.RcTargetTime
import local.antenna.calculator.core.rc.RcTransient
import local.antenna.calculator.state.boundedNumericText
import java.math.BigDecimal
import java.math.MathContext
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
    var horizon by rememberSaveable { mutableDoubleStateOf(0.0) }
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
    val selectedTime = if (reverse) (inverse as? RcTargetTime.Reached)?.seconds else rcValue(t)
    val selectedVoltage = selectedTime?.let { time ->
        if (reverse) targetValue else circuit?.voltage(mode, time)
    }
    val extent = circuit?.let { max(it.defaultDuration, max(horizon, selectedTime ?: 0.0)) }
    LaunchedEffect(extent) { if (extent != null) horizon = extent }

    val locale = LocalConfiguration.current.locales[0]
    val seconds = stringResource(R.string.rc_second)
    val volts = stringResource(R.string.rc_volt)
    val roomy = LocalConfiguration.current.let { it.screenWidthDp / it.fontScale >= 560 }
    val pickTime: (Double) -> Unit = { time ->
        t = BigDecimal.valueOf(time).round(MathContext(14)).stripTrailingZeros().toString()
    }
    val voltageLabel = if (mode == RcMode.CHARGE) R.string.rc_supply else R.string.rc_initial

    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberPageScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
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
                RcInput(r, { r = it; horizon = 0.0 }, R.string.rc_resistance, Modifier.weight(1f), rUnit, resistanceUnits) {
                    rUnit = it; horizon = 0.0
                }
                RcInput(c, { c = it; horizon = 0.0 }, R.string.rc_capacitance, Modifier.weight(1f), cUnit, capacitanceUnits) {
                    cUnit = it; horizon = 0.0
                }
                RcInput(u, { u = it }, voltageLabel, Modifier.weight(1f), uUnit, voltageUnits) { uUnit = it }
            }
        } else {
            RcInput(r, { r = it; horizon = 0.0 }, R.string.rc_resistance, Modifier.fillMaxWidth(), rUnit, resistanceUnits) {
                rUnit = it; horizon = 0.0
            }
            RcInput(c, { c = it; horizon = 0.0 }, R.string.rc_capacitance, Modifier.fillMaxWidth(), cUnit, capacitanceUnits) {
                cUnit = it; horizon = 0.0
            }
            RcInput(u, { u = it }, voltageLabel, Modifier.fillMaxWidth(), uUnit, voltageUnits) { uUnit = it }
        }
        if (circuit == null && listOf(r, c, u).all { it.isNotBlank() }) RcError(R.string.rc_invalid_inputs)

        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RcChoice(
                    stringResource(R.string.rc_find), reverse,
                    listOf(false to stringResource(R.string.rc_find_voltage), true to stringResource(R.string.rc_find_time)),
                    { reverse = it }, Modifier.fillMaxWidth(),
                )
                if (reverse) RcInput(target, { target = it }, R.string.rc_target, Modifier.fillMaxWidth())
                else RcInput(t, { t = it }, R.string.rc_time, Modifier.fillMaxWidth())

                val answer = if (selectedVoltage != null && selectedTime != null) {
                    if (reverse) rcQuantity(selectedTime, seconds, locale) else rcQuantity(selectedVoltage, volts, locale)
                } else "—"
                Text(stringResource(if (reverse) R.string.rc_time_result else R.string.rc_voltage_result),
                    style = MaterialTheme.typography.labelLarge)
                Text(answer, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                if (circuit != null) {
                    Text("τ = " + rcQuantity(circuit.tau, seconds, locale), style = MaterialTheme.typography.titleSmall)
                    if (selectedVoltage != null && selectedTime != null) {
                        val complementary = if (reverse) rcQuantity(selectedVoltage, volts, locale)
                        else rcQuantity(selectedTime, seconds, locale)
                        val share = if (circuit.referenceVolts == 0.0) "—"
                        else formatRc(100 * (selectedVoltage / circuit.referenceVolts), locale) + "%"
                        Text(stringResource(
                            if (mode == RcMode.CHARGE) R.string.rc_share_supply else R.string.rc_share_initial,
                            complementary, share,
                        ), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                when {
                    inverse is RcTargetTime.Asymptotic -> RcError(R.string.rc_asymptotic)
                    inverse is RcTargetTime.OutsideRange -> RcError(R.string.rc_outside)
                    inverse is RcTargetTime.Unrepresentable -> RcError(R.string.rc_bad_point)
                    reverse && target.isNotBlank() && targetValue == null -> RcError(R.string.rc_bad_point)
                    !reverse && t.isNotBlank() && selectedTime == null -> RcError(R.string.rc_bad_point)
                }

                if (circuit != null && extent != null) {
                    Text(stringResource(R.string.rc_graph_axis_voltage) + " · " +
                        rcQuantity(circuit.referenceVolts, volts, locale), style = MaterialTheme.typography.labelMedium)
                    RcPlot(circuit, mode, extent, selectedTime, if (reverse) null else pickTime)
                    Text(stringResource(R.string.rc_graph_range, rcQuantity(extent, seconds, locale)),
                        style = MaterialTheme.typography.labelMedium)
                    if (!reverse) {
                        val timeLabel = stringResource(R.string.rc_pick_time)
                        Slider(
                            value = ((selectedTime ?: 0.0) / extent).toFloat().coerceIn(0f, 1f),
                            onValueChange = { pickTime(extent * it) },
                            modifier = Modifier.fillMaxWidth().semantics { contentDescription = timeLabel },
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            rcSamples.forEach { factor ->
                                TextButton(onClick = { pickTime(factor * circuit.tau) }, modifier = Modifier.weight(1f)) {
                                    Text("${factor}τ")
                                }
                            }
                        }
                    }
                }
            }
        }
        TextButton(onClick = { showTable = !showTable }, enabled = circuit != null) {
            Text(stringResource(if (showTable) R.string.rc_hide_points else R.string.rc_show_points))
        }
        if (showTable && circuit != null) {
            rcSamples.forEach { factor ->
                val time = factor * circuit.tau
                val voltage = circuit.voltage(mode, time) ?: 0.0
                val percent = if (circuit.referenceVolts == 0.0) "—"
                else formatRc(100 * (voltage / circuit.referenceVolts), locale) + "%"
                Text("${factor}τ · ${rcQuantity(time, seconds, locale)} · ${rcQuantity(voltage, volts, locale)} · $percent")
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
    unit: RcUnit? = null, units: List<RcUnit> = emptyList(), selectUnit: (RcUnit) -> Unit = {},
) {
    Column(modifier) {
        val fieldLabel = stringResource(label)
        Text(fieldLabel, style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            OutlinedTextField(text, { change(it.boundedNumericText()) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                label = null,
                modifier = Modifier.weight(1f).semantics { contentDescription = fieldLabel },
            )
            if (unit != null) {
                RcUnitChoice(unit, units, selectUnit)
            }
        }
    }
}

@Composable
private fun RcUnitChoice(unit: RcUnit, units: List<RcUnit>, select: (RcUnit) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { expanded = true }, modifier = Modifier.heightIn(min = 56.dp),
            contentPadding = PaddingValues(horizontal = 10.dp),
        ) { Text(stringResource(unit.label)) }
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
            options.first { it.first == value }.second, {}, readOnly = true, singleLine = true,
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .semantics { contentDescription = label },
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
private fun RcPlot(
    circuit: RcTransient, mode: RcMode, extent: Double, mark: Double?, pick: ((Double) -> Unit)?,
) {
    val primary = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val caption = stringResource(R.string.rc_graph_caption)
    val latestPick by rememberUpdatedState(pick)
    val touch = if (pick == null) Modifier else Modifier.pointerInput(extent) {
        detectTapGestures { latestPick?.invoke(extent * (it.x / size.width).toDouble().coerceIn(0.0, 1.0)) }
    }
    Canvas(Modifier.fillMaxWidth().height(126.dp).semantics { contentDescription = caption }.then(touch)) {
        fun x(fraction: Double) = fraction.toFloat() * size.width
        fun y(seconds: Double): Float {
            val fraction = if (circuit.referenceVolts == 0.0) 0.0 else circuit.fraction(mode, seconds) ?: 0.0
            return size.height * (1f - fraction.toFloat())
        }
        for (i in 0..4) {
            val gridX = size.width * i / 4
            val gridY = size.height * i / 4
            drawLine(grid, Offset(gridX, 0f), Offset(gridX, size.height))
            drawLine(grid, Offset(0f, gridY), Offset(size.width, gridY))
        }
        val samples = ((0..128).map { extent * (it / 128.0) } +
            (1..40).map { circuit.tau * (it / 8.0) }.filter { it < extent }).sorted()
        val path = Path().apply {
            moveTo(0f, y(0.0))
            samples.forEach { lineTo(x(it / extent), y(it)) }
        }
        drawPath(path, primary, style = Stroke(2.dp.toPx()))
        if (mark != null) {
            val p = Offset(x(mark / extent), y(mark))
            drawLine(primary, p, Offset(p.x, size.height))
            drawCircle(primary, 4.dp.toPx(), p)
        }
    }
}

@Composable
private fun RcError(message: Int) {
    Text(stringResource(message), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}

private fun rcQuantity(value: Double, unit: String, locale: Locale) = formatRc(value, locale) + " " + unit

private fun formatRc(value: Double, locale: Locale): String {
    val pattern = if (value != 0.0 && (value < 0.001 || value >= 1e7)) "0.####E0" else "0.####"
    return DecimalFormat(pattern, DecimalFormatSymbols.getInstance(locale)).format(value)
}
