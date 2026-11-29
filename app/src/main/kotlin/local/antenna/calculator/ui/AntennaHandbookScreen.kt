package local.antenna.calculator.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R

private val families = listOf(
    R.string.handbook_all_families, R.string.handbook_wire, R.string.handbook_vertical,
    R.string.handbook_loop, R.string.handbook_directional, R.string.handbook_broadband, R.string.handbook_special,
)
private val bands = listOf(R.string.handbook_all_bands, R.string.handbook_hf, R.string.handbook_vhf, R.string.handbook_uhf)
private val uses = listOf(R.string.handbook_all_uses, R.string.handbook_receive, R.string.handbook_transmit, R.string.handbook_mobile)

@Composable
internal fun AntennaHandbookScreen(onOpenDipole: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var family by rememberSaveable { mutableIntStateOf(0) }
    var band by rememberSaveable { mutableIntStateOf(0) }
    var use by rememberSaveable { mutableIntStateOf(0) }
    val dipole = stringResource(R.string.antenna_handbook_dipole_title)
    val dipoleSearch = stringResource(R.string.handbook_dipole_search)
    val match = (family == 0 || families[family] == R.string.handbook_wire) &&
        use != uses.lastIndex &&
        (dipole.contains(query.trim(), ignoreCase = true) || dipoleSearch.contains(query.trim(), ignoreCase = true))

    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberPageScrollState())
            .padding(20.dp).testTag("antenna-handbook"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProjectSearchField(
            query = query,
            onQueryChange = { query = it },
            label = R.string.handbook_search,
            modifier = Modifier.fillMaxWidth().testTag("handbook-search"),
            maxLength = 32,
        )
        HandbookFilter(R.string.handbook_family, families, family) { family = it }
        HandbookFilter(R.string.handbook_band, bands, band) { band = it }
        HandbookFilter(R.string.handbook_use, uses, use) { use = it }
        if (match) {
            Surface(
                onClick = onOpenDipole,
                modifier = Modifier.fillMaxWidth().testTag("handbook-open-dipole"),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(dipole, style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.handbook_dipole_summary), style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            Text(stringResource(R.string.handbook_no_results), modifier = Modifier.testTag("handbook-empty"))
        }
    }
}

@Composable
private fun HandbookFilter(label: Int, options: List<Int>, selected: Int, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(options[selected]))
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEachIndexed { index, option ->
                    DropdownMenuItem(text = { Text(stringResource(option)) }, onClick = {
                        onSelect(index)
                        expanded = false
                    })
                }
            }
        }
    }
}

@Composable
internal fun HandbookDipoleScreen(onOpenSizing: () -> Unit) {
    var showSources by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberPageScrollState())
            .padding(20.dp).testTag("handbook-dipole"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.handbook_dipole_illustration),
            contentDescription = stringResource(R.string.handbook_dipole_illustration_description),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(2f).clip(MaterialTheme.shapes.large)
                .testTag("handbook-dipole-illustration"),
        )
        Text(stringResource(R.string.handbook_dipole_intro))
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                HandbookSection(R.string.handbook_layout) {
                    AntennaDiagram(dipole = true)
                    Text(stringResource(R.string.handbook_dipole_feed))
                }
                HandbookSection(R.string.handbook_dimensions) {
                    Text(stringResource(R.string.handbook_dipole_dimensions))
                    Text(stringResource(R.string.handbook_dipole_example))
                }
                HandbookSection(R.string.handbook_pattern) {
                    DipoleAzimuthPattern()
                    Text(stringResource(R.string.handbook_dipole_pattern))
                }
                HandbookSection(R.string.handbook_assembly) {
                    Text(stringResource(R.string.handbook_dipole_step_one))
                    Text(stringResource(R.string.handbook_dipole_step_two))
                    Text(stringResource(R.string.handbook_dipole_step_three))
                }
                HandbookSection(R.string.handbook_limits) {
                    Text(stringResource(R.string.handbook_dipole_limits))
                    Text(stringResource(R.string.handbook_dipole_swr))
                }
            }
        }
        Button(onClick = onOpenSizing, modifier = Modifier.fillMaxWidth().testTag("handbook-open-sizing")) {
            Text(stringResource(R.string.handbook_open_sizing))
        }
        OutlinedButton(
            onClick = { showSources = !showSources },
            modifier = Modifier.fillMaxWidth().testTag("handbook-toggle-sources"),
        ) {
            Text(stringResource(if (showSources) R.string.handbook_hide_sources else R.string.references_title))
        }
        if (showSources) {
            Text(stringResource(R.string.handbook_rothammel), modifier = Modifier.testTag("handbook-book-source"))
            Text(stringResource(R.string.handbook_dipole_pages))
            Text(stringResource(R.string.handbook_dipole_wikipedia))
        }
    }
}

@Composable
private fun HandbookSection(title: Int, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        content()
    }
}

@Composable
private fun DipoleAzimuthPattern() {
    val axis = MaterialTheme.colorScheme.outline
    val curve = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(128.dp)) {
        val centre = this.center
        val radius = minOf(size.width * .35f, size.height * .43f)
        val width = radius * .72f
        drawLine(axis, Offset(centre.x - radius, centre.y), Offset(centre.x + radius, centre.y))
        drawLine(axis, Offset(centre.x, centre.y - radius), Offset(centre.x, centre.y + radius))
        val path = Path().apply {
            moveTo(centre.x, centre.y)
            cubicTo(centre.x - width, centre.y - radius, centre.x + width, centre.y - radius, centre.x, centre.y)
            cubicTo(centre.x - width, centre.y + radius, centre.x + width, centre.y + radius, centre.x, centre.y)
        }
        drawPath(path, curve, style = Stroke(2.dp.toPx()))
    }
}
