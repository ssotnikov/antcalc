package local.antenna.calculator.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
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
private const val J_POLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/J-pole_antenna#Environment"
private const val J_POLE_HUGGINS = "https://www.hamradio.me/antennas/j-pole-antenna-grounding-have-your-j-pole-and-ground-it-too.html"
private const val J_POLE_DBJ = "https://www.arrl.org/files/file/Technology/tis/info/pdf/0302038.pdf"
private const val SLIM_JIM_WIKIPEDIA = "https://en.wikipedia.org/wiki/J-pole_antenna#Slim_Jim_antenna"
private const val SLIM_JIM_JUDD_VHF = "https://www.worldradiohistory.com/UK/Practical-Wireless/70s/PW-1978-04.pdf"
private const val SLIM_JIM_JUDD_HF = "https://worldradiohistory.com/UK/Practical-Wireless/80s/PW%201980%2011.pdf"
private const val FULL_WAVE_LOOP_WIKIPEDIA = "https://en.wikipedia.org/wiki/Loop_antenna#Large,_self-resonant_loop_antennas"
private const val QUAD_CEBIK_LAYOUT = "https://antenna2.github.io/cebik/content/amod/amod41.html"
private const val QUAD_CEBIK_MATCHING = "https://antenna2.github.io/cebik/content/trans/x2.html"
private const val DELTA_CEBIK_CUTTING = "https://antenna2.github.io/cebik/content/wire/cut.html"
private const val DELTA_CEBIK_FEED = "https://antenna2.github.io/cebik/content/gup/gup19.html"
private const val HB9CV_WIKIPEDIA = "https://de.wikipedia.org/wiki/HB9CV-Antenne"
private const val YAGI_WIKIPEDIA = "https://en.wikipedia.org/wiki/Yagi%E2%80%93Uda_antenna#Theory_of_operation"
private const val YAGI_UDA_PAPER = "https://doi.org/10.2183/pjab1912.2.49"
private const val INVERTED_WIKIPEDIA = "https://en.wikipedia.org/wiki/Inverted_vee_antenna#Use"
private const val INVERTED_CEBIK_SLOPE = "https://antenna2.github.io/cebik/content/gup/gup4.html"
private const val INVERTED_CEBIK_PATTERNS = "https://antenna2.github.io/cebik/content/gup/gup30.html"
private const val MOXON_WIKIPEDIA = "https://en.wikipedia.org/wiki/Moxon_antenna#Design"
private const val MOXON_CEBIK_REVIEW = "https://antenna2.github.io/cebik/content/moxon/mox20.html"
private const val HALO_WIKIPEDIA = "https://en.wikipedia.org/wiki/Halo_antenna"
private const val HALO_CEBIK = "https://antenna2.github.io/cebik/content/wire/intloop.pdf"
private const val HALO_PATENT = "https://patents.google.com/patent/US2324462A/en"
private const val HALO_CUSHCRAFT = "https://www.worldradiohistory.com/Archive-DX/73-magazine/73-magazine-1964/73-magazine-08-august-1964.pdf"
private const val ZS6BKW_WIKIPEDIA = "https://en.wikipedia.org/wiki/G5RV_antenna#Impedance"
private const val ZS6BKW_AUSTIN = "https://www.wireantennas.co.uk/pdf/zs6bkw-antenna-from-the-horses-mouth-by-g0gsf.pdf"
private const val ZS6BKW_CEBIK = "https://antenna2.github.io/cebik/content/wire/g5rv3.html"
private const val G5RV_WIKIPEDIA = "https://en.wikipedia.org/wiki/G5RV_antenna"
private const val G5RV_VARNEY = "https://qsl.net/aa3px/g5rv.htm"
private const val G5RV_CEBIK = "https://antenna2.github.io/cebik/content/wire/g5rv2.html"
private const val FOLDED_WIKIPEDIA = "https://en.wikipedia.org/wiki/Dipole_antenna#Folded_dipole"
private const val FOLDED_CEBIK = "https://www.antentop.org/w4rnl.001/fdpl.html"
private const val FOLDED_NIST = "https://www.nist.gov/publications/yagi-antenna-design"
private const val DISCONE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Discone_antenna"
private const val DISCONE_PATENT = "https://patents.google.com/patent/US2368663A/en"
private const val DISCONE_RESEARCH = "https://arxiv.org/abs/physics/0612043"
private const val CANTENNA_WIKIPEDIA = "https://en.wikipedia.org/wiki/Cantenna"
private const val TRAP_WIKIPEDIA = "https://de.wikipedia.org/wiki/W3DZZ-Antenne"
private const val TRAP_ORIGINAL = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1955-03.pdf"
private const val LPDA_WIKIPEDIA = "https://en.wikipedia.org/wiki/Log-periodic_antenna"
private const val LPDA_CARREL = "https://hamwaves.com/lpda/doc/carrel.1961.pdf"
private const val LPDA_ISBELL = "https://doi.org/10.1109/TAP.1960.1144848"

private const val BICONICAL_WIKIPEDIA = "https://en.wikipedia.org/wiki/Biconical_antenna"
private const val BICONICAL_ETS = "https://www.ets-lindgren.com/product/3110c-biconical-antenna/"
private const val BICONICAL_NIST = "https://nvlpubs.nist.gov/nistpubs/jres/68D/jresv68Dn2p165_A1b.pdf"

private const val T2FD_WIKIPEDIA = "https://en.wikipedia.org/wiki/T2FD_antenna"
private const val T2FD_COUNTRYMAN = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1949-06.pdf"
private const val T2FD_CEBIK = "https://antenna2.github.io/cebik/content/wire/t2fd.html"

private const val RHOMBIC_WIKIPEDIA = "https://en.wikipedia.org/wiki/Rhombic_antenna"
private const val RHOMBIC_BELL = "https://www.nokia.com/bell-labs/publications-and-media/publications/horizontal-rhombic-antennas/"
private const val RHOMBIC_CEBIK = "https://antenna2.github.io/cebik/content/wire/lw4.html"

private const val BEVERAGE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Beverage_antenna"
private const val BEVERAGE_PAPER = "https://www.i1wqrlinkradio.com/archive/beverage.pdf"
private const val BEVERAGE_W8JI = "https://new.w8ji.com/beverage-antenna-construction/"

private const val SMALL_LOOP_WIKIPEDIA = "https://en.wikipedia.org/wiki/Loop_antenna"
private const val SMALL_LOOP_AA5TB = "https://www.aa5tb.com/loop.html"
private const val SMALL_LOOP_VK5BR = "https://qsl.net/vk5br/LoopAntennas/HFTXLoop.htm"

private const val TURNSTILE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Turnstile_antenna"
private const val TURNSTILE_BROWN = "https://patents.google.com/patent/US2086976A/en"
private const val TURNSTILE_MATHWORKS = "https://uk.mathworks.com/help/antenna/ug/crossed-dipole-turnstile-antenna-and-array.html"

private const val AXIAL_HELIX_WIKIPEDIA = "https://en.wikipedia.org/wiki/Helical_antenna"
private const val AXIAL_HELIX_KRAUS = "https://astro.abhinav.ac.in/Literature/Antennae/Kraus_Helix_Idea.pdf"
private const val AXIAL_HELIX_CEBIK = "https://antenna2.github.io/cebik/content/ao/ao15.html"

private const val QUAGI_OVERBECK_QST = "https://www.worldradiohistory.com/Archive-DX/QST/60s/QST-1977-04.pdf"
private const val QUAGI_OVERBECK_RETROSPECTIVE = "https://k5nrh.com/wp-content/uploads/2023/03/The-Quagi-Antenna-Turns-30.pdf"

private const val DOUBLE_QUAD_WIKIPEDIA = "https://en.wikipedia.org/wiki/Quad_antenna"
private const val DOUBLE_QUAD_CEBIK = "https://antenna2.github.io/cebik/content/quad/cfq1.html"

private const val DIRECTIONAL_DELTA_HABIG_QST = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1969-01.pdf"

private const val BIG_WHEEL_WIKIPEDIA = "https://en.wikipedia.org/wiki/Omnidirectional_antenna"
private const val BIG_WHEEL_ORIGINAL_QST = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1961-09.pdf"
private const val BIG_WHEEL_CEBIK = "https://antenna2.github.io/cebik/content/ao/ao16a.html"

private const val BATWING_WIKIPEDIA = "https://en.wikipedia.org/wiki/Batwing_antenna"
private const val BATWING_MASTERS_RCA = "https://www.worldradiohistory.com/Archive-All-BC-Engineering/RCA-Broadcast-News/RCA-42.pdf"
private const val BATWING_PATENT = "https://patents.google.com/patent/US2511931A/en"

private const val ALFORD_WIKIPEDIA = "https://de.wikipedia.org/wiki/Alford-Loop-Antenne"
private const val ALFORD_PATENT = "https://patents.google.com/patent/US2283897A/en"
private const val ALFORD_ORIGINAL_PAPER = "https://www.worldradiohistory.com/Archive-Company-Publications/Archive-ITT/40s/ITT-Vol-18-1940-04.pdf"

private const val MALTESE_CROSS_WIKIPEDIA = "https://en.wikipedia.org/wiki/Stub_(electronics)"
private const val MALTESE_CROSS_PATENT = "https://patents.google.com/patent/US2207781A/en"
private const val MALTESE_CROSS_TAYLOR = "https://www.worldradiohistory.com/Archive-Electronics/40s/Electronics-1945-03.pdf"

private const val DDRR_PATENT = "https://patents.google.com/patent/US3151328A/en"
private const val VERTICAL_COLLINEAR_WIKIPEDIA = "https://en.wikipedia.org/wiki/Collinear_antenna_array"
private const val FIVE_EIGHTHS_CEBIK = "https://antenna2.github.io/cebik/content/gp/58-2.html"
private const val CONTOUR_SLOT_PATENT = "https://patents.google.com/patent/US2755465A/en"
private const val CYLINDRICAL_SLOT_PATENT = "https://patents.google.com/patent/US2799017A/en"
private const val CYLINDRICAL_SLOT_PATTERN = "https://patents.google.com/patent/US8779998B1/en"
private const val FOLDED_SLOT_BOOKER = "https://doi.org/10.1049/ji-3a-1.1946.0150"
private const val PLANAR_SLOT_WIKIPEDIA = "https://en.wikipedia.org/wiki/Slot_antenna#Structure"
private const val SHORT_BACKFIRE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Short_backfire_antenna"
private const val SHORT_BACKFIRE_PATENT = "https://patents.google.com/patent/US3508278A/en"
private const val LONG_BACKFIRE_WIKIPEDIA = "https://de.wikipedia.org/wiki/Backfire-Antenne"
private const val LONG_BACKFIRE_STUDY = "https://doi.org/10.1590/S2179-10742011000100001"
private const val CORNER_REFLECTOR_WIKIPEDIA = "https://en.wikipedia.org/wiki/Corner_reflector_antenna#Physical_design"
private const val CORNER_REFLECTOR_PATENT = "https://patents.google.com/patent/US2270314A/en"
private const val STACKED_REFLECTOR_WIKIPEDIA = "https://en.wikipedia.org/wiki/Reflective_array_antenna#Array_phasing"
private const val FLAT_REFLECTOR_WIKIPEDIA = "https://en.wikipedia.org/wiki/Reflector_(antenna)#Integrated_reflectors"
private const val ANGLED_PLANAR_FUNKSCHAU = "https://www.worldradiohistory.com/INTERNATIONAL/Funkschau/1965/Funkschau-1965-05.pdf"
private const val ROD_FAN_PRACTICAL = "https://practicalantennas.com/designs/dipole/fan/"
private const val BOW_TIE_WIKIPEDIA = "https://de.wikipedia.org/wiki/Schmetterlingsantenne"
private const val DL7QZ_WIKIPEDIA = "https://de.wikipedia.org/wiki/Quadantenne"
private const val PAIRED_HELIX_BROADCAST = "https://www.worldradiohistory.com/Archive-All-BC-Engineering/BE/60s/BE-1964-01.pdf"

internal val handbookSourceAddresses = setOf(
    DIPOLE_WIKIPEDIA, GROUND_PLANE_WIKIPEDIA, NIJ_ANTENNA_GUIDE,
    J_POLE_WIKIPEDIA, J_POLE_HUGGINS, SLIM_JIM_WIKIPEDIA, SLIM_JIM_JUDD_VHF, SLIM_JIM_JUDD_HF,
    FULL_WAVE_LOOP_WIKIPEDIA, QUAD_CEBIK_LAYOUT, QUAD_CEBIK_MATCHING, DELTA_CEBIK_CUTTING, DELTA_CEBIK_FEED,
    HB9CV_WIKIPEDIA, YAGI_WIKIPEDIA, YAGI_UDA_PAPER,
    INVERTED_WIKIPEDIA, INVERTED_CEBIK_SLOPE, INVERTED_CEBIK_PATTERNS,
    MOXON_WIKIPEDIA, MOXON_CEBIK_REVIEW,
    HALO_WIKIPEDIA, HALO_PATENT, HALO_CUSHCRAFT, TRAP_WIKIPEDIA, TRAP_ORIGINAL,
    CANTENNA_WIKIPEDIA, CantennaSource.MIT.url, CantennaSource.CHANGPUAK.url,
    DISCONE_WIKIPEDIA, DISCONE_PATENT, DISCONE_RESEARCH,
    FOLDED_WIKIPEDIA, FOLDED_CEBIK, FOLDED_NIST,
    G5RV_WIKIPEDIA, G5RV_VARNEY, G5RV_CEBIK,
    ZS6BKW_WIKIPEDIA, ZS6BKW_AUSTIN, ZS6BKW_CEBIK,
    LPDA_WIKIPEDIA, LPDA_CARREL, LPDA_ISBELL,
    BICONICAL_WIKIPEDIA, BICONICAL_ETS, BICONICAL_NIST,
    T2FD_WIKIPEDIA, T2FD_COUNTRYMAN, T2FD_CEBIK,
    RHOMBIC_WIKIPEDIA, RHOMBIC_BELL, RHOMBIC_CEBIK,
    BEVERAGE_WIKIPEDIA, BEVERAGE_PAPER, BEVERAGE_W8JI,
    SMALL_LOOP_WIKIPEDIA, SMALL_LOOP_AA5TB, SMALL_LOOP_VK5BR,
    TURNSTILE_WIKIPEDIA, TURNSTILE_BROWN, TURNSTILE_MATHWORKS,
    AXIAL_HELIX_WIKIPEDIA, AXIAL_HELIX_KRAUS, AXIAL_HELIX_CEBIK,
    QUAGI_OVERBECK_QST, QUAGI_OVERBECK_RETROSPECTIVE,
    DOUBLE_QUAD_WIKIPEDIA, DOUBLE_QUAD_CEBIK,
    DIRECTIONAL_DELTA_HABIG_QST,
    BIG_WHEEL_WIKIPEDIA, BIG_WHEEL_ORIGINAL_QST, BIG_WHEEL_CEBIK,
    BATWING_WIKIPEDIA, BATWING_MASTERS_RCA, BATWING_PATENT,
    ALFORD_WIKIPEDIA, ALFORD_PATENT, ALFORD_ORIGINAL_PAPER,
    MALTESE_CROSS_WIKIPEDIA, MALTESE_CROSS_PATENT, MALTESE_CROSS_TAYLOR,
    PAIRED_HELIX_BROADCAST, DL7QZ_WIKIPEDIA, BOW_TIE_WIKIPEDIA, ROD_FAN_PRACTICAL, ANGLED_PLANAR_FUNKSCHAU, FLAT_REFLECTOR_WIKIPEDIA, STACKED_REFLECTOR_WIKIPEDIA,
    CORNER_REFLECTOR_WIKIPEDIA, CORNER_REFLECTOR_PATENT,
    LONG_BACKFIRE_WIKIPEDIA, LONG_BACKFIRE_STUDY,
    SHORT_BACKFIRE_WIKIPEDIA, SHORT_BACKFIRE_PATENT, PLANAR_SLOT_WIKIPEDIA, FOLDED_SLOT_BOOKER,
    CYLINDRICAL_SLOT_PATENT, CYLINDRICAL_SLOT_PATTERN, CONTOUR_SLOT_PATENT, FIVE_EIGHTHS_CEBIK, VERTICAL_COLLINEAR_WIKIPEDIA, DDRR_PATENT,
)

