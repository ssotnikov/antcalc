package local.antenna.calculator.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.selection.SelectionContainer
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R

private val families = listOf(
    R.string.handbook_all_families, R.string.handbook_wire, R.string.handbook_vertical,
    R.string.handbook_loop, R.string.handbook_directional, R.string.handbook_broadband, R.string.handbook_special,
)
private val bands = listOf(R.string.handbook_all_bands, R.string.handbook_hf, R.string.handbook_vhf, R.string.handbook_uhf)
private val uses = listOf(R.string.handbook_all_uses, R.string.handbook_receive, R.string.handbook_transmit, R.string.handbook_mobile)

private const val DIPOLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Dipole_antenna#Impedance_of_dipoles_of_various_lengths"
private const val GROUND_PLANE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Monopole_antenna#Ground_plane"
private const val NIJ_ANTENNA_GUIDE = "https://www.ojp.gov/pdffiles1/nij/185030.pdf"
internal val handbookSourceAddresses = setOf(DIPOLE_WIKIPEDIA, GROUND_PLANE_WIKIPEDIA, NIJ_ANTENNA_GUIDE)

internal enum class HandbookAntenna(
    val id: String,
    val title: Int,
    val family: Int,
    val search: Int,
    val summary: Int,
    val artwork: Int,
    val description: Int,
    val intro: Int,
) {
    DIPOLE("dipole", R.string.antenna_handbook_dipole_title, R.string.handbook_wire,
        R.string.handbook_dipole_search, R.string.handbook_dipole_summary, R.drawable.handbook_dipole_illustration,
        R.string.handbook_dipole_illustration_description, R.string.handbook_dipole_intro),
    GROUND_PLANE("ground-plane", R.string.handbook_ground_plane_title, R.string.handbook_vertical,
        R.string.handbook_ground_plane_search, R.string.handbook_gp_summary, R.drawable.handbook_ground_plane_illustration,
        R.string.handbook_gp_illustration_description, R.string.handbook_gp_intro),
}

@Composable
internal fun AntennaHandbookScreen(onOpenDipole: () -> Unit, onOpenGroundPlane: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var family by rememberSaveable { mutableIntStateOf(0) }
    var band by rememberSaveable { mutableIntStateOf(0) }
    var use by rememberSaveable { mutableIntStateOf(0) }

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
        var anyMatch = false
        val searchQuery = query.trim()
        for (antenna in HandbookAntenna.entries) {
            val title = stringResource(antenna.title)
            val aliases = stringResource(antenna.search)
            if ((family != 0 && families[family] != antenna.family) || use == uses.lastIndex ||
                !(title.contains(searchQuery, ignoreCase = true) || aliases.contains(searchQuery, ignoreCase = true))) continue
            anyMatch = true
            Surface(
                onClick = if (antenna == HandbookAntenna.DIPOLE) onOpenDipole else onOpenGroundPlane,
                modifier = Modifier.fillMaxWidth().testTag("handbook-open-${antenna.id}"),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(antenna.summary), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (!anyMatch) {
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
internal fun HandbookCardScreen(antenna: HandbookAntenna, onOpenCalculator: () -> Unit) {
    var showArtwork by rememberSaveable { mutableStateOf(false) }
    val title = stringResource(antenna.title)
    val description = stringResource(antenna.description)
    val dipole = antenna == HandbookAntenna.DIPOLE
    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberPageScrollState())
            .padding(20.dp).testTag("handbook-${antenna.id}"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Image(
            painter = painterResource(antenna.artwork),
            contentDescription = description,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(if (dipole) 2f else 1.5f)
                .clip(MaterialTheme.shapes.large).testTag("handbook-${antenna.id}-illustration")
                .clickable(
                    onClickLabel = stringResource(R.string.handbook_open_artwork),
                    role = Role.Button,
                    onClick = { showArtwork = true },
                ),
        )
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(antenna.intro))
                HandbookFacts(dipole)
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        if (dipole) DipoleHandbookDetails() else GroundPlaneHandbookDetails()
                    }
                }
            }
        }
        Button(onClick = onOpenCalculator, modifier = Modifier.fillMaxWidth().testTag("handbook-open-sizing")) {
            Text(stringResource(R.string.handbook_open_sizing))
        }
        SelectionContainer {
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.references_title), style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() })
                    val pages = if (dipole) R.string.handbook_dipole_pages else R.string.handbook_gp_pages
                    Text(stringResource(R.string.handbook_rothammel) + "\n" + stringResource(pages),
                        modifier = Modifier.testTag("handbook-book-source"))
                    HandbookSourceLink(
                        if (dipole) R.string.handbook_dipole_wikipedia else R.string.handbook_gp_wikipedia,
                        if (dipole) DIPOLE_WIKIPEDIA else GROUND_PLANE_WIKIPEDIA,
                        "handbook-wikipedia",
                    )
                    if (!dipole) HandbookSourceLink(R.string.handbook_gp_nij, NIJ_ANTENNA_GUIDE, "handbook-nij")
                }
            }
        }
    }
    if (showArtwork) {
        FullscreenImage(ImageBitmap.imageResource(antenna.artwork), description, { showArtwork = false }, title)
    }
}

