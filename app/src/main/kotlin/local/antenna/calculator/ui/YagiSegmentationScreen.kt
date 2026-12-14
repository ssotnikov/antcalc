package local.antenna.calculator.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.core.layout.YagiScaling.Element
import local.antenna.calculator.nec.OpenNec
import java.math.BigDecimal

internal const val DK7ZB_SEGMENTATION_SOURCE = "https://dk7zb.darc.de/2m_veryshort/2ele.htm"

internal fun segmentationSeed(elements: List<Element>, lowHz: Long, highHz: Long, feed: Int): ArrayList<String> {
    fun decimal(value: Double) = BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
    val low = BigDecimal.valueOf(lowHz, 6).stripTrailingZeros().toPlainString()
    val high = BigDecimal.valueOf(highHz, 6).stripTrailingZeros().toPlainString()
    return ArrayList(listOf(low, if (lowHz == highHz) "" else high, feed.toString()) + elements.flatMap {
        listOf(it.position, it.length, it.diameter).map { value -> decimal(value * 1000) }
    })
}

internal val dk7zbSegmentationElements = listOf(Element(0.0, 1.010, 0.010), Element(0.210, 0.920, 0.010))

internal fun dk7zbSegmentationSeed() =
    segmentationSeed(dk7zbSegmentationElements, 144_000_000, 146_000_000, 0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun YagiSegmentationScreen(seed: ArrayList<String>?) {
    val context = LocalContext.current
    var fields by rememberSaveable {
        mutableStateOf(seed ?: arrayListOf("145", "", "1", "0", "", "", "", "", ""))
    }
    fun update(index: Int, value: String) {
        fields = ArrayList(fields).apply { this[index] = value }
    }
    val feed = fields[2].toInt()
    var feedOpen by remember { mutableStateOf(false) }
    val rows = fields.drop(3).chunked(3)
    val low = scalingFrequency(fields[0])
    val high = if (fields[1].isBlank()) low else scalingFrequency(fields[1])
    val geometry = rows.map { row ->
        val values = row.map { scalingDecimal(it)?.div(1000) }
        if (values.any { it == null }) null
        else Element(values[0]!!, values[1]!!, values[2]!!)
    }
    val elements = geometry.filterNotNull()
    val plan = if (low != null && high != null && high >= low && elements.size == rows.size) {
        OpenNec.segmentation(elements, high)
    } else null
    Column(Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberPageScrollState()).padding(20.dp)
        .testTag("yagi-segmentation"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HelpText(R.string.seg_intro)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ScalingField(fields[0], R.string.seg_frequency, "seg-low", Modifier.weight(1f),
                invalid = low == null, errorText = R.string.seg_invalid_frequency) { update(0, it) }
            ScalingField(fields[1], R.string.seg_optional_end, "seg-high", Modifier.weight(1f),
                invalid = fields[1].isNotBlank() && (high == null || low != null && high < low),
                errorText = if (high == null) R.string.seg_invalid_frequency else R.string.seg_end_too_low) { update(1, it) }
        }
        TextButton({ fields = dk7zbSegmentationSeed() }, Modifier.testTag("seg-example")) {
            Text(stringResource(R.string.seg_example))
        }
        HelpText(R.string.seg_high_frequency_hint)
        ExposedDropdownMenuBox(feedOpen, { feedOpen = it }, Modifier.fillMaxWidth()) {
            OutlinedTextField(
                stringResource(R.string.seg_element, feed + 1), {}, readOnly = true, singleLine = true,
                label = { Text(stringResource(R.string.seg_driven)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(feedOpen) },
                modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .testTag("seg-feed"),
            )
            ExposedDropdownMenu(feedOpen, { feedOpen = false }) {
                rows.indices.forEach { index ->
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.seg_element, index + 1)) },
                        onClick = { update(2, index.toString()); feedOpen = false },
                        modifier = Modifier.testTag("seg-feed-option-$index"),
                    )
                }
            }
        }
        rows.forEachIndexed { index, row ->
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(stringResource(R.string.seg_element, index + 1), Modifier.weight(1f),
                            style = MaterialTheme.typography.titleSmall)
                        if (index == rows.lastIndex && rows.size > 2) TextButton({
                            if (feed == index) update(2, "0")
                            fields = ArrayList(fields.dropLast(3))
                        }) { Text(stringResource(R.string.ys_remove)) }
                    }
                    if (index > 0) ScalingField(row[0], R.string.seg_position, "seg-position-$index", Modifier.fillMaxWidth()) {
                        update(3 + 3 * index, it)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ScalingField(row[1], R.string.seg_length, "seg-length-$index", Modifier.weight(1f),
                            invalid = scalingDecimal(row[1])?.let { it <= 0.0 } == true) {
                            update(4 + 3 * index, it)
                        }
                        ScalingField(row[2], R.string.seg_diameter, "seg-diameter-$index", Modifier.weight(1f),
                            invalid = scalingDecimal(row[2])?.let { it <= 0.0 } == true) {
                            update(5 + 3 * index, it)
                        }
                    }
                }
            }
        }
        OutlinedButton(onClick = { fields = ArrayList(fields + listOf("", "", "")) }, enabled = rows.size < 24) {
            Text(stringResource(R.string.seg_add))
        }
        when {
            low == null || high == null || high < low -> HelpText(R.string.seg_invalid_frequency)
            plan == null -> HelpText(R.string.seg_enter_elements)
            plan.issue != null -> SegmentationIssue(plan)
            else -> {
                Text(stringResource(R.string.seg_result_at, matchingNumber(context, high / 1e6, 6)),
                    style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("seg-result"))
                SegmentTable(elements, plan.counts, plan.wavelength, feed)
            }
        }
        SegmentationReference { openSourceWithFeedback(context, DK7ZB_SEGMENTATION_SOURCE) }
    }
}

