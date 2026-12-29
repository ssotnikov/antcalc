package local.antenna.calculator.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.*
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.onSizeChanged
import kotlinx.coroutines.launch
import local.antenna.calculator.measurements.MeasurementTrace
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.core.trimming.AntennaType
import local.antenna.calculator.state.FieldKey
import local.antenna.calculator.state.Section
import local.antenna.calculator.state.validValue
import local.antenna.calculator.state.CalculatorEvent
import local.antenna.calculator.state.CalculatorUiState

@Composable
internal fun CalculationScreen(
    state: CalculatorUiState,
    onEvent: (CalculatorEvent) -> Unit,
    currentState: () -> CalculatorUiState,
    onLeaveInput: () -> Unit,
    onSaveToProject: (() -> Unit)? = null,
    traces: List<MeasurementTrace> = emptyList(),
    openMeasurements: () -> Unit = {},
    updateNotice: local.antenna.calculator.update.UpdateNotice? = null,
    openWhipCheck: () -> Unit,
    onCopied: () -> Unit,
) {
    val context = LocalContext.current
    val resources = androidx.compose.ui.platform.LocalResources.current
    val configuration = LocalConfiguration.current
    val appName = stringResource(R.string.app_name)
    val settings = state.draft.settings
    val sizing = settings.section == Section.SIZING
    var dipole by rememberSaveable { mutableStateOf(true) }
    var useEstimate by rememberSaveable(settings.antennaType, sizing) { mutableStateOf(false) }
    val estimated = !sizing && useEstimate
    val displayed = if (estimated) state.estimatedPreview() else state
    val presentation = remember(displayed, configuration, context) { presentResults(context, displayed) }
    fun copyResult() {
        onLeaveInput()
        // Re-check the live state even if a click arrives before the next rendered frame.
        val live = currentState()
        val report = presentResults(context, if (estimated) live.estimatedPreview() else live).copyText ?: return
        val text = if (estimated) resources.getString(R.string.mc_estimate_note) + "\n" + report else report
        (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
            .setPrimaryClip(ClipData.newPlainText(appName, text))
        onCopied()
    }
    val scroll = rememberPageScrollState()
    val scope = rememberCoroutineScope()
    var offset by remember { mutableIntStateOf(0) }
    var viewport by remember { mutableIntStateOf(0) }
    var extent by remember { mutableIntStateOf(0) }
    BoxWithConstraints(Modifier.widthIn(max = 1100.dp).fillMaxSize()) {
        val wide = maxWidth >= 840.dp
        Column(Modifier.fillMaxSize().onSizeChanged { viewport = it.height }.verticalScroll(scroll)
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 78.dp).testTag("calculator-scroll"),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (sizing && updateNotice != null) {
                val atTop by remember(scroll) { derivedStateOf { scroll.value == 0 && !scroll.isScrollInProgress } }
                updateNotice.content(atTop)
            }
            StorageNotice(state, onEvent)
            val inputs: @Composable ColumnScope.() -> Unit = {
                CalculatorInputs(state, onEvent, estimated, { onLeaveInput(); useEstimate = it }, traces, openMeasurements)
            }
            val results: @Composable ColumnScope.() -> Unit = {
                if (presentation.groups.isEmpty()) {
                    if (settings.section == Section.TRIMMING) {
                        val required = listOf(
                            FieldKey.ACTUAL_LENGTH to if (settings.antennaType == AntennaType.MONOPOLE)
                                R.string.actual_length else R.string.dipole_actual_length,
                            FieldKey.MEASURED to R.string.measured_frequency,
                            FieldKey.TARGET to R.string.target_frequency,
                        )
                        HelpText(R.string.trimming_pending_fields)
                        required.filter { (key, _) ->
                            val field = if (key == FieldKey.ACTUAL_LENGTH) displayed.trimming.actualLength else displayed.draft[key]
                            field.state(key).validValue() == null
                        }
                            .forEach { (_, label) -> Text(stringResource(label), style = MaterialTheme.typography.bodyMedium) }
                    } else HelpText(R.string.result_pending)
                }
                val main = presentation.groups.firstOrNull { it.title == R.string.physical_sizes || it.title == R.string.trimming }
                if (main != null) {
                    Column(Modifier.fillMaxWidth().onGloballyPositioned {
                        extent = it.size.height
                    }) {
                        MainResult(displayed, main, onEvent, onLeaveInput, estimated, dipole, { dipole = it }) {
                            val result = checkNotNull(state.sizing.result)
                            if (dipole) {
                                DipoleNecPanel(result.dipoleTotalMeters, result.input.frequency.hertz, onLeaveInput)
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        onLeaveInput()
                                        if (currentState().sizing.result == result) openWhipCheck()
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("vnec-whip-open"),
                                ) { Text(stringResource(R.string.vnec_whip_open)) }
                            }
                        }
                    }
                }
                if (sizing && main != null) {
                    LengthCurve(state, onEvent)
                }
                if (!sizing) TuningSteps(state, onEvent, estimated) {
                    onLeaveInput()
                    scope.launch { scroll.animateScrollTo(0) }
                }
                presentation.groups.filterNot { it == main }.forEach { group ->
                    ScalingDetails(group.title) { ResultPanel(group) }
                }
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (onSaveToProject != null) {
                        Button(
                            onClick = onSaveToProject,
                            enabled = !estimated && state.editingEnabled && presentation.copyText != null,
                            modifier = Modifier.fillMaxWidth().testTag("copy-to-project"),
                        ) { Text(stringResource(R.string.project_transfer_title)) }
                    }
                    OutlinedButton(
                        onClick = ::copyResult,
                        enabled = presentation.copyText != null,
                        modifier = Modifier.fillMaxWidth().testTag("copy-result"),
                    ) { Text(stringResource(R.string.copy_result)) }
                }
            }
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), content = inputs)
                    Column(Modifier.weight(1.15f), verticalArrangement = Arrangement.spacedBy(20.dp), content = results)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), content = inputs)
                Column(Modifier.onGloballyPositioned { offset = it.positionInParent().y.toInt() },
                    verticalArrangement = Arrangement.spacedBy(14.dp), content = results)
            }
        }
        val compact by remember { derivedStateOf {
            viewport > 0 && extent > 0 && (offset > scroll.value + viewport - 64 || offset + extent < scroll.value)
        } }
        if (!wide && compact && presentation.copyText != null && presentation.groups.firstOrNull()?.warning == null) {
            val main = presentation.groups.first()
            val summary = main.rows.take(if (sizing) 2 else 1).joinToString(" · ") {
                resources.getString(it.label) + " " + it.value
            }
            FilledTonalButton(onClick = { onLeaveInput(); scope.launch { scroll.animateScrollTo(offset) } },
                modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter).fillMaxWidth().padding(6.dp)) {
                Text(summary, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ResultPanel(group: ResultGroup) {
    val colors = MaterialTheme.colorScheme
    val valueColor = if (group.title == R.string.ideal_sizes) {
        colors.tertiary
    } else colors.primary
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()) {
        SelectionContainer {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                group.warning?.let {
                    Text(stringResource(it), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
                group.rows.forEachIndexed { index, row ->
                    Column(Modifier.fillMaxWidth().testTag(row.tag).semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(row.label), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(row.value, style = if (index == 0) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
                            color = valueColor)
                    }
                    if (index != group.rows.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                group.notes.forEach {
                    Text(
                        stringResource(it),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