internal enum class HandbookAntenna(
    val id: String,
    val title: Int,
    val family: Int,
    val search: Int,
    val summary: Int,
    val thumbnail: Int,
    val artwork: Int,
    val description: Int,
    val intro: Int,
    val scenarios: Int,
    val frequencies: Int,
    val advantages: Int,
    val drawbacks: Int,
    val pages: Int,
    val wikipediaLabel: Int,
    val wikipediaUrl: String,
) {
    DIPOLE("dipole", R.string.antenna_handbook_dipole_title, R.string.handbook_wire,
        R.string.handbook_dipole_search, R.string.handbook_dipole_summary,
        R.drawable.handbook_thumbnail_dipole, R.drawable.handbook_dipole_illustration,
        R.string.handbook_dipole_illustration_description, R.string.handbook_dipole_intro,
        R.string.handbook_dipole_scenarios, R.string.handbook_dipole_frequencies,
        R.string.handbook_dipole_advantages, R.string.handbook_dipole_drawbacks,
        R.string.handbook_dipole_pages, R.string.handbook_dipole_wikipedia, DIPOLE_WIKIPEDIA),
    GROUND_PLANE("ground-plane", R.string.handbook_ground_plane_title, R.string.handbook_vertical,
        R.string.handbook_ground_plane_search, R.string.handbook_gp_summary,
        R.drawable.handbook_thumbnail_ground_plane, R.drawable.handbook_ground_plane_illustration,
        R.string.handbook_gp_illustration_description, R.string.handbook_gp_intro,
        R.string.handbook_gp_scenarios, R.string.handbook_gp_frequencies,
        R.string.handbook_gp_advantages, R.string.handbook_gp_drawbacks,
        R.string.handbook_gp_pages, R.string.handbook_gp_wikipedia, GROUND_PLANE_WIKIPEDIA),
    J_POLE("j-pole", R.string.jpole_title, R.string.handbook_vertical,
        R.string.handbook_jpole_search, R.string.handbook_jpole_summary,
        R.drawable.handbook_thumbnail_j_pole, R.drawable.handbook_jpole_illustration,
        R.string.handbook_jpole_illustration_description, R.string.handbook_jpole_intro,
        R.string.handbook_jpole_scenarios, R.string.handbook_jpole_frequencies,
        R.string.handbook_jpole_advantages, R.string.handbook_jpole_drawbacks,
        R.string.handbook_jpole_pages, R.string.handbook_jpole_wikipedia, J_POLE_WIKIPEDIA),
    SLIM_JIM("slim-jim", R.string.slim_jim_title, R.string.handbook_vertical,
        R.string.handbook_slim_jim_search, R.string.handbook_slim_jim_summary,
        R.drawable.handbook_thumbnail_slim_jim, R.drawable.handbook_slim_jim_illustration,
        R.string.handbook_slim_jim_illustration_description, R.string.handbook_slim_jim_intro,
        R.string.handbook_slim_jim_scenarios, R.string.handbook_slim_jim_frequencies,
        R.string.handbook_slim_jim_advantages, R.string.handbook_slim_jim_drawbacks,
        R.string.handbook_slim_jim_pages, R.string.handbook_slim_jim_wikipedia, SLIM_JIM_WIKIPEDIA),
    QUAD("quad", R.string.handbook_quad_title, R.string.handbook_loop,
        R.string.handbook_quad_search, R.string.handbook_quad_summary,
        R.drawable.handbook_thumbnail_quad, R.drawable.handbook_quad_illustration,
        R.string.handbook_quad_illustration_description, R.string.handbook_quad_intro,
        R.string.handbook_quad_scenarios, R.string.handbook_quad_frequencies,
        R.string.handbook_quad_advantages, R.string.handbook_quad_drawbacks,
        R.string.handbook_quad_pages, R.string.handbook_quad_wikipedia, FULL_WAVE_LOOP_WIKIPEDIA),
    DELTA("delta", R.string.handbook_delta_title, R.string.handbook_loop,
        R.string.handbook_delta_search, R.string.handbook_delta_summary,
        R.drawable.handbook_thumbnail_delta, R.drawable.handbook_delta_illustration,
        R.string.handbook_delta_illustration_description, R.string.handbook_delta_intro,
        R.string.handbook_delta_scenarios, R.string.handbook_delta_frequencies,
        R.string.handbook_delta_advantages, R.string.handbook_delta_drawbacks,
        R.string.handbook_delta_pages, R.string.handbook_delta_wikipedia, FULL_WAVE_LOOP_WIKIPEDIA),
    HB9CV("hb9cv", R.string.hb9cv_title, R.string.handbook_directional,
        R.string.handbook_hb9cv_search, R.string.handbook_hb9cv_summary,
        R.drawable.handbook_thumbnail_hb9cv, R.drawable.handbook_hb9cv_illustration,
        R.string.handbook_hb9cv_illustration_description, R.string.handbook_hb9cv_intro,
        R.string.handbook_hb9cv_scenarios, R.string.handbook_hb9cv_frequencies,
        R.string.handbook_hb9cv_advantages, R.string.handbook_hb9cv_drawbacks,
        R.string.handbook_hb9cv_pages, R.string.handbook_hb9cv_wikipedia, HB9CV_WIKIPEDIA),
    YAGI("yagi", R.string.yagi_title, R.string.handbook_directional,
        R.string.handbook_yagi_search, R.string.handbook_yagi_summary,
        R.drawable.handbook_thumbnail_yagi, R.drawable.handbook_yagi_illustration,
        R.string.handbook_yagi_illustration_description, R.string.handbook_yagi_intro,
        R.string.handbook_yagi_scenarios, R.string.handbook_yagi_frequencies,
        R.string.handbook_yagi_advantages, R.string.handbook_yagi_drawbacks,
        R.string.handbook_yagi_pages, R.string.handbook_yagi_wikipedia, YAGI_WIKIPEDIA),
    INVERTED_V("inverted-v", R.string.handbook_inverted_title, R.string.handbook_wire,
        R.string.handbook_inverted_search, R.string.handbook_inverted_summary,
        R.drawable.handbook_thumbnail_inverted, R.drawable.handbook_inverted_illustration,
        R.string.handbook_inverted_illustration_description, R.string.handbook_inverted_intro,
        R.string.handbook_inverted_scenarios, R.string.handbook_inverted_frequencies,
        R.string.handbook_inverted_advantages, R.string.handbook_inverted_drawbacks,
        R.string.handbook_inverted_pages, R.string.handbook_inverted_wikipedia, INVERTED_WIKIPEDIA),
    MOXON("moxon", R.string.handbook_moxon_title, R.string.handbook_directional,
        R.string.handbook_moxon_search, R.string.handbook_moxon_summary,
        R.drawable.handbook_thumbnail_moxon, R.drawable.handbook_moxon_illustration,
        R.string.handbook_moxon_illustration_description, R.string.handbook_moxon_intro,
        R.string.handbook_moxon_scenarios, R.string.handbook_moxon_frequencies,
        R.string.handbook_moxon_advantages, R.string.handbook_moxon_drawbacks,
        R.string.handbook_moxon_pages, R.string.handbook_moxon_wikipedia, MOXON_WIKIPEDIA),
    HALO("halo", R.string.halo_title, R.string.handbook_wire,
        R.string.handbook_halo_search, R.string.handbook_halo_summary,
        R.drawable.handbook_thumbnail_halo, R.drawable.handbook_halo_illustration,
        R.string.handbook_halo_illustration_description, R.string.handbook_halo_intro,
        R.string.handbook_halo_scenarios, R.string.handbook_halo_frequencies,
        R.string.handbook_halo_advantages, R.string.handbook_halo_drawbacks,
        R.string.handbook_halo_pages, R.string.handbook_halo_wikipedia, HALO_WIKIPEDIA),
    TRAP("trap", R.string.handbook_trap_title, R.string.handbook_wire,
        R.string.handbook_trap_search, R.string.handbook_trap_summary,
        R.drawable.handbook_thumbnail_trap, R.drawable.handbook_trap_illustration,
        R.string.handbook_trap_illustration_description, R.string.handbook_trap_intro,
        R.string.handbook_trap_scenarios, R.string.handbook_trap_frequencies,
        R.string.handbook_trap_advantages, R.string.handbook_trap_drawbacks,
        R.string.handbook_trap_pages, R.string.handbook_trap_wikipedia, TRAP_WIKIPEDIA),
    CANTENNA("cantenna", R.string.handbook_cantenna_title, R.string.handbook_directional,
        R.string.handbook_cantenna_search, R.string.handbook_cantenna_summary,
        R.drawable.handbook_thumbnail_cantenna, R.drawable.handbook_cantenna_illustration,
        R.string.handbook_cantenna_illustration_description, R.string.handbook_cantenna_intro,
        R.string.handbook_cantenna_scenarios, R.string.handbook_cantenna_frequencies,
        R.string.handbook_cantenna_advantages, R.string.handbook_cantenna_drawbacks,
        R.string.handbook_cantenna_pages, R.string.handbook_cantenna_wikipedia, CANTENNA_WIKIPEDIA),
    DISCONE("discone", R.string.handbook_discone_title, R.string.handbook_broadband,
        R.string.handbook_discone_search, R.string.handbook_discone_summary,
        R.drawable.handbook_thumbnail_discone, R.drawable.handbook_discone_illustration,
        R.string.handbook_discone_illustration_description, R.string.handbook_discone_intro,
        R.string.handbook_discone_scenarios, R.string.handbook_discone_frequencies,
        R.string.handbook_discone_advantages, R.string.handbook_discone_drawbacks,
        R.string.handbook_discone_pages, R.string.handbook_discone_wikipedia, DISCONE_WIKIPEDIA),
    FOLDED("folded", R.string.handbook_folded_title, R.string.handbook_wire,
        R.string.handbook_folded_search, R.string.handbook_folded_summary,
        R.drawable.handbook_thumbnail_folded, R.drawable.handbook_folded_illustration,
        R.string.handbook_folded_illustration_description, R.string.handbook_folded_intro,
        R.string.handbook_folded_scenarios, R.string.handbook_folded_frequencies,
        R.string.handbook_folded_advantages, R.string.handbook_folded_drawbacks,
        R.string.handbook_folded_pages, R.string.handbook_folded_wikipedia, FOLDED_WIKIPEDIA),
    G5RV("g5rv", R.string.handbook_g5rv_title, R.string.handbook_wire,
        R.string.handbook_g5rv_search, R.string.handbook_g5rv_summary,
        R.drawable.handbook_thumbnail_g5rv, R.drawable.handbook_g5rv_illustration,
        R.string.handbook_g5rv_illustration_description, R.string.handbook_g5rv_intro,
        R.string.handbook_g5rv_scenarios, R.string.handbook_g5rv_frequencies,
        R.string.handbook_g5rv_advantages, R.string.handbook_g5rv_drawbacks,
        R.string.handbook_g5rv_pages, R.string.handbook_g5rv_wikipedia, G5RV_WIKIPEDIA),
    ZS6BKW("zs6bkw", R.string.handbook_zs6bkw_title, R.string.handbook_wire,
        R.string.handbook_zs6bkw_search, R.string.handbook_zs6bkw_summary,
        R.drawable.handbook_thumbnail_zs6bkw, R.drawable.handbook_zs6bkw_illustration,
        R.string.handbook_zs6bkw_illustration_description, R.string.handbook_zs6bkw_intro,
        R.string.handbook_zs6bkw_scenarios, R.string.handbook_zs6bkw_frequencies,
        R.string.handbook_zs6bkw_advantages, R.string.handbook_zs6bkw_drawbacks,
        R.string.handbook_zs6bkw_pages, R.string.handbook_zs6bkw_wikipedia, ZS6BKW_WIKIPEDIA),
    DIRECTIONAL_DELTA("directional-delta", R.string.handbook_directional_delta_title, R.string.handbook_directional,
        R.string.handbook_directional_delta_search, R.string.handbook_directional_delta_summary,
        R.drawable.handbook_thumbnail_directional_delta, R.drawable.handbook_directional_delta_illustration,
        R.string.handbook_directional_delta_illustration_description, R.string.handbook_directional_delta_intro,
        R.string.handbook_directional_delta_scenarios, R.string.handbook_directional_delta_frequencies,
        R.string.handbook_directional_delta_advantages, R.string.handbook_directional_delta_drawbacks,
        R.string.handbook_directional_delta_pages, R.string.handbook_directional_delta_wikipedia, SMALL_LOOP_WIKIPEDIA),
    DOUBLE_QUAD("double-quad", R.string.handbook_double_quad_title, R.string.handbook_directional,
        R.string.handbook_double_quad_search, R.string.handbook_double_quad_summary,
        R.drawable.handbook_thumbnail_double_quad, R.drawable.handbook_double_quad_illustration,
        R.string.handbook_double_quad_illustration_description, R.string.handbook_double_quad_intro,
        R.string.handbook_double_quad_scenarios, R.string.handbook_double_quad_frequencies,
        R.string.handbook_double_quad_advantages, R.string.handbook_double_quad_drawbacks,
        R.string.handbook_double_quad_pages, R.string.handbook_double_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    QUAGI("quagi", R.string.handbook_quagi_title, R.string.handbook_directional,
        R.string.handbook_quagi_search, R.string.handbook_quagi_summary,
        R.drawable.handbook_thumbnail_quagi, R.drawable.handbook_quagi_illustration,
        R.string.handbook_quagi_illustration_description, R.string.handbook_quagi_intro,
        R.string.handbook_quagi_scenarios, R.string.handbook_quagi_frequencies,
        R.string.handbook_quagi_advantages, R.string.handbook_quagi_drawbacks,
        R.string.handbook_quagi_pages, R.string.handbook_quagi_wikipedia, YAGI_WIKIPEDIA),
    LPDA("lpda", R.string.handbook_lpda_title, R.string.handbook_directional,
        R.string.handbook_lpda_search, R.string.handbook_lpda_summary,
        R.drawable.handbook_thumbnail_lpda, R.drawable.handbook_lpda_illustration,
        R.string.handbook_lpda_illustration_description, R.string.handbook_lpda_intro,
        R.string.handbook_lpda_scenarios, R.string.handbook_lpda_frequencies,
        R.string.handbook_lpda_advantages, R.string.handbook_lpda_drawbacks,
        R.string.handbook_lpda_pages, R.string.handbook_lpda_wikipedia, LPDA_WIKIPEDIA),
    BICONICAL("biconical", R.string.handbook_biconical_title, R.string.handbook_broadband,
        R.string.handbook_biconical_search, R.string.handbook_biconical_summary,
        R.drawable.handbook_thumbnail_biconical, R.drawable.handbook_biconical_illustration,
        R.string.handbook_biconical_illustration_description, R.string.handbook_biconical_intro,
        R.string.handbook_biconical_scenarios, R.string.handbook_biconical_frequencies,
        R.string.handbook_biconical_advantages, R.string.handbook_biconical_drawbacks,
        R.string.handbook_biconical_pages, R.string.handbook_biconical_wikipedia, BICONICAL_WIKIPEDIA),
    T2FD("t2fd", R.string.handbook_t2fd_title, R.string.handbook_broadband,
        R.string.handbook_t2fd_search, R.string.handbook_t2fd_summary,
        R.drawable.handbook_thumbnail_t2fd, R.drawable.handbook_t2fd_illustration,
        R.string.handbook_t2fd_illustration_description, R.string.handbook_t2fd_intro,
        R.string.handbook_t2fd_scenarios, R.string.handbook_t2fd_frequencies,
        R.string.handbook_t2fd_advantages, R.string.handbook_t2fd_drawbacks,
        R.string.handbook_t2fd_pages, R.string.handbook_t2fd_wikipedia, T2FD_WIKIPEDIA),
    RHOMBIC("rhombic", R.string.handbook_rhombic_title, R.string.handbook_directional,
        R.string.handbook_rhombic_search, R.string.handbook_rhombic_summary,
        R.drawable.handbook_thumbnail_rhombic, R.drawable.handbook_rhombic_illustration,
        R.string.handbook_rhombic_illustration_description, R.string.handbook_rhombic_intro,
        R.string.handbook_rhombic_scenarios, R.string.handbook_rhombic_frequencies,
        R.string.handbook_rhombic_advantages, R.string.handbook_rhombic_drawbacks,
        R.string.handbook_rhombic_pages, R.string.handbook_rhombic_wikipedia, RHOMBIC_WIKIPEDIA),
    BEVERAGE("beverage", R.string.handbook_beverage_title, R.string.handbook_special,
        R.string.handbook_beverage_search, R.string.handbook_beverage_summary,
        R.drawable.handbook_thumbnail_beverage, R.drawable.handbook_beverage_illustration,
        R.string.handbook_beverage_illustration_description, R.string.handbook_beverage_intro,
        R.string.handbook_beverage_scenarios, R.string.handbook_beverage_frequencies,
        R.string.handbook_beverage_advantages, R.string.handbook_beverage_drawbacks,
        R.string.handbook_beverage_pages, R.string.handbook_beverage_wikipedia, BEVERAGE_WIKIPEDIA),
    SMALL_LOOP("small-loop", R.string.handbook_small_loop_title, R.string.handbook_loop,
        R.string.handbook_small_loop_search, R.string.handbook_small_loop_summary,
        R.drawable.handbook_thumbnail_small_loop, R.drawable.handbook_small_loop_illustration,
        R.string.handbook_small_loop_illustration_description, R.string.handbook_small_loop_intro,
        R.string.handbook_small_loop_scenarios, R.string.handbook_small_loop_frequencies,
        R.string.handbook_small_loop_advantages, R.string.handbook_small_loop_drawbacks,
        R.string.handbook_small_loop_pages, R.string.handbook_small_loop_wikipedia, SMALL_LOOP_WIKIPEDIA),
    TURNSTILE("turnstile", R.string.handbook_turnstile_title, R.string.handbook_special,
        R.string.handbook_turnstile_search, R.string.handbook_turnstile_summary,
        R.drawable.handbook_thumbnail_turnstile, R.drawable.handbook_turnstile_illustration,
        R.string.handbook_turnstile_illustration_description, R.string.handbook_turnstile_intro,
        R.string.handbook_turnstile_scenarios, R.string.handbook_turnstile_frequencies,
        R.string.handbook_turnstile_advantages, R.string.handbook_turnstile_drawbacks,
        R.string.handbook_turnstile_pages, R.string.handbook_turnstile_wikipedia, TURNSTILE_WIKIPEDIA),
    AXIAL_HELIX("axial-helix", R.string.handbook_axial_helix_title, R.string.handbook_special,
        R.string.handbook_axial_helix_search, R.string.handbook_axial_helix_summary,
        R.drawable.handbook_thumbnail_axial_helix, R.drawable.handbook_axial_helix_illustration,
        R.string.handbook_axial_helix_illustration_description, R.string.handbook_axial_helix_intro,
        R.string.handbook_axial_helix_scenarios, R.string.handbook_axial_helix_frequencies,
        R.string.handbook_axial_helix_advantages, R.string.handbook_axial_helix_drawbacks,
        R.string.handbook_axial_helix_pages, R.string.handbook_axial_helix_wikipedia, AXIAL_HELIX_WIKIPEDIA),
    BIG_WHEEL("big-wheel", R.string.handbook_big_wheel_title, R.string.handbook_special,
        R.string.handbook_big_wheel_search, R.string.handbook_big_wheel_summary,
        R.drawable.handbook_thumbnail_big_wheel, R.drawable.handbook_big_wheel_illustration,
        R.string.handbook_big_wheel_illustration_description, R.string.handbook_big_wheel_intro,
        R.string.handbook_big_wheel_scenarios, R.string.handbook_big_wheel_frequencies,
        R.string.handbook_big_wheel_advantages, R.string.handbook_big_wheel_drawbacks,
        R.string.handbook_big_wheel_pages, R.string.handbook_big_wheel_wikipedia, BIG_WHEEL_WIKIPEDIA),
    BATWING("batwing", R.string.handbook_batwing_title, R.string.handbook_special,
        R.string.handbook_batwing_search, R.string.handbook_batwing_summary,
        R.drawable.handbook_thumbnail_batwing, R.drawable.handbook_batwing_illustration,
        R.string.handbook_batwing_illustration_description, R.string.handbook_batwing_intro,
        R.string.handbook_batwing_scenarios, R.string.handbook_batwing_frequencies,
        R.string.handbook_batwing_advantages, R.string.handbook_batwing_drawbacks,
        R.string.handbook_batwing_pages, R.string.handbook_batwing_wikipedia, BATWING_WIKIPEDIA),
    ALFORD("alford", R.string.handbook_alford_title, R.string.handbook_special,
        R.string.handbook_alford_search, R.string.handbook_alford_summary,
        R.drawable.handbook_thumbnail_alford, R.drawable.handbook_alford_illustration,
        R.string.handbook_alford_illustration_description, R.string.handbook_alford_intro,
        R.string.handbook_alford_scenarios, R.string.handbook_alford_frequencies,
        R.string.handbook_alford_advantages, R.string.handbook_alford_drawbacks,
        R.string.handbook_alford_pages, R.string.handbook_alford_wikipedia, ALFORD_WIKIPEDIA),
    MALTESE_CROSS("maltese-cross", R.string.handbook_maltese_cross_title, R.string.handbook_special,
        R.string.handbook_maltese_cross_search, R.string.handbook_maltese_cross_summary,
        R.drawable.handbook_thumbnail_maltese_cross, R.drawable.handbook_maltese_cross_illustration,
        R.string.handbook_maltese_cross_illustration_description, R.string.handbook_maltese_cross_intro,
        R.string.handbook_maltese_cross_scenarios, R.string.handbook_maltese_cross_frequencies,
        R.string.handbook_maltese_cross_advantages, R.string.handbook_maltese_cross_drawbacks,
        R.string.handbook_maltese_cross_pages, R.string.handbook_maltese_cross_wikipedia, MALTESE_CROSS_WIKIPEDIA),
    PAIRED_HELIX("paired-helix", R.string.handbook_paired_helix_title, R.string.handbook_special,
        R.string.handbook_paired_helix_search, R.string.handbook_paired_helix_summary,
        R.drawable.handbook_thumbnail_paired_helix, R.drawable.handbook_paired_helix_illustration,
        R.string.handbook_paired_helix_illustration_description, R.string.handbook_paired_helix_intro,
        R.string.handbook_paired_helix_scenarios, R.string.handbook_paired_helix_frequencies,
        R.string.handbook_paired_helix_advantages, R.string.handbook_paired_helix_drawbacks,
        R.string.handbook_paired_helix_pages, R.string.handbook_paired_helix_wikipedia, AXIAL_HELIX_WIKIPEDIA),
    DL7QZ("dl7qz", R.string.handbook_dl7qz_title, R.string.handbook_special,
        R.string.handbook_dl7qz_search, R.string.handbook_dl7qz_summary,
        R.drawable.handbook_thumbnail_dl7qz, R.drawable.handbook_dl7qz_illustration,
        R.string.handbook_dl7qz_illustration_description, R.string.handbook_dl7qz_intro,
        R.string.handbook_dl7qz_scenarios, R.string.handbook_dl7qz_frequencies,
        R.string.handbook_dl7qz_advantages, R.string.handbook_dl7qz_drawbacks,
        R.string.handbook_dl7qz_pages, R.string.handbook_dl7qz_wikipedia, DL7QZ_WIKIPEDIA),
    BOW_TIE("bow-tie", R.string.handbook_bow_tie_title, R.string.handbook_broadband,
        R.string.handbook_bow_tie_search, R.string.handbook_bow_tie_summary,
        R.drawable.handbook_thumbnail_bow_tie, R.drawable.handbook_bow_tie_illustration,
        R.string.handbook_bow_tie_illustration_description, R.string.handbook_bow_tie_intro,
        R.string.handbook_bow_tie_scenarios, R.string.handbook_bow_tie_frequencies,
        R.string.handbook_bow_tie_advantages, R.string.handbook_bow_tie_drawbacks,
        R.string.handbook_bow_tie_pages, R.string.handbook_bow_tie_wikipedia, BOW_TIE_WIKIPEDIA),
    ROD_FAN("rod-fan", R.string.handbook_rod_fan_title, R.string.handbook_broadband,
        R.string.handbook_rod_fan_search, R.string.handbook_rod_fan_summary,
        R.drawable.handbook_thumbnail_rod_fan, R.drawable.handbook_rod_fan_illustration,
        R.string.handbook_rod_fan_illustration_description, R.string.handbook_rod_fan_intro,
        R.string.handbook_rod_fan_scenarios, R.string.handbook_rod_fan_frequencies,
        R.string.handbook_rod_fan_advantages, R.string.handbook_rod_fan_drawbacks,
        R.string.handbook_rod_fan_pages, R.string.handbook_rod_fan_wikipedia, BOW_TIE_WIKIPEDIA),
    ANGLED_PLANAR("angled-planar", R.string.handbook_angled_planar_title, R.string.handbook_broadband,
        R.string.handbook_angled_planar_search, R.string.handbook_angled_planar_summary,
        R.drawable.handbook_thumbnail_angled_planar, R.drawable.handbook_angled_planar_illustration,
        R.string.handbook_angled_planar_illustration_description, R.string.handbook_angled_planar_intro,
        R.string.handbook_angled_planar_scenarios, R.string.handbook_angled_planar_frequencies,
        R.string.handbook_angled_planar_advantages, R.string.handbook_angled_planar_drawbacks,
        R.string.handbook_angled_planar_pages, R.string.handbook_angled_planar_wikipedia, BOW_TIE_WIKIPEDIA),
    FLAT_REFLECTOR("flat-reflector", R.string.handbook_flat_reflector_title, R.string.handbook_directional,
        R.string.handbook_flat_reflector_search, R.string.handbook_flat_reflector_summary,
        R.drawable.handbook_thumbnail_flat_reflector, R.drawable.handbook_flat_reflector_illustration,
        R.string.handbook_flat_reflector_illustration_description, R.string.handbook_flat_reflector_intro,
        R.string.handbook_flat_reflector_scenarios, R.string.handbook_flat_reflector_frequencies,
        R.string.handbook_flat_reflector_advantages, R.string.handbook_flat_reflector_drawbacks,
        R.string.handbook_flat_reflector_pages, R.string.handbook_flat_reflector_wikipedia, FLAT_REFLECTOR_WIKIPEDIA),
    STACKED_REFLECTOR("stacked-reflector", R.string.handbook_stacked_reflector_title, R.string.handbook_directional,
        R.string.handbook_stacked_reflector_search, R.string.handbook_stacked_reflector_summary,
        R.drawable.handbook_thumbnail_stacked_reflector, R.drawable.handbook_stacked_reflector_illustration,
        R.string.handbook_stacked_reflector_illustration_description, R.string.handbook_stacked_reflector_intro,
        R.string.handbook_stacked_reflector_scenarios, R.string.handbook_stacked_reflector_frequencies,
        R.string.handbook_stacked_reflector_advantages, R.string.handbook_stacked_reflector_drawbacks,
        R.string.handbook_stacked_reflector_pages, R.string.handbook_stacked_reflector_wikipedia, STACKED_REFLECTOR_WIKIPEDIA),
    CORNER_REFLECTOR("corner-reflector", R.string.handbook_corner_reflector_title, R.string.handbook_directional,
        R.string.handbook_corner_reflector_search, R.string.handbook_corner_reflector_summary,
        R.drawable.handbook_thumbnail_corner_reflector, R.drawable.handbook_corner_reflector_illustration,
        R.string.handbook_corner_reflector_illustration_description, R.string.handbook_corner_reflector_intro,
        R.string.handbook_corner_reflector_scenarios, R.string.handbook_corner_reflector_frequencies,
        R.string.handbook_corner_reflector_advantages, R.string.handbook_corner_reflector_drawbacks,
        R.string.handbook_corner_reflector_pages, R.string.handbook_corner_reflector_wikipedia, CORNER_REFLECTOR_WIKIPEDIA),
    LONG_BACKFIRE("long-backfire", R.string.handbook_long_backfire_title, R.string.handbook_directional,
        R.string.handbook_long_backfire_search, R.string.handbook_long_backfire_summary,
        R.drawable.handbook_thumbnail_long_backfire, R.drawable.handbook_long_backfire_illustration,
        R.string.handbook_long_backfire_illustration_description, R.string.handbook_long_backfire_intro,
        R.string.handbook_long_backfire_scenarios, R.string.handbook_long_backfire_frequencies,
        R.string.handbook_long_backfire_advantages, R.string.handbook_long_backfire_drawbacks,
        R.string.handbook_long_backfire_pages, R.string.handbook_long_backfire_wikipedia, LONG_BACKFIRE_WIKIPEDIA),
    SHORT_BACKFIRE("short-backfire", R.string.handbook_short_backfire_title, R.string.handbook_directional,
        R.string.handbook_short_backfire_search, R.string.handbook_short_backfire_summary,
        R.drawable.handbook_thumbnail_short_backfire, R.drawable.handbook_short_backfire_illustration,
        R.string.handbook_short_backfire_illustration_description, R.string.handbook_short_backfire_intro,
        R.string.handbook_short_backfire_scenarios, R.string.handbook_short_backfire_frequencies,
        R.string.handbook_short_backfire_advantages, R.string.handbook_short_backfire_drawbacks,
        R.string.handbook_short_backfire_pages, R.string.handbook_short_backfire_wikipedia, SHORT_BACKFIRE_WIKIPEDIA),
    PLANAR_SLOT("planar-slot", R.string.handbook_planar_slot_title, R.string.handbook_special,
        R.string.handbook_planar_slot_search, R.string.handbook_planar_slot_summary,
        R.drawable.handbook_thumbnail_planar_slot, R.drawable.handbook_planar_slot_illustration,
        R.string.handbook_planar_slot_illustration_description, R.string.handbook_planar_slot_intro,
        R.string.handbook_planar_slot_scenarios, R.string.handbook_planar_slot_frequencies,
        R.string.handbook_planar_slot_advantages, R.string.handbook_planar_slot_drawbacks,
        R.string.handbook_planar_slot_pages, R.string.handbook_planar_slot_wikipedia, PLANAR_SLOT_WIKIPEDIA),
    FOLDED_SLOT("folded-slot", R.string.handbook_folded_slot_title, R.string.handbook_special,
        R.string.handbook_folded_slot_search, R.string.handbook_folded_slot_summary,
        R.drawable.handbook_thumbnail_folded_slot, R.drawable.handbook_folded_slot_illustration,
        R.string.handbook_folded_slot_illustration_description, R.string.handbook_folded_slot_intro,
        R.string.handbook_folded_slot_scenarios, R.string.handbook_folded_slot_frequencies,
        R.string.handbook_folded_slot_advantages, R.string.handbook_folded_slot_drawbacks,
        R.string.handbook_folded_slot_pages, R.string.handbook_folded_slot_wikipedia, PLANAR_SLOT_WIKIPEDIA),
    CYLINDRICAL_SLOT("cylindrical-slot", R.string.handbook_cylindrical_slot_title, R.string.handbook_special,
        R.string.handbook_cylindrical_slot_search, R.string.handbook_cylindrical_slot_summary,
        R.drawable.handbook_thumbnail_cylindrical_slot, R.drawable.handbook_cylindrical_slot_illustration,
        R.string.handbook_cylindrical_slot_illustration_description, R.string.handbook_cylindrical_slot_intro,
        R.string.handbook_cylindrical_slot_scenarios, R.string.handbook_cylindrical_slot_frequencies,
        R.string.handbook_cylindrical_slot_advantages, R.string.handbook_cylindrical_slot_drawbacks,
        R.string.handbook_cylindrical_slot_pages, R.string.handbook_cylindrical_slot_wikipedia, PLANAR_SLOT_WIKIPEDIA),
    CONTOUR_SLOT("contour-slot", R.string.handbook_contour_slot_title, R.string.handbook_special,
        R.string.handbook_contour_slot_search, R.string.handbook_contour_slot_summary,
        R.drawable.handbook_thumbnail_contour_slot, R.drawable.handbook_contour_slot_illustration,
        R.string.handbook_contour_slot_illustration_description, R.string.handbook_contour_slot_intro,
        R.string.handbook_contour_slot_scenarios, R.string.handbook_contour_slot_frequencies,
        R.string.handbook_contour_slot_advantages, R.string.handbook_contour_slot_drawbacks,
        R.string.handbook_contour_slot_pages, R.string.handbook_contour_slot_wikipedia, PLANAR_SLOT_WIKIPEDIA),
    FIVE_EIGHTHS("five-eighths", R.string.handbook_five_eighths_title, R.string.handbook_vertical,
        R.string.handbook_five_eighths_search, R.string.handbook_five_eighths_summary,
        R.drawable.handbook_thumbnail_five_eighths, R.drawable.handbook_five_eighths_illustration,
        R.string.handbook_five_eighths_illustration_description, R.string.handbook_five_eighths_intro,
        R.string.handbook_five_eighths_scenarios, R.string.handbook_five_eighths_frequencies,
        R.string.handbook_five_eighths_advantages, R.string.handbook_five_eighths_drawbacks,
        R.string.handbook_five_eighths_pages, R.string.handbook_five_eighths_wikipedia, GROUND_PLANE_WIKIPEDIA),
    VERTICAL_COLLINEAR("vertical-collinear", R.string.handbook_vertical_collinear_title, R.string.handbook_directional,
        R.string.handbook_vertical_collinear_search, R.string.handbook_vertical_collinear_summary,
        R.drawable.handbook_thumbnail_vertical_collinear, R.drawable.handbook_vertical_collinear_illustration,
        R.string.handbook_vertical_collinear_illustration_description, R.string.handbook_vertical_collinear_intro,
        R.string.handbook_vertical_collinear_scenarios, R.string.handbook_vertical_collinear_frequencies,
        R.string.handbook_vertical_collinear_advantages, R.string.handbook_vertical_collinear_drawbacks,
        R.string.handbook_vertical_collinear_pages, R.string.handbook_vertical_collinear_wikipedia, VERTICAL_COLLINEAR_WIKIPEDIA),
    DDRR("ddrr", R.string.handbook_ddrr_title, R.string.handbook_special,
        R.string.handbook_ddrr_search, R.string.handbook_ddrr_summary,
        R.drawable.handbook_thumbnail_ddrr, R.drawable.handbook_ddrr_illustration,
        R.string.handbook_ddrr_illustration_description, R.string.handbook_ddrr_intro,
        R.string.handbook_ddrr_scenarios, R.string.handbook_ddrr_frequencies,
        R.string.handbook_ddrr_advantages, R.string.handbook_ddrr_drawbacks,
        R.string.handbook_ddrr_pages, R.string.handbook_ddrr_wikipedia, GROUND_PLANE_WIKIPEDIA),
}

@Composable
internal fun AntennaHandbookScreen(onOpenCard: (HandbookAntenna) -> Unit) {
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
        val searchQuery = query.trim()
        val selectedBand = bands[band]
        val matches = HandbookAntenna.entries.filter { antenna ->
            val title = stringResource(antenna.title)
            val aliases = stringResource(antenna.search)
            val matchesFamily = family == 0 || families[family] == antenna.family
            val matchesUse = when (uses[use]) {
                R.string.handbook_mobile -> antenna == HandbookAntenna.HALO || antenna == HandbookAntenna.BIG_WHEEL
                R.string.handbook_transmit -> antenna != HandbookAntenna.BEVERAGE
                else -> true
            }
            val matchesBand = when (antenna) {
                HandbookAntenna.DL7QZ, HandbookAntenna.ROD_FAN ->
                    band == 0 || selectedBand == R.string.handbook_vhf
                HandbookAntenna.J_POLE -> selectedBand != R.string.handbook_hf
                HandbookAntenna.DELTA, HandbookAntenna.DOUBLE_QUAD -> selectedBand != R.string.handbook_uhf
                HandbookAntenna.DIRECTIONAL_DELTA -> band == 0 || selectedBand == R.string.handbook_hf
                HandbookAntenna.INVERTED_V, HandbookAntenna.HALO, HandbookAntenna.TRAP ->
                    band == 0 || selectedBand == R.string.handbook_hf
                HandbookAntenna.CORNER_REFLECTOR, HandbookAntenna.LONG_BACKFIRE ->
                    band == 0 || selectedBand != R.string.handbook_hf
                HandbookAntenna.CANTENNA, HandbookAntenna.FLAT_REFLECTOR, HandbookAntenna.STACKED_REFLECTOR,
                HandbookAntenna.SHORT_BACKFIRE, HandbookAntenna.PLANAR_SLOT, HandbookAntenna.FOLDED_SLOT ->
                    band == 0 || selectedBand == R.string.handbook_uhf
                HandbookAntenna.DDRR -> selectedBand != R.string.handbook_uhf
                HandbookAntenna.DISCONE, HandbookAntenna.TURNSTILE, HandbookAntenna.AXIAL_HELIX,
                HandbookAntenna.QUAGI, HandbookAntenna.BIG_WHEEL, HandbookAntenna.BATWING,
                HandbookAntenna.ALFORD, HandbookAntenna.MALTESE_CROSS, HandbookAntenna.PAIRED_HELIX,
                HandbookAntenna.BOW_TIE, HandbookAntenna.ANGLED_PLANAR,
                HandbookAntenna.CYLINDRICAL_SLOT, HandbookAntenna.CONTOUR_SLOT,
                HandbookAntenna.FIVE_EIGHTHS, HandbookAntenna.VERTICAL_COLLINEAR ->
                    selectedBand != R.string.handbook_hf
                HandbookAntenna.T2FD, HandbookAntenna.BEVERAGE, HandbookAntenna.SMALL_LOOP ->
                    band == 0 || selectedBand == R.string.handbook_hf
                HandbookAntenna.G5RV, HandbookAntenna.ZS6BKW -> band == 0 || selectedBand == R.string.handbook_hf
                else -> true
            }
            val matchesQuery = title.contains(searchQuery, ignoreCase = true) ||
                aliases.contains(searchQuery, ignoreCase = true)
            matchesFamily && matchesBand && matchesUse && matchesQuery
        }.groupBy { it.family }
        if (matches.isEmpty()) {
            Text(stringResource(R.string.handbook_no_results), modifier = Modifier.testTag("handbook-empty"))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                for (familyTitle in families.drop(1)) {
                    val members = matches[familyTitle] ?: continue
                    Column {
                        Text(
                            stringResource(familyTitle),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(bottom = 8.dp).semantics { heading() },
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            for (antenna in members) {
                                HandbookCatalogTile(antenna) { onOpenCard(antenna) }
                            }
                        }
                    }
                }
            }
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
                Text(stringResource(antenna.title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(antenna.summary), style = MaterialTheme.typography.bodyMedium)
            }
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
internal fun HandbookCardScreen(antenna: HandbookAntenna, onOpenCalculator: (() -> Unit)? = null) {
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
            contentScale = if (dipole) ContentScale.Crop else ContentScale.Fit,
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
                HandbookFacts(antenna)
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        when (antenna) {
                            HandbookAntenna.DIPOLE -> DipoleHandbookDetails()
                            HandbookAntenna.GROUND_PLANE -> GroundPlaneHandbookDetails()
                            HandbookAntenna.J_POLE -> JPoleHandbookDetails()
                            HandbookAntenna.SLIM_JIM -> SlimJimHandbookDetails()
                            HandbookAntenna.QUAD -> QuadHandbookDetails()
                            HandbookAntenna.DELTA -> DeltaHandbookDetails()
                            HandbookAntenna.HB9CV -> Hb9cvHandbookDetails()
                            HandbookAntenna.YAGI -> YagiHandbookDetails()
                            HandbookAntenna.INVERTED_V -> InvertedVHandbookDetails()
                            HandbookAntenna.MOXON -> MoxonHandbookDetails()
                            HandbookAntenna.HALO -> HaloHandbookDetails()
                            HandbookAntenna.TRAP -> TrapHandbookDetails()
                            HandbookAntenna.CANTENNA -> CantennaHandbookDetails()
                            HandbookAntenna.DISCONE -> DisconeHandbookDetails()
                            HandbookAntenna.FOLDED -> FoldedHandbookDetails()
                            HandbookAntenna.G5RV -> G5rvHandbookDetails()
                            HandbookAntenna.ZS6BKW -> Zs6bkwHandbookDetails()
                            HandbookAntenna.LPDA -> LpdaHandbookDetails()
                            HandbookAntenna.BICONICAL -> BiconicalHandbookDetails()
                            HandbookAntenna.T2FD -> T2fdHandbookDetails()
                            HandbookAntenna.RHOMBIC -> RhombicHandbookDetails()
                            HandbookAntenna.BEVERAGE -> BeverageHandbookDetails()
                            HandbookAntenna.SMALL_LOOP -> SmallLoopHandbookDetails()
                            HandbookAntenna.TURNSTILE -> TurnstileHandbookDetails()
                            HandbookAntenna.AXIAL_HELIX -> AxialHelixHandbookDetails()
                            HandbookAntenna.QUAGI -> QuagiHandbookDetails()
                            HandbookAntenna.DOUBLE_QUAD -> DoubleQuadHandbookDetails()
                            HandbookAntenna.DIRECTIONAL_DELTA -> DirectionalDeltaHandbookDetails()
                            HandbookAntenna.BIG_WHEEL -> BigWheelHandbookDetails()
                            HandbookAntenna.BATWING -> BatwingHandbookDetails()
                            HandbookAntenna.ALFORD -> AlfordHandbookDetails()
                            HandbookAntenna.MALTESE_CROSS -> MalteseCrossHandbookDetails()
                            HandbookAntenna.PAIRED_HELIX -> PairedHelixHandbookDetails()
                            HandbookAntenna.DL7QZ -> Dl7qzHandbookDetails()
                            HandbookAntenna.BOW_TIE -> BowTieHandbookDetails()
                            HandbookAntenna.ROD_FAN -> RodFanHandbookDetails()
                            HandbookAntenna.ANGLED_PLANAR -> AngledPlanarHandbookDetails()
                            HandbookAntenna.FLAT_REFLECTOR -> FlatReflectorHandbookDetails()
                            HandbookAntenna.STACKED_REFLECTOR -> StackedReflectorHandbookDetails()
                            HandbookAntenna.CORNER_REFLECTOR -> CornerReflectorHandbookDetails()
                            HandbookAntenna.LONG_BACKFIRE -> LongBackfireHandbookDetails()
                            HandbookAntenna.SHORT_BACKFIRE -> ShortBackfireHandbookDetails()
                            HandbookAntenna.PLANAR_SLOT -> PlanarSlotHandbookDetails()
                            HandbookAntenna.FOLDED_SLOT -> FoldedSlotHandbookDetails()
                            HandbookAntenna.CYLINDRICAL_SLOT -> CylindricalSlotHandbookDetails()
                            HandbookAntenna.CONTOUR_SLOT -> ContourSlotHandbookDetails()
                            HandbookAntenna.FIVE_EIGHTHS -> FiveEighthsHandbookDetails()
                            HandbookAntenna.VERTICAL_COLLINEAR -> VerticalCollinearHandbookDetails()
                            HandbookAntenna.DDRR -> DdrrHandbookDetails()
                        }
                    }
                }
            }
        }
        if (onOpenCalculator != null) {
            Button(onClick = onOpenCalculator, modifier = Modifier.fillMaxWidth().testTag("handbook-open-sizing")) {
                Text(stringResource(R.string.handbook_open_sizing))
            }
        }
        SelectionContainer {
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.references_title), style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() })
                    Text(stringResource(R.string.handbook_rothammel) + "\n" + stringResource(antenna.pages),
                        modifier = Modifier.testTag("handbook-book-source"))
                    HandbookSourceLink(antenna.wikipediaLabel, antenna.wikipediaUrl, "handbook-wikipedia")
                    when (antenna) {
                        HandbookAntenna.DIPOLE, HandbookAntenna.DL7QZ, HandbookAntenna.BOW_TIE,
                        HandbookAntenna.FLAT_REFLECTOR, HandbookAntenna.STACKED_REFLECTOR, HandbookAntenna.PLANAR_SLOT,
                        HandbookAntenna.VERTICAL_COLLINEAR -> Unit
                        HandbookAntenna.DDRR -> HandbookSourceLink(
                            R.string.handbook_ddrr_patent, DDRR_PATENT, "handbook-ddrr-patent",
                        )
                        HandbookAntenna.FIVE_EIGHTHS -> HandbookSourceLink(
                            R.string.handbook_five_eighths_cebik, FIVE_EIGHTHS_CEBIK, "handbook-five-eighths-cebik",
                        )
                        HandbookAntenna.CONTOUR_SLOT -> HandbookSourceLink(
                            R.string.handbook_contour_slot_patent, CONTOUR_SLOT_PATENT, "handbook-contour-slot-patent",
                        )
                        HandbookAntenna.CYLINDRICAL_SLOT -> {
                            HandbookSourceLink(R.string.handbook_cylindrical_slot_patent, CYLINDRICAL_SLOT_PATENT, "handbook-cylindrical-slot-patent")
                            HandbookSourceLink(R.string.handbook_cylindrical_slot_pattern, CYLINDRICAL_SLOT_PATTERN, "handbook-cylindrical-slot-pattern")
                        }
                        HandbookAntenna.FOLDED_SLOT -> HandbookSourceLink(
                            R.string.handbook_folded_slot_booker, FOLDED_SLOT_BOOKER, "handbook-folded-slot-booker",
                        )
                        HandbookAntenna.SHORT_BACKFIRE -> HandbookSourceLink(
                            R.string.handbook_short_backfire_patent, SHORT_BACKFIRE_PATENT, "handbook-short-backfire-patent",
                        )
                        HandbookAntenna.LONG_BACKFIRE -> HandbookSourceLink(
                            R.string.handbook_long_backfire_study, LONG_BACKFIRE_STUDY, "handbook-long-backfire-study",
                        )
                        HandbookAntenna.CORNER_REFLECTOR -> HandbookSourceLink(
                            R.string.handbook_corner_reflector_patent, CORNER_REFLECTOR_PATENT, "handbook-corner-reflector-patent",
                        )
                        HandbookAntenna.ANGLED_PLANAR -> HandbookSourceLink(
                            R.string.handbook_angled_planar_funkschau, ANGLED_PLANAR_FUNKSCHAU, "handbook-angled-planar-funkschau",
                        )
                        HandbookAntenna.ROD_FAN -> HandbookSourceLink(
                            R.string.handbook_rod_fan_practical_antennas, ROD_FAN_PRACTICAL, "handbook-rod-fan-practical",
                        )
                        HandbookAntenna.GROUND_PLANE ->
                            HandbookSourceLink(R.string.handbook_gp_nij, NIJ_ANTENNA_GUIDE, "handbook-nij")
                        HandbookAntenna.J_POLE -> {
                            HandbookSourceLink(R.string.handbook_jpole_huggins, J_POLE_HUGGINS, "handbook-jpole-huggins")
                            HandbookSourceLink(R.string.handbook_jpole_dbj, J_POLE_DBJ, "handbook-jpole-dbj")
                        }
                        HandbookAntenna.SLIM_JIM -> {
                            HandbookSourceLink(R.string.handbook_slim_jim_judd_vhf, SLIM_JIM_JUDD_VHF, "handbook-slim-jim-judd-vhf")
                            HandbookSourceLink(R.string.handbook_slim_jim_judd_hf, SLIM_JIM_JUDD_HF, "handbook-slim-jim-judd-hf")
                            HandbookSourceLink(R.string.handbook_slim_jim_du1anv, SLIM_JIM_DU1ANV_URL, "handbook-slim-jim-du1anv")
                            HandbookSourceLink(R.string.handbook_slim_jim_huggins, SLIM_JIM_KX4O_URL, "handbook-slim-jim-huggins")
                        }
                        HandbookAntenna.QUAD -> {
                            HandbookSourceLink(R.string.handbook_quad_cebik_layout, QUAD_CEBIK_LAYOUT, "handbook-quad-cebik-layout")
                            HandbookSourceLink(R.string.handbook_quad_cebik_matching, QUAD_CEBIK_MATCHING, "handbook-quad-cebik-matching")
                        }
                        HandbookAntenna.DELTA -> {
                            HandbookSourceLink(R.string.handbook_delta_cebik_cutting, DELTA_CEBIK_CUTTING, "handbook-delta-cebik-cutting")
                            HandbookSourceLink(R.string.handbook_delta_cebik_feed, DELTA_CEBIK_FEED, "handbook-delta-cebik-feed")
                        }
                        HandbookAntenna.HB9CV -> {
                            HandbookSourceLink(R.string.handbook_hb9cv_baumgartner, Hb9cvSource.BAUM.url, "handbook-hb9cv-baumgartner")
                            HandbookSourceLink(R.string.handbook_hb9cv_aerial, Hb9cvSource.AERIAL.url, "handbook-hb9cv-aerial")
                            HandbookSourceLink(R.string.handbook_hb9cv_cebik, Hb9cvSource.CEBIK.url, "handbook-hb9cv-cebik")
                        }
                        HandbookAntenna.YAGI -> {
                            HandbookSourceLink(R.string.handbook_yagi_original, YAGI_UDA_PAPER, "handbook-yagi-original")
                            HandbookSourceLink(R.string.handbook_yagi_r3udk, LIZAALERT_YAGI_URL, "handbook-yagi-r3udk")
                        }
                        HandbookAntenna.INVERTED_V -> {
                            HandbookSourceLink(R.string.handbook_inverted_cebik_slope, INVERTED_CEBIK_SLOPE, "handbook-inverted-slope")
                            HandbookSourceLink(R.string.handbook_inverted_cebik_patterns, INVERTED_CEBIK_PATTERNS, "handbook-inverted-patterns")
                        }
                        HandbookAntenna.MOXON -> {
                            HandbookSourceLink(R.string.handbook_moxon_cebik_review, MOXON_CEBIK_REVIEW, "handbook-moxon-review")
                            HandbookSourceLink(R.string.handbook_moxon_cebik_model, MoxonSource.METHOD.url, "handbook-moxon-model")
                            HandbookSourceLink(R.string.handbook_moxon_cebik_build, MoxonSource.CEBIK2M.url, "handbook-moxon-build")
                        }
                        HandbookAntenna.HALO -> {
                            HandbookSourceLink(R.string.handbook_halo_cebik, HALO_CEBIK, "handbook-halo-cebik")
                            HandbookSourceLink(R.string.handbook_halo_patent, HALO_PATENT, "handbook-halo-patent")
                            HandbookSourceLink(R.string.handbook_halo_cushcraft, HALO_CUSHCRAFT, "handbook-halo-cushcraft")
                        }
                        HandbookAntenna.TRAP ->
                            HandbookSourceLink(R.string.handbook_trap_original, TRAP_ORIGINAL, "handbook-trap-original")
                        HandbookAntenna.CANTENNA -> {
                            HandbookSourceLink(R.string.handbook_cantenna_mit, CantennaSource.MIT.url, "handbook-cantenna-mit")
                            HandbookSourceLink(R.string.handbook_cantenna_chang, CantennaSource.CHANGPUAK.url, "handbook-cantenna-chang")
                        }
                        HandbookAntenna.DISCONE -> {
                            HandbookSourceLink(R.string.handbook_discone_patent, DISCONE_PATENT, "handbook-discone-patent")
                            HandbookSourceLink(R.string.handbook_discone_research, DISCONE_RESEARCH, "handbook-discone-research")
                        }
                        HandbookAntenna.FOLDED -> {
                            HandbookSourceLink(R.string.handbook_folded_cebik, FOLDED_CEBIK, "handbook-folded-cebik")
                            HandbookSourceLink(R.string.handbook_folded_nist, FOLDED_NIST, "handbook-folded-nist")
                        }
                        HandbookAntenna.G5RV -> {
                            HandbookSourceLink(R.string.handbook_g5rv_varney, G5RV_VARNEY, "handbook-g5rv-varney")
                            HandbookSourceLink(R.string.handbook_g5rv_cebik, G5RV_CEBIK, "handbook-g5rv-cebik")
                        }
                        HandbookAntenna.ZS6BKW -> {
                            HandbookSourceLink(R.string.handbook_zs6bkw_austin, ZS6BKW_AUSTIN, "handbook-zs6bkw-austin")
                            HandbookSourceLink(R.string.handbook_zs6bkw_cebik, ZS6BKW_CEBIK, "handbook-zs6bkw-cebik")
                        }
                        HandbookAntenna.LPDA -> {
                            HandbookSourceLink(R.string.handbook_lpda_carrel, LPDA_CARREL, "handbook-lpda-carrel")
                            HandbookSourceLink(R.string.handbook_lpda_isbell, LPDA_ISBELL, "handbook-lpda-isbell")
                        }
                        HandbookAntenna.BICONICAL -> {
                            HandbookSourceLink(R.string.handbook_biconical_ets, BICONICAL_ETS, "handbook-biconical-ets")
                            HandbookSourceLink(R.string.handbook_biconical_nist, BICONICAL_NIST, "handbook-biconical-nist")
                        }
                        HandbookAntenna.T2FD -> {
                            HandbookSourceLink(R.string.handbook_t2fd_countryman, T2FD_COUNTRYMAN, "handbook-t2fd-countryman")
                            HandbookSourceLink(R.string.handbook_t2fd_cebik, T2FD_CEBIK, "handbook-t2fd-cebik")
                        }
                        HandbookAntenna.RHOMBIC -> {
                            HandbookSourceLink(R.string.handbook_rhombic_bell, RHOMBIC_BELL, "handbook-rhombic-bell")
                            HandbookSourceLink(R.string.handbook_rhombic_cebik, RHOMBIC_CEBIK, "handbook-rhombic-cebik")
                        }
                        HandbookAntenna.BEVERAGE -> {
                            HandbookSourceLink(R.string.handbook_beverage_paper, BEVERAGE_PAPER, "handbook-beverage-paper")
                            HandbookSourceLink(R.string.handbook_beverage_w8ji, BEVERAGE_W8JI, "handbook-beverage-w8ji")
                        }
                        HandbookAntenna.SMALL_LOOP -> {
                            HandbookSourceLink(R.string.handbook_small_loop_aa5tb, SMALL_LOOP_AA5TB, "handbook-small-loop-aa5tb")
                            HandbookSourceLink(R.string.handbook_small_loop_vk5br, SMALL_LOOP_VK5BR, "handbook-small-loop-vk5br")
                        }
                        HandbookAntenna.TURNSTILE -> {
                            HandbookSourceLink(R.string.handbook_turnstile_brown, TURNSTILE_BROWN, "handbook-turnstile-brown")
                            HandbookSourceLink(R.string.handbook_turnstile_mathworks, TURNSTILE_MATHWORKS, "handbook-turnstile-mathworks")
                        }
                        HandbookAntenna.PAIRED_HELIX -> HandbookSourceLink(
                            R.string.handbook_paired_helix_broadcast, PAIRED_HELIX_BROADCAST, "handbook-paired-helix-broadcast",
                        )
                        HandbookAntenna.MALTESE_CROSS -> {
                            HandbookSourceLink(R.string.handbook_maltese_cross_patent, MALTESE_CROSS_PATENT, "handbook-maltese-cross-patent")
                            HandbookSourceLink(R.string.handbook_maltese_cross_taylor, MALTESE_CROSS_TAYLOR, "handbook-maltese-cross-taylor")
                        }
                        HandbookAntenna.ALFORD -> {
                            HandbookSourceLink(R.string.handbook_alford_patent, ALFORD_PATENT, "handbook-alford-patent")
                            HandbookSourceLink(R.string.handbook_alford_original_paper, ALFORD_ORIGINAL_PAPER, "handbook-alford-original-paper")
                        }
                        HandbookAntenna.BATWING -> {
                            HandbookSourceLink(R.string.handbook_batwing_masters_rca, BATWING_MASTERS_RCA, "handbook-batwing-masters-rca")
                            HandbookSourceLink(R.string.handbook_batwing_patent, BATWING_PATENT, "handbook-batwing-patent")
                        }
                        HandbookAntenna.BIG_WHEEL -> {
                            HandbookSourceLink(R.string.handbook_big_wheel_original_qst, BIG_WHEEL_ORIGINAL_QST, "handbook-big-wheel-original-qst")
                            HandbookSourceLink(R.string.handbook_big_wheel_cebik, BIG_WHEEL_CEBIK, "handbook-big-wheel-cebik")
                        }
                        HandbookAntenna.DIRECTIONAL_DELTA -> HandbookSourceLink(
                            R.string.handbook_directional_delta_habig_qst, DIRECTIONAL_DELTA_HABIG_QST, "handbook-directional-delta-habig-qst",
                        )
                        HandbookAntenna.DOUBLE_QUAD -> HandbookSourceLink(
                            R.string.handbook_double_quad_cebik, DOUBLE_QUAD_CEBIK, "handbook-double-quad-cebik",
                        )
                        HandbookAntenna.QUAGI -> {
                            HandbookSourceLink(R.string.handbook_quagi_overbeck_qst, QUAGI_OVERBECK_QST, "handbook-quagi-overbeck-qst")
                            HandbookSourceLink(R.string.handbook_quagi_overbeck_retrospective, QUAGI_OVERBECK_RETROSPECTIVE, "handbook-quagi-overbeck-retrospective")
                        }
                        HandbookAntenna.AXIAL_HELIX -> {
                            HandbookSourceLink(R.string.handbook_axial_helix_kraus, AXIAL_HELIX_KRAUS, "handbook-axial-helix-kraus")
                            HandbookSourceLink(R.string.handbook_axial_helix_cebik, AXIAL_HELIX_CEBIK, "handbook-axial-helix-cebik")
                        }
                    }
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
private fun HandbookFacts(antenna: HandbookAntenna) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(antenna.scenarios))
            HandbookSection(R.string.handbook_frequencies) {
                Text(stringResource(antenna.frequencies))
            }
            Text(stringResource(R.string.handbook_advantages) + " " +
                stringResource(antenna.advantages))
            Text(stringResource(R.string.handbook_drawbacks) + " " +
                stringResource(antenna.drawbacks))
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
        HandbookBidirectionalPattern()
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
        VerticalAzimuthPattern()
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
private fun JPoleHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        val conductor = MaterialTheme.colorScheme.primary
        val contact = MaterialTheme.colorScheme.tertiary
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val left = center.x - 15.dp.toPx()
            val right = center.x + 15.dp.toPx()
            val top = size.height * .10f
            val bottom = size.height * .90f
            val feedY = size.height * .78f
            val wire = 3.dp.toPx()
            drawLine(conductor, Offset(left, top), Offset(left, bottom), wire)
            drawLine(conductor, Offset(left, bottom), Offset(right, bottom), wire)
            drawLine(conductor, Offset(right, bottom), Offset(right, top + (bottom - top) * 2f / 3f), wire)
            drawCircle(contact, 4.dp.toPx(), Offset(left, feedY))
            drawCircle(contact, 4.dp.toPx(), Offset(right, feedY))
        }
        Text(stringResource(R.string.handbook_jpole_geometry))
        Text(stringResource(R.string.handbook_jpole_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_jpole_dims))
        Text(stringResource(R.string.handbook_jpole_example))
        Text(stringResource(R.string.handbook_jpole_shortening))
    }
    HandbookSection(R.string.handbook_pattern) {
        VerticalAzimuthPattern()
        Text(stringResource(R.string.handbook_jpole_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_jpole_step_one))
        Text("2. " + stringResource(R.string.handbook_jpole_step_two))
        Text("3. " + stringResource(R.string.handbook_jpole_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_jpole_limits))
        Text(stringResource(R.string.handbook_jpole_practical))
    }
}

