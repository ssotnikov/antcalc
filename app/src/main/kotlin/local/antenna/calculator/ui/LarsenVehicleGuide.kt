package local.antenna.calculator.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R

internal const val LARSEN_PATTERN_SOURCE =
    "https://www.repeater-builder.com/antenna/pdf/larsen-mobile-antennas.pdf#page=1"

private val larsenMounts = listOf(
    R.string.mount_guide_permanent to R.string.mount_guide_permanent_body,
    R.string.mount_guide_magnetic to R.string.mount_guide_magnetic_body,
    R.string.mount_guide_trunk to R.string.mount_guide_trunk_body,
    R.string.mount_guide_mirror to R.string.mount_guide_mirror_body,
    R.string.mount_guide_glass to R.string.mount_guide_glass_body,
)

@Composable
internal fun LarsenInstallationGuides(onOpenRadiationGuide: () -> Unit) {
    LarsenDisclosure(R.string.mount_guide_mounting, "mount-guide-mounting") {
        for ((title, description) in larsenMounts) {
            Column {
                Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(description), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
    LarsenDisclosure(R.string.mount_guide_roof, "mount-guide-roof") {
        Text(stringResource(R.string.mount_guide_roof_body))
        Text(stringResource(R.string.mount_ground_plane))
    }
    TextButton(onClick = onOpenRadiationGuide, modifier = Modifier.testTag("mount-open-radiation-guide")) {
        Text(stringResource(R.string.mount_pattern_title))
    }
}

@Composable
private fun LarsenDisclosure(@StringRes label: Int, tag: String, content: @Composable () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PanelButton(expanded, { expanded = !expanded }, Modifier.testTag(tag)) {
            Text(stringResource(label))
        }
        if (expanded) content()
    }
}

@Composable
internal fun VehicleRadiationGuide() {
    val context = LocalContext.current
    Column(
        modifier = Modifier.testTag("handbook-vehicle-radiation-guide"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(R.string.mount_pattern_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(stringResource(R.string.mount_pattern_intro))
        VehicleElevationSketch(
            R.string.mount_pattern_whip,
            R.string.mount_pattern_whip_body,
            R.drawable.vehicle_elevation_whip,
        )
        VehicleElevationSketch(
            R.string.mount_pattern_collinear,
            R.string.mount_pattern_collinear_body,
            R.drawable.vehicle_elevation_collinear,
        )
        Text(stringResource(R.string.mount_pattern_limits), style = MaterialTheme.typography.bodyMedium)
        WebLinkButton(onClick = { openSourceWithFeedback(context, LARSEN_PATTERN_SOURCE) }) {
            Text(stringResource(R.string.mount_pattern_source))
        }
    }
}

@Composable
private fun VehicleElevationSketch(
    @StringRes label: Int,
    @StringRes description: Int,
    @DrawableRes artwork: Int,
) {
    Column {
        Text(stringResource(label), style = MaterialTheme.typography.titleSmall)
        Image(
            painterResource(artwork),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(100.dp),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
        )
        Text(
            stringResource(R.string.mount_pattern_horizon),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(stringResource(description), style = MaterialTheme.typography.bodyMedium)
    }
}
