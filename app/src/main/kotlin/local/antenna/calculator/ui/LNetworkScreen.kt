package local.antenna.calculator.ui

import android.os.Bundle
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.NumberFormat
import kotlin.math.abs
import local.antenna.calculator.R
import local.antenna.calculator.core.matching.*
import local.antenna.calculator.measurements.SweepPlane
import local.antenna.calculator.measurements.label

internal data class LNetworkPoint(
    val hertz: Double, val resistance: Double, val reactance: Double,
    val reference: Double, val plane: SweepPlane, val traceName: String,
) {
    fun save() = Bundle().apply {
        putDouble("frequency", hertz)
        putDouble("resistance", resistance)
        putDouble("reactance", reactance)
        putDouble("reference", reference)
        putString("plane", plane.name)
        putString("trace", traceName)
    }

    companion object {
        fun restore(bundle: Bundle?) = bundle?.let {
            LNetworkPoint(it.getDouble("frequency"), it.getDouble("resistance"),
                it.getDouble("reactance"), it.getDouble("reference"),
                SweepPlane.entries.find { plane -> plane.name == it.getString("plane") } ?: SweepPlane.UNKNOWN,
                it.getString("trace").orEmpty())
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LNetworkScreen(
    pending: LNetworkPoint?,
    onResolveTransfer: () -> Unit,
    onOpenMeasurements: (() -> Unit)?,
) {
    var frequency by rememberSaveable { mutableStateOf("10") }
    var resistance by rememberSaveable { mutableStateOf("100") }
    var reactance by rememberSaveable { mutableStateOf("0") }
    var target by rememberSaveable { mutableStateOf("50") }
    var calculated by rememberSaveable { mutableStateOf(true) }
    var sourceBundle by rememberSaveable { mutableStateOf<Bundle?>(null) }
    var examplesOpen by remember { mutableStateOf(false) }
    val locale = LocalConfiguration.current.locales[0]
    val number = remember(locale) {
        NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 6; isGroupingUsed = false }
    }
    val scientific = remember(locale) {
        (NumberFormat.getNumberInstance(locale) as DecimalFormat).apply { applyPattern("0.#####E0") }
    }
    fun fmt(value: Double) = (if (value != 0.0 && (abs(value) < 1e-6 || abs(value) >= 1e7)) scientific else number).format(value)
    fun editLoad(change: () -> Unit) {
        change()
        sourceBundle = null
        calculated = false
    }
    fun setLoad(f: Double, r: Double, x: Double) {
        frequency = BigDecimal.valueOf(f).movePointLeft(6).stripTrailingZeros().toPlainString()
        resistance = lNetworkInputText(r)
        reactance = lNetworkInputText(x)
        calculated = true
    }

    val source = LNetworkPoint.restore(sourceBundle)
    val f = source?.hertz ?: lNetworkNumber(frequency)?.times(1e6)
    val r = source?.resistance ?: lNetworkNumber(resistance)
    val x = source?.reactance ?: lNetworkNumber(reactance)
    val z = lNetworkNumber(target)
    val accepts = f != null && r != null && x != null && z != null &&
        LNetwork.acceptsLoad(f, r, x) && z in LNetwork.MIN_TARGET..LNetwork.MAX_TARGET
    val solutions = remember(f, r, x, z, calculated) {
        if (calculated && accepts) LNetwork.solve(checkNotNull(f), checkNotNull(r), checkNotNull(x), checkNotNull(z)) else null
    }
    val scroll = rememberPageScrollState()
    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(scroll).padding(20.dp).testTag("l-network"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HelpText(R.string.l_network_intro)
        LNetworkHeading(R.string.l_network_inputs)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val gap = 8.dp
            val twoColumns = maxWidth >= (400 * LocalDensity.current.fontScale).dp
            val field = Modifier.width(if (twoColumns) (maxWidth - gap) / 2 else maxWidth)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(gap), verticalArrangement = Arrangement.spacedBy(gap)) {
                LNetworkField(R.string.l_network_frequency, frequency, "frequency", field) { editLoad { frequency = it } }
                LNetworkField(R.string.l_network_load_r, resistance, "resistance", field) { editLoad { resistance = it } }
                LNetworkField(R.string.l_network_load_x, reactance, "reactance", field, signed = true) { editLoad { reactance = it } }
                LNetworkField(R.string.l_network_target, target, "target", field) { target = it; calculated = false }
            }
        }
        source?.let { point ->
            Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(lNetworkPointText(point, ::fmt), Modifier.fillMaxWidth().padding(12.dp).testTag("l-network-source"))
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { calculated = true }, modifier = Modifier.testTag("l-network-calculate")) {
                Text(stringResource(R.string.l_network_calculate))
            }
            if (onOpenMeasurements != null) OutlinedButton(
                onClick = onOpenMeasurements, modifier = Modifier.testTag("l-network-open-measurements"),
            ) {
                Text(stringResource(R.string.l_network_open_measurements))
            }
            Box {
                TextButton(onClick = { examplesOpen = true }, modifier = Modifier.testTag("l-network-examples")) {
                    Text(stringResource(R.string.l_network_examples))
                }
                DropdownMenu(expanded = examplesOpen, onDismissRequest = { examplesOpen = false }) {
                    @Composable fun Example(label: Int, exampleHz: Double, exampleR: Double, exampleX: Double) {
                        DropdownMenuItem(text = { Text(stringResource(label)) }, onClick = {
                            examplesOpen = false
                            sourceBundle = null
                            target = "50"
                            setLoad(exampleHz, exampleR, exampleX)
                        })
                    }
                    Example(R.string.l_network_example_basic, 10e6, 100.0, 0.0)
                    Example(R.string.l_network_example_roth, 14.15e6, 36.0, 0.0)
                    Example(R.string.l_network_example_complex, 28.5e6, 13.36, -5.88)
                }
            }
        }
        LNetworkHeading(R.string.l_network_solutions)
        if (calculated) {
            when {
                !accepts -> Text(stringResource(R.string.l_network_invalid), color = MaterialTheme.colorScheme.error)
                solutions == null -> HelpText(R.string.l_network_unavailable)
                solutions.isEmpty() -> HelpText(R.string.l_network_matched)
                else -> solutions.forEach { solution -> LNetworkResult(solution, checkNotNull(f), ::fmt) }
            }
        }
        HelpText(R.string.l_network_scope)
    }
    if (pending != null) {
        AppAlertDialog(
            onDismissRequest = onResolveTransfer,
            title = { Text(stringResource(R.string.l_network_transfer_title)) },
            text = {
                Text(lNetworkPointText(pending, ::fmt) + "\n" + stringResource(R.string.l_network_transfer_hint))
            },
            confirmButton = {
                TextButton(onClick = {
                    setLoad(pending.hertz, pending.resistance, pending.reactance)
                    sourceBundle = pending.save()
                    onResolveTransfer()
                }, modifier = Modifier.testTag("l-network-confirm-point")) { Text(stringResource(R.string.l_network_transfer_apply)) }
            },
            dismissButton = {
                TextButton(onClick = onResolveTransfer, modifier = Modifier.testTag("l-network-cancel-point")) {
                    Text(stringResource(R.string.l_network_cancel))
                }
            },
        )
    }
}

