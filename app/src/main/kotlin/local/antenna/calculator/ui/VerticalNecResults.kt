package local.antenna.calculator.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.nec.VerticalMesh
import local.antenna.calculator.nec.VerticalPoint
import local.antenna.calculator.nec.VerticalResonance
import local.antenna.calculator.nec.VerticalSweep
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

internal enum class VerticalMetric(val tag: String, val label: Int, val value: (VerticalPoint) -> Double) {
    SWR("vnec-swr", R.string.vnr_swr_reference, VerticalPoint::swr),
    R_OHM("vnec-r", R.string.dipnec_r, VerticalPoint::resistance),
    X_OHM("vnec-x", R.string.dipnec_x, VerticalPoint::reactance),
}

// Keep individual Hz distinguishable even in a 20 Hz sweep.
internal class VerticalNumbers(private val locale: Locale) {
    private fun decimal(min: Int, max: Int) = NumberFormat.getNumberInstance(locale).apply {
        isGroupingUsed = false
        minimumFractionDigits = min
        maximumFractionDigits = max
    }
    private val mhz = decimal(3, 6)
    private val estimate = decimal(3, 3)
    private val ohms = decimal(2, 2)
    private val swr = decimal(3, 3)
    private val tick = decimal(0, 3)
    fun frequency(hz: Long): String = mhz.format(hz / 1e6)
    fun crossing(hz: Double, precise: Boolean): String = (if (precise) mhz else estimate).format(hz / 1e6)
    fun gain(db: Double): String = ohms.format(db)
    fun axis(value: Double): String = if (abs(value) >= 1e6) String.format(locale, "%.1e", value) else tick.format(value)
    fun format(metric: VerticalMetric, point: VerticalPoint): String {
        val value = metric.value(point)
        if (!value.isFinite()) return "∞"
        val prefix = if (metric == VerticalMetric.X_OHM && value > 0) "+" else ""
        val digits = when {
            abs(value) >= 1e6 || (value != 0.0 && abs(value) < .005) -> String.format(locale, "%.2e", value)
            metric == VerticalMetric.SWR -> swr.format(value)
            else -> ohms.format(if (value == 0.0) 0.0 else value)
        }
        return prefix + digits
    }
}

@Composable
internal fun VerticalNecResults(
    result: VerticalSweep, pattern: Boolean, selectedIndex: Int, onSelect: (Int) -> Unit, onInputs: () -> Unit,
) {
    val locale = LocalContext.current.resources.configuration.locales[0]
    val numbers = remember(locale) { VerticalNumbers(locale) }
    val point = result.base[selectedIndex]
    val gp = result.request.model.groundPlane
    var metric by rememberSaveable { mutableStateOf(VerticalMetric.SWR) }
    var elevated by rememberSaveable(gp) { mutableIntStateOf(0) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val frequency = stringResource(R.string.vnr_mhz, numbers.frequency(point.frequencyHz))
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().testTag(if (pattern) "vnec-pattern" else "vnec-results"),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(color = colors.surfaceContainerLow, shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, colors.outlineVariant)) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FrequencySelector(frequency, selectedIndex, result.base.lastIndex, onSelect)
                val center = result.request.model.centerHz
                if (center !in result.base.first().frequencyHz..result.base.last().frequencyHz) {
                    Text(stringResource(if (center < result.base.first().frequencyHz)
                        R.string.vnr_below else R.string.vnr_above, numbers.frequency(center)),
                        style = MaterialTheme.typography.bodySmall, color = colors.tertiary)
                }
                if (pattern) {
                    VerticalElevation(point, gp, numbers, elevated) { elevated = it }
                } else {
                    MetricPicker(point, numbers, metric) { metric = it }
                    VerticalSweepChart(result, metric, selectedIndex, numbers, frequency, onSelect)
                    SweepSummary(result, numbers, onSelect, onInputs)
                }
            }
        }
        if (!pattern) {
            PanelButton(expanded, { expanded = !expanded }, Modifier.testTag("vnec-segments")) {
                Text(stringResource(R.string.vnr_segments))
            }
            if (expanded) MeshComparison(result, selectedIndex, numbers)
        }
    }
}

@Composable
private fun FrequencySelector(frequency: String, index: Int, last: Int, select: (Int) -> Unit) {
    @Composable fun Step(backwards: Boolean) {
        OutlinedIconButton(
            onClick = { select(if (backwards) index - 1 else index + 1) },
            modifier = Modifier.testTag(if (backwards) "vnec-previous" else "vnec-next"),
            enabled = if (backwards) index > 0 else index < last,
            shape = MaterialTheme.shapes.medium,
        ) {
            Icon(painterResource(R.drawable.ic_chevron_end),
                stringResource(if (backwards) R.string.vnr_previous else R.string.vnr_next),
                Modifier.rotate(if (backwards) 180f else 0f))
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stacked = maxWidth < 96.dp + 170.dp * LocalDensity.current.fontScale
        @Composable fun Readout(modifier: Modifier) {
            Text(frequency, modifier.testTag("vnec-frequency").semantics { liveRegion = LiveRegionMode.Polite },
                textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        }
        Column {
            if (stacked) Readout(Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Step(true)
                if (!stacked) Readout(Modifier.weight(1f))
                Step(false)
            }
        }
    }
}

@Composable
private fun MetricPicker(point: VerticalPoint, numbers: VerticalNumbers, metric: VerticalMetric, select: (VerticalMetric) -> Unit) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val stacked = maxWidth < 262.dp * LocalDensity.current.fontScale
        @Composable fun Choice(item: VerticalMetric, modifier: Modifier) {
            val active = item == metric
            Surface(selected = active, onClick = { select(item) }, modifier = modifier.testTag(item.tag),
                shape = MaterialTheme.shapes.medium,
                color = if (active) colors.secondaryContainer else colors.surfaceContainerLow,
                border = BorderStroke(1.dp, if (active) colors.primary else colors.outlineVariant),
            ) {
                Column(Modifier.heightIn(min = 48.dp).padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(stringResource(item.label), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                    Text(numbers.format(item, point), style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center, color = if (active) colors.onSecondaryContainer else colors.onSurface)
                }
            }
        }
        if (stacked) Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (item in VerticalMetric.entries) Choice(item, Modifier.fillMaxWidth())
        } else Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (item in VerticalMetric.entries) Choice(item, Modifier.weight(1f))
        }
    }
}