@Composable
internal fun SegmentationIssue(plan: OpenNec.SegmentPlan) {
    val message = when (plan.issue) {
        OpenNec.SegmentationIssue.INPUT, null -> R.string.seg_invalid_frequency
        OpenNec.SegmentationIssue.POSITIONS -> R.string.seg_invalid_positions
        OpenNec.SegmentationIssue.ELEMENT -> R.string.seg_invalid_element
        OpenNec.SegmentationIssue.STEP -> R.string.seg_invalid_step
        OpenNec.SegmentationIssue.LIMIT -> R.string.seg_limit
    }
    Text(plan.elementIndex?.let { stringResource(message, it + 1) } ?: stringResource(message),
        color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}

@Composable
internal fun SegmentTable(elements: List<Element>, counts: List<Int>, wavelength: Double, feed: Int) {
    val context = LocalContext.current
    fun number(value: Double) = matchingNumber(context, value, 3)
    SegmentDiagram(elements, counts, feed)
    Text(stringResource(R.string.seg_feed_caption, counts[feed] / 2 + 1, feed + 1))
    Text(stringResource(R.string.seg_total, counts.sum(), number(wavelength)), style = MaterialTheme.typography.bodySmall)
    val heads = listOf(stringResource(R.string.seg_element_short), "N", stringResource(R.string.seg_step_mm), "Δ/λ", "Δ/a")
    val rows = elements.mapIndexed { index, element ->
        val step = element.length / counts[index]
        listOf((index + 1).toString(), counts[index].toString(),
            number(step * 1000), number(step / wavelength), number(step * 2 / element.diameter))
    }
    SegmentationNumericTable(heads, rows)
    Text(stringResource(R.string.seg_table_key), style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun SegmentationNumericTable(
    headers: List<String>,
    rows: List<List<String>>,
    rowLabels: List<String> = emptyList(),
) {
    val style = MaterialTheme.typography.labelMedium
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val gap = 4.dp
    val widestCell = (headers + rows.flatten()).maxOf { text ->
        measurer.measure(AnnotatedString(text), style = style, softWrap = false).size.width
    }
    val minimumWidth = (with(density) { widestCell.toDp() } + 2.dp) * headers.size + gap * (headers.size - 1)
    val data = listOf(headers) + rows
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        ScrollableTable(Modifier.width(maxOf(maxWidth, minimumWidth)).testTag("seg-numeric-table")) {
            data.forEachIndexed { index, values ->
                if (index > 0) HorizontalDivider()
                rowLabels.getOrNull(index - 1)?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(gap)) {
                    values.forEach { value ->
                        Text(value, Modifier.weight(1f), style = style, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentationReference(openSource: () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    PanelButton(expanded, { expanded = !expanded }) {
        Text(stringResource(R.string.seg_help))
    }
    if (!expanded) return
    HelpText(R.string.seg_rules)
    GroundConditions()
    HelpText(R.string.seg_reference_conditions)
    HelpText(R.string.seg_reference_results)
    val context = LocalContext.current
    fun number(value: Double) = matchingNumber(context, value, 3)
    val referenceRows = listOf(
        listOf(5.0, 31.474, -3.763, 6.28, 14.49, 0.97709),
        listOf(11.0, 28.642, 1.081, 6.55, 14.39, 0.99615),
        listOf(21.0, 27.597, 3.278, 6.65, 14.17, 0.99903),
        listOf(41.0, 27.029, 4.627, 6.71, 13.97, 0.99982),
        listOf(81.0, 26.670, 5.469, 6.74, 13.81, 1.0),
    ).map { row -> row.map(::number) }
    SegmentationNumericTable(listOf("N", "R", "X", "G", "F/B", "AGT"), referenceRows)
    WebLinkButton(openSource) { Text(stringResource(R.string.seg_source)) }
    var groundExpanded by rememberSaveable { mutableStateOf(false) }
    PanelButton(groundExpanded, { groundExpanded = !groundExpanded }, Modifier.testTag("seg-ground-example")) {
        Text(stringResource(R.string.seg_ground_example))
    }
    if (!groundExpanded) return
    HelpText(R.string.seg_reference_ground)
    val models = listOf(R.string.seg_ground_perfect, R.string.seg_ground_finite, R.string.seg_ground_sommerfeld)
    val values = listOf(
        listOf(24.600, 5.326, 11.90, 28.0), listOf(25.980, 4.760, 10.94, 27.0),
        listOf(26.054, 4.913, 10.96, 26.0), listOf(25.799, 4.450, 12.46, 14.0),
        listOf(26.602, 4.030, 11.91, 14.0), listOf(26.629, 4.075, 11.92, 14.0),
    )
    values.chunked(3).forEachIndexed { index, group ->
        Text(stringResource(R.string.seg_ground_height, number(if (index == 0) 1.03 else 2.07)),
            style = MaterialTheme.typography.titleSmall)
        SegmentationNumericTable(
            listOf("R (Ω)", "X (Ω)", "G (dBi)", stringResource(R.string.seg_elevation)),
            group.map { row -> row.dropLast(1).map(::number) + "${row.last().toInt()}°" },
            models.map { model -> stringResource(model) },
        )
    }
    HelpText(R.string.seg_ground_table_key)
}
