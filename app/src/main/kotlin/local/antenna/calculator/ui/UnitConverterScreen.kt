package local.antenna.calculator.ui

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.core.input.PositiveDecimalParser
import local.antenna.calculator.core.units.RadioUnit
import local.antenna.calculator.core.units.RadioUnit.*
import local.antenna.calculator.core.units.RadioUnitConversions
import local.antenna.calculator.core.units.WireGauge
import local.antenna.calculator.state.boundedNumericText
import java.math.BigDecimal
import java.math.MathContext
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.round

private val frequencyUnits = listOf(MHZ, KHZ, GHZ, HZ)
private val wavelengthUnits = listOf(M, CM, MM)

private enum class Conversion(val nameId: Int, val fields: List<RadioUnit>, val label: Int) {
    WAVE(R.string.unit_converter_wave, frequencyUnits, R.string.unit_converter_frequency_value),
    LENGTH(R.string.unit_converter_length, listOf(FOOT, INCH, FEET_INCHES, M, CM, MM), R.string.unit_converter_length_value),
    POWER(R.string.unit_converter_power, listOf(WATT, MILLIWATT, DBM, DBW), R.string.unit_converter_power_value),
    GAIN(R.string.unit_converter_gain, listOf(DBD, DBI), R.string.unit_converter_gain_value),
    LOSS(R.string.unit_converter_loss, listOf(DB_PER_100_FT, DB_PER_100_M, DB_PER_M), R.string.unit_converter_loss_value),
    SIGNAL(R.string.unit_converter_signal, listOf(DBM, DB_MICROVOLT, MICROVOLT, MILLIVOLT, VOLT, MILLIWATT, WATT),
        R.string.unit_converter_voltage_value),
    WIRE(R.string.unit_converter_wire, listOf(AWG, MM, SQUARE_MM), R.string.unit_converter_wire_value),
}