@Composable
private fun SlimJimHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        val conductor = MaterialTheme.colorScheme.primary
        val contact = MaterialTheme.colorScheme.tertiary
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val left = center.x - 15.dp.toPx()
            val right = center.x + 15.dp.toPx()
            val top = size.height * .10f
            val bottom = size.height * .90f
            val wire = 3.dp.toPx()
            val feed = size.height * .79f
            val layout = Path().apply {
                moveTo(right, size.height * .59f)
                lineTo(right, top)
                lineTo(left, top)
                lineTo(left, bottom)
                lineTo(right, bottom)
                lineTo(right, size.height * .69f)
            }
            drawPath(layout, conductor, style = Stroke(wire))
            drawCircle(contact, 4.dp.toPx(), Offset(left, feed))
            drawCircle(contact, 4.dp.toPx(), Offset(right, feed))
        }
        Text(stringResource(R.string.handbook_slim_jim_geometry))
        Text(stringResource(R.string.handbook_slim_jim_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_slim_jim_original))
        Text(stringResource(R.string.handbook_slim_jim_example))
        Text(stringResource(R.string.handbook_slim_jim_dimensions))
    }
    HandbookSection(R.string.handbook_pattern) {
        VerticalAzimuthPattern()
        Text(stringResource(R.string.handbook_slim_jim_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_slim_jim_step_one))
        Text("2. " + stringResource(R.string.handbook_slim_jim_step_two))
        Text("3. " + stringResource(R.string.handbook_slim_jim_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_slim_jim_limits))
        Text(stringResource(R.string.handbook_slim_jim_practical))
    }
}

