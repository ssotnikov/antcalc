package local.antenna.calculator.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.core.journal.CalculationSnapshot
import local.antenna.calculator.core.journal.SnapshotUnit
import local.antenna.calculator.core.journal.SnapshotValue

internal const val COAX_DIPOLE_MODEL = "r3udk_double_coax_dipole"

internal fun coaxDipoleProjectCalculation() = PendingProjectCalculation(
    CalculationSnapshot(
        model = COAX_DIPOLE_MODEL,
        revision = 1,
        inputs = listOf(
            SnapshotValue("frequency", 145_000_000.0, SnapshotUnit.HERTZ),
            SnapshotValue("second_frequency", 433_000_000.0, SnapshotUnit.HERTZ),
        ),
        outputs = listOf(
            SnapshotValue("tip_length", 0.920, SnapshotUnit.METERS),
            SnapshotValue("unshielded_length", 0.457, SnapshotUnit.METERS),
            SnapshotValue("shielded_length", 0.447, SnapshotUnit.METERS),
            SnapshotValue("upper_turns", 7.0, SnapshotUnit.FACTOR),
            SnapshotValue("lower_turns", 9.0, SnapshotUnit.FACTOR),
            SnapshotValue("former_diameter", 0.025, SnapshotUnit.METERS),
            SnapshotValue("former_length", 0.065, SnapshotUnit.METERS),
        ),
    ),
)

private enum class CoaxGuideSection(
    @param:StringRes val title: Int,
    @param:StringRes val body: Int,
    @param:DrawableRes val illustration: Int? = null,
    @param:StringRes val caption: Int? = null,
) {
    HOW_IT_WORKS(R.string.coax_guide_how_title, R.string.coax_guide_how_current),
    DIMENSIONS(R.string.coax_guide_dimensions, R.string.coax_guide_dimension_note),
    MATERIALS(R.string.coax_guide_materials, R.string.coax_guide_material_list),
    FORMERS(R.string.coax_guide_step_1, R.string.coax_guide_body_1, R.drawable.coax_guide_formers, R.string.coax_guide_caption_1),
    STRIP(R.string.coax_guide_step_2, R.string.coax_guide_body_2, R.drawable.coax_guide_strip, R.string.coax_guide_caption_2),
    THREAD(R.string.coax_guide_step_3, R.string.coax_guide_body_3, R.drawable.coax_guide_thread, R.string.coax_guide_caption_3),
    UPPER(R.string.coax_guide_step_4, R.string.coax_guide_body_4, R.drawable.coax_guide_upper, R.string.coax_guide_caption_4),
    MIDDLE(R.string.coax_guide_step_5, R.string.coax_guide_body_5, R.drawable.coax_guide_middle, R.string.coax_guide_caption_5),
    LOWER(R.string.coax_guide_step_6, R.string.coax_guide_body_6, R.drawable.coax_guide_lower, R.string.coax_guide_caption_6),
    MOUNT(R.string.coax_guide_step_7, R.string.coax_guide_body_7, R.drawable.coax_guide_mount, R.string.coax_guide_caption_7),
    TUNE(R.string.coax_guide_step_8, R.string.coax_guide_tune_note),
    REFERENCES(R.string.coax_guide_references_title, R.string.coax_guide_references_desc),
}

@Composable
internal fun CoaxDipoleConstructionScreen(
    onOpenMeasurements: (() -> Unit)?,
    onOpenFeedline: () -> Unit,
    onAddToProject: (() -> Unit)?,
) {
    val scroll = rememberPageLazyListState()
    var expanded by rememberSaveable { mutableIntStateOf(0) }
    LazyColumn(
        modifier = Modifier.widthIn(max = 680.dp).fillMaxSize().testTag("coax-guide"),
        state = scroll,
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item("overview") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HelpText(R.string.coax_guide_alias)
                HelpText(R.string.coax_guide_credit)
                Text(
                    stringResource(R.string.coax_guide_card),
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(stringResource(R.string.coax_guide_intro))
                CoaxGuideIllustration(coaxGuideLayout(), R.string.coax_guide_layout_description, 420f / 490)
            }
        }
        CoaxGuideSection.entries.forEach { section ->
            val mask = 1 shl section.ordinal
            val open = expanded and mask != 0
            item(section.name) {
                val state = stringResource(if (open) R.string.jpole_expanded else R.string.jpole_collapsed)
                Column {
                    Row(
                        Modifier.fillMaxWidth()
                            .clickable(role = Role.Button) { expanded = expanded xor mask }
                            .semantics { heading(); stateDescription = state }
                            .testTag("coax-section-${section.name}")
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PanelChevron(open, MaterialTheme.colorScheme.secondary)
                        Text(stringResource(section.title), color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.titleMedium)
                    }
                    HorizontalDivider()
                }
            }
            if (open) item("${section.name}-content") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (section) {
                        CoaxGuideSection.DIMENSIONS -> CoaxGuideDimensions()
                        CoaxGuideSection.TUNE -> CoaxGuideTuning(onOpenMeasurements, onOpenFeedline)
                        else -> Unit
                    }
                    Text(stringResource(section.body), style = MaterialTheme.typography.bodyMedium)
                    when (section) {
                        CoaxGuideSection.HOW_IT_WORKS -> HelpText(R.string.coax_guide_how_velocity)
                        CoaxGuideSection.MOUNT -> HelpText(R.string.coax_guide_mount_extra)
                        CoaxGuideSection.REFERENCES -> CoaxGuideSources()
                        else -> Unit
                    }
                    if (section.illustration != null && section.caption != null) {
                        CoaxGuideIllustration(section.illustration, section.caption, 2f, caption = section.caption)
                    }
                }
            }
        }
        item("source") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalDivider()
                HelpText(R.string.coax_guide_source)
                HelpText(R.string.coax_guide_rights)
                if (onAddToProject != null) {
                    Button(onClick = onAddToProject, modifier = Modifier.fillMaxWidth().testTag("coax-guide-add-to-project")) {
                        Text(stringResource(R.string.construction_yagi_add_to_project))
                    }
                }
            }
        }
    }
}

