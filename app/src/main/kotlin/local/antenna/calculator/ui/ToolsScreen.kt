package local.antenna.calculator.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R

@Composable
internal fun ToolsScreen(
    onOpenMatching: () -> Unit,
    onOpenSmithChart: () -> Unit,
    onOpenCable: () -> Unit,
    onOpenAntennaCalculations: () -> Unit,
    onOpenJournal: (() -> Unit)? = null,
    onOpenFeedline: (() -> Unit)? = null,
    onOpenAdditional: (() -> Unit)? = null,
    onOpenConstruction: (() -> Unit)? = null,
    onOpenLNetwork: (() -> Unit)? = null,
    onOpenHandbook: (() -> Unit)? = null,
    onOpenLengthTable: (() -> Unit)? = null,
) {
    val scroll = rememberPageScrollState()
    Box(Modifier.widthIn(max = 680.dp).fillMaxSize().testTag("tools-viewport")) {
        Column(Modifier.fillMaxSize().cardListBounce(scroll.isScrollInProgress)
            .verticalScroll(scroll, overscrollEffect = null).padding(20.dp).testTag("tools-cards"),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (onOpenJournal != null) ProjectsToolCard(onOpenJournal)
            if (onOpenHandbook != null) HandbookToolCard(onOpenHandbook)
            if (onOpenLengthTable != null) ToolCard(
                R.string.length_table_title, R.string.length_table_hint, "open-length-table", onOpenLengthTable,
                leading = { LengthTableIcon() },
            )
            ToolCard(R.string.antenna_parameter_tools, R.string.antenna_parameter_tools_hint,
                "open-antenna-parameter-tools", onOpenAntennaCalculations, opensChildCards = true)
            if (onOpenConstruction != null) ToolCard(R.string.construction_title, R.string.construction_hint,
                "open-antenna-construction", onOpenConstruction, opensChildCards = true)
            ToolCard(R.string.matching_title, R.string.matching_description, "open-matching", onOpenMatching)
            if (onOpenLNetwork != null) {
                ToolCard(R.string.l_network_title, R.string.l_network_tool, "open-l-network", onOpenLNetwork)
            }
            ToolCard(R.string.smith_title, R.string.smith_description, "open-smith-chart", onOpenSmithChart)
            ToolCard(R.string.cable_title, R.string.cable_description, "open-cable", onOpenCable)
            if (onOpenFeedline != null) ToolCard(R.string.feedline_title, R.string.feedline_intro, "open-feedline", onOpenFeedline)
            if (onOpenAdditional != null) AdditionalToolsEntryCard(onOpenAdditional)
        }
    }
}

@Composable
internal fun AntennaConstructionScreen(onOpenYagi: () -> Unit, onOpenCoaxDipole: () -> Unit) {
    AntennaToolsList("antenna-construction-tools", listOf(
        AntennaTool(R.string.construction_yagi_card_title, R.string.construction_yagi_intro,
            "open-construction-yagi", onOpenYagi),
        AntennaTool(R.string.coax_guide_title, R.string.coax_guide_card,
            "open-construction-coax-dipole", onOpenCoaxDipole, subtitle = R.string.coax_guide_alias),
    ))
}

@Composable
internal fun AntennaParameterToolsScreen(
    onOpenInvertedV: () -> Unit,
    onOpenGroundPlane: () -> Unit,
    onOpenFullWaveLoop: () -> Unit,
    onOpenJPole: () -> Unit,
    onOpenSlimJim: () -> Unit,
    onOpenMoxon: () -> Unit,
    onOpenYagi: () -> Unit,
    onOpenHb9cv: () -> Unit,
    onOpenCantenna: () -> Unit = {},
    onOpenHalo: () -> Unit = {},
    onOpenTrapDipole: () -> Unit = {},
) {
    AntennaToolsList("antenna-parameter-tools", listOf(
        AntennaTool(R.string.inverted_v_title, R.string.inverted_v_intro, "open-inverted-v", onOpenInvertedV),
        AntennaTool(R.string.ground_plane_title, R.string.ground_plane_intro, "open-ground-plane", onOpenGroundPlane),
        AntennaTool(R.string.loop_title, R.string.loop_intro, "open-full-wave-loop", onOpenFullWaveLoop),
        AntennaTool(R.string.yagi_title, R.string.yagi_tool, "open-yagi-calculator", onOpenYagi),
        AntennaTool(R.string.jpole_title, R.string.jpole_intro, "open-jpole", onOpenJPole),
        AntennaTool(R.string.slim_jim_title, R.string.slim_jim_card, "open-slim-jim", onOpenSlimJim),
        AntennaTool(R.string.moxon_title, R.string.moxon_card, "open-moxon", onOpenMoxon),
        AntennaTool(R.string.hb9cv_title, R.string.hb9cv_intro, "open-hb9cv", onOpenHb9cv),
        AntennaTool(R.string.cantenna_title, R.string.cantenna_intro, "open-cantenna", onOpenCantenna),
        AntennaTool(R.string.halo_title, R.string.halo_intro, "open-halo", onOpenHalo),
        AntennaTool(R.string.trap_title, R.string.trap_intro, "open-trap-dipole", onOpenTrapDipole),
    ))
}

