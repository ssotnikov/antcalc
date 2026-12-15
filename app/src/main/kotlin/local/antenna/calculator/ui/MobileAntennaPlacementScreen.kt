@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package local.antenna.calculator.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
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
    var manualBand by rememberSaveable { mutableIntStateOf(0) }
    var section by rememberSaveable { mutableIntStateOf(0) }
    val sectionStates = rememberSaveableStateHolder()
    val scroll = rememberPageScrollState()
    val scope = rememberCoroutineScope()
    var selectedByBand by rememberSaveable { mutableStateOf(IntArray(mountFrequencies.size)) }
    var levels by rememberSaveable {
        mutableStateOf(ArrayList(List(2 * mountOptions.size) { "" }))
    }
    var expanded by remember { mutableStateOf(false) }
    var markerFilter by remember { mutableStateOf<MountMarker?>(null) }
    var showSource by rememberSaveable { mutableStateOf(false) }
    val catalog = section == 1
    val band = if (catalog) 2 else manualBand.coerceIn(0, 1)
    var backup by rememberSaveable { mutableStateOf(ArrayList<String>()) }
    var demoBands by rememberSaveable { mutableStateOf(BooleanArray(2)) }
    val selected = selectedByBand[band]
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
        expanded = false
        markerFilter = null
    }
    fun enter(index: Int, value: String) {
        levels = ArrayList(levels).apply { set(currentOffset + index, value.take(16)) }
    }

    val context = LocalContext.current
    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(scroll)
            .padding(16.dp).testTag("mobile-antenna-placement"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.lab_compare), style = MaterialTheme.typography.bodyMedium)
        PrimaryTabRow(selectedTabIndex = section) {
            listOf(R.string.mount_tab_manual, R.string.mount_tab_catalog, R.string.mount_tab_nij)
                .forEachIndexed { index, label ->
                    Tab(
                        selected = section == index,
                        onClick = {
                            if (section != index) {
                                section = index
                                expanded = false
                                markerFilter = null
                                showSource = false
                                scope.launch { scroll.scrollTo(0) }
                            }
                        },
                        text = { Text(stringResource(label), textAlign = TextAlign.Center) },
                        modifier = Modifier.testTag(listOf("mount-tab-manual", "mount-band-800", "mount-tab-nij")[index]),
                    )
                }
        }
        if (section == 2) {
            sectionStates.SaveableStateProvider("nij") { NijVehiclePatterns() }
            return@Column
        }
        if (!catalog) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                mountFrequencies.take(2).forEachIndexed { index, frequency ->
                    SegmentedButton(
                        selected = band == index,
                        onClick = {
                            manualBand = index
                            expanded = false
                            markerFilter = null
                        },
                        shape = SegmentedButtonDefaults.itemShape(index, 2),
                        icon = {},
                        modifier = Modifier.testTag("mount-band-$frequency"),
                    ) { Text(stringResource(R.string.mount_frequency, frequency)) }
                }
            }
        }
        if (catalog) {
            Text(stringResource(R.string.mount_catalog_source), style = MaterialTheme.typography.titleSmall)
        } else {
            Text(
                stringResource(when {
                    reference == null -> R.string.mount_missing_reference
                    selected != 0 && parseMountLevel(selectedText) == null -> R.string.mount_missing_selected
                    else -> R.string.mount_reference_ready
                }),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Text(stringResource(if (catalog) R.string.mount_catalog_intro else R.string.mount_manual_intro))
        BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1822f / 761f).clip(RoundedCornerShape(10.dp))) {
            Image(painterResource(R.drawable.larsen_vehicle_placement), stringResource(R.string.mount_photo_alt),
                Modifier.fillMaxSize())
            val width = maxWidth
            val height = maxHeight
            val markerSize = minOf(32.dp, width * .10f)
            mountMarkers.forEachIndexed { index, marker ->
                val label = stringResource(marker.label)
                val active = selected in marker.options
                Surface(
                    modifier = Modifier.offset(width * marker.x - markerSize / 2, height * marker.y - markerSize / 2)
                        .size(markerSize).testTag("mount-marker-$index").semantics {
                            contentDescription = label
                            this.selected = active
                        },
                    shape = CircleShape,
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        if (!active) select(marker.options.first())
                        if (marker.options.size > 1) {
                            markerFilter = marker
                            expanded = true
                        }
                    },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        val measured = !catalog && marker.options.any { parseMountLevel(levels[currentOffset + it]) != null }
                        Text((index + 1).toString() + if (measured) "✓" else if (marker.options.size > 1) "⌄" else "", style = MaterialTheme.typography.labelSmall,
                            maxLines = 1)
                    }
                }
            }
        }
        val group = mountMarkers.first { selected in it.options }
        if (group.options.size > 1) {
            ToolTabs(group.options.map { if (it in 4..6) mountLabel(mountOptions[it]).substringBefore(" · ") else mountLabel(mountOptions[it]).substringAfter(" · ") },
                group.options.indexOf(selected)) { select(group.options[it]) }
        }
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = {
                markerFilter = null
                expanded = it
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = mountLabel(mountOptions[selected]),
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.mount_options)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier.fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .testTag("mount-dropdown"),
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                    markerFilter = null
                },
            ) {
                for (index in markerFilter?.options ?: mountOptions.indices.toList()) {
                    DropdownMenuItem(
                        text = { Text(mountLabel(mountOptions[index])) },
                        onClick = { select(index) },
                        modifier = Modifier.testTag("mount-option-$index").semantics {
                            this.selected = index == selected
                        },
                    )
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
                    TextButton({
                        if (backup.isEmpty()) backup = ArrayList(levels)
                        val copy = ArrayList(levels)
                        val original = ArrayList(backup)
                        for (i in mountOptions.indices) {
                            val key = currentOffset + i
                            if (demoBands[band]) copy[key] = original[key] else {
                                original[key] = levels[key]
                                val sample = mapOf(0 to -85, 2 to -86, 7 to -87, 10 to -88)[i]
                                copy[key] = sample?.let { (it + band * 4).toString() }.orEmpty()
                            }
                        }
                        if (!demoBands[band]) select(10)
                        backup = original
                        levels = copy
                        demoBands = demoBands.copyOf().apply { set(band, !get(band)) }
                    }) { Text(stringResource(if (demoBands[band]) R.string.lab_restore else R.string.lab_example)) }
                    MountLevelField(referenceText, R.string.mount_reference_level, "mount-reference") { enter(0, it) }
                    if (selected != 0) {
                        MountLevelField(selectedText, R.string.mount_selected_level, "mount-measured") { enter(selected, it) }
                    }
                }
                val result = delta(selected)
                if (result != null) {
                    Text(stringResource(R.string.mount_delta_result, mountDeltaText(result)), style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary)
                    val relativePower = if (catalog) mountOptions[selected].relativePowerPercent
                        else 100.0 * 10.0.pow(result / 10.0)
                    val percent = stringResource(R.string.mount_percent, matchingNumber(context, relativePower, 1))
                    val scale = maxOf(100.0, relativePower)
                    Text(stringResource(R.string.mount_roof_center) + " · 100%")
                    LinearProgressIndicator(progress = { (100 / scale).toFloat() }, modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.secondary)
                    Text(stringResource(R.string.mount_power_result, percent))
                    LinearProgressIndicator(progress = { (relativePower / scale).toFloat() }, modifier = Modifier.fillMaxWidth())
                } else {
                    val message = if (reference == null) R.string.mount_missing_reference else R.string.mount_missing_selected
                    Text(stringResource(message))
                }
                Text(stringResource(R.string.mount_reference_note), style = MaterialTheme.typography.bodySmall)
            }
        }
        val ranked = mountOptions.indices.mapNotNull { i ->
            (if (catalog) delta(i) else parseMountLevel(levels[currentOffset + i]))?.let { i to it }
        }.sortedByDescending { it.second }
        if (!catalog) Text(stringResource(R.string.lab_ranking, ranked.size, mountOptions.size))
        for ((i, value) in ranked) {
            TextButton({ select(i) }, Modifier.fillMaxWidth()) {
                Text(mountLabel(mountOptions[i]), Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    if (!catalog) Text(matchingNumber(context, value, 1) + " dBm")
                    delta(i)?.let { Text(mountDeltaText(it)) }
                }
            }
        }
        if (!catalog) {
            var method by rememberSaveable { mutableStateOf(false) }
            PanelButton(method, { method = !method }) { Text(stringResource(R.string.lab_method)) }
            if (method) Text(stringResource(R.string.lab_guide))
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
private fun mountDeltaText(delta: Double): String {
    val unsigned = matchingNumber(LocalContext.current, kotlin.math.abs(delta), 2)
    val prefix = when {
        delta < 0 -> "−"
        delta > 0 -> "+"
        else -> ""
    }
    return stringResource(R.string.mount_db, prefix + unsigned)
}
