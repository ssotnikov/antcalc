package local.antenna.calculator.measurements

import kotlinx.coroutines.launch
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Resources
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import local.antenna.calculator.ui.AppTextField
import local.antenna.calculator.ui.SelectableText
import local.antenna.calculator.R
import local.antenna.calculator.ui.PanelButton
import local.antenna.calculator.ui.rememberPageLazyListState
import local.antenna.calculator.ui.trapNumber
import local.antenna.calculator.state.boundedNumericText
import local.antenna.calculator.core.TrapDipole.Band
import local.antenna.calculator.core.input.FieldState
import local.antenna.calculator.core.input.PositiveDecimalParser
import local.antenna.calculator.core.measurements.*
import local.antenna.calculator.ui.acceptsDecimalEdit
import local.antenna.calculator.ui.FormulaPlate
import local.antenna.calculator.ui.cardListBounce

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SwrBandwidthScreen(
    model: MeasurementViewModel,
    onOpenMeasurements: () -> Unit,
    entrySlot: Int? = null,
    onEntryApplied: () -> Unit = {},
    initialBand: Band? = null,
    onMessage: (String) -> Unit,
) {
    val state by model.state.collectAsState()
    val context = LocalContext.current
    val resources = LocalResources.current
    val locale = LocalConfiguration.current.locales[0]
    val formatter = remember(locale, resources) {
        BandwidthPresentation(resources, MeasurementNumberFormat(locale), DecimalFormatSymbols.getInstance(locale).decimalSeparator)
    }
    val preferences = remember(context) { context.getSharedPreferences("measured-swr-bandwidth", Context.MODE_PRIVATE) }
    var rawThreshold by rememberSaveable { mutableStateOf(readBandwidthThreshold(preferences.all) ?: "2") }
    var selectedSlot by rememberSaveable { mutableIntStateOf(0) }
    var cursor by rememberSaveable { mutableDoubleStateOf(Double.NaN) }
    var showFormula by rememberSaveable { mutableStateOf(false) }
    val entries = if (state.showTraces && !state.busy) state.traces.mapIndexedNotNull { slot, trace ->
        trace?.let { slot to it }
    } else emptyList()
    LaunchedEffect(entrySlot) {
        if (entrySlot != null) {
            selectedSlot = entrySlot
            cursor = Double.NaN
            onEntryApplied()
        }
    }
    val active = entries.firstOrNull { it.first == (entrySlot ?: selectedSlot) } ?: entries.firstOrNull()
    val trace = active?.second
    val threshold = parseBandwidthThreshold(rawThreshold)
    var lower by rememberSaveable(initialBand) { mutableStateOf(initialBand?.lowerMhz?.toString().orEmpty()) }
    var upper by rememberSaveable(initialBand) { mutableStateOf(initialBand?.upperMhz?.toString().orEmpty()) }
    val low = trapNumber(lower, 1.0..50.0)
    val high = trapNumber(upper, 1.0..50.0)
    val window = if (initialBand != null && low != null && high != null && low < high) low * 1e6..high * 1e6 else null
    val invalidWindow = initialBand != null && window == null
    val result = remember(trace?.sweep, threshold, window, invalidWindow) {
        if (threshold == null || invalidWindow) null
        else if (window == null) trace?.sweep?.swrBandwidth(threshold.toDouble())
        else trace?.sweep?.swrBandwidth(threshold.toDouble(), window)
    }
    val plotTrace = remember(trace, window) {
        if (trace == null || window == null) trace
        else trace.copy(sweep = trace.sweep.copy(points = trace.sweep.points.filter { it.hertz in window }))
    }
    val copied = stringResource(R.string.copied)
    val failed = stringResource(R.string.bandwidth_copy_failed)
    val title = stringResource(R.string.bandwidth_title)

    var requestedLow by rememberSaveable { mutableStateOf("") }
    var requestedHigh by rememberSaveable { mutableStateOf("") }
    var zoomBand by remember(trace, threshold, window) { mutableIntStateOf(-1) }
    fun setThreshold(value: Double) {
        rawThreshold = BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
        storeBandwidthThreshold(preferences, BigDecimal.valueOf(value))
    }
    val bandScope = rememberCoroutineScope()
    val listState = rememberPageLazyListState()
    LazyColumn(
        Modifier.widthIn(max = 680.dp).fillMaxSize().cardListBounce(listState.isScrollInProgress).testTag("bandwidth-screen"),
        state = listState,
        overscrollEffect = null,
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            BandwidthHeading(R.string.bandwidth_source)
            if (entries.size > 1) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                entries.forEach { (slot, _) ->
                    FilterChip(selected = slot == active?.first, onClick = {
                        selectedSlot = slot
                        cursor = Double.NaN
                    }, modifier = Modifier.testTag("bandwidth-trace-$slot"),
                        label = { Text(stringResource(traceLabel(slot))) })
                }
            }
            if (trace != null) {
                Text(trace.name, style = MaterialTheme.typography.titleMedium)
                Text(formatter.traceDetails(trace))
            } else if (!state.busy) {
                Text(stringResource(if (state.error == null) R.string.bandwidth_no_trace else R.string.bandwidth_unreadable))
            }
            if (trace == null) {
                Button(onOpenMeasurements, enabled = !state.busy, modifier = Modifier.testTag("bandwidth-open-measurements")) {
                    Text(stringResource(R.string.bandwidth_open_measurements))
                }
            } else {
                TextButton(onOpenMeasurements, modifier = Modifier.testTag("bandwidth-open-measurements")) {
                    Text(stringResource(R.string.bandwidth_open_measurements))
                }
            }
            if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        if (trace != null) item {
            AppTextField(
                value = rawThreshold,
                onValueChange = { value ->
                    if (value.acceptsDecimalEdit()) {
                        rawThreshold = value
                        parseBandwidthThreshold(value)?.let { storeBandwidthThreshold(preferences, it) }
                    }
                },
                label = stringResource(R.string.bandwidth_threshold),
                supportingText = { Text(stringResource(R.string.bandwidth_threshold_range)) },
                isError = threshold == null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().testTag("bandwidth-threshold"),
            )
            val presets = listOf(1.5, 2.0, 2.5, 3.0)
            local.antenna.calculator.ui.ToolTabs(presets.map { String.format(locale, "%.1f", it) },
                presets.indexOfFirst { it == threshold?.toDouble() }) { setThreshold(presets[it]) }
        }
        if (initialBand != null) item {
            BandwidthHeading(R.string.trap_window)
            AppTextField(lower, { if (it.acceptsDecimalEdit()) lower = it.boundedNumericText() },
                label = stringResource(R.string.trap_lower), modifier = Modifier.fillMaxWidth().testTag("trap-window-lower"),
                isError = invalidWindow, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            AppTextField(upper, { if (it.acceptsDecimalEdit()) upper = it.boundedNumericText() },
                label = stringResource(R.string.trap_upper), modifier = Modifier.fillMaxWidth().testTag("trap-window-upper"),
                isError = invalidWindow, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            if (invalidWindow) Text(stringResource(R.string.trap_window_invalid), color = MaterialTheme.colorScheme.error)
            else if (trace != null && threshold != null && result == null) {
                Text(stringResource(R.string.trap_window_none), Modifier.testTag("trap-window-empty"))
            }
        }
        if (active != null && trace != null && plotTrace != null && result != null && threshold != null) {
            item {
                val soleBand = result.bands.singleOrNull()
                if (soleBand != null) {
                    val lines = formatter.bandLines(soleBand)
                    OutlinedCard(Modifier.fillMaxWidth().testTag("bandwidth-summary")) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(lines[2], style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary)
                            SelectableText(lines[0])
                            SelectableText(lines[1])
                        }
                    }
                } else if (result.bands.size > 1) {
                    Text(stringResource(R.string.bandwidth_found_bands, result.bands.size),
                        style = MaterialTheme.typography.titleMedium)
                }
                if (result.bands.isEmpty()) {
                    Text(stringResource(R.string.bandwidth_no_bands), Modifier.testTag("bandwidth-empty"))
                }
            }
            item {
                val points = plotTrace.sweep.points
                val requested = cursor.takeIf { it.isFinite() } ?: result.minimum?.hertz ?: points.first().hertz
                val index = plotTrace.sweep.nearestIndex(requested.coerceIn(points.first().hertz, points.last().hertz)) ?: 0
                val selected = points[index]
                val frequency = selected.hertz
                BandwidthHeading(R.string.bandwidth_chart)
                val zoom = result.bands.getOrNull(zoomBand)
                val chartWindow = zoom?.let {
                    val margin = maxOf(1.0, it.widthHertz * .12)
                    maxOf(points.first().hertz, it.lower.hertz - margin)..minOf(points.last().hertz, it.upper.hertz + margin)
                } ?: window
                if (zoom != null) TextButton({ zoomBand = -1 }) { Text(stringResource(R.string.lab_whole)) }
                local.antenna.calculator.ui.ToolPanel { large ->
                    MeasurementChart(listOf(active.first to plotTrace), SweepMetric.SWR, frequency, active.first,
                        bandwidth = result, frequencyWindow = chartWindow, large = large, onThreshold = ::setThreshold) {
                        cursor = it.coerceIn(points.first().hertz, points.last().hertz)
                    }
                    Text(stringResource(R.string.lab_drag), style = MaterialTheme.typography.bodySmall)
                    if (large) Text(formatter.selectedPoint(selected.hertz, selected.swr, stringResource(R.string.bandwidth_threshold_report, rawThreshold)))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    val bandColor = MaterialTheme.colorScheme.primary
                    Box(Modifier.padding(top = 3.dp).size(width = 18.dp, height = 12.dp)
                        .background(bandColor.copy(alpha = BandwidthFillAlpha)).border(1.dp, bandColor))
                    Text(stringResource(R.string.bandwidth_chart_hint), style = MaterialTheme.typography.bodySmall)
                }
                val bandIndex = result.bands.indexOfFirst { frequency in it.lower.hertz..it.upper.hertz }
                val swr = selected.swr
                val status = when {
                    swr == null -> stringResource(R.string.bandwidth_cursor_no_data)
                    bandIndex >= 0 -> stringResource(R.string.bandwidth_cursor_in_band, bandIndex + 1)
                    else -> stringResource(R.string.bandwidth_cursor_above)
                }
                SelectableText(formatter.selectedPoint(selected.hertz, swr, status), Modifier.testTag("bandwidth-selected-point"))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { zoomBand = -1; cursor = points[index - 1].hertz }, enabled = index > 0,
                        modifier = Modifier.testTag("bandwidth-previous")) {
                        Text(stringResource(R.string.sweep_previous_frequency))
                    }
                    OutlinedButton(onClick = { zoomBand = -1; cursor = points[index + 1].hertz }, enabled = index < points.lastIndex,
                        modifier = Modifier.testTag("bandwidth-next")) {
                        Text(stringResource(R.string.sweep_next_frequency))
                    }
                }
            }
            item {
                BandwidthHeading(R.string.bandwidth_intervals)
                result.minimum?.let { SelectableText(formatter.minimum(R.string.bandwidth_sweep_minimum, it)) }
                if (result.excludedPoints > 0) Text(stringResource(R.string.bandwidth_excluded, result.excludedPoints))
            }
            item {
                val sweep = plotTrace.sweep.points
                Text(stringResource(R.string.lab_needed), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTextField(value = requestedLow, onValueChange = { if (it.acceptsDecimalEdit()) requestedLow = it },
                        label = stringResource(R.string.lab_from), modifier = Modifier.weight(1f), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    AppTextField(value = requestedHigh, onValueChange = { if (it.acceptsDecimalEdit()) requestedHigh = it },
                        label = stringResource(R.string.lab_to), modifier = Modifier.weight(1f), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
                val start = requestedLow.replace(',', '.').toDoubleOrNull()?.times(1e6)
                val end = requestedHigh.replace(',', '.').toDoubleOrNull()?.times(1e6)
                if (start != null && end != null) {
                    val covering = result.bands.find { it.lower.hertz <= start && it.upper.hertz >= end }
                    val message = when {
                        start <= 0 || end <= start -> stringResource(R.string.trap_window_invalid)
                        start < sweep.first().hertz || end > sweep.last().hertz ||
                            sweep.indices.any { i -> sweep[i].swr == null &&
                                sweep[maxOf(0,i-1)].hertz < end && sweep[minOf(sweep.lastIndex,i+1)].hertz > start } ->
                            stringResource(R.string.lab_missing)
                        covering != null -> stringResource(R.string.lab_inside) + " · " +
                            String.format(locale, "%.4f / %.4f", (start - covering.lower.hertz)/1e6, (covering.upper.hertz - end)/1e6)
                        result.bands.any { it.upper.hertz >= start && it.lower.hertz <= end } -> stringResource(R.string.lab_partial)
                        else -> stringResource(R.string.lab_outside)
                    }
                    Text(message, color = MaterialTheme.colorScheme.primary)
                }
            }
            itemsIndexed(result.bands) { index, band ->
                OutlinedCard(Modifier.fillMaxWidth().testTag("bandwidth-interval-$index")) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.bandwidth_interval, index + 1), style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.secondary)
                        val complete = listOf(band.lower, band.upper).all { it.kind.name in setOf("MEASURED", "ESTIMATED") }
                        if (complete && band.widthHertz > 0) Text(stringResource(R.string.lab_relative) +
                            String.format(locale, " · %.3f%%", 200 * band.widthHertz / (band.upper.hertz + band.lower.hertz)))
                        TextButton({
                            zoomBand = index
                            cursor = band.minimum.hertz
                            val chartIndex = if (initialBand == null) 3 else 4
                            bandScope.launch { listState.scrollToItem(chartIndex) }
                        }) { Text(stringResource(R.string.lab_zoom)) }
                        val lines = formatter.bandLines(band)
                        Text(lines[2], style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        listOf(lines[0], lines[1], lines[3]).forEach { SelectableText(it) }
                    }
                }
            }
            item {
                BandwidthHeading(R.string.bandwidth_reactance)
                Text(stringResource(R.string.bandwidth_reactance_hint), style = MaterialTheme.typography.bodySmall)
                if (result.reactanceZeros.isEmpty()) Text(stringResource(R.string.bandwidth_no_reactance))
            }
            itemsIndexed(result.reactanceZeros) { _, zero -> SelectableText(formatter.reactance(zero)) }
            item {
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return@OutlinedButton
                        val report = formatter.report(trace, threshold, result)
                        try {
                            clipboard.setPrimaryClip(ClipData.newPlainText(title, report))
                            onMessage(copied)
                        } catch (_: RuntimeException) {
                            onMessage(failed)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("bandwidth-copy"),
                ) { Text(stringResource(R.string.bandwidth_copy)) }
            }
        }
        item {
            val method = stringResource(R.string.bandwidth_method)
            val symbol = "|S11|"
            SelectableText(method.replace(symbol, symbol.toList().joinToString("\u2060")), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.bandwidth_scope), style = MaterialTheme.typography.bodySmall)
            PanelButton(showFormula, onClick = { showFormula = !showFormula }) {
                Text(stringResource(R.string.calculation_formulas_label))
            }
            if (showFormula) FormulaPlate(
                R.string.sweep_swr, R.drawable.formula_swr, R.string.matching_formula_swr_alt, "bandwidth-formula",
            )
        }
    }
}

