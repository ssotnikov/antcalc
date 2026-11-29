package local.antenna.calculator.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
) {
    val scroll = rememberPageScrollState()
    Box(Modifier.widthIn(max = 680.dp).fillMaxSize().testTag("tools-viewport")) {
        Column(Modifier.fillMaxSize().cardListBounce(scroll.isScrollInProgress)
            .verticalScroll(scroll, overscrollEffect = null).padding(20.dp).testTag("tools-cards"),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (onOpenJournal != null) ProjectsToolCard(onOpenJournal)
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
            if (onOpenHandbook != null) ToolCard(R.string.antenna_handbook_title, R.string.handbook_tool_description,
                "open-antenna-handbook", onOpenHandbook, opensChildCards = true)
            if (onOpenAdditional != null) ToolCard(R.string.additional_tools, R.string.bandwidth_additional_tools,
                "open-additional-tools", onOpenAdditional, opensChildCards = true, highlighted = true)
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
    }
}

@Composable
private fun ProjectsToolCard(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    OutlinedCard(
        onClick = onClick,
        colors = CardDefaults.outlinedCardColors(containerColor = lerp(colors.surface, colors.primary, 0.10f)),
        modifier = Modifier.fillMaxWidth().testTag("open-journal"),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(painterResource(R.drawable.ic_folder), contentDescription = null, tint = colors.primary)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.journal_title), style = MaterialTheme.typography.titleLarge,
                    color = colors.secondary)
                Text(stringResource(R.string.journal_tools_hint), style = MaterialTheme.typography.bodyMedium)
            }
            Icon(painterResource(R.drawable.ic_chevron_end), contentDescription = null, tint = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun ToolCard(
    title: Int, description: Int, tag: String, onClick: () -> Unit,
    opensChildCards: Boolean = false, highlighted: Boolean = false,
    modifier: Modifier = Modifier, lifted: Boolean = false, subtitle: Int? = null,
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < 0.5f
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        colors = if (highlighted) CardDefaults.outlinedCardColors(
            containerColor = if (dark) Color(0xFF203D4E) else Color(0xFFDCECF4),
        ) else CardDefaults.outlinedCardColors(),
        border = if (highlighted) BorderStroke(1.dp, if (dark) Color(0xFF5A849A) else Color(0xFF6B92A5))
            else CardDefaults.outlinedCardBorder(),
    ) {
        Row(
            Modifier.fillMaxWidth().then(if (lifted) Modifier else Modifier.testTag(tag)
                .clickable(role = Role.Button, onClick = onClick)).padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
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
