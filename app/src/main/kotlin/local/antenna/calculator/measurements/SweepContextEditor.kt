package local.antenna.calculator.measurements

import android.content.res.Resources
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.core.input.FieldState
import local.antenna.calculator.core.input.PositiveDecimalParser
import local.antenna.calculator.core.journal.JournalLimits
import local.antenna.calculator.core.journal.SweepContext
import local.antenna.calculator.core.journal.SweepFeedline
import local.antenna.calculator.state.boundedNumericText
import local.antenna.calculator.ui.AppAlertDialog
import local.antenna.calculator.ui.AppTextField
import java.text.NumberFormat

internal fun SweepFeedline.label() = when (this) {
    SweepFeedline.UNKNOWN -> R.string.sweep_plane_unknown
    SweepFeedline.DIRECT -> R.string.sweep_context_direct
    SweepFeedline.CABLE -> R.string.sweep_context_cable
}

@Composable
internal fun SweepContextSummary(context: SweepContext) {
    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale) {
        NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 8; isGroupingUsed = false }
    }
    Text(context.report(LocalResources.current) { format.format(it) }, style = MaterialTheme.typography.bodySmall)
}

internal fun SweepContext.report(resources: Resources, number: (Double) -> String): String {
    val feedlineLabel = buildList {
        add(resources.getString(feedline.label()))
        if (cable.isNotEmpty()) add(cable)
        lengthMeters?.let { add(number(it) + " " + resources.getString(R.string.m)) }
        velocityFactor?.let { add("VF " + number(it)) }
    }.joinToString(" · ")
    val summary = resources.getString(R.string.sweep_context_summary, feedlineLabel,
        installation.ifEmpty { resources.getString(R.string.sweep_plane_unknown) })
    return if (note.isEmpty()) summary else summary + "\n" + note
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SweepContextEditor(trace: MeasurementTrace, onDismiss: () -> Unit, onSave: (SweepPlane, SweepContext) -> Unit) {
    val initial = trace.context
    var plane by rememberSaveable { mutableStateOf(trace.plane) }
    var feedline by rememberSaveable { mutableStateOf(initial.feedline) }
    var cable by rememberSaveable { mutableStateOf(initial.cable) }
    var length by rememberSaveable { mutableStateOf(initial.lengthMeters?.toBigDecimal()?.toPlainString().orEmpty()) }
    var velocity by rememberSaveable { mutableStateOf(initial.velocityFactor?.toBigDecimal()?.toPlainString().orEmpty()) }
    var installation by rememberSaveable { mutableStateOf(initial.installation) }
    var note by rememberSaveable { mutableStateOf(initial.note) }
    val hasCable = feedline == SweepFeedline.CABLE
    val meters = contextValue(length, SweepContext.MAX_LENGTH_METERS)
    val vf = contextValue(velocity, 1.0)
    val invalidLength = hasCable && length.isNotBlank() && meters == null
    val invalidVelocity = hasCable && velocity.isNotBlank() && vf == null
    AppAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.sweep_context_title)) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.sweep_plane))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SweepPlane.entries.forEach { option ->
                        FilterChip(selected = option == plane, onClick = { plane = option },
                            label = { Text(stringResource(option.label())) })
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SweepFeedline.entries.forEach { type ->
                        FilterChip(selected = type == feedline, onClick = { feedline = type },
                            label = { Text(stringResource(type.label())) })
                    }
                }
                if (hasCable) {
                    AppTextField(cable, { cable = boundedContextText(it) }, label = stringResource(R.string.sweep_context_cable_model),
                        modifier = Modifier.fillMaxWidth())
                    AppTextField(length, { length = it.boundedNumericText() }, label = stringResource(R.string.sweep_context_length),
                        modifier = Modifier.fillMaxWidth(), isError = invalidLength,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    AppTextField(velocity, { velocity = it.boundedNumericText() }, label = "VF",
                        modifier = Modifier.fillMaxWidth(), isError = invalidVelocity,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    if (invalidLength || invalidVelocity) Text(stringResource(R.string.sweep_context_invalid))
                }
                AppTextField(installation, { installation = boundedContextText(it) },
                    label = stringResource(R.string.sweep_context_installation), modifier = Modifier.fillMaxWidth(), singleLine = false)
                AppTextField(note, { note = boundedContextText(it) },
                    label = stringResource(R.string.sweep_context_note), modifier = Modifier.fillMaxWidth(), singleLine = false)
            }
        },
        confirmButton = {
            TextButton(enabled = !invalidLength && !invalidVelocity, onClick = {
                onSave(plane, SweepContext(feedline, if (hasCable) cable.trim() else "",
                    meters.takeIf { hasCable }, vf.takeIf { hasCable }, installation.trim(), note.trim()))
            }) { Text(stringResource(R.string.sweep_context_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.sweep_cancel)) } },
    )
}

private fun boundedContextText(text: String): String =
    text.take(JournalLimits.NOTE).dropLastWhile(Char::isHighSurrogate)

private fun contextValue(raw: String, maximum: Double): Double? =
    (PositiveDecimalParser.parse(raw) as? FieldState.Valid)?.value?.toDouble()
        ?.takeIf { it > 0.0 && it <= maximum }
