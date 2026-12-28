package local.antenna.calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import local.antenna.calculator.R
import java.util.Locale

@Composable
internal fun HexbeamTabs(hexbeam: Boolean, onSelect: (Boolean) -> Unit) {
    ToolTabs(
        listOf(stringResource(R.string.hx_classic), stringResource(R.string.hx_title)),
        if (hexbeam) 1 else 0,
        { Modifier.testTag(if (it == 0) "length-classic" else "length-hexbeam") },
    ) { onSelect(it == 1) }
}

@Composable
internal fun HexbeamTable(
    bandIndex: Int, pvc: Boolean, onBand: (Int) -> Unit, onPvc: (Boolean) -> Unit,
    onGuide: () -> Unit, onBuild: () -> Unit,
) {
    val band = hexbeamBands[bandIndex]
    MaterialSelector(pvc, onPvc)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Hexbeam · " + band.bandLabel(), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Hint(R.string.hx_authors)
    }
    HexbeamDiagram(bandIndex, onBand, showBands = false, pvc = pvc)
    DimensionsGrid(bandIndex, pvc, onBand)
    Hint(R.string.hx_select)
    FinishedLengths(band, pvc, details = true)
    NavigationLink(R.string.hx_build, "hexbeam-build", onBuild)
    NavigationLink(R.string.hx_about, "hexbeam-guide", onGuide)
    WireTotals(pvc)
    ScalingDetails(R.string.hx_reading) {
        Text(stringResource(R.string.hx_lengths))
        Text(stringResource(R.string.hx_examples))
        Source(R.string.hx_frequencies, HEXBEAM_FREQUENCIES_URL)
    }
    Sources()
}

@Composable
internal fun HexbeamBuild(
    bandIndex: Int, pvc: Boolean, onBand: (Int) -> Unit, onPvc: (Boolean) -> Unit,
    onGuide: () -> Unit, onTable: () -> Unit,
) {
    Text(stringResource(R.string.hx_design), style = MaterialTheme.typography.titleLarge)
    Hint(R.string.hx_credit)
    HexbeamDiagram(bandIndex, onBand, pvc = pvc)
    MaterialSelector(pvc, onPvc)
    FinishedLengths(hexbeamBands[bandIndex], pvc, details = false)
    Text(stringResource(R.string.hx_spreader), style = MaterialTheme.typography.titleMedium)
    Measurements {
        HexbeamSpreader(bandIndex, onBand)
        Hint(R.string.hx_origin)
    }
    Text(stringResource(R.string.hx_post), style = MaterialTheme.typography.titleMedium)
    Measurements {
        HexbeamPost(bandIndex, onBand)
        Hint(R.string.hx_height)
    }
    Hint(R.string.hx_adjust)
    WireTotals(pvc)
    ScalingDetails(R.string.hx_materials) {
        Text(stringResource(R.string.hx_parts))
        Dimension(R.string.hx_spaces, meters(hexbeamBands.sumOf { 2 * it.gapInches }))
        Hint(R.string.hx_cord)
    }
    ScalingDetails(R.string.hx_order) {
        listOf(R.string.hx_mark, R.string.hx_frame, R.string.hx_cut, R.string.hx_fit, R.string.hx_measure)
            .forEachIndexed { index, step ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${index + 1}.", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text(stringResource(step))
                }
            }
        Source(R.string.hx_manual, "$HEXBEAM_MANUAL_URL#page=21")
    }
    NavigationLink(R.string.hx_table, "hexbeam-table", onTable)
    NavigationLink(R.string.hx_guide, "hexbeam-guide", onGuide)
    Sources()
}

@Composable
private fun MaterialSelector(pvc: Boolean, onPvc: (Boolean) -> Unit) {
    Text(stringResource(R.string.hx_copper), style = MaterialTheme.typography.labelLarge)
    ToolTabs(
        listOf(stringResource(R.string.hx_bare), stringResource(R.string.hx_pvc)),
        if (pvc) 1 else 0,
        { Modifier.testTag(if (it == 0) "hexbeam-bare" else "hexbeam-pvc") },
    ) { onPvc(it == 1) }
}