private data class AntennaTool(
    val title: Int,
    val description: Int,
    val id: String,
    val open: () -> Unit,
    val subtitle: Int? = null,
)

@Composable
private fun AntennaToolsList(listId: String, cards: List<AntennaTool>) {
    val byId = cards.associateBy { it.id }
    ReorderableToolCards(listId, cards.map { it.id }) { id, modifier, lifted ->
        val card = byId.getValue(id)
        ToolCard(card.title, card.description, card.id, card.open,
            modifier = modifier, lifted = lifted, subtitle = card.subtitle)
    }
}

@Composable
internal fun AdditionalToolsScreen(
    onOpenMeasurements: (() -> Unit)?,
    onOpenBandwidth: (() -> Unit)?,
    onOpenSegmentation: (() -> Unit)? = null,
    onOpenYagiScaling: (() -> Unit)? = null,
    onOpenRcChain: () -> Unit,
    onOpenPlacement: () -> Unit,
    onOpenUnitConverter: () -> Unit,
) {
    val scroll = rememberPageScrollState()
    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().cardListBounce(scroll.isScrollInProgress)
            .verticalScroll(scroll, overscrollEffect = null).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (onOpenYagiScaling != null) {
            ToolCard(R.string.ys_title, R.string.ys_intro, "open-yagi-scaling", onOpenYagiScaling,
                subtitle = R.string.ys_experimental)
        }
        if (onOpenSegmentation != null) {
            ToolCard(R.string.seg_tool, R.string.seg_tool_hint, "open-yagi-segmentation", onOpenSegmentation)
        }
        if (onOpenMeasurements != null) {
            ToolCard(R.string.sweep_tool_title, R.string.sweep_tool_description, "open-measurements",
                onOpenMeasurements)
        }
        if (onOpenBandwidth != null) {
            ToolCard(R.string.bandwidth_title, R.string.bandwidth_description, "open-bandwidth",
                onOpenBandwidth)
        }
        ToolCard(R.string.rc_title, R.string.rc_intro, "open-rc-chain", onOpenRcChain)
        ToolCard(R.string.mount_title, R.string.mount_intro, "open-mobile-antenna-placement", onOpenPlacement)
        ToolCard(R.string.unit_converter_title, R.string.unit_converter_intro, "open-unit-converter", onOpenUnitConverter)
    }
}

@Composable
private fun ProjectsToolCard(onClick: () -> Unit) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    IllustratedToolCard(
        title = R.string.journal_title,
        description = stringResource(R.string.journal_tools_hint),
        tag = "open-journal",
        onClick = onClick,
        colors = if (dark) {
            ToolCardColors(0xFF162A2B, 0xFF213C38, 0xFF557F74, 0xFFB7E5D7, 0xFFD7EBE5, 0xFF9CDECA)
        } else {
            ToolCardColors(0xFFEDF5F2, 0xFFDEEDE7, 0xFF83A89B, 0xFF23564D, 0xFF314D47, 0xFF3B786B)
        },
        leadingIcon = R.drawable.ic_folder,
        background = {
            toolCardBackground(it, 0.45f, 178f, 0.83f) { art, fade -> drawJournalLines(art, fade) }
        },
    )
}

@Composable
private fun AdditionalToolsEntryCard(onClick: () -> Unit) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    IllustratedToolCard(
        title = R.string.additional_tools,
        description = stringResource(R.string.additional_tools_description),
        tag = "open-additional-tools",
        onClick = onClick,
        colors = if (dark) {
            ToolCardColors(0xFF162E3A, 0xFF204656, 0xFF54869A, 0xFFBEE9F6, 0xFFD8EAF0, 0xFF8ED3EC)
        } else {
            ToolCardColors(0xFFEAF5F8, 0xFFD3EAF1, 0xFF739AAB, 0xFF143F55, 0xFF263D4A, 0xFF23657F)
        },
        background = {
            toolCardBackground(it, 0.53f, 194f, 1f) { art, fade -> drawSwrPlot(art, fade, dark) }
        },
    )
}