@Composable
private fun QuadHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        val conductor = MaterialTheme.colorScheme.primary
        val contact = MaterialTheme.colorScheme.tertiary
        val feedline = MaterialTheme.colorScheme.outline
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val halfSide = minOf(size.width * .38f, size.height * .34f)
            val left = center.x - halfSide
            val right = center.x + halfSide
            val top = center.y - halfSide
            val bottom = center.y + halfSide
            val gap = 5.dp.toPx()
            val layout = Path().apply {
                moveTo(center.x - gap, bottom)
                lineTo(left, bottom)
                lineTo(left, top)
                lineTo(right, top)
                lineTo(right, bottom)
                lineTo(center.x + gap, bottom)
            }
            drawPath(layout, conductor, style = Stroke(3.dp.toPx()))
            drawLine(feedline, Offset(center.x, bottom), Offset(center.x, size.height - 2.dp.toPx()))
            drawCircle(contact, 3.dp.toPx(), Offset(center.x, bottom))
        }
        Text(stringResource(R.string.handbook_quad_geometry))
        Text(stringResource(R.string.handbook_quad_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_quad_dimensions))
        Text(stringResource(R.string.handbook_quad_example))
        Text(stringResource(R.string.handbook_quad_book_dimensions))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookBidirectionalPattern(showLoopPlane = true)
        Text(stringResource(R.string.handbook_quad_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_quad_step_one))
        Text("2. " + stringResource(R.string.handbook_quad_step_two))
        Text("3. " + stringResource(R.string.handbook_quad_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_quad_limits))
        Text(stringResource(R.string.handbook_quad_practical))
    }
}

