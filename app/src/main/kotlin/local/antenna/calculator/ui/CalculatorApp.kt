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
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import java.io.IOException
import java.io.Serializable
import java.util.UUID
import kotlinx.coroutines.launch
import local.antenna.calculator.CalculatorApplication
import local.antenna.calculator.BuildConfig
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
internal enum class Page { CALCULATOR, WHIP_NEC, GP_NEC, MATCHING, SMITH_CHART, CABLE, FEEDLINE, INVERTED_V, GROUND_PLANE, FULL_WAVE_LOOP, J_POLE, SLIM_JIM, MOXON, HB9CV, YAGI_CALCULATOR, TRANSFER_TYPE, TRANSFER_PICKER, TRANSFER_NEW, SETTINGS, ABOUT, REFERENCES, LICENSES, JOURNAL, ANTENNA_PARAMETER_TOOLS, ANTENNA_CONSTRUCTION, CONSTRUCTION_YAGI, CONSTRUCTION_COAX_DIPOLE, CONSTRUCTION_HEXBEAM, ADDITIONAL_TOOLS, LENGTH_TABLE, RC_CHAIN, MOBILE_ANTENNA_PLACEMENT, UNIT_CONVERTER, MEASUREMENTS, SWR_BANDWIDTH, CANTENNA, HALO_CB, TRAP_DIPOLE, YAGI_SCALING, YAGI_SEGMENTATION, USER_GUIDE, L_NETWORK, ANTENNA_HANDBOOK, HANDBOOK_DIPOLE, HANDBOOK_SIZING, HANDBOOK_GROUND_PLANE, HANDBOOK_J_POLE, HANDBOOK_SLIM_JIM, HANDBOOK_QUAD, HANDBOOK_DELTA, HANDBOOK_HB9CV, HANDBOOK_YAGI, HANDBOOK_INVERTED_V, HANDBOOK_MOXON, HANDBOOK_HEXBEAM, HANDBOOK_HALO, HANDBOOK_TRAP, HANDBOOK_CANTENNA, HANDBOOK_DISCONE, HANDBOOK_FOLDED, HANDBOOK_G5RV, HANDBOOK_ZS6BKW, HANDBOOK_LPDA, HANDBOOK_BICONICAL, HANDBOOK_T2FD, HANDBOOK_RHOMBIC, HANDBOOK_BEVERAGE, HANDBOOK_SMALL_LOOP, HANDBOOK_TURNSTILE, HANDBOOK_AXIAL_HELIX, HANDBOOK_QUAGI, HANDBOOK_DOUBLE_QUAD, HANDBOOK_DIRECTIONAL_DELTA, HANDBOOK_BIG_WHEEL, HANDBOOK_BATWING, HANDBOOK_ALFORD, HANDBOOK_MALTESE_CROSS, HANDBOOK_PAIRED_HELIX, HANDBOOK_DL7QZ, HANDBOOK_BOW_TIE, HANDBOOK_ROD_FAN, HANDBOOK_ANGLED_PLANAR, HANDBOOK_FLAT_REFLECTOR, HANDBOOK_STACKED_REFLECTOR, HANDBOOK_CORNER_REFLECTOR, HANDBOOK_LONG_BACKFIRE, HANDBOOK_SHORT_BACKFIRE, HANDBOOK_PLANAR_SLOT, HANDBOOK_FOLDED_SLOT, HANDBOOK_CYLINDRICAL_SLOT, HANDBOOK_CONTOUR_SLOT, HANDBOOK_FIVE_EIGHTHS, HANDBOOK_VERTICAL_COLLINEAR, HANDBOOK_DDRR, HANDBOOK_X_QUAD, HANDBOOK_DIRECTIONAL_VHF_RING, HANDBOOK_WINDOW_QUAD, HANDBOOK_MOBILE_HF_WHIP, HANDBOOK_FERRITE_ROD, HANDBOOK_ACTIVE_MONOPOLE, HANDBOOK_ACTIVE_LOOP, HANDBOOK_WINDOM, HANDBOOK_END_FED_ZEPP, HANDBOOK_FUCHS, HANDBOOK_EXTENDED_DOUBLE_ZEPP, HANDBOOK_INVERTED_L_WIRE, HANDBOOK_TERMINATED_V, HANDBOOK_BRUCE_ARRAY, HANDBOOK_STERBA_CURTAIN, HANDBOOK_W8JK, HANDBOOK_ZL_SPECIAL, HANDBOOK_REVERSIBLE_BEAM, HANDBOOK_G6LX_RECTANGULAR_LOOP, HANDBOOK_G4ZU_BIRDCAGE, HANDBOOK_DL2FA_DRIVEN_QUAD, HANDBOOK_SWISS_QUAD, HANDBOOK_DJ4VM_MULTIBAND_QUAD, HANDBOOK_VK2AOU_TRIBAND_QUAD, HANDBOOK_COMPACT_DUAL_BAND_DELTA, HANDBOOK_WA0UDJ_TRIBAND_DELTA, HANDBOOK_HB9ADQ_MULTIBAND_DELTA, HANDBOOK_KH6OR_DUAL_BAND_YAGI, HANDBOOK_W8FYR_DUAL_BAND_YAGI, HANDBOOK_W4KFC_DUAL_BAND_YAGI, HANDBOOK_VK2ABQ, HANDBOOK_W4NNQ, HANDBOOK_CQPA, HANDBOOK_GUYED_QUAD, HANDBOOK_FOUR_ELEMENT_QUAD, HANDBOOK_THREE_FIVE_ELEMENT_QUAD, HANDBOOK_KC6T_QUAD, HANDBOOK_NESTED_DUAL_BAND_DELTA, HANDBOOK_W2EGH_DELTA, HANDBOOK_LOW_BASE_QUAD, HANDBOOK_LOG_YAG, HANDBOOK_K4EWG_V, HANDBOOK_TELERANA, HANDBOOK_SLEEVE_DIPOLE, HANDBOOK_HILLE_T, HANDBOOK_COAX_VERTICAL, HANDBOOK_MULTEE, HANDBOOK_SWITCHED_GROUND_PLANE, HANDBOOK_TRIBAND_GROUND_PLANE, HANDBOOK_WB1FSB, HANDBOOK_LA1EI, HANDBOOK_DL2EO, HANDBOOK_OD5CG, HANDBOOK_NO_SWITCH_GROUND_PLANE, HANDBOOK_VK2AZN, HANDBOOK_VK2AZN_DUAL, HANDBOOK_TRAP_VERTICAL, HANDBOOK_DK9FN, HANDBOOK_W1JF, HANDBOOK_HALF_WAVE_DDRR, HANDBOOK_VERTICAL_T2FD, HANDBOOK_W5WEU, HANDBOOK_TLDL, HANDBOOK_HALF_DELTA, HANDBOOK_PA0LU, HANDBOOK_QH_BEAM, HANDBOOK_DL6WD_DELTA, HANDBOOK_DL4KCJ_HELIX, HANDBOOK_FERRIS_WHEEL, HANDBOOK_AMA2_DK5CZ, HANDBOOK_EMGL_DL2FA, HANDBOOK_DK1MM_SIX_METER_LOOP, HANDBOOK_G0JXU_MOBILE_LOOP, HANDBOOK_W5QJR_OCTAGONAL_LOOP, HANDBOOK_G2BZQ_TOP_BAND_FERRITER, HANDBOOK_DL7PE_SQUARE_LOOP, HANDBOOK_DL6RAL_COPPER_LOOP, HANDBOOK_DF8UL_MOVING_PLATE_LOOP, HANDBOOK_YAGI_145_FOLDED, HANDBOOK_YAGI_145_NARROW, HANDBOOK_YAGI_145_SIX, HANDBOOK_YAGI_145_NINE, HANDBOOK_YAGI_70CM_FOUR, HANDBOOK_YAGI_70CM_SIX, HANDBOOK_YAGI_DL2RSX, HANDBOOK_YAGI_DL6WU_2M, HANDBOOK_YAGI_2M_PORTABLE_SEVEN, HANDBOOK_YAGI_OK1DE, HANDBOOK_YAGI_DL6WU_70CM, HANDBOOK_YAGI_70CM_WIDE, HANDBOOK_FOUR_BAY_VHF_ARRAY, HANDBOOK_FOUR_BAY_REFLECTOR_ARRAY, HANDBOOK_THREE_BAY_VHF_ARRAY, HANDBOOK_FIVE_BAY_VHF_ARRAY, HANDBOOK_SECTIONED_VHF_ARRAY, HANDBOOK_TWELVE_ELEMENT_VHF_ARRAY, HANDBOOK_DL6MH_REFLECTOR_ARRAY, HANDBOOK_SIXTEEN_ELEMENT_VHF_ARRAY, HANDBOOK_TWELVE_ELEMENT_UHF_ARRAY, HANDBOOK_BOOKMARKS, HANDBOOK_HB9CV_FOUR_BAY, HANDBOOK_HB9CV_FOUR_BAY_VERTICAL, HANDBOOK_DL2RSX_TWO_BAY, HANDBOOK_DL2RSX_SIDE_BY_SIDE, HANDBOOK_DL2RSX_FOUR_BAY, HANDBOOK_DL2RSX_MATRIX, HANDBOOK_DL2RSX_SIX, HANDBOOK_OH2EW_6X6, HANDBOOK_SHORT_YAGI_4X4, HANDBOOK_DL7KM_2M, HANDBOOK_DL7KM_70CM, HANDBOOK_COAXIAL_J_POLE, HANDBOOK_WB0QH_COLLINEAR, HANDBOOK_RINGO_RANGER, HANDBOOK_ISOPOLE, HANDBOOK_HALO_145, HANDBOOK_ANGULAR_FOLDED_DIPOLE, HANDBOOK_G3JVQ_TWISTER, HANDBOOK_SEVEN_ELEMENT_CROSS_YAGI, HANDBOOK_STAGGERED_CROSS_YAGI, HANDBOOK_TRANSVERSE_CROSS_YAGI, HANDBOOK_V_MEANDER_LPA, HANDBOOK_TRIANGULAR_V_LPA, HANDBOOK_SHORT_NORMAL_HELIX, HANDBOOK_DOUBLE_NORMAL_HELIX, HANDBOOK_HELIKON, HANDBOOK_STACKED_V_UHF, HANDBOOK_UHF_RHOMBIC, HANDBOOK_STACKED_DOUBLE_QUAD, HANDBOOK_FOUR_DOUBLE_QUAD_ARRAY, HANDBOOK_DOUBLE_DIAMOND_RADIATOR, HANDBOOK_DL7KM_HYBRID_DOUBLE_QUAD, HANDBOOK_DL7KM_HYBRID_PAIR, HANDBOOK_DL7KM_HYBRID_FOUR, HANDBOOK_DL7KM_HYBRID_435, HANDBOOK_DL6DW_QUADRUPLE_QUAD, HANDBOOK_W1HBQ_CURTAIN_QUAD, HANDBOOK_VHF_MULTI_ELEMENT_QUAD, HANDBOOK_MOBILE_DISTRIBUTED_HELIX_15M, HANDBOOK_MOBILE_DISTRIBUTED_HELIX_80M, HANDBOOK_MOBILE_END_FED_HALF_WAVE_145, HANDBOOK_DIRECTION_FINDING_LOOP_80M, HANDBOOK_FERRITE_DIRECTION_FINDER_80M, HANDBOOK_DJ0TR_HB9CV_DIRECTION_FINDER, HANDBOOK_G4NNA_MINIATURE_DIRECTION_FINDER, HANDBOOK_HANDHELD_CB_WHIP_27, HANDBOOK_MOBILE_CB_LOADED_WHIP_27, HANDBOOK_CB_BASE_FIVE_EIGHTHS_27, HANDBOOK_CB_MINI_PHASED_BEAM_27, HANDBOOK_BROADCAST_T_RECEIVE_WIRE, HANDBOOK_BROADCAST_LONG_WIRE_TRANSFORMER, HANDBOOK_BROADCAST_PASSIVE_WHIP, HANDBOOK_DL2ANM_WIDEBAND_RECEIVE, HANDBOOK_CAR_BROADCAST_TELESCOPIC_WHIP, HANDBOOK_TV_VHF_TWO_ELEMENT, HANDBOOK_TV_VHF_THREE_ELEMENT, HANDBOOK_TV_VHF_FOUR_ELEMENT, HANDBOOK_TV_VHF_SIX_ELEMENT, HANDBOOK_TV_VHF_EIGHT_ELEMENT, HANDBOOK_TV_VHF_NINE_ELEMENT, HANDBOOK_TV_VHF_THIRTEEN_ELEMENT, HANDBOOK_TV_VHF_TWENTY_ELEMENT, HANDBOOK_TV_VHF_TWELVE_ELEMENT_ARRAY, HANDBOOK_TV_VHF_TWO_TIER_YAGI, HANDBOOK_TV_VHF_FOUR_TIER_YAGI, HANDBOOK_TV_VHF_TWO_BY_TWO_YAGI_ARRAY, HANDBOOK_TV_UHF_EIGHT_ELEMENT, HANDBOOK_TV_UHF_SIXTEEN_ELEMENT, HANDBOOK_TV_UHF_TWENTY_FOUR_ELEMENT, HANDBOOK_PRIME_FOCUS_SATELLITE_DISH, HANDBOOK_OFFSET_SATELLITE_DISH, HANDBOOK_CASSEGRAIN_SATELLITE_DISH, HANDBOOK_GREGORIAN_SATELLITE_DISH, HANDBOOK_OFFSET_CASSEGRAIN_VLBA, HANDBOOK_OFFSET_GREGORIAN_GREEN_BANK, HANDBOOK_FLAT_SATELLITE_PANEL, HANDBOOK_BROADCAST_MAST_RADIATOR, HANDBOOK_FRANKLIN_BROADCAST_MAST, HANDBOOK_TWO_TOWER_MEDIUM_WAVE_ARRAY, HANDBOOK_HF_FAN_DIPOLE, HANDBOOK_HF_MATCHED_THREE_BAND_DIPOLE, HANDBOOK_HF_MATCHED_FOUR_BAND_DIPOLE, HANDBOOK_HF_HB9KL_NESTED_DIPOLE, HANDBOOK_HF_OVC26_NESTED_DIPOLE, HANDBOOK_HF_MOR_GAIN_DIPOLE, HANDBOOK_HF_WIRE_PYRAMID, HANDBOOK_HF_CLOSED_BROADBAND_DIPOLE, HANDBOOK_LANDSTORFER_TRIBROKEN_DIPOLE, HANDBOOK_BENSCH_EXTENDED_DIPOLES, HANDBOOK_K4EF_SIX_BAND_WIRE, HANDBOOK_TERMINATED_LONG_WIRE, HANDBOOK_W9PNE_X_BEAM, HANDBOOK_G3LDO_DOUBLE_D, HANDBOOK_VK2AOU_LOADED_MINI_BEAM, HANDBOOK_W8YIN_HELICAL_MINI_BEAM, HANDBOOK_TEN_METER_FIBERGLASS_BEAM, HANDBOOK_G3YDX_MINI_QUAD, HANDBOOK_G4ZU_TRIBAND_BEAM, HANDBOOK_VK2AOU_TRIBAND_BEAM, HANDBOOK_DL1FK_TRIBAND_BEAM, HANDBOOK_W3DZZ_TRIBAND_BEAM, HANDBOOK_DJ5XA_23CM_YAGI, HANDBOOK_DK2LR_23CM_ARRAY, HANDBOOK_DL3WR_23CM_LOOP_YAGI, HANDBOOK_DJ1SL_23CM_HELIX, HANDBOOK_SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN, HANDBOOK_DL7AB_MULTIBAND_WIRE, HANDBOOK_HORIZONTAL_VEE_BEAM, HANDBOOK_HF_QUADRANT, HANDBOOK_HF_CURTAIN_HRS, HANDBOOK_VHF_FOUR_DIPOLE_PANEL, HANDBOOK_VHF_UHF_EIGHT_DIPOLE_PANEL, HANDBOOK_UHF_FOUR_FACE_BROADCAST_ARRAY, HANDBOOK_HORN_REFLECTOR_RELAY, HANDBOOK_PASSIVE_MICROWAVE_REFLECTOR, HANDBOOK_MOBILE_UHF_COLLINEAR, HANDBOOK_MARINE_HF_WHIP, HANDBOOK_MARINE_CROSSED_LOOP_DF, HANDBOOK_ADCOCK_H_DIRECTION_FINDER, HANDBOOK_DOPPLER_DF_ARRAY, HANDBOOK_GPS_L1_QUADRIFILAR, HANDBOOK_AIRCRAFT_VHF_COM_BLADE, HANDBOOK_AIRCRAFT_VOR_LOC, HANDBOOK_AIRCRAFT_ILS_MARKER, HANDBOOK_AIRCRAFT_ILS_GLIDE_SLOPE, HANDBOOK_AIRCRAFT_DME_BLADE, HANDBOOK_AIRCRAFT_SSR_TRANSPONDER_ROD, HANDBOOK_AIRCRAFT_SSR_ANNULAR_SLOT, HANDBOOK_AIRCRAFT_COMBINED_COM_VOR, HANDBOOK_AIRCRAFT_HF_WIRE, HANDBOOK_AIRCRAFT_ADF_CROSSED_LOOP, HANDBOOK_AIRCRAFT_VHF_COM_SLOT, HANDBOOK_AIRCRAFT_OMEGA_VLF_WHIP, HANDBOOK_AIRCRAFT_LORAN_A_TAIL_CAP, HANDBOOK_AIRCRAFT_OMEGA_WING_LOOPS, HANDBOOK_AIRCRAFT_LORAN_A_TRAILING_WIRE, HANDBOOK_AIRCRAFT_HF_PROBE_747, HANDBOOK_AIRCRAFT_HF_TAILCONE_DC9, HANDBOOK_AIRCRAFT_HF_FIN_A330, HANDBOOK_AIRCRAFT_RADIO_ALTIMETER_ANTENNAS, HANDBOOK_AIRCRAFT_WEATHER_RADAR_GWX75, HANDBOOK_AIRCRAFT_TCAS_ANT67A, HANDBOOK_AIRCRAFT_ELT_ARTEX_110773, HANDBOOK_AIRCRAFT_IRIDIUM_COMANT_CI490, HANDBOOK_AIRCRAFT_GPS_GARMIN_GA35, HANDBOOK_AIRCRAFT_STORMSCOPE_NY163, HANDBOOK_AIRCRAFT_ADSB_RAMI_AV74, HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT3800, HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT700, HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT1800, HANDBOOK_AIRCRAFT_SATCOM_SENSOR_S658282101, HANDBOOK_AIRCRAFT_INMARSAT_AEROANTENNA_AT159513, HANDBOOK_AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123, HANDBOOK_SATCOM_GPS_AEROANTENNA_AT1621262, HANDBOOK_SATCOM_IRIDIUM_AEROANTENNA_AT162173, HANDBOOK_SATCOM_IRIDIUM_BEAM_RST740, HANDBOOK_SATCOM_INMARSAT_BEAM_ISD700, HANDBOOK_SATCOM_INMARSAT_BEAM_ISD710, HANDBOOK_SATCOM_INMARSAT_BEAM_ISD720, HANDBOOK_SATCOM_IRIDIUM_BEAM_RST702, HANDBOOK_SATCOM_IRIDIUM_BEAM_RST202, HANDBOOK_SATCOM_IRIDIUM_BEAM_RST205, HANDBOOK_SATCOM_IRIDIUM_BEAM_RST714B, HANDBOOK_SATCOM_IRIDIUM_BEAM_RST703, HANDBOOK_SATCOM_THURAYA_SCAN_62100, HANDBOOK_SATCOM_THURAYA_SPACECOM_IP221, HANDBOOK_SATCOM_THURAYA_MARINESTAR_MNB01, HANDBOOK_SATCOM_THURAYA_COBHAM_EA1426, HANDBOOK_SATCOM_THURAYA_COBHAM_EA1535, HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1548, HANDBOOK_SATCOM_THURAYA_COBHAM_LPA1459, HANDBOOK_SATCOM_THURAYA_COBHAM_FPA1563, HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1577, HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1486, HANDBOOK_SATCOM_THURAYA_COBHAM_FPA2019, HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1977, HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1404, HANDBOOK_SATCOM_THURAYA_COBHAM_LPA1405, HANDBOOK_SATCOM_LBAND_CHELTON_FPA1265, HANDBOOK_SATCOM_LBAND_CHELTON_FPA1258, HANDBOOK_SATCOM_LBAND_CHELTON_AMH082, HANDBOOK_SATCOM_AMATEUR_M2_436CP16, HANDBOOK_SATCOM_AMATEUR_M2_EB432, HANDBOOK_SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM, HANDBOOK_SATCOM_AMATEUR_ARROW_II_146437, HANDBOOK_SATCOM_AMATEUR_ELK_2M440L5, HANDBOOK_VHF_M2_HO_LOOP_STACK, HANDBOOK_HF_FULL_WAVE_DIPOLE, HANDBOOK_HF_TWO_ELEMENT_WIRE_COLLINEAR, HANDBOOK_HF_WIRE_FRANKLIN, HANDBOOK_HF_WIRE_LAZY_H, HANDBOOK_HF_WIRE_BIDIRECTIONAL_BISQUARE, HANDBOOK_HF_WIRE_STACKED_BENT_DIPOLE, HANDBOOK_HF_WIRE_SIX_SHOOTER }

