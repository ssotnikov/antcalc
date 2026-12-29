package local.antenna.calculator.ui

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import local.antenna.calculator.R
import local.antenna.calculator.core.layout.GroundPlaneResult
import local.antenna.calculator.nec.*
import local.antenna.calculator.state.CalculatorUiState
import local.antenna.calculator.state.GroundPlaneMode

@Composable
internal fun rememberVerticalCheck(key: String): VerticalCheckViewModel {
    val owner = LocalActivity.current as? ViewModelStoreOwner
        ?: LocalActivityResultRegistryOwner.current as ViewModelStoreOwner
    return remember(owner, key) {
        ViewModelProvider(owner, viewModelFactory {
            initializer { VerticalCheckViewModel(createSavedStateHandle()) }
        })[key, VerticalCheckViewModel::class.java]
    }
}

@Composable
internal fun VerticalCheckScreen(
    state: CalculatorUiState,
    groundPlane: Boolean,
    check: VerticalCheckViewModel,
    back: () -> Unit,
) {
    val gp = state.draft.groundPlane
    val model = if (groundPlane) remember(gp) { gp.verticalModel() }
        else state.sizing.result?.let { VerticalModel.whip(it) }
    val focus = LocalFocusManager.current
    if (model == null) {
        LaunchedEffect(check) { check.cancel() }
        Column(Modifier.fillMaxWidth().verticalScroll(rememberPageScrollState()).padding(16.dp)) {
            HelpText(R.string.vnec_bad_model)
            OutlinedButton(back) { Text(stringResource(R.string.vnec_source)) }
        }
        return
    }

    LaunchedEffect(model) { check.bind(model) }
    if (check.bound != model) return
    val result = check.result
    val progress = check.progress
    val failure = check.failure
    fun show(tab: VerticalTab) {
        focus.clearFocus()
        check.show(tab)
    }
    fun run() {
        focus.clearFocus()
        check.runCheck()
    }
    val tabs = rememberSaveableStateHolder()
    val scroll = key(check.tab, progress != null, failure) { rememberPageScrollState() }
    Column(
        Modifier.widthIn(max = 680.dp).fillMaxWidth().testTag("vnec-screen").verticalScroll(scroll)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        VerticalModelHeader(model, check.fields.diameter)
        VerticalTabs(check.tab, result != null, ::show)
        when {
            progress != null -> VerticalCard {
                Text(stringResource(R.string.vnec_working), style = MaterialTheme.typography.titleMedium)
                val total = 2 * checkNotNull(check.validation.request).frequenciesHz.size
                Text(stringResource(R.string.vnec_progress, progress, total))
                LinearProgressIndicator(progress = { progress.toFloat() / total }, modifier = Modifier.fillMaxWidth())
                OutlinedButton(check::cancel, Modifier.fillMaxWidth().testTag("vnec-cancel")) {
                    Text(stringResource(R.string.vnec_cancel))
                }
            }
            failure != null -> VerticalCard {
                Text(stringResource(R.string.vnec_failed), color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleMedium)
                Text(stringResource(if (failure == VerticalFailure.LIBRARY) R.string.vnec_no_library
                    else R.string.vnec_no_result), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                Button(::run, Modifier.fillMaxWidth()) { Text(stringResource(R.string.vnec_retry)) }
                OutlinedButton({ show(VerticalTab.PARAMETERS) }, Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.vnec_review))
                }
                TextButton(back) { Text(stringResource(R.string.vnec_source)) }
            }
            result == null || check.tab == VerticalTab.PARAMETERS -> VerticalInputs(
                check, model, groundPlane && gp.mode == GroundPlaneMode.MANUAL,
                groundPlane && (gp.result() as? GroundPlaneResult.Layout)?.endHeightMeters == 0.0, ::run, back,
            )
            else -> tabs.SaveableStateProvider("vertical-results") {
                VerticalNecResults(result, check.tab == VerticalTab.PATTERN, check.selectedIndex, check::select) {
                    show(VerticalTab.PARAMETERS)
                }
            }
        }
    }
}