@Composable
private fun DeltaHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        DeltaFeedDiagram(sideFeed = false)
        Text(stringResource(R.string.handbook_delta_geometry))
        DeltaFeedDiagram(sideFeed = true)
        Text(stringResource(R.string.handbook_delta_geometry_side))
        Text(stringResource(R.string.handbook_delta_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_delta_dimensions))
        Text(stringResource(R.string.handbook_delta_example))
        Text(stringResource(R.string.handbook_delta_book_dimensions))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookBidirectionalPattern(showLoopPlane = true)
        Text(stringResource(R.string.handbook_delta_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_delta_step_one))
        Text("2. " + stringResource(R.string.handbook_delta_step_two))
        Text("3. " + stringResource(R.string.handbook_delta_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_delta_limits))
        Text(stringResource(R.string.handbook_delta_practical))
    }
}

@Composable
private fun DeltaFeedDiagram(sideFeed: Boolean) {
    val conductor = MaterialTheme.colorScheme.primary
    val contact = MaterialTheme.colorScheme.tertiary
    val feedline = MaterialTheme.colorScheme.outline
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        val halfBase = minOf(size.width * .37f, size.height * .40f)
        val height = halfBase * kotlin.math.sqrt(3f)
        val top = Offset(center.x, center.y - height / 2)
        val left = Offset(center.x - halfBase, center.y + height / 2)
        val right = Offset(center.x + halfBase, left.y)
        val feed = if (sideFeed) top + (left - top) * .75f else (left + right) / 2f
        val gap = if (sideFeed) (left - top) * (5.dp.toPx() / (2 * halfBase)) else Offset(5.dp.toPx(), 0f)
        val layout = Path().apply {
            if (sideFeed) {
                moveTo(feed.x - gap.x, feed.y - gap.y)
                lineTo(top.x, top.y)
                lineTo(right.x, right.y)
                lineTo(left.x, left.y)
                lineTo(feed.x + gap.x, feed.y + gap.y)
            } else {
                moveTo(feed.x - gap.x, feed.y)
                lineTo(left.x, left.y)
                lineTo(top.x, top.y)
                lineTo(right.x, right.y)
                lineTo(feed.x + gap.x, feed.y)
            }
        }
        val cableEnd = if (sideFeed) feed + Offset(-18.dp.toPx(), 16.dp.toPx())
            else Offset(feed.x, size.height - 2.dp.toPx())
        drawPath(layout, conductor, style = Stroke(3.dp.toPx()))
        drawLine(feedline, feed, cableEnd)
        drawCircle(contact, 3.dp.toPx(), feed)
    }
}

@Composable
private fun Hb9cvHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        val conductor = MaterialTheme.colorScheme.primary
        val phaseLine = MaterialTheme.colorScheme.tertiary
        val boom = MaterialTheme.colorScheme.outline
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val frontY = size.height * .29f
            val rearY = size.height * .80f
            val halfRear = size.width * .36f
            val halfFront = halfRear * .85f
            val frontTap = Offset(center.x - halfRear * .28f, frontY)
            val rearTap = Offset(center.x + halfRear * .28f, rearY)
            val middleGap = 7.dp.toPx()
            drawLine(boom, Offset(center.x, frontY - middleGap), Offset(center.x, rearY + middleGap))
            drawLine(conductor, Offset(center.x - halfFront, frontY), Offset(center.x + halfFront, frontY), 3.dp.toPx())
            drawLine(conductor, Offset(center.x - halfRear, rearY), Offset(center.x + halfRear, rearY), 3.dp.toPx())
            val phasing = Path().apply {
                moveTo(frontTap.x, frontTap.y)
                lineTo(frontTap.x, frontTap.y + middleGap)
                lineTo(center.x - middleGap, frontTap.y + middleGap)
                lineTo(center.x + middleGap, rearTap.y - middleGap)
                lineTo(rearTap.x, rearTap.y - middleGap)
                lineTo(rearTap.x, rearTap.y)
            }
            drawPath(phasing, phaseLine, style = Stroke(2.dp.toPx()))
            drawCircle(phaseLine, 3.dp.toPx(), frontTap)
            drawCircle(phaseLine, 3.dp.toPx(), rearTap)
            val arrowTip = Offset(center.x, size.height * .06f)
            val arrowBase = Offset(center.x, size.height * .18f)
            val arm = 4.dp.toPx()
            drawLine(conductor, arrowBase, arrowTip, 2.dp.toPx())
            drawLine(conductor, arrowTip, arrowTip + Offset(-arm, arm), 2.dp.toPx())
            drawLine(conductor, arrowTip, arrowTip + Offset(arm, arm), 2.dp.toPx())
        }
        Text(stringResource(R.string.handbook_hb9cv_geometry))
        Text(stringResource(R.string.handbook_hb9cv_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_hb9cv_two_meter))
        Text(stringResource(R.string.handbook_hb9cv_seventy_centimeter))
        Text(stringResource(R.string.handbook_hb9cv_example))
    }
    HandbookSection(R.string.handbook_pattern) {
        ForwardAzimuthPattern()
        Text(stringResource(R.string.handbook_hb9cv_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_hb9cv_step_one))
        Text("2. " + stringResource(R.string.handbook_hb9cv_step_two))
        Text("3. " + stringResource(R.string.handbook_hb9cv_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_hb9cv_limits))
        Text(stringResource(R.string.handbook_hb9cv_practical))
    }
}

@Composable
private fun YagiHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        val conductor = MaterialTheme.colorScheme.primary
        val boom = MaterialTheme.colorScheme.outline
        val contact = MaterialTheme.colorScheme.tertiary
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val half = size.height * .39f
            val left = size.width * .18f
            val right = size.width * .69f
            val arrowTip = Offset(size.width * .94f, center.y)
            val arrowBase = Offset(size.width * .79f, center.y)
            val reflector = Offset(left, center.y)
            val director = Offset(right, center.y)
            drawLine(boom, Offset(size.width * .07f, center.y), arrowBase)
            drawLine(conductor, reflector - Offset(0f, half), reflector + Offset(0f, half), 3.dp.toPx())
            drawLine(conductor, director - Offset(0f, half * .76f), director + Offset(0f, half * .76f), 3.dp.toPx())
            val gap = 5.dp.toPx()
            val driven = half * .88f
            drawLine(conductor, center - Offset(0f, driven), center - Offset(0f, gap), 3.dp.toPx())
            drawLine(conductor, center + Offset(0f, gap), center + Offset(0f, driven), 3.dp.toPx())
            drawCircle(contact, 3.dp.toPx(), center)
            val arm = 6.dp.toPx()
            drawLine(conductor, arrowBase, arrowTip, 2.dp.toPx())
            drawLine(conductor, arrowTip, arrowTip + Offset(-arm, -arm), 2.dp.toPx())
            drawLine(conductor, arrowTip, arrowTip + Offset(-arm, arm), 2.dp.toPx())
        }
        Text(stringResource(R.string.handbook_yagi_geometry))
        Text(stringResource(R.string.handbook_yagi_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_yagi_dimensions))
        Text(stringResource(R.string.handbook_yagi_folded_example))
        Text(stringResource(R.string.handbook_yagi_r3udk_example))
    }
    HandbookSection(R.string.handbook_pattern) {
        ForwardAzimuthPattern()
        Text(stringResource(R.string.handbook_yagi_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_yagi_step_one))
        Text("2. " + stringResource(R.string.handbook_yagi_step_two))
        Text("3. " + stringResource(R.string.handbook_yagi_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_yagi_limits))
        Text(stringResource(R.string.handbook_yagi_practical))
    }
}

