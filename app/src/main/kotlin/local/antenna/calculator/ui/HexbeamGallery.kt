package local.antenna.calculator.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R

@Composable
internal fun HexbeamGallery() {
    var side by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val antenna = HandbookAntenna.HEXBEAM
    val artwork = if (side) R.drawable.handbook_hexbeam_side_illustration else antenna.artwork
    val description = stringResource(if (side) R.string.handbook_hexbeam_side_illustration_description else antenna.description)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.5f).clip(MaterialTheme.shapes.large)
            .testTag("handbook-hexbeam-illustration")
            .clickable(onClickLabel = stringResource(R.string.handbook_open_artwork), role = Role.Button) {
                expanded = true
            }) {
            Image(painterResource(artwork), description, Modifier.matchParentSize(), contentScale = ContentScale.Fit)
            Image(painterResource(R.drawable.ic_zoom_in), null, Modifier.align(Alignment.BottomEnd).padding(12.dp))
        }
        HexbeamViews(side, "handbook") { side = it }
        Text(stringResource(R.string.handbook_hexbeam_caption),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (expanded) {
        FullscreenImage(ImageBitmap.imageResource(artwork), description, { expanded = false },
            stringResource(antenna.title)) {
            HexbeamViews(side, "fullscreen") { side = it }
        }
    }
}

@Composable
private fun HexbeamViews(side: Boolean, prefix: String, onSelect: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (isSide in listOf(false, true)) {
            val active = side == isSide
            val label = if (isSide) R.string.handbook_hexbeam_side_view else R.string.handbook_hexbeam_top_view
            val image = if (isSide) R.drawable.handbook_hexbeam_side_illustration else HandbookAntenna.HEXBEAM.artwork
            Surface(
                modifier = Modifier.weight(1f).clip(MaterialTheme.shapes.medium)
                    .testTag("$prefix-hexbeam-" + if (isSide) "side" else "top")
                    .selectable(active, role = Role.RadioButton) { onSelect(isSide) },
                color = if (active) colors.secondaryContainer else colors.surfaceContainerLow,
            ) {
                Row(Modifier.heightIn(min = 48.dp).padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(image), null, Modifier.size(45.dp, 30.dp).clip(MaterialTheme.shapes.small))
                    Text(stringResource(label), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
