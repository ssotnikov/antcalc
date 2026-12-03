package local.antenna.calculator.ui

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import java.io.IOException
import java.io.Serializable
import java.util.UUID
import kotlinx.coroutines.launch
import local.antenna.calculator.CalculatorApplication
import local.antenna.calculator.R
import local.antenna.calculator.update.rememberUpdateMenuActions
import local.antenna.calculator.core.trimming.AntennaType
import local.antenna.calculator.journal.JournalPage
import local.antenna.calculator.journal.JournalScreen
import local.antenna.calculator.journal.JournalViewModel
import local.antenna.calculator.journal.invertedVSnapshot
import local.antenna.calculator.journal.groundPlaneSnapshot
import local.antenna.calculator.journal.fullWaveLoopSnapshot
import local.antenna.calculator.state.*
import local.antenna.calculator.journal.ProjectForm
import local.antenna.calculator.measurements.MeasurementScreen
import local.antenna.calculator.measurements.MeasurementViewModel
import local.antenna.calculator.measurements.SwrBandwidthScreen
import local.antenna.calculator.core.TrapDipole.Band
import local.antenna.calculator.core.layout.LoopShape

// Keep ABOUT as the persisted route identifier for Help.
internal enum class Page { CALCULATOR, MATCHING, SMITH_CHART, CABLE, FEEDLINE, INVERTED_V, GROUND_PLANE, FULL_WAVE_LOOP, J_POLE, SLIM_JIM, MOXON, HB9CV, YAGI_CALCULATOR, TRANSFER_TYPE, TRANSFER_PICKER, TRANSFER_NEW, SETTINGS, ABOUT, REFERENCES, LICENSES, JOURNAL, ANTENNA_PARAMETER_TOOLS, ANTENNA_CONSTRUCTION, CONSTRUCTION_YAGI, CONSTRUCTION_COAX_DIPOLE, ADDITIONAL_TOOLS, UNIT_CONVERTER, MEASUREMENTS, SWR_BANDWIDTH, CANTENNA, HALO_CB, TRAP_DIPOLE, YAGI_SCALING, YAGI_SEGMENTATION, USER_GUIDE, L_NETWORK, ANTENNA_HANDBOOK, HANDBOOK_DIPOLE, HANDBOOK_SIZING, HANDBOOK_GROUND_PLANE, HANDBOOK_J_POLE, HANDBOOK_SLIM_JIM, HANDBOOK_QUAD, HANDBOOK_DELTA, HANDBOOK_HB9CV, HANDBOOK_YAGI, HANDBOOK_INVERTED_V, HANDBOOK_MOXON, HANDBOOK_HALO, HANDBOOK_TRAP, HANDBOOK_CANTENNA, HANDBOOK_DISCONE, HANDBOOK_FOLDED, HANDBOOK_G5RV, HANDBOOK_ZS6BKW, HANDBOOK_LPDA, HANDBOOK_BICONICAL, HANDBOOK_T2FD, HANDBOOK_RHOMBIC, HANDBOOK_BEVERAGE, HANDBOOK_SMALL_LOOP, HANDBOOK_TURNSTILE, HANDBOOK_AXIAL_HELIX, HANDBOOK_QUAGI, HANDBOOK_DOUBLE_QUAD, HANDBOOK_DIRECTIONAL_DELTA, HANDBOOK_BIG_WHEEL, HANDBOOK_BATWING, HANDBOOK_ALFORD, HANDBOOK_MALTESE_CROSS, HANDBOOK_PAIRED_HELIX, HANDBOOK_DL7QZ, HANDBOOK_BOW_TIE, HANDBOOK_ROD_FAN, HANDBOOK_ANGLED_PLANAR, HANDBOOK_FLAT_REFLECTOR, HANDBOOK_STACKED_REFLECTOR, HANDBOOK_CORNER_REFLECTOR, HANDBOOK_LONG_BACKFIRE, HANDBOOK_SHORT_BACKFIRE, HANDBOOK_PLANAR_SLOT, HANDBOOK_FOLDED_SLOT, HANDBOOK_CYLINDRICAL_SLOT, HANDBOOK_CONTOUR_SLOT, HANDBOOK_FIVE_EIGHTHS, HANDBOOK_VERTICAL_COLLINEAR, HANDBOOK_DDRR, HANDBOOK_X_QUAD, HANDBOOK_DIRECTIONAL_VHF_RING, HANDBOOK_WINDOW_QUAD, HANDBOOK_MOBILE_HF_WHIP, HANDBOOK_FERRITE_ROD, HANDBOOK_ACTIVE_MONOPOLE, HANDBOOK_ACTIVE_LOOP, HANDBOOK_WINDOM, HANDBOOK_END_FED_ZEPP, HANDBOOK_FUCHS, HANDBOOK_EXTENDED_DOUBLE_ZEPP, HANDBOOK_INVERTED_L_WIRE, HANDBOOK_TERMINATED_V, HANDBOOK_BRUCE_ARRAY, HANDBOOK_STERBA_CURTAIN, HANDBOOK_W8JK, HANDBOOK_ZL_SPECIAL, HANDBOOK_REVERSIBLE_BEAM, HANDBOOK_G6LX_RECTANGULAR_LOOP, HANDBOOK_G4ZU_BIRDCAGE, HANDBOOK_DL2FA_DRIVEN_QUAD, HANDBOOK_SWISS_QUAD, HANDBOOK_DJ4VM_MULTIBAND_QUAD, HANDBOOK_VK2AOU_TRIBAND_QUAD, HANDBOOK_COMPACT_DUAL_BAND_DELTA, HANDBOOK_WA0UDJ_TRIBAND_DELTA, HANDBOOK_HB9ADQ_MULTIBAND_DELTA, HANDBOOK_KH6OR_DUAL_BAND_YAGI, HANDBOOK_W8FYR_DUAL_BAND_YAGI, HANDBOOK_W4KFC_DUAL_BAND_YAGI, HANDBOOK_VK2ABQ, HANDBOOK_W4NNQ, HANDBOOK_CQPA, HANDBOOK_GUYED_QUAD, HANDBOOK_FOUR_ELEMENT_QUAD, HANDBOOK_THREE_FIVE_ELEMENT_QUAD, HANDBOOK_KC6T_QUAD, HANDBOOK_NESTED_DUAL_BAND_DELTA, HANDBOOK_W2EGH_DELTA, HANDBOOK_LOW_BASE_QUAD, HANDBOOK_LOG_YAG, HANDBOOK_K4EWG_V, HANDBOOK_TELERANA, HANDBOOK_SLEEVE_DIPOLE, HANDBOOK_HILLE_T, HANDBOOK_COAX_VERTICAL, HANDBOOK_MULTEE, HANDBOOK_SWITCHED_GROUND_PLANE, HANDBOOK_TRIBAND_GROUND_PLANE, HANDBOOK_WB1FSB, HANDBOOK_LA1EI, HANDBOOK_DL2EO, HANDBOOK_OD5CG, HANDBOOK_NO_SWITCH_GROUND_PLANE, HANDBOOK_VK2AZN, HANDBOOK_VK2AZN_DUAL, HANDBOOK_TRAP_VERTICAL, HANDBOOK_DK9FN, HANDBOOK_W1JF, HANDBOOK_HALF_WAVE_DDRR, HANDBOOK_VERTICAL_T2FD, HANDBOOK_W5WEU, HANDBOOK_TLDL, HANDBOOK_HALF_DELTA, HANDBOOK_PA0LU, HANDBOOK_QH_BEAM, HANDBOOK_DL6WD_DELTA, HANDBOOK_DL4KCJ_HELIX, HANDBOOK_FERRIS_WHEEL, HANDBOOK_AMA2_DK5CZ, HANDBOOK_EMGL_DL2FA, HANDBOOK_DK1MM_SIX_METER_LOOP, HANDBOOK_G0JXU_MOBILE_LOOP, HANDBOOK_W5QJR_OCTAGONAL_LOOP, HANDBOOK_G2BZQ_TOP_BAND_FERRITER, HANDBOOK_DL7PE_SQUARE_LOOP, HANDBOOK_DL6RAL_COPPER_LOOP, HANDBOOK_DF8UL_MOVING_PLATE_LOOP, HANDBOOK_YAGI_145_FOLDED, HANDBOOK_YAGI_145_NARROW, HANDBOOK_YAGI_145_SIX, HANDBOOK_YAGI_145_NINE, HANDBOOK_YAGI_70CM_FOUR, HANDBOOK_YAGI_70CM_SIX, HANDBOOK_YAGI_DL2RSX, HANDBOOK_YAGI_DL6WU_2M, HANDBOOK_YAGI_2M_PORTABLE_SEVEN, HANDBOOK_YAGI_OK1DE, HANDBOOK_YAGI_DL6WU_70CM, HANDBOOK_YAGI_70CM_WIDE, HANDBOOK_FOUR_BAY_VHF_ARRAY, HANDBOOK_FOUR_BAY_REFLECTOR_ARRAY, HANDBOOK_THREE_BAY_VHF_ARRAY, HANDBOOK_FIVE_BAY_VHF_ARRAY, HANDBOOK_SECTIONED_VHF_ARRAY, HANDBOOK_TWELVE_ELEMENT_VHF_ARRAY, HANDBOOK_DL6MH_REFLECTOR_ARRAY, HANDBOOK_SIXTEEN_ELEMENT_VHF_ARRAY, HANDBOOK_TWELVE_ELEMENT_UHF_ARRAY, HANDBOOK_BOOKMARKS }

private data class GuideVisit(
    val page: Page,
    val menuDepth: Int,
    val previousSection: Section?,
    val returnPage: Page = Page.USER_GUIDE,
) : Serializable
private data class ToolGuideEntry(val menuDepth: Int, val destination: GuideDestination) : Serializable

