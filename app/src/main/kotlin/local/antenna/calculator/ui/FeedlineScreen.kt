package local.antenna.calculator.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.core.feedline.AttenuationUnit
import local.antenna.calculator.core.feedline.FeedlineLoss
import local.antenna.calculator.core.feedline.FeedlineLengthLimit
import local.antenna.calculator.core.feedline.MismatchedFeedlineLoss
import local.antenna.calculator.core.feedline.calculateFeedlineLoss
import local.antenna.calculator.core.feedline.calculateMismatchedFeedlineLoss
import local.antenna.calculator.core.units.FrequencyUnit
import local.antenna.calculator.data.CableCatalog
import local.antenna.calculator.data.CableProfile
import local.antenna.calculator.state.CalculatorEvent
import local.antenna.calculator.state.CalculatorUiState
import local.antenna.calculator.state.FeedlineDraft
import local.antenna.calculator.state.FeedlineTask
import local.antenna.calculator.state.boundedNumericText
import java.math.BigDecimal
import java.text.NumberFormat
import kotlin.math.abs
import local.antenna.calculator.core.units.LengthUnit

private fun AttenuationUnit.label() = when (this) {
    AttenuationUnit.PER_100_METRES -> R.string.feedline_per_metres
    AttenuationUnit.PER_100_FEET -> R.string.feedline_per_feet
}

private fun number(context: Context, value: Number, digits: Int): String =
    NumberFormat.getNumberInstance(context.resources.configuration.locales[0]).apply {
        isGroupingUsed = false
        maximumFractionDigits = digits
    }.format(value)

private fun rows(
    context: Context,
    result: FeedlineLoss,
    maximum: FeedlineMaximumCalculation? = null,
    mismatch: MismatchedFeedlineLoss? = null,
): List<Pair<Int, String>> = buildList {
    fun addResult(label: Int, value: Double, unit: Int, digits: Int = 2) {
        val minimum = if (digits == 3) 0.001 else 0.01
        val shown = if (value > 0 && value < minimum) "< " + number(context, minimum, digits) else number(context, value, digits)
        add(label to context.getString(unit, shown))
    }
    if (mismatch != null) {
        addResult(R.string.feed_mismatch_matched, mismatch.matchedDecibels, R.string.matching_db, 3)
        addResult(R.string.feed_mismatch_extra, mismatch.additionalDecibels, R.string.matching_db, 3)
        addResult(R.string.feed_mismatch_total, result.decibels, R.string.matching_db, 3)
    } else if (maximum == null) addResult(R.string.feedline_loss, result.decibels, R.string.matching_db)
    else {
        addResult(R.string.feed_limit_cable_loss, maximum.cableDecibels.toDouble(), R.string.matching_db)
        addResult(R.string.feed_limit_connection_result, maximum.connectionDecibels.toDouble(), R.string.matching_db)
        addResult(R.string.feed_limit_total_loss, result.decibels, R.string.matching_db)
    }
    addResult(if (mismatch == null) R.string.feedline_transmitted else R.string.feed_mismatch_share,
        result.transmittedFraction * 100, R.string.matching_percent)
    result.outputWatts?.let {
        addResult(if (mismatch == null) R.string.feedline_output else R.string.feed_mismatch_load, it, R.string.feedline_watts)
    }
    result.lostWatts?.let {
        val label = when {
            mismatch != null -> R.string.feed_mismatch_dissipated
            maximum != null -> R.string.feed_limit_line_lost
            else -> R.string.feedline_lost
        }
        addResult(label, it, R.string.feedline_watts)
    }
}

private fun FeedlineDraft.calculateStandard(
    profile: CableProfile?, allowProvisional: Boolean = false, passportFrequency: Long? = hertz(),
): FeedlineLoss? {
    if (task == FeedlineTask.MAXIMUM_LENGTH) return maximumCalculation(profile, allowProvisional, passportFrequency)?.transmission
    if (task == FeedlineTask.MISMATCH_LOSS) return null
    return matchedLoss(profile, allowProvisional, passportFrequency)
}

private fun FeedlineDraft.matchedLoss(
    profile: CableProfile?, allowProvisional: Boolean = false, passportFrequency: Long? = hertz(),
): FeedlineLoss? {
    val hertz = hertz() ?: return null
    val length = metres() ?: return null
    val inputWatts = watts()
    if (power.isNotBlank() && inputWatts == null) return null
    return if (profileId == null) {
        val attenuation = manualAttenuation()?.takeIf { allowProvisional || attenuationHertz == hertz } ?: return null
        calculateFeedlineLoss(length, attenuation, enteredAttenuationUnit, inputWatts)
    } else {
        val attenuation = profile?.attenuation?.get(passportFrequency) ?: return null
        calculateFeedlineLoss(length, attenuation, profile.unit, inputWatts)
    }
}

