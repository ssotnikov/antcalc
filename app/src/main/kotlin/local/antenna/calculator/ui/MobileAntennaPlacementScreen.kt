@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package local.antenna.calculator.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import local.antenna.calculator.core.placement.LarsenVehicleMounts
import local.antenna.calculator.core.placement.VehicleAntennaMount
import local.antenna.calculator.core.placement.VehicleMountPosition
import local.antenna.calculator.core.placement.VehicleMountType
import kotlin.math.pow

private data class MountMarker(val x: Float, val y: Float, val label: Int, val options: List<Int>)

private val mountMarkers = listOf(
    MountMarker(.393f, .421f, R.string.mount_roof_center, listOf(0, 1)),
    MountMarker(.288f, .265f, R.string.mount_roof_corner, listOf(2)),
    MountMarker(.711f, .772f, R.string.mount_hood_corner, listOf(3)),
    MountMarker(.239f, .425f, R.string.mount_rear_glass, listOf(4, 5, 6)),
    MountMarker(.127f, .425f, R.string.mount_trunk_center, listOf(7, 9)),
    MountMarker(.146f, .734f, R.string.mount_trunk_lip, listOf(8)),
    MountMarker(.155f, .169f, R.string.mount_trunk_corner, listOf(10)),
)
private val mountFrequencies = listOf(145, 430, LarsenVehicleMounts.FREQUENCY_MHZ)
private val mountOptions = LarsenVehicleMounts.options

@Composable
internal fun MobileAntennaPlacementScreen(onOpenRadiationGuide: () -> Unit) {
    var band by rememberSaveable { mutableIntStateOf(0) }
    var selectedByBand by rememberSaveable { mutableStateOf(IntArray(mountFrequencies.size)) }
    var levels by rememberSaveable {
        mutableStateOf(ArrayList(List(2 * mountOptions.size) { "" }))
    }
    var markerMenu by rememberSaveable { mutableIntStateOf(-1) }
    var showSource by rememberSaveable { mutableStateOf(false) }
    val selected = selectedByBand[band]
    val catalog = mountFrequencies[band] == LarsenVehicleMounts.FREQUENCY_MHZ
    val currentOffset = band * mountOptions.size
    val referenceText = if (catalog) "" else levels[currentOffset]
    val selectedText = if (catalog) "" else levels[currentOffset + selected]
    val reference = parseMountLevel(referenceText)
    fun delta(index: Int): Double? = if (catalog) {
        mountOptions[index].levelDifferenceDb
    } else {
        reference?.let { baseline -> parseMountLevel(levels[currentOffset + index])?.minus(baseline) }
    }
    fun select(index: Int) {
        selectedByBand = selectedByBand.copyOf().apply { set(band, index) }
        markerMenu = -1
    }
    fun enter(index: Int, value: String) {
        levels = ArrayList(levels).apply { set(currentOffset + index, value.take(16)) }
    }

    val context = LocalContext.current
    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberPageScrollState())
            .padding(16.dp).testTag("mobile-antenna-placement"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            mountFrequencies.forEachIndexed { index, frequency ->
                SegmentedButton(
                    selected = band == index,
                    onClick = { band = index; markerMenu = -1 },
                    shape = SegmentedButtonDefaults.itemShape(index, mountFrequencies.size),
                    icon = {},
                    modifier = Modifier.testTag("mount-band-$frequency"),
                ) { Text(stringResource(R.string.mount_frequency, frequency)) }
            }
        }
        Text(stringResource(if (catalog) R.string.mount_catalog_intro else R.string.mount_manual_intro))
        BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1822f / 761f).clip(RoundedCornerShape(10.dp))) {
            Image(painterResource(R.drawable.larsen_vehicle_placement), stringResource(R.string.mount_photo_alt),
                Modifier.fillMaxSize())
            val width = maxWidth
            val height = maxHeight
            val markerSize = 26.dp
            mountMarkers.forEachIndexed { index, marker ->
                val label = stringResource(marker.label)
                val active = selected in marker.options
                Surface(
                    modifier = Modifier.offset(width * marker.x - markerSize / 2, height * marker.y - markerSize / 2)
                        .size(markerSize).testTag("mount-marker-$index").semantics { contentDescription = label },
                    shape = CircleShape,
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        if (marker.options.size == 1) select(marker.options.first())
                        else markerMenu = if (markerMenu == index) -1 else index
                    },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text((index + 1).toString(), style = MaterialTheme.typography.labelSmall,
                            maxLines = 1)
                    }
                }
            }
        }
        if (markerMenu in mountMarkers.indices) {
            OutlinedCard(Modifier.fillMaxWidth()) {
                mountMarkers[markerMenu].options.forEach { index ->
                    TextButton(onClick = { select(index) }, modifier = Modifier.fillMaxWidth()) {
                        Text(mountLabel(mountOptions[index]))
                    }
                }
            }
        }
        Text(stringResource(R.string.mount_options), style = MaterialTheme.typography.titleMedium)
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            mountOptions.forEachIndexed { index, option ->
                val active = index == selected
                Surface(
                    color = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                    contentColor = if (active) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Column(Modifier.fillMaxWidth().selectable(active, role = Role.RadioButton, onClick = { select(index) })
                        .testTag("mount-option-$index").padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(mountLabel(option))
                        Text(mountDeltaText(delta(index)), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        OutlinedCard(Modifier.fillMaxWidth().testTag("mount-result")) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (catalog) stringResource(R.string.mount_catalog_source)
                    else stringResource(R.string.mount_measurement_source, mountFrequencies[band]),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(mountLabel(mountOptions[selected]), style = MaterialTheme.typography.titleMedium)
                if (!catalog) {
                    MountLevelField(referenceText, R.string.mount_reference_level, "mount-reference") { enter(0, it) }
                    if (selected != 0) {
                        MountLevelField(selectedText, R.string.mount_selected_level, "mount-measured") { enter(selected, it) }
                    }
                }
                val result = delta(selected)
                Text(stringResource(R.string.mount_delta_result, mountDeltaText(result)))
                val relativePower = result?.let { if (catalog) mountOptions[selected].relativePowerPercent else 100.0 * 10.0.pow(it / 10.0) }
                val percent = relativePower?.let {
                    stringResource(R.string.mount_percent, matchingNumber(context, it, 1))
                } ?: "—"
                Text(stringResource(R.string.mount_power_result, percent))
                if (result == null) Text(stringResource(R.string.mount_missing_input))
                Text(stringResource(R.string.mount_reference_note), style = MaterialTheme.typography.bodySmall)
            }
        }
        if (catalog) LarsenInstallationGuides(onOpenRadiationGuide)
        TextButton(onClick = { showSource = !showSource }) {
            Text(stringResource(if (showSource) R.string.mount_hide_source else R.string.mount_show_source))
        }
        if (showSource) {
            Text(stringResource(if (catalog) R.string.mount_catalog_limits else R.string.mount_measurement_limits))
            if (!catalog) Text(stringResource(R.string.mount_ground_plane))
            WebLinkButton(onClick = { openSourceWithFeedback(context, LarsenVehicleMounts.SOURCE_URL) }) {
                Text(stringResource(R.string.mount_catalog_link))
            }
        }
    }
}

