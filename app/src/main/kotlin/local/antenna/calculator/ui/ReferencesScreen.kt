package local.antenna.calculator.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import local.antenna.calculator.R
import local.antenna.calculator.state.AppLanguage

@Composable
internal fun ReferencesScreen(language: AppLanguage) {
    val scroll = rememberPageScrollState()
    val scope = rememberCoroutineScope()
    val sections = remember(language) { visibleReferenceGroups(language) }
    val contents = remember(sections) {
        listOf(R.string.cantenna_sources, R.string.hb9cv_sources_heading, R.string.moxon_title) + sections.map { it.title }
    }
    val sectionOffsets = remember { mutableMapOf<Int, Int>() }
    val recordOffset: (Int, Int) -> Unit = { title, offset -> sectionOffsets[title] = offset }
    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().cardListBounce(scroll.isScrollInProgress)
            .verticalScroll(scroll, overscrollEffect = null)
            .padding(20.dp).testTag("references-screen"),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        ReferencesContents(contents) { title ->
            sectionOffsets[title]?.let { offset ->
                scope.launch { scroll.animateScrollTo(offset.coerceIn(0, scroll.maxValue)) }
            }
        }
        HelpText(R.string.materials_note)
        ReferenceSection(R.string.cantenna_sources, recordOffset) {
            CantennaSource.entries.forEach { source ->
                ReferenceCard(
                    id = "cantenna-${source.name.lowercase()}",
                    title = stringResource(source.title), publisher = source.author, url = source.url,
                    summary = additionalReferenceSummaries.getValue(source.url),
                    terms = source.terms, termsUrl = source.termsUrl,
                )
            }
        }
        ReferenceSection(R.string.hb9cv_sources_heading, recordOffset) {
            hb9cvReferenceSources.forEach { source ->
                ReferenceCard(
                    id = "hb9cv-${source.name.lowercase()}",
                    title = stringResource(source.title), publisher = stringResource(source.author), url = source.url,
                    summary = additionalReferenceSummaries.getValue(source.url), terms = source.terms,
                )
            }
        }
        ReferenceSection(R.string.moxon_title, recordOffset) {
            MoxonSource.entries.forEach { source ->
                ReferenceCard(
                    id = "moxon-${source.name.lowercase()}",
                    title = source.title, publisher = source.author, url = source.url,
                    summary = additionalReferenceSummaries.getValue(source.url), terms = source.terms,
                )
            }
        }
        sections.forEach { group ->
            ReferenceSection(group.title, recordOffset) {
                if (group.title == R.string.slim_jim_title) {
                    listOf(
                        Triple(R.string.slim_jim_ok1ike_source, "OK1IKE", SLIM_JIM_OK1IKE_URL),
                        Triple(R.string.jpole_ok1ike_hb9acc, "Max Rüegger (HB9ACC)", OK1IKE_HB9ACC_URL),
                        Triple(R.string.slim_jim_sv1jrf_source, "SV1JRF / 5B4AMD", SLIM_JIM_SV1JRF_URL),
                    ).forEachIndexed { index, (title, author, url) ->
                        ReferenceCard(
                            id = "slim-jim-additional-$index", title = stringResource(title),
                            publisher = author, url = url, summary = additionalReferenceSummaries.getValue(url),
                        )
                    }
                }
                group.materials.forEachIndexed { index, material ->
                    material.subsection?.takeIf { it != group.materials.getOrNull(index - 1)?.subsection }?.let { subsection ->
                        ReferenceSectionHeading(subsection)
                    }
                    ReferenceCard(material)
                }
            }
        }
    }
}

private fun visibleReferenceGroups(language: AppLanguage): List<ReferenceGroup> =
    referenceGroups.mapNotNull { group ->
        val eligible = group.materials.filter { !it.interfaceLanguageOnly || it.language == language }
        val materials = when {
            group.interfaceLanguageOnly || (language == AppLanguage.ENGLISH && !group.showAllSourceLanguages) ->
                eligible.filter { it.language == language }
            group.preferRussianSources -> eligible.sortedBy { it.language != AppLanguage.RUSSIAN }
            else -> eligible
        }
        group.copy(materials = materials).takeIf { materials.isNotEmpty() }
    }

@Composable
private fun ReferencesContents(titles: List<Int>, onSectionClick: (Int) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(true) }
    val rows = remember(titles) { titles.chunked(2) }
    Surface(
        Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column {
            PanelButton(
                expanded = expanded,
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth().testTag("references-contents-toggle").semantics { heading() },
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(
                    stringResource(R.string.references_contents),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            if (expanded) {
                Column(Modifier.padding(start = 10.dp, end = 10.dp, bottom = 8.dp)) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { title ->
                                Box(
                                    Modifier.weight(1f).heightIn(min = 48.dp)
                                        .testTag("references-contents-$title")
                                        .clickable(role = Role.Button) { onSectionClick(title) }
                                        .padding(horizontal = 6.dp, vertical = 5.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    Text(
                                        stringResource(title),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReferenceSection(
    @StringRes title: Int,
    recordOffset: (Int, Int) -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.onPlaced { recordOffset(title, it.positionInParent().y.roundToInt()) },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ReferenceSectionHeading(title)
        content()
    }
}

@Composable
private fun ReferenceSectionHeading(title: Int) {
    Text(stringResource(title), color = MaterialTheme.colorScheme.secondary,
        style = MaterialTheme.typography.titleLarge, modifier = Modifier.testTag("references-heading-$title").semantics { heading() })
}

@Composable
private fun ReferenceCard(material: TechnicalReference) {
    ReferenceCard(
        id = material.id, title = stringResource(material.title), publisher = material.publisher,
        url = stringResource(material.address), section = material.section,
        summary = ReferenceSummary(
            material.description,
            material.sourceLanguageLabel ?: if (material.language == AppLanguage.RUSSIAN)
                R.string.references_language_ru else R.string.references_language_en,
        ),
    )
}

@Composable
private fun ReferenceCard(
    id: String,
    title: String,
    publisher: String,
    url: String,
    summary: ReferenceSummary,
    section: String? = null,
    terms: Int? = null,
    termsUrl: String? = null,
) {
    val context = LocalContext.current
    val language = summary.language?.let { stringResource(it) }
    OutlinedCard(
        onClick = { openSourceWithFeedback(context, url) },
        modifier = Modifier.fillMaxWidth().testTag("source-$id"),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SelectableText(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            SelectableText(
                listOfNotNull(publisher, language, section).joinToString(" · "),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HelpText(summary.description)
            terms?.let { HelpText(it) }
            termsUrl?.let { address ->
                WebLinkButton(onClick = { openSourceWithFeedback(context, address) }, showGlobe = false) {
                    Text(stringResource(R.string.cantenna_source_terms, publisher))
                }
            }
        }
    }
}