private fun FeedlineDraft.calculateMismatch(profile: CableProfile?): MismatchedFeedlineLoss? {
    val hertz = hertz() ?: return null
    val swr = swr()?.takeIf { loadSwrHertz == hertz } ?: return null
    val matched = matchedLoss(profile) ?: return null
    return calculateMismatchedFeedlineLoss(matched.decibels, swr, watts())
}

private fun FeedlineTask.title() = when (this) {
    FeedlineTask.LOSS -> R.string.feed_task_loss
    FeedlineTask.MAXIMUM_LENGTH -> R.string.feed_task_max
    FeedlineTask.MISMATCH_LOSS -> R.string.feed_task_mismatch
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeedlineTaskPicker(selected: FeedlineTask, enabled: Boolean, select: (FeedlineTask) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = enabled && it }) {
        OutlinedTextField(
            value = stringResource(selected.title()), onValueChange = {}, readOnly = true, enabled = enabled,
            label = { Text(stringResource(R.string.feed_task)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled)
                .testTag("feedline-task"),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            FeedlineTask.entries.forEach { task ->
                DropdownMenuItem(text = { Text(stringResource(task.title())) }, onClick = {
                    expanded = false
                    select(task)
                }, modifier = Modifier.testTag("feedline-task-${task.name}"))
            }
        }
    }
}