@Composable
private fun VerticalTabs(active: VerticalTab, ready: Boolean, change: (VerticalTab) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val labels = listOf(R.string.vnec_inputs, R.string.vnec_sweep, R.string.vnec_pattern)
    Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainer) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(3.dp)) {
            @Composable fun Choice(item: VerticalTab, modifier: Modifier) {
                val enabled = ready || item == VerticalTab.PARAMETERS
                Surface(selected = item == active, onClick = { change(item) }, enabled = enabled,
                    modifier = modifier.testTag("vnec-tab-${item.ordinal}").semantics { role = Role.Tab },
                    color = if (item == active) colors.secondaryContainer else colors.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Box(Modifier.heightIn(min = 48.dp).padding(4.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(labels[item.ordinal]), style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center, color = when {
                                !enabled -> colors.onSurfaceVariant.copy(alpha = .65f)
                                item == active -> colors.onSecondaryContainer
                                else -> colors.onSurface
                            })
                    }
                }
            }
            if (maxWidth < 288.dp * LocalDensity.current.fontScale) {
                Column(Modifier.selectableGroup()) {
                    VerticalTab.entries.forEach { Choice(it, Modifier.fillMaxWidth()) }
                }
            } else {
                Row(Modifier.fillMaxWidth().selectableGroup()) {
                    VerticalTab.entries.forEach { Choice(it, Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
internal fun VerticalCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun VerticalInputs(
    check: VerticalCheckViewModel,
    model: VerticalModel,
    estimatedCenter: Boolean,
    touching: Boolean,
    run: () -> Unit,
    back: () -> Unit,
) {
    val input = check.fields
    val issue = check.validation.issue
    val request = check.validation.request
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    VerticalCard {
        Text(stringResource(R.string.vnec_setup), style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() })
        if (model.groundPlane) HelpText(R.string.vnec_common_diameter)
        VerticalField(input.diameter, R.string.vnec_diameter, "vnec-diameter", Modifier.fillMaxWidth(),
            if (issue == VerticalIssue.DIAMETER) R.string.vnec_bad_diam else null) {
            check.edit(input.copy(diameter = it))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (diameter in listOf("4", "8")) {
                FilterChip(
                    selected = input.diameter.replace(',', '.').toDoubleOrNull() == diameter.toDouble(),
                    onClick = { focus.clearFocus(); check.edit(input.copy(diameter = diameter)) },
                    label = { Text(stringResource(R.string.vnec_diam, diameter)) },
                )
            }
        }
        if (estimatedCenter) {
            HelpTextLine(stringResource(R.string.vnec_manual, matchingNumber(context, model.centerHz / 1e6, 6)))
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            @Composable fun field(from: Boolean, modifier: Modifier) {
                val error = when {
                    from && issue == VerticalIssue.FROM || !from && issue == VerticalIssue.TO -> R.string.vnec_bad_freq
                    !from && issue == VerticalIssue.RANGE -> R.string.vnec_bad_range
                    else -> null
                }
                VerticalField(if (from) input.from else input.to,
                    if (from) R.string.vnec_from else R.string.vnec_to,
                    if (from) "vnec-from" else "vnec-to", modifier, error) {
                    check.edit(if (from) input.copy(from = it) else input.copy(to = it))
                }
            }
            if (maxWidth < 276.dp * LocalDensity.current.fontScale) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    field(true, Modifier.fillMaxWidth())
                    field(false, Modifier.fillMaxWidth())
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    field(true, Modifier.weight(1f))
                    field(false, Modifier.weight(1f))
                }
            }
        }
        if (request != null) {
            val steps = request.frequenciesHz.zipWithNext { a, b -> b - a }
            val text = listOf(steps.min(), steps.max()).distinct()
                .joinToString("–") { matchingNumber(context, it / 1000.0, 3) }
            HelpTextLine(stringResource(R.string.vnec_step, text))
        }
        val error = when (issue) {
            VerticalIssue.MODEL -> R.string.vnec_bad_model
            VerticalIssue.OVERLAP -> R.string.vnec_bad_overlap
            VerticalIssue.SEGMENTATION -> R.string.vnec_bad_mesh
            VerticalIssue.REFINEMENT -> R.string.vnec_bad_fine
            else -> null
        }
        if (error != null) Text(stringResource(error),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = MaterialTheme.colorScheme.error)
        if (touching) Text(stringResource(R.string.vnec_contact), color = MaterialTheme.colorScheme.tertiary)
        HelpText(if (model.groundPlane) R.string.vnec_height else R.string.vnec_ideal_limits)
        HelpTextLine(stringResource(R.string.vnec_conditions, OpenNec.VERSION))
        Button(onClick = run, enabled = request != null, modifier = Modifier.fillMaxWidth().testTag("vnec-run")) {
            Text(stringResource(R.string.vnec_start), textAlign = TextAlign.Center)
        }
        if (error != null) TextButton(back) { Text(stringResource(R.string.vnec_source)) }
    }
}

@Composable
private fun HelpTextLine(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun VerticalField(
    text: String, label: Int, tag: String, modifier: Modifier, issue: Int?, update: (String) -> Unit,
) {
    val message = issue?.let { stringResource(it) }
    AppTextField(
        value = text, onValueChange = { if (it.acceptsDecimalEdit()) update(it) },
        modifier = modifier.testTag(tag).semantics { if (message != null) error(message) },
        label = stringResource(label), isError = issue != null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true,
        supportingText = message?.let { { Text(it) } },
    )
}