@Composable
private fun InvertedVHandbookDetails() {
    val conductor = MaterialTheme.colorScheme.primary
    val guide = MaterialTheme.colorScheme.outline
    val feed = MaterialTheme.colorScheme.tertiary
    HandbookSection(R.string.handbook_layout) {
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val apex = Offset(center.x, size.height * .20f)
            val rise = minOf(size.height * .43f, size.width * .16f)
            val run = rise * 1.732f
            val left = apex + Offset(-run, rise)
            val right = apex + Offset(run, rise)
            val spanOffset = Offset(0f, size.height * .18f)
            drawLine(guide, left, left + spanOffset)
            drawLine(guide, right, right + spanOffset)
            drawLine(guide, left + spanOffset, right + spanOffset)
            drawLine(guide, apex, Offset(apex.x, size.height * .89f))
            val radius = rise * .57f
            drawArc(guide, 30f, 120f, false,
                topLeft = apex - Offset(radius, radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(1.dp.toPx()))
            drawLine(conductor, left, apex, 3.dp.toPx())
            drawLine(conductor, apex, right, 3.dp.toPx())
            drawCircle(feed, 3.dp.toPx(), apex)
        }
        Text(stringResource(R.string.handbook_inverted_geometry))
        Text(stringResource(R.string.handbook_inverted_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_inverted_formula))
        Text(stringResource(R.string.handbook_inverted_example))
        Text(stringResource(R.string.handbook_inverted_angle))
    }
    HandbookSection(R.string.handbook_pattern) {
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val horizontal = minOf(size.width * .24f, 80.dp.toPx())
            val vertical = size.height * .40f
            drawLine(guide, center - Offset(horizontal, 0f), center + Offset(horizontal, 0f))
            drawLine(guide, center - Offset(0f, vertical), center + Offset(0f, vertical))
            val halfWire = horizontal * .50f
            drawLine(conductor, center - Offset(halfWire, 0f), center + Offset(halfWire, 0f), 2.dp.toPx())
            val lobe = horizontal * .69f
            val waist = lobe * .54f
            val path = Path().apply {
                moveTo(center.x, center.y - vertical)
                cubicTo(center.x + lobe, center.y - vertical, center.x + lobe, center.y - vertical * .25f, center.x + waist, center.y)
                cubicTo(center.x + lobe, center.y + vertical * .25f, center.x + lobe, center.y + vertical, center.x, center.y + vertical)
                cubicTo(center.x - lobe, center.y + vertical, center.x - lobe, center.y + vertical * .25f, center.x - waist, center.y)
                cubicTo(center.x - lobe, center.y - vertical * .25f, center.x - lobe, center.y - vertical, center.x, center.y - vertical)
                close()
            }
            drawPath(path, conductor, style = Stroke(2.dp.toPx()))
        }
        Text(stringResource(R.string.handbook_inverted_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_inverted_step_one))
        Text("2. " + stringResource(R.string.handbook_inverted_step_two))
        Text("3. " + stringResource(R.string.handbook_inverted_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_inverted_limits))
        Text(stringResource(R.string.handbook_inverted_practical))
    }
}

@Composable
private fun MoxonHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        MoxonHandbookDiagram()
        Text(stringResource(R.string.handbook_moxon_geometry))
        Text(stringResource(R.string.handbook_moxon_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_moxon_dimensions))
        Text(stringResource(R.string.handbook_moxon_example))
        Text(stringResource(R.string.handbook_moxon_material))
    }
    HandbookSection(R.string.handbook_pattern) {
        ForwardAzimuthPattern()
        Text(stringResource(R.string.handbook_moxon_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_moxon_step_one))
        Text("2. " + stringResource(R.string.handbook_moxon_step_two))
        Text("3. " + stringResource(R.string.handbook_moxon_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_moxon_limits))
        Text(stringResource(R.string.handbook_moxon_practical))
    }
}

@Composable
private fun MoxonHandbookDiagram() {
    val conductor = MaterialTheme.colorScheme.primary
    val guide = MaterialTheme.colorScheme.outline
    val feed = MaterialTheme.colorScheme.tertiary
    val labelColor = MaterialTheme.colorScheme.onSurface
    val textMeasurer = rememberTextMeasurer()
    val paths = remember {
        val wire = PathParser().parsePathString("M156 29H72v18m92-18h84v18M72 58v33h176V58M160 17V4m-5 5 5-5 5 5").toPath()
        val marks = PathParser().parsePathString(
            "M72 17h176M72 14v6M248 14v6M61 29v62M57 29h8M57 47h8M57 58h8M57 91h8M262 29v62M258 29h8M258 91h8",
        ).toPath()
        wire to marks
    }
    val labels = listOf(
        "A" to Offset(128f, 0f), "B" to Offset(36f, 22f), "C" to Offset(36f, 43f),
        "D" to Offset(36f, 65f), "E" to Offset(271f, 49f),
    )
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        val factor = minOf(size.width / 320f, size.height / 110f)
        val origin = Offset((size.width - 320f * factor) / 2f, (size.height - 110f * factor) / 2f)
        withTransform({
            translate(origin.x, origin.y)
            scale(factor, factor, Offset.Zero)
        }) {
            drawPath(paths.first, conductor, style = Stroke(3f))
            drawPath(paths.second, guide, style = Stroke(1.5f))
            drawCircle(feed, 4f, Offset(160f, 29f))
        }
        for ((mark, position) in labels) {
            val label = textMeasurer.measure(mark, TextStyle(color = labelColor, fontSize = 11.sp))
            drawText(label, topLeft = origin + position * factor)
        }
    }
}

@Composable
private fun HaloHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HaloHandbookGeometry()
        Text(stringResource(R.string.handbook_halo_geometry))
        HaloDiagram(HaloDiagramType.GAMMA)
        Text(stringResource(R.string.handbook_halo_gamma))
        Text(stringResource(R.string.handbook_halo_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_halo_dimensions))
        Text(stringResource(R.string.handbook_halo_example))
        Text(stringResource(R.string.handbook_halo_material))
    }
    HandbookSection(R.string.handbook_pattern) {
        val axis = MaterialTheme.colorScheme.outline
        val curve = MaterialTheme.colorScheme.primary
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val vertical = minOf(size.height * .37f, size.width * .29f)
            val horizontal = vertical * 1.35f
            drawLine(axis, center - Offset(horizontal * 1.26f, 0f), center + Offset(horizontal * 1.26f, 0f))
            drawLine(axis, center - Offset(0f, vertical * 1.21f), center + Offset(0f, vertical * 1.21f))
            drawOval(curve, center - Offset(horizontal, vertical), Size(horizontal * 2, vertical * 2),
                style = Stroke(2.dp.toPx()))
        }
        Text(stringResource(R.string.handbook_halo_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_halo_step_one))
        Text("2. " + stringResource(R.string.handbook_halo_step_two))
        Text("3. " + stringResource(R.string.handbook_halo_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_halo_limits))
        Text(stringResource(R.string.handbook_halo_practical))
    }
}

@Composable
private fun HaloHandbookGeometry() {
    val wire = MaterialTheme.colorScheme.primary
    val feed = MaterialTheme.colorScheme.tertiary
    val guide = MaterialTheme.colorScheme.outline
    val labels = rememberTextMeasurer()
    val labelStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
    val contours = remember {
        PathParser().parsePathString("M67 23a33 33 0 1 0 12 0M237 22h-28v66h66V22h-28").toPath()
    }
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        val factor = minOf(size.width / 320f, size.height / 110f)
        val origin = Offset((size.width - 320f * factor) / 2f, (size.height - 110f * factor) / 2f)
        withTransform({
            translate(origin.x, origin.y)
            scale(factor, factor, Offset.Zero)
        }) {
            drawPath(contours, wire, style = Stroke(3f))
            drawCircle(feed, 4f, Offset(73f, 88f))
            drawCircle(feed, 4f, Offset(242f, 88f))
            drawLine(guide, Offset(67f, 17f), Offset(79f, 17f), 1.5f)
            drawLine(guide, Offset(237f, 17f), Offset(247f, 17f), 1.5f)
        }
        val mark = labels.measure("g", labelStyle)
        drawText(mark, topLeft = origin + Offset(73f, 12f) * factor - Offset(mark.size.width / 2f, mark.size.height / 2f))
        drawText(mark, topLeft = origin + Offset(242f, 12f) * factor - Offset(mark.size.width / 2f, mark.size.height / 2f))
    }
}

@Composable
private fun DdrrHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_ddrr_layout)
        Text(stringResource(R.string.handbook_ddrr_geometry))
        HandbookVectorDiagram(R.drawable.handbook_ddrr_connections)
        Text(stringResource(R.string.handbook_ddrr_connections))
        Text(stringResource(R.string.handbook_ddrr_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_ddrr_dimensions))
        Text(stringResource(R.string.handbook_ddrr_example))
        Text(stringResource(R.string.handbook_ddrr_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_ddrr_step_one))
        Text("2. " + stringResource(R.string.handbook_ddrr_step_two))
        Text("3. " + stringResource(R.string.handbook_ddrr_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_ddrr_limits))
        Text(stringResource(R.string.handbook_ddrr_practical))
    }
}

@Composable
private fun VerticalCollinearHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_vertical_collinear_layout)
        Text(stringResource(R.string.handbook_vertical_collinear_geometry))
        HandbookVectorDiagram(R.drawable.handbook_vertical_collinear_connections)
        Text(stringResource(R.string.handbook_vertical_collinear_connections))
        Text(stringResource(R.string.handbook_vertical_collinear_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_vertical_collinear_dimensions))
        Text(stringResource(R.string.handbook_vertical_collinear_example))
        Text(stringResource(R.string.handbook_vertical_collinear_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_vertical_collinear_step_one))
        Text("2. " + stringResource(R.string.handbook_vertical_collinear_step_two))
        Text("3. " + stringResource(R.string.handbook_vertical_collinear_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_vertical_collinear_limits))
        Text(stringResource(R.string.handbook_vertical_collinear_practical))
    }
}

@Composable
private fun FiveEighthsHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_five_eighths_layout)
        Text(stringResource(R.string.handbook_five_eighths_geometry))
        HandbookVectorDiagram(R.drawable.handbook_five_eighths_connections)
        Text(stringResource(R.string.handbook_five_eighths_connections))
        Text(stringResource(R.string.handbook_five_eighths_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_five_eighths_dimensions))
        Text(stringResource(R.string.handbook_five_eighths_example))
        Text(stringResource(R.string.handbook_five_eighths_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_five_eighths_step_one))
        Text("2. " + stringResource(R.string.handbook_five_eighths_step_two))
        Text("3. " + stringResource(R.string.handbook_five_eighths_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_five_eighths_limits))
        Text(stringResource(R.string.handbook_five_eighths_practical))
    }
}

@Composable
private fun ContourSlotHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_contour_slot_layout)
        Text(stringResource(R.string.handbook_contour_slot_geometry))
        HandbookVectorDiagram(R.drawable.handbook_contour_slot_connections)
        Text(stringResource(R.string.handbook_contour_slot_connections))
        Text(stringResource(R.string.handbook_contour_slot_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_contour_slot_dimensions))
        Text(stringResource(R.string.handbook_contour_slot_example))
        Text(stringResource(R.string.handbook_contour_slot_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_contour_slot_step_one))
        Text("2. " + stringResource(R.string.handbook_contour_slot_step_two))
        Text("3. " + stringResource(R.string.handbook_contour_slot_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_contour_slot_limits))
        Text(stringResource(R.string.handbook_contour_slot_practical))
    }
}

@Composable
private fun CylindricalSlotHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_cylindrical_slot_layout)
        Text(stringResource(R.string.handbook_cylindrical_slot_geometry))
        HandbookVectorDiagram(R.drawable.handbook_cylindrical_slot_connections)
        Text(stringResource(R.string.handbook_cylindrical_slot_connections))
        Text(stringResource(R.string.handbook_cylindrical_slot_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_cylindrical_slot_dimensions))
        Text(stringResource(R.string.handbook_cylindrical_slot_example))
        Text(stringResource(R.string.handbook_cylindrical_slot_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_cylindrical_slot_step_one))
        Text("2. " + stringResource(R.string.handbook_cylindrical_slot_step_two))
        Text("3. " + stringResource(R.string.handbook_cylindrical_slot_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_cylindrical_slot_limits))
        Text(stringResource(R.string.handbook_cylindrical_slot_practical))
    }
}

@Composable
private fun FoldedSlotHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_folded_slot_layout)
        Text(stringResource(R.string.handbook_folded_slot_geometry))
        HandbookVectorDiagram(R.drawable.handbook_folded_slot_connections)
        Text(stringResource(R.string.handbook_folded_slot_connections))
        Text(stringResource(R.string.handbook_folded_slot_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_folded_slot_dimensions))
        Text(stringResource(R.string.handbook_folded_slot_example))
        Text(stringResource(R.string.handbook_folded_slot_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_folded_slot_step_one))
        Text("2. " + stringResource(R.string.handbook_folded_slot_step_two))
        Text("3. " + stringResource(R.string.handbook_folded_slot_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_folded_slot_limits))
        Text(stringResource(R.string.handbook_folded_slot_practical))
    }
}

@Composable
private fun PlanarSlotHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_planar_slot_layout)
        Text(stringResource(R.string.handbook_planar_slot_geometry))
        HandbookVectorDiagram(R.drawable.handbook_planar_slot_connections)
        Text(stringResource(R.string.handbook_planar_slot_connections))
        Text(stringResource(R.string.handbook_planar_slot_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_planar_slot_dimensions))
        Text(stringResource(R.string.handbook_planar_slot_example))
        Text(stringResource(R.string.handbook_planar_slot_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_planar_slot_step_one))
        Text("2. " + stringResource(R.string.handbook_planar_slot_step_two))
        Text("3. " + stringResource(R.string.handbook_planar_slot_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_planar_slot_limits))
        Text(stringResource(R.string.handbook_planar_slot_practical))
    }
}

@Composable
private fun ShortBackfireHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_short_backfire_layout)
        Text(stringResource(R.string.handbook_short_backfire_geometry))
        HandbookVectorDiagram(R.drawable.handbook_short_backfire_connections)
        Text(stringResource(R.string.handbook_short_backfire_connections))
        Text(stringResource(R.string.handbook_short_backfire_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_short_backfire_dimensions))
        Text(stringResource(R.string.handbook_short_backfire_example))
        Text(stringResource(R.string.handbook_short_backfire_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_short_backfire_step_one))
        Text("2. " + stringResource(R.string.handbook_short_backfire_step_two))
        Text("3. " + stringResource(R.string.handbook_short_backfire_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_short_backfire_limits))
        Text(stringResource(R.string.handbook_short_backfire_practical))
    }
}

@Composable
private fun LongBackfireHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_long_backfire_layout)
        Text(stringResource(R.string.handbook_long_backfire_geometry))
        HandbookVectorDiagram(R.drawable.handbook_long_backfire_connections)
        Text(stringResource(R.string.handbook_long_backfire_connections))
        Text(stringResource(R.string.handbook_long_backfire_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_long_backfire_dimensions))
        Text(stringResource(R.string.handbook_long_backfire_example))
        Text(stringResource(R.string.handbook_long_backfire_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_long_backfire_step_one))
        Text("2. " + stringResource(R.string.handbook_long_backfire_step_two))
        Text("3. " + stringResource(R.string.handbook_long_backfire_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_long_backfire_limits))
        Text(stringResource(R.string.handbook_long_backfire_practical))
    }
}

@Composable
private fun CornerReflectorHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_corner_reflector_layout)
        Text(stringResource(R.string.handbook_corner_reflector_geometry))
        HandbookVectorDiagram(R.drawable.handbook_corner_reflector_connections)
        Text(stringResource(R.string.handbook_corner_reflector_connections))
        Text(stringResource(R.string.handbook_corner_reflector_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_corner_reflector_dimensions))
        Text(stringResource(R.string.handbook_corner_reflector_example))
        Text(stringResource(R.string.handbook_corner_reflector_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_corner_reflector_step_one))
        Text("2. " + stringResource(R.string.handbook_corner_reflector_step_two))
        Text("3. " + stringResource(R.string.handbook_corner_reflector_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_corner_reflector_limits))
        Text(stringResource(R.string.handbook_corner_reflector_practical))
    }
}

@Composable
private fun StackedReflectorHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_stacked_reflector_layout)
        Text(stringResource(R.string.handbook_stacked_reflector_geometry))
        HandbookVectorDiagram(R.drawable.handbook_stacked_reflector_connections)
        Text(stringResource(R.string.handbook_stacked_reflector_connections))
        Text(stringResource(R.string.handbook_stacked_reflector_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_stacked_reflector_dimensions))
        Text(stringResource(R.string.handbook_stacked_reflector_example))
        Text(stringResource(R.string.handbook_stacked_reflector_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_stacked_reflector_step_one))
        Text("2. " + stringResource(R.string.handbook_stacked_reflector_step_two))
        Text("3. " + stringResource(R.string.handbook_stacked_reflector_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_stacked_reflector_limits))
        Text(stringResource(R.string.handbook_stacked_reflector_practical))
    }
}

@Composable
private fun FlatReflectorHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_flat_reflector_layout)
        Text(stringResource(R.string.handbook_flat_reflector_geometry))
        HandbookVectorDiagram(R.drawable.handbook_flat_reflector_connections)
        Text(stringResource(R.string.handbook_flat_reflector_connections))
        Text(stringResource(R.string.handbook_flat_reflector_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_flat_reflector_dimensions))
        Text(stringResource(R.string.handbook_flat_reflector_example))
        Text(stringResource(R.string.handbook_flat_reflector_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_flat_reflector_step_one))
        Text("2. " + stringResource(R.string.handbook_flat_reflector_step_two))
        Text("3. " + stringResource(R.string.handbook_flat_reflector_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_flat_reflector_limits))
        Text(stringResource(R.string.handbook_flat_reflector_practical))
    }
}

@Composable
private fun AngledPlanarHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_angled_planar_layout)
        Text(stringResource(R.string.handbook_angled_planar_geometry))
        HandbookVectorDiagram(R.drawable.handbook_angled_planar_connections)
        Text(stringResource(R.string.handbook_angled_planar_connections))
        Text(stringResource(R.string.handbook_angled_planar_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_angled_planar_dimensions))
        Text(stringResource(R.string.handbook_angled_planar_example))
        Text(stringResource(R.string.handbook_angled_planar_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_angled_planar_step_one))
        Text("2. " + stringResource(R.string.handbook_angled_planar_step_two))
        Text("3. " + stringResource(R.string.handbook_angled_planar_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_angled_planar_limits))
        Text(stringResource(R.string.handbook_angled_planar_practical))
    }
}