private data class GuideVisit(
    val page: Page,
    val menuDepth: Int,
    val previousSection: Section?,
    val returnPage: Page = Page.USER_GUIDE,
    val openHb9cvPublished: Boolean = false,
) : Serializable
private data class ToolGuideEntry(
    val menuDepth: Int, val destination: GuideDestination, val anchor: String = destination.anchor,
) : Serializable

@Composable
internal fun CalculatorApp(
    state: CalculatorUiState,
    onEvent: (CalculatorEvent) -> Unit,
    journal: JournalViewModel? = null,
    measurements: MeasurementViewModel? = null,
    currentState: () -> CalculatorUiState,
) {
    if (state.loading) {
        Box(Modifier.fillMaxSize().background(calculatorColors(state.draft.settings.theme).surface))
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
    var whipParent by rememberSaveable { mutableStateOf(Page.CALCULATOR) }
    val verticalCheck = if (page == Page.WHIP_NEC || page == Page.GP_NEC) {
        rememberVerticalCheck(page.name)
    } else null
    var hexbeamBand by rememberSaveable { mutableIntStateOf(0) }
    var hexbeamPvc by rememberSaveable { mutableStateOf(false) }
    var showHexbeam by rememberSaveable { mutableStateOf(false) }
    var handbookOrigin by rememberSaveable { mutableStateOf(Page.ANTENNA_HANDBOOK) }
    var handbookRelatedOrigin by rememberSaveable { mutableStateOf<Page?>(null) }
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
    val bookmarkedAntennas = remember(bookmarkIds) {
        bookmarkIds.mapNotNull(handbookAntennasById::get).distinctBy { it.catalogCard }
    }
    val bookmarkAdded = stringResource(R.string.handbook_bookmark_added)
    val bookmarkRemoved = stringResource(R.string.handbook_bookmark_removed)
    val bookmarkRestored = stringResource(R.string.handbook_bookmark_restored)
    val bookmarkError = stringResource(R.string.handbook_bookmark_error)
    val undoBookmark = stringResource(R.string.handbook_bookmark_undo)
    val bookmarkControls = bookmarkRepository?.let { repository ->
        HandbookBookmarkControls(bookmarkIds.toSet()) { antenna, save ->
            scope.launch {
                try {
                    val groupIds = antenna.catalogVariants.mapTo(mutableSetOf()) { it.id }
                    val removed = if (save) emptyList() else repository.removeSaved(groupIds)
                    val changed = if (save) repository.saveVariant(antenna.id, groupIds) else removed.isNotEmpty()
                    if (changed) {
                        snackbar.currentSnackbarData?.dismiss()
                        val result = snackbar.showSnackbar(
                            message = if (save) bookmarkAdded else bookmarkRemoved,
                            actionLabel = if (save) null else undoBookmark,
                            duration = if (save) SnackbarDuration.Short else SnackbarDuration.Long,
                        )
                        if (result == SnackbarResult.ActionPerformed && repository.restoreSaved(removed)) {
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
    fun openVerticalCheck() {
        leaveInput()
        val target = if (page == Page.GROUND_PLANE) Page.GP_NEC else Page.WHIP_NEC
        if (target == Page.WHIP_NEC) whipParent = page
        screenStates.removeState(target.name)
        page = target
    }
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
        verticalCheck?.cancel()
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
            Page.HANDBOOK_QUAD, Page.HANDBOOK_DELTA, Page.HANDBOOK_HB9CV, Page.HANDBOOK_YAGI, Page.HANDBOOK_INVERTED_V, Page.HANDBOOK_MOXON, Page.HANDBOOK_HEXBEAM, Page.HANDBOOK_HALO, Page.HANDBOOK_TRAP, Page.HANDBOOK_CANTENNA, Page.HANDBOOK_DISCONE, Page.HANDBOOK_FOLDED, Page.HANDBOOK_G5RV, Page.HANDBOOK_ZS6BKW, Page.HANDBOOK_LPDA, Page.HANDBOOK_BICONICAL, Page.HANDBOOK_T2FD, Page.HANDBOOK_RHOMBIC, Page.HANDBOOK_BEVERAGE, Page.HANDBOOK_SMALL_LOOP, Page.HANDBOOK_TURNSTILE, Page.HANDBOOK_AXIAL_HELIX, Page.HANDBOOK_QUAGI, Page.HANDBOOK_DOUBLE_QUAD, Page.HANDBOOK_DIRECTIONAL_DELTA, Page.HANDBOOK_BIG_WHEEL, Page.HANDBOOK_BATWING, Page.HANDBOOK_ALFORD, Page.HANDBOOK_MALTESE_CROSS, Page.HANDBOOK_PAIRED_HELIX, Page.HANDBOOK_DL7QZ, Page.HANDBOOK_BOW_TIE, Page.HANDBOOK_ROD_FAN, Page.HANDBOOK_ANGLED_PLANAR, Page.HANDBOOK_FLAT_REFLECTOR, Page.HANDBOOK_STACKED_REFLECTOR, Page.HANDBOOK_CORNER_REFLECTOR, Page.HANDBOOK_LONG_BACKFIRE, Page.HANDBOOK_SHORT_BACKFIRE, Page.HANDBOOK_PLANAR_SLOT, Page.HANDBOOK_FOLDED_SLOT, Page.HANDBOOK_CYLINDRICAL_SLOT, Page.HANDBOOK_CONTOUR_SLOT, Page.HANDBOOK_FIVE_EIGHTHS, Page.HANDBOOK_VERTICAL_COLLINEAR, Page.HANDBOOK_DDRR, Page.HANDBOOK_X_QUAD, Page.HANDBOOK_DIRECTIONAL_VHF_RING, Page.HANDBOOK_WINDOW_QUAD, Page.HANDBOOK_MOBILE_HF_WHIP, Page.HANDBOOK_FERRITE_ROD, Page.HANDBOOK_ACTIVE_MONOPOLE, Page.HANDBOOK_ACTIVE_LOOP, Page.HANDBOOK_WINDOM, Page.HANDBOOK_END_FED_ZEPP, Page.HANDBOOK_FUCHS, Page.HANDBOOK_EXTENDED_DOUBLE_ZEPP, Page.HANDBOOK_INVERTED_L_WIRE, Page.HANDBOOK_TERMINATED_V, Page.HANDBOOK_BRUCE_ARRAY, Page.HANDBOOK_STERBA_CURTAIN, Page.HANDBOOK_W8JK, Page.HANDBOOK_ZL_SPECIAL, Page.HANDBOOK_REVERSIBLE_BEAM, Page.HANDBOOK_G6LX_RECTANGULAR_LOOP, Page.HANDBOOK_G4ZU_BIRDCAGE, Page.HANDBOOK_DL2FA_DRIVEN_QUAD, Page.HANDBOOK_SWISS_QUAD, Page.HANDBOOK_DJ4VM_MULTIBAND_QUAD, Page.HANDBOOK_VK2AOU_TRIBAND_QUAD, Page.HANDBOOK_COMPACT_DUAL_BAND_DELTA, Page.HANDBOOK_WA0UDJ_TRIBAND_DELTA, Page.HANDBOOK_HB9ADQ_MULTIBAND_DELTA, Page.HANDBOOK_KH6OR_DUAL_BAND_YAGI, Page.HANDBOOK_W8FYR_DUAL_BAND_YAGI, Page.HANDBOOK_W4KFC_DUAL_BAND_YAGI, Page.HANDBOOK_VK2ABQ, Page.HANDBOOK_W4NNQ, Page.HANDBOOK_CQPA, Page.HANDBOOK_GUYED_QUAD, Page.HANDBOOK_FOUR_ELEMENT_QUAD, Page.HANDBOOK_THREE_FIVE_ELEMENT_QUAD, Page.HANDBOOK_KC6T_QUAD, Page.HANDBOOK_NESTED_DUAL_BAND_DELTA, Page.HANDBOOK_W2EGH_DELTA, Page.HANDBOOK_LOW_BASE_QUAD, Page.HANDBOOK_LOG_YAG, Page.HANDBOOK_K4EWG_V, Page.HANDBOOK_TELERANA, Page.HANDBOOK_SLEEVE_DIPOLE, Page.HANDBOOK_HILLE_T, Page.HANDBOOK_COAX_VERTICAL, Page.HANDBOOK_MULTEE, Page.HANDBOOK_SWITCHED_GROUND_PLANE, Page.HANDBOOK_TRIBAND_GROUND_PLANE, Page.HANDBOOK_WB1FSB, Page.HANDBOOK_LA1EI, Page.HANDBOOK_DL2EO, Page.HANDBOOK_OD5CG, Page.HANDBOOK_NO_SWITCH_GROUND_PLANE, Page.HANDBOOK_VK2AZN, Page.HANDBOOK_VK2AZN_DUAL, Page.HANDBOOK_TRAP_VERTICAL, Page.HANDBOOK_DK9FN, Page.HANDBOOK_W1JF, Page.HANDBOOK_HALF_WAVE_DDRR, Page.HANDBOOK_VERTICAL_T2FD, Page.HANDBOOK_W5WEU, Page.HANDBOOK_TLDL, Page.HANDBOOK_HALF_DELTA, Page.HANDBOOK_PA0LU, Page.HANDBOOK_QH_BEAM, Page.HANDBOOK_DL6WD_DELTA, Page.HANDBOOK_DL4KCJ_HELIX, Page.HANDBOOK_FERRIS_WHEEL, Page.HANDBOOK_AMA2_DK5CZ, Page.HANDBOOK_EMGL_DL2FA, Page.HANDBOOK_DK1MM_SIX_METER_LOOP, Page.HANDBOOK_G0JXU_MOBILE_LOOP, Page.HANDBOOK_W5QJR_OCTAGONAL_LOOP, Page.HANDBOOK_G2BZQ_TOP_BAND_FERRITER, Page.HANDBOOK_DL7PE_SQUARE_LOOP, Page.HANDBOOK_DL6RAL_COPPER_LOOP, Page.HANDBOOK_DF8UL_MOVING_PLATE_LOOP, Page.HANDBOOK_YAGI_145_FOLDED, Page.HANDBOOK_YAGI_145_NARROW, Page.HANDBOOK_YAGI_145_SIX, Page.HANDBOOK_YAGI_145_NINE, Page.HANDBOOK_YAGI_70CM_FOUR, Page.HANDBOOK_YAGI_70CM_SIX, Page.HANDBOOK_YAGI_DL2RSX, Page.HANDBOOK_YAGI_DL6WU_2M, Page.HANDBOOK_YAGI_2M_PORTABLE_SEVEN, Page.HANDBOOK_YAGI_OK1DE, Page.HANDBOOK_YAGI_DL6WU_70CM, Page.HANDBOOK_YAGI_70CM_WIDE, Page.HANDBOOK_FOUR_BAY_VHF_ARRAY, Page.HANDBOOK_FOUR_BAY_REFLECTOR_ARRAY, Page.HANDBOOK_THREE_BAY_VHF_ARRAY, Page.HANDBOOK_FIVE_BAY_VHF_ARRAY, Page.HANDBOOK_SECTIONED_VHF_ARRAY, Page.HANDBOOK_TWELVE_ELEMENT_VHF_ARRAY, Page.HANDBOOK_DL6MH_REFLECTOR_ARRAY, Page.HANDBOOK_SIXTEEN_ELEMENT_VHF_ARRAY, Page.HANDBOOK_TWELVE_ELEMENT_UHF_ARRAY, Page.HANDBOOK_HB9CV_FOUR_BAY, Page.HANDBOOK_HB9CV_FOUR_BAY_VERTICAL, Page.HANDBOOK_DL2RSX_TWO_BAY, Page.HANDBOOK_DL2RSX_SIDE_BY_SIDE, Page.HANDBOOK_DL2RSX_FOUR_BAY, Page.HANDBOOK_DL2RSX_MATRIX, Page.HANDBOOK_DL2RSX_SIX, Page.HANDBOOK_OH2EW_6X6, Page.HANDBOOK_SHORT_YAGI_4X4, Page.HANDBOOK_DL7KM_2M, Page.HANDBOOK_DL7KM_70CM, Page.HANDBOOK_COAXIAL_J_POLE, Page.HANDBOOK_WB0QH_COLLINEAR, Page.HANDBOOK_RINGO_RANGER, Page.HANDBOOK_ISOPOLE, Page.HANDBOOK_HALO_145, Page.HANDBOOK_ANGULAR_FOLDED_DIPOLE, Page.HANDBOOK_G3JVQ_TWISTER, Page.HANDBOOK_SEVEN_ELEMENT_CROSS_YAGI, Page.HANDBOOK_STAGGERED_CROSS_YAGI, Page.HANDBOOK_TRANSVERSE_CROSS_YAGI, Page.HANDBOOK_V_MEANDER_LPA, Page.HANDBOOK_TRIANGULAR_V_LPA, Page.HANDBOOK_SHORT_NORMAL_HELIX, Page.HANDBOOK_DOUBLE_NORMAL_HELIX, Page.HANDBOOK_HELIKON, Page.HANDBOOK_STACKED_V_UHF, Page.HANDBOOK_UHF_RHOMBIC, Page.HANDBOOK_STACKED_DOUBLE_QUAD, Page.HANDBOOK_FOUR_DOUBLE_QUAD_ARRAY, Page.HANDBOOK_DOUBLE_DIAMOND_RADIATOR, Page.HANDBOOK_DL7KM_HYBRID_DOUBLE_QUAD, Page.HANDBOOK_DL7KM_HYBRID_PAIR, Page.HANDBOOK_DL7KM_HYBRID_FOUR, Page.HANDBOOK_DL7KM_HYBRID_435, Page.HANDBOOK_DL6DW_QUADRUPLE_QUAD, Page.HANDBOOK_W1HBQ_CURTAIN_QUAD, Page.HANDBOOK_VHF_MULTI_ELEMENT_QUAD, Page.HANDBOOK_MOBILE_DISTRIBUTED_HELIX_15M, Page.HANDBOOK_MOBILE_DISTRIBUTED_HELIX_80M, Page.HANDBOOK_MOBILE_END_FED_HALF_WAVE_145, Page.HANDBOOK_DIRECTION_FINDING_LOOP_80M, Page.HANDBOOK_FERRITE_DIRECTION_FINDER_80M, Page.HANDBOOK_DJ0TR_HB9CV_DIRECTION_FINDER, Page.HANDBOOK_G4NNA_MINIATURE_DIRECTION_FINDER, Page.HANDBOOK_HANDHELD_CB_WHIP_27, Page.HANDBOOK_MOBILE_CB_LOADED_WHIP_27, Page.HANDBOOK_CB_BASE_FIVE_EIGHTHS_27, Page.HANDBOOK_CB_MINI_PHASED_BEAM_27, Page.HANDBOOK_BROADCAST_T_RECEIVE_WIRE, Page.HANDBOOK_BROADCAST_LONG_WIRE_TRANSFORMER, Page.HANDBOOK_BROADCAST_PASSIVE_WHIP, Page.HANDBOOK_DL2ANM_WIDEBAND_RECEIVE, Page.HANDBOOK_CAR_BROADCAST_TELESCOPIC_WHIP, Page.HANDBOOK_TV_VHF_TWO_ELEMENT, Page.HANDBOOK_TV_VHF_THREE_ELEMENT, Page.HANDBOOK_TV_VHF_FOUR_ELEMENT, Page.HANDBOOK_TV_VHF_SIX_ELEMENT, Page.HANDBOOK_TV_VHF_EIGHT_ELEMENT, Page.HANDBOOK_TV_VHF_NINE_ELEMENT, Page.HANDBOOK_TV_VHF_THIRTEEN_ELEMENT, Page.HANDBOOK_TV_VHF_TWENTY_ELEMENT, Page.HANDBOOK_TV_VHF_TWELVE_ELEMENT_ARRAY, Page.HANDBOOK_TV_VHF_TWO_TIER_YAGI, Page.HANDBOOK_TV_VHF_FOUR_TIER_YAGI, Page.HANDBOOK_TV_VHF_TWO_BY_TWO_YAGI_ARRAY, Page.HANDBOOK_TV_UHF_EIGHT_ELEMENT, Page.HANDBOOK_TV_UHF_SIXTEEN_ELEMENT, Page.HANDBOOK_TV_UHF_TWENTY_FOUR_ELEMENT, Page.HANDBOOK_PRIME_FOCUS_SATELLITE_DISH, Page.HANDBOOK_OFFSET_SATELLITE_DISH, Page.HANDBOOK_CASSEGRAIN_SATELLITE_DISH, Page.HANDBOOK_GREGORIAN_SATELLITE_DISH, Page.HANDBOOK_OFFSET_CASSEGRAIN_VLBA, Page.HANDBOOK_OFFSET_GREGORIAN_GREEN_BANK, Page.HANDBOOK_FLAT_SATELLITE_PANEL, Page.HANDBOOK_BROADCAST_MAST_RADIATOR, Page.HANDBOOK_FRANKLIN_BROADCAST_MAST, Page.HANDBOOK_TWO_TOWER_MEDIUM_WAVE_ARRAY, Page.HANDBOOK_HF_FAN_DIPOLE, Page.HANDBOOK_HF_MATCHED_THREE_BAND_DIPOLE, Page.HANDBOOK_HF_MATCHED_FOUR_BAND_DIPOLE, Page.HANDBOOK_HF_HB9KL_NESTED_DIPOLE, Page.HANDBOOK_HF_OVC26_NESTED_DIPOLE, Page.HANDBOOK_HF_MOR_GAIN_DIPOLE, Page.HANDBOOK_HF_WIRE_PYRAMID, Page.HANDBOOK_HF_CLOSED_BROADBAND_DIPOLE, Page.HANDBOOK_LANDSTORFER_TRIBROKEN_DIPOLE, Page.HANDBOOK_BENSCH_EXTENDED_DIPOLES, Page.HANDBOOK_K4EF_SIX_BAND_WIRE, Page.HANDBOOK_TERMINATED_LONG_WIRE, Page.HANDBOOK_W9PNE_X_BEAM, Page.HANDBOOK_G3LDO_DOUBLE_D, Page.HANDBOOK_VK2AOU_LOADED_MINI_BEAM, Page.HANDBOOK_W8YIN_HELICAL_MINI_BEAM, Page.HANDBOOK_TEN_METER_FIBERGLASS_BEAM, Page.HANDBOOK_G3YDX_MINI_QUAD, Page.HANDBOOK_G4ZU_TRIBAND_BEAM, Page.HANDBOOK_VK2AOU_TRIBAND_BEAM, Page.HANDBOOK_DL1FK_TRIBAND_BEAM, Page.HANDBOOK_W3DZZ_TRIBAND_BEAM, Page.HANDBOOK_DJ5XA_23CM_YAGI, Page.HANDBOOK_DK2LR_23CM_ARRAY, Page.HANDBOOK_DL3WR_23CM_LOOP_YAGI, Page.HANDBOOK_DJ1SL_23CM_HELIX, Page.HANDBOOK_SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN, Page.HANDBOOK_DL7AB_MULTIBAND_WIRE, Page.HANDBOOK_HORIZONTAL_VEE_BEAM, Page.HANDBOOK_HF_QUADRANT, Page.HANDBOOK_HF_CURTAIN_HRS, Page.HANDBOOK_VHF_FOUR_DIPOLE_PANEL, Page.HANDBOOK_VHF_UHF_EIGHT_DIPOLE_PANEL, Page.HANDBOOK_UHF_FOUR_FACE_BROADCAST_ARRAY, Page.HANDBOOK_HORN_REFLECTOR_RELAY, Page.HANDBOOK_PASSIVE_MICROWAVE_REFLECTOR, Page.HANDBOOK_MOBILE_UHF_COLLINEAR, Page.HANDBOOK_MARINE_HF_WHIP, Page.HANDBOOK_MARINE_CROSSED_LOOP_DF, Page.HANDBOOK_ADCOCK_H_DIRECTION_FINDER, Page.HANDBOOK_DOPPLER_DF_ARRAY, Page.HANDBOOK_GPS_L1_QUADRIFILAR, Page.HANDBOOK_AIRCRAFT_VHF_COM_BLADE, Page.HANDBOOK_AIRCRAFT_VOR_LOC, Page.HANDBOOK_AIRCRAFT_ILS_MARKER, Page.HANDBOOK_AIRCRAFT_ILS_GLIDE_SLOPE, Page.HANDBOOK_AIRCRAFT_DME_BLADE, Page.HANDBOOK_AIRCRAFT_SSR_TRANSPONDER_ROD, Page.HANDBOOK_AIRCRAFT_SSR_ANNULAR_SLOT, Page.HANDBOOK_AIRCRAFT_COMBINED_COM_VOR, Page.HANDBOOK_AIRCRAFT_HF_WIRE, Page.HANDBOOK_AIRCRAFT_ADF_CROSSED_LOOP, Page.HANDBOOK_AIRCRAFT_VHF_COM_SLOT, Page.HANDBOOK_AIRCRAFT_OMEGA_VLF_WHIP, Page.HANDBOOK_AIRCRAFT_LORAN_A_TAIL_CAP, Page.HANDBOOK_AIRCRAFT_OMEGA_WING_LOOPS, Page.HANDBOOK_AIRCRAFT_LORAN_A_TRAILING_WIRE, Page.HANDBOOK_AIRCRAFT_HF_PROBE_747, Page.HANDBOOK_AIRCRAFT_HF_TAILCONE_DC9, Page.HANDBOOK_AIRCRAFT_HF_FIN_A330, Page.HANDBOOK_AIRCRAFT_RADIO_ALTIMETER_ANTENNAS, Page.HANDBOOK_AIRCRAFT_WEATHER_RADAR_GWX75, Page.HANDBOOK_AIRCRAFT_TCAS_ANT67A, Page.HANDBOOK_AIRCRAFT_ELT_ARTEX_110773, Page.HANDBOOK_AIRCRAFT_IRIDIUM_COMANT_CI490, Page.HANDBOOK_AIRCRAFT_GPS_GARMIN_GA35, Page.HANDBOOK_AIRCRAFT_STORMSCOPE_NY163, Page.HANDBOOK_AIRCRAFT_ADSB_RAMI_AV74, Page.HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT3800, Page.HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT700, Page.HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT1800, Page.HANDBOOK_AIRCRAFT_SATCOM_SENSOR_S658282101, Page.HANDBOOK_AIRCRAFT_INMARSAT_AEROANTENNA_AT159513, Page.HANDBOOK_AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123, Page.HANDBOOK_SATCOM_GPS_AEROANTENNA_AT1621262, Page.HANDBOOK_SATCOM_IRIDIUM_AEROANTENNA_AT162173, Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST740, Page.HANDBOOK_SATCOM_INMARSAT_BEAM_ISD700, Page.HANDBOOK_SATCOM_INMARSAT_BEAM_ISD710, Page.HANDBOOK_SATCOM_INMARSAT_BEAM_ISD720, Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST702, Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST202, Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST205, Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST714B, Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST703, Page.HANDBOOK_SATCOM_THURAYA_SCAN_62100, Page.HANDBOOK_SATCOM_THURAYA_SPACECOM_IP221, Page.HANDBOOK_SATCOM_THURAYA_MARINESTAR_MNB01, Page.HANDBOOK_SATCOM_THURAYA_COBHAM_EA1426, Page.HANDBOOK_SATCOM_THURAYA_COBHAM_EA1535, Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1548, Page.HANDBOOK_SATCOM_THURAYA_COBHAM_LPA1459, Page.HANDBOOK_SATCOM_THURAYA_COBHAM_FPA1563, Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1577, Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1486, Page.HANDBOOK_SATCOM_THURAYA_COBHAM_FPA2019, Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1977, Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1404, Page.HANDBOOK_SATCOM_THURAYA_COBHAM_LPA1405, Page.HANDBOOK_SATCOM_LBAND_CHELTON_FPA1265, Page.HANDBOOK_SATCOM_LBAND_CHELTON_FPA1258, Page.HANDBOOK_SATCOM_LBAND_CHELTON_AMH082, Page.HANDBOOK_SATCOM_AMATEUR_M2_436CP16, Page.HANDBOOK_SATCOM_AMATEUR_M2_EB432, Page.HANDBOOK_SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM, Page.HANDBOOK_SATCOM_AMATEUR_ARROW_II_146437, Page.HANDBOOK_SATCOM_AMATEUR_ELK_2M440L5, Page.HANDBOOK_VHF_M2_HO_LOOP_STACK, Page.HANDBOOK_HF_FULL_WAVE_DIPOLE, Page.HANDBOOK_HF_TWO_ELEMENT_WIRE_COLLINEAR, Page.HANDBOOK_HF_WIRE_FRANKLIN, Page.HANDBOOK_HF_WIRE_LAZY_H, Page.HANDBOOK_HF_WIRE_BIDIRECTIONAL_BISQUARE, Page.HANDBOOK_HF_WIRE_STACKED_BENT_DIPOLE, Page.HANDBOOK_HF_WIRE_SIX_SHOOTER ->
                if (page == Page.HANDBOOK_FRANKLIN_BROADCAST_MAST && handbookRelatedOrigin != null) {
                    page = requireNotNull(handbookRelatedOrigin)
                    handbookRelatedOrigin = null
                } else {
                    page = handbookOrigin
                }
            Page.HANDBOOK_BOOKMARKS -> page = Page.ANTENNA_HANDBOOK
            Page.HANDBOOK_SIZING -> page = Page.HANDBOOK_DIPOLE
            Page.ANTENNA_PARAMETER_TOOLS, Page.ANTENNA_CONSTRUCTION, Page.ADDITIONAL_TOOLS -> page = Page.CALCULATOR
            Page.CONSTRUCTION_YAGI, Page.YAGI_CALCULATOR -> {
                page = yagiLinkOrigin ?: if (page == Page.CONSTRUCTION_YAGI) Page.ANTENNA_CONSTRUCTION else Page.ANTENNA_PARAMETER_TOOLS
                yagiLinkOrigin = null
            }
            Page.INVERTED_V, Page.GROUND_PLANE, Page.FULL_WAVE_LOOP, Page.J_POLE, Page.SLIM_JIM, Page.MOXON, Page.HB9CV, Page.CANTENNA -> page = Page.ANTENNA_PARAMETER_TOOLS
            Page.RC_CHAIN, Page.MOBILE_ANTENNA_PLACEMENT, Page.UNIT_CONVERTER -> page = Page.ADDITIONAL_TOOLS
            Page.YAGI_SEGMENTATION -> page = segmentationParent
            Page.GP_NEC -> page = Page.GROUND_PLANE
            Page.WHIP_NEC -> page = whipParent
            Page.YAGI_SCALING -> page = if (scalingRestore != null) Page.JOURNAL else Page.ADDITIONAL_TOOLS
            Page.TRAP_DIPOLE -> page = if (trapRestore != null) Page.JOURNAL else Page.ANTENNA_PARAMETER_TOOLS
            Page.HALO_CB -> page = if (haloRestore != null) Page.JOURNAL else Page.ANTENNA_PARAMETER_TOOLS
            Page.CONSTRUCTION_COAX_DIPOLE, Page.CONSTRUCTION_HEXBEAM -> page = Page.ANTENNA_CONSTRUCTION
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
    fun openHexbeam(destination: Page) {
        leaveInput()
        if (destination == Page.LENGTH_TABLE) showHexbeam = true
        // Follow existing cross-links back rather than accumulating circular visits.
        if (returnToGuide?.returnPage == destination) {
            goBack()
            return
        }
        guideVisits = guideVisits + GuideVisit(destination, menuParents.size, null, page)
        page = destination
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
        val updateActions = rememberUpdateMenuActions(
            offerAllowed && (!BuildConfig.RUSTORE_BUILD || (journalStatus?.busy != true && measurementState?.busy != true && !state.loading)),
            page == Page.CALCULATOR, snackbar,
        )
        val noticeAction = updateActions.firstOrNull { it.notice != null }
        val guideUpdateAction = updateActions.firstOrNull { it.tag == "check-for-updates" }
        val toolGuide = toolGuideDestination(page, settings.section, journalPage == JournalPage.PROJECTS)
        val title = when (page) {
            Page.ANTENNA_CONSTRUCTION -> R.string.construction_title
            Page.CONSTRUCTION_YAGI -> R.string.construction_yagi_title
            Page.CONSTRUCTION_COAX_DIPOLE -> R.string.coax_guide_title
            Page.CONSTRUCTION_HEXBEAM -> R.string.hx_build_title
            Page.ANTENNA_PARAMETER_TOOLS -> R.string.antenna_parameter_tools
            Page.ADDITIONAL_TOOLS -> R.string.additional_tools
            Page.LENGTH_TABLE -> R.string.length_table_title
            Page.RC_CHAIN -> R.string.rc_title
            Page.MOBILE_ANTENNA_PLACEMENT -> R.string.mount_title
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
            Page.HANDBOOK_HEXBEAM -> R.string.handbook_hexbeam_title
            Page.HANDBOOK_HALO -> R.string.halo_title
            Page.HANDBOOK_TRAP -> R.string.handbook_trap_title
            Page.HANDBOOK_CANTENNA -> R.string.handbook_cantenna_title
            Page.HANDBOOK_DISCONE -> R.string.handbook_discone_title
            Page.HANDBOOK_FOLDED -> R.string.handbook_folded_title
            Page.HANDBOOK_G5RV -> R.string.handbook_g5rv_title
            Page.HANDBOOK_ZS6BKW -> R.string.handbook_zs6bkw_title
            Page.HANDBOOK_LPDA -> R.string.handbook_lpda_title
            Page.HANDBOOK_BICONICAL -> R.string.handbook_biconical_title
            Page.HANDBOOK_T2FD -> R.string.handbook_group_t2fd_title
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
            Page.HANDBOOK_VERTICAL_T2FD -> R.string.handbook_group_t2fd_title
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
            Page.HANDBOOK_TWELVE_ELEMENT_VHF_ARRAY -> R.string.handbook_group_twelve_element_title
            Page.HANDBOOK_SIXTEEN_ELEMENT_VHF_ARRAY -> R.string.handbook_sixteen_element_vhf_array_title
            Page.HANDBOOK_TWELVE_ELEMENT_UHF_ARRAY -> R.string.handbook_group_twelve_element_title
            Page.HANDBOOK_HB9CV_FOUR_BAY -> R.string.handbook_hb9cv_four_bay_title
            Page.HANDBOOK_HB9CV_FOUR_BAY_VERTICAL -> R.string.handbook_hb9cv_four_bay_vertical_title
            Page.HANDBOOK_DL2RSX_TWO_BAY -> R.string.handbook_dl2rsx_two_bay_title
            Page.HANDBOOK_DL2RSX_SIDE_BY_SIDE -> R.string.handbook_dl2rsx_side_by_side_title
            Page.HANDBOOK_DL2RSX_FOUR_BAY -> R.string.handbook_dl2rsx_four_bay_title
            Page.HANDBOOK_DL2RSX_MATRIX -> R.string.handbook_dl2rsx_matrix_title
            Page.HANDBOOK_DL2RSX_SIX -> R.string.handbook_dl2rsx_six_title
            Page.HANDBOOK_OH2EW_6X6 -> R.string.handbook_oh2ew_6x6_title
            Page.HANDBOOK_SHORT_YAGI_4X4 -> R.string.handbook_short_yagi_4x4_title
            Page.HANDBOOK_DL7KM_2M -> R.string.handbook_dl7km_2m_title
            Page.HANDBOOK_DL7KM_70CM -> R.string.handbook_dl7km_70cm_title
            Page.HANDBOOK_COAXIAL_J_POLE -> R.string.handbook_coaxial_j_pole_title
            Page.HANDBOOK_WB0QH_COLLINEAR -> R.string.handbook_wb0qh_collinear_title
            Page.HANDBOOK_RINGO_RANGER -> R.string.handbook_ringo_ranger_title
            Page.HANDBOOK_ISOPOLE -> R.string.handbook_isopole_title
            Page.HANDBOOK_HALO_145 -> R.string.handbook_halo_145_title
            Page.HANDBOOK_ANGULAR_FOLDED_DIPOLE -> R.string.handbook_angular_folded_dipole_title
            Page.HANDBOOK_G3JVQ_TWISTER -> R.string.handbook_g3jvq_twister_title
            Page.HANDBOOK_SEVEN_ELEMENT_CROSS_YAGI -> R.string.handbook_seven_element_cross_yagi_title
            Page.HANDBOOK_STAGGERED_CROSS_YAGI -> R.string.handbook_staggered_cross_yagi_title
            Page.HANDBOOK_TRANSVERSE_CROSS_YAGI -> R.string.handbook_transverse_cross_yagi_title
            Page.HANDBOOK_V_MEANDER_LPA -> R.string.handbook_v_meander_lpa_title
            Page.HANDBOOK_TRIANGULAR_V_LPA -> R.string.handbook_triangular_v_lpa_title
            Page.HANDBOOK_SHORT_NORMAL_HELIX -> R.string.handbook_short_normal_helix_title
            Page.HANDBOOK_DOUBLE_NORMAL_HELIX -> R.string.handbook_double_normal_helix_title
            Page.HANDBOOK_HELIKON -> R.string.handbook_helikon_title
            Page.HANDBOOK_STACKED_V_UHF -> R.string.handbook_stacked_v_uhf_title
            Page.HANDBOOK_UHF_RHOMBIC -> R.string.handbook_uhf_rhombic_title
            Page.HANDBOOK_STACKED_DOUBLE_QUAD -> R.string.handbook_stacked_double_quad_title
            Page.HANDBOOK_FOUR_DOUBLE_QUAD_ARRAY -> R.string.handbook_four_double_quad_array_title
            Page.HANDBOOK_DOUBLE_DIAMOND_RADIATOR -> R.string.handbook_double_diamond_radiator_title
            Page.HANDBOOK_DL7KM_HYBRID_DOUBLE_QUAD -> R.string.handbook_dl7km_hybrid_double_quad_title
            Page.HANDBOOK_DL7KM_HYBRID_PAIR -> R.string.handbook_dl7km_hybrid_pair_title
            Page.HANDBOOK_DL7KM_HYBRID_FOUR -> R.string.handbook_dl7km_hybrid_four_title
            Page.HANDBOOK_DL7KM_HYBRID_435 -> R.string.handbook_dl7km_hybrid_435_title
            Page.HANDBOOK_DL6DW_QUADRUPLE_QUAD -> R.string.handbook_dl6dw_quadruple_quad_title
            Page.HANDBOOK_VHF_MULTI_ELEMENT_QUAD -> R.string.handbook_vhf_multi_element_quad_title
            Page.HANDBOOK_MOBILE_DISTRIBUTED_HELIX_15M -> R.string.handbook_mobile_distributed_helix_15m_title
            Page.HANDBOOK_MOBILE_DISTRIBUTED_HELIX_80M -> R.string.handbook_mobile_distributed_helix_80m_title
            Page.HANDBOOK_MOBILE_END_FED_HALF_WAVE_145 -> R.string.handbook_mobile_end_fed_half_wave_145_title
            Page.HANDBOOK_DIRECTION_FINDING_LOOP_80M -> R.string.handbook_80m_direction_finding_loop_title
            Page.HANDBOOK_FERRITE_DIRECTION_FINDER_80M -> R.string.handbook_80m_ferrite_direction_finder_title
            Page.HANDBOOK_DJ0TR_HB9CV_DIRECTION_FINDER -> R.string.handbook_dj0tr_hb9cv_direction_finder_title
            Page.HANDBOOK_G4NNA_MINIATURE_DIRECTION_FINDER -> R.string.handbook_g4nna_miniature_direction_finder_title
            Page.HANDBOOK_PRIME_FOCUS_SATELLITE_DISH -> R.string.handbook_prime_focus_satellite_dish_title
            Page.HANDBOOK_OFFSET_SATELLITE_DISH -> R.string.handbook_offset_satellite_dish_title
            Page.HANDBOOK_CASSEGRAIN_SATELLITE_DISH -> R.string.handbook_cassegrain_satellite_dish_title
            Page.HANDBOOK_OFFSET_CASSEGRAIN_VLBA -> R.string.handbook_offset_cassegrain_vlba_title
            Page.HANDBOOK_OFFSET_GREGORIAN_GREEN_BANK -> R.string.handbook_offset_gregorian_green_bank_title
            Page.HANDBOOK_FLAT_SATELLITE_PANEL -> R.string.handbook_flat_satellite_panel_title
            Page.HANDBOOK_BROADCAST_MAST_RADIATOR -> R.string.handbook_broadcast_mast_radiator_title
            Page.HANDBOOK_FRANKLIN_BROADCAST_MAST -> R.string.handbook_franklin_broadcast_mast_title
            Page.HANDBOOK_HF_WIRE_SIX_SHOOTER -> R.string.handbook_hf_wire_six_shooter_title
            Page.HANDBOOK_HF_WIRE_STACKED_BENT_DIPOLE -> R.string.handbook_hf_wire_stacked_bent_dipole_title
            Page.HANDBOOK_HF_WIRE_BIDIRECTIONAL_BISQUARE -> R.string.handbook_hf_wire_bidirectional_bisquare_title
            Page.HANDBOOK_HF_WIRE_LAZY_H -> R.string.handbook_hf_wire_lazy_h_title
            Page.HANDBOOK_HF_WIRE_FRANKLIN -> R.string.handbook_hf_wire_franklin_title
            Page.HANDBOOK_HF_TWO_ELEMENT_WIRE_COLLINEAR -> R.string.handbook_hf_two_element_wire_collinear_title
            Page.HANDBOOK_HF_FULL_WAVE_DIPOLE -> R.string.handbook_hf_full_wave_dipole_title
            Page.HANDBOOK_VHF_M2_HO_LOOP_STACK -> R.string.handbook_vhf_m2_ho_loop_stack_title
            Page.HANDBOOK_SATCOM_AMATEUR_ELK_2M440L5 -> R.string.handbook_satcom_amateur_elk_2m440l5_title
            Page.HANDBOOK_SATCOM_AMATEUR_ARROW_II_146437 -> R.string.handbook_satcom_amateur_arrow_ii_146437_title
            Page.HANDBOOK_SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM -> R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_title
            Page.HANDBOOK_SATCOM_AMATEUR_M2_EB432 -> R.string.handbook_satcom_amateur_m2_eb432_title
            Page.HANDBOOK_SATCOM_AMATEUR_M2_436CP16 -> R.string.handbook_satcom_amateur_m2_436cp16_title
            Page.HANDBOOK_SATCOM_LBAND_CHELTON_AMH082 -> R.string.handbook_satcom_lband_chelton_amh082_title
            Page.HANDBOOK_SATCOM_LBAND_CHELTON_FPA1258 -> R.string.handbook_satcom_lband_chelton_fpa1258_title
            Page.HANDBOOK_SATCOM_LBAND_CHELTON_FPA1265 -> R.string.handbook_satcom_lband_chelton_fpa1265_title
            Page.HANDBOOK_SATCOM_THURAYA_COBHAM_LPA1405 -> R.string.handbook_satcom_thuraya_cobham_lpa1405_title
            Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1404 -> R.string.handbook_satcom_thuraya_cobham_hoa1404_title
            Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1977 -> R.string.handbook_satcom_thuraya_cobham_hoa1977_title
            Page.HANDBOOK_SATCOM_THURAYA_COBHAM_FPA2019 -> R.string.handbook_satcom_thuraya_cobham_fpa2019_title
            Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1486 -> R.string.handbook_satcom_thuraya_cobham_hoa1486_title
            Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1577 -> R.string.handbook_satcom_thuraya_cobham_hoa1577_title
            Page.HANDBOOK_SATCOM_THURAYA_COBHAM_FPA1563 -> R.string.handbook_satcom_thuraya_cobham_fpa1563_title
            Page.HANDBOOK_SATCOM_THURAYA_COBHAM_LPA1459 -> R.string.handbook_satcom_thuraya_cobham_lpa1459_title
            Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1548 -> R.string.handbook_satcom_thuraya_cobham_hoa1548_title
            Page.HANDBOOK_SATCOM_THURAYA_COBHAM_EA1535 -> R.string.handbook_satcom_thuraya_cobham_ea1535_title
            Page.HANDBOOK_SATCOM_THURAYA_COBHAM_EA1426 -> R.string.handbook_satcom_thuraya_cobham_ea1426_title
            Page.HANDBOOK_SATCOM_THURAYA_MARINESTAR_MNB01 -> R.string.handbook_satcom_thuraya_marinestar_mnb01_title
            Page.HANDBOOK_SATCOM_THURAYA_SPACECOM_IP221 -> R.string.handbook_satcom_thuraya_spacecom_ip221_title
            Page.HANDBOOK_SATCOM_THURAYA_SCAN_62100 -> R.string.handbook_satcom_thuraya_scan_62100_title
            Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST703 -> R.string.handbook_satcom_iridium_beam_rst703_title
            Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST714B -> R.string.handbook_satcom_iridium_beam_rst714b_title
            Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST205 -> R.string.handbook_satcom_iridium_beam_rst205_title
            Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST202 -> R.string.handbook_satcom_iridium_beam_rst202_title
            Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST702 -> R.string.handbook_satcom_iridium_beam_rst702_title
            Page.HANDBOOK_SATCOM_INMARSAT_BEAM_ISD720 -> R.string.handbook_satcom_inmarsat_beam_isd720_title
            Page.HANDBOOK_SATCOM_INMARSAT_BEAM_ISD710 -> R.string.handbook_satcom_inmarsat_beam_isd710_title
            Page.HANDBOOK_SATCOM_INMARSAT_BEAM_ISD700 -> R.string.handbook_satcom_inmarsat_beam_isd700_title
            Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST740 -> R.string.handbook_satcom_iridium_beam_rst740_title
            Page.HANDBOOK_SATCOM_IRIDIUM_AEROANTENNA_AT162173 -> R.string.handbook_satcom_iridium_aeroantenna_at162173_title
            Page.HANDBOOK_SATCOM_GPS_AEROANTENNA_AT1621262 -> R.string.handbook_satcom_gps_aeroantenna_at1621262_title
            Page.HANDBOOK_AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123 -> R.string.handbook_aircraft_iridium_aeroantenna_at162123_title
            Page.HANDBOOK_AIRCRAFT_INMARSAT_AEROANTENNA_AT159513 -> R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_title
            Page.HANDBOOK_AIRCRAFT_SATCOM_SENSOR_S658282101 -> R.string.handbook_aircraft_satcom_sensor_s658282101_title
            Page.HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT1800 -> R.string.handbook_aircraft_inmarsat_honeywell_amt1800_title
            Page.HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT700 -> R.string.handbook_aircraft_inmarsat_honeywell_amt700_title
            Page.HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT3800 -> R.string.handbook_aircraft_inmarsat_honeywell_amt3800_title
            Page.HANDBOOK_AIRCRAFT_ADSB_RAMI_AV74 -> R.string.handbook_aircraft_adsb_rami_av74_title
            Page.HANDBOOK_AIRCRAFT_STORMSCOPE_NY163 -> R.string.handbook_aircraft_stormscope_ny163_title
            Page.HANDBOOK_AIRCRAFT_GPS_GARMIN_GA35 -> R.string.handbook_aircraft_gps_garmin_ga35_title
            Page.HANDBOOK_AIRCRAFT_IRIDIUM_COMANT_CI490 -> R.string.handbook_aircraft_iridium_comant_ci490_title
            Page.HANDBOOK_AIRCRAFT_ELT_ARTEX_110773 -> R.string.handbook_aircraft_elt_artex_110773_title
            Page.HANDBOOK_AIRCRAFT_TCAS_ANT67A -> R.string.handbook_aircraft_tcas_ant67a_title
            Page.HANDBOOK_AIRCRAFT_WEATHER_RADAR_GWX75 -> R.string.handbook_aircraft_weather_radar_gwx75_title
            Page.HANDBOOK_AIRCRAFT_RADIO_ALTIMETER_ANTENNAS -> R.string.handbook_aircraft_radio_altimeter_antennas_title
            Page.HANDBOOK_AIRCRAFT_HF_FIN_A330 -> R.string.handbook_aircraft_hf_fin_a330_title
            Page.HANDBOOK_AIRCRAFT_HF_TAILCONE_DC9 -> R.string.handbook_aircraft_hf_tailcone_dc9_title
            Page.HANDBOOK_AIRCRAFT_HF_PROBE_747 -> R.string.handbook_aircraft_hf_probe_747_title
            Page.HANDBOOK_AIRCRAFT_LORAN_A_TRAILING_WIRE -> R.string.handbook_aircraft_loran_a_trailing_wire_title
            Page.HANDBOOK_AIRCRAFT_OMEGA_WING_LOOPS -> R.string.handbook_aircraft_omega_wing_loops_title
            Page.HANDBOOK_AIRCRAFT_LORAN_A_TAIL_CAP -> R.string.handbook_aircraft_loran_a_tail_cap_title
            Page.HANDBOOK_AIRCRAFT_OMEGA_VLF_WHIP -> R.string.handbook_aircraft_omega_vlf_whip_title
            Page.HANDBOOK_AIRCRAFT_VHF_COM_SLOT -> R.string.handbook_aircraft_vhf_com_slot_title
            Page.HANDBOOK_AIRCRAFT_ADF_CROSSED_LOOP -> R.string.handbook_aircraft_adf_crossed_loop_title
            Page.HANDBOOK_AIRCRAFT_HF_WIRE -> R.string.handbook_aircraft_hf_wire_title
            Page.HANDBOOK_AIRCRAFT_COMBINED_COM_VOR -> R.string.handbook_aircraft_combined_com_vor_title
            Page.HANDBOOK_AIRCRAFT_SSR_ANNULAR_SLOT -> R.string.handbook_aircraft_ssr_annular_slot_title
            Page.HANDBOOK_AIRCRAFT_SSR_TRANSPONDER_ROD -> R.string.handbook_aircraft_ssr_transponder_rod_title
            Page.HANDBOOK_AIRCRAFT_DME_BLADE -> R.string.handbook_aircraft_dme_blade_title
            Page.HANDBOOK_AIRCRAFT_ILS_GLIDE_SLOPE -> R.string.handbook_aircraft_ils_glide_slope_title
            Page.HANDBOOK_AIRCRAFT_ILS_MARKER -> R.string.handbook_aircraft_ils_marker_title
            Page.HANDBOOK_AIRCRAFT_VOR_LOC -> R.string.handbook_aircraft_vor_loc_title
            Page.HANDBOOK_AIRCRAFT_VHF_COM_BLADE -> R.string.handbook_aircraft_vhf_com_blade_title
            Page.HANDBOOK_GPS_L1_QUADRIFILAR -> R.string.handbook_gps_l1_quadrifilar_title
            Page.HANDBOOK_DOPPLER_DF_ARRAY -> R.string.handbook_doppler_df_array_title
            Page.HANDBOOK_ADCOCK_H_DIRECTION_FINDER -> R.string.handbook_adcock_h_direction_finder_title
            Page.HANDBOOK_MARINE_CROSSED_LOOP_DF -> R.string.handbook_marine_crossed_loop_df_title
            Page.HANDBOOK_MARINE_HF_WHIP -> R.string.handbook_marine_hf_whip_title
            Page.HANDBOOK_MOBILE_UHF_COLLINEAR -> R.string.handbook_mobile_uhf_collinear_title
            Page.HANDBOOK_PASSIVE_MICROWAVE_REFLECTOR -> R.string.handbook_passive_microwave_reflector_title
            Page.HANDBOOK_HORN_REFLECTOR_RELAY -> R.string.handbook_horn_reflector_relay_title
            Page.HANDBOOK_UHF_FOUR_FACE_BROADCAST_ARRAY -> R.string.handbook_uhf_four_face_broadcast_array_title
            Page.HANDBOOK_VHF_UHF_EIGHT_DIPOLE_PANEL -> R.string.handbook_vhf_uhf_eight_dipole_panel_title
            Page.HANDBOOK_VHF_FOUR_DIPOLE_PANEL -> R.string.handbook_vhf_four_dipole_panel_title
            Page.HANDBOOK_HF_CURTAIN_HRS -> R.string.handbook_hf_curtain_hrs_title
            Page.HANDBOOK_HF_QUADRANT -> R.string.handbook_hf_quadrant_title
            Page.HANDBOOK_HF_FAN_DIPOLE -> R.string.handbook_hf_fan_dipole_title
            Page.HANDBOOK_HF_MATCHED_THREE_BAND_DIPOLE -> R.string.handbook_hf_matched_three_band_dipole_title
            Page.HANDBOOK_HF_MATCHED_FOUR_BAND_DIPOLE -> R.string.handbook_hf_matched_four_band_dipole_title
            Page.HANDBOOK_HF_HB9KL_NESTED_DIPOLE -> R.string.handbook_hf_hb9kl_nested_dipole_title
            Page.HANDBOOK_HF_OVC26_NESTED_DIPOLE -> R.string.handbook_hf_ovc26_nested_dipole_title
            Page.HANDBOOK_HF_MOR_GAIN_DIPOLE -> R.string.handbook_hf_mor_gain_dipole_title
            Page.HANDBOOK_HF_WIRE_PYRAMID -> R.string.handbook_hf_wire_pyramid_title
            Page.HANDBOOK_HF_CLOSED_BROADBAND_DIPOLE -> R.string.handbook_hf_closed_broadband_dipole_title
            Page.HANDBOOK_LANDSTORFER_TRIBROKEN_DIPOLE -> R.string.handbook_landstorfer_tribroken_dipole_title
            Page.HANDBOOK_BENSCH_EXTENDED_DIPOLES -> R.string.handbook_bensch_extended_dipoles_title
            Page.HANDBOOK_TEN_METER_FIBERGLASS_BEAM -> R.string.handbook_ten_meter_fiberglass_beam_title
            Page.HANDBOOK_G3YDX_MINI_QUAD -> R.string.handbook_g3ydx_mini_quad_title
            Page.HANDBOOK_G4ZU_TRIBAND_BEAM -> R.string.handbook_g4zu_triband_beam_title
            Page.HANDBOOK_VK2AOU_TRIBAND_BEAM -> R.string.handbook_vk2aou_triband_beam_title
            Page.HANDBOOK_DL1FK_TRIBAND_BEAM -> R.string.handbook_dl1fk_triband_beam_title
            Page.HANDBOOK_W3DZZ_TRIBAND_BEAM -> R.string.handbook_w3dzz_triband_beam_title
            Page.HANDBOOK_DJ5XA_23CM_YAGI -> R.string.handbook_dj5xa_23cm_yagi_title
            Page.HANDBOOK_DK2LR_23CM_ARRAY -> R.string.handbook_dk2lr_23cm_array_title
            Page.HANDBOOK_DL3WR_23CM_LOOP_YAGI -> R.string.handbook_dl3wr_23cm_loop_yagi_title
            Page.HANDBOOK_DJ1SL_23CM_HELIX -> R.string.handbook_dj1sl_23cm_helix_title
            Page.HANDBOOK_SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN -> R.string.handbook_scientific_atlanta_standard_gain_horn_title
            Page.HANDBOOK_W8YIN_HELICAL_MINI_BEAM -> R.string.handbook_w8yin_helical_mini_beam_title
            Page.HANDBOOK_VK2AOU_LOADED_MINI_BEAM -> R.string.handbook_vk2aou_loaded_mini_beam_title
            Page.HANDBOOK_G3LDO_DOUBLE_D -> R.string.handbook_g3ldo_double_d_title
            Page.HANDBOOK_W9PNE_X_BEAM -> R.string.handbook_w9pne_x_beam_title
            Page.HANDBOOK_TERMINATED_LONG_WIRE -> R.string.handbook_terminated_long_wire_title
            Page.HANDBOOK_K4EF_SIX_BAND_WIRE -> R.string.handbook_k4ef_six_band_wire_title
            Page.HANDBOOK_DL7AB_MULTIBAND_WIRE -> R.string.handbook_dl7ab_multiband_wire_title
            Page.HANDBOOK_HORIZONTAL_VEE_BEAM -> R.string.handbook_horizontal_vee_beam_title
            Page.HANDBOOK_TWO_TOWER_MEDIUM_WAVE_ARRAY -> R.string.handbook_two_tower_medium_wave_array_title
            Page.HANDBOOK_GREGORIAN_SATELLITE_DISH -> R.string.handbook_gregorian_satellite_dish_title
            Page.HANDBOOK_TV_UHF_TWENTY_FOUR_ELEMENT -> R.string.handbook_group_tv_uhf_yagi_title
            Page.HANDBOOK_TV_UHF_SIXTEEN_ELEMENT -> R.string.handbook_group_tv_uhf_yagi_title
            Page.HANDBOOK_TV_UHF_EIGHT_ELEMENT -> R.string.handbook_group_tv_uhf_yagi_title
            Page.HANDBOOK_TV_VHF_TWO_BY_TWO_YAGI_ARRAY -> R.string.handbook_tv_vhf_2x2_yagi_array_title
            Page.HANDBOOK_TV_VHF_FOUR_TIER_YAGI -> R.string.handbook_tv_vhf_four_tier_yagi_title
            Page.HANDBOOK_TV_VHF_TWO_TIER_YAGI -> R.string.handbook_tv_vhf_two_tier_yagi_title
            Page.HANDBOOK_TV_VHF_TWELVE_ELEMENT_ARRAY -> R.string.handbook_tv_vhf_twelve_element_array_title
            Page.HANDBOOK_TV_VHF_TWENTY_ELEMENT -> R.string.handbook_tv_vhf_twenty_element_title
            Page.HANDBOOK_TV_VHF_THIRTEEN_ELEMENT -> R.string.handbook_tv_vhf_thirteen_element_title
            Page.HANDBOOK_TV_VHF_NINE_ELEMENT -> R.string.handbook_tv_vhf_nine_element_title
            Page.HANDBOOK_TV_VHF_EIGHT_ELEMENT -> R.string.handbook_tv_vhf_eight_element_title
            Page.HANDBOOK_TV_VHF_SIX_ELEMENT -> R.string.handbook_tv_vhf_six_element_title
            Page.HANDBOOK_TV_VHF_FOUR_ELEMENT -> R.string.handbook_tv_vhf_four_element_title
            Page.HANDBOOK_TV_VHF_THREE_ELEMENT -> R.string.handbook_tv_vhf_three_element_title
            Page.HANDBOOK_TV_VHF_TWO_ELEMENT -> R.string.handbook_tv_vhf_two_element_title
            Page.HANDBOOK_CAR_BROADCAST_TELESCOPIC_WHIP -> R.string.handbook_car_broadcast_telescopic_whip_title
            Page.HANDBOOK_DL2ANM_WIDEBAND_RECEIVE -> R.string.handbook_dl2anm_wideband_receive_title
            Page.HANDBOOK_BROADCAST_PASSIVE_WHIP -> R.string.handbook_broadcast_passive_whip_title
            Page.HANDBOOK_BROADCAST_LONG_WIRE_TRANSFORMER -> R.string.handbook_broadcast_long_wire_transformer_title
            Page.HANDBOOK_BROADCAST_T_RECEIVE_WIRE -> R.string.handbook_broadcast_t_receive_wire_title
            Page.HANDBOOK_CB_MINI_PHASED_BEAM_27 -> R.string.handbook_cb_mini_phased_beam_27_title
            Page.HANDBOOK_HANDHELD_CB_WHIP_27 -> R.string.handbook_handheld_cb_whip_27_title
            Page.HANDBOOK_MOBILE_CB_LOADED_WHIP_27 -> R.string.handbook_mobile_cb_loaded_whip_27_title
            Page.HANDBOOK_CB_BASE_FIVE_EIGHTHS_27 -> R.string.handbook_cb_base_five_eighths_27_title
            Page.HANDBOOK_W1HBQ_CURTAIN_QUAD -> R.string.handbook_w1hbq_curtain_quad_title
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
            Page.HANDBOOK_SIZING -> if (settings.section == Section.TRIMMING) R.string.trimming else R.string.sizes
            Page.REFERENCES -> R.string.references_title
            Page.LICENSES -> R.string.licenses_title
            Page.MATCHING -> R.string.matching_title
            Page.L_NETWORK -> R.string.l_network_title
            Page.SMITH_CHART -> R.string.smith_title
            Page.CABLE -> R.string.cable_screen_title
            Page.FEEDLINE -> R.string.feedline_title
            Page.INVERTED_V -> R.string.inverted_v_title
            Page.GROUND_PLANE -> R.string.ground_plane_title
            Page.WHIP_NEC -> R.string.vnec_whip_title
            Page.GP_NEC -> R.string.vnec_gp_title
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
        val showBack = page != Page.CALCULATOR || returnToGuide != null || recordRestore?.page == page
        val barButtons = listOf(showBack, toolGuide != null, !transferring).count { it }
        val titleWidth = screenWidth - (if (showBack) 16.dp else 24.dp) - 48.dp * barButtons
        val titleLayout = rememberTextMeasurer().measure(
            AnnotatedString(titleText), style = titleStyle,
            constraints = Constraints(maxWidth = with(density) { titleWidth.roundToPx().coerceAtLeast(1) }),
        )
        val separateTitle = density.fontScale > 1.3f && titleLayout.lineCount > 1
        val barHeight = if (separateTitle) 52.dp else maxOf(
            64.dp * density.fontScale, with(density) { titleLayout.size.height.toDp() } + 8.dp,
        )
        Scaffold(
            modifier = Modifier.fillMaxSize().imePadding(),
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = { Column(Modifier.background(MaterialTheme.colorScheme.surface)) {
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
                // Keep the bar and its content on the same theme frame during a manual switch.
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        scrolledContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                    ),
                    title = { if (!separateTitle) screenTitle() },
                    expandedHeight = barHeight,
                    navigationIcon = {
                        if (showBack) IconButton(onClick = ::goBack,
                            modifier = Modifier.testTag("back")) { Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back)) }
                    },
                    actions = {
                        if (toolGuide != null) {
                            IconButton(
                                onClick = {
                                    leaveInput()
                                    val anchor = when (page) {
                                        Page.WHIP_NEC -> "whip-opennec"
                                        Page.GP_NEC -> "gp-opennec"
                                        else -> toolGuide.anchor
                                    }
                                    openMenuPage(Page.USER_GUIDE)
                                    toolGuideEntries = toolGuideEntries + ToolGuideEntry(menuParents.size, toolGuide, anchor)
                                },
                                modifier = Modifier.testTag("open-tool-guide"),
                            ) {
                                Icon(
                                    painterResource(R.drawable.ic_user_guide),
                                    contentDescription = stringResource(R.string.user_guide),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (!transferring) Box {
                            IconButton(onClick = {
                                leaveInput()
                                snackbar.currentSnackbarData?.dismiss()
                                menu = true
                            }, modifier = Modifier.testTag("menu")) {
                                val badge = noticeAction?.takeIf { it.notice?.badge == true }
                                val label = stringResource(R.string.menu)
                                Box {
                                    Icon(painterResource(R.drawable.ic_menu), badge?.let { "$label, ${it.title}" } ?: label)
                                    if (badge != null) {
                                        Box(Modifier.align(Alignment.TopEnd).size(8.dp)
                                            .background(MaterialTheme.colorScheme.primary, androidx.compose.foundation.shape.CircleShape)
                                            .testTag("update-dot"))
                                    }
                                }
                            }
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
            } },
            bottomBar = {
                if (page == Page.CALCULATOR || page == Page.WHIP_NEC || page == Page.GP_NEC || page == Page.MATCHING || page == Page.L_NETWORK || page == Page.SMITH_CHART || page == Page.CABLE || page == Page.FEEDLINE || page == Page.INVERTED_V || page == Page.GROUND_PLANE || page == Page.FULL_WAVE_LOOP || page == Page.J_POLE || page == Page.SLIM_JIM || page == Page.MOXON || page == Page.HB9CV || page == Page.YAGI_CALCULATOR || page == Page.JOURNAL || page == Page.ANTENNA_PARAMETER_TOOLS || page == Page.ANTENNA_CONSTRUCTION || page == Page.CONSTRUCTION_YAGI || page == Page.CONSTRUCTION_COAX_DIPOLE || page == Page.CONSTRUCTION_HEXBEAM || page == Page.ADDITIONAL_TOOLS || page == Page.LENGTH_TABLE || page == Page.RC_CHAIN || page == Page.MOBILE_ANTENNA_PLACEMENT || page == Page.UNIT_CONVERTER || page == Page.MEASUREMENTS || page == Page.SWR_BANDWIDTH || page == Page.CANTENNA || page == Page.HALO_CB || page == Page.TRAP_DIPOLE || page == Page.YAGI_SCALING || page == Page.YAGI_SEGMENTATION) {
                    CalculatorBottomNavigation(settings.section) { section ->
                            verticalCheck?.cancel()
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
                    handbookRelatedOrigin = null
                    if (antenna.catalogVariants.size > 1) {
                        screenStates.removeState("handbook-${antenna.id}")
                    }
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
                        HandbookAntenna.HEXBEAM -> Page.HANDBOOK_HEXBEAM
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
                        HandbookAntenna.HB9CV_FOUR_BAY -> Page.HANDBOOK_HB9CV_FOUR_BAY
                        HandbookAntenna.HB9CV_FOUR_BAY_VERTICAL -> Page.HANDBOOK_HB9CV_FOUR_BAY_VERTICAL
                        HandbookAntenna.DL2RSX_TWO_BAY -> Page.HANDBOOK_DL2RSX_TWO_BAY
                        HandbookAntenna.DL2RSX_SIDE_BY_SIDE -> Page.HANDBOOK_DL2RSX_SIDE_BY_SIDE
                        HandbookAntenna.DL2RSX_FOUR_BAY -> Page.HANDBOOK_DL2RSX_FOUR_BAY
                        HandbookAntenna.DL2RSX_MATRIX -> Page.HANDBOOK_DL2RSX_MATRIX
                        HandbookAntenna.DL2RSX_SIX -> Page.HANDBOOK_DL2RSX_SIX
                        HandbookAntenna.OH2EW_6X6 -> Page.HANDBOOK_OH2EW_6X6
                        HandbookAntenna.SHORT_YAGI_4X4 -> Page.HANDBOOK_SHORT_YAGI_4X4
                        HandbookAntenna.DL7KM_2M -> Page.HANDBOOK_DL7KM_2M
                        HandbookAntenna.DL7KM_70CM -> Page.HANDBOOK_DL7KM_70CM
                        HandbookAntenna.COAXIAL_J_POLE -> Page.HANDBOOK_COAXIAL_J_POLE
                        HandbookAntenna.WB0QH_COLLINEAR -> Page.HANDBOOK_WB0QH_COLLINEAR
                        HandbookAntenna.RINGO_RANGER -> Page.HANDBOOK_RINGO_RANGER
                        HandbookAntenna.ISOPOLE -> Page.HANDBOOK_ISOPOLE
                        HandbookAntenna.HALO_145 -> Page.HANDBOOK_HALO_145
                        HandbookAntenna.ANGULAR_FOLDED_DIPOLE -> Page.HANDBOOK_ANGULAR_FOLDED_DIPOLE
                        HandbookAntenna.G3JVQ_TWISTER -> Page.HANDBOOK_G3JVQ_TWISTER
                        HandbookAntenna.SEVEN_ELEMENT_CROSS_YAGI -> Page.HANDBOOK_SEVEN_ELEMENT_CROSS_YAGI
                        HandbookAntenna.STAGGERED_CROSS_YAGI -> Page.HANDBOOK_STAGGERED_CROSS_YAGI
                        HandbookAntenna.TRANSVERSE_CROSS_YAGI -> Page.HANDBOOK_TRANSVERSE_CROSS_YAGI
                        HandbookAntenna.V_MEANDER_LPA -> Page.HANDBOOK_V_MEANDER_LPA
                        HandbookAntenna.TRIANGULAR_V_LPA -> Page.HANDBOOK_TRIANGULAR_V_LPA
                        HandbookAntenna.SHORT_NORMAL_HELIX -> Page.HANDBOOK_SHORT_NORMAL_HELIX
                        HandbookAntenna.DOUBLE_NORMAL_HELIX -> Page.HANDBOOK_DOUBLE_NORMAL_HELIX
                        HandbookAntenna.HELIKON -> Page.HANDBOOK_HELIKON
                        HandbookAntenna.STACKED_V_UHF -> Page.HANDBOOK_STACKED_V_UHF
                        HandbookAntenna.UHF_RHOMBIC -> Page.HANDBOOK_UHF_RHOMBIC
                        HandbookAntenna.STACKED_DOUBLE_QUAD -> Page.HANDBOOK_STACKED_DOUBLE_QUAD
                        HandbookAntenna.FOUR_DOUBLE_QUAD_ARRAY -> Page.HANDBOOK_FOUR_DOUBLE_QUAD_ARRAY
                        HandbookAntenna.DOUBLE_DIAMOND_RADIATOR -> Page.HANDBOOK_DOUBLE_DIAMOND_RADIATOR
                        HandbookAntenna.DL7KM_HYBRID_DOUBLE_QUAD -> Page.HANDBOOK_DL7KM_HYBRID_DOUBLE_QUAD
                        HandbookAntenna.DL7KM_HYBRID_PAIR -> Page.HANDBOOK_DL7KM_HYBRID_PAIR
                        HandbookAntenna.DL7KM_HYBRID_FOUR -> Page.HANDBOOK_DL7KM_HYBRID_FOUR
                        HandbookAntenna.DL7KM_HYBRID_435 -> Page.HANDBOOK_DL7KM_HYBRID_435
                        HandbookAntenna.DL6DW_QUADRUPLE_QUAD -> Page.HANDBOOK_DL6DW_QUADRUPLE_QUAD
                        HandbookAntenna.VHF_MULTI_ELEMENT_QUAD -> Page.HANDBOOK_VHF_MULTI_ELEMENT_QUAD
                        HandbookAntenna.MOBILE_DISTRIBUTED_HELIX_15M -> Page.HANDBOOK_MOBILE_DISTRIBUTED_HELIX_15M
                        HandbookAntenna.MOBILE_DISTRIBUTED_HELIX_80M -> Page.HANDBOOK_MOBILE_DISTRIBUTED_HELIX_80M
                        HandbookAntenna.MOBILE_END_FED_HALF_WAVE_145 -> Page.HANDBOOK_MOBILE_END_FED_HALF_WAVE_145
                        HandbookAntenna.DIRECTION_FINDING_LOOP_80M -> Page.HANDBOOK_DIRECTION_FINDING_LOOP_80M
                        HandbookAntenna.FERRITE_DIRECTION_FINDER_80M -> Page.HANDBOOK_FERRITE_DIRECTION_FINDER_80M
                        HandbookAntenna.DJ0TR_HB9CV_DIRECTION_FINDER -> Page.HANDBOOK_DJ0TR_HB9CV_DIRECTION_FINDER
                        HandbookAntenna.G4NNA_MINIATURE_DIRECTION_FINDER -> Page.HANDBOOK_G4NNA_MINIATURE_DIRECTION_FINDER
                        HandbookAntenna.PRIME_FOCUS_SATELLITE_DISH -> Page.HANDBOOK_PRIME_FOCUS_SATELLITE_DISH
                        HandbookAntenna.OFFSET_SATELLITE_DISH -> Page.HANDBOOK_OFFSET_SATELLITE_DISH
                        HandbookAntenna.CASSEGRAIN_SATELLITE_DISH -> Page.HANDBOOK_CASSEGRAIN_SATELLITE_DISH
                        HandbookAntenna.OFFSET_CASSEGRAIN_VLBA -> Page.HANDBOOK_OFFSET_CASSEGRAIN_VLBA
                        HandbookAntenna.OFFSET_GREGORIAN_GREEN_BANK -> Page.HANDBOOK_OFFSET_GREGORIAN_GREEN_BANK
                        HandbookAntenna.FLAT_SATELLITE_PANEL -> Page.HANDBOOK_FLAT_SATELLITE_PANEL
                        HandbookAntenna.BROADCAST_MAST_RADIATOR -> Page.HANDBOOK_BROADCAST_MAST_RADIATOR
                        HandbookAntenna.FRANKLIN_BROADCAST_MAST -> Page.HANDBOOK_FRANKLIN_BROADCAST_MAST
                        HandbookAntenna.HF_WIRE_SIX_SHOOTER -> Page.HANDBOOK_HF_WIRE_SIX_SHOOTER
                        HandbookAntenna.HF_WIRE_STACKED_BENT_DIPOLE -> Page.HANDBOOK_HF_WIRE_STACKED_BENT_DIPOLE
                        HandbookAntenna.HF_WIRE_BIDIRECTIONAL_BISQUARE -> Page.HANDBOOK_HF_WIRE_BIDIRECTIONAL_BISQUARE
                        HandbookAntenna.HF_WIRE_LAZY_H -> Page.HANDBOOK_HF_WIRE_LAZY_H
                        HandbookAntenna.HF_WIRE_FRANKLIN -> Page.HANDBOOK_HF_WIRE_FRANKLIN
                        HandbookAntenna.HF_TWO_ELEMENT_WIRE_COLLINEAR -> Page.HANDBOOK_HF_TWO_ELEMENT_WIRE_COLLINEAR
                        HandbookAntenna.HF_FULL_WAVE_DIPOLE -> Page.HANDBOOK_HF_FULL_WAVE_DIPOLE
                        HandbookAntenna.VHF_M2_HO_LOOP_STACK -> Page.HANDBOOK_VHF_M2_HO_LOOP_STACK
                        HandbookAntenna.SATCOM_AMATEUR_ELK_2M440L5 -> Page.HANDBOOK_SATCOM_AMATEUR_ELK_2M440L5
                        HandbookAntenna.SATCOM_AMATEUR_ARROW_II_146437 -> Page.HANDBOOK_SATCOM_AMATEUR_ARROW_II_146437
                        HandbookAntenna.SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM -> Page.HANDBOOK_SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM
                        HandbookAntenna.SATCOM_AMATEUR_M2_EB432 -> Page.HANDBOOK_SATCOM_AMATEUR_M2_EB432
                        HandbookAntenna.SATCOM_AMATEUR_M2_436CP16 -> Page.HANDBOOK_SATCOM_AMATEUR_M2_436CP16
                        HandbookAntenna.SATCOM_LBAND_CHELTON_AMH082 -> Page.HANDBOOK_SATCOM_LBAND_CHELTON_AMH082
                        HandbookAntenna.SATCOM_LBAND_CHELTON_FPA1258 -> Page.HANDBOOK_SATCOM_LBAND_CHELTON_FPA1258
                        HandbookAntenna.SATCOM_LBAND_CHELTON_FPA1265 -> Page.HANDBOOK_SATCOM_LBAND_CHELTON_FPA1265
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_LPA1405 -> Page.HANDBOOK_SATCOM_THURAYA_COBHAM_LPA1405
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1404 -> Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1404
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1977 -> Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1977
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_FPA2019 -> Page.HANDBOOK_SATCOM_THURAYA_COBHAM_FPA2019
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1486 -> Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1486
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1577 -> Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1577
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_FPA1563 -> Page.HANDBOOK_SATCOM_THURAYA_COBHAM_FPA1563
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_LPA1459 -> Page.HANDBOOK_SATCOM_THURAYA_COBHAM_LPA1459
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1548 -> Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1548
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_EA1535 -> Page.HANDBOOK_SATCOM_THURAYA_COBHAM_EA1535
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_EA1426 -> Page.HANDBOOK_SATCOM_THURAYA_COBHAM_EA1426
                        HandbookAntenna.SATCOM_THURAYA_MARINESTAR_MNB01 -> Page.HANDBOOK_SATCOM_THURAYA_MARINESTAR_MNB01
                        HandbookAntenna.SATCOM_THURAYA_SPACECOM_IP221 -> Page.HANDBOOK_SATCOM_THURAYA_SPACECOM_IP221
                        HandbookAntenna.SATCOM_THURAYA_SCAN_62100 -> Page.HANDBOOK_SATCOM_THURAYA_SCAN_62100
                        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST703 -> Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST703
                        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST714B -> Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST714B
                        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST205 -> Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST205
                        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST202 -> Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST202
                        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST702 -> Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST702
                        HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD720 -> Page.HANDBOOK_SATCOM_INMARSAT_BEAM_ISD720
                        HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD710 -> Page.HANDBOOK_SATCOM_INMARSAT_BEAM_ISD710
                        HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD700 -> Page.HANDBOOK_SATCOM_INMARSAT_BEAM_ISD700
                        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST740 -> Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST740
                        HandbookAntenna.SATCOM_IRIDIUM_AEROANTENNA_AT162173 -> Page.HANDBOOK_SATCOM_IRIDIUM_AEROANTENNA_AT162173
                        HandbookAntenna.SATCOM_GPS_AEROANTENNA_AT1621262 -> Page.HANDBOOK_SATCOM_GPS_AEROANTENNA_AT1621262
                        HandbookAntenna.AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123 -> Page.HANDBOOK_AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123
                        HandbookAntenna.AIRCRAFT_INMARSAT_AEROANTENNA_AT159513 -> Page.HANDBOOK_AIRCRAFT_INMARSAT_AEROANTENNA_AT159513
                        HandbookAntenna.AIRCRAFT_SATCOM_SENSOR_S658282101 -> Page.HANDBOOK_AIRCRAFT_SATCOM_SENSOR_S658282101
                        HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT1800 -> Page.HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT1800
                        HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT700 -> Page.HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT700
                        HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT3800 -> Page.HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT3800
                        HandbookAntenna.AIRCRAFT_ADSB_RAMI_AV74 -> Page.HANDBOOK_AIRCRAFT_ADSB_RAMI_AV74
                        HandbookAntenna.AIRCRAFT_STORMSCOPE_NY163 -> Page.HANDBOOK_AIRCRAFT_STORMSCOPE_NY163
                        HandbookAntenna.AIRCRAFT_GPS_GARMIN_GA35 -> Page.HANDBOOK_AIRCRAFT_GPS_GARMIN_GA35
                        HandbookAntenna.AIRCRAFT_IRIDIUM_COMANT_CI490 -> Page.HANDBOOK_AIRCRAFT_IRIDIUM_COMANT_CI490
                        HandbookAntenna.AIRCRAFT_ELT_ARTEX_110773 -> Page.HANDBOOK_AIRCRAFT_ELT_ARTEX_110773
                        HandbookAntenna.AIRCRAFT_TCAS_ANT67A -> Page.HANDBOOK_AIRCRAFT_TCAS_ANT67A
                        HandbookAntenna.AIRCRAFT_WEATHER_RADAR_GWX75 -> Page.HANDBOOK_AIRCRAFT_WEATHER_RADAR_GWX75
                        HandbookAntenna.AIRCRAFT_RADIO_ALTIMETER_ANTENNAS -> Page.HANDBOOK_AIRCRAFT_RADIO_ALTIMETER_ANTENNAS
                        HandbookAntenna.AIRCRAFT_HF_FIN_A330 -> Page.HANDBOOK_AIRCRAFT_HF_FIN_A330
                        HandbookAntenna.AIRCRAFT_HF_TAILCONE_DC9 -> Page.HANDBOOK_AIRCRAFT_HF_TAILCONE_DC9
                        HandbookAntenna.AIRCRAFT_HF_PROBE_747 -> Page.HANDBOOK_AIRCRAFT_HF_PROBE_747
                        HandbookAntenna.AIRCRAFT_LORAN_A_TRAILING_WIRE -> Page.HANDBOOK_AIRCRAFT_LORAN_A_TRAILING_WIRE
                        HandbookAntenna.AIRCRAFT_OMEGA_WING_LOOPS -> Page.HANDBOOK_AIRCRAFT_OMEGA_WING_LOOPS
                        HandbookAntenna.AIRCRAFT_LORAN_A_TAIL_CAP -> Page.HANDBOOK_AIRCRAFT_LORAN_A_TAIL_CAP
                        HandbookAntenna.AIRCRAFT_OMEGA_VLF_WHIP -> Page.HANDBOOK_AIRCRAFT_OMEGA_VLF_WHIP
                        HandbookAntenna.AIRCRAFT_VHF_COM_SLOT -> Page.HANDBOOK_AIRCRAFT_VHF_COM_SLOT
                        HandbookAntenna.AIRCRAFT_ADF_CROSSED_LOOP -> Page.HANDBOOK_AIRCRAFT_ADF_CROSSED_LOOP
                        HandbookAntenna.AIRCRAFT_HF_WIRE -> Page.HANDBOOK_AIRCRAFT_HF_WIRE
                        HandbookAntenna.AIRCRAFT_COMBINED_COM_VOR -> Page.HANDBOOK_AIRCRAFT_COMBINED_COM_VOR
                        HandbookAntenna.AIRCRAFT_SSR_ANNULAR_SLOT -> Page.HANDBOOK_AIRCRAFT_SSR_ANNULAR_SLOT
                        HandbookAntenna.AIRCRAFT_SSR_TRANSPONDER_ROD -> Page.HANDBOOK_AIRCRAFT_SSR_TRANSPONDER_ROD
                        HandbookAntenna.AIRCRAFT_DME_BLADE -> Page.HANDBOOK_AIRCRAFT_DME_BLADE
                        HandbookAntenna.AIRCRAFT_ILS_GLIDE_SLOPE -> Page.HANDBOOK_AIRCRAFT_ILS_GLIDE_SLOPE
                        HandbookAntenna.AIRCRAFT_ILS_MARKER -> Page.HANDBOOK_AIRCRAFT_ILS_MARKER
                        HandbookAntenna.AIRCRAFT_VOR_LOC -> Page.HANDBOOK_AIRCRAFT_VOR_LOC
                        HandbookAntenna.AIRCRAFT_VHF_COM_BLADE -> Page.HANDBOOK_AIRCRAFT_VHF_COM_BLADE
                        HandbookAntenna.GPS_L1_QUADRIFILAR -> Page.HANDBOOK_GPS_L1_QUADRIFILAR
                        HandbookAntenna.DOPPLER_DF_ARRAY -> Page.HANDBOOK_DOPPLER_DF_ARRAY
                        HandbookAntenna.ADCOCK_H_DIRECTION_FINDER -> Page.HANDBOOK_ADCOCK_H_DIRECTION_FINDER
                        HandbookAntenna.MARINE_CROSSED_LOOP_DF -> Page.HANDBOOK_MARINE_CROSSED_LOOP_DF
                        HandbookAntenna.MARINE_HF_WHIP -> Page.HANDBOOK_MARINE_HF_WHIP
                        HandbookAntenna.MOBILE_UHF_COLLINEAR -> Page.HANDBOOK_MOBILE_UHF_COLLINEAR
                        HandbookAntenna.PASSIVE_MICROWAVE_REFLECTOR -> Page.HANDBOOK_PASSIVE_MICROWAVE_REFLECTOR
                        HandbookAntenna.HORN_REFLECTOR_RELAY -> Page.HANDBOOK_HORN_REFLECTOR_RELAY
                        HandbookAntenna.UHF_FOUR_FACE_BROADCAST_ARRAY -> Page.HANDBOOK_UHF_FOUR_FACE_BROADCAST_ARRAY
                        HandbookAntenna.VHF_UHF_EIGHT_DIPOLE_PANEL -> Page.HANDBOOK_VHF_UHF_EIGHT_DIPOLE_PANEL
                        HandbookAntenna.VHF_FOUR_DIPOLE_PANEL -> Page.HANDBOOK_VHF_FOUR_DIPOLE_PANEL
                        HandbookAntenna.HF_CURTAIN_HRS -> Page.HANDBOOK_HF_CURTAIN_HRS
                        HandbookAntenna.HF_QUADRANT -> Page.HANDBOOK_HF_QUADRANT
                        HandbookAntenna.HF_FAN_DIPOLE -> Page.HANDBOOK_HF_FAN_DIPOLE
                        HandbookAntenna.HF_MATCHED_THREE_BAND_DIPOLE -> Page.HANDBOOK_HF_MATCHED_THREE_BAND_DIPOLE
                        HandbookAntenna.HF_MATCHED_FOUR_BAND_DIPOLE -> Page.HANDBOOK_HF_MATCHED_FOUR_BAND_DIPOLE
                        HandbookAntenna.HF_HB9KL_NESTED_DIPOLE -> Page.HANDBOOK_HF_HB9KL_NESTED_DIPOLE
                        HandbookAntenna.HF_OVC26_NESTED_DIPOLE -> Page.HANDBOOK_HF_OVC26_NESTED_DIPOLE
                        HandbookAntenna.HF_MOR_GAIN_DIPOLE -> Page.HANDBOOK_HF_MOR_GAIN_DIPOLE
                        HandbookAntenna.HF_WIRE_PYRAMID -> Page.HANDBOOK_HF_WIRE_PYRAMID
                        HandbookAntenna.HF_CLOSED_BROADBAND_DIPOLE -> Page.HANDBOOK_HF_CLOSED_BROADBAND_DIPOLE
                        HandbookAntenna.LANDSTORFER_TRIBROKEN_DIPOLE -> Page.HANDBOOK_LANDSTORFER_TRIBROKEN_DIPOLE
                        HandbookAntenna.BENSCH_EXTENDED_DIPOLES -> Page.HANDBOOK_BENSCH_EXTENDED_DIPOLES
                        HandbookAntenna.TEN_METER_FIBERGLASS_BEAM -> Page.HANDBOOK_TEN_METER_FIBERGLASS_BEAM
                        HandbookAntenna.G3YDX_MINI_QUAD -> Page.HANDBOOK_G3YDX_MINI_QUAD
                        HandbookAntenna.G4ZU_TRIBAND_BEAM -> Page.HANDBOOK_G4ZU_TRIBAND_BEAM
                        HandbookAntenna.VK2AOU_TRIBAND_BEAM -> Page.HANDBOOK_VK2AOU_TRIBAND_BEAM
                        HandbookAntenna.DL1FK_TRIBAND_BEAM -> Page.HANDBOOK_DL1FK_TRIBAND_BEAM
                        HandbookAntenna.W3DZZ_TRIBAND_BEAM -> Page.HANDBOOK_W3DZZ_TRIBAND_BEAM
                        HandbookAntenna.DJ5XA_23CM_YAGI -> Page.HANDBOOK_DJ5XA_23CM_YAGI
                        HandbookAntenna.DK2LR_23CM_ARRAY -> Page.HANDBOOK_DK2LR_23CM_ARRAY
                        HandbookAntenna.DL3WR_23CM_LOOP_YAGI -> Page.HANDBOOK_DL3WR_23CM_LOOP_YAGI
                        HandbookAntenna.DJ1SL_23CM_HELIX -> Page.HANDBOOK_DJ1SL_23CM_HELIX
                        HandbookAntenna.SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN -> Page.HANDBOOK_SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN
                        HandbookAntenna.W8YIN_HELICAL_MINI_BEAM -> Page.HANDBOOK_W8YIN_HELICAL_MINI_BEAM
                        HandbookAntenna.VK2AOU_LOADED_MINI_BEAM -> Page.HANDBOOK_VK2AOU_LOADED_MINI_BEAM
                        HandbookAntenna.G3LDO_DOUBLE_D -> Page.HANDBOOK_G3LDO_DOUBLE_D
                        HandbookAntenna.W9PNE_X_BEAM -> Page.HANDBOOK_W9PNE_X_BEAM
                        HandbookAntenna.TERMINATED_LONG_WIRE -> Page.HANDBOOK_TERMINATED_LONG_WIRE
                        HandbookAntenna.K4EF_SIX_BAND_WIRE -> Page.HANDBOOK_K4EF_SIX_BAND_WIRE
                        HandbookAntenna.DL7AB_MULTIBAND_WIRE -> Page.HANDBOOK_DL7AB_MULTIBAND_WIRE
                        HandbookAntenna.HORIZONTAL_VEE_BEAM -> Page.HANDBOOK_HORIZONTAL_VEE_BEAM
                        HandbookAntenna.TWO_TOWER_MEDIUM_WAVE_ARRAY -> Page.HANDBOOK_TWO_TOWER_MEDIUM_WAVE_ARRAY
                        HandbookAntenna.GREGORIAN_SATELLITE_DISH -> Page.HANDBOOK_GREGORIAN_SATELLITE_DISH
                        HandbookAntenna.TV_UHF_TWENTY_FOUR_ELEMENT -> Page.HANDBOOK_TV_UHF_TWENTY_FOUR_ELEMENT
                        HandbookAntenna.TV_UHF_SIXTEEN_ELEMENT -> Page.HANDBOOK_TV_UHF_SIXTEEN_ELEMENT
                        HandbookAntenna.TV_UHF_EIGHT_ELEMENT -> Page.HANDBOOK_TV_UHF_EIGHT_ELEMENT
                        HandbookAntenna.TV_VHF_TWO_BY_TWO_YAGI_ARRAY -> Page.HANDBOOK_TV_VHF_TWO_BY_TWO_YAGI_ARRAY
                        HandbookAntenna.TV_VHF_FOUR_TIER_YAGI -> Page.HANDBOOK_TV_VHF_FOUR_TIER_YAGI
                        HandbookAntenna.TV_VHF_TWO_TIER_YAGI -> Page.HANDBOOK_TV_VHF_TWO_TIER_YAGI
                        HandbookAntenna.TV_VHF_TWELVE_ELEMENT_ARRAY -> Page.HANDBOOK_TV_VHF_TWELVE_ELEMENT_ARRAY
                        HandbookAntenna.TV_VHF_TWENTY_ELEMENT -> Page.HANDBOOK_TV_VHF_TWENTY_ELEMENT
                        HandbookAntenna.TV_VHF_THIRTEEN_ELEMENT -> Page.HANDBOOK_TV_VHF_THIRTEEN_ELEMENT
                        HandbookAntenna.TV_VHF_NINE_ELEMENT -> Page.HANDBOOK_TV_VHF_NINE_ELEMENT
                        HandbookAntenna.TV_VHF_EIGHT_ELEMENT -> Page.HANDBOOK_TV_VHF_EIGHT_ELEMENT
                        HandbookAntenna.TV_VHF_SIX_ELEMENT -> Page.HANDBOOK_TV_VHF_SIX_ELEMENT
                        HandbookAntenna.TV_VHF_FOUR_ELEMENT -> Page.HANDBOOK_TV_VHF_FOUR_ELEMENT
                        HandbookAntenna.TV_VHF_THREE_ELEMENT -> Page.HANDBOOK_TV_VHF_THREE_ELEMENT
                        HandbookAntenna.TV_VHF_TWO_ELEMENT -> Page.HANDBOOK_TV_VHF_TWO_ELEMENT
                        HandbookAntenna.CAR_BROADCAST_TELESCOPIC_WHIP -> Page.HANDBOOK_CAR_BROADCAST_TELESCOPIC_WHIP
                        HandbookAntenna.DL2ANM_WIDEBAND_RECEIVE -> Page.HANDBOOK_DL2ANM_WIDEBAND_RECEIVE
                        HandbookAntenna.BROADCAST_PASSIVE_WHIP -> Page.HANDBOOK_BROADCAST_PASSIVE_WHIP
                        HandbookAntenna.BROADCAST_LONG_WIRE_TRANSFORMER -> Page.HANDBOOK_BROADCAST_LONG_WIRE_TRANSFORMER
                        HandbookAntenna.BROADCAST_T_RECEIVE_WIRE -> Page.HANDBOOK_BROADCAST_T_RECEIVE_WIRE
                        HandbookAntenna.CB_MINI_PHASED_BEAM_27 -> Page.HANDBOOK_CB_MINI_PHASED_BEAM_27
                        HandbookAntenna.HANDHELD_CB_WHIP_27 -> Page.HANDBOOK_HANDHELD_CB_WHIP_27
                        HandbookAntenna.MOBILE_CB_LOADED_WHIP_27 -> Page.HANDBOOK_MOBILE_CB_LOADED_WHIP_27
                        HandbookAntenna.CB_BASE_FIVE_EIGHTHS_27 -> Page.HANDBOOK_CB_BASE_FIVE_EIGHTHS_27
                        HandbookAntenna.W1HBQ_CURTAIN_QUAD -> Page.HANDBOOK_W1HBQ_CURTAIN_QUAD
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
                val hexbeam = HexbeamNavigation(
                    hexbeamBand, hexbeamPvc, { hexbeamBand = it }, { hexbeamPvc = it }, ::openHexbeam,
                )
                CompositionLocalProvider(
                    LocalHandbookBookmarkControls provides bookmarkControls,
                    LocalHexbeam provides hexbeam,
                ) {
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
                        fun openHb9cv(published: Boolean) {
                            leaveInput()
                            if (published) screenStates.removeState("hb9cv-published")
                            guideVisits = guideVisits + GuideVisit(
                                Page.HB9CV, menuParents.size, null, Page.HANDBOOK_HB9CV,
                                openHb9cvPublished = published,
                            )
                            page = Page.HB9CV
                        }
                        HandbookCardScreen(
                            HandbookAntenna.HB9CV,
                            onOpenCalculator = { openHb9cv(false) },
                            onOpenHb9cvPublished = { openHb9cv(true) },
                        )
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
                    Page.HANDBOOK_HEXBEAM -> screenStates.SaveableStateProvider("handbook-hexbeam") {
                        HandbookCardScreen(HandbookAntenna.HEXBEAM)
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
                    Page.HANDBOOK_HB9CV_FOUR_BAY -> screenStates.SaveableStateProvider("handbook-hb9cv-four-bay") {
                        HandbookCardScreen(HandbookAntenna.HB9CV_FOUR_BAY)
                    }
                    Page.HANDBOOK_HB9CV_FOUR_BAY_VERTICAL -> screenStates.SaveableStateProvider("handbook-hb9cv-four-bay-vertical") {
                        HandbookCardScreen(HandbookAntenna.HB9CV_FOUR_BAY_VERTICAL)
                    }
                    Page.HANDBOOK_DL2RSX_TWO_BAY -> screenStates.SaveableStateProvider("handbook-dl2rsx-two-bay") {
                        HandbookCardScreen(HandbookAntenna.DL2RSX_TWO_BAY)
                    }
                    Page.HANDBOOK_DL2RSX_SIDE_BY_SIDE -> screenStates.SaveableStateProvider("handbook-dl2rsx-side-by-side") {
                        HandbookCardScreen(HandbookAntenna.DL2RSX_SIDE_BY_SIDE)
                    }
                    Page.HANDBOOK_DL2RSX_FOUR_BAY -> screenStates.SaveableStateProvider("handbook-dl2rsx-four-bay") {
                        HandbookCardScreen(HandbookAntenna.DL2RSX_FOUR_BAY)
                    }
                    Page.HANDBOOK_DL2RSX_MATRIX -> screenStates.SaveableStateProvider("handbook-dl2rsx-matrix") {
                        HandbookCardScreen(HandbookAntenna.DL2RSX_MATRIX)
                    }
                    Page.HANDBOOK_DL2RSX_SIX -> screenStates.SaveableStateProvider("handbook-dl2rsx-six") {
                        HandbookCardScreen(HandbookAntenna.DL2RSX_SIX)
                    }
                    Page.HANDBOOK_OH2EW_6X6 -> screenStates.SaveableStateProvider("handbook-oh2ew-6x6") {
                        HandbookCardScreen(HandbookAntenna.OH2EW_6X6)
                    }
                    Page.HANDBOOK_SHORT_YAGI_4X4 -> screenStates.SaveableStateProvider("handbook-short-yagi-4x4") {
                        HandbookCardScreen(HandbookAntenna.SHORT_YAGI_4X4)
                    }
                    Page.HANDBOOK_DL7KM_2M -> screenStates.SaveableStateProvider("handbook-dl7km-2m") {
                        HandbookCardScreen(HandbookAntenna.DL7KM_2M)
                    }
                    Page.HANDBOOK_DL7KM_70CM -> screenStates.SaveableStateProvider("handbook-dl7km-70cm") {
                        HandbookCardScreen(HandbookAntenna.DL7KM_70CM)
                    }
                    Page.HANDBOOK_COAXIAL_J_POLE -> screenStates.SaveableStateProvider("handbook-coaxial-j-pole") {
                        HandbookCardScreen(HandbookAntenna.COAXIAL_J_POLE)
                    }
                    Page.HANDBOOK_WB0QH_COLLINEAR -> screenStates.SaveableStateProvider("handbook-wb0qh-collinear") {
                        HandbookCardScreen(HandbookAntenna.WB0QH_COLLINEAR)
                    }
                    Page.HANDBOOK_RINGO_RANGER -> screenStates.SaveableStateProvider("handbook-ringo-ranger") {
                        HandbookCardScreen(HandbookAntenna.RINGO_RANGER)
                    }
                    Page.HANDBOOK_ISOPOLE -> screenStates.SaveableStateProvider("handbook-isopole") {
                        HandbookCardScreen(HandbookAntenna.ISOPOLE)
                    }
                    Page.HANDBOOK_HALO_145 -> screenStates.SaveableStateProvider("handbook-halo-145") {
                        HandbookCardScreen(HandbookAntenna.HALO_145)
                    }
                    Page.HANDBOOK_ANGULAR_FOLDED_DIPOLE -> screenStates.SaveableStateProvider("handbook-angular-folded-dipole") {
                        HandbookCardScreen(HandbookAntenna.ANGULAR_FOLDED_DIPOLE)
                    }
                    Page.HANDBOOK_G3JVQ_TWISTER -> screenStates.SaveableStateProvider("handbook-g3jvq-twister") {
                        HandbookCardScreen(HandbookAntenna.G3JVQ_TWISTER)
                    }
                    Page.HANDBOOK_SEVEN_ELEMENT_CROSS_YAGI -> screenStates.SaveableStateProvider("handbook-seven-element-cross-yagi") {
                        HandbookCardScreen(HandbookAntenna.SEVEN_ELEMENT_CROSS_YAGI)
                    }
                    Page.HANDBOOK_STAGGERED_CROSS_YAGI -> screenStates.SaveableStateProvider("handbook-staggered-cross-yagi") {
                        HandbookCardScreen(HandbookAntenna.STAGGERED_CROSS_YAGI)
                    }
                    Page.HANDBOOK_TRANSVERSE_CROSS_YAGI -> screenStates.SaveableStateProvider("handbook-transverse-cross-yagi") {
                        HandbookCardScreen(HandbookAntenna.TRANSVERSE_CROSS_YAGI)
                    }
                    Page.HANDBOOK_V_MEANDER_LPA -> screenStates.SaveableStateProvider("handbook-v-meander-lpa") {
                        HandbookCardScreen(HandbookAntenna.V_MEANDER_LPA)
                    }
                    Page.HANDBOOK_TRIANGULAR_V_LPA -> screenStates.SaveableStateProvider("handbook-triangular-v-lpa") {
                        HandbookCardScreen(HandbookAntenna.TRIANGULAR_V_LPA)
                    }
                    Page.HANDBOOK_SHORT_NORMAL_HELIX -> screenStates.SaveableStateProvider("handbook-short-normal-helix") {
                        HandbookCardScreen(HandbookAntenna.SHORT_NORMAL_HELIX)
                    }
                    Page.HANDBOOK_DOUBLE_NORMAL_HELIX -> screenStates.SaveableStateProvider("handbook-double-normal-helix") {
                        HandbookCardScreen(HandbookAntenna.DOUBLE_NORMAL_HELIX)
                    }
                    Page.HANDBOOK_HELIKON -> screenStates.SaveableStateProvider("handbook-helikon") {
                        HandbookCardScreen(HandbookAntenna.HELIKON)
                    }
                    Page.HANDBOOK_STACKED_V_UHF -> screenStates.SaveableStateProvider("handbook-stacked-v-uhf") {
                        HandbookCardScreen(HandbookAntenna.STACKED_V_UHF)
                    }
                    Page.HANDBOOK_UHF_RHOMBIC -> screenStates.SaveableStateProvider("handbook-uhf-rhombic") {
                        HandbookCardScreen(HandbookAntenna.UHF_RHOMBIC)
                    }
                    Page.HANDBOOK_STACKED_DOUBLE_QUAD -> screenStates.SaveableStateProvider("handbook-stacked-double-quad") {
                        HandbookCardScreen(HandbookAntenna.STACKED_DOUBLE_QUAD)
                    }
                    Page.HANDBOOK_FOUR_DOUBLE_QUAD_ARRAY -> screenStates.SaveableStateProvider("handbook-four-double-quad-array") {
                        HandbookCardScreen(HandbookAntenna.FOUR_DOUBLE_QUAD_ARRAY)
                    }
                    Page.HANDBOOK_DOUBLE_DIAMOND_RADIATOR -> screenStates.SaveableStateProvider("handbook-double-diamond-radiator") {
                        HandbookCardScreen(HandbookAntenna.DOUBLE_DIAMOND_RADIATOR)
                    }
                    Page.HANDBOOK_DL7KM_HYBRID_DOUBLE_QUAD -> screenStates.SaveableStateProvider("handbook-dl7km-hybrid-double-quad") {
                        HandbookCardScreen(HandbookAntenna.DL7KM_HYBRID_DOUBLE_QUAD)
                    }
                    Page.HANDBOOK_DL7KM_HYBRID_PAIR -> screenStates.SaveableStateProvider("handbook-dl7km-hybrid-pair") {
                        HandbookCardScreen(HandbookAntenna.DL7KM_HYBRID_PAIR)
                    }
                    Page.HANDBOOK_DL7KM_HYBRID_FOUR -> screenStates.SaveableStateProvider("handbook-dl7km-hybrid-four") {
                        HandbookCardScreen(HandbookAntenna.DL7KM_HYBRID_FOUR)
                    }
                    Page.HANDBOOK_DL7KM_HYBRID_435 -> screenStates.SaveableStateProvider("handbook-dl7km-hybrid-435") {
                        HandbookCardScreen(HandbookAntenna.DL7KM_HYBRID_435)
                    }
                    Page.HANDBOOK_DL6DW_QUADRUPLE_QUAD -> screenStates.SaveableStateProvider("handbook-dl6dw-quadruple-quad") {
                        HandbookCardScreen(HandbookAntenna.DL6DW_QUADRUPLE_QUAD)
                    }
                    Page.HANDBOOK_VHF_MULTI_ELEMENT_QUAD -> screenStates.SaveableStateProvider("handbook-vhf-multi-element-quad") {
                        HandbookCardScreen(HandbookAntenna.VHF_MULTI_ELEMENT_QUAD)
                    }
                    Page.HANDBOOK_MOBILE_DISTRIBUTED_HELIX_15M -> screenStates.SaveableStateProvider("handbook-mobile-distributed-helix-15m") {
                        HandbookCardScreen(HandbookAntenna.MOBILE_DISTRIBUTED_HELIX_15M)
                    }
                    Page.HANDBOOK_MOBILE_DISTRIBUTED_HELIX_80M -> screenStates.SaveableStateProvider("handbook-mobile-distributed-helix-80m") {
                        HandbookCardScreen(HandbookAntenna.MOBILE_DISTRIBUTED_HELIX_80M)
                    }
                    Page.HANDBOOK_MOBILE_END_FED_HALF_WAVE_145 -> screenStates.SaveableStateProvider("handbook-mobile-end-fed-half-wave-145") {
                        HandbookCardScreen(HandbookAntenna.MOBILE_END_FED_HALF_WAVE_145)
                    }
                    Page.HANDBOOK_DIRECTION_FINDING_LOOP_80M -> screenStates.SaveableStateProvider("handbook-80m-direction-finding-loop") {
                        HandbookCardScreen(HandbookAntenna.DIRECTION_FINDING_LOOP_80M)
                    }
                    Page.HANDBOOK_FERRITE_DIRECTION_FINDER_80M -> screenStates.SaveableStateProvider("handbook-80m-ferrite-direction-finder") {
                        HandbookCardScreen(HandbookAntenna.FERRITE_DIRECTION_FINDER_80M)
                    }
                    Page.HANDBOOK_DJ0TR_HB9CV_DIRECTION_FINDER -> screenStates.SaveableStateProvider("handbook-dj0tr-hb9cv-direction-finder") {
                        HandbookCardScreen(HandbookAntenna.DJ0TR_HB9CV_DIRECTION_FINDER)
                    }
                    Page.HANDBOOK_G4NNA_MINIATURE_DIRECTION_FINDER -> screenStates.SaveableStateProvider("handbook-g4nna-miniature-direction-finder") {
                        HandbookCardScreen(HandbookAntenna.G4NNA_MINIATURE_DIRECTION_FINDER)
                    }
                    Page.HANDBOOK_PRIME_FOCUS_SATELLITE_DISH -> screenStates.SaveableStateProvider("handbook-prime-focus-satellite-dish") {
                        HandbookCardScreen(HandbookAntenna.PRIME_FOCUS_SATELLITE_DISH)
                    }
                    Page.HANDBOOK_OFFSET_SATELLITE_DISH -> screenStates.SaveableStateProvider("handbook-offset-satellite-dish") {
                        HandbookCardScreen(HandbookAntenna.OFFSET_SATELLITE_DISH)
                    }
                    Page.HANDBOOK_CASSEGRAIN_SATELLITE_DISH -> screenStates.SaveableStateProvider("handbook-cassegrain-satellite-dish") {
                        HandbookCardScreen(HandbookAntenna.CASSEGRAIN_SATELLITE_DISH)
                    }
                    Page.HANDBOOK_OFFSET_CASSEGRAIN_VLBA -> screenStates.SaveableStateProvider("handbook-offset-cassegrain-vlba") {
                        HandbookCardScreen(HandbookAntenna.OFFSET_CASSEGRAIN_VLBA)
                    }
                    Page.HANDBOOK_OFFSET_GREGORIAN_GREEN_BANK -> screenStates.SaveableStateProvider("handbook-offset-gregorian-green-bank") {
                        HandbookCardScreen(HandbookAntenna.OFFSET_GREGORIAN_GREEN_BANK)
                    }
                    Page.HANDBOOK_FLAT_SATELLITE_PANEL -> screenStates.SaveableStateProvider("handbook-flat-satellite-panel") {
                        HandbookCardScreen(HandbookAntenna.FLAT_SATELLITE_PANEL)
                    }
                    Page.HANDBOOK_BROADCAST_MAST_RADIATOR -> screenStates.SaveableStateProvider("handbook-broadcast-mast-radiator") {
                        HandbookCardScreen(HandbookAntenna.BROADCAST_MAST_RADIATOR)
                    }
                    Page.HANDBOOK_FRANKLIN_BROADCAST_MAST -> screenStates.SaveableStateProvider("handbook-franklin-broadcast-mast") {
                        HandbookCardScreen(HandbookAntenna.FRANKLIN_BROADCAST_MAST)
                    }
                    Page.HANDBOOK_HF_WIRE_SIX_SHOOTER -> screenStates.SaveableStateProvider("handbook-hf-wire-six-shooter") {
                        HandbookCardScreen(HandbookAntenna.HF_WIRE_SIX_SHOOTER)
                    }
                    Page.HANDBOOK_HF_WIRE_STACKED_BENT_DIPOLE -> screenStates.SaveableStateProvider("handbook-hf-wire-stacked-bent-dipole") {
                        HandbookCardScreen(HandbookAntenna.HF_WIRE_STACKED_BENT_DIPOLE)
                    }
                    Page.HANDBOOK_HF_WIRE_BIDIRECTIONAL_BISQUARE -> screenStates.SaveableStateProvider("handbook-hf-wire-bidirectional-bisquare") {
                        HandbookCardScreen(HandbookAntenna.HF_WIRE_BIDIRECTIONAL_BISQUARE)
                    }
                    Page.HANDBOOK_HF_WIRE_LAZY_H -> screenStates.SaveableStateProvider("handbook-hf-wire-lazy-h") {
                        HandbookCardScreen(HandbookAntenna.HF_WIRE_LAZY_H)
                    }
                    Page.HANDBOOK_HF_WIRE_FRANKLIN -> screenStates.SaveableStateProvider("handbook-hf-wire-franklin") {
                        HandbookCardScreen(
                            HandbookAntenna.HF_WIRE_FRANKLIN,
                            onOpenRelated = {
                                handbookRelatedOrigin = page
                                page = Page.HANDBOOK_FRANKLIN_BROADCAST_MAST
                            },
                        )
                    }
                    Page.HANDBOOK_HF_TWO_ELEMENT_WIRE_COLLINEAR -> screenStates.SaveableStateProvider("handbook-hf-two-element-wire-collinear") {
                        HandbookCardScreen(HandbookAntenna.HF_TWO_ELEMENT_WIRE_COLLINEAR)
                    }
                    Page.HANDBOOK_HF_FULL_WAVE_DIPOLE -> screenStates.SaveableStateProvider("handbook-hf-full-wave-dipole") {
                        HandbookCardScreen(HandbookAntenna.HF_FULL_WAVE_DIPOLE)
                    }
                    Page.HANDBOOK_VHF_M2_HO_LOOP_STACK -> screenStates.SaveableStateProvider("handbook-vhf-m2-2m-ho-loop-stack") {
                        HandbookCardScreen(HandbookAntenna.VHF_M2_HO_LOOP_STACK)
                    }
                    Page.HANDBOOK_SATCOM_AMATEUR_ELK_2M440L5 -> screenStates.SaveableStateProvider("handbook-satcom-amateur-elk-2m440l5") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_AMATEUR_ELK_2M440L5)
                    }
                    Page.HANDBOOK_SATCOM_AMATEUR_ARROW_II_146437 -> screenStates.SaveableStateProvider("handbook-satcom-amateur-arrow-ii-146437") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_AMATEUR_ARROW_II_146437)
                    }
                    Page.HANDBOOK_SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM -> screenStates.SaveableStateProvider("handbook-satcom-amateur-aa2tx-lindenblad-70cm") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM)
                    }
                    Page.HANDBOOK_SATCOM_AMATEUR_M2_EB432 -> screenStates.SaveableStateProvider("handbook-satcom-amateur-m2-eb432") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_AMATEUR_M2_EB432)
                    }
                    Page.HANDBOOK_SATCOM_AMATEUR_M2_436CP16 -> screenStates.SaveableStateProvider("handbook-satcom-amateur-m2-436cp16") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_AMATEUR_M2_436CP16)
                    }
                    Page.HANDBOOK_SATCOM_LBAND_CHELTON_AMH082 -> screenStates.SaveableStateProvider("handbook-satcom-lband-chelton-amh082") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_LBAND_CHELTON_AMH082)
                    }
                    Page.HANDBOOK_SATCOM_LBAND_CHELTON_FPA1258 -> screenStates.SaveableStateProvider("handbook-satcom-lband-chelton-fpa1258") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_LBAND_CHELTON_FPA1258)
                    }
                    Page.HANDBOOK_SATCOM_LBAND_CHELTON_FPA1265 -> screenStates.SaveableStateProvider("handbook-satcom-lband-chelton-fpa1265") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_LBAND_CHELTON_FPA1265)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_COBHAM_LPA1405 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-cobham-lpa1405") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_COBHAM_LPA1405)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1404 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-cobham-hoa1404") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1404)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1977 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-cobham-hoa1977") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1977)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_COBHAM_FPA2019 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-cobham-fpa2019") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_COBHAM_FPA2019)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1486 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-cobham-hoa1486") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1486)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1577 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-cobham-hoa1577") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1577)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_COBHAM_FPA1563 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-cobham-fpa1563") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_COBHAM_FPA1563)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_COBHAM_LPA1459 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-cobham-lpa1459") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_COBHAM_LPA1459)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_COBHAM_HOA1548 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-cobham-hoa1548") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1548)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_COBHAM_EA1535 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-cobham-ea1535") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_COBHAM_EA1535)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_COBHAM_EA1426 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-cobham-ea1426") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_COBHAM_EA1426)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_MARINESTAR_MNB01 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-marinestar-mnb01") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_MARINESTAR_MNB01)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_SPACECOM_IP221 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-spacecom-ip221") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_SPACECOM_IP221)
                    }
                    Page.HANDBOOK_SATCOM_THURAYA_SCAN_62100 -> screenStates.SaveableStateProvider("handbook-satcom-thuraya-scan-62100") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_THURAYA_SCAN_62100)
                    }
                    Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST703 -> screenStates.SaveableStateProvider("handbook-satcom-iridium-beam-rst703") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST703)
                    }
                    Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST714B -> screenStates.SaveableStateProvider("handbook-satcom-iridium-beam-rst714b") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST714B)
                    }
                    Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST205 -> screenStates.SaveableStateProvider("handbook-satcom-iridium-beam-rst205") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST205)
                    }
                    Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST202 -> screenStates.SaveableStateProvider("handbook-satcom-iridium-beam-rst202") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST202)
                    }
                    Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST702 -> screenStates.SaveableStateProvider("handbook-satcom-iridium-beam-rst702") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST702)
                    }
                    Page.HANDBOOK_SATCOM_INMARSAT_BEAM_ISD720 -> screenStates.SaveableStateProvider("handbook-satcom-inmarsat-beam-isd720") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD720)
                    }
                    Page.HANDBOOK_SATCOM_INMARSAT_BEAM_ISD710 -> screenStates.SaveableStateProvider("handbook-satcom-inmarsat-beam-isd710") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD710)
                    }
                    Page.HANDBOOK_SATCOM_INMARSAT_BEAM_ISD700 -> screenStates.SaveableStateProvider("handbook-satcom-inmarsat-beam-isd700") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD700)
                    }
                    Page.HANDBOOK_SATCOM_IRIDIUM_BEAM_RST740 -> screenStates.SaveableStateProvider("handbook-satcom-iridium-beam-rst740") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST740)
                    }
                    Page.HANDBOOK_SATCOM_IRIDIUM_AEROANTENNA_AT162173 -> screenStates.SaveableStateProvider("handbook-satcom-iridium-aeroantenna-at1621-73") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_IRIDIUM_AEROANTENNA_AT162173)
                    }
                    Page.HANDBOOK_SATCOM_GPS_AEROANTENNA_AT1621262 -> screenStates.SaveableStateProvider("handbook-satcom-gps-aeroantenna-at1621-262") {
                        HandbookCardScreen(HandbookAntenna.SATCOM_GPS_AEROANTENNA_AT1621262)
                    }
                    Page.HANDBOOK_AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123 -> screenStates.SaveableStateProvider("handbook-aircraft-iridium-aeroantenna-at1621-23") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123)
                    }
                    Page.HANDBOOK_AIRCRAFT_INMARSAT_AEROANTENNA_AT159513 -> screenStates.SaveableStateProvider("handbook-aircraft-inmarsat-aeroantenna-at1595-13") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_INMARSAT_AEROANTENNA_AT159513)
                    }
                    Page.HANDBOOK_AIRCRAFT_SATCOM_SENSOR_S658282101 -> screenStates.SaveableStateProvider("handbook-aircraft-satcom-sensor-s65-8282-101") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_SATCOM_SENSOR_S658282101)
                    }
                    Page.HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT1800 -> screenStates.SaveableStateProvider("handbook-aircraft-inmarsat-honeywell-amt1800") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT1800)
                    }
                    Page.HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT700 -> screenStates.SaveableStateProvider("handbook-aircraft-inmarsat-honeywell-amt700") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT700)
                    }
                    Page.HANDBOOK_AIRCRAFT_INMARSAT_HONEYWELL_AMT3800 -> screenStates.SaveableStateProvider("handbook-aircraft-inmarsat-honeywell-amt3800") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT3800)
                    }
                    Page.HANDBOOK_AIRCRAFT_ADSB_RAMI_AV74 -> screenStates.SaveableStateProvider("handbook-aircraft-adsb-rami-av74") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_ADSB_RAMI_AV74)
                    }
                    Page.HANDBOOK_AIRCRAFT_STORMSCOPE_NY163 -> screenStates.SaveableStateProvider("handbook-aircraft-stormscope-ny163") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_STORMSCOPE_NY163)
                    }
                    Page.HANDBOOK_AIRCRAFT_GPS_GARMIN_GA35 -> screenStates.SaveableStateProvider("handbook-aircraft-gps-garmin-ga35") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_GPS_GARMIN_GA35)
                    }
                    Page.HANDBOOK_AIRCRAFT_IRIDIUM_COMANT_CI490 -> screenStates.SaveableStateProvider("handbook-aircraft-iridium-comant-ci490") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_IRIDIUM_COMANT_CI490)
                    }
                    Page.HANDBOOK_AIRCRAFT_ELT_ARTEX_110773 -> screenStates.SaveableStateProvider("handbook-aircraft-elt-artex-110773") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_ELT_ARTEX_110773)
                    }
                    Page.HANDBOOK_AIRCRAFT_TCAS_ANT67A -> screenStates.SaveableStateProvider("handbook-aircraft-tcas-ant67a") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_TCAS_ANT67A)
                    }
                    Page.HANDBOOK_AIRCRAFT_WEATHER_RADAR_GWX75 -> screenStates.SaveableStateProvider("handbook-aircraft-weather-radar-gwx75") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_WEATHER_RADAR_GWX75)
                    }
                    Page.HANDBOOK_AIRCRAFT_RADIO_ALTIMETER_ANTENNAS -> screenStates.SaveableStateProvider("handbook-aircraft-radio-altimeter-antennas") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_RADIO_ALTIMETER_ANTENNAS)
                    }
                    Page.HANDBOOK_AIRCRAFT_HF_FIN_A330 -> screenStates.SaveableStateProvider("handbook-aircraft-hf-fin-a330") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_HF_FIN_A330)
                    }
                    Page.HANDBOOK_AIRCRAFT_HF_TAILCONE_DC9 -> screenStates.SaveableStateProvider("handbook-aircraft-hf-tailcone-dc9") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_HF_TAILCONE_DC9)
                    }
                    Page.HANDBOOK_AIRCRAFT_HF_PROBE_747 -> screenStates.SaveableStateProvider("handbook-aircraft-hf-probe-747") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_HF_PROBE_747)
                    }
                    Page.HANDBOOK_AIRCRAFT_LORAN_A_TRAILING_WIRE -> screenStates.SaveableStateProvider("handbook-aircraft-loran-a-trailing-wire") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_LORAN_A_TRAILING_WIRE)
                    }
                    Page.HANDBOOK_AIRCRAFT_OMEGA_WING_LOOPS -> screenStates.SaveableStateProvider("handbook-aircraft-omega-wing-loops") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_OMEGA_WING_LOOPS)
                    }
                    Page.HANDBOOK_AIRCRAFT_LORAN_A_TAIL_CAP -> screenStates.SaveableStateProvider("handbook-aircraft-loran-a-tail-cap") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_LORAN_A_TAIL_CAP)
                    }
                    Page.HANDBOOK_AIRCRAFT_OMEGA_VLF_WHIP -> screenStates.SaveableStateProvider("handbook-aircraft-omega-vlf-whip") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_OMEGA_VLF_WHIP)
                    }
                    Page.HANDBOOK_AIRCRAFT_VHF_COM_SLOT -> screenStates.SaveableStateProvider("handbook-aircraft-vhf-com-slot") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_VHF_COM_SLOT)
                    }
                    Page.HANDBOOK_AIRCRAFT_ADF_CROSSED_LOOP -> screenStates.SaveableStateProvider("handbook-aircraft-adf-crossed-loop") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_ADF_CROSSED_LOOP)
                    }
                    Page.HANDBOOK_AIRCRAFT_HF_WIRE -> screenStates.SaveableStateProvider("handbook-aircraft-hf-wire") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_HF_WIRE)
                    }
                    Page.HANDBOOK_AIRCRAFT_COMBINED_COM_VOR -> screenStates.SaveableStateProvider("handbook-aircraft-combined-com-vor") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_COMBINED_COM_VOR)
                    }
                    Page.HANDBOOK_AIRCRAFT_SSR_ANNULAR_SLOT -> screenStates.SaveableStateProvider("handbook-aircraft-ssr-annular-slot") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_SSR_ANNULAR_SLOT)
                    }
                    Page.HANDBOOK_AIRCRAFT_SSR_TRANSPONDER_ROD -> screenStates.SaveableStateProvider("handbook-aircraft-ssr-transponder-rod") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_SSR_TRANSPONDER_ROD)
                    }
                    Page.HANDBOOK_AIRCRAFT_DME_BLADE -> screenStates.SaveableStateProvider("handbook-aircraft-dme-blade") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_DME_BLADE)
                    }
                    Page.HANDBOOK_AIRCRAFT_ILS_GLIDE_SLOPE -> screenStates.SaveableStateProvider("handbook-aircraft-ils-glide-slope") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_ILS_GLIDE_SLOPE)
                    }
                    Page.HANDBOOK_AIRCRAFT_ILS_MARKER -> screenStates.SaveableStateProvider("handbook-aircraft-ils-marker") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_ILS_MARKER)
                    }
                    Page.HANDBOOK_AIRCRAFT_VOR_LOC -> screenStates.SaveableStateProvider("handbook-aircraft-vor-loc") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_VOR_LOC)
                    }
                    Page.HANDBOOK_AIRCRAFT_VHF_COM_BLADE -> screenStates.SaveableStateProvider("handbook-aircraft-vhf-com-blade") {
                        HandbookCardScreen(HandbookAntenna.AIRCRAFT_VHF_COM_BLADE)
                    }
                    Page.HANDBOOK_GPS_L1_QUADRIFILAR -> screenStates.SaveableStateProvider("handbook-gps-l1-quadrifilar") {
                        HandbookCardScreen(HandbookAntenna.GPS_L1_QUADRIFILAR)
                    }
                    Page.HANDBOOK_DOPPLER_DF_ARRAY -> screenStates.SaveableStateProvider("handbook-doppler-df-array") {
                        HandbookCardScreen(HandbookAntenna.DOPPLER_DF_ARRAY)
                    }
                    Page.HANDBOOK_ADCOCK_H_DIRECTION_FINDER -> screenStates.SaveableStateProvider("handbook-adcock-h-direction-finder") {
                        HandbookCardScreen(HandbookAntenna.ADCOCK_H_DIRECTION_FINDER)
                    }
                    Page.HANDBOOK_MARINE_CROSSED_LOOP_DF -> screenStates.SaveableStateProvider("handbook-marine-crossed-loop-df") {
                        HandbookCardScreen(HandbookAntenna.MARINE_CROSSED_LOOP_DF)
                    }
                    Page.HANDBOOK_MARINE_HF_WHIP -> screenStates.SaveableStateProvider("handbook-marine-hf-whip") {
                        HandbookCardScreen(HandbookAntenna.MARINE_HF_WHIP)
                    }
                    Page.HANDBOOK_MOBILE_UHF_COLLINEAR -> {
                        val fromVehicleTool = returnToGuide?.returnPage == Page.MOBILE_ANTENNA_PLACEMENT
                        val stateKey = if (fromVehicleTool) "handbook-vehicle-radiation-guide" else "handbook-mobile-uhf-collinear"
                        screenStates.SaveableStateProvider(stateKey) {
                            HandbookCardScreen(HandbookAntenna.MOBILE_UHF_COLLINEAR, showVehicleGuideFirst = fromVehicleTool)
                        }
                    }
                    Page.HANDBOOK_PASSIVE_MICROWAVE_REFLECTOR -> screenStates.SaveableStateProvider("handbook-passive-microwave-reflector") {
                        HandbookCardScreen(HandbookAntenna.PASSIVE_MICROWAVE_REFLECTOR)
                    }
                    Page.HANDBOOK_HORN_REFLECTOR_RELAY -> screenStates.SaveableStateProvider("handbook-horn-reflector-relay") {
                        HandbookCardScreen(HandbookAntenna.HORN_REFLECTOR_RELAY)
                    }
                    Page.HANDBOOK_UHF_FOUR_FACE_BROADCAST_ARRAY -> screenStates.SaveableStateProvider("handbook-uhf-four-face-broadcast-array") {
                        HandbookCardScreen(HandbookAntenna.UHF_FOUR_FACE_BROADCAST_ARRAY)
                    }
                    Page.HANDBOOK_VHF_UHF_EIGHT_DIPOLE_PANEL -> screenStates.SaveableStateProvider("handbook-vhf-uhf-eight-dipole-panel") {
                        HandbookCardScreen(HandbookAntenna.VHF_UHF_EIGHT_DIPOLE_PANEL)
                    }
                    Page.HANDBOOK_VHF_FOUR_DIPOLE_PANEL -> screenStates.SaveableStateProvider("handbook-vhf-four-dipole-panel") {
                        HandbookCardScreen(HandbookAntenna.VHF_FOUR_DIPOLE_PANEL)
                    }
                    Page.HANDBOOK_HF_CURTAIN_HRS -> screenStates.SaveableStateProvider("handbook-hf-curtain-hrs") {
                        HandbookCardScreen(HandbookAntenna.HF_CURTAIN_HRS)
                    }
                    Page.HANDBOOK_HF_QUADRANT -> screenStates.SaveableStateProvider("handbook-hf-quadrant") {
                        HandbookCardScreen(HandbookAntenna.HF_QUADRANT)
                    }
                    Page.HANDBOOK_HF_FAN_DIPOLE -> screenStates.SaveableStateProvider("handbook-hf-fan-dipole") {
                        HandbookCardScreen(HandbookAntenna.HF_FAN_DIPOLE)
                    }
                    Page.HANDBOOK_HF_MATCHED_THREE_BAND_DIPOLE -> screenStates.SaveableStateProvider("handbook-hf-matched-three-band-dipole") {
                        HandbookCardScreen(HandbookAntenna.HF_MATCHED_THREE_BAND_DIPOLE)
                    }
                    Page.HANDBOOK_HF_MATCHED_FOUR_BAND_DIPOLE -> screenStates.SaveableStateProvider("handbook-hf-matched-four-band-dipole") {
                        HandbookCardScreen(HandbookAntenna.HF_MATCHED_FOUR_BAND_DIPOLE)
                    }
                    Page.HANDBOOK_HF_HB9KL_NESTED_DIPOLE -> screenStates.SaveableStateProvider("handbook-hf-hb9kl-nested-dipole") {
                        HandbookCardScreen(HandbookAntenna.HF_HB9KL_NESTED_DIPOLE)
                    }
                    Page.HANDBOOK_HF_OVC26_NESTED_DIPOLE -> screenStates.SaveableStateProvider("handbook-hf-ovc26-nested-dipole") {
                        HandbookCardScreen(HandbookAntenna.HF_OVC26_NESTED_DIPOLE)
                    }
                    Page.HANDBOOK_HF_MOR_GAIN_DIPOLE -> screenStates.SaveableStateProvider("handbook-hf-mor-gain-dipole") {
                        HandbookCardScreen(HandbookAntenna.HF_MOR_GAIN_DIPOLE)
                    }
                    Page.HANDBOOK_HF_WIRE_PYRAMID -> screenStates.SaveableStateProvider("handbook-hf-wire-pyramid") {
                        HandbookCardScreen(HandbookAntenna.HF_WIRE_PYRAMID)
                    }
                    Page.HANDBOOK_HF_CLOSED_BROADBAND_DIPOLE -> screenStates.SaveableStateProvider("handbook-hf-closed-broadband-dipole") {
                        HandbookCardScreen(HandbookAntenna.HF_CLOSED_BROADBAND_DIPOLE)
                    }
                    Page.HANDBOOK_LANDSTORFER_TRIBROKEN_DIPOLE -> screenStates.SaveableStateProvider("handbook-landstorfer-tribroken-dipole") {
                        HandbookCardScreen(HandbookAntenna.LANDSTORFER_TRIBROKEN_DIPOLE)
                    }
                    Page.HANDBOOK_BENSCH_EXTENDED_DIPOLES -> screenStates.SaveableStateProvider("handbook-bensch-extended-dipoles") {
                        HandbookCardScreen(HandbookAntenna.BENSCH_EXTENDED_DIPOLES)
                    }
                    Page.HANDBOOK_TEN_METER_FIBERGLASS_BEAM -> screenStates.SaveableStateProvider("handbook-ten-meter-fiberglass-beam") {
                        HandbookCardScreen(HandbookAntenna.TEN_METER_FIBERGLASS_BEAM)
                    }
                    Page.HANDBOOK_G3YDX_MINI_QUAD -> screenStates.SaveableStateProvider("handbook-g3ydx-mini-quad") {
                        HandbookCardScreen(HandbookAntenna.G3YDX_MINI_QUAD)
                    }
                    Page.HANDBOOK_G4ZU_TRIBAND_BEAM -> screenStates.SaveableStateProvider("handbook-g4zu-triband-beam") {
                        HandbookCardScreen(HandbookAntenna.G4ZU_TRIBAND_BEAM)
                    }
                    Page.HANDBOOK_VK2AOU_TRIBAND_BEAM -> screenStates.SaveableStateProvider("handbook-vk2aou-triband-beam") {
                        HandbookCardScreen(HandbookAntenna.VK2AOU_TRIBAND_BEAM)
                    }
                    Page.HANDBOOK_DL1FK_TRIBAND_BEAM -> screenStates.SaveableStateProvider("handbook-dl1fk-triband-beam") {
                        HandbookCardScreen(HandbookAntenna.DL1FK_TRIBAND_BEAM)
                    }
                    Page.HANDBOOK_W3DZZ_TRIBAND_BEAM -> screenStates.SaveableStateProvider("handbook-w3dzz-triband-beam") {
                        HandbookCardScreen(HandbookAntenna.W3DZZ_TRIBAND_BEAM)
                    }
                    Page.HANDBOOK_DJ5XA_23CM_YAGI -> screenStates.SaveableStateProvider("handbook-dj5xa-23cm-yagi") {
                        HandbookCardScreen(HandbookAntenna.DJ5XA_23CM_YAGI)
                    }
                    Page.HANDBOOK_DK2LR_23CM_ARRAY -> screenStates.SaveableStateProvider("handbook-dk2lr-23cm-array") {
                        HandbookCardScreen(HandbookAntenna.DK2LR_23CM_ARRAY)
                    }
                    Page.HANDBOOK_DL3WR_23CM_LOOP_YAGI -> screenStates.SaveableStateProvider("handbook-dl3wr-23cm-loop-yagi") {
                        HandbookCardScreen(HandbookAntenna.DL3WR_23CM_LOOP_YAGI)
                    }
                    Page.HANDBOOK_DJ1SL_23CM_HELIX -> screenStates.SaveableStateProvider("handbook-dj1sl-23cm-helix") {
                        HandbookCardScreen(HandbookAntenna.DJ1SL_23CM_HELIX)
                    }
                    Page.HANDBOOK_SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN -> screenStates.SaveableStateProvider("handbook-scientific-atlanta-standard-gain-horn") {
                        HandbookCardScreen(HandbookAntenna.SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN)
                    }
                    Page.HANDBOOK_W8YIN_HELICAL_MINI_BEAM -> screenStates.SaveableStateProvider("handbook-w8yin-helical-mini-beam") {
                        HandbookCardScreen(HandbookAntenna.W8YIN_HELICAL_MINI_BEAM)
                    }
                    Page.HANDBOOK_VK2AOU_LOADED_MINI_BEAM -> screenStates.SaveableStateProvider("handbook-vk2aou-loaded-mini-beam") {
                        HandbookCardScreen(HandbookAntenna.VK2AOU_LOADED_MINI_BEAM)
                    }
                    Page.HANDBOOK_G3LDO_DOUBLE_D -> screenStates.SaveableStateProvider("handbook-g3ldo-double-d") {
                        HandbookCardScreen(HandbookAntenna.G3LDO_DOUBLE_D)
                    }
                    Page.HANDBOOK_W9PNE_X_BEAM -> screenStates.SaveableStateProvider("handbook-w9pne-x-beam") {
                        HandbookCardScreen(HandbookAntenna.W9PNE_X_BEAM)
                    }
                    Page.HANDBOOK_TERMINATED_LONG_WIRE -> screenStates.SaveableStateProvider("handbook-terminated-long-wire") {
                        HandbookCardScreen(HandbookAntenna.TERMINATED_LONG_WIRE)
                    }
                    Page.HANDBOOK_K4EF_SIX_BAND_WIRE -> screenStates.SaveableStateProvider("handbook-k4ef-six-band-wire") {
                        HandbookCardScreen(HandbookAntenna.K4EF_SIX_BAND_WIRE)
                    }
                    Page.HANDBOOK_DL7AB_MULTIBAND_WIRE -> screenStates.SaveableStateProvider("handbook-dl7ab-multiband-wire") {
                        HandbookCardScreen(HandbookAntenna.DL7AB_MULTIBAND_WIRE)
                    }
                    Page.HANDBOOK_HORIZONTAL_VEE_BEAM -> screenStates.SaveableStateProvider("handbook-horizontal-vee-beam") {
                        HandbookCardScreen(HandbookAntenna.HORIZONTAL_VEE_BEAM)
                    }
                    Page.HANDBOOK_TWO_TOWER_MEDIUM_WAVE_ARRAY -> screenStates.SaveableStateProvider("handbook-two-tower-medium-wave-array") {
                        HandbookCardScreen(HandbookAntenna.TWO_TOWER_MEDIUM_WAVE_ARRAY)
                    }
                    Page.HANDBOOK_GREGORIAN_SATELLITE_DISH -> screenStates.SaveableStateProvider("handbook-gregorian-satellite-dish") {
                        HandbookCardScreen(HandbookAntenna.GREGORIAN_SATELLITE_DISH)
                    }
                    Page.HANDBOOK_TV_UHF_TWENTY_FOUR_ELEMENT -> screenStates.SaveableStateProvider("handbook-tv-uhf-twenty-four-element") {
                        HandbookCardScreen(HandbookAntenna.TV_UHF_TWENTY_FOUR_ELEMENT)
                    }
                    Page.HANDBOOK_TV_UHF_SIXTEEN_ELEMENT -> screenStates.SaveableStateProvider("handbook-tv-uhf-sixteen-element") {
                        HandbookCardScreen(HandbookAntenna.TV_UHF_SIXTEEN_ELEMENT)
                    }
                    Page.HANDBOOK_TV_UHF_EIGHT_ELEMENT -> screenStates.SaveableStateProvider("handbook-tv-uhf-eight-element") {
                        HandbookCardScreen(HandbookAntenna.TV_UHF_EIGHT_ELEMENT)
                    }
                    Page.HANDBOOK_TV_VHF_TWO_BY_TWO_YAGI_ARRAY -> screenStates.SaveableStateProvider("handbook-tv-vhf-2x2-yagi-array") {
                        HandbookCardScreen(HandbookAntenna.TV_VHF_TWO_BY_TWO_YAGI_ARRAY)
                    }
                    Page.HANDBOOK_TV_VHF_FOUR_TIER_YAGI -> screenStates.SaveableStateProvider("handbook-tv-vhf-four-tier-yagi") {
                        HandbookCardScreen(HandbookAntenna.TV_VHF_FOUR_TIER_YAGI)
                    }
                    Page.HANDBOOK_TV_VHF_TWO_TIER_YAGI -> screenStates.SaveableStateProvider("handbook-tv-vhf-two-tier-yagi") {
                        HandbookCardScreen(HandbookAntenna.TV_VHF_TWO_TIER_YAGI)
                    }
                    Page.HANDBOOK_TV_VHF_TWELVE_ELEMENT_ARRAY -> screenStates.SaveableStateProvider("handbook-tv-vhf-twelve-element-array") {
                        HandbookCardScreen(HandbookAntenna.TV_VHF_TWELVE_ELEMENT_ARRAY)
                    }
                    Page.HANDBOOK_TV_VHF_TWENTY_ELEMENT -> screenStates.SaveableStateProvider("handbook-tv-vhf-twenty-element") {
                        HandbookCardScreen(HandbookAntenna.TV_VHF_TWENTY_ELEMENT)
                    }
                    Page.HANDBOOK_TV_VHF_THIRTEEN_ELEMENT -> screenStates.SaveableStateProvider("handbook-tv-vhf-thirteen-element") {
                        HandbookCardScreen(HandbookAntenna.TV_VHF_THIRTEEN_ELEMENT)
                    }
                    Page.HANDBOOK_TV_VHF_NINE_ELEMENT -> screenStates.SaveableStateProvider("handbook-tv-vhf-nine-element") {
                        HandbookCardScreen(HandbookAntenna.TV_VHF_NINE_ELEMENT)
                    }
                    Page.HANDBOOK_TV_VHF_EIGHT_ELEMENT -> screenStates.SaveableStateProvider("handbook-tv-vhf-eight-element") {
                        HandbookCardScreen(HandbookAntenna.TV_VHF_EIGHT_ELEMENT)
                    }
                    Page.HANDBOOK_TV_VHF_SIX_ELEMENT -> screenStates.SaveableStateProvider("handbook-tv-vhf-six-element") {
                        HandbookCardScreen(HandbookAntenna.TV_VHF_SIX_ELEMENT)
                    }
                    Page.HANDBOOK_TV_VHF_FOUR_ELEMENT -> screenStates.SaveableStateProvider("handbook-tv-vhf-four-element") {
                        HandbookCardScreen(HandbookAntenna.TV_VHF_FOUR_ELEMENT)
                    }
                    Page.HANDBOOK_TV_VHF_THREE_ELEMENT -> screenStates.SaveableStateProvider("handbook-tv-vhf-three-element") {
                        HandbookCardScreen(HandbookAntenna.TV_VHF_THREE_ELEMENT)
                    }
                    Page.HANDBOOK_TV_VHF_TWO_ELEMENT -> screenStates.SaveableStateProvider("handbook-tv-vhf-two-element") {
                        HandbookCardScreen(HandbookAntenna.TV_VHF_TWO_ELEMENT)
                    }
                    Page.HANDBOOK_CAR_BROADCAST_TELESCOPIC_WHIP -> screenStates.SaveableStateProvider("handbook-car-broadcast-telescopic-whip") {
                        HandbookCardScreen(HandbookAntenna.CAR_BROADCAST_TELESCOPIC_WHIP)
                    }
                    Page.HANDBOOK_DL2ANM_WIDEBAND_RECEIVE -> screenStates.SaveableStateProvider("handbook-dl2anm-wideband-receive") {
                        HandbookCardScreen(HandbookAntenna.DL2ANM_WIDEBAND_RECEIVE)
                    }
                    Page.HANDBOOK_BROADCAST_PASSIVE_WHIP -> screenStates.SaveableStateProvider("handbook-broadcast-passive-whip") {
                        HandbookCardScreen(HandbookAntenna.BROADCAST_PASSIVE_WHIP)
                    }
                    Page.HANDBOOK_BROADCAST_LONG_WIRE_TRANSFORMER -> screenStates.SaveableStateProvider("handbook-broadcast-long-wire-transformer") {
                        HandbookCardScreen(HandbookAntenna.BROADCAST_LONG_WIRE_TRANSFORMER)
                    }
                    Page.HANDBOOK_BROADCAST_T_RECEIVE_WIRE -> screenStates.SaveableStateProvider("handbook-broadcast-t-receive-wire") {
                        HandbookCardScreen(HandbookAntenna.BROADCAST_T_RECEIVE_WIRE)
                    }
                    Page.HANDBOOK_CB_MINI_PHASED_BEAM_27 -> screenStates.SaveableStateProvider("handbook-cb-mini-phased-beam-27") {
                        HandbookCardScreen(HandbookAntenna.CB_MINI_PHASED_BEAM_27)
                    }
                    Page.HANDBOOK_HANDHELD_CB_WHIP_27 -> screenStates.SaveableStateProvider("handbook-handheld-cb-whip-27") {
                        HandbookCardScreen(HandbookAntenna.HANDHELD_CB_WHIP_27)
                    }
                    Page.HANDBOOK_MOBILE_CB_LOADED_WHIP_27 -> screenStates.SaveableStateProvider("handbook-mobile-cb-loaded-whip-27") {
                        HandbookCardScreen(HandbookAntenna.MOBILE_CB_LOADED_WHIP_27)
                    }
                    Page.HANDBOOK_CB_BASE_FIVE_EIGHTHS_27 -> screenStates.SaveableStateProvider("handbook-cb-base-five-eighths-27") {
                        HandbookCardScreen(HandbookAntenna.CB_BASE_FIVE_EIGHTHS_27)
                    }
                    Page.HANDBOOK_W1HBQ_CURTAIN_QUAD -> screenStates.SaveableStateProvider("handbook-w1hbq-curtain-quad") {
                        HandbookCardScreen(HandbookAntenna.W1HBQ_CURTAIN_QUAD)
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
                            if (journal != null) ::openTransfer else null,
                            openWhipCheck = ::openVerticalCheck,
                            traces = sweepTraces, openMeasurements = {
                                leaveInput()
                                measurementsParent = page
                                measurements?.showWorkspace()
                                page = Page.MEASUREMENTS
                            }) {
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
                            onOpenHexbeam = { page = Page.CONSTRUCTION_HEXBEAM },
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
                            onOpenRcChain = { leaveInput(); page = Page.RC_CHAIN },
                            onOpenPlacement = { leaveInput(); page = Page.MOBILE_ANTENNA_PLACEMENT },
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
                    Page.LENGTH_TABLE -> screenStates.SaveableStateProvider("length-table") {
                        AntennaLengthTable(showHexbeam) { showHexbeam = it }
                    }
                    Page.CONSTRUCTION_HEXBEAM -> screenStates.SaveableStateProvider("construction-hexbeam") {
                        Column(Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberPageScrollState())
                            .padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            HexbeamBuild(hexbeamBand, hexbeamPvc, hexbeam.onBand, hexbeam.onPvc,
                                { openHexbeam(Page.HANDBOOK_HEXBEAM) }, { openHexbeam(Page.LENGTH_TABLE) })
                        }
                    }
                    Page.RC_CHAIN -> screenStates.SaveableStateProvider("rc-chain") { RcChainScreen() }
                    Page.MOBILE_ANTENNA_PLACEMENT -> screenStates.SaveableStateProvider("mobile-antenna-placement") {
                        MobileAntennaPlacementScreen(onOpenRadiationGuide = {
                            leaveInput()
                            guideVisits = guideVisits + GuideVisit(
                                Page.HANDBOOK_MOBILE_UHF_COLLINEAR, menuParents.size, null,
                                Page.MOBILE_ANTENNA_PLACEMENT,
                            )
                            screenStates.removeState("handbook-vehicle-radiation-guide")
                            page = Page.HANDBOOK_MOBILE_UHF_COLLINEAR
                        })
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
                            anchor = toolGuideEntry?.anchor) { destination ->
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
                    Page.WHIP_NEC, Page.GP_NEC -> screenStates.SaveableStateProvider(page.name) {
                        VerticalCheckScreen(
                            state, page == Page.GP_NEC, checkNotNull(verticalCheck), ::goBack,
                        )
                    }
                    Page.GROUND_PLANE -> screenStates.SaveableStateProvider(recordKey("ground-plane")) {
                        val chooseProject = if (journal != null) ::openGroundPlaneTransfer else null
                        GroundPlaneScreen(state, onEvent, currentState, chooseProject, ::openVerticalCheck) {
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
                    Page.HB9CV -> {
                        val published = guideVisits.lastOrNull()?.openHb9cvPublished == true &&
                            recordRestore == null
                        screenStates.SaveableStateProvider(recordKey(if (published) "hb9cv-published" else "hb9cv")) {
                            Hb9cvScreen(
                                openPublishedProfile = published,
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
                                    onOpenLengthTable = { leaveInput(); showHexbeam = false; page = Page.LENGTH_TABLE },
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
                                    if (journal != null) ::openTransfer else null,
                                    openWhipCheck = ::openVerticalCheck,
                                    updateNotice = noticeAction?.notice,
                                    traces = sweepTraces, openMeasurements = {
                                        leaveInput()
                                        measurementsParent = page
                                        measurements?.showWorkspace()
                                        page = Page.MEASUREMENTS
                                    }) {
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
