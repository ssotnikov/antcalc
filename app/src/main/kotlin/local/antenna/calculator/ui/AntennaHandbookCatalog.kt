package local.antenna.calculator.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import android.content.res.Resources
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalResources
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R

private val CatalogScrollbarWidth = 30.dp

private val families = listOf(
    R.string.handbook_all_families, R.string.handbook_wire, R.string.handbook_vertical,
    R.string.handbook_loop, R.string.handbook_directional, R.string.handbook_broadband, R.string.handbook_special,
)
private val bands = listOf(
    R.string.handbook_all_bands, R.string.handbook_hf, R.string.handbook_vhf, R.string.handbook_uhf,
    R.string.handbook_lf_mf, R.string.handbook_shf,
    R.string.handbook_vlf,
)
private val uses = listOf(R.string.handbook_all_uses, R.string.handbook_receive, R.string.handbook_transmit, R.string.handbook_mobile)

@Composable
internal fun AntennaHandbookScreen(
    bookmarkCount: Int,
    onOpenBookmarks: () -> Unit,
    onOpenCard: (HandbookAntenna) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var family by rememberSaveable { mutableIntStateOf(0) }
    var band by rememberSaveable { mutableIntStateOf(0) }
    var use by rememberSaveable { mutableIntStateOf(0) }

    val resources = LocalResources.current
    val matches = remember(resources, androidx.compose.ui.platform.LocalConfiguration.current, query, family, band, use) {
        matchingCatalogAntennas(resources, query.trim(), families[family], bands[band], uses[use])
    }
    val scroll = rememberPageLazyListState()
    Box(Modifier.widthIn(max = 680.dp).fillMaxSize()) {
        LazyColumn(
            state = scroll,
            modifier = Modifier.fillMaxSize().testTag("antenna-handbook"),
            contentPadding = PaddingValues(start = 20.dp, end = CatalogScrollbarWidth, top = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "filters") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HandbookBookmarksEntryCard(bookmarkCount, onOpenBookmarks)
                    ProjectSearchField(
                        query = query,
                        onQueryChange = { query = it },
                        label = R.string.handbook_search,
                        modifier = Modifier.fillMaxWidth().testTag("handbook-search"),
                        maxLength = 32,
                    )
                    HandbookFilter(R.string.handbook_family, R.string.handbook_reset_family, families, family) { family = it }
                    HandbookFilter(R.string.handbook_band, R.string.handbook_reset_band, bands, band) { band = it }
                    HandbookFilter(R.string.handbook_use, R.string.handbook_reset_use, uses, use) { use = it }
                }
            }
            if (matches.isEmpty()) {
                item(key = "empty") {
                    Text(stringResource(R.string.handbook_no_results), modifier = Modifier.testTag("handbook-empty"))
                }
            }
            for (familyTitle in families.drop(1)) {
                val members = matches[familyTitle] ?: continue
                item(key = familyTitle, contentType = "family") {
                    Text(
                        stringResource(R.string.handbook_family_count, stringResource(familyTitle), members.size),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
                    )
                }
                items(members, key = { "antenna-${it.id}" }, contentType = { "antenna" }) { antenna ->
                    HandbookCatalogTile(antenna) { onOpenCard(antenna) }
                }
            }
        }
        if (scroll.canScrollForward || scroll.canScrollBackward) {
            HandbookCatalogScrollbar(
                scroll, Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(CatalogScrollbarWidth),
            )
        }
    }
}

private fun matchingCatalogAntennas(
    resources: Resources,
    query: String,
    selectedFamily: Int,
    selectedBand: Int,
    selectedUse: Int,
): Map<Int, List<HandbookAntenna>> =
    HandbookAntenna.entries.filter { antenna ->
        (selectedFamily == R.string.handbook_all_families ||
            selectedFamily == antenna.family || selectedFamily == antenna.secondaryFamily) &&
            matchesCatalogBand(antenna, selectedBand) && matchesCatalogUse(antenna, selectedUse) &&
            (query.isEmpty() || antenna.matchesCatalogQuery(resources, query))
    }.groupBy { it.catalogCard }.map { (card, variants) ->
        card.takeIf { it in variants } ?: variants.first()
    }.groupBy { variant ->
        variant.family.takeIf { selectedFamily != R.string.handbook_all_families && variant.catalogVariants.size > 1 }
            ?: variant.catalogCard.family
    }

private fun HandbookAntenna.matchesCatalogQuery(resources: Resources, query: String): Boolean {
    fun matches(id: Int) = resources.getString(id).contains(query, ignoreCase = true)
    return matches(title) || matches(search) || (catalogTitle != title && matches(catalogTitle)) ||
        catalogVariantSearch?.let(::matches) == true
}

