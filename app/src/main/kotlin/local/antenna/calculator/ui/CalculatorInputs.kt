package local.antenna.calculator.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.core.format.LengthFormatter
import local.antenna.calculator.core.input.*
import local.antenna.calculator.core.trimming.AntennaType
import local.antenna.calculator.core.units.*
import local.antenna.calculator.state.*

@Composable
internal fun CalculatorInputs(
    state: CalculatorUiState, onEvent: (CalculatorEvent) -> Unit, estimated: Boolean,
    chooseSource: (Boolean) -> Unit, traces: List<local.antenna.calculator.measurements.MeasurementTrace>,
    openMeasurements: () -> Unit,
) {
    val draft = state.draft
    val settings = draft.settings
    val sizing = settings.section == Section.SIZING
    val context = LocalContext.current
    val resources = androidx.compose.ui.platform.LocalResources.current
    if (sizing) {
        NumericInput(FieldKey.SIZING_FREQUENCY, R.string.frequency, state, onEvent)
        val unit = FrequencyUnit.valueOf(draft[FieldKey.SIZING_FREQUENCY].unit)
        val hz = draft[FieldKey.SIZING_FREQUENCY].frequency().validValue()?.hertz
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(3500000L, 7000000L, 14000000L, 28000000L, 145000000L, 430000000L).forEach { value ->
                val text = Frequency.ofHertz(value).inUnit(unit).inputText()
                FilterChip(hz == value, { onEvent(CalculatorEvent.Edit(FieldKey.SIZING_FREQUENCY, text)) },
                    label = { Text(localizedNumber(context, text)) })
            }
        }
        NumericInput(FieldKey.FACTOR, R.string.factor, state, onEvent)
        val factor = draft[FieldKey.FACTOR].factor().validValue()
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ShorteningFactor.PRESETS.forEach { preset ->
                val value = java.math.BigDecimal.valueOf(preset.tenThousandths.toLong(), 4).inputText()
                val number = localizedNumber(context, coefficientText(preset.tenThousandths / 100))
                FilterChip(selected = factor == preset, onClick = { onEvent(CalculatorEvent.Edit(FieldKey.FACTOR, value)) },
                    label = { Text(number) }, modifier = Modifier.testTag("factor-${preset.tenThousandths}"))
            }
        }
        if (factor != null) {
            if (factor.tenThousandths >= 8000) Slider(factor.tenThousandths.toFloat(), {
                onEvent(CalculatorEvent.Edit(FieldKey.FACTOR, java.math.BigDecimal.valueOf(it.toLong(), 4).inputText()))
            }, valueRange = 8000f..10000f, modifier = Modifier.semantics { contentDescription = resources.getString(R.string.factor) })
            Text(stringResource(R.string.mc_short) + " · " + matchingNumber(context, (10000 - factor.tenThousandths) / 100.0, 2) + " %",
                style = MaterialTheme.typography.bodyMedium)
        }
        ScalingDetails(R.string.mc_factor) {
            HelpText(R.string.factor_note)
            HelpText(R.string.model_dipole_factor)
        }
        if (factor != null && factor.tenThousandths < 9000) HelpText(R.string.factor_low_note)
    } else {
        val dipole = settings.antennaType == AntennaType.SYMMETRIC_DIPOLE
        val types = listOf(AntennaType.MONOPOLE, AntennaType.SYMMETRIC_DIPOLE)
        ToolTabs(listOf(stringResource(R.string.mc_whip), stringResource(R.string.mc_dipole)),
            if (dipole) 1 else 0, modifierForTab = { Modifier.testTag("antenna-${types[it]}") }) {
            onEvent(CalculatorEvent.Settings(settings.copy(antennaType = types[it])))
        }
        ToolTabs(listOf(stringResource(R.string.mc_measured), stringResource(R.string.mc_estimate)),
            if (estimated) 1 else 0, modifierForTab = { Modifier.testTag("length-source-$it") }) { chooseSource(it == 1) }
        val label = if (dipole) R.string.dipole_actual_length else R.string.actual_length
        if (estimated) {
            val length = state.transferableSizingLength()
            val unit = LengthUnit.valueOf(draft[FieldKey.ACTUAL_LENGTH].unit)
            Text(stringResource(if (dipole) R.string.dipole_total else R.string.mc_whip) + " · " + (length?.let { formatLength(context, it.nanometers / 1e9, unit) } ?: "—"))
            HelpText(R.string.mc_estimate_note)
        } else NumericInput(FieldKey.ACTUAL_LENGTH, label, state, onEvent)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= 332.dp && androidx.compose.ui.platform.LocalDensity.current.fontScale <= 1.1f) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) { NumericInput(FieldKey.MEASURED, R.string.mc_res, state, onEvent) }
                    Box(Modifier.weight(1f)) { NumericInput(FieldKey.TARGET, R.string.mc_target, state, onEvent) }
                }
            } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NumericInput(FieldKey.MEASURED, R.string.measured_frequency, state, onEvent)
                NumericInput(FieldKey.TARGET, R.string.target_frequency, state, onEvent)
            }
        }
        VnaFrequencyPicker(traces, state, onEvent, openMeasurements)
        ScalingDetails(R.string.mc_measured_hint) { HelpText(R.string.resonance_note); HelpText(R.string.mc_shared) }
        FrequencyShift(state)
    }
}

