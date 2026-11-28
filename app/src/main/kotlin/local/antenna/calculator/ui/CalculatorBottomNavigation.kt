package local.antenna.calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import local.antenna.calculator.R
import local.antenna.calculator.state.Section

@Composable
internal fun CalculatorBottomNavigation(current: Section, onSelect: (Section) -> Unit) {
    val insets = NavigationBarDefaults.windowInsets
    val padding = insets.asPaddingValues()
    val direction = LocalLayoutDirection.current
    val density = LocalDensity.current
    val style = MaterialTheme.typography.labelMedium
    val measure = rememberTextMeasurer()
    val labels = Section.entries.map { section ->
        stringResource(when (section) {
            Section.SIZING -> R.string.sizes
            Section.TRIMMING -> R.string.trimming
            Section.TOOLS -> R.string.tools
        })
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val inside = maxWidth - padding.calculateLeftPadding(direction) - padding.calculateRightPadding(direction)
        val labelWidth = with(density) { (inside / labels.size - 12.dp).roundToPx().coerceAtLeast(0) }
        val fullLabelHeight = remember(labels, labelWidth, style, measure) {
            val bold = style.copy(fontWeight = FontWeight.Bold)
            val layouts = labels.map { label ->
                measure.measure(label, bold, maxLines = 2, constraints = Constraints(maxWidth = labelWidth))
            }
            val wrapsInsideWord = labels.any { label ->
                label.split(' ').any { measure.measure(it, bold, softWrap = false).size.width > labelWidth }
            }
            if (wrapsInsideWord || layouts.any { it.hasVisualOverflow }) null else layouts.maxOf { it.size.height }
        }

        if (fullLabelHeight == null) {
            var tooltipSection by remember(labels, current) { mutableStateOf<Section?>(null) }
            LaunchedEffect(tooltipSection) {
                if (tooltipSection != null) {
                    delay(2200)
                    tooltipSection = null
                }
            }
            Row(
                Modifier.fillMaxWidth().background(NavigationBarDefaults.containerColor)
                    .windowInsetsPadding(insets).height(64.dp).selectableGroup().testTag("bottom-navigation"),
            ) {
                Section.entries.forEachIndexed { index, section ->
                    CompactNavigationTab(
                        section = section,
                        label = labels[index],
                        isSelected = current == section,
                        showTooltip = tooltipSection == section,
                        onTooltipRequest = { show ->
                            if (show) tooltipSection = section
                            else if (tooltipSection == section) tooltipSection = null
                        },
                        onClick = {
                            tooltipSection = null
                            onSelect(section)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            val height = maxOf(80.dp, with(density) { fullLabelHeight.toDp() } + 48.dp)
            NavigationBar(Modifier.heightIn(min = height + padding.calculateBottomPadding()).testTag("bottom-navigation")) {
                Section.entries.forEachIndexed { index, section ->
                    NavigationBarItem(
                        selected = current == section,
                        onClick = { onSelect(section) },
                        icon = { NavigationSectionIcon(section) },
                        label = { Text(labels[index], maxLines = 2) },
                        modifier = Modifier.testTag("nav-" + section.name),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompactNavigationTab(
    section: Section,
    label: String,
    isSelected: Boolean,
    showTooltip: Boolean,
    onTooltipRequest: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier.fillMaxHeight()
            .onFocusChanged { onTooltipRequest(it.isFocused) }
            .combinedClickable(
                role = Role.Tab,
                onClick = onClick,
                onLongClick = { onTooltipRequest(true) },
            )
            .semantics {
                contentDescription = label
                selected = isSelected
            }
            .testTag("nav-" + section.name),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(width = 56.dp, height = 32.dp).background(
                if (isSelected) colors.secondaryContainer else Color.Transparent,
                MaterialTheme.shapes.extraLarge,
            ),
            contentAlignment = Alignment.Center,
        ) {
            NavigationSectionIcon(section, if (isSelected) colors.onSecondaryContainer else colors.onSurfaceVariant)
        }
        if (showTooltip) {
            Popup(
                popupPositionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                properties = PopupProperties(focusable = false, dismissOnBackPress = false, dismissOnClickOutside = false),
            ) {
                Surface(
                    modifier = Modifier.widthIn(max = 240.dp),
                    shape = MaterialTheme.shapes.small,
                    color = colors.inverseSurface,
                    contentColor = colors.inverseOnSurface,
                ) {
                    Text(label, Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun NavigationSectionIcon(section: Section, tint: Color = LocalContentColor.current) {
    val icon = when (section) {
        Section.SIZING -> R.drawable.ic_wavelength
        Section.TRIMMING -> R.drawable.ic_delta
        Section.TOOLS -> R.drawable.ic_menu
    }
    Icon(
        painterResource(icon),
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(24.dp).rotate(if (section == Section.TOOLS) 90f else 0f),
    )
}