@Composable
private fun RodFanHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_rod_fan_layout)
        Text(stringResource(R.string.handbook_rod_fan_geometry))
        HandbookVectorDiagram(R.drawable.handbook_rod_fan_connections)
        Text(stringResource(R.string.handbook_rod_fan_connections))
        Text(stringResource(R.string.handbook_rod_fan_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_rod_fan_dimensions))
        Text(stringResource(R.string.handbook_rod_fan_example))
        Text(stringResource(R.string.handbook_rod_fan_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_rod_fan_step_one))
        Text("2. " + stringResource(R.string.handbook_rod_fan_step_two))
        Text("3. " + stringResource(R.string.handbook_rod_fan_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_rod_fan_limits))
        Text(stringResource(R.string.handbook_rod_fan_practical))
    }
}

@Composable
private fun BowTieHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_bow_tie_layout)
        Text(stringResource(R.string.handbook_bow_tie_geometry))
        Text(stringResource(R.string.handbook_bow_tie_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_bow_tie_dimensions))
        Text(stringResource(R.string.handbook_bow_tie_example))
        Text(stringResource(R.string.handbook_bow_tie_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_bow_tie_step_one))
        Text("2. " + stringResource(R.string.handbook_bow_tie_step_two))
        Text("3. " + stringResource(R.string.handbook_bow_tie_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_bow_tie_limits))
        Text(stringResource(R.string.handbook_bow_tie_practical))
    }
}

@Composable
private fun Dl7qzHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_dl7qz_layout)
        Text(stringResource(R.string.handbook_dl7qz_geometry))
        HandbookVectorDiagram(R.drawable.handbook_dl7qz_connections)
        Text(stringResource(R.string.handbook_dl7qz_connections))
        Text(stringResource(R.string.handbook_dl7qz_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_dl7qz_dimensions))
        Text(stringResource(R.string.handbook_dl7qz_example))
        Text(stringResource(R.string.handbook_dl7qz_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_dl7qz_step_one))
        Text("2. " + stringResource(R.string.handbook_dl7qz_step_two))
        Text("3. " + stringResource(R.string.handbook_dl7qz_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_dl7qz_limits))
        Text(stringResource(R.string.handbook_dl7qz_practical))
    }
}

@Composable
private fun PairedHelixHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_paired_helix_layout)
        Text(stringResource(R.string.handbook_paired_helix_geometry))
        HandbookVectorDiagram(R.drawable.handbook_paired_helix_connections)
        Text(stringResource(R.string.handbook_paired_helix_connections))
        Text(stringResource(R.string.handbook_paired_helix_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_paired_helix_dimensions))
        Text(stringResource(R.string.handbook_paired_helix_example))
        Text(stringResource(R.string.handbook_paired_helix_scaling))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_paired_helix_pattern)
        Text(stringResource(R.string.handbook_paired_helix_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_paired_helix_step_one))
        Text("2. " + stringResource(R.string.handbook_paired_helix_step_two))
        Text("3. " + stringResource(R.string.handbook_paired_helix_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_paired_helix_limits))
        Text(stringResource(R.string.handbook_paired_helix_practical))
    }
}

@Composable
private fun MalteseCrossHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_maltese_cross_layout)
        Text(stringResource(R.string.handbook_maltese_cross_geometry))
        HandbookVectorDiagram(R.drawable.handbook_maltese_cross_connections)
        Text(stringResource(R.string.handbook_maltese_cross_connections))
        Text(stringResource(R.string.handbook_maltese_cross_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_maltese_cross_dimensions))
        Text(stringResource(R.string.handbook_maltese_cross_example))
        Text(stringResource(R.string.handbook_maltese_cross_scaling))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_maltese_cross_pattern)
        Text(stringResource(R.string.handbook_maltese_cross_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_maltese_cross_step_one))
        Text("2. " + stringResource(R.string.handbook_maltese_cross_step_two))
        Text("3. " + stringResource(R.string.handbook_maltese_cross_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_maltese_cross_limits))
        Text(stringResource(R.string.handbook_maltese_cross_practical))
    }
}

@Composable
private fun AlfordHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_alford_layout)
        Text(stringResource(R.string.handbook_alford_geometry))
        HandbookVectorDiagram(R.drawable.handbook_alford_connections)
        Text(stringResource(R.string.handbook_alford_connections))
        Text(stringResource(R.string.handbook_alford_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_alford_dimensions))
        Text(stringResource(R.string.handbook_alford_example))
        Text(stringResource(R.string.handbook_alford_scaling))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_alford_pattern)
        Text(stringResource(R.string.handbook_alford_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_alford_step_one))
        Text("2. " + stringResource(R.string.handbook_alford_step_two))
        Text("3. " + stringResource(R.string.handbook_alford_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_alford_limits))
        Text(stringResource(R.string.handbook_alford_practical))
    }
}

@Composable
private fun BatwingHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_batwing_layout)
        Text(stringResource(R.string.handbook_batwing_geometry))
        HandbookVectorDiagram(R.drawable.handbook_batwing_connections)
        Text(stringResource(R.string.handbook_batwing_connections))
        Text(stringResource(R.string.handbook_batwing_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_batwing_dimensions))
        Text(stringResource(R.string.handbook_batwing_example))
        Text(stringResource(R.string.handbook_batwing_scaling))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_batwing_pattern)
        Text(stringResource(R.string.handbook_batwing_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_batwing_step_one))
        Text("2. " + stringResource(R.string.handbook_batwing_step_two))
        Text("3. " + stringResource(R.string.handbook_batwing_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_batwing_limits))
        Text(stringResource(R.string.handbook_batwing_practical))
    }
}

@Composable
private fun BigWheelHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_big_wheel_layout)
        Text(stringResource(R.string.handbook_big_wheel_geometry))
        HandbookVectorDiagram(R.drawable.handbook_big_wheel_connections)
        Text(stringResource(R.string.handbook_big_wheel_connections))
        Text(stringResource(R.string.handbook_big_wheel_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_big_wheel_dimensions))
        Text(stringResource(R.string.handbook_big_wheel_example))
        Text(stringResource(R.string.handbook_big_wheel_scaling))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_big_wheel_pattern)
        Text(stringResource(R.string.handbook_big_wheel_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_big_wheel_step_one))
        Text("2. " + stringResource(R.string.handbook_big_wheel_step_two))
        Text("3. " + stringResource(R.string.handbook_big_wheel_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_big_wheel_limits))
        Text(stringResource(R.string.handbook_big_wheel_practical))
    }
}

@Composable
private fun DirectionalDeltaHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_directional_delta_layout)
        Text(stringResource(R.string.handbook_directional_delta_geometry))
        HandbookVectorDiagram(R.drawable.handbook_directional_delta_connections)
        Text(stringResource(R.string.handbook_directional_delta_connections))
        Text(stringResource(R.string.handbook_directional_delta_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_directional_delta_dimensions))
        Text(stringResource(R.string.handbook_directional_delta_example))
        Text(stringResource(R.string.handbook_directional_delta_scaling))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_directional_delta_pattern)
        Text(stringResource(R.string.handbook_directional_delta_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_directional_delta_step_one))
        Text("2. " + stringResource(R.string.handbook_directional_delta_step_two))
        Text("3. " + stringResource(R.string.handbook_directional_delta_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_directional_delta_limits))
        Text(stringResource(R.string.handbook_directional_delta_practical))
    }
}

@Composable
private fun DoubleQuadHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_double_quad_layout)
        Text(stringResource(R.string.handbook_double_quad_geometry))
        HandbookVectorDiagram(R.drawable.handbook_double_quad_connections)
        Text(stringResource(R.string.handbook_double_quad_connections))
        Text(stringResource(R.string.handbook_double_quad_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_double_quad_dimensions))
        Text(stringResource(R.string.handbook_double_quad_example))
        Text(stringResource(R.string.handbook_double_quad_scaling))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_double_quad_pattern)
        Text(stringResource(R.string.handbook_double_quad_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_double_quad_step_one))
        Text("2. " + stringResource(R.string.handbook_double_quad_step_two))
        Text("3. " + stringResource(R.string.handbook_double_quad_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_double_quad_limits))
        Text(stringResource(R.string.handbook_double_quad_practical))
    }
}

@Composable
private fun QuagiHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_quagi_layout)
        Text(stringResource(R.string.handbook_quagi_geometry))
        HandbookVectorDiagram(R.drawable.handbook_quagi_connections)
        Text(stringResource(R.string.handbook_quagi_connections))
        Text(stringResource(R.string.handbook_quagi_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_quagi_dimensions))
        Text(stringResource(R.string.handbook_quagi_example))
        Text(stringResource(R.string.handbook_quagi_uhf_example))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_quagi_pattern)
        Text(stringResource(R.string.handbook_quagi_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_quagi_step_one))
        Text("2. " + stringResource(R.string.handbook_quagi_step_two))
        Text("3. " + stringResource(R.string.handbook_quagi_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_quagi_limits))
        Text(stringResource(R.string.handbook_quagi_practical))
    }
}

@Composable
private fun AxialHelixHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_axial_helix_layout)
        Text(stringResource(R.string.handbook_axial_helix_geometry))
        HandbookVectorDiagram(R.drawable.handbook_axial_helix_connections)
        Text(stringResource(R.string.handbook_axial_helix_connections))
        Text(stringResource(R.string.handbook_axial_helix_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_axial_helix_dimensions))
        Text(stringResource(R.string.handbook_axial_helix_example))
        Text(stringResource(R.string.handbook_axial_helix_reflector))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_axial_helix_pattern)
        Text(stringResource(R.string.handbook_axial_helix_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_axial_helix_step_one))
        Text("2. " + stringResource(R.string.handbook_axial_helix_step_two))
        Text("3. " + stringResource(R.string.handbook_axial_helix_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_axial_helix_limits))
        Text(stringResource(R.string.handbook_axial_helix_practical))
    }
}

@Composable
private fun TurnstileHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_turnstile_layout)
        Text(stringResource(R.string.handbook_turnstile_geometry))
        HandbookVectorDiagram(R.drawable.handbook_turnstile_connections)
        Text(stringResource(R.string.handbook_turnstile_connections))
        Text(stringResource(R.string.handbook_turnstile_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_turnstile_dimensions))
        Text(stringResource(R.string.handbook_turnstile_example))
        Text(stringResource(R.string.handbook_turnstile_reference_planes))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_turnstile_pattern)
        Text(stringResource(R.string.handbook_turnstile_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_turnstile_step_one))
        Text("2. " + stringResource(R.string.handbook_turnstile_step_two))
        Text("3. " + stringResource(R.string.handbook_turnstile_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_turnstile_limits))
        Text(stringResource(R.string.handbook_turnstile_practical))
    }
}

@Composable
private fun SmallLoopHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_small_loop_layout)
        Text(stringResource(R.string.handbook_small_loop_geometry))
        HandbookVectorDiagram(R.drawable.handbook_small_loop_connections)
        Text(stringResource(R.string.handbook_small_loop_connections))
        Text(stringResource(R.string.handbook_small_loop_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_small_loop_dimensions))
        Text(stringResource(R.string.handbook_small_loop_example))
        Text(stringResource(R.string.handbook_small_loop_mounting_capacity))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_small_loop_pattern)
        Text(stringResource(R.string.handbook_small_loop_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_small_loop_step_one))
        Text("2. " + stringResource(R.string.handbook_small_loop_step_two))
        Text("3. " + stringResource(R.string.handbook_small_loop_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_small_loop_limits))
        Text(stringResource(R.string.handbook_small_loop_practical))
    }
}

@Composable
private fun BeverageHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_beverage_layout)
        Text(stringResource(R.string.handbook_beverage_geometry))
        HandbookVectorDiagram(R.drawable.handbook_beverage_connections)
        Text(stringResource(R.string.handbook_beverage_connections))
        Text(stringResource(R.string.handbook_beverage_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_beverage_dimensions))
        Text(stringResource(R.string.handbook_beverage_example))
        Text(stringResource(R.string.handbook_beverage_short_example))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_beverage_pattern)
        Text(stringResource(R.string.handbook_beverage_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_beverage_step_one))
        Text("2. " + stringResource(R.string.handbook_beverage_step_two))
        Text("3. " + stringResource(R.string.handbook_beverage_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_beverage_limits))
        Text(stringResource(R.string.handbook_beverage_practical))
    }
}

@Composable
private fun RhombicHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_rhombic_layout)
        Text(stringResource(R.string.handbook_rhombic_geometry))
        HandbookVectorDiagram(R.drawable.handbook_rhombic_connections)
        Text(stringResource(R.string.handbook_rhombic_connections))
        Text(stringResource(R.string.handbook_rhombic_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_rhombic_dimensions))
        Text(stringResource(R.string.handbook_rhombic_example))
        Text(stringResource(R.string.handbook_rhombic_vhf_example))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_rhombic_pattern)
        Text(stringResource(R.string.handbook_rhombic_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_rhombic_step_one))
        Text("2. " + stringResource(R.string.handbook_rhombic_step_two))
        Text("3. " + stringResource(R.string.handbook_rhombic_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_rhombic_limits))
        Text(stringResource(R.string.handbook_rhombic_practical))
    }
}

@Composable
private fun T2fdHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_t2fd_layout)
        Text(stringResource(R.string.handbook_t2fd_geometry))
        HandbookVectorDiagram(R.drawable.handbook_t2fd_connections)
        Text(stringResource(R.string.handbook_t2fd_connections))
        Text(stringResource(R.string.handbook_t2fd_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_t2fd_dimensions))
        Text(stringResource(R.string.handbook_t2fd_example))
        Text(stringResource(R.string.handbook_t2fd_published))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_t2fd_step_one))
        Text("2. " + stringResource(R.string.handbook_t2fd_step_two))
        Text("3. " + stringResource(R.string.handbook_t2fd_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_t2fd_limits))
        Text(stringResource(R.string.handbook_t2fd_practical))
    }
}

@Composable
private fun BiconicalHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_biconical_layout)
        Text(stringResource(R.string.handbook_biconical_geometry))
        HandbookVectorDiagram(R.drawable.handbook_biconical_connections)
        Text(stringResource(R.string.handbook_biconical_connections))
        Text(stringResource(R.string.handbook_biconical_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_biconical_dimensions))
        Text(stringResource(R.string.handbook_biconical_example))
        Text(stringResource(R.string.handbook_biconical_impedance))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_biconical_pattern)
        Text(stringResource(R.string.handbook_biconical_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_biconical_step_one))
        Text("2. " + stringResource(R.string.handbook_biconical_step_two))
        Text("3. " + stringResource(R.string.handbook_biconical_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_biconical_limits))
        Text(stringResource(R.string.handbook_biconical_practical))
    }
}

@Composable
private fun LpdaHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_lpda_layout)
        Text(stringResource(R.string.handbook_lpda_geometry))
        HandbookVectorDiagram(R.drawable.handbook_lpda_connections)
        Text(stringResource(R.string.handbook_lpda_connections))
        Text(stringResource(R.string.handbook_lpda_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_lpda_ratios))
        Text(stringResource(R.string.handbook_lpda_example))
        Text(stringResource(R.string.handbook_lpda_active_region))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookVectorDiagram(R.drawable.handbook_lpda_pattern)
        Text(stringResource(R.string.handbook_lpda_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_lpda_step_one))
        Text("2. " + stringResource(R.string.handbook_lpda_step_two))
        Text("3. " + stringResource(R.string.handbook_lpda_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_lpda_limits))
        Text(stringResource(R.string.handbook_lpda_practical))
    }
}

@Composable
private fun HandbookVectorDiagram(drawable: Int) {
    Image(
        painterResource(drawable),
        contentDescription = null,
        modifier = Modifier.fillMaxWidth().aspectRatio(320f / 110f),
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
    )
}

@Composable
private fun Zs6bkwHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        G5rvHandbookDiagram(G5rvDiagram.WIRE, zs6bkw = true)
        Text(stringResource(R.string.handbook_zs6bkw_geometry))
        G5rvHandbookDiagram(G5rvDiagram.MATCHING_LINE, zs6bkw = true)
        Text(stringResource(R.string.handbook_zs6bkw_line))
        Text(stringResource(R.string.handbook_zs6bkw_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_zs6bkw_sizes))
        Text(stringResource(R.string.handbook_zs6bkw_velocity))
        Text(stringResource(R.string.handbook_zs6bkw_example))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_zs6bkw_step_one))
        Text("2. " + stringResource(R.string.handbook_zs6bkw_step_two))
        Text("3. " + stringResource(R.string.handbook_zs6bkw_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_zs6bkw_limits))
        Text(stringResource(R.string.handbook_zs6bkw_practical))
    }
}


@Composable
private fun G5rvHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        G5rvHandbookDiagram(G5rvDiagram.WIRE)
        Text(stringResource(R.string.handbook_g5rv_geometry))
        G5rvHandbookDiagram(G5rvDiagram.MATCHING_LINE)
        Text(stringResource(R.string.handbook_g5rv_line))
        Text(stringResource(R.string.handbook_g5rv_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_g5rv_sizes))
        Text(stringResource(R.string.handbook_g5rv_velocity))
        Text(stringResource(R.string.handbook_g5rv_example))
    }
    HandbookSection(R.string.handbook_g5rv_pattern_heading) {
        G5rvHandbookDiagram(G5rvDiagram.CURRENT)
        Text(stringResource(R.string.handbook_g5rv_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_g5rv_step_one))
        Text("2. " + stringResource(R.string.handbook_g5rv_step_two))
        Text("3. " + stringResource(R.string.handbook_g5rv_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_g5rv_limits))
        Text(stringResource(R.string.handbook_g5rv_practical))
    }
}