private fun matchesCatalogUse(antenna: HandbookAntenna, selectedUse: Int): Boolean =
    when (selectedUse) {
        R.string.handbook_mobile -> antenna == HandbookAntenna.HALO ||
            antenna == HandbookAntenna.BIG_WHEEL || antenna == HandbookAntenna.MOBILE_HF_WHIP ||
            antenna == HandbookAntenna.MOBILE_DISTRIBUTED_HELIX_15M ||
            antenna == HandbookAntenna.CAR_BROADCAST_TELESCOPIC_WHIP ||
            antenna == HandbookAntenna.MOBILE_CB_LOADED_WHIP_27 ||
            antenna == HandbookAntenna.HANDHELD_CB_WHIP_27 ||
            antenna == HandbookAntenna.MOBILE_DISTRIBUTED_HELIX_80M ||
            antenna == HandbookAntenna.MOBILE_END_FED_HALF_WAVE_145 ||
            antenna == HandbookAntenna.SHORT_NORMAL_HELIX || antenna == HandbookAntenna.DOUBLE_NORMAL_HELIX
        R.string.handbook_receive -> antenna != HandbookAntenna.BROADCAST_MAST_RADIATOR &&
            antenna != HandbookAntenna.FRANKLIN_BROADCAST_MAST &&
            antenna != HandbookAntenna.TWO_TOWER_MEDIUM_WAVE_ARRAY &&
            antenna != HandbookAntenna.HF_CURTAIN_HRS &&
            antenna != HandbookAntenna.VHF_FOUR_DIPOLE_PANEL &&
            antenna != HandbookAntenna.VHF_UHF_EIGHT_DIPOLE_PANEL &&
            antenna != HandbookAntenna.UHF_FOUR_FACE_BROADCAST_ARRAY
        R.string.handbook_transmit -> antenna != HandbookAntenna.DIRECTION_FINDING_LOOP_80M &&
            antenna != HandbookAntenna.SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN &&
            antenna != HandbookAntenna.AIRCRAFT_STORMSCOPE_NY163 &&
            antenna != HandbookAntenna.AIRCRAFT_GPS_GARMIN_GA35 &&
            antenna != HandbookAntenna.AIRCRAFT_LORAN_A_TRAILING_WIRE &&
            antenna != HandbookAntenna.AIRCRAFT_OMEGA_WING_LOOPS &&
            antenna != HandbookAntenna.AIRCRAFT_LORAN_A_TAIL_CAP &&
            antenna != HandbookAntenna.AIRCRAFT_OMEGA_VLF_WHIP &&
            antenna != HandbookAntenna.AIRCRAFT_ADF_CROSSED_LOOP &&
            antenna != HandbookAntenna.AIRCRAFT_ILS_GLIDE_SLOPE &&
            antenna != HandbookAntenna.AIRCRAFT_ILS_MARKER &&
            antenna != HandbookAntenna.AIRCRAFT_VOR_LOC &&
            antenna != HandbookAntenna.GPS_L1_QUADRIFILAR &&
            antenna != HandbookAntenna.DOPPLER_DF_ARRAY &&
            antenna != HandbookAntenna.ADCOCK_H_DIRECTION_FINDER &&
            antenna != HandbookAntenna.MARINE_CROSSED_LOOP_DF &&
            antenna != HandbookAntenna.BROADCAST_T_RECEIVE_WIRE &&
            antenna != HandbookAntenna.BROADCAST_LONG_WIRE_TRANSFORMER &&
            antenna != HandbookAntenna.BROADCAST_PASSIVE_WHIP &&
            antenna != HandbookAntenna.DL2ANM_WIDEBAND_RECEIVE &&
            antenna != HandbookAntenna.CAR_BROADCAST_TELESCOPIC_WHIP &&
            antenna != HandbookAntenna.TV_VHF_TWO_ELEMENT &&
            antenna != HandbookAntenna.TV_VHF_THREE_ELEMENT &&
            antenna != HandbookAntenna.TV_VHF_FOUR_ELEMENT &&
            antenna != HandbookAntenna.TV_VHF_SIX_ELEMENT &&
            antenna != HandbookAntenna.TV_VHF_EIGHT_ELEMENT &&
            antenna != HandbookAntenna.TV_VHF_NINE_ELEMENT &&
            antenna != HandbookAntenna.TV_VHF_THIRTEEN_ELEMENT &&
            antenna != HandbookAntenna.TV_VHF_TWENTY_ELEMENT &&
            antenna != HandbookAntenna.TV_VHF_TWELVE_ELEMENT_ARRAY &&
            antenna != HandbookAntenna.TV_VHF_TWO_TIER_YAGI &&
            antenna != HandbookAntenna.TV_VHF_FOUR_TIER_YAGI &&
            antenna != HandbookAntenna.TV_VHF_TWO_BY_TWO_YAGI_ARRAY &&
            antenna != HandbookAntenna.TV_UHF_EIGHT_ELEMENT &&
            antenna != HandbookAntenna.TV_UHF_SIXTEEN_ELEMENT &&
            antenna != HandbookAntenna.PRIME_FOCUS_SATELLITE_DISH &&
            antenna != HandbookAntenna.OFFSET_SATELLITE_DISH &&
            antenna != HandbookAntenna.OFFSET_CASSEGRAIN_VLBA &&
            antenna != HandbookAntenna.OFFSET_GREGORIAN_GREEN_BANK &&
            antenna != HandbookAntenna.FLAT_SATELLITE_PANEL &&
            antenna != HandbookAntenna.TV_UHF_TWENTY_FOUR_ELEMENT &&
            antenna != HandbookAntenna.FERRITE_DIRECTION_FINDER_80M &&
            antenna != HandbookAntenna.DJ0TR_HB9CV_DIRECTION_FINDER && antenna != HandbookAntenna.G4NNA_MINIATURE_DIRECTION_FINDER &&
            antenna != HandbookAntenna.BEVERAGE &&
            antenna != HandbookAntenna.FERRITE_ROD && antenna != HandbookAntenna.G2BZQ_TOP_BAND_FERRITER &&
            antenna != HandbookAntenna.ACTIVE_MONOPOLE && antenna != HandbookAntenna.ACTIVE_LOOP
        else -> true
    }