@Composable
private fun NumericInput(key: FieldKey, label: Int, state: CalculatorUiState, onEvent: (CalculatorEvent) -> Unit) {
    val field = if (key == FieldKey.ACTUAL_LENGTH) state.trimming.actualLength else state.draft[key]
    val error = inputErrorResource(key, field)
    val errorMessage = error?.let { stringResource(it) }
    val focusManager = LocalFocusManager.current
    val requester = remember(key) { FocusRequester() }
    var hadFocus by remember(key) { mutableStateOf(false) }
    LaunchedEffect(key) { if (field.focused) requester.requestFocus() }
    val (frequencyModifier, frequencyTransformation) = megahertzFieldPresentation(
        Modifier, field.unit == FrequencyUnit.MEGAHERTZ.name,
    )
    val locale = LocalConfiguration.current.locales[0]
    val roundedLength = if (key.isLength && !field.focused) field.length().validValue()?.let {
        LengthFormatter.format(it, LengthUnit.valueOf(field.unit))
    } else null
    val lengthTransformation = roundedLength?.let { display ->
        val number = if (locale.language == "ru") display.number else display.number.replace(',', '.')
        VisualTransformation { raw ->
            val shown = if (display.isBelowResolution) "< $number" else number
            TransformedText(AnnotatedString(shown), object : OffsetMapping {
                override fun originalToTransformed(offset: Int) = offset.coerceAtMost(shown.length)
                override fun transformedToOriginal(offset: Int) = offset.coerceAtMost(raw.length)
            })
        }
    }
    var menu by androidx.compose.runtime.saveable.rememberSaveable(key) { mutableStateOf(false) }
    AppTextField(value = field.text,
        trailingIcon = if (key == FieldKey.FACTOR) null else ({
            val units = if (key.isLength) LengthUnit.entries.map { it.name to it.labelResource() }
                else FrequencyUnit.entries.map { it.name to it.labelResource() }
            Box {
                TextButton(onClick = { menu = true }, modifier = Modifier.testTag("unit-${key.name}"),
                    contentPadding = PaddingValues(horizontal = 5.dp)) {
                    Text(stringResource(units.first { it.first == field.unit }.second) + " ▾")
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    units.forEach { (name, resource) ->
                        DropdownMenuItem(text = { Text(stringResource(resource)) },
                            modifier = Modifier.testTag("unit-${key.name}-$name"), onClick = {
                                menu = false
                                onEvent(CalculatorEvent.ChangeUnit(key, name))
                            })
                    }
                }
            }
        }), onValueChange = { if (it.acceptsDecimalEdit()) onEvent(CalculatorEvent.Edit(key, it)) },
        visualTransformation = lengthTransformation ?: frequencyTransformation,
        modifier = frequencyModifier.fillMaxWidth().testTag("field-${key.name}").semantics {
            if (errorMessage != null) error(errorMessage)
        }.focusRequester(requester).onFocusChanged {
            // Initial unfocused composition is not a user blur and must not reveal empty-field errors.
            if (it.isFocused || hadFocus) onEvent(CalculatorEvent.Focus(key, it.isFocused))
            hadFocus = it.isFocused
        },
        label = stringResource(label), singleLine = true,
        isError = error != null, supportingText = if (errorMessage != null) { { Text(errorMessage, Modifier.testTag("error-${key.name}").semantics { liveRegion = LiveRegionMode.Polite }) } } else null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
    )

}

fun inputErrorResource(key: FieldKey, field: NumericDraft): Int? {
    if (!field.hasVisibleError(key)) return null
    return when (val parsed = field.state(key)) {
        FieldState.Empty -> R.string.error_empty
        FieldState.Incomplete -> R.string.error_incomplete
        is FieldState.Valid -> null
        is FieldState.Invalid -> when (parsed.error) {
            InputError.TOO_LONG -> R.string.error_too_long
            InputError.INVALID_NUMBER -> R.string.error_number
            InputError.NON_POSITIVE -> R.string.error_positive
            InputError.OUT_OF_RANGE -> when (key) {
                FieldKey.FACTOR -> R.string.error_factor_range
                FieldKey.ACTUAL_LENGTH -> R.string.error_length_range
                else -> R.string.error_frequency_range
            }
            InputError.TOO_PRECISE -> when (key) {
                FieldKey.FACTOR -> R.string.error_factor_step
                FieldKey.ACTUAL_LENGTH -> R.string.error_length_step
                else -> R.string.error_frequency_step
            }
        }
    }
}

@Composable
fun <T> ChoicePicker(label: String, options: List<T>, selected: T, text: @Composable (T) -> String, onSelect: (T) -> Unit, tag: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { value ->
                val option = text(value)
                FilterChip(selected = selected == value, onClick = { onSelect(value) }, label = { Text(option) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("$tag-$value").semantics {
                        contentDescription = "$label: $option"
                    })
            }
        }
    }
}

@Composable
fun HelpText(resource: Int, vararg formatArgs: Any) {
    val text = if (formatArgs.isEmpty()) stringResource(resource) else stringResource(resource, *formatArgs)
    SelectableText(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