@Composable
internal fun CalculatorApp(
    state: CalculatorUiState,
    onEvent: (CalculatorEvent) -> Unit,
    journal: JournalViewModel? = null,
    measurements: MeasurementViewModel? = null,
    currentState: () -> CalculatorUiState,
) {
    if (state.loading) {
        Box(Modifier.fillMaxSize().background(Color(0xFF101D26)))
        return
    }
    val scrollToTop = remember { PageScrollToTop() }
    LocalizedContent(state.draft.settings.language) {
        CompositionLocalProvider(LocalPageScrollToTop provides scrollToTop) {
            LocalizedCalculatorApp(state, onEvent, journal, measurements, scrollToTop, currentState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LocalizedCalculatorApp(
    state: CalculatorUiState,
    onEvent: (CalculatorEvent) -> Unit,
    journal: JournalViewModel?,
    measurements: MeasurementViewModel?,
    scrollToTop: PageScrollToTop,
    currentState: () -> CalculatorUiState,
) {
    var page by rememberSaveable { mutableStateOf(Page.CALCULATOR) }
    var handbookOrigin by rememberSaveable { mutableStateOf(Page.ANTENNA_HANDBOOK) }
    var segmentationParent by rememberSaveable { mutableStateOf(Page.ADDITIONAL_TOOLS) }
    var segmentationInput by rememberSaveable { mutableStateOf<ArrayList<String>?>(null) }
    var menuParents by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var guideVisits by rememberSaveable { mutableStateOf<List<GuideVisit>>(emptyList()) }
    var toolGuideEntries by rememberSaveable { mutableStateOf<List<ToolGuideEntry>>(emptyList()) }
    var menu by remember { mutableStateOf(false) }
    var cableParent by rememberSaveable { mutableStateOf(Page.CALCULATOR) }
    var feedlineParent by rememberSaveable { mutableStateOf(Page.CALCULATOR) }
    var measurementsParent by rememberSaveable { mutableStateOf(Page.ADDITIONAL_TOOLS) }
    var savedCantennaProject by rememberSaveable { mutableStateOf<String?>(null) }
    var yagiLinkOrigin by rememberSaveable { mutableStateOf<Page?>(null) }
    var bandwidthFromMeasurements by rememberSaveable { mutableStateOf(false) }
    var bandwidthParent by rememberSaveable { mutableStateOf(Page.ADDITIONAL_TOOLS) }
    var bandwidthEntrySlot by rememberSaveable { mutableStateOf<Int?>(null) }
    var lNetworkPoint by rememberSaveable { mutableStateOf<Bundle?>(null) }
    var lNetworkFromMeasurements by rememberSaveable { mutableStateOf(false) }
    var journalPage by rememberSaveable { mutableStateOf(JournalPage.PROJECTS) }
    val screenStates = rememberSaveableStateHolder()
    var pending by rememberSaveable(stateSaver = PendingProjectCalculation.saver) { mutableStateOf<PendingProjectCalculation?>(null) }
    var scalingRestore by rememberSaveable(stateSaver = PendingProjectCalculation.saver) { mutableStateOf<PendingProjectCalculation?>(null) }
    var trapRestore by rememberSaveable(stateSaver = PendingProjectCalculation.saver) { mutableStateOf<PendingProjectCalculation?>(null) }
    var trapBand by rememberSaveable { mutableStateOf(Band.M20) }
    var previousCalculatorRecordId by rememberSaveable { mutableStateOf<String?>(null) }
    var recordReturnSection by rememberSaveable { mutableStateOf(Section.TOOLS) }
    var recordRestore by rememberSaveable(stateSaver = RecordCalculatorRequest.saver) { mutableStateOf<RecordCalculatorRequest?>(null) }
    var haloRestore by rememberSaveable(stateSaver = PendingProjectCalculation.saver) { mutableStateOf<PendingProjectCalculation?>(null) }
    var sweepTransferId by rememberSaveable { mutableStateOf<UUID?>(null) }
    var transferType by rememberSaveable { mutableStateOf(AntennaType.SYMMETRIC_DIPOLE) }
    var linkedProjectId by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val settings = state.draft.settings
    val toolGuideEntry = toolGuideEntries.lastOrNull { it.menuDepth == menuParents.size }
    val guideStateKey = if (toolGuideEntry == null) "user-guide-${menuParents.size}" else "tool-guide-${menuParents.size}"
    val returnToGuide = guideVisits.lastOrNull()?.takeIf { visit ->
        visit.page == page && visit.menuDepth == menuParents.size && recordRestore?.page != page && when (page) {
            Page.JOURNAL -> journalPage == JournalPage.PROJECTS
            Page.HALO_CB -> haloRestore == null
            Page.TRAP_DIPOLE -> trapRestore == null
            Page.YAGI_SCALING -> scalingRestore == null
            else -> true
        }
    }
    val journalStatus = journal?.state?.collectAsState()?.value
    val measurementState = measurements?.state?.collectAsState()?.value
    val sweepTraces = measurementState?.takeIf { !it.busy && it.showTraces }?.traces?.filterNotNull().orEmpty()
    val copiedMessage = stringResource(R.string.copied)
    val transferSavedMessage = stringResource(R.string.project_transfer_saved)
    val openProjectLabel = stringResource(R.string.project_transfer_open)
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val bookmarkRepository = (context.applicationContext as? CalculatorApplication)?.handbookBookmarkRepository
    val bookmarkIds = bookmarkRepository?.bookmarks?.collectAsState(initial = emptyList())?.value.orEmpty()
    val bookmarkedAntennas = remember(bookmarkIds) { bookmarkIds.mapNotNull(handbookAntennasById::get) }
    val bookmarkAdded = stringResource(R.string.handbook_bookmark_added)
    val bookmarkRemoved = stringResource(R.string.handbook_bookmark_removed)
    val bookmarkRestored = stringResource(R.string.handbook_bookmark_restored)
    val bookmarkError = stringResource(R.string.handbook_bookmark_error)
    val undoBookmark = stringResource(R.string.handbook_bookmark_undo)
    val bookmarkControls = bookmarkRepository?.let { repository ->
        HandbookBookmarkControls(bookmarkIds.toSet()) { antenna, save ->
            scope.launch {
                try {
                    if (repository.setSaved(antenna.id, save)) {
                        snackbar.currentSnackbarData?.dismiss()
                        val result = snackbar.showSnackbar(
                            message = if (save) bookmarkAdded else bookmarkRemoved,
                            actionLabel = if (save) null else undoBookmark,
                            duration = if (save) SnackbarDuration.Short else SnackbarDuration.Long,
                        )
                        if (result == SnackbarResult.ActionPerformed && repository.setSaved(antenna.id, true)) {
                            snackbar.showSnackbar(bookmarkRestored)
                        }
                    }
                } catch (_: IOException) {
                    snackbar.showSnackbar(bookmarkError)
                }
            }
        }
    }
    fun leaveInput() { focus.clearFocus(); keyboard?.hide() }
    fun finishTransfer() {
        page = if (sweepTransferId != null) Page.MEASUREMENTS else pending?.returnPage ?: Page.CALCULATOR
        listOfNotNull(pending?.recordId, sweepTransferId).forEach { transferId ->
            screenStates.removeState("transfer-picker-$transferId")
            screenStates.removeState("transfer-new-$transferId")
        }
        pending = null
        sweepTransferId = null
    }
    fun openRelatedYagiPage(destination: Page) {
        leaveInput()
        if (destination == Page.YAGI_CALCULATOR) {
            context.selectYagiCalculatorProfile(YagiProfile.R3)
            if (yagiLinkOrigin == null) screenStates.removeState("yagi-calculator")
        }
        yagiLinkOrigin = if (yagiLinkOrigin == destination) null else page
        page = destination
    }
    fun openSegmentation(input: ArrayList<String>?, parent: Page = page) {
        leaveInput()
        segmentationParent = parent
        segmentationInput = input
        screenStates.removeState("yagi-segmentation")
        page = Page.YAGI_SEGMENTATION
    }
    fun recordKey(key: String) = if (recordRestore?.page == page) "$key-record-${recordRestore?.id}" else key
    fun goBack() {
        if ((page == Page.TRANSFER_PICKER || page == Page.TRANSFER_NEW) && journalStatus?.busy == true) return
        leaveInput()
        if (returnToGuide != null) {
            returnToGuide.previousSection?.let { onEvent(CalculatorEvent.Settings(settings.copy(section = it))) }
            guideVisits = guideVisits.dropLast(1)
            page = returnToGuide.returnPage
            return
        }
        if (recordRestore?.page == page) {
            if (page == Page.CALCULATOR) onEvent(CalculatorEvent.Settings(currentState().draft.settings.copy(section = recordReturnSection)))
            page = Page.JOURNAL; recordRestore = null; return
        }
        if (page == Page.USER_GUIDE && toolGuideEntry != null) {
            screenStates.removeState(guideStateKey)
            toolGuideEntries = toolGuideEntries.dropLast(1)
        }
        when (page) {
            Page.SETTINGS, Page.ABOUT, Page.REFERENCES, Page.LICENSES, Page.USER_GUIDE, Page.ANTENNA_HANDBOOK -> {
                page = menuParents.lastOrNull()?.let(Page::valueOf) ?: Page.CALCULATOR
                menuParents = ArrayList(menuParents.dropLast(1))
            }
            Page.HANDBOOK_DIPOLE, Page.HANDBOOK_GROUND_PLANE, Page.HANDBOOK_J_POLE, Page.HANDBOOK_SLIM_JIM,
            Page.HANDBOOK_QUAD, Page.HANDBOOK_DELTA, Page.HANDBOOK_HB9CV, Page.HANDBOOK_YAGI, Page.HANDBOOK_INVERTED_V, Page.HANDBOOK_MOXON, Page.HANDBOOK_HALO, Page.HANDBOOK_TRAP, Page.HANDBOOK_CANTENNA, Page.HANDBOOK_DISCONE, Page.HANDBOOK_FOLDED, Page.HANDBOOK_G5RV, Page.HANDBOOK_ZS6BKW, Page.HANDBOOK_LPDA, Page.HANDBOOK_BICONICAL, Page.HANDBOOK_T2FD, Page.HANDBOOK_RHOMBIC, Page.HANDBOOK_BEVERAGE, Page.HANDBOOK_SMALL_LOOP, Page.HANDBOOK_TURNSTILE, Page.HANDBOOK_AXIAL_HELIX, Page.HANDBOOK_QUAGI, Page.HANDBOOK_DOUBLE_QUAD, Page.HANDBOOK_DIRECTIONAL_DELTA, Page.HANDBOOK_BIG_WHEEL, Page.HANDBOOK_BATWING, Page.HANDBOOK_ALFORD, Page.HANDBOOK_MALTESE_CROSS, Page.HANDBOOK_PAIRED_HELIX, Page.HANDBOOK_DL7QZ, Page.HANDBOOK_BOW_TIE, Page.HANDBOOK_ROD_FAN, Page.HANDBOOK_ANGLED_PLANAR, Page.HANDBOOK_FLAT_REFLECTOR, Page.HANDBOOK_STACKED_REFLECTOR, Page.HANDBOOK_CORNER_REFLECTOR, Page.HANDBOOK_LONG_BACKFIRE, Page.HANDBOOK_SHORT_BACKFIRE, Page.HANDBOOK_PLANAR_SLOT, Page.HANDBOOK_FOLDED_SLOT, Page.HANDBOOK_CYLINDRICAL_SLOT, Page.HANDBOOK_CONTOUR_SLOT, Page.HANDBOOK_FIVE_EIGHTHS, Page.HANDBOOK_VERTICAL_COLLINEAR, Page.HANDBOOK_DDRR, Page.HANDBOOK_X_QUAD, Page.HANDBOOK_DIRECTIONAL_VHF_RING, Page.HANDBOOK_WINDOW_QUAD, Page.HANDBOOK_MOBILE_HF_WHIP, Page.HANDBOOK_FERRITE_ROD, Page.HANDBOOK_ACTIVE_MONOPOLE, Page.HANDBOOK_ACTIVE_LOOP, Page.HANDBOOK_WINDOM, Page.HANDBOOK_END_FED_ZEPP, Page.HANDBOOK_FUCHS, Page.HANDBOOK_EXTENDED_DOUBLE_ZEPP, Page.HANDBOOK_INVERTED_L_WIRE, Page.HANDBOOK_TERMINATED_V, Page.HANDBOOK_BRUCE_ARRAY, Page.HANDBOOK_STERBA_CURTAIN, Page.HANDBOOK_W8JK, Page.HANDBOOK_ZL_SPECIAL, Page.HANDBOOK_REVERSIBLE_BEAM, Page.HANDBOOK_G6LX_RECTANGULAR_LOOP, Page.HANDBOOK_G4ZU_BIRDCAGE, Page.HANDBOOK_DL2FA_DRIVEN_QUAD, Page.HANDBOOK_SWISS_QUAD, Page.HANDBOOK_DJ4VM_MULTIBAND_QUAD, Page.HANDBOOK_VK2AOU_TRIBAND_QUAD, Page.HANDBOOK_COMPACT_DUAL_BAND_DELTA, Page.HANDBOOK_WA0UDJ_TRIBAND_DELTA, Page.HANDBOOK_HB9ADQ_MULTIBAND_DELTA, Page.HANDBOOK_KH6OR_DUAL_BAND_YAGI, Page.HANDBOOK_W8FYR_DUAL_BAND_YAGI, Page.HANDBOOK_W4KFC_DUAL_BAND_YAGI, Page.HANDBOOK_VK2ABQ, Page.HANDBOOK_W4NNQ, Page.HANDBOOK_CQPA, Page.HANDBOOK_GUYED_QUAD, Page.HANDBOOK_FOUR_ELEMENT_QUAD, Page.HANDBOOK_THREE_FIVE_ELEMENT_QUAD, Page.HANDBOOK_KC6T_QUAD, Page.HANDBOOK_NESTED_DUAL_BAND_DELTA, Page.HANDBOOK_W2EGH_DELTA, Page.HANDBOOK_LOW_BASE_QUAD, Page.HANDBOOK_LOG_YAG, Page.HANDBOOK_K4EWG_V, Page.HANDBOOK_TELERANA, Page.HANDBOOK_SLEEVE_DIPOLE, Page.HANDBOOK_HILLE_T, Page.HANDBOOK_COAX_VERTICAL, Page.HANDBOOK_MULTEE, Page.HANDBOOK_SWITCHED_GROUND_PLANE, Page.HANDBOOK_TRIBAND_GROUND_PLANE, Page.HANDBOOK_WB1FSB, Page.HANDBOOK_LA1EI, Page.HANDBOOK_DL2EO, Page.HANDBOOK_OD5CG, Page.HANDBOOK_NO_SWITCH_GROUND_PLANE, Page.HANDBOOK_VK2AZN, Page.HANDBOOK_VK2AZN_DUAL, Page.HANDBOOK_TRAP_VERTICAL, Page.HANDBOOK_DK9FN, Page.HANDBOOK_W1JF, Page.HANDBOOK_HALF_WAVE_DDRR, Page.HANDBOOK_VERTICAL_T2FD, Page.HANDBOOK_W5WEU, Page.HANDBOOK_TLDL, Page.HANDBOOK_HALF_DELTA, Page.HANDBOOK_PA0LU, Page.HANDBOOK_QH_BEAM, Page.HANDBOOK_DL6WD_DELTA, Page.HANDBOOK_DL4KCJ_HELIX, Page.HANDBOOK_FERRIS_WHEEL, Page.HANDBOOK_AMA2_DK5CZ, Page.HANDBOOK_EMGL_DL2FA, Page.HANDBOOK_DK1MM_SIX_METER_LOOP, Page.HANDBOOK_G0JXU_MOBILE_LOOP, Page.HANDBOOK_W5QJR_OCTAGONAL_LOOP, Page.HANDBOOK_G2BZQ_TOP_BAND_FERRITER, Page.HANDBOOK_DL7PE_SQUARE_LOOP, Page.HANDBOOK_DL6RAL_COPPER_LOOP, Page.HANDBOOK_DF8UL_MOVING_PLATE_LOOP, Page.HANDBOOK_YAGI_145_FOLDED, Page.HANDBOOK_YAGI_145_NARROW, Page.HANDBOOK_YAGI_145_SIX, Page.HANDBOOK_YAGI_145_NINE, Page.HANDBOOK_YAGI_70CM_FOUR, Page.HANDBOOK_YAGI_70CM_SIX, Page.HANDBOOK_YAGI_DL2RSX, Page.HANDBOOK_YAGI_DL6WU_2M, Page.HANDBOOK_YAGI_2M_PORTABLE_SEVEN, Page.HANDBOOK_YAGI_OK1DE, Page.HANDBOOK_YAGI_DL6WU_70CM, Page.HANDBOOK_YAGI_70CM_WIDE, Page.HANDBOOK_FOUR_BAY_VHF_ARRAY, Page.HANDBOOK_FOUR_BAY_REFLECTOR_ARRAY, Page.HANDBOOK_THREE_BAY_VHF_ARRAY, Page.HANDBOOK_FIVE_BAY_VHF_ARRAY, Page.HANDBOOK_SECTIONED_VHF_ARRAY, Page.HANDBOOK_TWELVE_ELEMENT_VHF_ARRAY, Page.HANDBOOK_DL6MH_REFLECTOR_ARRAY, Page.HANDBOOK_SIXTEEN_ELEMENT_VHF_ARRAY, Page.HANDBOOK_TWELVE_ELEMENT_UHF_ARRAY ->
                page = handbookOrigin
            Page.HANDBOOK_BOOKMARKS -> page = Page.ANTENNA_HANDBOOK
            Page.HANDBOOK_SIZING -> page = Page.HANDBOOK_DIPOLE
            Page.ANTENNA_PARAMETER_TOOLS, Page.ANTENNA_CONSTRUCTION, Page.ADDITIONAL_TOOLS -> page = Page.CALCULATOR
            Page.CONSTRUCTION_YAGI, Page.YAGI_CALCULATOR -> {
                page = yagiLinkOrigin ?: if (page == Page.CONSTRUCTION_YAGI) Page.ANTENNA_CONSTRUCTION else Page.ANTENNA_PARAMETER_TOOLS
                yagiLinkOrigin = null
            }
            Page.INVERTED_V, Page.GROUND_PLANE, Page.FULL_WAVE_LOOP, Page.J_POLE, Page.SLIM_JIM, Page.MOXON, Page.HB9CV, Page.CANTENNA -> page = Page.ANTENNA_PARAMETER_TOOLS
            Page.UNIT_CONVERTER -> page = Page.ADDITIONAL_TOOLS
            Page.YAGI_SEGMENTATION -> page = segmentationParent
            Page.YAGI_SCALING -> page = if (scalingRestore != null) Page.JOURNAL else Page.ADDITIONAL_TOOLS
            Page.TRAP_DIPOLE -> page = if (trapRestore != null) Page.JOURNAL else Page.ANTENNA_PARAMETER_TOOLS
            Page.HALO_CB -> page = if (haloRestore != null) Page.JOURNAL else Page.ANTENNA_PARAMETER_TOOLS
            Page.CONSTRUCTION_COAX_DIPOLE -> page = Page.ANTENNA_CONSTRUCTION
            Page.CABLE -> page = cableParent
            Page.FEEDLINE -> page = feedlineParent
            Page.MEASUREMENTS -> page = measurementsParent
            Page.L_NETWORK -> {
                lNetworkPoint = null
                page = if (lNetworkFromMeasurements) Page.MEASUREMENTS else Page.CALCULATOR
            }
            Page.SWR_BANDWIDTH -> page = if (bandwidthFromMeasurements) Page.MEASUREMENTS else bandwidthParent
            Page.TRANSFER_NEW -> page = Page.TRANSFER_PICKER
            Page.TRANSFER_PICKER -> if (pending?.needsAntennaChoice == true) page = Page.TRANSFER_TYPE else finishTransfer()
            Page.TRANSFER_TYPE -> finishTransfer()
            Page.JOURNAL -> journalPage.parent()?.let { journalPage = it } ?: run { page = Page.CALCULATOR }
            else -> page = Page.CALCULATOR
        }
    }
    fun startTransfer(calculation: PendingProjectCalculation, type: AntennaType) {
        snackbar.currentSnackbarData?.dismiss()
        leaveInput()
        transferType = type
        pending = calculation
        page = if (calculation.needsAntennaChoice) Page.TRANSFER_TYPE else Page.TRANSFER_PICKER
    }
    fun openTransfer() {
        val current = currentState()
        val section = current.draft.settings.section
        val type = current.trimming.result?.input?.antennaType
        if (section == Section.TRIMMING && type == null) return
        val antennaType = if (section == Section.TRIMMING) checkNotNull(type) else AntennaType.SYMMETRIC_DIPOLE
        val returnPage = Page.HANDBOOK_SIZING.takeIf { page == it }
        val calculation = PendingProjectCalculation.capture(current, section, antennaType, returnPage) ?: return
        startTransfer(calculation, antennaType)
    }
    fun openInvertedVTransfer() {
        val current = currentState()
        if (!current.editingEnabled) return
        val snapshot = current.draft.invertedV.invertedVSnapshot() ?: return
        startTransfer(PendingProjectCalculation(snapshot), AntennaType.SYMMETRIC_DIPOLE)
    }
    fun openGroundPlaneTransfer() {
        val current = currentState()
        if (!current.editingEnabled) return
        val snapshot = current.draft.groundPlane.groundPlaneSnapshot() ?: return
        startTransfer(PendingProjectCalculation(snapshot), AntennaType.MONOPOLE)
    }
    fun openFullWaveLoopTransfer() {
        val current = currentState()
        if (!current.editingEnabled) return
        val snapshot = current.draft.fullWaveLoop.fullWaveLoopSnapshot() ?: return
        startTransfer(PendingProjectCalculation(snapshot), AntennaType.FULL_WAVE_LOOP)
    }
    fun showSavedProject(projectId: UUID) {
        finishTransfer()
        scope.launch {
            val result = snackbar.showSnackbar(
                transferSavedMessage,
                actionLabel = openProjectLabel,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) {
                leaveInput()
                screenStates.removeState("linked-journal")
                linkedProjectId = projectId.toString()
                journalPage = JournalPage.HISTORY
                page = Page.JOURNAL
            }
        }
    }
    fun openMenuPage(destination: Page) {
        menu = false
        if (destination == page) return
        menuParents = ArrayList(menuParents + page.name)
        page = destination
    }
    fun openGuideDestination(destination: GuideDestination) {
        if (destination == toolGuideEntry?.destination) {
            goBack()
            return
        }
        leaveInput()
        guideVisits = guideVisits + GuideVisit(destination.page, menuParents.size,
            settings.section.takeIf { destination.section != null })
        destination.section?.let { onEvent(CalculatorEvent.Settings(settings.copy(section = it))) }
        destination.shape?.let { onEvent(CalculatorEvent.FullWaveLoop(currentState().draft.fullWaveLoop.chooseShape(it))) }
        when (destination.page) {
            Page.YAGI_CALCULATOR, Page.CONSTRUCTION_YAGI -> {
                yagiLinkOrigin = null
                if (destination == GuideDestination.R3UDK_CALCULATOR) {
                    context.selectYagiCalculatorProfile(YagiProfile.R3)
                    screenStates.removeState("yagi-calculator")
                }
            }
            Page.JOURNAL -> {
                linkedProjectId = null
                journalPage = JournalPage.PROJECTS
            }
            Page.HALO_CB -> haloRestore = null
            Page.YAGI_SEGMENTATION -> openSegmentation(null, Page.ADDITIONAL_TOOLS)
            Page.YAGI_SCALING -> scalingRestore = null
            Page.TRAP_DIPOLE -> trapRestore = null
            Page.CABLE -> cableParent = Page.CALCULATOR
            Page.FEEDLINE -> feedlineParent = Page.CALCULATOR
            Page.MEASUREMENTS -> {
                measurementsParent = Page.ADDITIONAL_TOOLS
                measurements?.showWorkspace()
            }
            Page.SWR_BANDWIDTH -> {
                bandwidthFromMeasurements = false
                bandwidthParent = Page.ADDITIONAL_TOOLS
                bandwidthEntrySlot = null
                measurements?.showWorkspace()
            }
            else -> Unit
        }
        page = destination.page
    }
    val transferring = page == Page.TRANSFER_TYPE || page == Page.TRANSFER_PICKER || page == Page.TRANSFER_NEW
    LaunchedEffect(transferring, pending) {
        if (transferring && pending == null && sweepTransferId == null) finishTransfer()
    }
    val savedTransfer = pending?.let { draft ->
        journalStatus?.projects?.firstOrNull { project -> project.records.any { it.id == draft.recordId } }
    }
    LaunchedEffect(savedTransfer?.id, pending?.recordId) {
        val calculation = pending
        if (calculation != null && savedTransfer != null) showSavedProject(savedTransfer.id)
    }
    val savedSweepTransfer = journalStatus?.savedSweepTransfer
    LaunchedEffect(sweepTransferId, savedSweepTransfer) {
        if (savedSweepTransfer != null && savedSweepTransfer.first == sweepTransferId) {
            showSavedProject(savedSweepTransfer.second)
        }
    }
    LaunchedEffect(sweepTransferId, measurementState?.busy, sweepTraces.isEmpty()) {
        if (sweepTransferId != null && measurementState?.busy == false && sweepTraces.isEmpty()) finishTransfer()
    }
    LaunchedEffect(page, menuParents) {
        if (page != Page.MEASUREMENTS && Page.MEASUREMENTS.name !in menuParents) measurements?.cancelImport()
    }
    BackHandler(page != Page.CALCULATOR || returnToGuide != null || recordRestore?.page == page, onBack = ::goBack)
    CalculatorTheme(settings.theme) {
        val offerAllowed = !menu && !transferring && WindowInsets.ime.getBottom(LocalDensity.current) == 0
        val updateActions = rememberUpdateMenuActions(offerAllowed, page == Page.CALCULATOR, snackbar)
        val guideUpdateAction = updateActions.firstOrNull { it.tag == "check-for-updates" }
        val toolGuide = toolGuideDestination(page, settings.section, journalPage == JournalPage.PROJECTS)
        val title = when (page) {
            Page.ANTENNA_CONSTRUCTION -> R.string.construction_title
            Page.CONSTRUCTION_YAGI -> R.string.construction_yagi_title
            Page.CONSTRUCTION_COAX_DIPOLE -> R.string.coax_guide_title
            Page.ANTENNA_PARAMETER_TOOLS -> R.string.antenna_parameter_tools
            Page.ADDITIONAL_TOOLS -> R.string.additional_tools
            Page.UNIT_CONVERTER -> R.string.unit_converter_title
            Page.MEASUREMENTS -> R.string.sweep_title
            Page.SWR_BANDWIDTH -> R.string.bandwidth_title
            Page.SETTINGS -> R.string.settings
            Page.ABOUT -> R.string.about
            Page.USER_GUIDE -> R.string.user_guide
            Page.ANTENNA_HANDBOOK -> R.string.antenna_handbook_title
            Page.HANDBOOK_BOOKMARKS -> R.string.handbook_bookmarks
            Page.HANDBOOK_DIPOLE -> R.string.antenna_handbook_dipole_title
            Page.HANDBOOK_GROUND_PLANE -> R.string.handbook_ground_plane_title
            Page.HANDBOOK_J_POLE -> R.string.jpole_title
            Page.HANDBOOK_SLIM_JIM -> R.string.slim_jim_title
            Page.HANDBOOK_QUAD -> R.string.handbook_quad_title
            Page.HANDBOOK_DELTA -> R.string.handbook_delta_title
            Page.HANDBOOK_HB9CV -> R.string.hb9cv_title
            Page.HANDBOOK_YAGI -> R.string.yagi_title
            Page.HANDBOOK_INVERTED_V -> R.string.handbook_inverted_title
            Page.HANDBOOK_MOXON -> R.string.handbook_moxon_title
            Page.HANDBOOK_HALO -> R.string.halo_title
            Page.HANDBOOK_TRAP -> R.string.handbook_trap_title
            Page.HANDBOOK_CANTENNA -> R.string.handbook_cantenna_title
            Page.HANDBOOK_DISCONE -> R.string.handbook_discone_title
            Page.HANDBOOK_FOLDED -> R.string.handbook_folded_title
            Page.HANDBOOK_G5RV -> R.string.handbook_g5rv_title
            Page.HANDBOOK_ZS6BKW -> R.string.handbook_zs6bkw_title
            Page.HANDBOOK_LPDA -> R.string.handbook_lpda_title
            Page.HANDBOOK_BICONICAL -> R.string.handbook_biconical_title
            Page.HANDBOOK_T2FD -> R.string.handbook_t2fd_title
            Page.HANDBOOK_RHOMBIC -> R.string.handbook_rhombic_title
            Page.HANDBOOK_BEVERAGE -> R.string.handbook_beverage_title
            Page.HANDBOOK_SMALL_LOOP -> R.string.handbook_small_loop_title
            Page.HANDBOOK_TURNSTILE -> R.string.handbook_turnstile_title
            Page.HANDBOOK_AXIAL_HELIX -> R.string.handbook_axial_helix_title
            Page.HANDBOOK_QUAGI -> R.string.handbook_quagi_title
            Page.HANDBOOK_DOUBLE_QUAD -> R.string.handbook_double_quad_title
            Page.HANDBOOK_DIRECTIONAL_DELTA -> R.string.handbook_directional_delta_title
            Page.HANDBOOK_BIG_WHEEL -> R.string.handbook_big_wheel_title
            Page.HANDBOOK_BATWING -> R.string.handbook_batwing_title
            Page.HANDBOOK_ALFORD -> R.string.handbook_alford_title
            Page.HANDBOOK_MALTESE_CROSS -> R.string.handbook_maltese_cross_title
            Page.HANDBOOK_PAIRED_HELIX -> R.string.handbook_paired_helix_title
            Page.HANDBOOK_DL7QZ -> R.string.handbook_dl7qz_title
            Page.HANDBOOK_BOW_TIE -> R.string.handbook_bow_tie_title
            Page.HANDBOOK_ROD_FAN -> R.string.handbook_rod_fan_title
            Page.HANDBOOK_ANGLED_PLANAR -> R.string.handbook_angled_planar_title
            Page.HANDBOOK_FLAT_REFLECTOR -> R.string.handbook_flat_reflector_title
            Page.HANDBOOK_STACKED_REFLECTOR -> R.string.handbook_stacked_reflector_title
            Page.HANDBOOK_CORNER_REFLECTOR -> R.string.handbook_corner_reflector_title
            Page.HANDBOOK_LONG_BACKFIRE -> R.string.handbook_long_backfire_title
            Page.HANDBOOK_SHORT_BACKFIRE -> R.string.handbook_short_backfire_title
            Page.HANDBOOK_PLANAR_SLOT -> R.string.handbook_planar_slot_title
            Page.HANDBOOK_FOLDED_SLOT -> R.string.handbook_folded_slot_title
            Page.HANDBOOK_CYLINDRICAL_SLOT -> R.string.handbook_cylindrical_slot_title
            Page.HANDBOOK_CONTOUR_SLOT -> R.string.handbook_contour_slot_title
            Page.HANDBOOK_FIVE_EIGHTHS -> R.string.handbook_five_eighths_title
            Page.HANDBOOK_VERTICAL_COLLINEAR -> R.string.handbook_vertical_collinear_title
            Page.HANDBOOK_DDRR -> R.string.handbook_ddrr_title
            Page.HANDBOOK_X_QUAD -> R.string.handbook_x_quad_title
            Page.HANDBOOK_DIRECTIONAL_VHF_RING -> R.string.handbook_directional_vhf_ring_title
            Page.HANDBOOK_WINDOW_QUAD -> R.string.handbook_window_quad_title
            Page.HANDBOOK_MOBILE_HF_WHIP -> R.string.handbook_mobile_hf_whip_title
            Page.HANDBOOK_FERRITE_ROD -> R.string.handbook_ferrite_rod_title
            Page.HANDBOOK_ACTIVE_MONOPOLE -> R.string.handbook_active_monopole_title
            Page.HANDBOOK_ACTIVE_LOOP -> R.string.handbook_active_loop_title
            Page.HANDBOOK_WINDOM -> R.string.handbook_windom_title
            Page.HANDBOOK_END_FED_ZEPP -> R.string.handbook_end_fed_zepp_title
            Page.HANDBOOK_FUCHS -> R.string.handbook_fuchs_title
            Page.HANDBOOK_EXTENDED_DOUBLE_ZEPP -> R.string.handbook_extended_double_zepp_title
            Page.HANDBOOK_INVERTED_L_WIRE -> R.string.handbook_inverted_l_wire_title
            Page.HANDBOOK_TERMINATED_V -> R.string.handbook_terminated_v_title
            Page.HANDBOOK_BRUCE_ARRAY -> R.string.handbook_bruce_array_title
            Page.HANDBOOK_STERBA_CURTAIN -> R.string.handbook_sterba_curtain_title
            Page.HANDBOOK_W8JK -> R.string.handbook_w8jk_title
            Page.HANDBOOK_ZL_SPECIAL -> R.string.handbook_zl_special_title
            Page.HANDBOOK_REVERSIBLE_BEAM -> R.string.handbook_reversible_beam_title
            Page.HANDBOOK_G6LX_RECTANGULAR_LOOP -> R.string.handbook_g6lx_rectangular_loop_title
            Page.HANDBOOK_G4ZU_BIRDCAGE -> R.string.handbook_g4zu_birdcage_title
            Page.HANDBOOK_DL2FA_DRIVEN_QUAD -> R.string.handbook_dl2fa_driven_quad_title
            Page.HANDBOOK_SWISS_QUAD -> R.string.handbook_swiss_quad_title
            Page.HANDBOOK_DJ4VM_MULTIBAND_QUAD -> R.string.handbook_dj4vm_multiband_quad_title
            Page.HANDBOOK_VK2AOU_TRIBAND_QUAD -> R.string.handbook_vk2aou_triband_quad_title
            Page.HANDBOOK_COMPACT_DUAL_BAND_DELTA -> R.string.handbook_compact_dual_band_delta_title
            Page.HANDBOOK_WA0UDJ_TRIBAND_DELTA -> R.string.handbook_wa0udj_triband_delta_title
            Page.HANDBOOK_HB9ADQ_MULTIBAND_DELTA -> R.string.handbook_hb9adq_multiband_delta_title
            Page.HANDBOOK_KH6OR_DUAL_BAND_YAGI -> R.string.handbook_kh6or_dual_band_yagi_title
            Page.HANDBOOK_W8FYR_DUAL_BAND_YAGI -> R.string.handbook_w8fyr_dual_band_yagi_title
            Page.HANDBOOK_W4KFC_DUAL_BAND_YAGI -> R.string.handbook_w4kfc_dual_band_yagi_title
            Page.HANDBOOK_VK2AZN -> R.string.handbook_vk2azn_title
            Page.HANDBOOK_VK2AZN_DUAL -> R.string.handbook_vk2azn_dual_title
            Page.HANDBOOK_TRAP_VERTICAL -> R.string.handbook_trap_vertical_title
            Page.HANDBOOK_DK9FN -> R.string.handbook_dk9fn_title
            Page.HANDBOOK_W1JF -> R.string.handbook_w1jf_title
            Page.HANDBOOK_HALF_WAVE_DDRR -> R.string.handbook_half_wave_ddrr_title
            Page.HANDBOOK_VERTICAL_T2FD -> R.string.handbook_vertical_t2fd_title
            Page.HANDBOOK_W5WEU -> R.string.handbook_w5weu_title
            Page.HANDBOOK_TLDL -> R.string.handbook_tldl_title
            Page.HANDBOOK_HALF_DELTA -> R.string.handbook_half_delta_title
            Page.HANDBOOK_PA0LU -> R.string.handbook_pa0lu_title
            Page.HANDBOOK_QH_BEAM -> R.string.handbook_qh_beam_title
            Page.HANDBOOK_DL6WD_DELTA -> R.string.handbook_dl6wd_delta_title
            Page.HANDBOOK_DL4KCJ_HELIX -> R.string.handbook_dl4kcj_helix_title
            Page.HANDBOOK_FERRIS_WHEEL -> R.string.handbook_ferris_wheel_title
            Page.HANDBOOK_AMA2_DK5CZ -> R.string.handbook_ama2_dk5cz_title
            Page.HANDBOOK_EMGL_DL2FA -> R.string.handbook_emgl_dl2fa_title
            Page.HANDBOOK_DK1MM_SIX_METER_LOOP -> R.string.handbook_dk1mm_six_meter_loop_title
            Page.HANDBOOK_G0JXU_MOBILE_LOOP -> R.string.handbook_g0jxu_mobile_loop_title
            Page.HANDBOOK_W5QJR_OCTAGONAL_LOOP -> R.string.handbook_w5qjr_octagonal_loop_title
            Page.HANDBOOK_G2BZQ_TOP_BAND_FERRITER -> R.string.handbook_g2bzq_top_band_ferriter_title
            Page.HANDBOOK_DL7PE_SQUARE_LOOP -> R.string.handbook_dl7pe_square_loop_title
            Page.HANDBOOK_DL6RAL_COPPER_LOOP -> R.string.handbook_dl6ral_copper_loop_title
            Page.HANDBOOK_DF8UL_MOVING_PLATE_LOOP -> R.string.handbook_df8ul_moving_plate_loop_title
            Page.HANDBOOK_YAGI_145_FOLDED -> R.string.handbook_yagi_145_folded_title
            Page.HANDBOOK_YAGI_145_NARROW -> R.string.handbook_yagi_145_narrow_title
            Page.HANDBOOK_YAGI_145_SIX -> R.string.handbook_yagi_145_six_title
            Page.HANDBOOK_YAGI_145_NINE -> R.string.handbook_yagi_145_nine_title
            Page.HANDBOOK_YAGI_70CM_FOUR -> R.string.handbook_yagi_70cm_four_title
            Page.HANDBOOK_YAGI_70CM_SIX -> R.string.handbook_yagi_70cm_six_title
            Page.HANDBOOK_YAGI_DL2RSX -> R.string.handbook_yagi_dl2rsx_title
            Page.HANDBOOK_YAGI_DL6WU_2M -> R.string.handbook_yagi_dl6wu_2m_title
            Page.HANDBOOK_YAGI_2M_PORTABLE_SEVEN -> R.string.handbook_yagi_2m_portable_seven_title
            Page.HANDBOOK_YAGI_OK1DE -> R.string.handbook_yagi_ok1de_title
            Page.HANDBOOK_YAGI_DL6WU_70CM -> R.string.handbook_yagi_dl6wu_70cm_title
            Page.HANDBOOK_YAGI_70CM_WIDE -> R.string.handbook_yagi_70cm_wide_title
            Page.HANDBOOK_FOUR_BAY_VHF_ARRAY -> R.string.handbook_four_bay_vhf_array_title
            Page.HANDBOOK_FOUR_BAY_REFLECTOR_ARRAY -> R.string.handbook_four_bay_reflector_array_title
            Page.HANDBOOK_THREE_BAY_VHF_ARRAY -> R.string.handbook_three_bay_vhf_array_title
            Page.HANDBOOK_FIVE_BAY_VHF_ARRAY -> R.string.handbook_five_bay_vhf_array_title
            Page.HANDBOOK_SECTIONED_VHF_ARRAY -> R.string.handbook_sectioned_vhf_array_title
            Page.HANDBOOK_TWELVE_ELEMENT_VHF_ARRAY -> R.string.handbook_twelve_element_vhf_array_title
            Page.HANDBOOK_SIXTEEN_ELEMENT_VHF_ARRAY -> R.string.handbook_sixteen_element_vhf_array_title
            Page.HANDBOOK_TWELVE_ELEMENT_UHF_ARRAY -> R.string.handbook_twelve_element_uhf_array_title
            Page.HANDBOOK_DL6MH_REFLECTOR_ARRAY -> R.string.handbook_dl6mh_reflector_array_title
            Page.HANDBOOK_NO_SWITCH_GROUND_PLANE -> R.string.handbook_no_switch_ground_plane_title
            Page.HANDBOOK_OD5CG -> R.string.handbook_od5cg_title
            Page.HANDBOOK_DL2EO -> R.string.handbook_dl2eo_title
            Page.HANDBOOK_LA1EI -> R.string.handbook_la1ei_title
            Page.HANDBOOK_WB1FSB -> R.string.handbook_wb1fsb_title
            Page.HANDBOOK_TRIBAND_GROUND_PLANE -> R.string.handbook_triband_ground_plane_title
            Page.HANDBOOK_SWITCHED_GROUND_PLANE -> R.string.handbook_switched_ground_plane_title
            Page.HANDBOOK_MULTEE -> R.string.handbook_multee_title
            Page.HANDBOOK_COAX_VERTICAL -> R.string.handbook_coax_vertical_title
            Page.HANDBOOK_HILLE_T -> R.string.handbook_hille_t_title
            Page.HANDBOOK_SLEEVE_DIPOLE -> R.string.handbook_sleeve_dipole_title
            Page.HANDBOOK_TELERANA -> R.string.handbook_telerana_title
            Page.HANDBOOK_K4EWG_V -> R.string.handbook_k4ewg_v_title
            Page.HANDBOOK_LOG_YAG -> R.string.handbook_log_yag_title
            Page.HANDBOOK_LOW_BASE_QUAD -> R.string.handbook_low_base_quad_title
            Page.HANDBOOK_W2EGH_DELTA -> R.string.handbook_w2egh_delta_title
            Page.HANDBOOK_NESTED_DUAL_BAND_DELTA -> R.string.handbook_nested_dual_band_delta_title
            Page.HANDBOOK_KC6T_QUAD -> R.string.handbook_kc6t_quad_title
            Page.HANDBOOK_THREE_FIVE_ELEMENT_QUAD -> R.string.handbook_three_five_element_quad_title
            Page.HANDBOOK_FOUR_ELEMENT_QUAD -> R.string.handbook_four_element_quad_title
            Page.HANDBOOK_GUYED_QUAD -> R.string.handbook_guyed_quad_title
            Page.HANDBOOK_CQPA -> R.string.handbook_cqpa_title
            Page.HANDBOOK_W4NNQ -> R.string.handbook_w4nnq_title
            Page.HANDBOOK_VK2ABQ -> R.string.handbook_vk2abq_title
            Page.HANDBOOK_SIZING -> R.string.sizes
            Page.REFERENCES -> R.string.references_title
            Page.LICENSES -> R.string.licenses_title
            Page.MATCHING -> R.string.matching_title
            Page.L_NETWORK -> R.string.l_network_title
            Page.SMITH_CHART -> R.string.smith_title
            Page.CABLE -> R.string.cable_screen_title
            Page.FEEDLINE -> R.string.feedline_title
            Page.INVERTED_V -> R.string.inverted_v_title
            Page.GROUND_PLANE -> R.string.ground_plane_title
            Page.FULL_WAVE_LOOP -> R.string.loop_title
            Page.YAGI_CALCULATOR -> R.string.yagi_title
            Page.SLIM_JIM -> R.string.slim_jim_title
            Page.MOXON -> R.string.moxon_title
            Page.HB9CV -> R.string.hb9cv_title
            Page.CANTENNA -> R.string.cantenna_title
            Page.HALO_CB -> R.string.halo_title
            Page.YAGI_SEGMENTATION -> R.string.seg_title
            Page.YAGI_SCALING -> R.string.ys_title
            Page.TRAP_DIPOLE -> R.string.trap_title
            Page.J_POLE -> R.string.jpole_title
            Page.TRANSFER_TYPE -> R.string.project_transfer_choose_type
            Page.TRANSFER_PICKER -> if (sweepTransferId != null) R.string.sweep_save else R.string.project_transfer_title
            Page.TRANSFER_NEW -> R.string.journal_new_project
            Page.JOURNAL -> journalPage.title
            Page.CALCULATOR -> when (settings.section) {
                Section.SIZING -> R.string.sizes
                Section.TRIMMING -> R.string.trimming
                Section.TOOLS -> R.string.tools
            }
        }
        val titleText = stringResource(title)
        val titleStyle = MaterialTheme.typography.titleLarge
        val density = LocalDensity.current
        val screenWidth = LocalConfiguration.current.screenWidthDp.dp
        val titleWidth = rememberTextMeasurer().measure(
            AnnotatedString(titleText), style = titleStyle, softWrap = false,
        ).size.width
        val separateTitle = density.fontScale > 1.3f &&
            with(density) { titleWidth.toDp() > screenWidth - 112.dp }
        Scaffold(
            modifier = Modifier.fillMaxSize().imePadding(),
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = { Column {
                val screenTitle: @Composable () -> Unit = {
                    val action = scrollToTop.action
                    val sweep = remember(page, title) { Animatable(1f) }
                    val titleScope = rememberCoroutineScope()
                    val accent = MaterialTheme.colorScheme.primary
                    val titleClick = if (action != null) {
                        Modifier.clickable(
                            interactionSource = null,
                            indication = null,
                            onClickLabel = stringResource(R.string.scroll_to_top),
                            role = Role.Button,
                            onClick = {
                                action()
                                titleScope.launch {
                                    sweep.snapTo(0f)
                                    sweep.animateTo(1f, tween(410, easing = LinearEasing))
                                }
                            },
                        )
                    } else Modifier
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp).then(titleClick)
                            .testTag("screen-title").semantics { heading() },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            titleText,
                            modifier = Modifier.drawBehind {
                                val progress = sweep.value
                                if (progress >= 1f) return@drawBehind
                                val inset = 8.dp.toPx()
                                val band = (size.width * .36f).coerceAtLeast(24.dp.toPx())
                                val center = -inset - band + (size.width + 2 * (inset + band)) * progress
                                val opacity = minOf(1f, progress / .12f, (1f - progress) / .27f)
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(
                                        listOf(accent.copy(alpha = 0f), accent.copy(alpha = .27f * opacity), accent.copy(alpha = 0f)),
                                        startX = center - band,
                                        endX = center + band,
                                    ),
                                    topLeft = Offset(-inset, -4.dp.toPx()),
                                    size = Size(size.width + 2 * inset, size.height + 8.dp.toPx()),
                                    cornerRadius = CornerRadius(10.dp.toPx()),
                                )
                            },
                            style = titleStyle,
                        )
                    }
                }
                TopAppBar(
                    title = { if (!separateTitle) screenTitle() },
                    expandedHeight = if (separateTitle) 52.dp else 64.dp * density.fontScale,
                    navigationIcon = {
                        if (page != Page.CALCULATOR || returnToGuide != null || recordRestore?.page == page) IconButton(onClick = ::goBack,
                            modifier = Modifier.testTag("back")) { Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back)) }
                    },
                    actions = {
                        if (!transferring) Box {
                            IconButton(onClick = {
                                leaveInput()
                                snackbar.currentSnackbarData?.dismiss()
                                menu = true
                            }, modifier = Modifier.testTag("menu")) { Icon(painterResource(R.drawable.ic_menu), stringResource(R.string.menu)) }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                DropdownMenuItem(text = { Text(stringResource(R.string.settings)) }, onClick = { openMenuPage(Page.SETTINGS) }, modifier = Modifier.testTag("open-settings"))
                                DropdownMenuItem(text = { Text(stringResource(R.string.about)) }, onClick = { openMenuPage(Page.ABOUT) }, modifier = Modifier.testTag("open-about"))
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.user_guide)) },
                                    onClick = { openMenuPage(Page.USER_GUIDE) },
                                    modifier = Modifier.testTag("open-user-guide"),
                                )
                                DropdownMenuItem(text = { Text(stringResource(R.string.references_title)) }, onClick = {
                                    openMenuPage(Page.REFERENCES)
                                }, modifier = Modifier.testTag("open-references"))
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.licenses_title)) },
                                    onClick = { openMenuPage(Page.LICENSES) },
                                    modifier = Modifier.testTag("open-licenses"),
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.contact_author)) },
                                    onClick = { menu = false; openAuthorContact(context) },
                                    modifier = Modifier.testTag("contact-author"),
                                )
                                if (state.draft.settings.language == AppLanguage.RUSSIAN) {
                                    authorSupportPaymentUrl?.let { url ->
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.support_author)) },
                                            onClick = { menu = false; openSourceWithFeedback(context, url) },
                                            modifier = Modifier.testTag("menu-support-author"),
                                        )
                                    }
                                }
                                for (action in updateActions) {
                                    DropdownMenuItem(
                                        text = { Text(action.title) },
                                        enabled = action.enabled,
                                        onClick = { menu = false; action.onClick() },
                                        modifier = Modifier.testTag(action.tag),
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.report_bug)) },
                                    onClick = { menu = false; openSourceWithFeedback(context, BUG_REPORT_URL) },
                                    modifier = Modifier.testTag("menu-report-bug"),
                                )
                            }
                        }
                    })
                if (separateTitle) {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) { screenTitle() }
                }
                if (toolGuide != null) {
                    TextButton(
                        onClick = {
                            leaveInput()
                            openMenuPage(Page.USER_GUIDE)
                            toolGuideEntries = toolGuideEntries + ToolGuideEntry(menuParents.size, toolGuide)
                        },
                        modifier = Modifier.padding(horizontal = 8.dp).heightIn(min = 48.dp).testTag("open-tool-guide"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(stringResource(R.string.user_guide), textDecoration = TextDecoration.Underline)
                    }
                }
            } },
            bottomBar = {
                if (page == Page.CALCULATOR || page == Page.MATCHING || page == Page.L_NETWORK || page == Page.SMITH_CHART || page == Page.CABLE || page == Page.FEEDLINE || page == Page.INVERTED_V || page == Page.GROUND_PLANE || page == Page.FULL_WAVE_LOOP || page == Page.J_POLE || page == Page.SLIM_JIM || page == Page.MOXON || page == Page.HB9CV || page == Page.YAGI_CALCULATOR || page == Page.JOURNAL || page == Page.ANTENNA_PARAMETER_TOOLS || page == Page.ANTENNA_CONSTRUCTION || page == Page.CONSTRUCTION_YAGI || page == Page.CONSTRUCTION_COAX_DIPOLE || page == Page.ADDITIONAL_TOOLS || page == Page.UNIT_CONVERTER || page == Page.MEASUREMENTS || page == Page.SWR_BANDWIDTH || page == Page.CANTENNA || page == Page.HALO_CB || page == Page.TRAP_DIPOLE || page == Page.YAGI_SCALING || page == Page.YAGI_SEGMENTATION) {
                    CalculatorBottomNavigation(settings.section) { section ->
                            if (guideVisits.isNotEmpty()) {
                                guideVisits = emptyList()
                                toolGuideEntries.forEach { screenStates.removeState("tool-guide-${it.menuDepth}") }
                                toolGuideEntries = emptyList()
                                menuParents = arrayListOf()
                            }
                            leaveInput(); recordRestore = null; page = Page.CALCULATOR; onEvent(CalculatorEvent.Settings(settings.copy(section = section)))
                    }
                }
            },
            snackbarHost = { AppSnackbarHost(snackbar) },
        ) { padding ->
            val gestures = if (page == Page.CALCULATOR && settings.section != Section.TOOLS) Modifier.calculatorSwipes(settings.section) { section ->
                leaveInput()
                onEvent(CalculatorEvent.Settings(settings.copy(section = section)))
            } else Modifier
            Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).then(gestures)
                .testTag("page-content"), contentAlignment = Alignment.TopCenter) {
                fun openHandbookCard(antenna: HandbookAntenna) {
                    leaveInput()
                    handbookOrigin = page
                    page = when (antenna) {
                        HandbookAntenna.DIPOLE -> Page.HANDBOOK_DIPOLE
                        HandbookAntenna.GROUND_PLANE -> Page.HANDBOOK_GROUND_PLANE
                        HandbookAntenna.J_POLE -> Page.HANDBOOK_J_POLE
                        HandbookAntenna.SLIM_JIM -> Page.HANDBOOK_SLIM_JIM
                        HandbookAntenna.QUAD -> Page.HANDBOOK_QUAD
                        HandbookAntenna.DELTA -> Page.HANDBOOK_DELTA
                        HandbookAntenna.HB9CV -> Page.HANDBOOK_HB9CV
                        HandbookAntenna.YAGI -> Page.HANDBOOK_YAGI
                        HandbookAntenna.INVERTED_V -> Page.HANDBOOK_INVERTED_V
                        HandbookAntenna.MOXON -> Page.HANDBOOK_MOXON
                        HandbookAntenna.HALO -> Page.HANDBOOK_HALO
                        HandbookAntenna.TRAP -> Page.HANDBOOK_TRAP
                        HandbookAntenna.CANTENNA -> Page.HANDBOOK_CANTENNA
                        HandbookAntenna.DISCONE -> Page.HANDBOOK_DISCONE
                        HandbookAntenna.FOLDED -> Page.HANDBOOK_FOLDED
                        HandbookAntenna.G5RV -> Page.HANDBOOK_G5RV
                        HandbookAntenna.ZS6BKW -> Page.HANDBOOK_ZS6BKW
                        HandbookAntenna.LPDA -> Page.HANDBOOK_LPDA
                        HandbookAntenna.BICONICAL -> Page.HANDBOOK_BICONICAL
                        HandbookAntenna.T2FD -> Page.HANDBOOK_T2FD
                        HandbookAntenna.RHOMBIC -> Page.HANDBOOK_RHOMBIC
                        HandbookAntenna.BEVERAGE -> Page.HANDBOOK_BEVERAGE
                        HandbookAntenna.SMALL_LOOP -> Page.HANDBOOK_SMALL_LOOP
                        HandbookAntenna.TURNSTILE -> Page.HANDBOOK_TURNSTILE
                        HandbookAntenna.AXIAL_HELIX -> Page.HANDBOOK_AXIAL_HELIX
                        HandbookAntenna.QUAGI -> Page.HANDBOOK_QUAGI
                        HandbookAntenna.DOUBLE_QUAD -> Page.HANDBOOK_DOUBLE_QUAD
                        HandbookAntenna.DIRECTIONAL_DELTA -> Page.HANDBOOK_DIRECTIONAL_DELTA
                        HandbookAntenna.BIG_WHEEL -> Page.HANDBOOK_BIG_WHEEL
                        HandbookAntenna.BATWING -> Page.HANDBOOK_BATWING
                        HandbookAntenna.ALFORD -> Page.HANDBOOK_ALFORD
                        HandbookAntenna.MALTESE_CROSS -> Page.HANDBOOK_MALTESE_CROSS
                        HandbookAntenna.PAIRED_HELIX -> Page.HANDBOOK_PAIRED_HELIX
                        HandbookAntenna.DL7QZ -> Page.HANDBOOK_DL7QZ
                        HandbookAntenna.BOW_TIE -> Page.HANDBOOK_BOW_TIE
                        HandbookAntenna.ROD_FAN -> Page.HANDBOOK_ROD_FAN
                        HandbookAntenna.ANGLED_PLANAR -> Page.HANDBOOK_ANGLED_PLANAR
                        HandbookAntenna.FLAT_REFLECTOR -> Page.HANDBOOK_FLAT_REFLECTOR
                        HandbookAntenna.STACKED_REFLECTOR -> Page.HANDBOOK_STACKED_REFLECTOR
                        HandbookAntenna.CORNER_REFLECTOR -> Page.HANDBOOK_CORNER_REFLECTOR
                        HandbookAntenna.LONG_BACKFIRE -> Page.HANDBOOK_LONG_BACKFIRE
                        HandbookAntenna.SHORT_BACKFIRE -> Page.HANDBOOK_SHORT_BACKFIRE
                        HandbookAntenna.PLANAR_SLOT -> Page.HANDBOOK_PLANAR_SLOT
                        HandbookAntenna.FOLDED_SLOT -> Page.HANDBOOK_FOLDED_SLOT
                        HandbookAntenna.CYLINDRICAL_SLOT -> Page.HANDBOOK_CYLINDRICAL_SLOT
                        HandbookAntenna.CONTOUR_SLOT -> Page.HANDBOOK_CONTOUR_SLOT
                        HandbookAntenna.FIVE_EIGHTHS -> Page.HANDBOOK_FIVE_EIGHTHS
                        HandbookAntenna.VERTICAL_COLLINEAR -> Page.HANDBOOK_VERTICAL_COLLINEAR
                        HandbookAntenna.DDRR -> Page.HANDBOOK_DDRR
                        HandbookAntenna.X_QUAD -> Page.HANDBOOK_X_QUAD
                        HandbookAntenna.DIRECTIONAL_VHF_RING -> Page.HANDBOOK_DIRECTIONAL_VHF_RING
                        HandbookAntenna.WINDOW_QUAD -> Page.HANDBOOK_WINDOW_QUAD
                        HandbookAntenna.MOBILE_HF_WHIP -> Page.HANDBOOK_MOBILE_HF_WHIP
                        HandbookAntenna.FERRITE_ROD -> Page.HANDBOOK_FERRITE_ROD
                        HandbookAntenna.ACTIVE_MONOPOLE -> Page.HANDBOOK_ACTIVE_MONOPOLE
                        HandbookAntenna.ACTIVE_LOOP -> Page.HANDBOOK_ACTIVE_LOOP
                        HandbookAntenna.WINDOM -> Page.HANDBOOK_WINDOM
                        HandbookAntenna.END_FED_ZEPP -> Page.HANDBOOK_END_FED_ZEPP
                        HandbookAntenna.FUCHS -> Page.HANDBOOK_FUCHS
                        HandbookAntenna.EXTENDED_DOUBLE_ZEPP -> Page.HANDBOOK_EXTENDED_DOUBLE_ZEPP
                        HandbookAntenna.INVERTED_L_WIRE -> Page.HANDBOOK_INVERTED_L_WIRE
                        HandbookAntenna.TERMINATED_V -> Page.HANDBOOK_TERMINATED_V
                        HandbookAntenna.BRUCE_ARRAY -> Page.HANDBOOK_BRUCE_ARRAY
                        HandbookAntenna.STERBA_CURTAIN -> Page.HANDBOOK_STERBA_CURTAIN
                        HandbookAntenna.W8JK -> Page.HANDBOOK_W8JK
                        HandbookAntenna.ZL_SPECIAL -> Page.HANDBOOK_ZL_SPECIAL
                        HandbookAntenna.REVERSIBLE_BEAM -> Page.HANDBOOK_REVERSIBLE_BEAM
                        HandbookAntenna.G6LX_RECTANGULAR_LOOP -> Page.HANDBOOK_G6LX_RECTANGULAR_LOOP
                        HandbookAntenna.G4ZU_BIRDCAGE -> Page.HANDBOOK_G4ZU_BIRDCAGE
                        HandbookAntenna.DL2FA_DRIVEN_QUAD -> Page.HANDBOOK_DL2FA_DRIVEN_QUAD
                        HandbookAntenna.SWISS_QUAD -> Page.HANDBOOK_SWISS_QUAD
                        HandbookAntenna.DJ4VM_MULTIBAND_QUAD -> Page.HANDBOOK_DJ4VM_MULTIBAND_QUAD
                        HandbookAntenna.VK2AOU_TRIBAND_QUAD -> Page.HANDBOOK_VK2AOU_TRIBAND_QUAD
                        HandbookAntenna.COMPACT_DUAL_BAND_DELTA -> Page.HANDBOOK_COMPACT_DUAL_BAND_DELTA
                        HandbookAntenna.WA0UDJ_TRIBAND_DELTA -> Page.HANDBOOK_WA0UDJ_TRIBAND_DELTA
                        HandbookAntenna.HB9ADQ_MULTIBAND_DELTA -> Page.HANDBOOK_HB9ADQ_MULTIBAND_DELTA
                        HandbookAntenna.KH6OR_DUAL_BAND_YAGI -> Page.HANDBOOK_KH6OR_DUAL_BAND_YAGI
                        HandbookAntenna.W8FYR_DUAL_BAND_YAGI -> Page.HANDBOOK_W8FYR_DUAL_BAND_YAGI
                        HandbookAntenna.W4KFC_DUAL_BAND_YAGI -> Page.HANDBOOK_W4KFC_DUAL_BAND_YAGI
                        HandbookAntenna.VK2AZN -> Page.HANDBOOK_VK2AZN
                        HandbookAntenna.VK2AZN_DUAL -> Page.HANDBOOK_VK2AZN_DUAL
                        HandbookAntenna.TRAP_VERTICAL -> Page.HANDBOOK_TRAP_VERTICAL
                        HandbookAntenna.DK9FN -> Page.HANDBOOK_DK9FN
                        HandbookAntenna.W1JF -> Page.HANDBOOK_W1JF
                        HandbookAntenna.HALF_WAVE_DDRR -> Page.HANDBOOK_HALF_WAVE_DDRR
                        HandbookAntenna.VERTICAL_T2FD -> Page.HANDBOOK_VERTICAL_T2FD
                        HandbookAntenna.W5WEU -> Page.HANDBOOK_W5WEU
                        HandbookAntenna.TLDL -> Page.HANDBOOK_TLDL
                        HandbookAntenna.HALF_DELTA -> Page.HANDBOOK_HALF_DELTA
                        HandbookAntenna.PA0LU -> Page.HANDBOOK_PA0LU
                        HandbookAntenna.QH_BEAM -> Page.HANDBOOK_QH_BEAM
                        HandbookAntenna.DL6WD_DELTA -> Page.HANDBOOK_DL6WD_DELTA
                        HandbookAntenna.DL4KCJ_HELIX -> Page.HANDBOOK_DL4KCJ_HELIX
                        HandbookAntenna.FERRIS_WHEEL -> Page.HANDBOOK_FERRIS_WHEEL
                        HandbookAntenna.AMA2_DK5CZ -> Page.HANDBOOK_AMA2_DK5CZ
                        HandbookAntenna.EMGL_DL2FA -> Page.HANDBOOK_EMGL_DL2FA
                        HandbookAntenna.DK1MM_SIX_METER_LOOP -> Page.HANDBOOK_DK1MM_SIX_METER_LOOP
                        HandbookAntenna.G0JXU_MOBILE_LOOP -> Page.HANDBOOK_G0JXU_MOBILE_LOOP
                        HandbookAntenna.W5QJR_OCTAGONAL_LOOP -> Page.HANDBOOK_W5QJR_OCTAGONAL_LOOP
                        HandbookAntenna.G2BZQ_TOP_BAND_FERRITER -> Page.HANDBOOK_G2BZQ_TOP_BAND_FERRITER
                        HandbookAntenna.DL7PE_SQUARE_LOOP -> Page.HANDBOOK_DL7PE_SQUARE_LOOP
                        HandbookAntenna.DL6RAL_COPPER_LOOP -> Page.HANDBOOK_DL6RAL_COPPER_LOOP
                        HandbookAntenna.DF8UL_MOVING_PLATE_LOOP -> Page.HANDBOOK_DF8UL_MOVING_PLATE_LOOP
                        HandbookAntenna.YAGI_145_FOLDED -> Page.HANDBOOK_YAGI_145_FOLDED
                        HandbookAntenna.YAGI_145_NARROW -> Page.HANDBOOK_YAGI_145_NARROW
                        HandbookAntenna.YAGI_145_SIX -> Page.HANDBOOK_YAGI_145_SIX
                        HandbookAntenna.YAGI_145_NINE -> Page.HANDBOOK_YAGI_145_NINE
                        HandbookAntenna.YAGI_70CM_FOUR -> Page.HANDBOOK_YAGI_70CM_FOUR
                        HandbookAntenna.YAGI_70CM_SIX -> Page.HANDBOOK_YAGI_70CM_SIX
                        HandbookAntenna.YAGI_DL2RSX -> Page.HANDBOOK_YAGI_DL2RSX
                        HandbookAntenna.YAGI_DL6WU_2M -> Page.HANDBOOK_YAGI_DL6WU_2M
                        HandbookAntenna.YAGI_2M_PORTABLE_SEVEN -> Page.HANDBOOK_YAGI_2M_PORTABLE_SEVEN
                        HandbookAntenna.YAGI_OK1DE -> Page.HANDBOOK_YAGI_OK1DE
                        HandbookAntenna.YAGI_DL6WU_70CM -> Page.HANDBOOK_YAGI_DL6WU_70CM
                        HandbookAntenna.YAGI_70CM_WIDE -> Page.HANDBOOK_YAGI_70CM_WIDE
                        HandbookAntenna.FOUR_BAY_VHF_ARRAY -> Page.HANDBOOK_FOUR_BAY_VHF_ARRAY
                        HandbookAntenna.FOUR_BAY_REFLECTOR_ARRAY -> Page.HANDBOOK_FOUR_BAY_REFLECTOR_ARRAY
                        HandbookAntenna.THREE_BAY_VHF_ARRAY -> Page.HANDBOOK_THREE_BAY_VHF_ARRAY
                        HandbookAntenna.FIVE_BAY_VHF_ARRAY -> Page.HANDBOOK_FIVE_BAY_VHF_ARRAY
                        HandbookAntenna.SECTIONED_VHF_ARRAY -> Page.HANDBOOK_SECTIONED_VHF_ARRAY
                        HandbookAntenna.TWELVE_ELEMENT_VHF_ARRAY -> Page.HANDBOOK_TWELVE_ELEMENT_VHF_ARRAY
                        HandbookAntenna.SIXTEEN_ELEMENT_VHF_ARRAY -> Page.HANDBOOK_SIXTEEN_ELEMENT_VHF_ARRAY
                        HandbookAntenna.TWELVE_ELEMENT_UHF_ARRAY -> Page.HANDBOOK_TWELVE_ELEMENT_UHF_ARRAY
                        HandbookAntenna.DL6MH_REFLECTOR_ARRAY -> Page.HANDBOOK_DL6MH_REFLECTOR_ARRAY
                        HandbookAntenna.NO_SWITCH_GROUND_PLANE -> Page.HANDBOOK_NO_SWITCH_GROUND_PLANE
                        HandbookAntenna.OD5CG -> Page.HANDBOOK_OD5CG
                        HandbookAntenna.DL2EO -> Page.HANDBOOK_DL2EO
                        HandbookAntenna.LA1EI -> Page.HANDBOOK_LA1EI
                        HandbookAntenna.WB1FSB -> Page.HANDBOOK_WB1FSB
                        HandbookAntenna.TRIBAND_GROUND_PLANE -> Page.HANDBOOK_TRIBAND_GROUND_PLANE
                        HandbookAntenna.SWITCHED_GROUND_PLANE -> Page.HANDBOOK_SWITCHED_GROUND_PLANE
                        HandbookAntenna.MULTEE -> Page.HANDBOOK_MULTEE
                        HandbookAntenna.COAX_VERTICAL -> Page.HANDBOOK_COAX_VERTICAL
                        HandbookAntenna.HILLE_T -> Page.HANDBOOK_HILLE_T
                        HandbookAntenna.SLEEVE_DIPOLE -> Page.HANDBOOK_SLEEVE_DIPOLE
                        HandbookAntenna.TELERANA -> Page.HANDBOOK_TELERANA
                        HandbookAntenna.K4EWG_V -> Page.HANDBOOK_K4EWG_V
                        HandbookAntenna.LOG_YAG -> Page.HANDBOOK_LOG_YAG
                        HandbookAntenna.LOW_BASE_QUAD -> Page.HANDBOOK_LOW_BASE_QUAD
                        HandbookAntenna.W2EGH_DELTA -> Page.HANDBOOK_W2EGH_DELTA
                        HandbookAntenna.NESTED_DUAL_BAND_DELTA -> Page.HANDBOOK_NESTED_DUAL_BAND_DELTA
                        HandbookAntenna.KC6T_QUAD -> Page.HANDBOOK_KC6T_QUAD
                        HandbookAntenna.THREE_FIVE_ELEMENT_QUAD -> Page.HANDBOOK_THREE_FIVE_ELEMENT_QUAD
                        HandbookAntenna.FOUR_ELEMENT_QUAD -> Page.HANDBOOK_FOUR_ELEMENT_QUAD
                        HandbookAntenna.GUYED_QUAD -> Page.HANDBOOK_GUYED_QUAD
                        HandbookAntenna.CQPA -> Page.HANDBOOK_CQPA
                        HandbookAntenna.W4NNQ -> Page.HANDBOOK_W4NNQ
                        HandbookAntenna.VK2ABQ -> Page.HANDBOOK_VK2ABQ
                    }
                }
                CompositionLocalProvider(LocalHandbookBookmarkControls provides bookmarkControls) {
                RecordCalculatorContent(recordRestore?.takeIf { it.page == page }) {
                when (page) {
                    Page.ANTENNA_HANDBOOK -> screenStates.SaveableStateProvider("antenna-handbook") {
                        AntennaHandbookScreen(
                            bookmarkCount = bookmarkedAntennas.size,
                            onOpenBookmarks = { leaveInput(); page = Page.HANDBOOK_BOOKMARKS },
                            onOpenCard = ::openHandbookCard,
                        )
                    }
                    Page.HANDBOOK_BOOKMARKS -> screenStates.SaveableStateProvider("handbook-bookmarks") {
                        HandbookBookmarksScreen(bookmarkedAntennas, ::openHandbookCard)
                    }
                    Page.HANDBOOK_DIPOLE -> screenStates.SaveableStateProvider("handbook-dipole") {
                        HandbookCardScreen(HandbookAntenna.DIPOLE, onOpenCalculator = {
                            leaveInput()
                            guideVisits = guideVisits + GuideVisit(
                                Page.HANDBOOK_SIZING, menuParents.size, settings.section, Page.HANDBOOK_DIPOLE,
                            )
                            onEvent(CalculatorEvent.Settings(settings.copy(section = Section.SIZING)))
                            page = Page.HANDBOOK_SIZING
                        })
                    }
                    Page.HANDBOOK_GROUND_PLANE -> screenStates.SaveableStateProvider("handbook-ground-plane") {
                        HandbookCardScreen(HandbookAntenna.GROUND_PLANE, onOpenCalculator = {
                            leaveInput()
                            guideVisits = guideVisits + GuideVisit(
                                Page.GROUND_PLANE, menuParents.size, null, Page.HANDBOOK_GROUND_PLANE,
                            )
                            page = Page.GROUND_PLANE
                        })
                    }
                    Page.HANDBOOK_J_POLE -> screenStates.SaveableStateProvider("handbook-j-pole") {
                        HandbookCardScreen(HandbookAntenna.J_POLE, onOpenCalculator = {
                            leaveInput()
                            guideVisits = guideVisits + GuideVisit(
                                Page.J_POLE, menuParents.size, null, Page.HANDBOOK_J_POLE,
                            )
                            page = Page.J_POLE
                        })
                    }
                    Page.HANDBOOK_SLIM_JIM -> screenStates.SaveableStateProvider("handbook-slim-jim") {
                        HandbookCardScreen(HandbookAntenna.SLIM_JIM, onOpenCalculator = {
                            leaveInput()
                            guideVisits = guideVisits + GuideVisit(
                                Page.SLIM_JIM, menuParents.size, null, Page.HANDBOOK_SLIM_JIM,
                            )
                            page = Page.SLIM_JIM
                        })
                    }
                    Page.HANDBOOK_QUAD, Page.HANDBOOK_DELTA -> {
                        val cardPage = page
                        val isSquare = cardPage == Page.HANDBOOK_QUAD
                        val antenna = if (isSquare) HandbookAntenna.QUAD else HandbookAntenna.DELTA
                        val shape = if (isSquare) LoopShape.SQUARE else LoopShape.TRIANGLE
                        screenStates.SaveableStateProvider("handbook-${antenna.id}") {
                            HandbookCardScreen(antenna, onOpenCalculator = {
                                leaveInput()
                                guideVisits = guideVisits + GuideVisit(
                                    Page.FULL_WAVE_LOOP, menuParents.size, null, cardPage,
                                )
                                val draft = currentState().draft.fullWaveLoop
                                if (draft.shape != shape) {
                                    onEvent(CalculatorEvent.FullWaveLoop(draft.chooseShape(shape)))
                                }
                                page = Page.FULL_WAVE_LOOP
                            })
                        }
                    }
                    Page.HANDBOOK_HB9CV -> screenStates.SaveableStateProvider("handbook-hb9cv") {
                        HandbookCardScreen(HandbookAntenna.HB9CV, onOpenCalculator = {
                            leaveInput()
                            guideVisits = guideVisits + GuideVisit(
                                Page.HB9CV, menuParents.size, null, Page.HANDBOOK_HB9CV,
                            )
                            page = Page.HB9CV
                        })
                    }
                    Page.HANDBOOK_YAGI -> screenStates.SaveableStateProvider("handbook-yagi") {
                        HandbookCardScreen(HandbookAntenna.YAGI, onOpenCalculator = {
                            leaveInput()
                            guideVisits = guideVisits + GuideVisit(
                                Page.YAGI_CALCULATOR, menuParents.size, null, Page.HANDBOOK_YAGI,
                            )
                            page = Page.YAGI_CALCULATOR
                        })
                    }
                    Page.HANDBOOK_INVERTED_V -> screenStates.SaveableStateProvider("handbook-inverted-v") {
                        HandbookCardScreen(HandbookAntenna.INVERTED_V, onOpenCalculator = {
                            leaveInput()
                            guideVisits = guideVisits + GuideVisit(
                                Page.INVERTED_V, menuParents.size, null, Page.HANDBOOK_INVERTED_V,
                            )
                            page = Page.INVERTED_V
                        })
                    }
                    Page.HANDBOOK_MOXON -> screenStates.SaveableStateProvider("handbook-moxon") {
                        HandbookCardScreen(HandbookAntenna.MOXON, onOpenCalculator = {
                            leaveInput()
                            guideVisits = guideVisits + GuideVisit(
                                Page.MOXON, menuParents.size, null, Page.HANDBOOK_MOXON,
                            )
                            page = Page.MOXON
                        })
                    }
                    Page.HANDBOOK_HALO -> screenStates.SaveableStateProvider("handbook-halo") {
                        HandbookCardScreen(HandbookAntenna.HALO, onOpenCalculator = {
                            leaveInput()
                            haloRestore = null
                            guideVisits = guideVisits + GuideVisit(
                                Page.HALO_CB, menuParents.size, null, Page.HANDBOOK_HALO,
                            )
                            page = Page.HALO_CB
                        })
                    }
                    Page.HANDBOOK_TRAP -> screenStates.SaveableStateProvider("handbook-trap") {
                        HandbookCardScreen(HandbookAntenna.TRAP, onOpenCalculator = {
                            leaveInput()
                            trapRestore = null
                            guideVisits = guideVisits + GuideVisit(
                                Page.TRAP_DIPOLE, menuParents.size, null, Page.HANDBOOK_TRAP,
                            )
                            page = Page.TRAP_DIPOLE
                        })
                    }
                    Page.HANDBOOK_CANTENNA -> screenStates.SaveableStateProvider("handbook-cantenna") {
                        HandbookCardScreen(HandbookAntenna.CANTENNA, onOpenCalculator = {
                            leaveInput()
                            guideVisits = guideVisits + GuideVisit(
                                Page.CANTENNA, menuParents.size, null, Page.HANDBOOK_CANTENNA,
                            )
                            page = Page.CANTENNA
                        })
                    }
                    Page.HANDBOOK_DISCONE -> screenStates.SaveableStateProvider("handbook-discone") {
                        HandbookCardScreen(HandbookAntenna.DISCONE)
                    }
                    Page.HANDBOOK_FOLDED -> screenStates.SaveableStateProvider("handbook-folded") {
                        HandbookCardScreen(HandbookAntenna.FOLDED)
                    }
                    Page.HANDBOOK_G5RV -> screenStates.SaveableStateProvider("handbook-g5rv") {
                        HandbookCardScreen(HandbookAntenna.G5RV)
                    }
                    Page.HANDBOOK_ZS6BKW -> screenStates.SaveableStateProvider("handbook-zs6bkw") {
                        HandbookCardScreen(HandbookAntenna.ZS6BKW)
                    }
                    Page.HANDBOOK_LPDA -> screenStates.SaveableStateProvider("handbook-lpda") {
                        HandbookCardScreen(HandbookAntenna.LPDA)
                    }
                    Page.HANDBOOK_BICONICAL -> screenStates.SaveableStateProvider("handbook-biconical") {
                        HandbookCardScreen(HandbookAntenna.BICONICAL)
                    }
                    Page.HANDBOOK_T2FD -> screenStates.SaveableStateProvider("handbook-t2fd") {
                        HandbookCardScreen(HandbookAntenna.T2FD)
                    }
                    Page.HANDBOOK_RHOMBIC -> screenStates.SaveableStateProvider("handbook-rhombic") {
                        HandbookCardScreen(HandbookAntenna.RHOMBIC)
                    }
                    Page.HANDBOOK_BEVERAGE -> screenStates.SaveableStateProvider("handbook-beverage") {
                        HandbookCardScreen(HandbookAntenna.BEVERAGE)
                    }
                    Page.HANDBOOK_SMALL_LOOP -> screenStates.SaveableStateProvider("handbook-small-loop") {
                        HandbookCardScreen(HandbookAntenna.SMALL_LOOP)
                    }
                    Page.HANDBOOK_TURNSTILE -> screenStates.SaveableStateProvider("handbook-turnstile") {
                        HandbookCardScreen(HandbookAntenna.TURNSTILE)
                    }
                    Page.HANDBOOK_AXIAL_HELIX -> screenStates.SaveableStateProvider("handbook-axial-helix") {
                        HandbookCardScreen(HandbookAntenna.AXIAL_HELIX)
                    }
                    Page.HANDBOOK_QUAGI -> screenStates.SaveableStateProvider("handbook-quagi") {
                        HandbookCardScreen(HandbookAntenna.QUAGI)
                    }
                    Page.HANDBOOK_DOUBLE_QUAD -> screenStates.SaveableStateProvider("handbook-double-quad") {
                        HandbookCardScreen(HandbookAntenna.DOUBLE_QUAD)
                    }
                    Page.HANDBOOK_DIRECTIONAL_DELTA -> screenStates.SaveableStateProvider("handbook-directional-delta") {
                        HandbookCardScreen(HandbookAntenna.DIRECTIONAL_DELTA)
                    }
                    Page.HANDBOOK_BIG_WHEEL -> screenStates.SaveableStateProvider("handbook-big-wheel") {
                        HandbookCardScreen(HandbookAntenna.BIG_WHEEL)
                    }
                    Page.HANDBOOK_BATWING -> screenStates.SaveableStateProvider("handbook-batwing") {
                        HandbookCardScreen(HandbookAntenna.BATWING)
                    }
                    Page.HANDBOOK_ALFORD -> screenStates.SaveableStateProvider("handbook-alford") {
                        HandbookCardScreen(HandbookAntenna.ALFORD)
                    }
                    Page.HANDBOOK_MALTESE_CROSS -> screenStates.SaveableStateProvider("handbook-maltese-cross") {
                        HandbookCardScreen(HandbookAntenna.MALTESE_CROSS)
                    }
                    Page.HANDBOOK_SHORT_BACKFIRE -> screenStates.SaveableStateProvider("handbook-short-backfire") {
                        HandbookCardScreen(HandbookAntenna.SHORT_BACKFIRE)
                    }
                    Page.HANDBOOK_PLANAR_SLOT -> screenStates.SaveableStateProvider("handbook-planar-slot") {
                        HandbookCardScreen(HandbookAntenna.PLANAR_SLOT)
                    }
                    Page.HANDBOOK_FOLDED_SLOT -> screenStates.SaveableStateProvider("handbook-folded-slot") {
                        HandbookCardScreen(HandbookAntenna.FOLDED_SLOT)
                    }
                    Page.HANDBOOK_CYLINDRICAL_SLOT -> screenStates.SaveableStateProvider("handbook-cylindrical-slot") {
                        HandbookCardScreen(HandbookAntenna.CYLINDRICAL_SLOT)
                    }
                    Page.HANDBOOK_CONTOUR_SLOT -> screenStates.SaveableStateProvider("handbook-contour-slot") {
                        HandbookCardScreen(HandbookAntenna.CONTOUR_SLOT)
                    }
                    Page.HANDBOOK_FIVE_EIGHTHS -> screenStates.SaveableStateProvider("handbook-five-eighths") {
                        HandbookCardScreen(HandbookAntenna.FIVE_EIGHTHS)
                    }
                    Page.HANDBOOK_VERTICAL_COLLINEAR -> screenStates.SaveableStateProvider("handbook-vertical-collinear") {
                        HandbookCardScreen(HandbookAntenna.VERTICAL_COLLINEAR)
                    }
                    Page.HANDBOOK_DDRR -> screenStates.SaveableStateProvider("handbook-ddrr") {
                        HandbookCardScreen(HandbookAntenna.DDRR)
                    }
                    Page.HANDBOOK_X_QUAD -> screenStates.SaveableStateProvider("handbook-x-quad") {
                        HandbookCardScreen(HandbookAntenna.X_QUAD)
                    }
                    Page.HANDBOOK_DIRECTIONAL_VHF_RING -> screenStates.SaveableStateProvider("handbook-directional-vhf-ring") {
                        HandbookCardScreen(HandbookAntenna.DIRECTIONAL_VHF_RING)
                    }
                    Page.HANDBOOK_WINDOW_QUAD -> screenStates.SaveableStateProvider("handbook-window-quad") {
                        HandbookCardScreen(HandbookAntenna.WINDOW_QUAD)
                    }
                    Page.HANDBOOK_MOBILE_HF_WHIP -> screenStates.SaveableStateProvider("handbook-mobile-hf-whip") {
                        HandbookCardScreen(HandbookAntenna.MOBILE_HF_WHIP)
                    }
                    Page.HANDBOOK_FERRITE_ROD -> screenStates.SaveableStateProvider("handbook-ferrite-rod") {
                        HandbookCardScreen(HandbookAntenna.FERRITE_ROD)
                    }
                    Page.HANDBOOK_ACTIVE_MONOPOLE -> screenStates.SaveableStateProvider("handbook-active-monopole") {
                        HandbookCardScreen(HandbookAntenna.ACTIVE_MONOPOLE)
                    }
                    Page.HANDBOOK_ACTIVE_LOOP -> screenStates.SaveableStateProvider("handbook-active-loop") {
                        HandbookCardScreen(HandbookAntenna.ACTIVE_LOOP)
                    }
                    Page.HANDBOOK_WINDOM -> screenStates.SaveableStateProvider("handbook-windom") {
                        HandbookCardScreen(HandbookAntenna.WINDOM)
                    }
                    Page.HANDBOOK_END_FED_ZEPP -> screenStates.SaveableStateProvider("handbook-end-fed-zepp") {
                        HandbookCardScreen(HandbookAntenna.END_FED_ZEPP)
                    }
                    Page.HANDBOOK_FUCHS -> screenStates.SaveableStateProvider("handbook-fuchs") {
                        HandbookCardScreen(HandbookAntenna.FUCHS)
                    }
                    Page.HANDBOOK_EXTENDED_DOUBLE_ZEPP -> screenStates.SaveableStateProvider("handbook-extended-double-zepp") {
                        HandbookCardScreen(HandbookAntenna.EXTENDED_DOUBLE_ZEPP)
                    }
                    Page.HANDBOOK_INVERTED_L_WIRE -> screenStates.SaveableStateProvider("handbook-inverted-l-wire") {
                        HandbookCardScreen(HandbookAntenna.INVERTED_L_WIRE)
                    }
                    Page.HANDBOOK_TERMINATED_V -> screenStates.SaveableStateProvider("handbook-terminated-v") {
                        HandbookCardScreen(HandbookAntenna.TERMINATED_V)
                    }
                    Page.HANDBOOK_BRUCE_ARRAY -> screenStates.SaveableStateProvider("handbook-bruce-array") {
                        HandbookCardScreen(HandbookAntenna.BRUCE_ARRAY)
                    }
                    Page.HANDBOOK_STERBA_CURTAIN -> screenStates.SaveableStateProvider("handbook-sterba-curtain") {
                        HandbookCardScreen(HandbookAntenna.STERBA_CURTAIN)
                    }
                    Page.HANDBOOK_W8JK -> screenStates.SaveableStateProvider("handbook-w8jk") {
                        HandbookCardScreen(HandbookAntenna.W8JK)
                    }
                    Page.HANDBOOK_ZL_SPECIAL -> screenStates.SaveableStateProvider("handbook-zl-special") {
                        HandbookCardScreen(HandbookAntenna.ZL_SPECIAL)
                    }
                    Page.HANDBOOK_REVERSIBLE_BEAM -> screenStates.SaveableStateProvider("handbook-reversible-beam") {
                        HandbookCardScreen(HandbookAntenna.REVERSIBLE_BEAM)
                    }
                    Page.HANDBOOK_G6LX_RECTANGULAR_LOOP -> screenStates.SaveableStateProvider("handbook-g6lx-rectangular-loop") {
                        HandbookCardScreen(HandbookAntenna.G6LX_RECTANGULAR_LOOP)
                    }
                    Page.HANDBOOK_G4ZU_BIRDCAGE -> screenStates.SaveableStateProvider("handbook-g4zu-birdcage") {
                        HandbookCardScreen(HandbookAntenna.G4ZU_BIRDCAGE)
                    }
                    Page.HANDBOOK_DL2FA_DRIVEN_QUAD -> screenStates.SaveableStateProvider("handbook-dl2fa-driven-quad") {
                        HandbookCardScreen(HandbookAntenna.DL2FA_DRIVEN_QUAD)
                    }
                    Page.HANDBOOK_SWISS_QUAD -> screenStates.SaveableStateProvider("handbook-swiss-quad") {
                        HandbookCardScreen(HandbookAntenna.SWISS_QUAD)
                    }
                    Page.HANDBOOK_DJ4VM_MULTIBAND_QUAD -> screenStates.SaveableStateProvider("handbook-dj4vm-multiband-quad") {
                        HandbookCardScreen(HandbookAntenna.DJ4VM_MULTIBAND_QUAD)
                    }
                    Page.HANDBOOK_VK2AOU_TRIBAND_QUAD -> screenStates.SaveableStateProvider("handbook-vk2aou-triband-quad") {
                        HandbookCardScreen(HandbookAntenna.VK2AOU_TRIBAND_QUAD)
                    }
                    Page.HANDBOOK_COMPACT_DUAL_BAND_DELTA -> screenStates.SaveableStateProvider("handbook-compact-dual-band-delta") {
                        HandbookCardScreen(HandbookAntenna.COMPACT_DUAL_BAND_DELTA)
                    }
                    Page.HANDBOOK_WA0UDJ_TRIBAND_DELTA -> screenStates.SaveableStateProvider("handbook-wa0udj-triband-delta") {
                        HandbookCardScreen(HandbookAntenna.WA0UDJ_TRIBAND_DELTA)
                    }
                    Page.HANDBOOK_HB9ADQ_MULTIBAND_DELTA -> screenStates.SaveableStateProvider("handbook-hb9adq-multiband-delta") {
                        HandbookCardScreen(HandbookAntenna.HB9ADQ_MULTIBAND_DELTA)
                    }
                    Page.HANDBOOK_KH6OR_DUAL_BAND_YAGI -> screenStates.SaveableStateProvider("handbook-kh6or-dual-band-yagi") {
                        HandbookCardScreen(HandbookAntenna.KH6OR_DUAL_BAND_YAGI)
                    }
                    Page.HANDBOOK_W8FYR_DUAL_BAND_YAGI -> screenStates.SaveableStateProvider("handbook-w8fyr-dual-band-yagi") {
                        HandbookCardScreen(HandbookAntenna.W8FYR_DUAL_BAND_YAGI)
                    }
                    Page.HANDBOOK_VK2ABQ -> screenStates.SaveableStateProvider("handbook-vk2abq") {
                        HandbookCardScreen(HandbookAntenna.VK2ABQ)
                    }
                    Page.HANDBOOK_W4NNQ -> screenStates.SaveableStateProvider("handbook-w4nnq") {
                        HandbookCardScreen(HandbookAntenna.W4NNQ)
                    }
                    Page.HANDBOOK_CQPA -> screenStates.SaveableStateProvider("handbook-cqpa") {
                        HandbookCardScreen(HandbookAntenna.CQPA)
                    }
                    Page.HANDBOOK_GUYED_QUAD -> screenStates.SaveableStateProvider("handbook-guyed_quad") {
                        HandbookCardScreen(HandbookAntenna.GUYED_QUAD)
                    }
                    Page.HANDBOOK_FOUR_ELEMENT_QUAD -> screenStates.SaveableStateProvider("handbook-four_element_quad") {
                        HandbookCardScreen(HandbookAntenna.FOUR_ELEMENT_QUAD)
                    }
                    Page.HANDBOOK_THREE_FIVE_ELEMENT_QUAD -> screenStates.SaveableStateProvider("handbook-three_five_element_quad") {
                        HandbookCardScreen(HandbookAntenna.THREE_FIVE_ELEMENT_QUAD)
                    }
                    Page.HANDBOOK_KC6T_QUAD -> screenStates.SaveableStateProvider("handbook-kc6t_quad") {
                        HandbookCardScreen(HandbookAntenna.KC6T_QUAD)
                    }
                    Page.HANDBOOK_NESTED_DUAL_BAND_DELTA -> screenStates.SaveableStateProvider("handbook-nested_dual_band_delta") {
                        HandbookCardScreen(HandbookAntenna.NESTED_DUAL_BAND_DELTA)
                    }
                    Page.HANDBOOK_W2EGH_DELTA -> screenStates.SaveableStateProvider("handbook-w2egh_delta") {
                        HandbookCardScreen(HandbookAntenna.W2EGH_DELTA)
                    }
                    Page.HANDBOOK_LOW_BASE_QUAD -> screenStates.SaveableStateProvider("handbook-low_base_quad") {
                        HandbookCardScreen(HandbookAntenna.LOW_BASE_QUAD)
                    }
                    Page.HANDBOOK_LOG_YAG -> screenStates.SaveableStateProvider("handbook-log_yag") {
                        HandbookCardScreen(HandbookAntenna.LOG_YAG)
                    }
                    Page.HANDBOOK_K4EWG_V -> screenStates.SaveableStateProvider("handbook-k4ewg_v") {
                        HandbookCardScreen(HandbookAntenna.K4EWG_V)
                    }
                    Page.HANDBOOK_TELERANA -> screenStates.SaveableStateProvider("handbook-telerana") {
                        HandbookCardScreen(HandbookAntenna.TELERANA)
                    }
                    Page.HANDBOOK_SLEEVE_DIPOLE -> screenStates.SaveableStateProvider("handbook-sleeve_dipole") {
                        HandbookCardScreen(HandbookAntenna.SLEEVE_DIPOLE)
                    }
                    Page.HANDBOOK_HILLE_T -> screenStates.SaveableStateProvider("handbook-hille_t") {
                        HandbookCardScreen(HandbookAntenna.HILLE_T)
                    }
                    Page.HANDBOOK_COAX_VERTICAL -> screenStates.SaveableStateProvider("handbook-coax_vertical") {
                        HandbookCardScreen(HandbookAntenna.COAX_VERTICAL)
                    }
                    Page.HANDBOOK_MULTEE -> screenStates.SaveableStateProvider("handbook-multee") {
                        HandbookCardScreen(HandbookAntenna.MULTEE)
                    }
                    Page.HANDBOOK_SWITCHED_GROUND_PLANE -> screenStates.SaveableStateProvider("handbook-switched_ground_plane") {
                        HandbookCardScreen(HandbookAntenna.SWITCHED_GROUND_PLANE)
                    }
                    Page.HANDBOOK_TRIBAND_GROUND_PLANE -> screenStates.SaveableStateProvider("handbook-triband_ground_plane") {
                        HandbookCardScreen(HandbookAntenna.TRIBAND_GROUND_PLANE)
                    }
                    Page.HANDBOOK_WB1FSB -> screenStates.SaveableStateProvider("handbook-wb1fsb") {
                        HandbookCardScreen(HandbookAntenna.WB1FSB)
                    }
                    Page.HANDBOOK_LA1EI -> screenStates.SaveableStateProvider("handbook-la1ei") {
                        HandbookCardScreen(HandbookAntenna.LA1EI)
                    }
                    Page.HANDBOOK_DL2EO -> screenStates.SaveableStateProvider("handbook-dl2eo") {
                        HandbookCardScreen(HandbookAntenna.DL2EO)
                    }
                    Page.HANDBOOK_OD5CG -> screenStates.SaveableStateProvider("handbook-od5cg") {
                        HandbookCardScreen(HandbookAntenna.OD5CG)
                    }
                    Page.HANDBOOK_NO_SWITCH_GROUND_PLANE -> screenStates.SaveableStateProvider("handbook-no_switch_ground_plane") {
                        HandbookCardScreen(HandbookAntenna.NO_SWITCH_GROUND_PLANE)
                    }
                    Page.HANDBOOK_VK2AZN -> screenStates.SaveableStateProvider("handbook-vk2azn") {
                        HandbookCardScreen(HandbookAntenna.VK2AZN)
                    }
                    Page.HANDBOOK_VK2AZN_DUAL -> screenStates.SaveableStateProvider("handbook-vk2azn-dual") {
                        HandbookCardScreen(HandbookAntenna.VK2AZN_DUAL)
                    }
                    Page.HANDBOOK_TRAP_VERTICAL -> screenStates.SaveableStateProvider("handbook-trap-vertical") {
                        HandbookCardScreen(HandbookAntenna.TRAP_VERTICAL)
                    }
                    Page.HANDBOOK_DK9FN -> screenStates.SaveableStateProvider("handbook-dk9fn") {
                        HandbookCardScreen(HandbookAntenna.DK9FN)
                    }
                    Page.HANDBOOK_W1JF -> screenStates.SaveableStateProvider("handbook-w1jf") {
                        HandbookCardScreen(HandbookAntenna.W1JF)
                    }
                    Page.HANDBOOK_HALF_WAVE_DDRR -> screenStates.SaveableStateProvider("handbook-half-wave-ddrr") {
                        HandbookCardScreen(HandbookAntenna.HALF_WAVE_DDRR)
                    }
                    Page.HANDBOOK_VERTICAL_T2FD -> screenStates.SaveableStateProvider("handbook-vertical-t2fd") {
                        HandbookCardScreen(HandbookAntenna.VERTICAL_T2FD)
                    }
                    Page.HANDBOOK_W5WEU -> screenStates.SaveableStateProvider("handbook-w5weu") {
                        HandbookCardScreen(HandbookAntenna.W5WEU)
                    }
                    Page.HANDBOOK_TLDL -> screenStates.SaveableStateProvider("handbook-tldl") {
                        HandbookCardScreen(HandbookAntenna.TLDL)
                    }
                    Page.HANDBOOK_HALF_DELTA -> screenStates.SaveableStateProvider("handbook-half-delta") {
                        HandbookCardScreen(HandbookAntenna.HALF_DELTA)
                    }
                    Page.HANDBOOK_PA0LU -> screenStates.SaveableStateProvider("handbook-pa0lu") {
                        HandbookCardScreen(HandbookAntenna.PA0LU)
                    }
                    Page.HANDBOOK_QH_BEAM -> screenStates.SaveableStateProvider("handbook-qh-beam") {
                        HandbookCardScreen(HandbookAntenna.QH_BEAM)
                    }
                    Page.HANDBOOK_DL6WD_DELTA -> screenStates.SaveableStateProvider("handbook-dl6wd-delta") {
                        HandbookCardScreen(HandbookAntenna.DL6WD_DELTA)
                    }
                    Page.HANDBOOK_DL4KCJ_HELIX -> screenStates.SaveableStateProvider("handbook-dl4kcj-helix") {
                        HandbookCardScreen(HandbookAntenna.DL4KCJ_HELIX)
                    }
                    Page.HANDBOOK_FERRIS_WHEEL -> screenStates.SaveableStateProvider("handbook-ferris-wheel") {
                        HandbookCardScreen(HandbookAntenna.FERRIS_WHEEL)
                    }
                    Page.HANDBOOK_AMA2_DK5CZ -> screenStates.SaveableStateProvider("handbook-ama2-dk5cz") {
                        HandbookCardScreen(HandbookAntenna.AMA2_DK5CZ)
                    }
                    Page.HANDBOOK_EMGL_DL2FA -> screenStates.SaveableStateProvider("handbook-emgl-dl2fa") {
                        HandbookCardScreen(HandbookAntenna.EMGL_DL2FA)
                    }
                    Page.HANDBOOK_DK1MM_SIX_METER_LOOP -> screenStates.SaveableStateProvider("handbook-dk1mm-six-meter-loop") {
                        HandbookCardScreen(HandbookAntenna.DK1MM_SIX_METER_LOOP)
                    }
                    Page.HANDBOOK_G0JXU_MOBILE_LOOP -> screenStates.SaveableStateProvider("handbook-g0jxu-mobile-loop") {
                        HandbookCardScreen(HandbookAntenna.G0JXU_MOBILE_LOOP)
                    }
                    Page.HANDBOOK_W5QJR_OCTAGONAL_LOOP -> screenStates.SaveableStateProvider("handbook-w5qjr-octagonal-loop") {
                        HandbookCardScreen(HandbookAntenna.W5QJR_OCTAGONAL_LOOP)
                    }
                    Page.HANDBOOK_G2BZQ_TOP_BAND_FERRITER -> screenStates.SaveableStateProvider("handbook-g2bzq-top-band-ferriter") {
                        HandbookCardScreen(HandbookAntenna.G2BZQ_TOP_BAND_FERRITER)
                    }
                    Page.HANDBOOK_DL7PE_SQUARE_LOOP -> screenStates.SaveableStateProvider("handbook-dl7pe-square-loop") {
                        HandbookCardScreen(HandbookAntenna.DL7PE_SQUARE_LOOP)
                    }
                    Page.HANDBOOK_DL6RAL_COPPER_LOOP -> screenStates.SaveableStateProvider("handbook-dl6ral-copper-loop") {
                        HandbookCardScreen(HandbookAntenna.DL6RAL_COPPER_LOOP)
                    }
                    Page.HANDBOOK_DF8UL_MOVING_PLATE_LOOP -> screenStates.SaveableStateProvider("handbook-df8ul-moving-plate-loop") {
                        HandbookCardScreen(HandbookAntenna.DF8UL_MOVING_PLATE_LOOP)
                    }
                    Page.HANDBOOK_YAGI_145_FOLDED -> screenStates.SaveableStateProvider("handbook-yagi-145-folded") {
                        HandbookCardScreen(HandbookAntenna.YAGI_145_FOLDED)
                    }
                    Page.HANDBOOK_YAGI_145_NARROW -> screenStates.SaveableStateProvider("handbook-yagi-145-narrow") {
                        HandbookCardScreen(HandbookAntenna.YAGI_145_NARROW)
                    }
                    Page.HANDBOOK_YAGI_145_SIX -> screenStates.SaveableStateProvider("handbook-yagi-145-six") {
                        HandbookCardScreen(HandbookAntenna.YAGI_145_SIX)
                    }
                    Page.HANDBOOK_YAGI_145_NINE -> screenStates.SaveableStateProvider("handbook-yagi-145-nine") {
                        HandbookCardScreen(HandbookAntenna.YAGI_145_NINE)
                    }
                    Page.HANDBOOK_YAGI_70CM_FOUR -> screenStates.SaveableStateProvider("handbook-yagi-70cm-four") {
                        HandbookCardScreen(HandbookAntenna.YAGI_70CM_FOUR)
                    }
                    Page.HANDBOOK_YAGI_70CM_SIX -> screenStates.SaveableStateProvider("handbook-yagi-70cm-six") {
                        HandbookCardScreen(HandbookAntenna.YAGI_70CM_SIX)
                    }
                    Page.HANDBOOK_YAGI_DL2RSX -> screenStates.SaveableStateProvider("handbook-yagi-dl2rsx") {
                        HandbookCardScreen(HandbookAntenna.YAGI_DL2RSX)
                    }
                    Page.HANDBOOK_YAGI_DL6WU_2M -> screenStates.SaveableStateProvider("handbook-yagi-dl6wu-2m") {
                        HandbookCardScreen(HandbookAntenna.YAGI_DL6WU_2M)
                    }
                    Page.HANDBOOK_YAGI_2M_PORTABLE_SEVEN -> screenStates.SaveableStateProvider("handbook-yagi-2m-portable-seven") {
                        HandbookCardScreen(HandbookAntenna.YAGI_2M_PORTABLE_SEVEN)
                    }
                    Page.HANDBOOK_YAGI_OK1DE -> screenStates.SaveableStateProvider("handbook-yagi-ok1de") {
                        HandbookCardScreen(HandbookAntenna.YAGI_OK1DE)
                    }
                    Page.HANDBOOK_YAGI_DL6WU_70CM -> screenStates.SaveableStateProvider("handbook-yagi-dl6wu-70cm") {
                        HandbookCardScreen(HandbookAntenna.YAGI_DL6WU_70CM)
                    }
                    Page.HANDBOOK_YAGI_70CM_WIDE -> screenStates.SaveableStateProvider("handbook-yagi-70cm-wide") {
                        HandbookCardScreen(HandbookAntenna.YAGI_70CM_WIDE)
                    }
                    Page.HANDBOOK_FOUR_BAY_VHF_ARRAY -> screenStates.SaveableStateProvider("handbook-four-bay-vhf-array") {
                        HandbookCardScreen(HandbookAntenna.FOUR_BAY_VHF_ARRAY)
                    }
                    Page.HANDBOOK_FOUR_BAY_REFLECTOR_ARRAY -> screenStates.SaveableStateProvider("handbook-four-bay-reflector-array") {
                        HandbookCardScreen(HandbookAntenna.FOUR_BAY_REFLECTOR_ARRAY)
                    }
                    Page.HANDBOOK_THREE_BAY_VHF_ARRAY -> screenStates.SaveableStateProvider("handbook-three-bay-vhf-array") {
                        HandbookCardScreen(HandbookAntenna.THREE_BAY_VHF_ARRAY)
                    }
                    Page.HANDBOOK_FIVE_BAY_VHF_ARRAY -> screenStates.SaveableStateProvider("handbook-five-bay-vhf-array") {
                        HandbookCardScreen(HandbookAntenna.FIVE_BAY_VHF_ARRAY)
                    }
                    Page.HANDBOOK_SECTIONED_VHF_ARRAY -> screenStates.SaveableStateProvider("handbook-sectioned-vhf-array") {
                        HandbookCardScreen(HandbookAntenna.SECTIONED_VHF_ARRAY)
                    }
                    Page.HANDBOOK_TWELVE_ELEMENT_VHF_ARRAY -> screenStates.SaveableStateProvider("handbook-twelve-element-vhf-array") {
                        HandbookCardScreen(HandbookAntenna.TWELVE_ELEMENT_VHF_ARRAY)
                    }
                    Page.HANDBOOK_SIXTEEN_ELEMENT_VHF_ARRAY -> screenStates.SaveableStateProvider("handbook-sixteen-element-vhf-array") {
                        HandbookCardScreen(HandbookAntenna.SIXTEEN_ELEMENT_VHF_ARRAY)
                    }
                    Page.HANDBOOK_TWELVE_ELEMENT_UHF_ARRAY -> screenStates.SaveableStateProvider("handbook-twelve-element-uhf-array") {
                        HandbookCardScreen(HandbookAntenna.TWELVE_ELEMENT_UHF_ARRAY)
                    }
                    Page.HANDBOOK_DL6MH_REFLECTOR_ARRAY -> screenStates.SaveableStateProvider("handbook-dl6mh-reflector-array") {
                        HandbookCardScreen(HandbookAntenna.DL6MH_REFLECTOR_ARRAY)
                    }
                    Page.HANDBOOK_W4KFC_DUAL_BAND_YAGI -> screenStates.SaveableStateProvider("handbook-w4kfc-dual-band-yagi") {
                        HandbookCardScreen(HandbookAntenna.W4KFC_DUAL_BAND_YAGI)
                    }
                    Page.HANDBOOK_LONG_BACKFIRE -> screenStates.SaveableStateProvider("handbook-long-backfire") {
                        HandbookCardScreen(HandbookAntenna.LONG_BACKFIRE)
                    }
                    Page.HANDBOOK_CORNER_REFLECTOR -> screenStates.SaveableStateProvider("handbook-corner-reflector") {
                        HandbookCardScreen(HandbookAntenna.CORNER_REFLECTOR)
                    }
                    Page.HANDBOOK_STACKED_REFLECTOR -> screenStates.SaveableStateProvider("handbook-stacked-reflector") {
                        HandbookCardScreen(HandbookAntenna.STACKED_REFLECTOR)
                    }
                    Page.HANDBOOK_FLAT_REFLECTOR -> screenStates.SaveableStateProvider("handbook-flat-reflector") {
                        HandbookCardScreen(HandbookAntenna.FLAT_REFLECTOR)
                    }
                    Page.HANDBOOK_ANGLED_PLANAR -> screenStates.SaveableStateProvider("handbook-angled-planar") {
                        HandbookCardScreen(HandbookAntenna.ANGLED_PLANAR)
                    }
                    Page.HANDBOOK_ROD_FAN -> screenStates.SaveableStateProvider("handbook-rod-fan") {
                        HandbookCardScreen(HandbookAntenna.ROD_FAN)
                    }
                    Page.HANDBOOK_BOW_TIE -> screenStates.SaveableStateProvider("handbook-bow-tie") {
                        HandbookCardScreen(HandbookAntenna.BOW_TIE)
                    }
                    Page.HANDBOOK_DL7QZ -> screenStates.SaveableStateProvider("handbook-dl7qz") {
                        HandbookCardScreen(HandbookAntenna.DL7QZ)
                    }
                    Page.HANDBOOK_PAIRED_HELIX -> screenStates.SaveableStateProvider("handbook-paired-helix") {
                        HandbookCardScreen(HandbookAntenna.PAIRED_HELIX)
                    }
                    Page.HANDBOOK_SIZING -> screenStates.SaveableStateProvider("handbook-sizing") {
                        CalculationScreen(state, onEvent, currentState, ::leaveInput,
                            if (journal != null) ::openTransfer else null) {
                            scope.launch { snackbar.showSnackbar(copiedMessage) }
                        }
                    }
                    Page.ANTENNA_PARAMETER_TOOLS -> screenStates.SaveableStateProvider("antenna-parameter-tools") {
                        AntennaParameterToolsScreen(
                            onOpenInvertedV = { leaveInput(); page = Page.INVERTED_V },
                            onOpenGroundPlane = { leaveInput(); page = Page.GROUND_PLANE },
                            onOpenFullWaveLoop = { leaveInput(); page = Page.FULL_WAVE_LOOP },
                            onOpenSlimJim = { leaveInput(); page = Page.SLIM_JIM },
                            onOpenMoxon = { leaveInput(); page = Page.MOXON },
                            onOpenHb9cv = { leaveInput(); page = Page.HB9CV },
                            onOpenCantenna = { leaveInput(); page = Page.CANTENNA },
                            onOpenTrapDipole = {
                                leaveInput()
                                trapRestore = null
                                page = Page.TRAP_DIPOLE
                            },
                            onOpenHalo = {
                                leaveInput()
                                haloRestore = null
                                page = Page.HALO_CB
                            },
                            onOpenJPole = { leaveInput(); page = Page.J_POLE },
                            onOpenYagi = {
                                leaveInput()
                                yagiLinkOrigin = null
                                page = Page.YAGI_CALCULATOR
                            },
                        )
                    }
                    Page.ANTENNA_CONSTRUCTION -> screenStates.SaveableStateProvider("antenna-construction") {
                        AntennaConstructionScreen(
                            onOpenYagi = {
                                yagiLinkOrigin = null
                                page = Page.CONSTRUCTION_YAGI
                            },
                            onOpenCoaxDipole = { page = Page.CONSTRUCTION_COAX_DIPOLE },
                        )
                    }
                    Page.CONSTRUCTION_YAGI -> screenStates.SaveableStateProvider("construction-yagi") {
                        YagiConstructionScreen(
                            onOpenCalculator = { openRelatedYagiPage(Page.YAGI_CALCULATOR) },
                            onAddToProject = if (journal == null) null else {
                                { startTransfer(context.r3udkGuideProjectCalculation(), AntennaType.YAGI) }
                            },
                            onOpenMeasurements = measurements?.let { model ->
                                {
                                    measurementsParent = Page.CONSTRUCTION_YAGI
                                    model.showWorkspace()
                                    page = Page.MEASUREMENTS
                                }
                            },
                        )
                    }
                    Page.CONSTRUCTION_COAX_DIPOLE -> screenStates.SaveableStateProvider(recordKey("construction-coax-dipole")) {
                        CoaxDipoleConstructionScreen(
                            onOpenMeasurements = measurements?.let { model ->
                                {
                                    measurementsParent = Page.CONSTRUCTION_COAX_DIPOLE
                                    model.showWorkspace()
                                    page = Page.MEASUREMENTS
                                }
                            },
                            onOpenFeedline = {
                                feedlineParent = Page.CONSTRUCTION_COAX_DIPOLE
                                page = Page.FEEDLINE
                            },
                            onAddToProject = if (journal == null || recordRestore?.page == page) null else {
                                { startTransfer(coaxDipoleProjectCalculation(), AntennaType.COAX_DIPOLE) }
                            },
                        )
                    }
                    Page.ADDITIONAL_TOOLS -> screenStates.SaveableStateProvider("additional-tools") {
                        AdditionalToolsScreen(
                            onOpenUnitConverter = { leaveInput(); page = Page.UNIT_CONVERTER },
                            onOpenYagiScaling = { leaveInput(); scalingRestore = null; page = Page.YAGI_SCALING },
                            onOpenSegmentation = { openSegmentation(null) },
                            onOpenMeasurements = measurements?.let { model ->
                                {
                                    measurementsParent = Page.ADDITIONAL_TOOLS
                                    model.showWorkspace()
                                    page = Page.MEASUREMENTS
                                }
                            },
                            onOpenBandwidth = measurements?.let { model ->
                                {
                                    bandwidthFromMeasurements = false
                                    bandwidthParent = Page.ADDITIONAL_TOOLS
                                    bandwidthEntrySlot = null
                                    model.showWorkspace()
                                    page = Page.SWR_BANDWIDTH
                                }
                            },
                        )
                    }
                    Page.UNIT_CONVERTER -> UnitConverterScreen { message ->
                        scope.launch { snackbar.showSnackbar(message) }
                    }
                    Page.SWR_BANDWIDTH -> if (measurements != null) {
                        val initialBand = trapBand.takeIf {
                            if (bandwidthFromMeasurements) measurementsParent == Page.TRAP_DIPOLE
                            else bandwidthParent == Page.TRAP_DIPOLE
                        }
                        val screenKey = initialBand?.let { "swr-bandwidth-trap-${it.meters}" } ?: "swr-bandwidth"
                        screenStates.SaveableStateProvider(screenKey) {
                            SwrBandwidthScreen(
                                measurements,
                                onOpenMeasurements = {
                                    leaveInput()
                                    if (!bandwidthFromMeasurements) measurementsParent = Page.SWR_BANDWIDTH
                                    page = Page.MEASUREMENTS
                                },
                                entrySlot = bandwidthEntrySlot,
                                initialBand = initialBand,
                                onEntryApplied = { bandwidthEntrySlot = null },
                            ) { message -> scope.launch { snackbar.showSnackbar(message) } }
                        }
                    }
                    Page.MEASUREMENTS -> if (measurements != null) screenStates.SaveableStateProvider("measurements") {
                        MeasurementScreen(
                            measurements,
                            showBeforeAfter = measurementsParent == Page.CANTENNA ||
                                measurementsParent == Page.JOURNAL && savedCantennaProject != null,
                            beforeAfterProject = savedCantennaProject.takeIf { measurementsParent == Page.JOURNAL },
                            onOpenBandwidth = { slot ->
                                leaveInput()
                                bandwidthFromMeasurements = measurementsParent != Page.SWR_BANDWIDTH
                                bandwidthEntrySlot = slot
                                page = Page.SWR_BANDWIDTH
                            },
                            onMatchPoint = { point ->
                                leaveInput()
                                lNetworkFromMeasurements = measurementsParent != Page.L_NETWORK
                                lNetworkPoint = point.save()
                                page = Page.L_NETWORK
                            },
                            onSaveToProject = if (journal == null) null else {
                                {
                                    snackbar.currentSnackbarData?.dismiss()
                                    leaveInput()
                                    sweepTransferId = UUID.randomUUID()
                                    page = Page.TRANSFER_PICKER
                                }
                            },
                        ) { message -> scope.launch { snackbar.showSnackbar(message) } }
                    }
                    Page.SETTINGS -> screenStates.SaveableStateProvider("settings-${menuParents.size}") {
                        SettingsScreen(state, onEvent, onAbout = { openMenuPage(Page.ABOUT) },
                            onOpenNecLicense = { openMenuPage(Page.LICENSES) })
                    }
                    Page.ABOUT -> screenStates.SaveableStateProvider("help-${menuParents.size}") { HelpScreen() }
                    Page.USER_GUIDE -> screenStates.SaveableStateProvider(guideStateKey) {
                        val dark = when (settings.theme) {
                            AppTheme.SYSTEM -> isSystemInDarkTheme()
                            AppTheme.LIGHT -> false
                            AppTheme.DARK -> true
                        }
                        UserGuideScreen(settings.language, dark, guideUpdateAction != null,
                            anchor = toolGuideEntry?.destination?.anchor) { destination ->
                            if (destination == GuideDestination.CHECK_UPDATES) {
                                guideUpdateAction?.takeIf { it.enabled }?.onClick?.invoke()
                            } else openGuideDestination(destination)
                        }
                    }
                    Page.REFERENCES -> screenStates.SaveableStateProvider("references-${menuParents.size}") { ReferencesScreen(settings.language) }
                    Page.LICENSES -> screenStates.SaveableStateProvider("licenses-${menuParents.size}") { LicensesScreen() }
                    Page.MATCHING -> screenStates.SaveableStateProvider("matching") {
                        MatchingScreen(state, onEvent, currentState) { scope.launch { snackbar.showSnackbar(copiedMessage) } }
                    }
                    Page.L_NETWORK -> screenStates.SaveableStateProvider("l-network") {
                        LNetworkScreen(
                            pending = LNetworkPoint.restore(lNetworkPoint),
                            onResolveTransfer = { lNetworkPoint = null },
                            onOpenMeasurements = measurements?.let {
                                {
                                    leaveInput()
                                    if (!lNetworkFromMeasurements) measurementsParent = Page.L_NETWORK
                                    page = Page.MEASUREMENTS
                                }
                            },
                        )
                    }
                    Page.SMITH_CHART -> screenStates.SaveableStateProvider("smith-chart") {
                        SmithChartScreen { message -> scope.launch { snackbar.showSnackbar(message) } }
                    }
                    Page.CABLE -> screenStates.SaveableStateProvider("cable") {
                        CableScreen(state, onEvent, currentState) { scope.launch { snackbar.showSnackbar(copiedMessage) } }
                    }
                    Page.FEEDLINE -> screenStates.SaveableStateProvider("feedline") {
                        FeedlineScreen(state, currentState, onEvent) { scope.launch { snackbar.showSnackbar(copiedMessage) } }
                    }
                    Page.INVERTED_V -> screenStates.SaveableStateProvider(recordKey("inverted-v")) {
                        val chooseProject = if (journal != null) ::openInvertedVTransfer else null
                        InvertedVScreen(state, onEvent, currentState, chooseProject) { message ->
                            scope.launch { snackbar.showSnackbar(message) }
                        }
                    }
                    Page.GROUND_PLANE -> screenStates.SaveableStateProvider(recordKey("ground-plane")) {
                        val chooseProject = if (journal != null) ::openGroundPlaneTransfer else null
                        GroundPlaneScreen(state, onEvent, currentState, chooseProject) {
                            scope.launch { snackbar.showSnackbar(copiedMessage) }
                        }
                    }
                    Page.YAGI_CALCULATOR -> screenStates.SaveableStateProvider(recordKey("yagi-calculator")) {
                        YagiCalculatorScreen(
                            onSegmentation = { openSegmentation(it) },
                            onGuide = { openRelatedYagiPage(Page.CONSTRUCTION_YAGI) },
                            onMeasurements = measurements?.let { model ->
                                {
                                    leaveInput()
                                    measurementsParent = Page.YAGI_CALCULATOR
                                    model.showWorkspace()
                                    page = Page.MEASUREMENTS
                                }
                            },
                            onSave = if (journal == null) null else { snapshot, note ->
                                startTransfer(PendingProjectCalculation(snapshot, note = note), AntennaType.YAGI)
                            },
                            onCopied = { scope.launch { snackbar.showSnackbar(copiedMessage) } },
                        )
                    }
                    Page.YAGI_SEGMENTATION -> screenStates.SaveableStateProvider("yagi-segmentation") {
                        YagiSegmentationScreen(segmentationInput)
                    }
                    Page.YAGI_SCALING -> screenStates.SaveableStateProvider(recordKey(if (scalingRestore == null) "yagi-scaling" else "yagi-scaling-record")) {
                        YagiScalingScreen(scalingRestore?.snapshot, if (journal == null) null else { snapshot ->
                            startTransfer(PendingProjectCalculation(snapshot), AntennaType.YAGI)
                        }, onSegmentation = { openSegmentation(it) }) { scope.launch { snackbar.showSnackbar(copiedMessage) } }
                    }
                    Page.TRAP_DIPOLE -> screenStates.SaveableStateProvider(recordKey(if (trapRestore == null) "trap-dipole" else "trap-dipole-record")) {
                        TrapDipoleScreen(
                            initial = trapRestore?.snapshot,
                            onMeasurements = measurements?.let { model ->
                                { band ->
                                    leaveInput()
                                    trapBand = band
                                    measurementsParent = Page.TRAP_DIPOLE
                                    model.showWorkspace()
                                    page = Page.MEASUREMENTS
                                }
                            },
                            onBandwidth = measurements?.let { model ->
                                { band ->
                                    leaveInput()
                                    trapBand = band
                                    bandwidthFromMeasurements = false
                                    bandwidthParent = Page.TRAP_DIPOLE
                                    bandwidthEntrySlot = null
                                    model.showWorkspace()
                                    page = Page.SWR_BANDWIDTH
                                }
                            },
                            onSave = if (journal == null) null else { snapshot ->
                                startTransfer(PendingProjectCalculation(snapshot), AntennaType.TRAP_DIPOLE)
                            },
                            onMessage = { message -> scope.launch { snackbar.showSnackbar(message) } },
                        )
                    }
                    Page.HALO_CB -> screenStates.SaveableStateProvider(recordKey(if (haloRestore == null) "halo-cb" else "halo-cb-record")) {
                        HaloCbScreen(
                            initial = haloRestore?.snapshot,
                            onMeasurements = measurements?.let { model ->
                                {
                                    leaveInput()
                                    measurementsParent = Page.HALO_CB
                                    model.showWorkspace()
                                    page = Page.MEASUREMENTS
                                }
                            },
                            onBandwidth = measurements?.let { model ->
                                {
                                    leaveInput()
                                    bandwidthFromMeasurements = false
                                    bandwidthParent = Page.HALO_CB
                                    bandwidthEntrySlot = null
                                    model.showWorkspace()
                                    page = Page.SWR_BANDWIDTH
                                }
                            },
                            onSave = if (journal == null) null else { snapshot ->
                                startTransfer(PendingProjectCalculation(snapshot), AntennaType.HALO_CB)
                            },
                            onCopied = { scope.launch { snackbar.showSnackbar(copiedMessage) } },
                        )
                    }
                    Page.CANTENNA -> screenStates.SaveableStateProvider(recordKey("cantenna")) {
                        CantennaScreen(
                            onMeasurements = measurements?.let { model ->
                                {
                                    leaveInput()
                                    measurementsParent = Page.CANTENNA
                                    model.showWorkspace()
                                    page = Page.MEASUREMENTS
                                }
                            },
                            onSave = if (journal == null) null else { snapshot, note ->
                                startTransfer(PendingProjectCalculation(snapshot, note = note), AntennaType.CANTENNA)
                            },
                            onCopied = { scope.launch { snackbar.showSnackbar(copiedMessage) } },
                        )
                    }
                    Page.HB9CV -> screenStates.SaveableStateProvider(recordKey("hb9cv")) {
                        Hb9cvScreen(
                            onMeasurements = measurements?.let { model ->
                                {
                                    leaveInput()
                                    measurementsParent = Page.HB9CV
                                    model.showWorkspace()
                                    page = Page.MEASUREMENTS
                                }
                            },
                            onSave = if (journal == null) null else { snapshot, note ->
                                startTransfer(PendingProjectCalculation(snapshot, note = note), AntennaType.HB9CV)
                            },
                            onCopied = { scope.launch { snackbar.showSnackbar(copiedMessage) } },
                        )
                    }
                    Page.MOXON -> screenStates.SaveableStateProvider(recordKey("moxon")) {
                        MoxonScreen(
                            onSave = if (journal == null) null else { snapshot, note ->
                                startTransfer(PendingProjectCalculation(snapshot, note = note), AntennaType.MOXON)
                            },
                            onMeasurements = measurements?.let { model ->
                                {
                                    leaveInput()
                                    measurementsParent = Page.MOXON
                                    model.showWorkspace()
                                    page = Page.MEASUREMENTS
                                }
                            },
                            onCopied = { scope.launch { snackbar.showSnackbar(copiedMessage) } },
                        )
                    }
                    Page.SLIM_JIM -> screenStates.SaveableStateProvider(recordKey("slim-jim")) {
                        SlimJimScreen(
                            onSave = if (journal == null) null else { snapshot ->
                                startTransfer(PendingProjectCalculation(snapshot), AntennaType.SLIM_JIM)
                            },
                            onMeasurements = measurements?.let { model ->
                                {
                                    leaveInput()
                                    measurementsParent = Page.SLIM_JIM
                                    model.showWorkspace()
                                    page = Page.MEASUREMENTS
                                }
                            },
                            onCopied = { scope.launch { snackbar.showSnackbar(copiedMessage) } },
                        )
                    }
                    Page.J_POLE -> screenStates.SaveableStateProvider(recordKey("j-pole")) {
                        JPoleScreen(
                            onSave = if (journal == null) null else { snapshot ->
                                startTransfer(PendingProjectCalculation(snapshot), AntennaType.J_POLE)
                            },
                            onOpenCable = { leaveInput(); cableParent = Page.J_POLE; page = Page.CABLE },
                            onCopied = { scope.launch { snackbar.showSnackbar(copiedMessage) } },
                        )
                    }
                    Page.FULL_WAVE_LOOP -> screenStates.SaveableStateProvider(recordKey("full-wave-loop")) {
                        val chooseProject = if (journal != null) ::openFullWaveLoopTransfer else null
                        FullWaveLoopScreen(state, currentState, onEvent, chooseProject) {
                            scope.launch { snackbar.showSnackbar(copiedMessage) }
                        }
                    }
                    Page.TRANSFER_TYPE -> pending?.let { calculation ->
                        TransferAntennaType(calculation, transferType, { type ->
                            if (transferType != type) screenStates.removeState("transfer-picker-${calculation.recordId}")
                            transferType = type
                        }) { page = Page.TRANSFER_PICKER }
                    }
                    Page.TRANSFER_PICKER -> if (journal != null) {
                        val sweepId = sweepTransferId
                        if (sweepId != null) {
                            screenStates.SaveableStateProvider("transfer-picker-$sweepId") {
                                ProjectPicker(journal, antennaType = null,
                                    onSelect = { project ->
                                        leaveInput()
                                        if (sweepTraces.isNotEmpty()) journal.saveSweeps(sweepId, project.id, sweepTraces)
                                    },
                                    targetHertz = null,
                                    onCreate = { leaveInput(); page = Page.TRANSFER_NEW },
                                    header = {
                                        Text(stringResource(R.string.sweep_saved_traces),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.secondary)
                                        sweepTraces.forEach { trace -> Text(trace.name, style = MaterialTheme.typography.bodyMedium) }
                                    },
                                )
                            }
                        } else pending?.let { calculation ->
                            screenStates.SaveableStateProvider("transfer-picker-${calculation.recordId}") {
                                val recordTitle = stringResource(calculation.title)
                                ProjectPicker(journal, transferType,
                                    onSelect = { project ->
                                        leaveInput()
                                        journal.saveTransferredCalculation(project.id, calculation.record(transferType, recordTitle))
                                    },
                                    targetHertz = calculation.target?.hertz,
                                    onCreate = { leaveInput(); page = Page.TRANSFER_NEW },
                                    header = { TransferSummary(calculation, transferType) },
                                )
                            }
                        }
                    }
                    Page.TRANSFER_NEW -> if (journal != null) {
                        val sweepId = sweepTransferId
                        if (sweepId != null) {
                            screenStates.SaveableStateProvider("transfer-new-$sweepId") {
                                ProjectForm(
                                    initial = null,
                                    enabled = journalStatus?.let { it.readable && !it.busy } == true && sweepTraces.isNotEmpty(),
                                    problem = journalStatus?.problem,
                                ) { project ->
                                    leaveInput()
                                    val newProject = project.copy(id = sweepId)
                                    journal.saveSweeps(sweepId, newProject.id, sweepTraces, newProject)
                                }
                            }
                        } else pending?.let { calculation ->
                            screenStates.SaveableStateProvider("transfer-new-${calculation.recordId}") {
                                val recordTitle = stringResource(calculation.title)
                                TransferNewProject(calculation, transferType, journal) { name ->
                                    leaveInput()
                                    val project = calculation.newProject(transferType, name)
                                    journal.saveTransferredCalculation(project.id, calculation.record(transferType, recordTitle), project)
                                }
                            }
                        }
                    }
                    Page.JOURNAL -> if (journal != null) {
                        screenStates.SaveableStateProvider(if (linkedProjectId == null) "journal" else "linked-journal") {
                            JournalScreen(journal, journalPage, { next -> leaveInput(); journalPage = next },
                                state, currentState, initialProjectId = linkedProjectId,
                                onOpenCalculator = { record ->
                                    RecordCalculatorRequest.from(record)?.let { request ->
                                        leaveInput()
                                        for (key in listOf("inverted-v", "ground-plane", "full-wave-loop", "j-pole", "slim-jim", "moxon", "hb9cv", "cantenna", "yagi-calculator", "halo-cb", "trap-dipole", "construction-coax-dipole", "calculator-results-SIZING", "calculator-results-TRIMMING")) {
                                            listOfNotNull(previousCalculatorRecordId, request.id).distinct().forEach { id ->
                                                screenStates.removeState("$key-record-$id")
                                            }
                                        }
                                        previousCalculatorRecordId = request.id
                                        recordReturnSection = currentState().draft.settings.section
                                        recordRestore = request
                                        onEvent(CalculatorEvent.RestoreCalculation(request.restoreDraft(currentState().draft)))
                                        page = request.page
                                    }
                                },
                                onOpenHalo = { snapshot ->
                                    leaveInput()
                                    screenStates.removeState("halo-cb-record")
                                    haloRestore = PendingProjectCalculation(snapshot)
                                    page = Page.HALO_CB
                                },
                                onOpenYagiScaling = { snapshot ->
                                    leaveInput()
                                    screenStates.removeState("yagi-scaling-record")
                                    scalingRestore = PendingProjectCalculation(snapshot)
                                    page = Page.YAGI_SCALING
                                },
                                onOpenTrapDipole = { snapshot ->
                                    leaveInput()
                                    screenStates.removeState("trap-dipole-record")
                                    trapRestore = PendingProjectCalculation(snapshot)
                                    page = Page.TRAP_DIPOLE
                                },
                                onOpenSweeps = measurements?.let { model ->
                                    { sweep, project ->
                                        savedCantennaProject = project.title.takeIf { project.antennaType == AntennaType.CANTENNA }
                                        measurementsParent = Page.JOURNAL
                                        page = Page.MEASUREMENTS
                                        model.openAttachments(sweep.traces)
                                    }
                                },
                            ) { message ->
                                scope.launch { snackbar.showSnackbar(message) }
                            }
                        }
                    }
                    Page.CALCULATOR -> {
                        if (settings.section == Section.TOOLS) {
                            screenStates.SaveableStateProvider("tools") {
                                ToolsScreen(
                                    onOpenSmithChart = { leaveInput(); page = Page.SMITH_CHART },
                                    onOpenMatching = { leaveInput(); page = Page.MATCHING },
                                    onOpenLNetwork = {
                                        leaveInput()
                                        lNetworkPoint = null
                                        lNetworkFromMeasurements = false
                                        page = Page.L_NETWORK
                                    },
                                    onOpenCable = { leaveInput(); cableParent = Page.CALCULATOR; page = Page.CABLE },
                                    onOpenFeedline = {
                                        leaveInput()
                                        feedlineParent = Page.CALCULATOR
                                        page = Page.FEEDLINE
                                    },
                                    onOpenAdditional = { leaveInput(); page = Page.ADDITIONAL_TOOLS },
                                    onOpenHandbook = { leaveInput(); openMenuPage(Page.ANTENNA_HANDBOOK) },
                                    onOpenConstruction = { leaveInput(); page = Page.ANTENNA_CONSTRUCTION },
                                    onOpenAntennaCalculations = { leaveInput(); page = Page.ANTENNA_PARAMETER_TOOLS },
                                    onOpenJournal = journal?.let { { leaveInput(); linkedProjectId = null; journalPage = JournalPage.PROJECTS; page = Page.JOURNAL } },
                                )
                            }
                        } else {
                            screenStates.SaveableStateProvider(recordKey("calculator-results-${settings.section.name}")) {
                                CalculationScreen(state, onEvent, currentState, ::leaveInput,
                                    if (journal != null) ::openTransfer else null) {
                                    scope.launch { snackbar.showSnackbar(copiedMessage) }
                                }
                            }
                        }
                    }
                }
                }
                }
            }
        }
    }
}