@Composable
internal fun FeedlineScreen(
    state: CalculatorUiState,
    currentState: () -> CalculatorUiState,
    onEvent: (CalculatorEvent) -> Unit,
    onCopied: () -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val appName = stringResource(R.string.app_name)
    val catalog = remember(context) { CableCatalog.read(context) }
    val focus = LocalFocusManager.current
    val draft = state.draft.feedline
    val profile = catalog.profile(draft.profileId)
    val hertz = draft.hertz()
    val point = profile?.attenuation?.get(hertz)
    val previewHertz = if (hertz != null && point == null) {
        profile?.attenuation?.keys?.minWithOrNull(compareBy<Long> { abs(it - hertz) }.thenBy { it })
    } else null
    val previewFrequency = previewHertz?.let { context.frequencyWithUnit(it, draft.frequencyUnit) }
    val provisional = draft.profileId == null && hertz != null && draft.manualAttenuation() != null && draft.attenuationHertz != hertz
    val mismatchMode = draft.task == FeedlineTask.MISMATCH_LOSS
    val staleSwr = hertz != null && draft.swr() != null && draft.loadSwrHertz != hertz
    val mismatch = if (mismatchMode) draft.calculateMismatch(profile) else null
    val result = if (mismatchMode) mismatch?.transmission
        else draft.calculateStandard(profile, allowProvisional = true, passportFrequency = previewHertz ?: hertz)
    val maximumMode = draft.task == FeedlineTask.MAXIMUM_LENGTH
    val maximum = if (maximumMode) draft.maximumCalculation(profile, true, previewHertz ?: hertz) else null
    var illustration by rememberSaveable { mutableStateOf(FeedlineIllustration.CHART) }
    val enabled = state.editingEnabled
    var details by rememberSaveable { mutableStateOf(false) }
    fun edit(change: (FeedlineDraft) -> FeedlineDraft) =
        onEvent(CalculatorEvent.Feedline(change(currentState().draft.feedline)))

    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberPageScrollState()).padding(20.dp)
            .testTag("feedline-scroll"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (!mismatchMode) HelpText(if (maximumMode) R.string.feed_limit_limits else R.string.feedline_limits)
        StorageNotice(state, onEvent)
        FeedlineTaskPicker(draft.task, enabled) { task -> edit { it.copy(task = task) } }
        if (!mismatchMode) HelpText(if (maximumMode) R.string.feed_limit_screen_intro else R.string.feedline_screen_intro)
        FeedlineHeading(R.string.feedline_inputs)
        ChoicePicker(stringResource(R.string.feedline_method), listOf(true, false), draft.profileId != null,
            { stringResource(if (it) R.string.feedline_datasheet else R.string.feedline_manual) },
            { passport -> edit { it.copy(profileId = if (passport) catalog.profiles.first().id else null) } },
            "feedline-mode")
        if (draft.profileId != null) {
            CableCatalogPicker(stringResource(R.string.feedline_model), profile?.name ?: stringResource(R.string.feedline_unknown),
                catalog.profiles, enabled, "feedline-profile", includeManual = false) { chosen ->
                edit { it.copy(profileId = chosen?.id) }
            }
        }
        val frequencyLabel = stringResource(draft.frequencyUnit.labelResource())
        FeedlineField(draft.frequency, stringResource(if (draft.profileId == null) R.string.feed_manual_frequency else R.string.feedline_frequency, frequencyLabel), enabled,
            "feedline-frequency", if (draft.frequency.isNotBlank() && hertz == null) R.string.feedline_frequency_error else null,
            megahertz = draft.frequencyUnit == FrequencyUnit.MEGAHERTZ) {
            edit { value -> value.copy(frequency = it.boundedNumericText()) }
        }
        ChoicePicker(stringResource(R.string.frequency_units), FrequencyUnit.entries, draft.frequencyUnit,
            { stringResource(it.labelResource()) }, { unit -> edit { it.changeFrequencyUnit(unit) } }, "feedline-frequency-unit")
        if (draft.profileId == null) {
            FeedlineField(draft.attenuationText(), stringResource(R.string.feedline_attenuation), enabled, "feedline-attenuation",
                if (draft.attenuation.isNotBlank() && draft.manualAttenuation() == null) R.string.feedline_attenuation_error else null) {
                edit { value -> value.editAttenuation(it) }
            }
            ChoicePicker(stringResource(R.string.feedline_attenuation_unit), AttenuationUnit.entries, draft.attenuationUnit,
                { stringResource(it.label()) }, { unit -> edit { it.copy(attenuationUnit = unit) } }, "feedline-unit")
            if (provisional) {
                HelpText(if (mismatchMode) R.string.feedline_confirm_frequency else R.string.feed_provisional)
                OutlinedButton({ edit { it.copy(attenuationHertz = it.hertz()) } }, enabled = enabled) {
                    Text(stringResource(R.string.feedline_confirm_attenuation))
                }
            }
        } else if (profile != null) {
            if (point != null) {
                Text(number(context, point, 12) + " " + stringResource(profile.unit.label()),
                    style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("feedline-datasheet-value"))
            } else if (hertz != null) {
                if (previewHertz != null && previewFrequency != null) {
                    val explanation = if (mismatchMode) R.string.feed_mismatch_catalog_frequency else R.string.feedline_preview_explanation
                    SelectableText(stringResource(explanation, previewFrequency),
                        style = MaterialTheme.typography.bodyMedium)
                    OutlinedButton({ edit { it.chooseFrequency(previewHertz) } }, enabled = enabled,
                        modifier = Modifier.testTag("feedline-use-preview-frequency")) {
                        Text(stringResource(R.string.feedline_use_preview_frequency, previewFrequency))
                    }
                } else HelpText(R.string.feedline_missing_frequency)
                OutlinedButton({ edit { it.copy(profileId = null) } }, enabled = enabled) {
                    Text(stringResource(R.string.feedline_manual))
                }
            }
            profile.conditions?.let { HelpText(it) }
            var frequencies by remember { mutableStateOf(false) }
            Box {
                OutlinedButton({ frequencies = true }, enabled = enabled) { Text(stringResource(R.string.feedline_frequencies)) }
                DropdownMenu(frequencies, { frequencies = false }) {
                    for (frequency in profile.attenuation.keys) {
                        DropdownMenuItem(text = { Text(context.frequencyWithUnit(frequency, draft.frequencyUnit)) }, onClick = {
                            frequencies = false
                            edit { it.chooseFrequency(frequency) }
                        })
                    }
                }
            }
            CableProfileSource(profile)
        } else {
            HelpText(R.string.feedline_unknown)
        }
        if (maximumMode) {
            FeedlineField(draft.allowedLoss, stringResource(R.string.feed_limit_allowed), enabled, "feedline-allowed-loss",
                if (draft.allowedLoss.isNotBlank() && draft.allowedDecibels() == null) R.string.feed_limit_input_error else null) {
                edit { value -> value.copy(allowedLoss = it.boundedNumericText()) }
            }
            FeedlineField(draft.connectionLoss, stringResource(R.string.feed_limit_connections), enabled, "feedline-connection-loss",
                if (draft.connectionLoss.isNotBlank() && draft.connectionDecibels() == null) R.string.feed_limit_input_error else null) {
                edit { value -> value.copy(connectionLoss = it.boundedNumericText()) }
            }
            HelpText(R.string.feed_limit_connections_help)
        } else {
            FeedlineField(draft.length, stringResource(R.string.feedline_length), enabled, "feedline-length",
                if (draft.length.isNotBlank() && draft.metres() == null) R.string.feedline_length_error else null) {
                edit { value -> value.copy(length = it.boundedNumericText()) }
            }
        }
        if (mismatchMode) {
            FeedlineField(draft.loadSwr, stringResource(R.string.feed_mismatch_swr), enabled, "feedline-load-swr",
                if (draft.loadSwr.isNotBlank() && draft.swr() == null) R.string.feed_mismatch_swr_error else null,
                filterDecimal = false) { input -> edit { it.editLoadSwr(input) } }
            HelpText(R.string.feed_mismatch_swr_help)
            if (staleSwr) {
                HelpText(R.string.feed_mismatch_swr_stale)
                OutlinedButton({ edit { it.copy(loadSwrHertz = it.hertz()) } }, enabled = enabled,
                    modifier = Modifier.testTag("feedline-confirm-load-swr")) {
                    Text(stringResource(R.string.feed_mismatch_confirm_swr))
                }
            }
        }
        val powerLabel = if (mismatchMode) R.string.feed_mismatch_power else R.string.feedline_power
        FeedlineField(draft.power, stringResource(powerLabel), enabled, "feedline-power",
            if (draft.power.isNotBlank() && draft.watts() == null) R.string.feedline_power_error else null) {
            edit { value -> value.copy(power = it.boundedNumericText()) }
        }
        if (mismatchMode) HelpText(R.string.feed_mismatch_power_help)
        FeedlineHeading(R.string.feedline_result, Modifier.testTag("feedline-result-heading"))
        if (maximumMode) {
            ChoicePicker(stringResource(R.string.feed_limit_view), FeedlineIllustration.entries, illustration,
                { stringResource(it.title) }, { illustration = it }, "feedline-illustration")
        }
        val status = when {
            previewFrequency != null -> stringResource(R.string.feedline_preview_result, previewFrequency)
            provisional -> stringResource(R.string.feedline_provisional_label)
            else -> null
        }
        if (maximumMode && illustration != FeedlineIllustration.CABLE) {
            FeedlineLimitIllustration(illustration, maximum, draft.allowedDecibels(), draft.connectionDecibels(), status)
        } else if (!mismatchMode) {
            fun watts(value: Double?) = value?.let {
                val shown = if (it > 0 && it < .01) "< " + number(context, .01, 2) else number(context, it, 2)
                resources.getString(R.string.feedline_watts, shown)
            } ?: "—"
            val caption = when {
                maximumMode -> R.string.feed_limit_legend
                draft.metres() == null -> R.string.feedline_enter_length
                result != null && draft.power.isBlank() -> R.string.feedline_enter_power
                else -> R.string.hero_feed_legend
            }
            if (maximumMode) Text(maximumLengthValue(context, maximum),
                style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("feedline-diagram-length"))
            TransmissionDiagram(TransmissionIllustration.POWER,
                stringResource(R.string.hero_power_in) + "\n" + watts(draft.watts()?.toDouble()),
                stringResource(R.string.hero_power_out) + "\n" + watts(result?.outputWatts),
                result?.lostWatts?.let { stringResource(R.string.hero_dissipated, watts(it)) },
                result?.transmittedFraction, caption, status)
        }
        if (provisional && result != null) HelpText(R.string.feed_provisional)
        if (maximum?.limit == FeedlineLengthLimit.Exceeded) {
            Text(stringResource(R.string.feed_limit_exceeded), color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("feedline-limit-error"))
        } else if (result == null) {
            HelpText(R.string.feedline_pending)
        } else {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth().testTag("feedline-result")) {
                SelectionContainer {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (status != null) {
                            Text(status, style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.testTag("feedline-preview-reference"))
                        }
                        if (maximum != null) {
                            Column(Modifier.testTag("feedline-max-length").semantics(mergeDescendants = true) {}) {
                                Text(stringResource(R.string.feed_limit_title), style = MaterialTheme.typography.bodyMedium)
                                Text(maximumLengthValue(context, maximum), style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary)
                            }
                            HelpText(when {
                                maximum.limit == FeedlineLengthLimit.Unbounded -> R.string.feed_limit_unbounded_help
                                (maximum.limit as? FeedlineLengthLimit.Finite)?.metres?.signum() == 0 -> R.string.feed_limit_zero
                                else -> R.string.feed_limit_rounding
                            })
                        }
                        val stackedMismatch = LocalDensity.current.fontScale > 1.3f ||
                            LocalConfiguration.current.screenWidthDp < 360
                        rows(context, result, maximum, mismatch).forEach { (label, value) ->
                            if (mismatchMode && !stackedMismatch) {
                                val color = if (label == R.string.feed_mismatch_total) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface
                                Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(stringResource(label), Modifier.weight(1f), color = color)
                                    Text(value, color = color)
                                }
                            } else {
                                Column(Modifier.semantics(mergeDescendants = true) {}) {
                                    Text(stringResource(label), style = MaterialTheme.typography.bodyMedium)
                                    Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        if (mismatchMode) {
                            draft.watts()?.let { accepted ->
                                Text(stringResource(R.string.feed_mismatch_balance,
                                    number(context, accepted, 2), number(context, requireNotNull(result.outputWatts), 2)))
                            }
                        }
                        LinearProgressIndicator(progress = { result.transmittedFraction.toFloat() }, modifier = Modifier.fillMaxWidth())
                        if (mismatchMode) HelpText(R.string.feed_mismatch_legend)
                    }
                }
            }
        }
        Button(onClick = {
            focus.clearFocus()
            val latest = currentState().draft.feedline
            val currentProfile = catalog.profile(latest.profileId)
            val currentMismatch = if (latest.task == FeedlineTask.MISMATCH_LOSS) latest.calculateMismatch(currentProfile) else null
            val currentResult = (currentMismatch?.transmission ?: latest.calculateStandard(currentProfile)) ?: return@Button
            val report = report(context, latest, currentProfile, currentResult, currentMismatch)
            (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(
                ClipData.newPlainText(appName, report),
            )
            onCopied()
        }, enabled = result != null && !provisional && previewHertz == null, modifier = Modifier.fillMaxWidth().testTag("feedline-copy")) {
            Text(stringResource(R.string.copy_result))
        }
        PanelButton(details, { details = !details }, modifier = Modifier.testTag("feedline-details")) {
            Text(stringResource(if (maximumMode) R.string.feed_limit_details else R.string.cable_details))
        }
        if (details) {
            if (maximumMode) {
                SelectableText(stringResource(R.string.feed_limit_formula))
                SelectableText(stringResource(R.string.feed_limit_definitions),
                    modifier = Modifier.testTag("feedline-limit-definitions"),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SelectableText(stringResource(R.string.feed_limit_example),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            when {
                maximumMode -> SelectableText(stringResource(R.string.feed_limit_power_formula))
                mismatchMode -> SelectableText(stringResource(R.string.feed_mismatch_formula))
                else -> SelectableText("A = α × L / L₀\nT = 10⁽⁻ᴬ/¹⁰⁾\nP₂ = P₁ × T\nΔP = P₁ × (1 − T)")
            }
            HelpText(when {
                maximumMode -> R.string.feed_limit_power_help
                mismatchMode -> R.string.feed_mismatch_model
                else -> R.string.feedline_formula_help
            })
            if (maximumMode) WebLinkButton({ openSourceWithFeedback(context, FEEDLINE_LOSS_METHOD_URL) }) {
                Text(stringResource(R.string.feed_limit_source))
            }
        }
    }
}

@Composable
private fun FeedlineHeading(resource: Int, modifier: Modifier = Modifier) {
    Text(stringResource(resource), modifier.semantics { heading() }, color = MaterialTheme.colorScheme.secondary,
        style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun FeedlineField(
    value: String, label: String, enabled: Boolean, tag: String, error: Int?,
    megahertz: Boolean = false, filterDecimal: Boolean = true, onEdit: (String) -> Unit,
) {
    val (fieldModifier, frequencyTransformation) = megahertzFieldPresentation(Modifier, megahertz)
    AppTextField(value, { if (!filterDecimal || it.acceptsDecimalEdit()) onEdit(it) }, visualTransformation = frequencyTransformation, label = label, enabled = enabled, singleLine = true,
        isError = error != null, supportingText = error?.let { { Text(stringResource(it)) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = fieldModifier.fillMaxWidth().testTag(tag))
}

@Composable
internal fun CableCatalogPicker(
    label: String,
    selected: String,
    profiles: List<CableProfile>,
    enabled: Boolean,
    tag: String,
    includeManual: Boolean,
    onPick: (CableProfile?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        Box {
            OutlinedButton({ expanded = true }, Modifier.fillMaxWidth().testTag(tag), enabled = enabled) {
                Text(selected)
            }
            DropdownMenu(expanded, { expanded = false }) {
                if (includeManual) DropdownMenuItem({ Text(stringResource(R.string.feedline_manual)) }, {
                    expanded = false
                    onPick(null)
                })
                for (profile in profiles) DropdownMenuItem({ Text(profile.name) }, {
                    expanded = false
                    onPick(profile)
                })
            }
        }
    }
}

@Composable
internal fun CableProfileSource(profile: CableProfile) {
    val context = LocalContext.current
    WebLinkButton(onClick = { openSourceWithFeedback(context, profile.source) }) {
        Text(stringResource(R.string.feedline_source, profile.name))
    }
}

private fun report(
    context: Context, draft: FeedlineDraft, profile: CableProfile?, result: FeedlineLoss,
    mismatch: MismatchedFeedlineLoss?,
): String = buildString {
    appendLine(context.getString(R.string.feedline_title))
    val frequencyUnit = context.getString(draft.frequencyUnit.labelResource())
    val frequency = context.formatFrequency(requireNotNull(draft.hertz()), draft.frequencyUnit)
    appendLine(context.getString(R.string.feedline_frequency, frequencyUnit) + ": " + frequency)
    val maximum = if (draft.task == FeedlineTask.MAXIMUM_LENGTH) draft.maximumCalculation(profile) else null
    if (maximum != null) {
        appendLine(context.getString(R.string.feed_limit_method))
        appendLine(context.getString(R.string.feed_limit_allowed) + ": " + number(context, requireNotNull(draft.allowedDecibels()), 32))
        appendLine(context.getString(R.string.feed_limit_connections) + ": " + number(context, requireNotNull(draft.connectionDecibels()), 32))
        appendLine(context.getString(R.string.feed_limit_title) + ": " + maximumLengthValue(context, maximum))
    } else {
        appendLine(context.getString(R.string.feedline_length) + ": " + number(context, requireNotNull(draft.metres()), LengthUnit.METERS.displayScale))
    }
    if (mismatch != null) {
        appendLine(context.getString(R.string.feed_task_mismatch))
        appendLine(context.getString(R.string.feed_mismatch_swr) + " · " + draft.loadSwr)
        appendLine(context.getString(R.string.feed_mismatch_swr_help))
    }
    draft.watts()?.let {
        val power = if (mismatch == null) R.string.feedline_power else R.string.feed_mismatch_power
        appendLine(context.getString(power) + ": " + number(context, it, 32))
    }
    val attenuation: BigDecimal = if (profile != null) profile.attenuation.getValue(requireNotNull(draft.hertz()))
        else requireNotNull(draft.manualAttenuation())
    val unit = profile?.unit ?: draft.enteredAttenuationUnit
    appendLine(context.getString(R.string.feedline_attenuation) + ": " + number(context, attenuation, 32) + " " + context.getString(unit.label()))
    if (profile != null) {
        appendLine(profile.name)
        profile.conditions?.let { appendLine(context.getString(it)) }
        appendLine(context.getString(R.string.feedline_verified, profile.verified))
        appendLine(profile.source)
    } else {
        appendLine(context.getString(R.string.feedline_manual))
    }
    appendLine()
    rows(context, result, maximum, mismatch).forEach { (label, value) -> appendLine(context.getString(label) + ": " + value) }
    append(context.getString(when {
        mismatch != null -> R.string.feed_mismatch_model
        maximum != null -> R.string.feed_limit_limits
        else -> R.string.feedline_limits
    }))
}

private fun maximumLengthValue(context: Context, maximum: FeedlineMaximumCalculation?): String = when (val limit = maximum?.limit) {
    is FeedlineLengthLimit.Finite -> context.getString(R.string.feed_limit_no_more, feedlineLengthText(context, limit.metres))
    FeedlineLengthLimit.Unbounded -> context.getString(R.string.feed_limit_unbounded)
    FeedlineLengthLimit.Exceeded -> context.getString(R.string.feed_limit_exceeded)
    null -> context.getString(R.string.feedline_pending)
}