@Composable
private fun HandbookSourceLink(label: Int, url: String, tag: String) {
    val context = LocalContext.current
    val color = MaterialTheme.colorScheme.primary
    val text = stringResource(label)
    Text(buildAnnotatedString {
        appendWebLink(text, url, color, showIcon = false) { openSourceWithFeedback(context, url) }
    }, modifier = Modifier.testTag(tag))
}

@Composable
private fun HandbookFacts(dipole: Boolean) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(if (dipole) R.string.handbook_dipole_scenarios else R.string.handbook_gp_scenarios))
            HandbookSection(R.string.handbook_frequencies) {
                Text(stringResource(if (dipole) R.string.handbook_dipole_frequencies else R.string.handbook_gp_frequencies))
            }
            Text(stringResource(R.string.handbook_advantages) + " " +
                stringResource(if (dipole) R.string.handbook_dipole_advantages else R.string.handbook_gp_advantages))
            Text(stringResource(R.string.handbook_drawbacks) + " " +
                stringResource(if (dipole) R.string.handbook_dipole_drawbacks else R.string.handbook_gp_drawbacks))
        }
    }
}

@Composable
private fun DipoleHandbookDetails() {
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

@Composable
private fun GroundPlaneHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        val label = stringResource(R.string.handbook_gp_geometry)
        val conductor = MaterialTheme.colorScheme.primary
        val feedline = MaterialTheme.colorScheme.outline
        Canvas(Modifier.fillMaxWidth().height(110.dp).semantics { contentDescription = label }) {
            val feed = Offset(center.x, size.height * .52f)
            drawLine(conductor, feed, Offset(feed.x, size.height * .12f), 3.dp.toPx())
            for (delta in listOf(-.39f, -.19f, .19f, .39f)) {
                val endY = if (kotlin.math.abs(delta) > .3f) .85f else .95f
                drawLine(conductor, feed, Offset(feed.x + size.width * delta, size.height * endY), 2.dp.toPx())
            }
            drawLine(feedline, feed, Offset(feed.x, size.height * .96f), 1.dp.toPx())
            drawCircle(conductor, 4.dp.toPx(), feed)
        }
        Text(label)
        Text(stringResource(R.string.handbook_gp_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_gp_dimensions))
        Text(stringResource(R.string.handbook_gp_example))
    }
    HandbookSection(R.string.handbook_pattern) {
        val outline = MaterialTheme.colorScheme.outline
        val curve = MaterialTheme.colorScheme.primary
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val radius = minOf(size.width * .38f, size.height * .4f)
            val horizontal = Offset(radius * 1.18f, 0f)
            val vertical = Offset(0f, radius * 1.18f)
            drawLine(outline, center - horizontal, center + horizontal)
            drawLine(outline, center - vertical, center + vertical)
            drawCircle(curve, radius, center, style = Stroke(2.dp.toPx()))
        }
        Text(stringResource(R.string.handbook_gp_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text(stringResource(R.string.handbook_gp_step_one))
        Text(stringResource(R.string.handbook_gp_step_two))
        Text(stringResource(R.string.handbook_gp_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_gp_limits))
        Text(stringResource(R.string.handbook_gp_practical))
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