@Composable
private fun DimensionsGrid(selected: Int, pvc: Boolean, onBand: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val scale = LocalDensity.current.fontScale
    val separator = stringResource(R.string.length_table_decimal)
    Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerLow) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val width = maxOf(maxWidth, 288.dp * scale)
            val compact = width < 360.dp * scale
            val body = if (compact) 13.sp else 15.sp
            val label = if (compact) 11.sp else 12.sp
            val scroll = if (width > maxWidth) Modifier.horizontalScroll(rememberScrollState()) else Modifier
            Column(scroll.width(width)) {
                Row(Modifier.fillMaxWidth().background(colors.surfaceContainer).padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    listOf(R.string.hx_band, R.string.hx_leg, R.string.hx_reflector, R.string.hx_gap)
                        .forEachIndexed { i, title ->
                            Text(stringResource(title), Modifier.weight(columnWeight(i)), fontSize = label,
                                lineHeight = 15.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium)
                        }
                }
                hexbeamBands.forEachIndexed { i, row ->
                    val active = i == selected
                    val ink = if (active) colors.onPrimaryContainer else colors.onSurface
                    HorizontalDivider(color = colors.outlineVariant)
                    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        .background(if (active) colors.primaryContainer else colors.surfaceContainerLow)
                        .drawBehind {
                            if (active) drawLine(colors.primary, Offset.Zero, Offset(0f, size.height), 6.dp.toPx())
                        }
                        .testTag("hexbeam-row-${row.bandMeters}")
                        .selectable(active, role = Role.RadioButton) { onBand(i) }
                        .padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(columnWeight(0)), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(row.bandLabel(), fontSize = body, fontWeight = FontWeight.Bold, color = ink)
                            val frequency = String.format(Locale.ROOT, "%.3f", row.frequencyMHz).replace(".", separator)
                            Text(stringResource(R.string.length_table_mhz, frequency), fontSize = label,
                                lineHeight = 16.sp, color = if (active) ink else colors.onSurfaceVariant)
                        }
                        listOf(row.legInches(pvc), row.reflectorInches(pvc), row.gapInches).forEachIndexed { j, inches ->
                            Text(hexbeamMetric(inches).replace(".", separator), Modifier.weight(columnWeight(j + 1)),
                                fontSize = body, textAlign = TextAlign.Center, color = ink)
                        }
                    }
                }
            }
        }
    }
}

private fun columnWeight(index: Int) = when (index) {
    0 -> 1.4f
    2 -> 1.2f
    else -> 1f
}

@Composable
private fun FinishedLengths(band: HexbeamBand, pvc: Boolean, details: Boolean) {
    Measurements {
        Text(stringResource(if (details) R.string.hx_dimensions else R.string.hx_finished, band.bandLabel()),
            style = MaterialTheme.typography.titleMedium)
        Dimension(R.string.hx_driver, "2 × " + band.legInches(pvc).cmLabel())
        Dimension(R.string.hx_full, band.reflectorInches(pvc).cmLabel())
        Dimension(R.string.hx_spacing, "2 × " + band.gapInches.cmLabel())
        if (details) {
            Dimension(R.string.hx_clamp, "≈ " + band.clampInches.cmLabel())
            Dimension(R.string.hx_wire, meters(band.wireInches(pvc)))
        }
    }
}

@Composable
private fun WireTotals(pvc: Boolean) {
    Measurements {
        Hint(R.string.hx_total)
        Text(meters(hexbeamBands.sumOf { it.wireInches(pvc) }), Modifier.testTag("hexbeam-total"),
            color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.headlineMedium)
        Dimension(R.string.hx_legs, meters(hexbeamBands.sumOf { 2 * it.legInches(pvc) }))
        Dimension(R.string.hx_reflectors, meters(hexbeamBands.sumOf { it.reflectorInches(pvc) }))
        Hint(R.string.hx_nominal)
    }
}

@Composable
private fun Measurements(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
private fun Dimension(label: Int, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(label), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun Hint(label: Int) {
    Text(stringResource(label), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun NavigationLink(title: Int, tag: String, onClick: () -> Unit) {
    TextButton(onClick, Modifier.fillMaxWidth().testTag(tag)) {
        Text(stringResource(title), Modifier.weight(1f))
        Text("›", style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun Source(label: Int, url: String) {
    val context = LocalContext.current
    WebLinkButton(onClick = { openSourceWithFeedback(context, url) }) { Text(stringResource(label)) }
}

@Composable
private fun Sources() {
    ScalingDetails(R.string.hx_sources) {
        Source(R.string.hx_specs, HEXBEAM_SPECS_URL)
        Source(R.string.hx_framework, "$HEXBEAM_MANUAL_URL#page=12")
        Source(R.string.hx_elements, "$HEXBEAM_MANUAL_URL#page=17")
        Source(R.string.hx_tuning, HEXBEAM_ASSEMBLY_URL)
        Source(R.string.hx_broadband, HEXBEAM_BROADBAND_URL)
    }
}

@Composable
internal fun HexbeamBand.bandLabel() = stringResource(R.string.length_table_m, bandMeters.toString())

@Composable
internal fun Double.cmLabel() = stringResource(R.string.length_table_cm,
    hexbeamMetric(this).replace(".", stringResource(R.string.length_table_decimal)))

@Composable
private fun meters(inches: Double) = stringResource(R.string.length_table_m,
    hexbeamMetric(inches, meters = true).replace(".", stringResource(R.string.length_table_decimal)))