private fun lNetworkNumber(raw: String): Double? =
    raw.trim().replace(',', '.').replace('−', '-').toDoubleOrNull()?.takeIf(Double::isFinite)

private fun lNetworkInputText(value: Double): String =
    BigDecimal.valueOf(value).stripTrailingZeros().toPlainString().let { if (it.length <= 40) it else "0" }

@Composable
private fun LNetworkHeading(label: Int) {
    Text(stringResource(label), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun LNetworkField(label: Int, value: String, key: String, modifier: Modifier, signed: Boolean = false, edit: (String) -> Unit) {
    AppTextField(
        value = value, onValueChange = { if (it.acceptsDecimalEdit(signed = signed, limit = 40)) edit(it) },
        label = stringResource(label), singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (signed) KeyboardType.Text else KeyboardType.Decimal),
        modifier = modifier.testTag("l-network-field-$key"),
    )
}

@Composable
private fun lNetworkPointText(point: LNetworkPoint, fmt: (Double) -> String): String {
    val frequency = stringResource(R.string.l_network_mhz, fmt(point.hertz / 1e6))
    val impedance = stringResource(R.string.l_network_ohms, lNetworkImpedance(point.resistance, point.reactance, fmt))
    val plane = stringResource(point.plane.label())
    val pointText = stringResource(R.string.l_network_point, frequency, impedance)
    val heading = if (point.traceName.isEmpty()) pointText else pointText + "\n" + point.traceName
    return heading + "\n" +
        stringResource(R.string.l_network_source, fmt(point.reference), plane)
}

private fun lNetworkImpedance(r: Double, x: Double, fmt: (Double) -> String) =
    fmt(r) + (if (x < 0.0) " − j" else " + j") + fmt(abs(x))

@Composable
private fun LNetworkResult(solution: LNetworkSolution, hertz: Double, fmt: (Double) -> String) {
    val names = listOfNotNull(
        solution.seriesComponent?.let { stringResource(if (it.type == LNetworkComponentType.INDUCTOR) R.string.l_network_series_l else R.string.l_network_series_c) },
        solution.shuntComponent?.let { stringResource(if (it.type == LNetworkComponentType.INDUCTOR) R.string.l_network_parallel_l else R.string.l_network_parallel_c) },
    )
    OutlinedCard(Modifier.fillMaxWidth().testTag("l-network-solution")) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(names.joinToString(" · "), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            if (solution.shuntComponent != null) HelpText(
                if (solution.shunt == LNetworkShunt.INPUT) R.string.l_network_input_side else R.string.l_network_load_side,
            )
            LNetworkDiagram(solution)
            LNetworkReading(R.string.l_network_series, lNetworkComponent(solution.seriesComponent, fmt))
            LNetworkReading(R.string.l_network_parallel, lNetworkComponent(solution.shuntComponent, fmt))
            val inputX = solution.inputReactance.takeUnless { abs(it) <= 1e-7 * solution.inputResistance } ?: 0.0
            LNetworkReading(R.string.l_network_input_impedance,
                stringResource(R.string.l_network_ohms, lNetworkImpedance(solution.inputResistance, inputX, fmt)))
            LNetworkReading(R.string.l_network_frequency, stringResource(R.string.l_network_mhz, fmt(hertz / 1e6)))
        }
    }
}

