package local.antenna.calculator.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import local.antenna.calculator.R

// Printed values retain the source precision, including trailing zeros.
private data class BandLengths(val band: String, val mhz: String, val lengths: List<String>, val centimeters: Boolean = false)

private val bands = listOf(
    BandLengths("160", "1.8", listOf("41.0", "82.0", "164.0", "40.9")),
    BandLengths("80", "3.5", listOf("20.5", "41.0", "82.0", "20.4")),
    BandLengths("40", "7.0", listOf("10.1", "20.2", "40.4", "10.1")),
    BandLengths("20", "14.0", listOf("5.05", "10.1", "20.2", "5.05")),
    BandLengths("15", "21.0", listOf("3.36", "6.71", "13.4", "3.35")),
    BandLengths("10", "28.0", listOf("2.52", "5.04", "10.1", "2.52")),
    BandLengths("6", "50.0", listOf("1.41", "2.82", "5.64", "1.41")),
    BandLengths("2", "144.0", listOf("0.49", "0.98", "1.96", "0.49")),
    BandLengths("70", "432.0", listOf("0.16", "0.32", "0.64", "0.16"), centimeters = true),
)

@Composable
internal fun LengthTableIcon() {
    val ink = MaterialTheme.colorScheme.primary
    Canvas(Modifier.size(32.dp, 24.dp)) {
        drawRect(ink, style = Stroke(1.6.dp.toPx()))
        for (i in 1..2) {
            val x = size.width * i / 3
            val y = size.height * i / 3
            drawLine(ink, Offset(0f, y), Offset(size.width, y), 1.5.dp.toPx())
            drawLine(ink, Offset(x, size.height / 3), Offset(x, size.height), 1.5.dp.toPx())
        }
    }
}

@Composable
private fun HeaderDiagram(index: Int) {
    val ink = MaterialTheme.colorScheme.secondary
    Canvas(Modifier.size(34.dp, 22.dp)) {
        fun line(x: Int, y: Int, endX: Int, endY: Int) =
            drawLine(ink, Offset(x.dp.toPx(), y.dp.toPx()), Offset(endX.dp.toPx(), endY.dp.toPx()), 1.7.dp.toPx())
        when (index) {
            0 -> { line(17, 1, 17, 16); line(7, 16, 27, 16); line(11, 20, 23, 20) }
            3 -> { line(2, 18, 17, 3); line(17, 3, 32, 18); line(17, 8, 17, 21) }
            else -> {
                val edge = if (index == 1) 5 else 1
                line(edge, 8, 15, 8); line(19, 8, 34 - edge, 8); line(17, 11, 17, 21)
                if (index == 2) { line(1, 5, 1, 11); line(33, 5, 33, 11) }
            }
        }
    }
}

@Composable
internal fun AntennaLengthTable() {
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var help by rememberSaveable { mutableStateOf(false) }
    val titles = stringArrayResource(R.array.length_table_columns)
    val labels = stringArrayResource(R.array.length_table_labels)
    val separator = stringResource(R.string.length_table_decimal)
    fun format(value: String) = value.replace(".", separator)
    Column(Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberPageScrollState())
        .padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.length_table_intro), style = style.bodyMedium, color = colors.onSurfaceVariant)
        Surface(shape = RoundedCornerShape(16.dp), color = colors.surfaceContainerLow) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val scale = LocalDensity.current.fontScale
                val width = maxOf(maxWidth, 272.dp * scale)
                val compact = width < 360.dp * scale
                val body = if (width < 296.dp * scale) 12.sp else if (compact) 13.sp else 15.sp
                val label = if (width < 296.dp * scale) 10.sp else if (compact) 11.sp else 12.sp
                val table = if (width > maxWidth) Modifier.horizontalScroll(rememberScrollState()) else Modifier
                Column(table.width(width)) {
                    Row(Modifier.fillMaxWidth().background(colors.surfaceContainer).padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        titles.forEachIndexed { index, title ->
                            Column(Modifier.weight(if (index == 0) 1.35f else 1f),
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                if (index > 0) HeaderDiagram(index - 1)
                                Text(title, fontSize = label, lineHeight = 15.sp, textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                    bands.forEach { row ->
                        val active = selected == row.mhz
                        val band = stringResource(if (row.centimeters) R.string.length_table_cm else R.string.length_table_m, row.band)
                        val freq = stringResource(R.string.length_table_mhz, format(row.mhz))
                        val values = row.lengths.map { stringResource(R.string.length_table_m, format(it)) }
                        val spoken = labels.zip(values).joinToString(", ") { (name, value) -> "$name $value" }
                        HorizontalDivider(color = colors.outlineVariant)
                        Row(Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            .background(if (active) colors.primaryContainer else colors.surfaceContainerLow)
                            .drawBehind { if (active) drawLine(colors.primary, Offset.Zero, Offset(0f, size.height), 6.dp.toPx()) }
                            .testTag("length-band-${row.band}")
                            .semantics { contentDescription = "$band, $freq, $spoken" }
                            .clickable(role = Role.Button, onClickLabel = stringResource(
                                if (active) R.string.length_table_hide else R.string.length_table_show
                            )) { selected = if (active) null else row.mhz }
                            .padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1.35f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(band, fontSize = body, fontWeight = FontWeight.Bold,
                                    color = if (active) colors.onPrimaryContainer else colors.secondary)
                                Text(freq, fontSize = label, color = colors.onSurfaceVariant)
                            }
                            values.forEach { value ->
                                Text(value, Modifier.weight(1f), fontSize = body, textAlign = TextAlign.Center,
                                    color = if (active) colors.onPrimaryContainer else colors.onSurface)
                            }
                        }
                        if (active) {
                            Column(Modifier.fillMaxWidth().background(colors.surfaceContainer)
                                .testTag("length-details").padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("$band · $freq", color = colors.primary, style = style.titleSmall)
                                labels.forEachIndexed { i, name ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(name, Modifier.weight(1f), style = style.bodyMedium)
                                        Text(values[i], style = style.titleSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Text(stringResource(R.string.length_table_tip), color = colors.onSurfaceVariant, style = style.bodySmall)
        TextButton(onClick = { help = !help }) {
            Text(stringResource(R.string.length_table_help) + if (help) "  ▴" else "  ▾")
        }
        if (help) Text(stringResource(R.string.length_table_info), style = style.bodyMedium)
        Text(stringResource(R.string.length_table_source), color = colors.onSurfaceVariant, style = style.bodySmall)
    }
}