@Composable
internal fun VerticalReadout(label: String, value: String, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        val stacked = maxWidth < 262.dp * LocalDensity.current.fontScale
        if (stacked) Column {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.titleSmall)
        } else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, Modifier.weight(.9f), style = MaterialTheme.typography.bodyMedium)
            Text(value, Modifier.weight(1.1f), textAlign = TextAlign.End, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun VerticalResonance.label(numbers: VerticalNumbers, precise: Boolean): String {
    val start = numbers.crossing(fromHz, precise || !interpolated)
    val value = when {
        fromHz != toHz -> start + " – " + numbers.crossing(toHz, true)
        interpolated -> "≈ " + start
        else -> start
    }
    return stringResource(R.string.vnr_mhz, value)
}

@Composable
private fun SweepSummary(result: VerticalSweep, numbers: VerticalNumbers, select: (Int) -> Unit, inputs: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val minimum = result.base[result.minimumIndex]
    val resonances = result.resonances
    val precise = result.base[1].frequencyHz - result.base[0].frequencyHz < 1000L
    HorizontalDivider()
    VerticalReadout(stringResource(R.string.vnr_resonance),
        resonances.firstOrNull()?.label(numbers, precise) ?: stringResource(R.string.vnr_not_found),
        Modifier.testTag("vnec-resonance"))
    if (resonances.size > 1) {
        var more by rememberSaveable { mutableStateOf(false) }
        PanelButton(more, { more = !more }) { Text(stringResource(R.string.vnr_others, resonances.size - 1)) }
        if (more) for (other in resonances.drop(1)) Text(other.label(numbers, precise))
    }
    HorizontalDivider()
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("vnec-minimum")
        .clickable(onClickLabel = stringResource(R.string.vnr_go_minimum)) { select(result.minimumIndex) },
        verticalAlignment = Alignment.CenterVertically) {
        VerticalReadout(stringResource(R.string.vnr_minimum, numbers.format(VerticalMetric.SWR, minimum)),
            stringResource(R.string.vnr_mhz, numbers.frequency(minimum.frequencyHz)), Modifier.weight(1f))
        Icon(painterResource(R.drawable.ic_chevron_end), null, Modifier.size(20.dp), colors.primary)
    }
    if (resonances.isEmpty()) {
        Text(stringResource(R.string.vnr_no_crossing), color = colors.tertiary)
        OutlinedButton(inputs) { Text(stringResource(R.string.vnr_edit_range)) }
    }
    Text(stringResource(if (resonances.any { it.interpolated }) R.string.vnr_interpolation else R.string.vnr_grid_minimum),
        style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    if (result.minimumIndices.size > 1) Text(stringResource(R.string.vnr_ties, result.minimumIndices.size),
        style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    if (result.minimumIndices.any { it == 0 || it == result.base.lastIndex })
        Text(stringResource(R.string.vnr_edge), style = MaterialTheme.typography.bodyMedium, color = colors.tertiary)
}

@Composable
internal fun VerticalMesh.segmentLabel(): String = if (radial == 0 || radial == whip)
    stringResource(R.string.vnr_count, whip)
else stringResource(R.string.vnr_mixed, whip, radial)

private fun VerticalMesh.formula(): String = when {
    radial == 0 -> total.toString()
    radial == whip -> "5 × $whip = $total"
    else -> "$whip + 4 × $radial = $total"
}

@Composable
private fun MeshComparison(result: VerticalSweep, index: Int, numbers: VerticalNumbers) {
    val main = result.request.coarse
    val fine = result.request.fine
    @Composable fun MeshRow(mesh: VerticalMesh, point: VerticalPoint) {
        VerticalReadout(mesh.segmentLabel(), stringResource(R.string.vnr_comparison,
            numbers.format(VerticalMetric.R_OHM, point), numbers.format(VerticalMetric.X_OHM, point),
            numbers.format(VerticalMetric.SWR, point)))
    }
    Column(Modifier.padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.vnr_per_wire), style = MaterialTheme.typography.titleSmall)
        MeshRow(main, result.base[index])
        HorizontalDivider()
        MeshRow(fine, result.refined[index])
        Text(stringResource(R.string.vnr_all_segments), style = MaterialTheme.typography.titleSmall)
        VerticalReadout(stringResource(R.string.vnr_base), main.formula())
        HorizontalDivider()
        VerticalReadout(stringResource(R.string.vnr_fine), fine.formula())
        Text(stringResource(if (result.request.model.groundPlane) R.string.vnr_gp_mesh else R.string.vnr_whip_mesh)
            + " " + stringResource(R.string.vnr_mesh_note),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