@Composable
internal fun HandbookBookmarksEntryCard(count: Int, onClick: () -> Unit) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    IllustratedToolCard(
        title = R.string.handbook_bookmarks,
        description = if (count == 0) stringResource(R.string.handbook_bookmarks_empty_count)
            else pluralStringResource(R.plurals.handbook_bookmarks_count, count, count),
        tag = "open-handbook-bookmarks",
        onClick = onClick,
        colors = if (dark) {
            ToolCardColors(0xFF302613, 0xFF49401F, 0xFF8B753E, 0xFFFFE2A1, 0xFFE9D8AA, 0xFFE8C169)
        } else {
            ToolCardColors(0xFFFFF8DF, 0xFFF4E3A9, 0xFFB99748, 0xFF513706, 0xFF614C20, 0xFF9A6F1C)
        },
        contentPadding = 16.dp,
        background = {
            toolCardBackground(it, 0.48f, 160f, 0.96f) { art, fade ->
                withTransform({
                    translate(12f, 26f)
                    rotate(-10f, pivot = Offset(110f, 44f))
                }) {
                    drawPath(
                        bookmarkMotif,
                        motifFade(art, 0.38f, fade, 0.64f),
                        style = Stroke(width = 2.2f, cap = StrokeCap.Round),
                    )
                }
            }
        },
    )
}

private val bookmarkMotif = PathParser().parsePathString(
    "M72 16h45a5 5 0 0 1 5 5v63l-27.5-18L67 84V21a5 5 0 0 1 5-5Z " +
        "M86 10h47a5 5 0 0 1 5 5v62l-12-8 M102 5h45a5 5 0 0 1 5 5v61l-11-8",
).toPath()

private data class ToolCardColors(
    val start: Long, val end: Long, val border: Long, val title: Long, val body: Long, val art: Long,
)

@Composable
private fun IllustratedToolCard(
    title: Int,
    description: String,
    tag: String,
    onClick: () -> Unit,
    colors: ToolCardColors,
    leadingIcon: Int? = null,
    contentPadding: Dp = if (leadingIcon == null) 20.dp else 16.dp,
    background: Modifier.(ToolCardColors) -> Modifier,
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(containerColor = Color(colors.start)),
        border = BorderStroke(1.dp, Color(colors.border)),
    ) {
        Row(
            Modifier.fillMaxWidth().background(colors).testTag(tag)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            leadingIcon?.let {
                Icon(painterResource(it), contentDescription = null, tint = Color(colors.title))
            }
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (leadingIcon == null) 10.dp else 4.dp),
            ) {
                Text(stringResource(title), style = MaterialTheme.typography.titleLarge, color = Color(colors.title))
                Text(description, style = MaterialTheme.typography.bodyMedium, color = Color(colors.body))
            }
            Icon(painterResource(R.drawable.ic_chevron_end), contentDescription = null, tint = Color(colors.title))
        }
    }
}