private fun matchesCatalogBand(antenna: HandbookAntenna, selectedBand: Int): Boolean {
    val allBands = selectedBand == R.string.handbook_all_bands
    return if (selectedBand == R.string.handbook_shf) {
            antenna == HandbookAntenna.AIRCRAFT_WEATHER_RADAR_GWX75 ||
            antenna == HandbookAntenna.AIRCRAFT_RADIO_ALTIMETER_ANTENNAS ||
            antenna == HandbookAntenna.PRIME_FOCUS_SATELLITE_DISH ||
            antenna == HandbookAntenna.OFFSET_SATELLITE_DISH ||
            antenna == HandbookAntenna.CASSEGRAIN_SATELLITE_DISH ||
            antenna == HandbookAntenna.GREGORIAN_SATELLITE_DISH ||
            antenna == HandbookAntenna.OFFSET_CASSEGRAIN_VLBA ||
            antenna == HandbookAntenna.OFFSET_GREGORIAN_GREEN_BANK ||
            antenna == HandbookAntenna.FLAT_SATELLITE_PANEL ||
            antenna == HandbookAntenna.HORN_REFLECTOR_RELAY ||
            antenna == HandbookAntenna.PASSIVE_MICROWAVE_REFLECTOR
    } else if (selectedBand == R.string.handbook_vlf) {
        antenna == HandbookAntenna.AIRCRAFT_OMEGA_VLF_WHIP ||
            antenna == HandbookAntenna.AIRCRAFT_OMEGA_WING_LOOPS
    } else if (selectedBand == R.string.handbook_lf_mf) {
        antenna == HandbookAntenna.AIRCRAFT_LORAN_A_TRAILING_WIRE ||
        antenna == HandbookAntenna.AIRCRAFT_LORAN_A_TAIL_CAP ||
        antenna == HandbookAntenna.AIRCRAFT_ADF_CROSSED_LOOP ||
        antenna == HandbookAntenna.MARINE_CROSSED_LOOP_DF ||
        antenna == HandbookAntenna.MARINE_HF_WHIP ||
            antenna == HandbookAntenna.FERRITE_ROD || antenna == HandbookAntenna.ACTIVE_MONOPOLE ||
            antenna == HandbookAntenna.ACTIVE_LOOP || antenna == HandbookAntenna.G2BZQ_TOP_BAND_FERRITER ||
            antenna == HandbookAntenna.BROADCAST_T_RECEIVE_WIRE ||
            antenna == HandbookAntenna.BROADCAST_LONG_WIRE_TRANSFORMER ||
            antenna == HandbookAntenna.BROADCAST_PASSIVE_WHIP ||
            antenna == HandbookAntenna.DL2ANM_WIDEBAND_RECEIVE ||
            antenna == HandbookAntenna.CAR_BROADCAST_TELESCOPIC_WHIP ||
            antenna == HandbookAntenna.BROADCAST_MAST_RADIATOR ||
            antenna == HandbookAntenna.FRANKLIN_BROADCAST_MAST ||
            antenna == HandbookAntenna.TWO_TOWER_MEDIUM_WAVE_ARRAY
    } else when (antenna) {
        HandbookAntenna.FERRITE_ROD, HandbookAntenna.G2BZQ_TOP_BAND_FERRITER, HandbookAntenna.CAR_BROADCAST_TELESCOPIC_WHIP -> allBands
        HandbookAntenna.MOBILE_DISTRIBUTED_HELIX_15M, HandbookAntenna.MOBILE_DISTRIBUTED_HELIX_80M, HandbookAntenna.HANDHELD_CB_WHIP_27, HandbookAntenna.MOBILE_CB_LOADED_WHIP_27, HandbookAntenna.CB_BASE_FIVE_EIGHTHS_27, HandbookAntenna.CB_MINI_PHASED_BEAM_27 -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.BROADCAST_T_RECEIVE_WIRE, HandbookAntenna.BROADCAST_LONG_WIRE_TRANSFORMER,
        HandbookAntenna.BROADCAST_PASSIVE_WHIP, HandbookAntenna.DL2ANM_WIDEBAND_RECEIVE ->
            allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.PRIME_FOCUS_SATELLITE_DISH, HandbookAntenna.OFFSET_SATELLITE_DISH,
        HandbookAntenna.CASSEGRAIN_SATELLITE_DISH, HandbookAntenna.GREGORIAN_SATELLITE_DISH,
        HandbookAntenna.OFFSET_CASSEGRAIN_VLBA -> allBands
        HandbookAntenna.OFFSET_GREGORIAN_GREEN_BANK -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.FLAT_SATELLITE_PANEL, HandbookAntenna.BROADCAST_MAST_RADIATOR,
        HandbookAntenna.FRANKLIN_BROADCAST_MAST, HandbookAntenna.TWO_TOWER_MEDIUM_WAVE_ARRAY -> allBands
        HandbookAntenna.W1HBQ_CURTAIN_QUAD, HandbookAntenna.TV_UHF_EIGHT_ELEMENT,
        HandbookAntenna.TV_UHF_SIXTEEN_ELEMENT, HandbookAntenna.TV_UHF_TWENTY_FOUR_ELEMENT ->
            allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.TV_VHF_TWO_ELEMENT, HandbookAntenna.TV_VHF_THREE_ELEMENT,
        HandbookAntenna.TV_VHF_FOUR_ELEMENT, HandbookAntenna.TV_VHF_SIX_ELEMENT,
        HandbookAntenna.TV_VHF_EIGHT_ELEMENT, HandbookAntenna.TV_VHF_NINE_ELEMENT,
        HandbookAntenna.TV_VHF_THIRTEEN_ELEMENT, HandbookAntenna.TV_VHF_TWENTY_ELEMENT,
        HandbookAntenna.TV_VHF_TWELVE_ELEMENT_ARRAY, HandbookAntenna.TV_VHF_TWO_TIER_YAGI,
        HandbookAntenna.TV_VHF_FOUR_TIER_YAGI, HandbookAntenna.TV_VHF_TWO_BY_TWO_YAGI_ARRAY ->
            allBands || selectedBand == R.string.handbook_vhf
        HandbookAntenna.MOBILE_END_FED_HALF_WAVE_145, HandbookAntenna.DJ0TR_HB9CV_DIRECTION_FINDER, HandbookAntenna.G4NNA_MINIATURE_DIRECTION_FINDER -> allBands || selectedBand == R.string.handbook_vhf
        HandbookAntenna.DIRECTION_FINDING_LOOP_80M, HandbookAntenna.FERRITE_DIRECTION_FINDER_80M -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.DOUBLE_DIAMOND_RADIATOR -> allBands || selectedBand == R.string.handbook_hf || selectedBand == R.string.handbook_vhf
        HandbookAntenna.HB9CV_FOUR_BAY, HandbookAntenna.HB9CV_FOUR_BAY_VERTICAL, HandbookAntenna.DL2RSX_TWO_BAY, HandbookAntenna.DL2RSX_SIDE_BY_SIDE,
        HandbookAntenna.DL2RSX_FOUR_BAY, HandbookAntenna.DL2RSX_MATRIX, HandbookAntenna.DL2RSX_SIX,
        HandbookAntenna.OH2EW_6X6,
        HandbookAntenna.SHORT_YAGI_4X4,
        HandbookAntenna.DL7KM_2M,
        HandbookAntenna.DL6DW_QUADRUPLE_QUAD,
        HandbookAntenna.VHF_MULTI_ELEMENT_QUAD,
        HandbookAntenna.DL7KM_HYBRID_DOUBLE_QUAD,
        HandbookAntenna.DL7KM_HYBRID_PAIR,
        HandbookAntenna.DL7KM_HYBRID_FOUR,
        HandbookAntenna.STACKED_DOUBLE_QUAD,
        HandbookAntenna.FOUR_DOUBLE_QUAD_ARRAY,
        HandbookAntenna.COAXIAL_J_POLE,
        HandbookAntenna.WB0QH_COLLINEAR,
        HandbookAntenna.RINGO_RANGER,
        HandbookAntenna.ISOPOLE,
        HandbookAntenna.HALO_145,
        HandbookAntenna.ANGULAR_FOLDED_DIPOLE,
        HandbookAntenna.G3JVQ_TWISTER,
        HandbookAntenna.SEVEN_ELEMENT_CROSS_YAGI,
        HandbookAntenna.STAGGERED_CROSS_YAGI,
        HandbookAntenna.TRANSVERSE_CROSS_YAGI,
        HandbookAntenna.TRIANGULAR_V_LPA,
        HandbookAntenna.DL7QZ, HandbookAntenna.ROD_FAN, HandbookAntenna.DIRECTIONAL_VHF_RING,
        HandbookAntenna.DK1MM_SIX_METER_LOOP, HandbookAntenna.G0JXU_MOBILE_LOOP, HandbookAntenna.YAGI_145_FOLDED, HandbookAntenna.YAGI_145_NARROW, HandbookAntenna.YAGI_145_SIX, HandbookAntenna.YAGI_145_NINE, HandbookAntenna.YAGI_DL2RSX, HandbookAntenna.YAGI_DL6WU_2M, HandbookAntenna.YAGI_2M_PORTABLE_SEVEN, HandbookAntenna.YAGI_OK1DE ->
            allBands || selectedBand == R.string.handbook_vhf
        HandbookAntenna.V_MEANDER_LPA ->
            allBands || selectedBand == R.string.handbook_hf || selectedBand == R.string.handbook_vhf
        HandbookAntenna.VHF_FOUR_DIPOLE_PANEL -> allBands || selectedBand == R.string.handbook_vhf
        HandbookAntenna.VHF_UHF_EIGHT_DIPOLE_PANEL -> allBands || selectedBand == R.string.handbook_vhf || selectedBand == R.string.handbook_uhf
        HandbookAntenna.UHF_FOUR_FACE_BROADCAST_ARRAY -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.MOBILE_UHF_COLLINEAR -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.MARINE_HF_WHIP -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.ADCOCK_H_DIRECTION_FINDER -> allBands || selectedBand == R.string.handbook_vhf || selectedBand == R.string.handbook_uhf
        HandbookAntenna.DOPPLER_DF_ARRAY -> allBands || selectedBand == R.string.handbook_vhf || selectedBand == R.string.handbook_uhf
        HandbookAntenna.GPS_L1_QUADRIFILAR -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_VHF_COM_BLADE -> allBands || selectedBand == R.string.handbook_vhf
        HandbookAntenna.AIRCRAFT_VOR_LOC -> allBands || selectedBand == R.string.handbook_vhf
        HandbookAntenna.AIRCRAFT_ILS_MARKER -> allBands || selectedBand == R.string.handbook_vhf
        HandbookAntenna.AIRCRAFT_ILS_GLIDE_SLOPE -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_DME_BLADE -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_SSR_TRANSPONDER_ROD -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_SSR_ANNULAR_SLOT -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_COMBINED_COM_VOR -> allBands || selectedBand == R.string.handbook_vhf
        HandbookAntenna.AIRCRAFT_HF_WIRE -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.AIRCRAFT_ADF_CROSSED_LOOP -> allBands
        HandbookAntenna.AIRCRAFT_VHF_COM_SLOT -> allBands || selectedBand == R.string.handbook_vhf
        HandbookAntenna.AIRCRAFT_OMEGA_VLF_WHIP -> allBands
        HandbookAntenna.AIRCRAFT_LORAN_A_TAIL_CAP -> allBands
        HandbookAntenna.AIRCRAFT_OMEGA_WING_LOOPS -> allBands
        HandbookAntenna.AIRCRAFT_LORAN_A_TRAILING_WIRE -> allBands
        HandbookAntenna.AIRCRAFT_HF_PROBE_747 -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.AIRCRAFT_HF_TAILCONE_DC9 -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.AIRCRAFT_HF_FIN_A330 -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.AIRCRAFT_RADIO_ALTIMETER_ANTENNAS -> allBands
        HandbookAntenna.AIRCRAFT_WEATHER_RADAR_GWX75 -> allBands
        HandbookAntenna.AIRCRAFT_TCAS_ANT67A -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_ELT_ARTEX_110773 -> allBands ||
            selectedBand == R.string.handbook_vhf || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_IRIDIUM_COMANT_CI490 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_GPS_GARMIN_GA35 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_STORMSCOPE_NY163 -> allBands
        HandbookAntenna.AIRCRAFT_ADSB_RAMI_AV74 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT3800 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT700 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT1800 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_SATCOM_SENSOR_S658282101 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_INMARSAT_AEROANTENNA_AT159513 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_GPS_AEROANTENNA_AT1621262 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_IRIDIUM_AEROANTENNA_AT162173 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST740 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD700 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD710 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD720 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST702 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST202 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST205 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST714B -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST703 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_SCAN_62100 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_SPACECOM_IP221 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_MARINESTAR_MNB01 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_COBHAM_EA1426 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_COBHAM_EA1535 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1548 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_COBHAM_LPA1459 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_COBHAM_FPA1563 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1577 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1486 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_COBHAM_FPA2019 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1977 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1404 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_THURAYA_COBHAM_LPA1405 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_LBAND_CHELTON_FPA1265 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_LBAND_CHELTON_FPA1258 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_LBAND_CHELTON_AMH082 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_AMATEUR_M2_436CP16 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_AMATEUR_M2_EB432 -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_AMATEUR_ARROW_II_146437 -> allBands || selectedBand == R.string.handbook_vhf || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SATCOM_AMATEUR_ELK_2M440L5 -> allBands || selectedBand == R.string.handbook_vhf || selectedBand == R.string.handbook_uhf
        HandbookAntenna.VHF_M2_HO_LOOP_STACK -> allBands || selectedBand == R.string.handbook_vhf
        HandbookAntenna.HF_FULL_WAVE_DIPOLE -> allBands || selectedBand in listOf(R.string.handbook_hf, R.string.handbook_vhf)
        HandbookAntenna.HF_TWO_ELEMENT_WIRE_COLLINEAR -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.HF_WIRE_FRANKLIN -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.HF_WIRE_LAZY_H -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.HF_WIRE_BIDIRECTIONAL_BISQUARE -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.HF_WIRE_STACKED_BENT_DIPOLE -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.HEXBEAM, HandbookAntenna.HF_WIRE_SIX_SHOOTER -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.HF_MATCHED_THREE_BAND_DIPOLE -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.HF_MATCHED_FOUR_BAND_DIPOLE -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.HF_HB9KL_NESTED_DIPOLE -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.HF_OVC26_NESTED_DIPOLE -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.HF_MOR_GAIN_DIPOLE -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.HF_WIRE_PYRAMID -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.HF_CLOSED_BROADBAND_DIPOLE -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.LANDSTORFER_TRIBROKEN_DIPOLE -> allBands || selectedBand == R.string.handbook_vhf
        HandbookAntenna.BENSCH_EXTENDED_DIPOLES -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.DJ5XA_23CM_YAGI -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.DK2LR_23CM_ARRAY -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.DL3WR_23CM_LOOP_YAGI -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.DJ1SL_23CM_HELIX -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN -> allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.W3DZZ_TRIBAND_BEAM -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.DL1FK_TRIBAND_BEAM -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.VK2AOU_TRIBAND_BEAM -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.G4ZU_TRIBAND_BEAM -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.G3YDX_MINI_QUAD -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.TEN_METER_FIBERGLASS_BEAM -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.W8YIN_HELICAL_MINI_BEAM -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.VK2AOU_LOADED_MINI_BEAM -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.G3LDO_DOUBLE_D -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.W9PNE_X_BEAM -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.TERMINATED_LONG_WIRE -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.K4EF_SIX_BAND_WIRE -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.DL7AB_MULTIBAND_WIRE -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.HORIZONTAL_VEE_BEAM -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.J_POLE -> selectedBand != R.string.handbook_hf
        HandbookAntenna.DELTA, HandbookAntenna.DOUBLE_QUAD -> selectedBand != R.string.handbook_uhf
        HandbookAntenna.DIRECTIONAL_DELTA, HandbookAntenna.HF_FAN_DIPOLE, HandbookAntenna.HF_QUADRANT, HandbookAntenna.HF_CURTAIN_HRS -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.INVERTED_V, HandbookAntenna.HALO, HandbookAntenna.TRAP ->
            allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.CORNER_REFLECTOR, HandbookAntenna.LONG_BACKFIRE ->
            allBands || selectedBand != R.string.handbook_hf
        HandbookAntenna.DL7KM_70CM,
        HandbookAntenna.DL7KM_HYBRID_435,
        HandbookAntenna.STACKED_V_UHF,
        HandbookAntenna.UHF_RHOMBIC,
        HandbookAntenna.CANTENNA, HandbookAntenna.FLAT_REFLECTOR, HandbookAntenna.STACKED_REFLECTOR,
        HandbookAntenna.TWELVE_ELEMENT_VHF_ARRAY -> allBands || selectedBand == R.string.handbook_vhf
        HandbookAntenna.TWELVE_ELEMENT_UHF_ARRAY, HandbookAntenna.SHORT_BACKFIRE, HandbookAntenna.PLANAR_SLOT, HandbookAntenna.FOLDED_SLOT, HandbookAntenna.YAGI_70CM_FOUR, HandbookAntenna.YAGI_70CM_SIX, HandbookAntenna.YAGI_DL6WU_70CM, HandbookAntenna.YAGI_70CM_WIDE, HandbookAntenna.FOUR_BAY_VHF_ARRAY, HandbookAntenna.FOUR_BAY_REFLECTOR_ARRAY, HandbookAntenna.THREE_BAY_VHF_ARRAY, HandbookAntenna.FIVE_BAY_VHF_ARRAY, HandbookAntenna.SECTIONED_VHF_ARRAY, HandbookAntenna.DL6MH_REFLECTOR_ARRAY, HandbookAntenna.SIXTEEN_ELEMENT_VHF_ARRAY ->
            allBands || selectedBand == R.string.handbook_uhf
        HandbookAntenna.DDRR, HandbookAntenna.W5WEU -> selectedBand != R.string.handbook_uhf
        HandbookAntenna.TLDL, HandbookAntenna.HALF_DELTA, HandbookAntenna.PA0LU, HandbookAntenna.QH_BEAM,
        HandbookAntenna.DL6WD_DELTA, HandbookAntenna.DL4KCJ_HELIX, HandbookAntenna.FERRIS_WHEEL, HandbookAntenna.AMA2_DK5CZ, HandbookAntenna.EMGL_DL2FA, HandbookAntenna.W5QJR_OCTAGONAL_LOOP, HandbookAntenna.DL7PE_SQUARE_LOOP, HandbookAntenna.DL6RAL_COPPER_LOOP, HandbookAntenna.DF8UL_MOVING_PLATE_LOOP -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.DISCONE, HandbookAntenna.TURNSTILE, HandbookAntenna.AXIAL_HELIX,
        HandbookAntenna.SHORT_NORMAL_HELIX,
        HandbookAntenna.DOUBLE_NORMAL_HELIX,
        HandbookAntenna.HELIKON,
        HandbookAntenna.QUAGI, HandbookAntenna.BIG_WHEEL, HandbookAntenna.BATWING,
        HandbookAntenna.ALFORD, HandbookAntenna.MALTESE_CROSS, HandbookAntenna.PAIRED_HELIX,
        HandbookAntenna.BOW_TIE, HandbookAntenna.ANGLED_PLANAR,
        HandbookAntenna.CYLINDRICAL_SLOT, HandbookAntenna.CONTOUR_SLOT,
        HandbookAntenna.FIVE_EIGHTHS, HandbookAntenna.VERTICAL_COLLINEAR, HandbookAntenna.X_QUAD,
        HandbookAntenna.WINDOW_QUAD ->
            selectedBand != R.string.handbook_hf
        HandbookAntenna.T2FD, HandbookAntenna.BEVERAGE, HandbookAntenna.SMALL_LOOP,
        HandbookAntenna.MOBILE_HF_WHIP, HandbookAntenna.ACTIVE_MONOPOLE, HandbookAntenna.ACTIVE_LOOP,
        HandbookAntenna.WINDOM, HandbookAntenna.END_FED_ZEPP, HandbookAntenna.FUCHS,
        HandbookAntenna.EXTENDED_DOUBLE_ZEPP, HandbookAntenna.INVERTED_L_WIRE,
        HandbookAntenna.TERMINATED_V, HandbookAntenna.BRUCE_ARRAY, HandbookAntenna.STERBA_CURTAIN,
        HandbookAntenna.W8JK, HandbookAntenna.ZL_SPECIAL, HandbookAntenna.REVERSIBLE_BEAM,
        HandbookAntenna.G6LX_RECTANGULAR_LOOP, HandbookAntenna.G4ZU_BIRDCAGE,
        HandbookAntenna.DL2FA_DRIVEN_QUAD ->
            allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.SWISS_QUAD -> selectedBand != R.string.handbook_uhf
        HandbookAntenna.DJ4VM_MULTIBAND_QUAD -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.VK2AOU_TRIBAND_QUAD, HandbookAntenna.COMPACT_DUAL_BAND_DELTA,
        HandbookAntenna.WA0UDJ_TRIBAND_DELTA, HandbookAntenna.HB9ADQ_MULTIBAND_DELTA, HandbookAntenna.KH6OR_DUAL_BAND_YAGI, HandbookAntenna.W8FYR_DUAL_BAND_YAGI, HandbookAntenna.W4KFC_DUAL_BAND_YAGI -> allBands || selectedBand == R.string.handbook_hf
        HandbookAntenna.G5RV, HandbookAntenna.ZS6BKW, HandbookAntenna.VK2ABQ, HandbookAntenna.W4NNQ, HandbookAntenna.CQPA, HandbookAntenna.GUYED_QUAD, HandbookAntenna.FOUR_ELEMENT_QUAD, HandbookAntenna.THREE_FIVE_ELEMENT_QUAD, HandbookAntenna.KC6T_QUAD, HandbookAntenna.NESTED_DUAL_BAND_DELTA, HandbookAntenna.W2EGH_DELTA, HandbookAntenna.LOW_BASE_QUAD, HandbookAntenna.LOG_YAG, HandbookAntenna.K4EWG_V, HandbookAntenna.TELERANA, HandbookAntenna.HILLE_T, HandbookAntenna.COAX_VERTICAL, HandbookAntenna.MULTEE, HandbookAntenna.SWITCHED_GROUND_PLANE, HandbookAntenna.TRIBAND_GROUND_PLANE, HandbookAntenna.WB1FSB, HandbookAntenna.LA1EI, HandbookAntenna.DL2EO, HandbookAntenna.OD5CG, HandbookAntenna.NO_SWITCH_GROUND_PLANE, HandbookAntenna.VK2AZN, HandbookAntenna.VK2AZN_DUAL, HandbookAntenna.TRAP_VERTICAL, HandbookAntenna.DK9FN, HandbookAntenna.W1JF, HandbookAntenna.VERTICAL_T2FD ->
            allBands || selectedBand == R.string.handbook_hf
        else -> true
    }
}