private data class ConvertedValue(val unit: RadioUnit, val value: Double, val label: Int? = null)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun UnitConverterScreen(onMessage: (String) -> Unit) {
    var conversion by rememberSaveable { mutableStateOf(Conversion.WAVE) }
    var reverse by rememberSaveable { mutableStateOf(false) }
    val form = if (conversion != Conversion.WAVE) conversion.name else if (reverse) "wavelength" else "frequency"
    val fields = if (conversion == Conversion.WAVE && reverse) wavelengthUnits else conversion.fields
    var values by rememberSaveable { mutableStateOf(arrayListOf("frequency", "145", Conversion.SIGNAL.name, "0")) }
    var units by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var resistanceText by rememberSaveable { mutableStateOf("50") }
    val value = values.readEntry(form).orEmpty()
    val source = units.readEntry(form)?.let(RadioUnit::valueOf) ?: fields.first()
    val numeric = parseConverterNumber(value, source)
        ?.takeIf {
            when (conversion) {
                Conversion.WAVE -> it > 0
                Conversion.POWER, Conversion.SIGNAL -> source in listOf(DBM, DBW, DB_MICROVOLT) || it >= 0
                Conversion.GAIN -> true
                Conversion.WIRE -> if (source == AWG) it.toInt() in WireGauge.supportedGauges else it > 0
                else -> it >= 0
            }
        }
    val resistance = if (conversion == Conversion.SIGNAL) {
        parseConverterNumber(resistanceText, WATT)?.takeIf { it > 0 }
    } else null
    val inputHint = when {
        conversion == Conversion.WIRE && value.isNotBlank() && numeric == null -> R.string.unit_converter_wire_range
        source == FEET_INCHES -> R.string.unit_converter_mixed_hint
        value.isNotBlank() && numeric == null -> R.string.unit_converter_invalid
        else -> null
    }
    val outputs = numeric?.let { converted(conversion, source, it, reverse, resistance) }.orEmpty()
    val unitLabels = stringArrayResource(R.array.unit_converter_units)
    val locale = LocalConfiguration.current.locales[0]
    val context = LocalContext.current
    val title = stringResource(R.string.unit_converter_title)
    val copied = stringResource(R.string.unit_converter_copied)
    val scroll = rememberPageScrollState()
    val label = when {
        conversion == Conversion.WAVE && reverse -> R.string.unit_converter_wavelength_value
        conversion == Conversion.SIGNAL && source in listOf(DBM, MILLIWATT, WATT) -> R.string.unit_converter_power_value
        conversion == Conversion.WIRE && source == MM -> R.string.unit_converter_wire_diameter
        conversion == Conversion.WIRE && source == SQUARE_MM -> R.string.unit_converter_wire_area
        else -> conversion.label
    }

    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(scroll).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        var choosing by rememberSaveable { mutableStateOf(false) }
        var preferred by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
        val names = listOf(R.string.lab_wave, R.string.lab_length, R.string.lab_watts,
            R.string.lab_gain, R.string.lab_loss, R.string.lab_signal, R.string.lab_wire)
        val symbols = listOf("∿", "↔", "ϟ", "↗", "↘", "∿", "◎")
        FilledTonalButton({ choosing = true }, Modifier.fillMaxWidth()) {
            Text(symbols[conversion.ordinal] + "   " + stringResource(names[conversion.ordinal]) + "   ⌄")
        }
        if (choosing) ModalBottomSheet(onDismissRequest = { choosing = false },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.lab_pick), style = MaterialTheme.typography.titleLarge)
                Conversion.entries.chunked(2).forEach { pair ->
                    Row(Modifier.padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { option ->
                            OutlinedCard(onClick = { conversion = option; choosing = false }, modifier = Modifier.weight(1f)) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(symbols[option.ordinal], color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.headlineSmall)
                                    Text(stringResource(names[option.ordinal]))
                                    Text(option.fields.take(3).joinToString(" · ") { unitLabels[it.ordinal] },
                                        style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
        if (conversion == Conversion.WAVE)        if (conversion == Conversion.WAVE) {
            Text(stringResource(R.string.unit_converter_direction), style = MaterialTheme.typography.bodyMedium)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(R.string.unit_converter_forward, R.string.unit_converter_reverse).forEachIndexed { index, text ->
                    SegmentedButton(
                        selected = reverse == (index == 1),
                        onClick = { reverse = index == 1 },
                        shape = SegmentedButtonDefaults.itemShape(index, 2),
                        icon = {},
                    ) { Text(stringResource(text)) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value, { values = values.writeEntry(form, it.boundedNumericText()) },
                modifier = Modifier.weight(1f),
                label = { Text(stringResource(label)) },
                singleLine = true,
                isError = value.isNotBlank() && numeric == null,
                supportingText = inputHint?.let { hint -> { Text(stringResource(hint)) } },
                keyboardOptions = KeyboardOptions(keyboardType = if (source in listOf(FOOT, INCH, FEET_INCHES, DBM, DBW, DBI, DBD, DB_MICROVOLT, AWG))
                    KeyboardType.Text else KeyboardType.Decimal),
            )
            ConverterDropdown(
                stringResource(R.string.unit_converter_unit), unitLabels[source.ordinal],
                fields.map { it to unitLabels[it.ordinal] }, { units = units.writeEntry(form, it.name) },
                Modifier.weight(if (conversion == Conversion.LOSS) 0.95f else 0.65f),
            )
        }
        val quick = when (source) {
            MHZ -> listOf("3.5", "7", "14", "28", "145", "430")
            WATT -> listOf("0.1", "1", "5", "10", "50", "100")
            DBM -> listOf("-120", "-100", "-73", "-50", "0")
            else -> emptyList()
        }
        if (quick.isNotEmpty()) Row(Modifier.horizontalScroll(rememberScrollState())) {
            quick.forEach { sample ->
                TextButton({ values = values.writeEntry(form, sample) }) {
                    Text(formatUnitNumber(sample.toDouble(), locale))
                }
            }
        }
        if (conversion == Conversion.SIGNAL) {
            val presets = listOf("50", "75", "600")
            ToolTabs(presets.map { it + " " + stringResource(R.string.lab_ohm) } + stringResource(R.string.lab_other),
                presets.indexOf(resistanceText).let { if (it < 0) 3 else it }) {
                resistanceText = presets.getOrNull(it).orEmpty()
            }
            OutlinedTextField(
                resistanceText, { resistanceText = it.boundedNumericText() },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.unit_converter_resistance)) },
                singleLine = true,
                isError = resistance == null,
                supportingText = if (resistance == null) {
                    { Text(stringResource(R.string.unit_converter_resistance_error)) }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        }
        if (conversion == Conversion.WIRE && value.isNotBlank() && numeric != null && outputs.isEmpty()) {
            HelpText(R.string.unit_converter_wire_range)
        }
        if (conversion == Conversion.LOSS) HelpText(R.string.unit_converter_loss_hint)
        if (outputs.isNotEmpty()) OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text(stringResource(R.string.unit_converter_result), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.lab_main), style = MaterialTheme.typography.bodySmall)
                fun identity(v: ConvertedValue) = v.unit.name + (v.label ?: 0)
                val primary = preferred.readEntry(form) ?: outputs.firstOrNull { it.unit == DBM && conversion == Conversion.POWER }?.let(::identity)
                outputs.sortedByDescending { identity(it) == primary }.forEachIndexed { index, result ->
                    if (index > 0) HorizontalDivider()
                    val unit = unitLabels[result.unit.ordinal]
                    val copyValue = when {
                        result.value.isFinite() && result.unit == FEET_INCHES -> formatMixedLength(result.value, locale)
                        result.unit == AWG -> "${formatGauge(result.value.toInt())} $unit"
                        result.value.isFinite() -> "${formatUnitNumber(result.value, locale)} $unit"
                        result.value == Double.NEGATIVE_INFINITY && numeric == 0.0 &&
                            conversion in listOf(Conversion.POWER, Conversion.SIGNAL) ->
                            stringResource(R.string.unit_converter_no_finite)
                        else -> stringResource(R.string.unit_converter_out_of_range)
                    }
                    val compactValue = if (result.value.isFinite() && result.unit != FEET_INCHES && result.unit != AWG) {
                        val rounded = BigDecimal.valueOf(result.value).round(MathContext(6)).toDouble()
                        if (rounded.isFinite()) "${formatUnitNumber(rounded, locale)} $unit" else copyValue
                    } else copyValue
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).clickable { preferred = preferred.writeEntry(form, identity(result)) }) {
                            result.label?.let { Text(stringResource(it), style = MaterialTheme.typography.bodySmall) }
                            Text(compactValue, style = if (index == 0) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.bodyLarge,
                                color = if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                        if (result.value.isFinite()) IconButton(onClick = {
                            context.getSystemService(ClipboardManager::class.java)?.let {
                                it.setPrimaryClip(ClipData.newPlainText(title, copyValue))
                                onMessage(copied)
                            }
                        }) {
                            Icon(painterResource(R.drawable.ic_copy_conversion), stringResource(R.string.unit_converter_copy, copyValue))
                        }
                    }
                    if (index == 0 && numeric != null) {
                        ConversionDiagram(conversion, source, numeric, outputs, unitLabels.toList(), locale)
                    }
                }
            }
        }
        ConverterExplanation(conversion, source, numeric, outputs, locale, unitLabels)
    }
}