@Composable
@DrawableRes
internal fun coaxGuideLayout(): Int =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) R.drawable.coax_guide_layout_dark
    else R.drawable.coax_guide_layout

@Composable
private fun CoaxGuideIllustration(
    @DrawableRes illustration: Int,
    @StringRes description: Int,
    aspectRatio: Float,
    @StringRes caption: Int? = null,
) {
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Image(
                painterResource(illustration),
                contentDescription = if (description == caption) null else stringResource(description),
                modifier = Modifier.fillMaxWidth().aspectRatio(aspectRatio),
            )
            if (caption != null) HelpText(caption)
        }
    }
}

@Composable
private fun CoaxGuideDimensions() {
    val labels = stringResource(R.string.coax_guide_dimension_labels).split('\n')
    val values = stringResource(R.string.coax_guide_dimension_values).split('\n')
    labels.zip(values).forEach { (label, value) ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
        HorizontalDivider()
    }
}

@Composable
private fun CoaxGuideTuning(onOpenMeasurements: (() -> Unit)?, onOpenFeedline: () -> Unit) {
    listOf(R.string.coax_guide_tune_1, R.string.coax_guide_tune_2,
        R.string.coax_guide_tune_3, R.string.coax_guide_tune_seal, R.string.coax_guide_tune_4).forEachIndexed { index, step ->
        Text("${index + 1}. ${stringResource(step)}", style = MaterialTheme.typography.bodyMedium)
    }
    CoaxGuideSmithRegions()
    HelpText(R.string.coax_guide_tune_feeder_check)
    if (onOpenMeasurements != null) {
        TextButton(onOpenMeasurements, Modifier.testTag("coax-guide-open-measurements")) {
            Text(stringResource(R.string.sweep_tool_title))
        }
    }
    TextButton(onOpenFeedline, Modifier.testTag("coax-guide-open-feedline")) {
        Text(stringResource(R.string.feedline_title))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CoaxGuideSmithRegions() {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var select433 by rememberSaveable { mutableStateOf(false) }
    var zoomed by rememberSaveable { mutableStateOf(false) }
    val disclosure = stringResource(if (expanded) R.string.jpole_expanded else R.string.jpole_collapsed)
    TextButton(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth().testTag("coax-smith-toggle").semantics {
            heading()
            stateDescription = disclosure
        },
    ) { Text(stringResource(R.string.coax_smith_title)) }
    if (expanded) {
        val legend = if (select433) R.string.coax_smith_433_note else R.string.coax_smith_145_note
        SmithPanel {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !select433, onClick = { select433 = false },
                    modifier = Modifier.testTag("coax-smith-145"),
                    label = { Text(stringResource(R.string.coax_smith_145)) },
                )
                FilterChip(
                    selected = select433, onClick = { select433 = true },
                    modifier = Modifier.testTag("coax-smith-433"),
                    label = { Text(stringResource(R.string.coax_smith_433)) },
                )
                FilterChip(
                    selected = zoomed, onClick = { zoomed = !zoomed },
                    modifier = Modifier.testTag("coax-smith-zoom"),
                    label = { Text(stringResource(R.string.coax_smith_zoom)) },
                )
            }
            SmithSwrRegionGraphic(
                minimumSwr = if (select433) null else 1.15,
                maximumSwr = if (select433) 2.5 else 1.20,
                zoomed = zoomed,
                description = stringResource(legend),
            )
            HelpText(legend)
            HelpText(R.string.coax_smith_phase)
        }
    }
}

@Composable
private fun CoaxGuideSources() {
    val context = LocalContext.current
    TextButton(onClick = { openSourceWithFeedback(context, COAX_DL2KQ_URL) }) {
        Text(stringResource(R.string.coax_guide_dl2kq_link))
    }
    TextButton(onClick = { openSourceWithFeedback(context, COAX_RADIOALERT_URL) }) {
        Text(stringResource(R.string.coax_guide_radioalert_link))
    }
}
