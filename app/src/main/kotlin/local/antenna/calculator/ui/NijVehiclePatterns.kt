package local.antenna.calculator.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import kotlin.math.atan2

internal const val NIJ_VEHICLE_SOURCE =
    "https://www.ojp.gov/pdffiles1/Digitization/101789NCJRS.pdf#page=19"

private const val SECTORS = 24
private const val STEP = 15
private const val LOCATIONS = 6

private data class GainBounds(val minimum: Float, val maximum: Float)

private val nijLocations = listOf(
    R.string.nij_location_roof_front, R.string.nij_location_roof_middle,
    R.string.nij_location_roof_rear, R.string.nij_location_trunk_center,
    R.string.nij_location_trunk_corner, R.string.nij_location_front_fender,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NijVehiclePatterns() {
    val context = LocalContext.current
    val tables = remember(context.resources) {
        context.resources.openRawResource(R.raw.nij_vehicle_gain).bufferedReader().useLines { lines ->
            lines.drop(1).map { line ->
                val columns = line.split(',')
                GainBounds(columns[6].toFloat(), columns[7].toFloat())
            }.toList().chunked(SECTORS * LOCATIONS).map { it.chunked(LOCATIONS) }
        }
    }
    var uhf by rememberSaveable { mutableStateOf(false) }
    var equipped by rememberSaveable { mutableStateOf(true) }
    var first by rememberSaveable { mutableIntStateOf(0) }
    var second by rememberSaveable { mutableIntStateOf(3) }
    var sector by rememberSaveable { mutableIntStateOf(6) }
    var sourceOpen by rememberSaveable { mutableStateOf(false) }
    val table = if (!uhf) 5 else if (equipped) 4 else 3
    val rows = tables[table - 3]
    val locations = nijLocations.mapIndexed { index, label -> "${index + 1} · ${stringResource(label)}" }
    val sectors = (0 until SECTORS).map { index ->
        stringResource(R.string.nij_sector_value, index * STEP + 1, (index + 1) * STEP)
    }
    val colors = MaterialTheme.colorScheme
    val firstColor = colors.primary
    val secondColor = colors.tertiary

    Text(
        stringResource(R.string.nij_patterns_title),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading() },
    )
    Text(stringResource(R.string.nij_patterns_intro))
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        listOf(150, 460).forEachIndexed { index, mhz ->
            SegmentedButton(
                selected = uhf == (index == 1),
                onClick = { uhf = index == 1 },
                shape = SegmentedButtonDefaults.itemShape(index, 2),
                icon = {},
                modifier = Modifier.testTag("nij-band-$mhz"),
            ) { Text(stringResource(R.string.mount_frequency, mhz)) }
        }
    }
    val conditions = listOf(stringResource(R.string.nij_with_lights), stringResource(R.string.nij_without_lights))
    if (uhf) {
        NijChoice(R.string.nij_equipment, "nij-equipment", conditions, if (equipped) 0 else 1) {
            equipped = it == 0
        }
    } else {
        Text(conditions[0], style = MaterialTheme.typography.bodyMedium)
    }
    NijVehicleSketch(first, second, firstColor, secondColor)
    NijChoice(R.string.nij_mount_a, "nij-mount-a", locations, first) { first = it }
    NijChoice(R.string.nij_mount_b, "nij-mount-b", locations, second) { second = it }
    NijChoice(R.string.nij_sector, "nij-sector", sectors, sector) { sector = it }
    OutlinedCard(Modifier.fillMaxWidth().testTag("nij-readout")) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.nij_readout_title, sectors[sector]), style = MaterialTheme.typography.titleSmall)
            for ((mount, label, color) in listOf(
                Triple(first, R.string.nij_mount_a, firstColor),
                Triple(second, R.string.nij_mount_b, secondColor),
            )) {
                val bounds = rows[sector][mount]
                Text(
                    stringResource(R.string.nij_readout_row, stringResource(label), locations[mount],
                        signedGain(bounds.minimum), signedGain(bounds.maximum)),
                    color = color,
                )
            }
        }
    }
    val a = rows[sector][first]
    val b = rows[sector][second]
    Text("B − A · " + signedGain(b.minimum - a.minimum) + " / " + signedGain(b.maximum - a.maximum) + " dB")
    var series by rememberSaveable { mutableIntStateOf(0) }
    ToolPanel {
        ToolTabs(listOf("A + B", "A", "B"), series) { series = it }
        NijPolarChart(
            rows.map { it[first] }, rows.map { it[second] }, uhf, sector,
            if (series == 2) androidx.compose.ui.graphics.Color.Transparent else firstColor,
            if (series == 1) androidx.compose.ui.graphics.Color.Transparent else secondColor,
            onSector = { sector = it },
        )
        Text(sectors[sector] + " · A " + signedGain(a.minimum) + " / " + signedGain(a.maximum) +
            " · B " + signedGain(b.minimum) + " / " + signedGain(b.maximum) + " dB")
    }
    var tableOpen by rememberSaveable { mutableStateOf(false) }
    PanelButton(tableOpen, { tableOpen = !tableOpen }) { Text(stringResource(R.string.lab_all)) }
    if (tableOpen) rows.forEachIndexed { index, row ->
        TextButton({ sector = index }) {
            Text(sectors[index] + "   A " + signedGain(row[first].minimum) + " / " + signedGain(row[first].maximum) +
                "   B " + signedGain(row[second].minimum) + " / " + signedGain(row[second].maximum))
        }
    }
    Text(stringResource(R.string.nij_plot_help), style = MaterialTheme.typography.bodyMedium)
    PanelButton(sourceOpen, { sourceOpen = !sourceOpen }) {
        Text(stringResource(R.string.mount_show_source))
    }
    if (sourceOpen) {
        Text(stringResource(R.string.nij_conditions))
        WebLinkButton(onClick = { openSourceWithFeedback(context, NIJ_VEHICLE_SOURCE) }) {
            Text(stringResource(R.string.nij_source_table, table, if (table == 3) 28 else 29))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NijChoice(
    @StringRes label: Int, tag: String, options: List<String>, index: Int, onSelect: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded, { expanded = it }, Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = options[index], onValueChange = {}, readOnly = true,
            label = { Text(stringResource(label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .testTag(tag),
        )
        ExposedDropdownMenu(expanded, { expanded = false }) {
            options.forEachIndexed { option, text ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = { onSelect(option); expanded = false },
                    modifier = Modifier.testTag("$tag-$option"),
                )
            }
        }
    }
}

@Composable
private fun signedGain(value: Float): String {
    val magnitude = matchingNumber(LocalContext.current, kotlin.math.abs(value).toDouble(), 1)
    return when {
        value < 0f -> "−$magnitude"
        value > 0f -> "+$magnitude"
        else -> magnitude
    }
}

@Composable
private fun NijVehicleSketch(first: Int, second: Int, firstColor: Color, secondColor: Color) {
    val outline = MaterialTheme.colorScheme.outline
    val surface = MaterialTheme.colorScheme.surface
    val textColor = MaterialTheme.colorScheme.onSurface
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelSmall.copy(color = textColor)
    val description = stringResource(R.string.nij_car_description)
    Canvas(Modifier.fillMaxWidth().height(104.dp).semantics { contentDescription = description }) {
        val width = minOf(size.width, 340.dp.toPx())
        val left = (size.width - width) / 2
        fun p(x: Float, y: Float) = Offset(left + width * x, size.height * y)
        drawRoundRect(
            surface, p(.04f, .12f), Size(width * .92f, size.height * .76f),
            CornerRadius(14.dp.toPx()),
        )
        drawRoundRect(
            outline, p(.04f, .12f), Size(width * .92f, size.height * .76f),
            CornerRadius(14.dp.toPx()), style = Stroke(1.dp.toPx()),
        )
        val windows = Path().apply {
            moveTo(p(.23f, .13f).x, p(.23f, .13f).y)
            lineTo(p(.31f, .27f).x, p(.31f, .27f).y)
            lineTo(p(.57f, .27f).x, p(.57f, .27f).y)
            lineTo(p(.67f, .13f).x, p(.67f, .13f).y)
            moveTo(p(.23f, .87f).x, p(.23f, .87f).y)
            lineTo(p(.31f, .73f).x, p(.31f, .73f).y)
            lineTo(p(.57f, .73f).x, p(.57f, .73f).y)
            lineTo(p(.67f, .87f).x, p(.67f, .87f).y)
        }
        drawPath(windows, outline, style = Stroke(1.dp.toPx()))
        drawLine(outline, p(.76f, .5f), p(.86f, .5f), 1.5.dp.toPx())
        drawLine(outline, p(.83f, .44f), p(.86f, .5f), 1.5.dp.toPx())
        drawLine(outline, p(.83f, .56f), p(.86f, .5f), 1.5.dp.toPx())
        val points = listOf(.53f to .5f, .44f to .5f, .35f to .5f, .19f to .5f, .13f to .77f, .70f to .77f)
        points.forEachIndexed { index, (x, y) ->
            val center = p(x, y)
            val color = when (index) {
                first -> firstColor
                second -> secondColor
                else -> outline
            }
            val radius = minOf(width * .04f, 11.dp.toPx())
            drawCircle(surface, radius, center)
            drawCircle(color, radius, center, style = Stroke(if (index == first || index == second) 2.dp.toPx() else 1.dp.toPx()))
            val glyph = measurer.measure((index + 1).toString(), style)
            drawText(glyph, topLeft = center - Offset(glyph.size.width / 2f, glyph.size.height / 2f))
        }
    }
    Text(stringResource(R.string.nij_car_caption), style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun NijPolarChart(
    first: List<GainBounds>, second: List<GainBounds>, uhf: Boolean, sector: Int,
    firstColor: Color, secondColor: Color, onSector: (Int) -> Unit,
) {
    val outline = MaterialTheme.colorScheme.outlineVariant
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = textColor)
    val measurer = rememberTextMeasurer()
    val description = stringResource(R.string.nij_chart_description)
    val front = stringResource(R.string.nij_chart_front)
    val leftLabel = stringResource(R.string.lab_left)
    val rightLabel = stringResource(R.string.lab_right)
    val rear = stringResource(R.string.nij_chart_rear)
    val db = stringResource(R.string.nij_db_unit)
    val onSectorChange by rememberUpdatedState(onSector)
    Canvas(
        Modifier.fillMaxWidth().heightIn(max = 360.dp).aspectRatio(1f)
            .testTag("nij-chart").semantics { contentDescription = description }
            .pointerInput(Unit) {
                detectTapGestures { point ->
                    val x = point.x - size.width / 2f
                    val y = point.y - size.height / 2f
                    val radius = minOf(size.width, size.height) * .38f
                    if (x * x + y * y <= radius * radius && (x != 0f || y != 0f)) {
                        val angle = (Math.toDegrees(atan2(x, -y).toDouble()) + 360) % 360
                        onSectorChange((angle / STEP).toInt())
                    }
                }
            },
    ) {
        val outer = size.minDimension * .38f
        val floor = if (uhf) -4f else -5f
        val ceiling = if (uhf) 8f else 1f
        val rings = if (uhf) listOf(-2, 0, 2, 4, 6, 8) else listOf(-4, -2, 0, 1)
        fun radius(value: Float) = outer * (.08f + .92f * (value - floor) / (ceiling - floor))
        fun arc(angle: Float, sweep: Float, r: Float, color: Color, stroke: Float? = null) {
            val corner = center - Offset(r, r)
            val diameter = Size(2 * r, 2 * r)
            if (stroke == null) drawArc(color, angle, sweep, true, corner, diameter)
            else drawArc(color, angle, sweep, false, corner, diameter, style = Stroke(stroke, pathEffect = if (color == secondColor)
                androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 2.dp.toPx())) else null))
        }
        fun label(value: String, at: Offset) {
            val glyph = measurer.measure(value, labelStyle)
            drawText(glyph, topLeft = at - Offset(glyph.size.width / 2f, glyph.size.height / 2f))
        }
        arc(sector * STEP - 90f, STEP.toFloat(), outer, textColor.copy(alpha = .14f))
        for (index in 0 until 12) {
            val angle = Math.toRadians(index * 30.0)
            drawLine(
                outline, center,
                center + Offset((kotlin.math.cos(angle) * outer).toFloat(), (kotlin.math.sin(angle) * outer).toFloat()),
                1.dp.toPx(),
            )
        }
        rings.forEach { value -> drawCircle(outline, radius(value.toFloat()), style = Stroke(if (value == 0) 1.6.dp.toPx() else 1.dp.toPx())) }
        for ((series, color) in listOf(first to firstColor, second to secondColor)) {
            if (color.alpha == 0f) continue
            series.forEachIndexed { index, bounds ->
                val start = index * STEP - 89.7f
                val sweep = STEP - .6f
                val low = radius(bounds.minimum)
                val high = radius(bounds.maximum)
                if (high > low) arc(start, sweep, (low + high) / 2, color.copy(alpha = .28f), high - low)
                arc(start, sweep, high, color, 1.dp.toPx())
                if (high != low) arc(start, sweep, low, color, 1.dp.toPx())
            }
        }
        rings.forEach { value -> label(value.toString(), center - Offset(0f, radius(value.toFloat()))) }
        label(front, Offset(center.x, size.height * .055f))
        label(rear, Offset(center.x, size.height * .945f))
        label("90°", Offset(size.width * .93f, center.y))
        label("270°", Offset(size.width * .065f, center.y))
        label(leftLabel, Offset(size.width * .14f, size.height * .075f))
        label(rightLabel, Offset(size.width * .86f, size.height * .075f))
        label(db, Offset(size.width * .9f, size.height * .11f))
    }
}