@Composable
private fun LNetworkReading(label: Int, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(label), Modifier.weight(1f))
        Text(value)
    }
}

@Composable
private fun lNetworkComponent(component: LNetworkComponent?, fmt: (Double) -> String): String {
    if (component == null) return stringResource(R.string.l_network_none)
    val value = component.siValue
    val (unit, scale) = when (component.type) {
        LNetworkComponentType.INDUCTOR -> when {
            value >= 1e-3 -> R.string.l_network_mh to 1e3
            value >= 1e-6 -> R.string.l_network_uh to 1e6
            else -> R.string.l_network_nh to 1e9
        }
        LNetworkComponentType.CAPACITOR -> when {
            value >= 1e-6 -> R.string.l_network_uf to 1e6
            value >= 1e-9 -> R.string.l_network_nf to 1e9
            else -> R.string.l_network_pf to 1e12
        }
    }
    return stringResource(unit, fmt(value * scale))
}

@Composable
private fun LNetworkDiagram(solution: LNetworkSolution) {
    val ink = MaterialTheme.colorScheme.secondary
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(stringResource(R.string.l_network_input_terminal))
        Text(stringResource(R.string.l_network_load_terminal))
    }
    Canvas(Modifier.fillMaxWidth().height(75.dp).testTag("l-network-diagram")) {
        val left = size.width * .07f
        val right = size.width * .93f
        val top = size.height * .25f
        val bottom = size.height * .91f
        val center = size.width * .5f
        val shuntX = size.width * (if (solution.shunt == LNetworkShunt.INPUT) .29f else .71f)
        val half = minOf(size.width * .085f, 22.dp.toPx())
        val stroke = 1.7.dp.toPx()
        val loadWidth = 12.dp.toPx()
        val loadHeight = (bottom - top) * .55f
        val loadTop = (bottom + top - loadHeight) / 2
        drawLine(ink, Offset(left, bottom), Offset(right, bottom), stroke)
        drawLine(ink, Offset(left, top), Offset(center - half, top), stroke)
        drawLine(ink, Offset(center + half, top), Offset(right, top), stroke)
        drawLine(ink, Offset(right, top), Offset(right, loadTop), stroke)
        drawRect(ink, Offset(right - loadWidth / 2, loadTop), Size(loadWidth, loadHeight), style = Stroke(stroke))
        drawLine(ink, Offset(right, loadTop + loadHeight), Offset(right, bottom), stroke)
        drawMatchingSymbol(solution.seriesComponent?.type, Offset(center, top), half, false, ink, stroke)
        val shunt = solution.shuntComponent
        if (shunt != null) {
            val middle = (top + bottom) / 2
            val shuntHalf = (bottom - top) * .25f
            drawLine(ink, Offset(shuntX, top), Offset(shuntX, middle - shuntHalf), stroke)
            drawLine(ink, Offset(shuntX, middle + shuntHalf), Offset(shuntX, bottom), stroke)
            drawMatchingSymbol(shunt.type, Offset(shuntX, middle), shuntHalf, true, ink, stroke)
            drawCircle(ink, stroke * 1.55f, Offset(shuntX, top))
        }
    }
}

private fun DrawScope.drawMatchingSymbol(
    type: LNetworkComponentType?, center: Offset, half: Float, vertical: Boolean,
    color: androidx.compose.ui.graphics.Color, stroke: Float,
) {
    fun at(axis: Float, offset: Float = 0f) =
        if (vertical) center + Offset(-offset, axis) else center + Offset(axis, offset)
    fun line(from: Offset, to: Offset) = drawLine(color, from, to, stroke)
    val height = minOf(7.dp.toPx(), half * .65f)
    when (type) {
        null -> line(at(-half), at(half))
        LNetworkComponentType.CAPACITOR -> {
            val gap = half * .22f
            line(at(-half), at(-gap))
            line(at(gap), at(half))
            line(at(-gap, -height), at(-gap, height))
            line(at(gap, -height), at(gap, height))
        }
        LNetworkComponentType.INDUCTOR -> {
            val path = Path().apply {
                val start = at(-half)
                moveTo(start.x, start.y)
                repeat(4) { index ->
                    val x = -half + index * half / 2f
                    val a = at(x + half * .12f, -height)
                    val b = at(x + half * .38f, -height)
                    val c = at(x + half / 2f)
                    cubicTo(a.x, a.y, b.x, b.y, c.x, c.y)
                }
            }
            drawPath(path, color, style = Stroke(stroke))
        }
    }
}