private enum class G5rvDiagram(
    val wirePath: String,
    val referencePath: String,
    val markers: List<Offset>,
    val labels: List<Pair<String, Offset>> = emptyList(),
) {
    WIRE(
        "M30 44h124m12 0h124m-136 0v47m12-47v47",
        "M30 25h124m12 0h124M30 20v10m124-10v10m12-10v10m124-10v10M148 58h24m-24 13h24m-24 13h24M150 91h20v13h-20z",
        listOf(Offset(154f, 44f), Offset(166f, 44f)),
        listOf("L/2" to Offset(92f, 13f), "L/2" to Offset(228f, 13f)),
    ),
    MATCHING_LINE(
        "M112 14v57m20-57v57m-10 24c0 9 20 9 47 9h55",
        "M105 25h34m-34 16h34m-34 16h34M155 14v57m-4-57h8m-8 57h8M106 71h32v24h-32z",
        listOf(Offset(112f, 71f), Offset(132f, 71f)),
        listOf("ℓ" to Offset(169f, 42f), "1:1" to Offset(122f, 83f)),
    ),
    CURRENT(
        "M30 73c19-34 62-34 86 0 25 34 61 34 88 0 22-34 63-34 86 0",
        "M30 73h124m12 0h124m-136 0v23m12-23v23",
        listOf(Offset(154f, 73f), Offset(166f, 73f)),
    ),
}

@Composable
private fun G5rvHandbookDiagram(diagram: G5rvDiagram, zs6bkw: Boolean = false) {
    val wire = MaterialTheme.colorScheme.primary
    val guide = MaterialTheme.colorScheme.outline
    val feed = MaterialTheme.colorScheme.tertiary
    val labelStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp)
    val measurer = rememberTextMeasurer()
    val labels = diagram.labels.map { (label, position) ->
        val displayLabel = if (zs6bkw) when (label) {
            "L/2" -> "L₁/2"
            "ℓ" -> "L₂"
            else -> label
        } else label
        measurer.measure(displayLabel, labelStyle) to position
    }
    val mainPath = remember(diagram) { PathParser().parsePathString(diagram.wirePath).toPath() }
    val referencePath = remember(diagram) { PathParser().parsePathString(diagram.referencePath).toPath() }
    Canvas(Modifier.fillMaxWidth().height(112.dp)) {
        val factor = minOf(size.width / 320f, size.height / 112f)
        val origin = Offset((size.width - 320f * factor) / 2f, (size.height - 112f * factor) / 2f)
        withTransform({
            translate(origin.x, origin.y)
            scale(factor, factor, Offset.Zero)
        }) {
            drawPath(referencePath, guide, style = Stroke(1.5f))
            drawPath(mainPath, wire, style = Stroke(2.5f))
            diagram.markers.forEach { drawCircle(feed, 3f, it) }
        }
        for ((label, position) in labels) {
            drawText(label, topLeft = origin + position * factor - Offset(label.size.width / 2f, label.size.height / 2f))
        }
    }
}

@Composable
private fun FoldedHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        FoldedHandbookGeometry()
        Text(stringResource(R.string.handbook_folded_geometry))
        Text(stringResource(R.string.handbook_folded_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_folded_impedance))
        Text(stringResource(R.string.handbook_folded_example))
        Text(stringResource(R.string.handbook_folded_yagi))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookBidirectionalPattern()
        Text(stringResource(R.string.handbook_folded_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_folded_step_one))
        Text("2. " + stringResource(R.string.handbook_folded_step_two))
        Text("3. " + stringResource(R.string.handbook_folded_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_folded_limits))
        Text(stringResource(R.string.handbook_folded_practical))
    }
}

@Composable
private fun FoldedHandbookGeometry() {
    val wire = MaterialTheme.colorScheme.primary
    val guide = MaterialTheme.colorScheme.outline
    val feed = MaterialTheme.colorScheme.tertiary
    val labelStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp)
    val measurer = rememberTextMeasurer()
    val labels = listOf("L" to Offset(160f, 15f), "s" to Offset(293f, 55f))
        .map { (label, position) -> measurer.measure(label, labelStyle) to position }
    val antenna = remember { PathParser().parsePathString("M151 73H64a18 18 0 0 1 0-36h192a18 18 0 0 1 0 36h-87").toPath() }
    val dimensions = remember {
        PathParser().parsePathString("M46 25h228M46 21v8m228-8v8M282 37v36m-4-36h8m-8 36h8M151 78l-12 23m30-23 12 23").toPath()
    }
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        val factor = minOf(size.width / 320f, size.height / 110f)
        val origin = Offset((size.width - 320f * factor) / 2f, (size.height - 110f * factor) / 2f)
        withTransform({
            translate(origin.x, origin.y)
            scale(factor, factor, Offset.Zero)
        }) {
            drawPath(dimensions, guide, style = Stroke(1.5f))
            drawPath(antenna, wire, style = Stroke(2.5f))
            drawCircle(feed, 3.5f, Offset(151f, 73f))
            drawCircle(feed, 3.5f, Offset(169f, 73f))
        }
        for ((label, position) in labels) {
            drawText(label, topLeft = origin + position * factor - Offset(label.size.width / 2f, label.size.height / 2f))
        }
    }
}

@Composable
private fun DisconeHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        DisconeHandbookGeometry()
        Text(stringResource(R.string.handbook_discone_geometry))
        Text(stringResource(R.string.handbook_discone_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_discone_starting))
        Text(stringResource(R.string.handbook_discone_example))
        Text(stringResource(R.string.handbook_discone_measurements))
    }
    HandbookSection(R.string.handbook_pattern) {
        DisconeHandbookPattern()
        Text(stringResource(R.string.handbook_discone_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_discone_step_one))
        Text("2. " + stringResource(R.string.handbook_discone_step_two))
        Text("3. " + stringResource(R.string.handbook_discone_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_discone_limits))
        Text(stringResource(R.string.handbook_discone_practical))
    }
}

@Composable
private fun DisconeHandbookGeometry() {
    val wire = MaterialTheme.colorScheme.primary
    val guide = MaterialTheme.colorScheme.outline
    val feed = MaterialTheme.colorScheme.tertiary
    val labelStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp)
    val measurer = rememberTextMeasurer()
    val labels = listOf(
        "d" to Offset(160f, 8f), "D" to Offset(160f, 108f), "g" to Offset(185f, 32f),
        "L" to Offset(202f, 58f), "α" to Offset(173f, 65f),
    ).map { (label, position) -> measurer.measure(label, labelStyle) to position }
    val antenna = remember { PathParser().parsePathString("M100 24h120m-60 13-53 49m53-49 53 49m-53-49v48").toPath() }
    val dimensions = remember {
        PathParser().parsePathString("M100 14h120m-120-4v8m120-8v8M107 98h106m-106-4v8m106-8v8M174 24v13m-3-13h6m-6 13h6M146 51a21 21 0 0 0 28 0").toPath()
    }
    Canvas(Modifier.fillMaxWidth().height(120.dp)) {
        val factor = minOf(size.width / 320f, size.height / 120f)
        val origin = Offset((size.width - 320f * factor) / 2f, (size.height - 120f * factor) / 2f)
        withTransform({
            translate(origin.x, origin.y)
            scale(factor, factor, Offset.Zero)
        }) {
            drawPath(dimensions, guide, style = Stroke(1.5f))
            drawPath(antenna, wire, style = Stroke(2.5f))
            drawCircle(feed, 3f, Offset(160f, 31f))
        }
        for ((label, position) in labels) {
            drawText(label, topLeft = origin + position * factor - Offset(label.size.width / 2f, label.size.height / 2f))
        }
    }
}

@Composable
private fun DisconeHandbookPattern() {
    val wire = MaterialTheme.colorScheme.primary
    val guide = MaterialTheme.colorScheme.outline
    val labelStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp)
    val measurer = rememberTextMeasurer()
    val horizontalLabel = measurer.measure("H", labelStyle)
    val elevationLabel = measurer.measure("E", labelStyle)
    val axes = remember { PathParser().parsePathString("M42 50h96M90 6v88M178 50h114m-57-44v88").toPath() }
    val lobes = remember {
        PathParser().parsePathString("M235 50C211 21 185 28 185 50s26 29 50 0c24-29 50-22 50 0s-26 29-50 0Z").toPath()
    }
    Canvas(Modifier.fillMaxWidth().height(115.dp)) {
        val factor = minOf(size.width / 320f, size.height / 115f)
        val origin = Offset((size.width - 320f * factor) / 2f, (size.height - 115f * factor) / 2f)
        withTransform({
            translate(origin.x, origin.y)
            scale(factor, factor, Offset.Zero)
        }) {
            drawPath(axes, guide, style = Stroke(1.5f))
            drawCircle(wire.copy(alpha = 0.16f), 36f, Offset(90f, 50f))
            drawCircle(wire, 36f, Offset(90f, 50f), style = Stroke(2f))
            drawPath(lobes, wire.copy(alpha = 0.16f))
            drawPath(lobes, wire, style = Stroke(2f))
        }
        drawText(horizontalLabel, topLeft = origin + Offset(90f * factor - horizontalLabel.size.width / 2f, 96f * factor))
        drawText(elevationLabel, topLeft = origin + Offset(235f * factor - elevationLabel.size.width / 2f, 96f * factor))
    }
}

@Composable
private fun CantennaHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        CantennaHandbookGeometry()
        Text(stringResource(R.string.handbook_cantenna_geometry))
        Text(stringResource(R.string.handbook_cantenna_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_cantenna_modes))
        Text(stringResource(R.string.handbook_cantenna_starting))
        Text(stringResource(R.string.handbook_cantenna_example))
    }
    HandbookSection(R.string.handbook_pattern) {
        CantennaHandbookPattern()
        Text(stringResource(R.string.handbook_cantenna_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_cantenna_step_one))
        Text("2. " + stringResource(R.string.handbook_cantenna_step_two))
        Text("3. " + stringResource(R.string.handbook_cantenna_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_cantenna_limits))
        Text(stringResource(R.string.handbook_cantenna_practical))
    }
}

@Composable
private fun CantennaHandbookGeometry() {
    val wire = MaterialTheme.colorScheme.primary
    val guide = MaterialTheme.colorScheme.outline
    val feed = MaterialTheme.colorScheme.tertiary
    val labelStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp)
    val measurer = rememberTextMeasurer()
    val labels = listOf(
        "L" to Offset(154f, 7f),
        "D" to Offset(265f, 35f),
        "s" to Offset(94f, 99f),
        "p" to Offset(128f, 66f),
    ).map { (label, position) -> measurer.measure(label, labelStyle) to position }
    val cylinder = remember { PathParser().parsePathString("M238 29H70v52h168M118 94V61M258 57h34m-7-5 7 5-7 5").toPath() }
    val dimensions = remember { PathParser().parsePathString("M70 94h48M70 90v8m48-8v8M70 20h168m-168-4v8m168-8v8M249 29v52m-4-52h8m-8 52h8").toPath() }
    Canvas(Modifier.fillMaxWidth().height(120.dp)) {
        val factor = minOf(size.width / 320f, size.height / 120f)
        val origin = Offset((size.width - 320f * factor) / 2f, (size.height - 120f * factor) / 2f)
        withTransform({
            translate(origin.x, origin.y)
            scale(factor, factor, Offset.Zero)
        }) {
            drawPath(cylinder, wire, style = Stroke(2.5f))
            drawPath(dimensions, guide, style = Stroke(1.5f))
            drawCircle(feed, 4f, Offset(118f, 81f))
        }
        for ((label, position) in labels) {
            drawText(label, topLeft = origin + position * factor - Offset(label.size.width / 2f, label.size.height / 2f))
        }
    }
}

@Composable
private fun CantennaHandbookPattern() {
    val wire = MaterialTheme.colorScheme.primary
    val guide = MaterialTheme.colorScheme.outline
    val guides = remember { PathParser().parsePathString("M52 55h222M124 8v94").toPath() }
    val can = remember { PathParser().parsePathString("M90 43h32m-32 24h32m-32-24v24").toPath() }
    val lobe = remember { PathParser().parsePathString("M123 55C158 19 220 11 255 55C220 99 158 91 123 55Z").toPath() }
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        val factor = minOf(size.width / 320f, size.height / 110f)
        withTransform({
            translate((size.width - 320f * factor) / 2f, (size.height - 110f * factor) / 2f)
            scale(factor, factor, Offset.Zero)
        }) {
            drawPath(guides, guide, style = Stroke(1.5f))
            drawPath(can, wire, style = Stroke(2.5f))
            drawPath(lobe, wire.copy(alpha = 0.16f))
            drawPath(lobe, wire, style = Stroke(2f))
        }
    }
}

@Composable
private fun TrapHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        TrapHandbookGeometry()
        Text(stringResource(R.string.handbook_trap_geometry))
        TrapCircuitDiagram(coaxial = false)
        Text(stringResource(R.string.handbook_trap_circuit))
        Text(stringResource(R.string.handbook_trap_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_trap_example))
        Text(stringResource(R.string.handbook_trap_modes))
        Text(stringResource(R.string.handbook_trap_variant))
    }
    HandbookSection(R.string.handbook_pattern) {
        HandbookBidirectionalPattern()
        Text(stringResource(R.string.handbook_trap_pattern))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_trap_step_one))
        Text("2. " + stringResource(R.string.handbook_trap_step_two))
        Text("3. " + stringResource(R.string.handbook_trap_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_trap_limits))
        Text(stringResource(R.string.handbook_trap_practical))
    }
}

@Composable
private fun TrapHandbookGeometry() {
    val wireColor = MaterialTheme.colorScheme.primary
    val guideColor = MaterialTheme.colorScheme.outline
    val feedColor = MaterialTheme.colorScheme.tertiary
    val labelStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 10.sp)
    val textMeasurer = rememberTextMeasurer()
    val inner = textMeasurer.measure(stringResource(R.string.handbook_trap_inner_mark), labelStyle)
    val outer = textMeasurer.measure(stringResource(R.string.handbook_trap_outer_mark), labelStyle)
    val wire = remember {
        PathParser().parsePathString("M25 54h51m14 0h64m12 0h64m14 0h51M76 48h14v12h-14zM230 48h14v12h-14z").toPath()
    }
    val guides = remember {
        PathParser().parsePathString("M25 26h270M25 20v12M83 20v12M160 20v12M237 20v12M295 20v12M156 58l-14 30m22-30-14 30").toPath()
    }
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        val factor = minOf(size.width / 320f, size.height / 110f)
        val origin = Offset((size.width - 320f * factor) / 2f, (size.height - 110f * factor) / 2f)
        withTransform({
            translate(origin.x, origin.y)
            scale(factor, factor, Offset.Zero)
        }) {
            drawPath(wire, wireColor, style = Stroke(3f))
            drawPath(guides, guideColor, style = Stroke(1.5f))
            drawCircle(feedColor, 4f, Offset(160f, 54f))
        }
        for ((x, label) in listOf(54f to outer, 121f to inner, 199f to inner, 266f to outer)) {
            drawText(label, topLeft = Offset(
                origin.x + x * factor - label.size.width / 2f,
                (origin.y + 20f * factor - label.size.height).coerceAtLeast(0f),
            ))
        }
    }
}

@Composable
private fun ForwardAzimuthPattern() {
    val axis = MaterialTheme.colorScheme.outline
    val curve = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        val vertical = size.height * .43f
        val horizontal = minOf(size.width * .44f, 120.dp.toPx())
        drawLine(axis, center - Offset(horizontal, 0f), center + Offset(horizontal, 0f))
        drawLine(axis, center - Offset(0f, vertical), center + Offset(0f, vertical))
        val path = Path().apply {
            moveTo(center.x, center.y)
            cubicTo(center.x + horizontal * .29f, center.y - vertical,
                center.x + horizontal * .86f, center.y - vertical, center.x + horizontal * .95f, center.y)
            cubicTo(center.x + horizontal * .86f, center.y + vertical,
                center.x + horizontal * .29f, center.y + vertical, center.x, center.y)
            cubicTo(center.x - horizontal * .19f, center.y + vertical * .38f,
                center.x - horizontal * .39f, center.y + vertical * .34f, center.x - horizontal * .47f, center.y)
            cubicTo(center.x - horizontal * .39f, center.y - vertical * .34f,
                center.x - horizontal * .19f, center.y - vertical * .38f, center.x, center.y)
        }
        drawPath(path, curve, style = Stroke(2.dp.toPx()))
    }
}

@Composable
private fun VerticalAzimuthPattern() {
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
}

@Composable
private fun HandbookSection(title: Int, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        content()
    }
}

@Composable
private fun HandbookBidirectionalPattern(showLoopPlane: Boolean = false) {
    val axis = MaterialTheme.colorScheme.outline
    val curve = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(128.dp)) {
        val centre = this.center
        val radius = minOf(size.width * .35f, size.height * .43f)
        val width = radius * .72f
        drawLine(axis, Offset(centre.x - radius, centre.y), Offset(centre.x + radius, centre.y))
        drawLine(axis, Offset(centre.x, centre.y - radius), Offset(centre.x, centre.y + radius))
        if (showLoopPlane) {
            drawLine(curve, Offset(centre.x - width, centre.y), Offset(centre.x + width, centre.y), 3.dp.toPx())
        }
        val path = Path().apply {
            moveTo(centre.x, centre.y)
            cubicTo(centre.x - width, centre.y - radius, centre.x + width, centre.y - radius, centre.x, centre.y)
            cubicTo(centre.x - width, centre.y + radius, centre.x + width, centre.y + radius, centre.x, centre.y)
        }
        drawPath(path, curve, style = Stroke(2.dp.toPx()))
    }
}