@Composable
internal fun HandbookBookmarksScreen(
    bookmarks: List<HandbookAntenna>,
    onOpenCard: (HandbookAntenna) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 680.dp).fillMaxSize().testTag("handbook-bookmarks"),
        state = rememberPageLazyListState(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (bookmarks.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.handbook_bookmarks_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(bookmarks, key = { it.id }) { antenna ->
            HandbookCatalogTile(antenna) { onOpenCard(antenna) }
        }
    }
}

@Composable
private fun HandbookCatalogTile(antenna: HandbookAntenna, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("handbook-open-${antenna.id}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(56.dp).testTag("handbook-thumbnail-${antenna.id}"),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(antenna.thumbnail),
                        contentDescription = null,
                        modifier = Modifier.size(44.dp),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSecondaryContainer),
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(antenna.catalogTitle), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(antenna.summary), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun HandbookFilter(
    label: Int,
    resetLabel: Int,
    options: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    val borderColor = if (focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium)
        Box {
            Box(
                Modifier.fillMaxWidth().clip(CircleShape)
                    .border(BorderStroke(if (focused) 2.dp else 1.dp, borderColor), CircleShape),
            ) {
                Box(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .onFocusChanged { focused = it.isFocused }
                        .clickable(role = Role.Button, onClick = { expanded = true })
                        .padding(horizontal = 48.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(options[selected]),
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                    )
                }
                if (selected == 0) {
                    Box(Modifier.align(Alignment.CenterEnd).padding(end = 15.dp)) {
                        PanelChevron(expanded)
                    }
                } else {
                    IconButton(onClick = { onSelect(0) }, modifier = Modifier.align(Alignment.CenterEnd)) {
                        Icon(painterResource(R.drawable.ic_close), stringResource(resetLabel), Modifier.size(20.dp))
                    }
                }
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