@Composable
private fun BandwidthHeading(title: Int) {
    Text(stringResource(title), Modifier.semantics { heading() }, color = MaterialTheme.colorScheme.secondary,
        style = MaterialTheme.typography.titleLarge)
}

internal class BandwidthPresentation(
    private val resources: Resources,
    private val format: MeasurementNumberFormat,
    private val decimalSeparator: Char,
) {
    private fun text(id: Int, vararg args: Any): String = resources.getString(id, *args)
    private fun frequency(hertz: Double) = text(R.string.sweep_mhz, format.megahertz(hertz))

    fun traceDetails(trace: MeasurementTrace) = text(R.string.bandwidth_trace_details,
        format.measurement(trace.sweep.referenceOhms), text(trace.plane.label()),
        frequency(trace.sweep.points.first().hertz), frequency(trace.sweep.points.last().hertz), trace.sweep.points.size)

    fun minimum(label: Int, minimum: SwrMinimum) = text(label, format.measurement(minimum.swr), frequency(minimum.hertz))

    fun selectedPoint(hertz: Double, swr: Double?, status: String) =
        text(R.string.bandwidth_cursor_readout, frequency(hertz), format.measurement(swr), status)

    private fun bandFrequency(hertz: Double) = text(R.string.sweep_mhz, format.bandMegahertz(hertz))

    private fun edge(label: Int, edge: BandEdge) = text(label, bandFrequency(edge.hertz), text(when (edge.kind) {
        BandEdgeKind.MEASURED -> R.string.bandwidth_edge_measured
        BandEdgeKind.ESTIMATED -> R.string.bandwidth_edge_estimated
        BandEdgeKind.SWEEP_LIMIT -> R.string.bandwidth_edge_sweep
        BandEdgeKind.INVALID_NEIGHBOR -> R.string.bandwidth_edge_gap
        BandEdgeKind.WINDOW_LIMIT -> R.string.trap_window_edge
    }))

    fun bandLines(band: SwrBand): List<String> {
        val widthLabel = when {
            band.widthHertz == 0.0 -> R.string.bandwidth_single_point
            listOf(band.lower, band.upper).any { it.kind in setOf(BandEdgeKind.SWEEP_LIMIT, BandEdgeKind.INVALID_NEIGHBOR, BandEdgeKind.WINDOW_LIMIT) } ->
                R.string.bandwidth_partial_width
            listOf(band.lower, band.upper).any { it.kind == BandEdgeKind.ESTIMATED } -> R.string.bandwidth_estimated_width
            else -> R.string.bandwidth_width
        }
        return listOf(edge(R.string.bandwidth_lower, band.lower), edge(R.string.bandwidth_upper, band.upper),
            text(widthLabel, bandFrequency(band.widthHertz)), minimum(R.string.bandwidth_band_minimum, band.minimum))
    }

    fun reactance(zero: ReactanceZero) = when {
        zero.estimated -> text(R.string.bandwidth_zero_estimated, frequency(zero.firstHertz))
        zero.firstHertz == zero.lastHertz -> text(R.string.bandwidth_zero_measured, frequency(zero.firstHertz))
        else -> text(R.string.bandwidth_zero_range, frequency(zero.firstHertz), frequency(zero.lastHertz))
    }

    fun report(trace: MeasurementTrace, threshold: BigDecimal, result: SwrBandwidth) = buildString {
        appendLine(text(R.string.bandwidth_title))
        appendLine(trace.name)
        appendLine(traceDetails(trace))
        appendLine(trace.context.report(resources) { format.measurement(it) })
        appendLine(text(R.string.bandwidth_threshold_report, threshold.toPlainString().replace('.', decimalSeparator)))
        appendLine()
        result.minimum?.let { appendLine(minimum(R.string.bandwidth_sweep_minimum, it)) }
        if (result.bands.isEmpty()) appendLine(text(R.string.bandwidth_no_bands))
        result.bands.forEachIndexed { index, band ->
            appendLine(text(R.string.bandwidth_interval, index + 1))
            bandLines(band).forEach { appendLine(it) }
        }
        if (result.excludedPoints > 0) appendLine(text(R.string.bandwidth_excluded, result.excludedPoints))
        appendLine()
        appendLine(text(R.string.bandwidth_reactance))
        if (result.reactanceZeros.isEmpty()) appendLine(text(R.string.bandwidth_no_reactance))
        result.reactanceZeros.forEach { appendLine(reactance(it)) }
        appendLine(text(R.string.bandwidth_reactance_hint))
        appendLine(text(R.string.bandwidth_method))
        append(text(R.string.bandwidth_scope))
    }
}

internal fun parseBandwidthThreshold(raw: String): BigDecimal? {
    if (raw.length > PositiveDecimalParser.MAX_CHARACTERS) return null
    val value = (PositiveDecimalParser.parse(raw) as? FieldState.Valid)?.value ?: return null
    return value.takeIf { it >= BigDecimal.ONE && it <= BigDecimal.valueOf(1000) }
}

private fun readBandwidthThreshold(values: Map<String, *>): String? {
    if (values["schema"] != 1) return null
    val raw = values["threshold"] as? String ?: return null
    return parseBandwidthThreshold(raw)?.toPlainString()
}

private fun storeBandwidthThreshold(preferences: SharedPreferences, value: BigDecimal) {
    val existing = preferences.all
    if (existing.isEmpty() || readBandwidthThreshold(existing) != null) {
        preferences.edit {
            putInt("schema", 1)
            putString("threshold", value.toPlainString())
        }
    }
}