private fun parseConverterNumber(value: String, source: RadioUnit): Double? =
    value.takeIf { it.length <= PositiveDecimalParser.MAX_CHARACTERS }?.let { RadioUnitConversions.parse(it, source) }

private fun formatGauge(gauge: Int): String = if (gauge > 0) gauge.toString() else "${1 - gauge}/0"

private fun ArrayList<String>.readEntry(key: String) =
    chunked(2).firstOrNull { it.first() == key }?.getOrNull(1)

private fun ArrayList<String>.writeEntry(key: String, value: String): ArrayList<String> =
    ArrayList(chunked(2).filterNot { it.first() == key }.flatten() + listOf(key, value))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> ConverterDropdown(
    label: String, value: String, options: List<Pair<T, String>>, select: (T) -> Unit, modifier: Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = value, onValueChange = {}, readOnly = true, singleLine = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (key, text) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { expanded = false; select(key) })
            }
        }
    }
}

private fun converted(
    conversion: Conversion, source: RadioUnit, value: Double, reverse: Boolean, resistance: Double?,
): List<ConvertedValue> {
    if (conversion == Conversion.WAVE) {
        if (reverse) return frequencyUnits.map { ConvertedValue(it, RadioUnitConversions.frequencyWavelength(value, source, it)) }
        val meters = RadioUnitConversions.frequencyWavelength(value, source, M)
        val target = when {
            meters >= 1 -> M
            meters >= 0.01 -> CM
            else -> MM
        }
        val wave = RadioUnitConversions.frequencyWavelength(value, source, target)
        return listOf(
            ConvertedValue(target, wave, R.string.unit_converter_wave_result),
            ConvertedValue(target, wave / 2, R.string.unit_converter_half_wave),
            ConvertedValue(target, wave / 4, R.string.unit_converter_quarter_wave),
        )
    }
    if (conversion == Conversion.WIRE) {
        val gauge = if (source == AWG) value.toInt() else WireGauge.closest(value, source) ?: return emptyList()
        val diameter = ConvertedValue(MM, WireGauge.diameterMm(gauge),
            if (source == AWG) R.string.unit_converter_wire_diameter else R.string.unit_converter_gauge_diameter)
        val area = ConvertedValue(SQUARE_MM, WireGauge.areaSquareMm(gauge),
            if (source == AWG) R.string.unit_converter_wire_area else R.string.unit_converter_gauge_area)
        return if (source == AWG) listOf(diameter, area)
        else listOf(ConvertedValue(AWG, gauge.toDouble(), R.string.unit_converter_closest_gauge), diameter, area)
    }
    if (conversion == Conversion.SIGNAL && resistance == null) return emptyList()
    val targets = when (conversion) {
        Conversion.LENGTH -> listOf(M, CM, MM, FOOT, INCH, FEET_INCHES)
        Conversion.SIGNAL -> listOf(MICROVOLT, MILLIVOLT, VOLT, DB_MICROVOLT, DBM, MILLIWATT, WATT)
        else -> conversion.fields
    }
    return targets.filterNot { it == source }.map { target ->
        val result = when (conversion) {
            Conversion.LENGTH -> RadioUnitConversions.length(value, source, target)
            Conversion.POWER -> RadioUnitConversions.power(value, source, target)
            Conversion.GAIN -> RadioUnitConversions.antennaGain(value, source)
            Conversion.LOSS -> RadioUnitConversions.cableLoss(value, source, target)
            Conversion.SIGNAL -> RadioUnitConversions.signalLevel(value, source, target, requireNotNull(resistance))
            Conversion.WAVE, Conversion.WIRE -> error("Multi-result conversion handled above")
        }
        ConvertedValue(target, result)
    }
}