private fun Modifier.toolCardBackground(
    colors: ToolCardColors,
    widthFraction: Float,
    maxWidthDp: Float,
    heightFraction: Float,
    drawMotif: DrawScope.(Color, Float) -> Unit,
) = drawWithCache {
    val gradient = Brush.linearGradient(
        listOf(Color(colors.start), Color(colors.end)),
        start = Offset.Zero,
        end = Offset(size.width, size.width * 0.364f),
    )
    val areaWidth = minOf(size.width * widthFraction, maxWidthDp.dp.toPx())
    val areaHeight = size.height * heightFraction
    val scale = minOf(areaWidth / 184f, areaHeight / 144f)
    if (scale <= 0f) return@drawWithCache onDrawBehind {}
    val left = size.width - 184f * scale
    val top = size.height - (areaHeight + 144f * scale) / 2f
    val fadeStart = 184f - areaWidth / scale
    val art = Color(colors.art)
    onDrawBehind {
        drawRect(gradient)
        withTransform({
            translate(left, top)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawMotif(art, fadeStart)
        }
    }
}

private val journalLines = PathParser()
    .parsePathString("M77 46h82m-98 17h87M80 80h79m-94 17h83m-50 17h61").toPath()
private val journalTicks = PathParser()
    .parsePathString("M168 43v6m0 11v6m0 11v6m0 11v6m0 11v6").toPath()
private val swrGrid = PathParser()
    .parsePathString("M39 32v72h135M39 58h135M39 81h135m-108-49v72m29-72v72m29-72v72m29-72v72").toPath()
private val swrCurve = PathParser()
    .parsePathString("M41 43q22 1 36 21t27 23q12 4 25-15t41-27").toPath()
private val swrMarkers = PathParser().parsePathString("M99 81v19m16-19v19").toPath()

private fun DrawScope.drawJournalLines(art: Color, fadeStart: Float) {
    val stroke = Stroke(width = 1.4f, cap = StrokeCap.Round)
    drawPath(journalLines, motifFade(art, 0.25f, fadeStart, 0.62f), style = stroke)
    drawPath(journalTicks, motifFade(art, 0.125f, fadeStart, 0.62f), style = stroke)
}

private fun DrawScope.drawSwrPlot(art: Color, fadeStart: Float, dark: Boolean) {
    val opacity = if (dark) 0.34f else 0.31f
    val brush = motifFade(art, opacity, fadeStart, 0.68f)
    val stroke = Stroke(width = 1.7f, cap = StrokeCap.Round)
    drawPath(swrGrid, motifFade(art, opacity * 0.55f, fadeStart, 0.68f), style = stroke)
    for (x in 39..171 step 8) {
        drawLine(brush, Offset(x.toFloat(), 73f), Offset(x + 3f, 73f), 1.7f, StrokeCap.Round)
    }
    drawPath(swrCurve, brush, style = Stroke(width = 2.7f, cap = StrokeCap.Round))
    drawPath(swrMarkers, brush, style = stroke)
    drawCircle(brush, radius = 3f, center = Offset(107f, 88f))
}

private fun motifFade(art: Color, opacity: Float, start: Float, fraction: Float) =
    Brush.horizontalGradient(listOf(art.copy(alpha = 0f), art.copy(alpha = opacity)),
        startX = start, endX = start + (184f - start) * fraction)

@Composable
private fun HandbookToolCard(onClick: () -> Unit) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val start = if (dark) Color(0xFF24243A) else Color(0xFFF4F1FC)
    val end = if (dark) Color(0xFF342C4F) else Color(0xFFE5DFF7)
    val border = if (dark) Color(0xFF746595) else Color(0xFF9D8DC3)
    val title = if (dark) Color(0xFFE0D3FF) else Color(0xFF3C286A)
    val body = if (dark) Color(0xFFE0D8ED) else Color(0xFF3D3451)
    val wave = if (dark) Color(0xFFC7B0FF).copy(alpha = 0.22f)
        else Color(0xFF5B3E9A).copy(alpha = 0.19f)
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(containerColor = start),
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            Modifier.fillMaxWidth()
                .drawWithCache {
                    val gradient = Brush.linearGradient(
                        listOf(start, end),
                        start = Offset.Zero,
                        end = Offset(size.width, size.width * 0.364f),
                    )
                    val waveWidth = minOf(size.width * 0.54f, 190.dp.toPx())
                    val waveLeft = size.width - waveWidth
                    val waveFade = Brush.horizontalGradient(
                        listOf(Color.Transparent, wave),
                        startX = waveLeft,
                        endX = waveLeft + waveWidth * 0.65f,
                    )
                    val center = Offset(size.width, size.height * 0.8f)
                    val spacing = 25.dp.toPx()
                    val waveStroke = Stroke(2.dp.toPx())
                    onDrawBehind {
                        drawRect(gradient)
                        var radius = 16.5.dp.toPx()
                        val maxRadius = Offset(waveWidth, center.y).getDistance()
                        while (radius <= maxRadius + waveStroke.width) {
                            drawCircle(waveFade, radius, center, style = waveStroke)
                            radius += spacing
                        }
                    }
                }
                .testTag("open-antenna-handbook")
                .clickable(role = Role.Button, onClick = onClick)
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.antenna_handbook_title), style = MaterialTheme.typography.titleLarge,
                    color = title)
                Text(stringResource(R.string.handbook_tool_description), style = MaterialTheme.typography.bodyMedium,
                    color = body)
            }
            Icon(painterResource(R.drawable.ic_chevron_end), contentDescription = null, tint = title)
        }
    }
}

@Composable
private fun ToolCard(
    title: Int, description: Int, tag: String, onClick: () -> Unit,
    opensChildCards: Boolean = false,
    modifier: Modifier = Modifier, lifted: Boolean = false, subtitle: Int? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.fillMaxWidth().then(if (lifted) Modifier else Modifier.testTag(tag)
                .clickable(role = Role.Button, onClick = onClick)).padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading?.invoke()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(stringResource(title), style = MaterialTheme.typography.titleLarge, color = colors.secondary)
                    subtitle?.let {
                        Text(stringResource(it), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
                Text(stringResource(description), style = MaterialTheme.typography.bodyMedium)
            }
            if (opensChildCards) Icon(painterResource(R.drawable.ic_chevron_end), contentDescription = null,
                tint = colors.onSurfaceVariant)
        }
    }
}