private val mountLevelPattern = Regex("""[+-]?(?:\d+(?:[.,]\d+)?|[.,]\d+)""")

private fun parseMountLevel(text: String): Double? {
    val value = text.trim().replace('−', '-')
    if (!mountLevelPattern.matches(value)) return null
    return value.replace(',', '.').toDoubleOrNull()?.takeIf { it in -200.0..0.0 }
}

@Composable
private fun MountLevelField(value: String, label: Int, tag: String, onChange: (String) -> Unit) {
    val invalid = value.isNotBlank() && parseMountLevel(value) == null
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().testTag(tag),
        singleLine = true,
        label = { Text(stringResource(label)) },
        isError = invalid,
        supportingText = if (invalid) {{ Text(stringResource(R.string.mount_level_error)) }} else null,
    )
}

@Composable
private fun mountLabel(option: VehicleAntennaMount): String {
    val position = when (option.position) {
        VehicleMountPosition.ROOF_CENTER -> R.string.mount_roof_center
        VehicleMountPosition.ROOF_CORNER -> R.string.mount_roof_corner
        VehicleMountPosition.HOOD_CORNER -> R.string.mount_hood_corner
        VehicleMountPosition.REAR_GLASS_UPPER -> R.string.mount_glass_upper
        VehicleMountPosition.REAR_GLASS_MIDDLE -> R.string.mount_glass_middle
        VehicleMountPosition.REAR_GLASS_LOWER -> R.string.mount_glass_lower
        VehicleMountPosition.TRUNK_CENTER -> R.string.mount_trunk_center
        VehicleMountPosition.TRUNK -> R.string.mount_trunk
        VehicleMountPosition.TRUNK_CORNER -> R.string.mount_trunk_corner
    }
    val type = when (option.type) {
        VehicleMountType.PERMANENT -> R.string.mount_permanent
        VehicleMountType.MAGNETIC -> R.string.mount_magnetic
        VehicleMountType.ON_GLASS -> R.string.mount_on_glass
        VehicleMountType.TRUNK_LIP -> R.string.mount_trunk_lip
    }
    return stringResource(R.string.mount_option_label, stringResource(position), stringResource(type))
}

@Composable
private fun mountDeltaText(delta: Double?): String {
    if (delta == null) return "—"
    val unsigned = matchingNumber(LocalContext.current, kotlin.math.abs(delta), 2)
    val prefix = when {
        delta < 0 -> "−"
        delta > 0 -> "+"
        else -> ""
    }
    return stringResource(R.string.mount_db, prefix + unsigned)
}