@Composable
private fun ConverterExplanation(
    conversion: Conversion, source: RadioUnit, value: Double?, outputs: List<ConvertedValue>,
    locale: Locale, unitLabels: Array<String>,
) {
    val header = if (conversion == Conversion.LOSS) R.string.unit_converter_how else R.string.unit_converter_formulas
    val note = when (conversion) {
        Conversion.WAVE -> R.string.unit_converter_wave_note
        Conversion.LENGTH -> R.string.unit_converter_length_note
        Conversion.POWER -> R.string.unit_converter_power_note
        Conversion.GAIN -> R.string.unit_converter_gain_note
        Conversion.LOSS -> R.string.unit_converter_loss_note
        Conversion.SIGNAL -> R.string.unit_converter_signal_note
        Conversion.WIRE -> R.string.unit_converter_wire_note
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(header), style = MaterialTheme.typography.titleSmall)
        if (conversion == Conversion.LOSS) {
            val perMeter = value?.let { RadioUnitConversions.cableLoss(it, source, DB_PER_M) }?.takeIf(Double::isFinite)
            val factor = formatUnitNumber(source.factor, locale)
            val first = when {
                source == DB_PER_M && perMeter != null -> stringResource(R.string.unit_converter_loss_already, formatUnitNumber(perMeter, locale))
                source == DB_PER_M -> stringResource(R.string.unit_converter_loss_keep)
                perMeter != null -> stringResource(R.string.unit_converter_loss_divide_result,
                    formatUnitNumber(value, locale), factor, formatUnitNumber(perMeter, locale))
                else -> stringResource(R.string.unit_converter_loss_divide, factor)
            }
            Text(first, style = MaterialTheme.typography.bodyMedium)
            listOf(DB_PER_100_FT, DB_PER_100_M).filterNot { it == source }.forEach { target ->
                val destination = stringResource(if (target == DB_PER_100_FT)
                    R.string.unit_converter_loss_100ft else R.string.unit_converter_loss_100m)
                val length = formatUnitNumber(target.factor, locale)
                val result = outputs.firstOrNull { it.unit == target }?.value?.takeIf(Double::isFinite)
                val step = if (perMeter != null && result != null) {
                    stringResource(R.string.unit_converter_loss_multiply_result, destination, formatUnitNumber(perMeter, locale),
                        length, formatUnitNumber(result, locale), unitLabels[target.ordinal])
                } else stringResource(R.string.unit_converter_loss_multiply, destination, length)
                Text(step, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            val formulas = when (conversion) {
                Conversion.WAVE -> R.array.unit_converter_wave_formulas
                Conversion.LENGTH -> R.array.unit_converter_length_formulas
                Conversion.POWER -> R.array.unit_converter_power_formulas
                Conversion.GAIN -> R.array.unit_converter_gain_formulas
                Conversion.SIGNAL -> R.array.unit_converter_signal_formulas
                Conversion.WIRE -> R.array.unit_converter_wire_formulas
                Conversion.LOSS -> error("Loss explanation handled above")
            }
            stringArrayResource(formulas).forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
        Text(stringResource(note), style = MaterialTheme.typography.bodySmall)
    }
}

private fun formatUnitNumber(value: Double, locale: Locale): String {
    val pattern = if (value != 0.0 && (abs(value) < 0.00001 || abs(value) >= 1e10)) "0.########E0"
        else "0.#########"
    return DecimalFormat(pattern, DecimalFormatSymbols.getInstance(locale)).format(value)
}

@Composable
private fun formatMixedLength(totalInches: Double, locale: Locale): String {
    var feet = floor(totalInches / 12)
    var inches = round((totalInches % 12) * 1e6) / 1e6
    if (inches == 12.0) {
        feet++
        inches = 0.0
    }
    val format = DecimalFormat("0.######", DecimalFormatSymbols.getInstance(locale))
    return stringResource(R.string.unit_converter_mixed_format, format.format(feet), format.format(inches))
}

@Composable
private fun ConversionDiagram(kind: Conversion, source: RadioUnit, input: Double,
    outputs: List<ConvertedValue>, labels: List<String>, locale: Locale) {
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.labelMedium.copy(color = colors.onSurface)
    val measure = rememberTextMeasurer()
    val db = stringResource(R.string.lab_db)
    fun value(unit: RadioUnit) = if (unit == source) input else outputs.firstOrNull { it.unit == unit }?.value
    fun label(unit: RadioUnit) = value(unit)?.takeIf { it.isFinite() }?.let {
        formatUnitNumber(it, locale) + " " + labels[unit.ordinal]
    } ?: "—"
    Canvas(Modifier.fillMaxWidth().height(126.dp).padding(horizontal = 10.dp)) {
        fun pt(x: Double, y: Double) = Offset((size.width * x).toFloat(), (size.height * y).toFloat())
        fun line(x: Double, y: Double, end: Double, bottom: Double, width: Float = 2f) =
            drawLine(colors.secondary, pt(x,y), pt(end,bottom), width.dp.toPx())
        fun text(x: Double, y: Double, s: String) {
            val layout = measure.measure(s, style)
            drawText(layout, topLeft = pt(x,y) - Offset(layout.size.width/2f, layout.size.height/2f))
        }
        when (kind) {
            Conversion.WAVE -> {
                val path = Path()
                for (i in 0..120) {
                    val point = pt(i/120.0, .44 - .22 * kotlin.math.sin(i * Math.PI / 60))
                    if (i == 0) path.moveTo(point.x,point.y) else path.lineTo(point.x,point.y)
                }
                line(.0,.44,1.0,.44,1f)
                drawPath(path, colors.primary, style = Stroke(2.dp.toPx()))
                listOf(1.0, .5, .25).forEachIndexed { i, width ->
                    val y = listOf(.15,.92,.72)[i]
                    line(.0,y,width,y,1f)
                    for (x in listOf(.0,width)) line(x,y-.025,x,y+.025)
                    text(width/2,y-.08,listOf("λ","λ/2","λ/4")[i])
                }
            }
            Conversion.WIRE -> {
                val diameter = value(MM) ?: return@Canvas
                val radius = size.minDimension * (.25f + .07f * kotlin.math.log10(diameter).toFloat()).coerceIn(.08f,.36f)
                val center = pt(.23,.5)
                drawCircle(colors.tertiary, radius, center)
                drawLine(colors.onTertiary, center - Offset(radius,0f),center + Offset(radius,0f), 2.dp.toPx())
                text(.7,.36,"Ø " + label(MM))
                text(.7,.64,label(SQUARE_MM))
            }
            Conversion.LENGTH -> {
                line(.0,.5,1.0,.5)
                for (i in 0..40) line(i/40.0,.5,i/40.0,if (i%5==0) .28 else .4,1f)
                for (i in 0..31) line(i*.03175,.5,i*.03175,if (i%4==0) .72 else .6,1f)
                text(.5,.14,label(CM)); text(.5,.86,label(INCH))
            }
            Conversion.POWER, Conversion.SIGNAL -> {
                val power = value(DBM)?.takeIf { it.isFinite() } ?: return@Canvas
                val base = floor(power/10)*10-20
                line(.05,.5,.95,.5)
                for (i in 0..5) {
                    val x = .05+i*.18
                    line(x,.43,x,.57)
                    text(x,.32,formatUnitNumber(base+i*10,locale))
                }
                drawCircle(colors.tertiary,5.dp.toPx(),pt(.05+.9*(power-base)/50,.5))
                text(.5,.1,label(DBM))
                text(.5,.8,label(if (kind == Conversion.SIGNAL) MILLIVOLT else WATT))
            }
            Conversion.GAIN -> {
                text(.5,.12,label(DBD)); line(.1,.3,.9,.3); line(.1,.7,.9,.7)
                drawCircle(colors.primary,5.dp.toPx(),pt(.38,.3))
                drawCircle(colors.primary,5.dp.toPx(),pt(.62,.7))
                text(.5,.5,"+ " + formatUnitNumber(2.15,locale) + " " + db)
                text(.5,.88,label(DBI))
            }
            Conversion.LOSS -> {
                val loss = value(DB_PER_100_M) ?: return@Canvas
                line(.06,.5,.94,.5,8f)
                text(.5,.2,label(DB_PER_100_M))
                text(.5,.8,"1 " + labels[WATT.ordinal] + " → " +
                    formatUnitNumber(Math.pow(10.0,-loss/10),locale) + " " + labels[WATT.ordinal])
            }
        }
    }
    Text(stringResource(R.string.lab_scale), style = MaterialTheme.typography.labelSmall)
}
