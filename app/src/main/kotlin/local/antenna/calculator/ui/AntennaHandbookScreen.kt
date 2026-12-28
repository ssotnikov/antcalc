package local.antenna.calculator.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.luminance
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
import androidx.compose.ui.platform.LocalResources
import androidx.annotation.ArrayRes
import androidx.core.content.res.use
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val DIPOLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Dipole_antenna#Impedance_of_dipoles_of_various_lengths"
private const val GROUND_PLANE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Monopole_antenna#Ground_plane"
private const val NIJ_ANTENNA_GUIDE = "https://www.ojp.gov/pdffiles1/nij/185030.pdf"
private const val J_POLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/J-pole_antenna#Environment"
private const val COAXIAL_J_POLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/J-pole_antenna"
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
private const val G3JVQ_TWISTER_ARTICLE = "https://www.robkalmeijer.nl/techniek/electronica/radiotechniek/hambladen/ukw-berichte/1973/page148/index.html"
private const val MOONBOUNCER_ARCHIVE_PHOTO = "https://www.robkalmeijer.nl/techniek/electronica/radiotechniek/hambladen/ukw-berichte/1973/page148/bild1.jpg"
private const val TRANSVERSE_CROSS_YAGI_ARRL = "https://www.qrz.ru/schemes/contribute/arrl/chap19.pdf#page=2"
private const val V_MEANDER_LPA_PATENT = "https://patents.google.com/patent/RU2253926C1/ru"
private const val V_MEANDER_LPA_BROADCAST_RIYADH = "https://www.classicbroadcast.de/stories/stories_kurzwell_riyadh.pdf#page=1"
private const val V_MEANDER_LPA_BROADCAST_KNAPPICH = "https://www.worldradiohistory.com/INTERNATIONAL/Funkschau/1963/Funkschau-1963-09.pdf#page=43"
private const val V_MEANDER_LPA_BROADCAST_MOOSBRUNN = "https://commons.wikimedia.org/wiki/File:Moosbrunn_drehbare_logarithmisch-periodische_Antenne_(2).JPG"
private const val TRIANGULAR_V_LPA_PATENT = "https://patents.google.com/patent/US3079602/en"
private const val SHORT_NORMAL_HELIX_TONG = "https://electronicsandbooks.com/edt/manual/Magazine/R/RadCom%20RSGB%20UK/RSGB%20RadCom%201974/RSGB%20Radcom%201974%2007.pdf#page=18"
private const val SHORT_NORMAL_HELIX_WIKIPEDIA = "https://en.wikipedia.org/wiki/Rubber_ducky_antenna"
private const val INVERTED_WIKIPEDIA = "https://en.wikipedia.org/wiki/Inverted_vee_antenna#Use"
private const val W2EGH_DELTA_WIKIPEDIA = "https://en.wikipedia.org/wiki/Inverted_vee_antenna"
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
private const val STACKED_V_UHF_WIKIPEDIA = "https://en.wikipedia.org/wiki/Twin-lead"
private const val DISCONE_PATENT = "https://patents.google.com/patent/US2368663A/en"
private const val DISCONE_RESEARCH = "https://arxiv.org/abs/physics/0612043"
private const val CANTENNA_WIKIPEDIA = "https://en.wikipedia.org/wiki/Cantenna"
private const val TRAP_WIKIPEDIA = "https://de.wikipedia.org/wiki/W3DZZ-Antenne"
private const val TRAP_ORIGINAL = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1955-03.pdf"
private const val TRAP_VERTICAL_QST = "$TRAP_ORIGINAL#page=24"
private const val LPDA_WIKIPEDIA = "https://en.wikipedia.org/wiki/Log-periodic_antenna"
private const val LOG_YAG_ARRL = "https://hamwaves.com/lpda/doc/cebik.10.pdf#page=26"
private const val K4EWG_V_QST = "https://www.worldradiohistory.com/Archive-DX/QST/70s/QST-1979-10.pdf#page=42"
private const val TELERANA_QST = "https://www.worldradiohistory.com/Archive-DX/QST/80s/QST-1981-07.pdf#page=26"
private const val TELERANA_ARRL = "https://hamwaves.com/lpda/doc/cebik.10.pdf#page=17"
private const val SLEEVE_DIPOLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Coaxial_antenna#Configuration"
private const val SLEEVE_DIPOLE_PATENT = "https://patents.google.com/patent/US2184729A/en"
private const val HILLE_T_WIKIPEDIA = "https://en.wikipedia.org/wiki/T-antenna"
private const val HILLE_T_PATENT = "https://patents.google.com/patent/GB1454101A/en"
private const val COAX_VERTICAL_WIKIPEDIA = "https://en.wikipedia.org/wiki/Stub_(electronics)#Short_circuited_stub"
private const val MULTEE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Quarter-wave_impedance_transformer"
private const val SWITCHED_GROUND_PLANE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Loading_coil"
private const val TRIBAND_GROUND_PLANE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Antenna_tuner#ATU_location"
private const val WB1FSB_WIKIPEDIA = "https://en.wikipedia.org/wiki/Monopole_antenna#Radiation_pattern"
private const val WB1FSB_QST = "https://www.worldradiohistory.com/Archive-DX/QST/60s/QST-1978-06.pdf#page=18"
private const val LA1EI_WIKIPEDIA = "https://en.wikipedia.org/wiki/Transmission_line#Special_cases_of_lossless_transmission_lines"
private const val DL2EO_WIKIPEDIA = "https://en.wikipedia.org/wiki/Antenna_tuner#Basic_lumped_circuit_matching_using_the_L_network"
private const val OD5CG_WIKIPEDIA = "https://en.wikipedia.org/wiki/Twin-lead"
private const val VK2AZN_WIKIPEDIA = "https://en.wikipedia.org/wiki/LC_circuit#Parallel_circuit"
private const val VK2AZN_RADCOM = "https://electronicsandbooks.com/edt/manual/Magazine/R/RadCom%20RSGB%20UK/RSGB%20RadCom%201972/RSGB%20Radcom%201972%2012.pdf#page=28"
private const val OD5CG_QST = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1969-12.pdf#page=36"
private const val LA1EI_RADCOM = "https://electronicsandbooks.com/edt/manual/Magazine/R/RadCom%20RSGB%20UK/RSGB%20RadCom%201971/RSGB%20Radcom%201971%2003.pdf#page=28"
private const val MULTEE_RSGB = "https://electronicsandbooks.com/edt/manual/Magazine/R/RSGB%20Bulletin/1965/RSGB%20Bulletin%201965%2005.pdf#page=25"
private const val LPDA_CARREL = "https://hamwaves.com/lpda/doc/carrel.1961.pdf"
private const val LPDA_ISBELL = "https://doi.org/10.1109/TAP.1960.1144848"

private const val BICONICAL_WIKIPEDIA = "https://en.wikipedia.org/wiki/Biconical_antenna"
private const val HALF_DELTA_HAM_RADIO = "https://www.worldradiohistory.com/Archive-DX/Ham%20Radio/80s/Ham-Radio-198205.pdf#page=39"
private const val HALF_DELTA_QST = "https://www.worldradiohistory.com/Archive-DX/QST/80s/QST-1982-09.pdf#page=31"
private const val PA0LU_WIKIPEDIA = "https://en.wikipedia.org/wiki/Driven_and_parasitic_elements"
private const val QH_BEAM_QST = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1952-06.pdf#page=52"
private const val DL6WD_DELTA_DARC = "https://dl4aae.darc.de/vortrag_p51_deltaloop_dl4aae.pdf#page=5"
private const val DL4KCJ_HELIX_WIKIPEDIA = "https://en.wikipedia.org/wiki/Helical_antenna#Normal-mode_helical_antenna"
private const val FERRIS_WHEEL_73 = "https://www.worldradiohistory.com/Archive-DX/73-magazine/73-magazine-1968/73-magazine-02-february-1968.pdf#page=22"
private const val AMA2_DK5CZ_DK3BA = "https://www.uni-due.de/imperia/md/content/hft/papers/mla_misconceptions.pdf#page=1"
private const val EMGL_DL2FA_RADCOM = "https://electronicsandbooks.com/edt/manual/Magazine/R/RadCom%20RSGB%20UK/RSGB%20RadCom%201983/RSGB%20Radcom%201983%2008.pdf#page=45"
private const val EMGL_DL2FA_WIKIPEDIA = "https://en.wikipedia.org/wiki/Antenna_types#Loop_antennas"
private const val AMA2_DK5CZ_WIKIPEDIA = "https://en.wikipedia.org/wiki/Loop_antenna#Small_transmitting_loops"
private const val DL6RAL_COPPER_LOOP_CQ_DL = "https://www.robkalmeijer.nl/techniek/electronica/radiotechniek/hambladen/cq-dl/1990/page302/index.html"
private const val DF8UL_MOVING_PLATE_LOOP_CQ_DL = "https://www.robkalmeijer.nl/techniek/electronica/radiotechniek/hambladen/cq-dl/1988/page543/index.html"
private const val DL7PE_SQUARE_LOOP_CQ_DL = "https://www.robkalmeijer.nl/techniek/electronica/radiotechniek/hambladen/cq-dl/1990/page021/index.html"
private const val G2BZQ_TOP_BAND_FERRITER_AMATEUR_RADIO = "https://www.worldradiohistory.com/UK/Amateur-Radio/Amateur-Radio-1987-01.pdf#page=33"
private const val W5QJR_OCTAGONAL_LOOP_QST = "https://www.robkalmeijer.nl/techniek/electronica/radiotechniek/hambladen/qst/1986/06/page33/index.html"
private const val G0JXU_MOBILE_LOOP_VHF_COMMUNICATIONS = "https://www.worldradiohistory.com/Archive-DX/VHF-Communications/VHF-COMM.1990.2.pdf#page=56"
private const val TLDL_HAM_RADIO = "https://www.worldradiohistory.com/Archive-DX/Ham%20Radio/70s/Ham-Radio-197812.pdf#page=59"
private const val W5WEU_CQ = "https://msr.zapto.org/radio/CQ-AR/1966/01%20January%201966.pdf#page=61"
private const val BICONICAL_ETS = "https://www.ets-lindgren.com/product/3110c-biconical-antenna/"
private const val BICONICAL_NIST = "https://nvlpubs.nist.gov/nistpubs/jres/68D/jresv68Dn2p165_A1b.pdf"

private const val T2FD_WIKIPEDIA = "https://en.wikipedia.org/wiki/T2FD_antenna"
private const val T2FD_COUNTRYMAN = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1949-06.pdf"
private const val T2FD_CEBIK = "https://antenna2.github.io/cebik/content/wire/t2fd.html"

private const val RHOMBIC_WIKIPEDIA = "https://en.wikipedia.org/wiki/Rhombic_antenna"
private const val RHOMBIC_BELL = "https://www.nokia.com/bell-labs/publications-and-media/publications/horizontal-rhombic-antennas/"
private const val RHOMBIC_CEBIK = "https://antenna2.github.io/cebik/content/wire/lw4.html"
private const val OPEN_RHOMBIC_ARRL = "https://hamradio.vazenterprises.com/wp-content/uploads/The-ARRL-antenna-book-by-R.-Dean-Straw-z-lib.org_-1.pdf#page=335"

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
private const val MOBILE_DISTRIBUTED_HELIX_WIKIPEDIA = "https://en.wikipedia.org/wiki/Helical_antenna#Mobile_HF_helicals"
private const val MOBILE_END_FED_HALF_WAVE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Whip_antenna"
private const val DIRECTION_FINDING_WIKIPEDIA = "https://en.wikipedia.org/wiki/Amateur_radio_direction_finding"
private const val DIRECTION_FINDING_IARU = "https://www.ardf-r2.org/wb6byu/getting_started_bearings.shtml"
private const val FERRITE_DIRECTION_FINDER_DARC = "https://ardf.darc.de/contest/technik/fpe80d.htm"
private const val DIRECTION_FINDING_EQUIPMENT_IARU = "https://www.ardf-r2.org/equipment/"
private const val G4NNA_DIRECTION_FINDER_RADCOM = "https://electronicsandbooks.com/edt/manual/Magazine/R/RadCom%20RSGB%20UK/RSGB%20RadCom%201983/RSGB%20Radcom%201983%2010.pdf#page=40"
private const val BROADCAST_T_WIRE_WIKIPEDIA = "https://en.wikipedia.org/wiki/T-antenna"
private const val BROADCAST_T_WIRE_ITU = "https://www.itu.int/en/ITU-R/terrestrial/broadcast/Pages/LFMF.aspx"
private const val BROADCAST_LONG_WIRE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Random_wire_antenna"
private const val DL2ANM_WIKIPEDIA = "https://en.wikipedia.org/wiki/Shortwave_broadband_antenna"
private const val TV_VHF_WIKIPEDIA = "https://en.wikipedia.org/wiki/Television_antenna"
private const val TV_VHF_YAGI_WIKIPEDIA = "https://en.wikipedia.org/wiki/Yagi%E2%80%93Uda_antenna"
private const val CB_MINI_PHASED_BEAM_WIKIPEDIA = "https://en.wikipedia.org/wiki/Phased_array"
private const val HANDHELD_CB_WHIP_WIKIPEDIA = "https://en.wikipedia.org/wiki/Citizens_band_radio#Antennas"
private const val HANDHELD_CB_WHIP_MIDLAND = "https://support.midlandusa.com/hc/en-us/articles/34305040047639-Midland-75-785-CB-Radio-Owner-s-Manual"
private const val MOBILE_CB_WHIP_SIRIO = "https://www.sirioantenne.it/en/products/hf/turbo-blue-line-series"
private const val CB_BASE_FIVE_EIGHTHS_WIKIPEDIA = "https://en.wikipedia.org/wiki/Monopole_antenna"
private const val CB_BASE_FIVE_EIGHTHS_SIRIO = "https://www.sirioantenne.it/en/products/hf/sirio-827"
private const val AXIAL_HELIX_KRAUS = "https://astro.abhinav.ac.in/Literature/Antennae/Kraus_Helix_Idea.pdf"
private const val AXIAL_HELIX_CEBIK = "https://antenna2.github.io/cebik/content/ao/ao15.html"

private const val QUAGI_OVERBECK_QST = "https://www.worldradiohistory.com/Archive-DX/QST/60s/QST-1977-04.pdf"
private const val QUAGI_OVERBECK_RETROSPECTIVE = "https://k5nrh.com/wp-content/uploads/2023/03/The-Quagi-Antenna-Turns-30.pdf"

private const val DOUBLE_QUAD_WIKIPEDIA = "https://en.wikipedia.org/wiki/Quad_antenna"
private const val LOW_BASE_QUAD_PATENT = "https://patents.google.com/patent/US4021811A/en"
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

private const val QUAD_HISTORY_WIKIPEDIA = "https://en.wikipedia.org/wiki/Quad_antenna#History"
private const val SWISS_QUAD_PATENT = "https://patents.google.com/patent/CH384644A/en"
private const val WA0UDJ_TRIBAND_DELTA_GROSSMANN_QST = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1969-12.pdf#page=54"
private const val WA0UDJ_TRIBAND_DELTA_MCCOY_QST = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1969-01.pdf#page=31"
private const val VK2ABQ_CEBIK = "https://antenna2.github.io/cebik/content/wire/4.html"
private const val VK2ABQ_PRITCHARD = "https://www.worldradiohistory.com/UK/Practical-Wireless/80s/PW-1987-02.pdf#page=25"
private const val W4NNQ_KRIDLER = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1962-01.pdf#page=37"
private const val KC6T_QUAD_STEIN = "https://www.qsl.net/xe1cdx/Hamdocs/multiband/Five-Band%20Two%20Elements%20Quad%20for%2020%20through%2010%20mts.pdf"
private const val CQPA_ORR = "https://kauaiamateurradioclub.org/AllAboutCubicalQuadAntennas.pdf#page=33"
private const val W8FYR_DUAL_BAND_YAGI_CEBIK = "https://antenna2.github.io/cebik/content/yagi/sy.html"
private const val KH6OR_DUAL_BAND_YAGI_ORR_HANDBOOK = "https://13pr184.eu/wp-content/uploads/2022/11/Beam-antenna-handbook.pdf#page=51"
private const val HB9ADQ_MULTIBAND_DELTA_HAM_RADIO = "https://www.worldradiohistory.com/Archive-DX/Ham%20Radio/80s/Ham-Radio-198812.pdf#page=26"
private const val DELTA_LOOP_GEOMETRY_WIKIPEDIA = "https://de.wikipedia.org/wiki/Delta-Schleife"
private const val VK2AOU_TRIBAND_QUAD_RUCKERT_AMATEUR_RADIO = "https://www.americanradiohistory.com/AUSTRALIA/Amateur-Radio/Amateur-Radio-AU-1970.pdf#page=153"
private const val VK2AOU_TRIBAND_QUAD_RUCKERT_QST = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1969-03.pdf#page=52"
private const val DJ4VM_MULTIBAND_QUAD_BOLDT_HAM_RADIO = "https://www.worldradiohistory.com/Archive-DX/Ham%20Radio/60s/Ham-Radio-196908.pdf#page=43"
private const val DJ4VM_MULTIBAND_QUAD_BOLDT_AMATEUR_RADIO = "https://www.worldradiohistory.com/AUSTRALIA/Amateur-Radio/60s/Amateur-Radio-AU-1969.pdf#page=131"
private const val SWISS_QUAD_BAUMGARTNER = "https://electronicsandbooks.com/edt/manual/Magazine/R/RSGB%20Bulletin/1964/RSGB%20Bulletin%201964%2006.pdf#page=16"
private const val ANTENNA_ARTICLE_INDEX = "https://www.antennenstreifzug.de/antennen/inhaltsverzeichnis.htm"
private const val G4ZU_BIRDCAGE_CEBIK = "https://www.antentop.org/w4rnl.001/bc.html"
private const val G4ZU_BIRDCAGE_CQ = "https://msr.zapto.org/radio/CQ-AR/1960/04%20April%201960.pdf#page=42"
private const val G6LX_RECTANGULAR_LOOP_CEBIK = "https://antenna2.github.io/cebik/content/gup/gup17.html"
private const val REVERSIBLE_BEAM_WIKIPEDIA = "https://en.wikipedia.org/wiki/Phased_array#Description"
private const val REVERSIBLE_BEAM_ARRL = "https://www.worldradiohistory.com/BOOKSHELF-ARH/Technology/ARRL/ARRL-Antenna-Handbook-1949.pdf#page=194"
private const val ZL_SPECIAL_WIKIPEDIA = "https://en.wikipedia.org/wiki/Dipole_antenna#Dipole_arrays"
private const val ZL_SPECIAL_CEBIK = "https://antenna2.github.io/cebik/content/phase/ph3.html"
private const val ZL_SPECIAL_PRICHARD = "https://worldradiohistory.com/UK/Short-Wave-UK/50s/SWM-1950-12.pdf#page=20"
private const val W8JK_WIKIPEDIA = "https://en.wikipedia.org/wiki/John_D._Kraus"
private const val W8JK_QST = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1938-01.pdf#page=23"
private const val STERBA_CURTAIN_WIKIPEDIA = "https://en.wikipedia.org/wiki/Sterba_antenna"
private const val W1HBQ_WIKIPEDIA = "https://en.wikipedia.org/wiki/Curtain_array"
private const val STERBA_CURTAIN_PATENT = "https://patents.google.com/patent/US1885151A/en"
private const val STERBA_CURTAIN_CEBIK = "https://www.antentop.org/w4rnl.001/amod8.html"
private const val FOUR_BAY_VHF_ARRAY_WIKIPEDIA = "https://en.wikipedia.org/wiki/Antenna_array#Principle"
private const val BRUCE_ARRAY_WIKIPEDIA = "https://en.wikipedia.org/wiki/Antenna_array#Types"
private const val BRUCE_ARRAY_PATENT = "https://patents.google.com/patent/US1813143A/en"
private const val BRUCE_ARRAY_ARRL = "https://www.worldradiohistory.com/BOOKSHELF-ARH/Technology/ARRL/ARRL-Antenna-Handbook-1949.pdf#page=156"
private const val TERMINATED_V_WIKIPEDIA = "https://en.wikipedia.org/wiki/Antenna_types#Traveling_wave_antenna"
private const val TERMINATED_V_BRUCE = "https://patents.google.com/patent/US1899410A/en"
private const val TERMINATED_V_CARTER = "https://patents.google.com/patent/US2099296A/en"
private const val INVERTED_L_WIRE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Monopole_antenna#Capacitively_top-loaded_monopoles"
private const val INVERTED_L_WIRE_QST = "https://www.worldradiohistory.com/Archive-DX/QST/80s/QST-1983-01.pdf#page=22"
private const val INVERTED_L_WIRE_ARRL = "https://www.qsl.net/w/wb4bxw/books/ARRL_Antenna_Book_21st_Edition.pdf#page=195"
private const val EXTENDED_DOUBLE_ZEPP_WIKIPEDIA = "https://en.wikipedia.org/wiki/Dipole_antenna#Dipole_antennas_of_various_lengths"
private const val EXTENDED_DOUBLE_ZEPP_QST = "https://www.worldradiohistory.com/Archive-DX/QST/30s/QST-1938-06.pdf#page=14"
private const val FUCHS_WIKIPEDIA = "https://de.wikipedia.org/wiki/Langdrahtantenne#Endgespeiste_Antennen"
private const val FUCHS_QST = "https://www.worldradiohistory.com/Archive-DX/QST/20s/QST-1928-07.pdf#page=39"
private const val FUCHS_DARC = "https://50ohm.de/NE_antennenformen_2.html"
private const val END_FED_ZEPP_WIKIPEDIA = "https://en.wikipedia.org/wiki/Dipole_antenna#Half-wave_dipole"
private const val END_FED_ZEPP_ARRL = "https://www.worldradiohistory.com/BOOKSHELF-ARH/Technology/ARRL/ARRL-Antenna-Handbook-1949.pdf#page=91"
private const val WINDOM_WIKIPEDIA = "https://en.wikipedia.org/wiki/Shortwave_broadband_antenna#Examples"
private const val WINDOM_QST = "https://www.worldradiohistory.com/INTERNATIONAL/QST/QST-1929-09.pdf"
private const val ACTIVE_LOOP_WIKIPEDIA = "https://en.wikipedia.org/wiki/Loop_antenna#Small_receiving_loops"
private const val ACTIVE_LOOP_LZ1AQ_DESIGN = "https://lz1aq.signacor.com/docs/wsml/wideband-active-sm-loop-antenna.htm"
private const val ACTIVE_LOOP_LZ1AQ_MODEL = "https://active-antenna.eu/tech-docs/wideband-small-receiving-loop-simplified.pdf"
private const val ACTIVE_MONOPOLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Active_antenna"
private const val ACTIVE_MONOPOLE_PA3FWM_PRINCIPLE = "https://www.pa3fwm.nl/technotes/tn07.html"
private const val ACTIVE_MONOPOLE_PA3FWM_CIRCUIT = "https://www.pa3fwm.nl/projects/miniwhip/"
private const val FERRITE_ROD_WIKIPEDIA = "https://en.wikipedia.org/wiki/Loop_antenna#Ferrite_loop_antenna"
private const val FERRITE_ROD_AN383 = "https://www.skyworksinc.com/-/media/Skyworks/SL/documents/public/application-notes/AN383.pdf"
private const val MOBILE_HF_WHIP_WIKIPEDIA = "https://en.wikipedia.org/wiki/Whip_antenna#Electrically_short_whips"
private const val MOBILE_HF_WHIP_ARRL = "https://arrl.org/files/file/Technology/tis/info/pdf/0004033.pdf"
private const val WINDOW_QUAD_DC4FS = "https://www.funkerstammtisch.de/downloads/Antennen/Fensterquad%20-%20Monoquad.pdf"
private const val WINDOW_QUAD_WIMO = "https://www.wimo.com/en/antennas/vhf-uhf-shf-antennas/14303"
private const val X_QUAD_MANUAL = "https://www.wimo.com/media/akeneo_connector/media_files/1/8/18011_X_Quad_70cm_Antenna_Manual_DE_EN_2b29.pdf"
private const val DDRR_PATENT = "https://patents.google.com/patent/US3151328A/en"
private const val HALF_WAVE_DDRR_WIKIPEDIA = "https://en.wikipedia.org/wiki/Ground_plane"
private const val HALF_WAVE_DDRR_HORN = "https://electronicsandbooks.com/edt/manual/Articles/Antennas%20Homemade/The_half_wave_DDRR_antenna_1967.pdf#page=4"
private const val VERTICAL_COLLINEAR_WIKIPEDIA = "https://en.wikipedia.org/wiki/Collinear_antenna_array"
private const val RINGO_RANGER_MANUAL = "https://rigpix.com/antennas/cushcraft_arx-series_manual.pdf"
private const val ISOPOLE_MANUAL = "https://www.qsl.net/bandasaltas/files/Isopole%20AEA.pdf"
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
private const val DL6MH_FUNKSCHAU = "https://www.worldradiohistory.com/INTERNATIONAL/Funkschau/1955/Funkschau-1955-17.pdf#page=21"
private const val ANGLED_PLANAR_FUNKSCHAU = "https://www.worldradiohistory.com/INTERNATIONAL/Funkschau/1965/Funkschau-1965-05.pdf"
private const val ROD_FAN_PRACTICAL = "https://practicalantennas.com/designs/dipole/fan/"
private const val BOW_TIE_WIKIPEDIA = "https://de.wikipedia.org/wiki/Schmetterlingsantenne"
private const val DL7QZ_WIKIPEDIA = "https://de.wikipedia.org/wiki/Quadantenne"
private const val PAIRED_HELIX_BROADCAST = "https://www.worldradiohistory.com/Archive-All-BC-Engineering/BE/60s/BE-1964-01.pdf"

private const val OK1DE_ORIGINAL = "https://www.ok2kkw.com/next/ok1de_1962.htm"

private const val PARABOLIC_ANTENNA_WIKIPEDIA = "https://en.wikipedia.org/wiki/Parabolic_antenna"
private const val SATELLITE_DISH_EUMETSAT = "https://resources.eumetrain.org/data/7/727/MTG-EW/LectureSlides/MTG_Data%20Access_EUMETrain.pdf#page=14"
private const val PRIME_FOCUS_JONSA = "https://www.jonsa.com.tw/prime-antenna-solutions"

private const val OFFSET_DISH_WIKIPEDIA = "https://en.wikipedia.org/wiki/Offset_dish_antenna"
private const val OFFSET_DISH_KATHREIN = "https://www.kathrein-ds.com/en/produkt/cas-80/"

private const val CASSEGRAIN_WIKIPEDIA = "https://en.wikipedia.org/wiki/Cassegrain_antenna"
private const val CASSEGRAIN_NASA = "https://ntrs.nasa.gov/api/citations/19700023213/downloads/19700023213.pdf#page=51"
private const val CASSEGRAIN_NRAO = "https://library.nrao.edu/public/memos/vla/misc/VLAU_20.pdf#page=26"
private const val CASSEGRAIN_ESA = "https://cesar.esa.int/index.php?LookingFor=8&Section=Observatories_Radio_Telescope"

private const val GREGORIAN_WIKIPEDIA = "https://en.wikipedia.org/wiki/Gregorian_telescope"
private const val GREGORIAN_NASA = "https://ntrs.nasa.gov/api/citations/19740000041/downloads/19740000041.pdf?attachment=true#page=2"
private const val GREGORIAN_PHOTOS = "https://www.mpifr-bonn.mpg.de/412820/eric_kreindl"
private const val GREGORIAN_MIRRORS = "https://eff100mwiki.mpifr-bonn.mpg.de/doku.php?id=information_for_astronomers%3Auser_guide%3Aantenna"
private const val GREGORIAN_RECEIVERS = "https://eff100mwiki.mpifr-bonn.mpg.de/doku.php?id=information_for_astronomers%3Arx_list"

private const val OFFSET_CASSEGRAIN_VLBA_REPORT = "https://library.nrao.edu/public/memos/vlba/tech/VLBATR_15A.pdf#page=12"
private const val OFFSET_CASSEGRAIN_VLBA_PHOTOS = "https://www.vlba.nrao.edu/antennatour/dish.shtml"
private const val OFFSET_CASSEGRAIN_VLBA_FEEDS = "https://www.vlba.nrao.edu/antennatour/feedmount.shtml"
private const val OFFSET_CASSEGRAIN_VLBA_SIGNAL_PATH = "https://science.nrao.edu/facilities/vlba/docs/manuals/oss2019B/sig-proc/signal-path"

private const val GREEN_BANK_WIKIPEDIA = "https://en.wikipedia.org/wiki/Green_Bank_Telescope"
private const val GREEN_BANK_GUIDE = "https://greenbankobservatory.org/wp-content/uploads/2017/06/GBTog.pdf#page=25"
private const val GREEN_BANK_SPECIFICATION = "https://greenbankobservatory.org/about/telescopes/gbt/"
private const val GREEN_BANK_RECEIVERS = "https://greenbankobservatory.org/portal/gbt/instruments/"
private const val GREEN_BANK_PHOTO = "https://commons.wikimedia.org/wiki/File:Green_Bank_Telescope_-_Gregorian_focus_operation.jpg"

private const val FLAT_SATELLITE_PANEL_WIKIPEDIA = "https://en.wikipedia.org/wiki/Patch_antenna"
private const val FLAT_SATELLITE_PANEL_KATHREIN = "https://www.kathrein-ds.com/en/produkt/bas-65/"
private const val FLAT_SATELLITE_PANEL_SUBARRAY = "https://stars.library.ucf.edu/facultybib1990/2081/"
private const val FLAT_SATELLITE_PANEL_PATENT = "https://data.epo.org/publication-server/rest/v1.2/patents/EP0266925NWA1/document.pdf#page=2"

private const val BROADCAST_MAST_RADIATOR_WIKIPEDIA = "https://en.wikipedia.org/wiki/Blaw-Knox_tower"
private const val BROADCAST_MAST_RADIATOR_REGISTER = "https://npgallery.nps.gov/GetAsset/0c62fb27-6072-41e0-9a67-dc92e44e3151#page=7"
private const val BROADCAST_MAST_RADIATOR_WSM = "https://wsmradio.com/about/"
private const val BROADCAST_MAST_RADIATOR_PHOTO = "https://commons.wikimedia.org/wiki/File:WSM_tower_2002-03-05.jpg"

private const val FRANKLIN_BROADCAST_MAST_WIKIPEDIA = "https://en.wikipedia.org/wiki/Mast_radiator"
private const val FRANKLIN_BROADCAST_MAST_BBC = "https://downloads.bbc.co.uk/rd/pubs/reports/1970-20.pdf#page=8"
private const val FRANKLIN_BROADCAST_MAST_BROADCASTING = "https://www.worldradiohistory.com/Archive-BC/BC-1948/1948-06-14-BC.pdf#page=84"
private const val FRANKLIN_BROADCAST_MAST_ARCHIVE = "https://www.oldradio.com/archives/stations/ccs/kfbkpix.htm"
private const val FRANKLIN_BROADCAST_MAST_VISIT = "https://www.fybush.com/sites/2005/site-051028.html"
private const val FRANKLIN_BROADCAST_MAST_STATION = "https://www.iheart.com/live/newsradio-931-1530-kfbk-217/"

private const val TWO_TOWER_MEDIUM_WAVE_ARRAY_WIKIPEDIA = "https://en.wikipedia.org/wiki/Directional_antenna"
private const val TWO_TOWER_MEDIUM_WAVE_ARRAY_WILMOTTE = "https://www.worldradiohistory.com/Archive-Radio-Engineering/30s/1934/Radio-Engineering-1934-06.pdf#page=14"
private const val TWO_TOWER_MEDIUM_WAVE_ARRAY_HISTORY = "https://www.worldradiohistory.com/Archive-All-BC-Engineering/Radio-Guide/2003/Radio-Guide-2003-05.pdf#page=4"
private const val TWO_TOWER_MEDIUM_WAVE_ARRAY_ERI = "https://eriinc.com/wdae-am-620-tampa-st-petersburg-the-first-directional-am-array/"
private const val TWO_TOWER_MEDIUM_WAVE_ARRAY_PHOTO = "https://www.fybush.com/sites/2011/site-111014.html"

private const val HF_FAN_DIPOLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Shortwave_broadband_antenna"
private const val HF_FAN_DIPOLE_DK7ZB = "https://www.qsl.net/dk7zb/Wire-Antennas/fandipoles.htm"
private const val HF_FAN_DIPOLE_JOTA = "https://www.scout.or.jp/wp-content/uploads/2025/05/2024-Jota-Joti-Manual-for-amateur-radio-activity-ENG.pdf#page=52"

private const val HF_QUADRANT_WIKIPEDIA = "https://en.wikipedia.org/wiki/Cage_aerial"
private const val HF_QUADRANT_WELLS = "https://www.blunham.com/Radar/SignalsMuseum/PDFs/Aerials/TheQuadrantAerial.pdf#page=2"
private const val HF_QUADRANT_MOOSBRUNN = "https://commons.wikimedia.org/wiki/File:Moosbrunn_Quadrantantennen.JPG"
private const val HF_QUADRANT_BEAUMONT = "https://www.mwrs.org.au/wp-content/uploads/2016/05/014_Quadrant_Aerial_v3.pdf"
private const val HF_QUADRANT_HQ = "https://www.antenna.be/hq.html"

private const val HF_CURTAIN_HRS_WIKIPEDIA = "https://en.wikipedia.org/wiki/Curtain_array"
private const val HF_CURTAIN_HRS_ITU = "https://www.itu.int/dms_pubrec/itu-r/rec/bs/R-REC-BS.1698-0-200502-S%21%21PDF-E.pdf#page=39"
private const val HF_CURTAIN_HRS_APC = "https://www.antenna.be/ant-hr445.html"
private const val HF_CURTAIN_HRS_MOOSBRUNN = "https://commons.wikimedia.org/wiki/File:Moosbrunn_Doppelwandantenne_300kW.JPG"
private const val HF_CURTAIN_HRS_BBC = "https://www.worldradiohistory.com/UK/BBC/BBC-Books/50%20Years%20of%20Transmitting%20at%20BBC%20Wooferton%201943-1993.pdf#page=8"

private const val VHF_FOUR_DIPOLE_PANEL_WIKIPEDIA = "https://en.wikipedia.org/wiki/Reflective_array_antenna"
private const val VHF_FOUR_DIPOLE_PANEL_MARCONI = "https://themarconifamily.pbworks.com/w/file/fetch/108778783/1968%20Section%20D%20-%20Broadcasting%20Transmitter%20equipment%20-%20Part%202.pdf#page=20"
private const val VHF_FOUR_DIPOLE_PANEL_BELCO = "https://belcoproducts.com/antenna-pdf/BAN010A_r01.pdf#page=1"
private const val VHF_FOUR_DIPOLE_PANEL_ITU = "https://www.itu.int/dms_pubrec/itu-r/rec/bs/r-rec-bs.1195-1-201301-i%21%21pdf-e.pdf#page=15"

private const val VHF_UHF_EIGHT_DIPOLE_PANEL_WIKIPEDIA = "https://en.wikipedia.org/wiki/Reflective_array_antenna"
private const val VHF_UHF_EIGHT_DIPOLE_PANEL_BELCO = "https://www.belcoproducts.com/prodotti/wp-content/uploads/BAN02.pdf"
private const val VHF_UHF_EIGHT_DIPOLE_PANEL_BELCO_PAGE = "https://www.belcoproducts.com/prodotti/prodotto/02/"
private const val VHF_UHF_EIGHT_DIPOLE_PANEL_MARCONI = "https://themarconifamily.pbworks.com/w/file/fetch/108778783/1968%20Section%20D%20-%20Broadcasting%20Transmitter%20equipment%20-%20Part%202.pdf#page=22"
private const val VHF_UHF_EIGHT_DIPOLE_PANEL_ITU = "https://www.itu.int/dms_pubrec/itu-r/rec/bs/r-rec-bs.1195-1-201301-i%21%21pdf-e.pdf#page=15"

private const val UHF_FOUR_FACE_BROADCAST_ARRAY_WIKIPEDIA = "https://en.wikipedia.org/wiki/Phased_array"
private const val UHF_FOUR_FACE_BROADCAST_ARRAY_KATHREIN = "https://www.kathrein-bca.com/files/vorstellung-neues-uhf-antennenfeld-fuer-stahltraeger-en-09-2023.pdf"
private const val UHF_FOUR_FACE_BROADCAST_ARRAY_MARCONI = "https://themarconifamily.pbworks.com/w/file/fetch/108778783/1968%20Section%20D%20-%20Broadcasting%20Transmitter%20equipment%20-%20Part%202.pdf#page=22"
private const val UHF_FOUR_FACE_BROADCAST_ARRAY_BBC = "https://themarconifamily.pbworks.com/w/file/fetch/123803745/Marconi%20News%20No.9%20June%201968.pdf#page=3"

private const val HORN_REFLECTOR_RELAY_WIKIPEDIA = "https://en.wikipedia.org/wiki/Horn_antenna#Horn-reflector_antenna"
private const val HORN_REFLECTOR_RELAY_BELL = "https://vintage-phones.com/phonefiles/Bell%20System%20Practices%20000-000-000%20to%20%20500-000-000/402-421-201_I5.pdf#page=3"
private const val HORN_REFLECTOR_RELAY_PHOTO = "https://commons.wikimedia.org/wiki/File:Hogg_horn_antennas.jpg"
private const val HORN_REFLECTOR_RELAY_LABS = "https://www.nokia.com/bell-labs/publications-and-media/publications/horn-reflector-antenna-eliminating-weather-cover-reflections/"

private const val PASSIVE_MICROWAVE_REFLECTOR_WIKIPEDIA = "https://en.wikipedia.org/wiki/Passive_repeater"
private const val PASSIVE_MICROWAVE_REFLECTOR_NTIA = "https://its.ntia.gov/publications/download/13-489.pdf#page=71"
private const val PASSIVE_MICROWAVE_REFLECTOR_MICROFLECT = "https://www.gbppr.net/splat/Passive-Repeater-Engineering.pdf"
private const val PASSIVE_MICROWAVE_REFLECTOR_KTOO = "https://www.ktoo.org/2017/06/02/mount-juneau-billboard-used-sending-microwave-signals/"

private const val MOBILE_UHF_COLLINEAR_WIKIPEDIA = "https://en.wikipedia.org/wiki/Collinear_antenna_array"
private const val MOBILE_UHF_COLLINEAR_PCTEL = "https://mm.digikey.com/Volume0/opasdata/d220001/medias/docus/7160/PCTEL2010MobileAntennas.pdf#page=29"
private const val MOBILE_UHF_COLLINEAR_DPD = "https://dpdproductions.com/products/custom-400-mhz-double-5-8-wave-mobile-antenna"

private const val MARINE_HF_WHIP_WIKIPEDIA = "https://en.wikipedia.org/wiki/Maritime_mobile_amateur_radio"
private const val MARINE_HF_WHIP_BANTEN = "https://www.banten.it/en/hfssb/206-800-navy-2p.html"
private const val MARINE_HF_WHIP_ICOM = "https://www.icomamerica.com/lineup/options/AT-140/"
private const val MARINE_HF_WHIP_MANUAL = "https://www.fujiyachts.net/manuals/Icom%20AT-140.pdf#page=4"

private const val MARINE_CROSSED_LOOP_DF_WIKIPEDIA = "https://en.wikipedia.org/wiki/Bellini%E2%80%93Tosi_direction_finder"
private const val MARINE_CROSSED_LOOP_DF_MARCONI = "https://www.invaluable.com/auction-lot/marconi-goniometer-radio-antenna-extremely-rare-m-372-c-c4341999f8"
private const val MARINE_CROSSED_LOOP_DF_IALA = "https://www.iala.int/wiki/dictionary/index.php/Bellini-Tosi_direction_finder"
private const val MARINE_CROSSED_LOOP_DF_NAVIGATION = "https://api.pageplace.de/preview/DT0400.9781134963102_A23794260/preview-9781134963102_A23794260.pdf#page=43"
private const val MARINE_CROSSED_LOOP_DF_JAPAN = "https://bunka.nii.ac.jp/heritages/detail/212115"

private const val ADCOCK_H_DIRECTION_FINDER_WIKIPEDIA = "https://en.wikipedia.org/wiki/Adcock_antenna"
private const val ADCOCK_H_DIRECTION_FINDER_PATENT = "https://patents.google.com/patent/US4636796A/en"
private const val ADCOCK_H_DIRECTION_FINDER_AN006 = "https://www.rdfproducts.com/an006_apl_01.pdf#page=9"
private const val ADCOCK_H_DIRECTION_FINDER_RDF = "https://rdfproducts.com/dfa-1333b1.htm"

private const val DOPPLER_DF_ARRAY_WIKIPEDIA = "https://en.wikipedia.org/wiki/Doppler_radio_direction_finding"
private const val DOPPLER_DF_ARRAY_AVITEC = "https://ejournals.itda.ac.id/index.php/avitec/article/download/4018/pdf#page=4"
private const val DOPPLER_DF_ARRAY_MODELS = "https://dopsys.com/direction-finding-products/direction-finder-components/"
private const val DOPPLER_DF_ARRAY_SUMMING = "https://dopsys.com/smooth-summing-results-in-excellent-df-sensitvity/"

private const val GPS_L1_QUADRIFILAR_WIKIPEDIA = "https://en.wikipedia.org/wiki/Helical_antenna"
private const val GPS_L1_QUADRIFILAR_RADIX = "https://radix2tech.com/blog/gps-quadrifilar-helix-model/"
private const val GPS_L1_QUADRIFILAR_QUECTEL = "https://quectel.com/content/uploads/2024/04/Quectel_GNSS_Antenna_Application_Note_V1.0.pdf#page=18"
private const val GPS_L1_QUADRIFILAR_ESA = "https://gssc.esa.int/navipedia/index.php/GPS_General_Introduction"
private const val GPS_L1_QUADRIFILAR_JOTRON = "https://www.jotron.com/Downloads/maritime/historic-products/Manual-Operator-and-Installation-UAIS-TR2500.pdf#page=72"
private const val GPS_L1_QUADRIFILAR_KENT = "https://kar.kent.ac.uk/35690/"

private const val AIRCRAFT_VHF_COM_BLADE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Monopole_antenna"
private const val AIRCRAFT_VHF_COM_BLADE_COMANT = "https://www.dallasavionics.com/comant/ci119.pdf"
private const val AIRCRAFT_VHF_COM_BLADE_FAA_HANDBOOK = "https://www.faa.gov/sites/faa.gov/files/pilots/FAA-H-8083-15B.pdf#page=53"
private const val AIRCRAFT_VHF_COM_BLADE_FAA_AC = "https://www.faa.gov/airports/resources/advisory_circulars/index.cfm/go/document.information/documentID/1045438"

private const val AIRCRAFT_VOR_LOC_WIKIPEDIA = "https://en.wikipedia.org/wiki/VHF_omnidirectional_range"
private const val AIRCRAFT_VOR_LOC_COMANT = "https://www.aircraftspruce.com/catalog/pdf/11-06803dims.pdf"
private const val AIRCRAFT_VOR_LOC_CSOBEECH = "https://www.csobeech.com/nav-blades.html"
private const val AIRCRAFT_VOR_LOC_FAA = "https://www.faa.gov/air_traffic/publications/ATpubs/AIM_html/chap1_section_1.html"

private const val AIRCRAFT_ILS_MARKER_WIKIPEDIA = "https://en.wikipedia.org/wiki/Marker_beacon"
private const val AIRCRAFT_ILS_MARKER_CATALOG = "https://www.euroga.org/system/1/user_files/files/000/044/333/44333/98b913962/original/General_Aviation_Antennas_Catalog.pdf#page=130"
private const val AIRCRAFT_ILS_MARKER_DRAWING = "https://edmo-sf.s3.amazonaws.com/docs/default-source/documentation/ci-118-1-product-drawing.pdf"
private const val AIRCRAFT_ILS_MARKER_FAA = "https://www.faa.gov/air_traffic/publications/ATpubs/AIM_html/chap1_section_1.html"

private const val AIRCRAFT_ILS_GLIDE_SLOPE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Instrument_landing_system"
private const val AIRCRAFT_ILS_GLIDE_SLOPE_CATALOG = "https://www.sensorantennas.com/wp-content/uploads/2024/07/S41422-6.pdf#page=1"
private const val AIRCRAFT_ILS_GLIDE_SLOPE_FAA = "https://www.faa.gov/air_traffic/publications/ATpubs/AIM_html/chap1_section_1.html"
private const val AIRCRAFT_ILS_GLIDE_SLOPE_INSTALLATION = "https://upcommons.upc.edu/server/api/core/bitstreams/b066cc1b-d05c-464d-8619-8dfa5322b11d/content#page=50"

private const val AIRCRAFT_DME_BLADE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Distance_measuring_equipment"
private const val AIRCRAFT_DME_BLADE_CATALOG = "https://kadexaero.com/wp-content/uploads/KADEX-Comant-CI-105-DME-Transponder-1.pdf#page=1"
private const val AIRCRAFT_DME_BLADE_DRAWING = "https://edmo-assets.s3.us-west-2.amazonaws.com/products/documents/ci-105/ci-105-product-drawing-320f0fd42e8e.pdf"
private const val AIRCRAFT_DME_BLADE_FAA = "https://www.faa.gov/about/office_org/headquarters_offices/ato/service_units/techops/navservices/gbng/lpdme"

private const val AIRCRAFT_SSR_TRANSPONDER_ROD_WIKIPEDIA = "https://en.wikipedia.org/wiki/Secondary_surveillance_radar"
private const val AIRCRAFT_SSR_TRANSPONDER_ROD_CATALOG = "https://www.rami.com/product/transponder_av-22/"
private const val AIRCRAFT_SSR_TRANSPONDER_ROD_DRAWING = "https://www.rami.com/wp-content/uploads/2020/03/NEW-27-3414-1-AV-22-INSTALLATION-INSTRUCTION-Rev-E.pdf"
private const val AIRCRAFT_SSR_TRANSPONDER_ROD_FAA = "https://www.faa.gov/documentLibrary/media/Advisory_Circular/AC_90-114B.pdf#page=55"

private const val AIRCRAFT_SSR_ANNULAR_SLOT_WIKIPEDIA = "https://de.wikipedia.org/wiki/Ringschlitzantenne"
private const val AIRCRAFT_SSR_ANNULAR_SLOT_CATALOG = "https://ntrs.nasa.gov/citations/19740002896"
private const val AIRCRAFT_SSR_ANNULAR_SLOT_DRAWING = "https://patents.google.com/patent/US2931036A/en"
private const val AIRCRAFT_SSR_ANNULAR_SLOT_FAA = "https://www.faa.gov/documentLibrary/media/Advisory_Circular/AC_90-114B.pdf#page=55"

private const val AIRCRAFT_COMBINED_COM_VOR_WIKIPEDIA = "https://en.wikipedia.org/wiki/VHF_omnidirectional_range"
private const val AIRCRAFT_COMBINED_COM_VOR_CATALOG = "https://www.faa.gov/documentlibrary/media/advisory_circular/ac%2043.13-2b.pdf#page=32"
private const val AIRCRAFT_COMBINED_COM_VOR_DRAWING = "https://device.report/m/2c7fafcbc46d72c0a2e70ffe84b1e8919f69008dbd7cc63edd52d3084e9a2c5c"
private const val AIRCRAFT_COMBINED_COM_VOR_FAA = "https://www.faa.gov/sites/faa.gov/files/regulations_policies/handbooks_manuals/aviation/FAA-H-8083-15B.pdf#page=53"

private const val AIRCRAFT_HF_WIRE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Random_wire_antenna"
private const val AIRCRAFT_HF_WIRE_CATALOG = "https://www.faa.gov/documentlibrary/media/advisory_circular/ac_65-15a.pdf#page=535"
private const val AIRCRAFT_HF_WIRE_DRAWING = "https://daytongranger.com/app/uploads/2022/01/45ARM300-141.pdf#page=1"
private const val AIRCRAFT_HF_WIRE_FAA = "https://data.ntsb.gov/Docket/Document/docBLOB?FileExtension=pdf&FileName=Attachment+8+-+N256TA+FAA+Records+%28FINAL%29_Redacted-Rel.pdf&ID=9964756#page=28"

private const val AIRCRAFT_ADF_CROSSED_LOOP_WIKIPEDIA = "https://en.wikipedia.org/wiki/Non-directional_beacon"
private const val AIRCRAFT_ADF_CROSSED_LOOP_CATALOG = "https://www.faa.gov/sites/faa.gov/files/2022-06/amt_airframe_hb_vol_2.pdf#page=157"
private const val AIRCRAFT_ADF_CROSSED_LOOP_DRAWING = "https://patents.google.com/patent/GB1511126A/en"
private const val AIRCRAFT_ADF_CROSSED_LOOP_FAA = "https://opendevices.ru/wp-content/uploads/2025/02/king-kr-87-maintenance-pdf-free.pdf#page=24"
private const val AIRCRAFT_ADF_CROSSED_LOOP_SPECIFICATION = "https://www.seaerospace.com/sales/product/bendixking/ka-44b/071-1234-00"

private const val AIRCRAFT_VHF_COM_SLOT_WIKIPEDIA = "https://en.wikipedia.org/wiki/Slot_antenna"
private const val AIRCRAFT_VHF_COM_SLOT_CATALOG = "https://www.scipedia.com/public/Lansink-Rotgerink_et_al_2020a"
private const val AIRCRAFT_VHF_COM_SLOT_DRAWING = "https://www.acasias-project.eu/files/D1.1%20%20Requirements%20and%20specification%20document.pdf#page=76"
private const val AIRCRAFT_VHF_COM_SLOT_FAA = "https://congress.cimne.com/emus2019/frontal/doc/EbookEMuS2019.pdf#page=111"

private const val AIRCRAFT_OMEGA_VLF_WHIP_WIKIPEDIA = "https://en.wikipedia.org/wiki/Omega_(navigation_system)"
private const val AIRCRAFT_OMEGA_VLF_WHIP_CATALOG = "https://ntrs.nasa.gov/api/citations/19770025455/downloads/19770025455.pdf?attachment=true#page=7"
private const val AIRCRAFT_OMEGA_VLF_WHIP_DRAWING = "https://openairdocs.org/ac/20-101"
private const val AIRCRAFT_OMEGA_VLF_WHIP_FAA = "https://www.govinfo.gov/content/pkg/FR-2008-08-08/pdf/E8-18133.pdf#page=1"

private const val AIRCRAFT_LORAN_A_TAIL_CAP_WIKIPEDIA = "https://en.wikipedia.org/wiki/LORAN"
private const val AIRCRAFT_LORAN_A_TAIL_CAP_CATALOG = "https://www.worldradiohistory.com/Archive-IRE/50s/IRE-1955-05.pdf#page=103"
private const val AIRCRAFT_LORAN_A_TAIL_CAP_DRAWING = "https://www.worldradiohistory.com/Archive-Electronics/50s/Electronics-1954-03.pdf#page=150"
private const val AIRCRAFT_LORAN_A_TAIL_CAP_FAA = "https://commons.wikimedia.org/wiki/File:Douglas_DC-6B,_Eastern_Air_Lines_JP7765773.jpg"

private const val AIRCRAFT_OMEGA_WING_LOOPS_WIKIPEDIA = "https://en.wikipedia.org/wiki/Omega_%28navigation_system%29"
private const val AIRCRAFT_OMEGA_WING_LOOPS_CATALOG = "https://patents.google.com/patent/GB2024522A/en"
private const val AIRCRAFT_OMEGA_WING_LOOPS_DRAWING = "https://www.itu.int/dms_pubrec/itu-r/rec/tf/R-REC-TF.768-3-199706-S%21%21PDF-E.pdf#page=22"
private const val AIRCRAFT_OMEGA_WING_LOOPS_FAA = "https://sova.si.edu/record/nasm.2017.0038"
private const val AIRCRAFT_OMEGA_WING_LOOPS_PATENT = "https://patents.google.com/patent/US4332032"

private const val AIRCRAFT_LORAN_A_TRAILING_WIRE_WIKIPEDIA = "https://en.wikipedia.org/wiki/LORAN"
private const val AIRCRAFT_LORAN_A_TRAILING_WIRE_MIT = "https://www.loran-history.info/research/loran_a/referencess/mit_volume_iv_loran.pdf#page=359"
private const val AIRCRAFT_LORAN_A_TRAILING_WIRE_RECEIVER_MANUAL = "https://www.blunham.com/Radar/SignalsMuseum/PDFs/Navigation/LoranAPN4.pdf#page=63"
private const val AIRCRAFT_LORAN_A_TRAILING_WIRE_REEL_MANUAL = "https://radionerds.com/images/e/e9/Reels_RL-41%2C_RL-42_and_Reel_Cont_Box_BC-461.pdf#page=20"
private const val AIRCRAFT_LORAN_A_TRAILING_WIRE_INSTALLATION_PHOTO = "https://aafradio.org/docs/B-24D_Radio_Service_%26_Instruction_Manual.pdf#page=58"

private const val AIRCRAFT_HF_PROBE_747_WIKIPEDIA = "https://en.wikipedia.org/wiki/Skywave"
private const val AIRCRAFT_HF_PROBE_747_TRAINING_MANUAL = "https://shashibgroup.org/elearning/PDF/General-Books/170017389-Module-13-aircraft-Aerodynamics-Structures-and-System.pdf#page=186"
private const val AIRCRAFT_HF_PROBE_747_ARCHIVE = "https://www.worldradiohistory.com/Archive-Electronic-Design/1969/Electronic-Design-V17-N15-1969-0719.pdf#page=36"
private const val AIRCRAFT_HF_PROBE_747_INSTALLATION_PHOTO = "https://www.aircraftrecognitionguide.com/boeing-747"
private const val AIRCRAFT_HF_PROBE_747_RETROFIT = "https://www.asbavionics.com/downloads/747%20HF%20Shunt%20Flyer%2010-07-2013.pdf#page=1"

private const val AIRCRAFT_HF_TAILCONE_DC9_WIKIPEDIA = "https://en.wikipedia.org/wiki/McDonnell_Douglas_MD-80"
private const val AIRCRAFT_HF_TAILCONE_DC9_CONFIGURATION_GUIDE = "https://static.bslabs.net/super80/DC-9%20Super%2080%20Configuration%20Guide.pdf#page=42"
private const val AIRCRAFT_HF_TAILCONE_DC9_TRAINING_MANUAL = "https://shashibgroup.org/elearning/PDF/General-Books/170017389-Module-13-aircraft-Aerodynamics-Structures-and-System.pdf#page=186"
private const val AIRCRAFT_HF_TAILCONE_DC9_COLLINS_CATALOG = "https://www.worldradiohistory.com/Archive-Catalogs/Collins/Collins-Communications-Equipment-1964-1965.pdf#page=47"
private const val AIRCRAFT_HF_TAILCONE_DC9_INSTALLATION_PHOTO = "https://www.aircraftrecognitionguide.com/douglas-dc-9-mcdonnell-douglas-md-80-md-90"
private const val AIRCRAFT_HF_TAILCONE_DC9_FAA = "https://upload.wikimedia.org/wikipedia/commons/b/b4/Federal_Register_1969-12-31-_Vol_34_Iss_249_%28IA_sim_federal-register-find_1969-12-31_34_249%29.pdf#page=43"

private const val AIRCRAFT_HF_FIN_A330_WIKIPEDIA = "https://en.wikipedia.org/wiki/Airbus_A330"
private const val AIRCRAFT_HF_FIN_A330_AIRBUS = "https://www.aircraft.airbus.com/sites/default/files/2025-12/AC_A330_20251201.pdf#page=192"
private const val AIRCRAFT_HF_FIN_A330_BEA = "https://bea.aero/fileadmin/documents/docspa/2009/f-cp090601.en/pdf/f-cp090601.en.pdf#page=36"
private const val AIRCRAFT_HF_FIN_A330_ATA_23 = "https://www.scribd.com/document/811816083/23-COMMUNICATIONS"
private const val AIRCRAFT_HF_FIN_A330_PA0SNY = "https://www.qsl.net/pa0sny/SNY-AM%20A330%20details.html"
private const val AIRCRAFT_HF_FIN_A330_ATA_55 = "https://lae.life/wp-content/uploads/2024/03/ATA-51-57.pdf#page=55"

private const val AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_WIKIPEDIA = "https://en.wikipedia.org/wiki/Radar_altimeter"
private const val AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_RA_4000E_MANUAL = "https://fccid.io/m/5ca5907f12fa3c56e64f8929de9d24e5b5ffaeb834757609488fd9d791204633.pdf#page=17"
private const val AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_RA_4000_MANUAL = "https://studylib.net/doc/25346723/ra4500-installation-manual-rev-j"
private const val AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_SENSOR_SYSTEMS = "https://www.sensorantennas.com/product/altimeter-antenna-10/"
private const val AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_INSTALLATION_PHOTO = "https://www.seaerospace.com/sales/product/FreeFlight/9-1203-115-00/9-1203-115-00"
private const val AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_NTIA = "https://www.ntia.doc.gov/files/ntia/publications/compendium/4200.00-4400.00_01MAR14.pdf#page=1"

private const val AIRCRAFT_WEATHER_RADAR_GWX75_WIKIPEDIA = "https://en.wikipedia.org/wiki/Weather_radar#Avionics_weather_radar"
private const val AIRCRAFT_WEATHER_RADAR_GWX75_TEXTRON_MANUAL = "https://static.garmin.com/pumac/190-02128-05_03.pdf#page=18"
private const val AIRCRAFT_WEATHER_RADAR_GWX75_GARMIN_CATALOG = "https://www8.garmin.com/aviation/brochures/gen_aviation_solutions.pdf#page=19"
private const val AIRCRAFT_WEATHER_RADAR_GWX75_INSTALLATION_MANUAL = "https://www.scribd.com/document/669568963/GWX-75-Processor-Installation-Manual"
private const val AIRCRAFT_WEATHER_RADAR_GWX75_PHENOM_MANUAL = "https://manualzz.com/doc/o/1me7pn/garmin-embraer-prodigy-100-nxi-maintenance-manual-control-and-operation"

private const val AIRCRAFT_TCAS_ANT67A_WIKIPEDIA = "https://en.wikipedia.org/wiki/Traffic_collision_avoidance_system"
private const val AIRCRAFT_TCAS_ANT67A_HONEYWELL_INSTALL = "https://studylib.net/doc/27986936/470299235-ticas-67a-instalation"
private const val AIRCRAFT_TCAS_ANT67A_HONEYWELL_GUIDE = "https://drabpol.pl/wp-content/uploads/drabpol-honeywell-pilots-guide-acas-II-cas-67a-rev-7.pdf#page=5"
private const val AIRCRAFT_TCAS_ANT67A_FAA_GUIDE = "https://www.faa.gov/documentLibrary/media/Advisory_Circular/TCAS%20II%20V7.1%20Intro%20booklet.pdf#page=12"
private const val AIRCRAFT_TCAS_ANT67A_COLLINS_STC = "https://prd-sc102-cdn.rtx.com/collinsaerospace/-/media/ca/product-assets/marketing/s/stcs/be-stcs/stc-st03269at-j3132.pdf?hash=3E617701244FA148CEC82D1488B6C50E&rev=523fa087e2974e8a8442f3e7a481a406&rid=bf1e2c065ad246dd95d80f1bbfd8be0a#page=1"

private const val AIRCRAFT_ELT_ARTEX_110773_WIKIPEDIA = "https://en.wikipedia.org/wiki/Emergency_position-indicating_radio_beacon"
private const val AIRCRAFT_ELT_ARTEX_110773_MANUFACTURER_MANUAL = "https://www.acrartex.com/wp-content/uploads/downloads/1861/ELT_345_Manual_Y1-03-0282P.pdf#page=43"
private const val AIRCRAFT_ELT_ARTEX_110773_MANUFACTURER_PRODUCT = "https://www.acrartex.com/products/elt-345-transmitter/"
private const val AIRCRAFT_ELT_ARTEX_110773_NOAA_SARSAT = "https://www.sarsat.noaa.gov/emergency-406-beacons/"
private const val AIRCRAFT_ELT_ARTEX_110773_FAA_AIP = "https://www.faa.gov/air_traffic/publications/atpubs/aIP_html/part1_gen_section_3.6.html"
private const val AIRCRAFT_ELT_ARTEX_110773_PHOTO = "https://www.ebay.com/itm/196914453833"

private const val AIRCRAFT_IRIDIUM_COMANT_CI490_WIKIPEDIA = "https://en.wikipedia.org/wiki/Iridium_satellite_constellation"
private const val AIRCRAFT_IRIDIUM_COMANT_CI490_FLIGHTCELL_DRAWING = "https://cdn.flightcell.com/drawings/antennas/DRW_ANP_010_FlightcellComantIridiumAntenna_1.0.pdf"
private const val AIRCRAFT_IRIDIUM_COMANT_CI490_FLIGHTCELL_MANUAL = "https://cdn.flightcell.com/manuals/iridium-standalone-modem/117-00020%2BRev%2B4.0%2BMOP_00010%2BInstallation%2BManual%2BReleased.pdf#page=6"
private const val AIRCRAFT_IRIDIUM_COMANT_CI490_COMANT_DATASHEET = "https://www.dallasavionics.com/comant/ci490-490.pdf#page=1"

private const val AIRCRAFT_GPS_GARMIN_GA35_WIKIPEDIA = "https://en.wikipedia.org/wiki/Wide_Area_Augmentation_System"
private const val AIRCRAFT_GPS_GARMIN_GA35_GARMIN_DRAWING = "https://static.garmin.com/pumac/190-00848-00_f.pdf#page=14"
private const val AIRCRAFT_GPS_GARMIN_GA35_GARMIN_MANUAL = "https://static.garmin.com/pumac/190-00848-00_f.pdf#page=10"
private const val AIRCRAFT_GPS_GARMIN_GA35_FAA_AIM = "https://www.faa.gov/air_traffic/publications/ATpubs/AIM_html/chap1_section_1.html"
private const val AIRCRAFT_GPS_GARMIN_GA35_PHOTO = "https://www.seaerospace.com/sales/product/Garmin/GA-35/013-00235-00"
private const val AIRCRAFT_GPS_GARMIN_GA35_GPS_INTERFACE = "https://www.navcen.uscg.gov/sites/default/files/pdf/gps/IS-GPS-200N.pdf#page=37"

private const val AIRCRAFT_STORMSCOPE_NY163_WIKIPEDIA = "https://en.wikipedia.org/wiki/Lightning_detector"
private const val AIRCRAFT_STORMSCOPE_NY163_L3_DRAWING = "https://peter-ftp.co.uk/aviation/L3--im-WX-500-RevE-unlocked.pdf#page=12"
private const val AIRCRAFT_STORMSCOPE_NY163_L3_USER_GUIDE = "https://www.manualslib.com/manual/3892534/L3-Wx-500.html"
private const val AIRCRAFT_STORMSCOPE_NY163_L3_MOUNTING = "https://peter-ftp.co.uk/aviation/L3--im-WX-500-RevE-unlocked.pdf#page=25"
private const val AIRCRAFT_STORMSCOPE_NY163_PHOTO = "https://www.nexairaeroparts.com/products/l3-communications-ny-163-antenna-stormscope-part-number-805-10930-001"
private const val AIRCRAFT_STORMSCOPE_NY163_WMO = "https://amc.namem.gov.mn/wp-content/uploads/WMO/1.%208_III-2023_en.pdf#page=299"

private const val AIRCRAFT_ADSB_RAMI_AV74_WIKIPEDIA = "https://en.wikipedia.org/wiki/Automatic_Dependent_Surveillance%E2%80%93Broadcast"
private const val AIRCRAFT_ADSB_RAMI_AV74_RAMI_DATASHEET = "https://www.rami.com/wp-content/uploads/2022/08/SP-AV-74.pdf"
private const val AIRCRAFT_ADSB_RAMI_AV74_RAMI_INSTALL = "https://www.rami.com/wp-content/uploads/2020/09/AV-74-Install-Instructions-9-2020.pdf"
private const val AIRCRAFT_ADSB_RAMI_AV74_FAA_AC = "https://www.faa.gov/documentLibrary/media/Advisory_Circular/AC_90-114C.pdf#page=6"
private const val AIRCRAFT_ADSB_RAMI_AV74_PHOTO = "https://www.aeroexpo.online/es/prod/rami/product-176676-27397.html"

private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_WIKIPEDIA = "https://en.wikipedia.org/wiki/Phased_array"
private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_HONEYWELL_DRAWING = "https://fccid.io/m/e9ba808ff36eb7940746754d1b2a8028e9da0d3e1488a4020a0a2a743596d508.pdf#page=55"
private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_HONEYWELL_BROCHURE = "https://www.honeywellaerospace.com/content/dam/aerobt/en/documents/landing-pages/brochures/N61-1449-000-000-ASPIRE200HELO-bro.pdf#page=5"
private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_HONEYWELL_DATASHEET = "https://fccid.io/m/aba82024dc7309f7abc8b9566c8d2ea5499296e3aa3c0cad6a90e76f240e7393.pdf#page=1"
private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_HONEYWELL_PRODUCT = "https://www.honeywellaerospace.com/us/en/products-and-services/products/cabin-and-cockpit/satellite-communications/antennas-and-diplexers/amt-3800.view-all"
private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_INMARSAT_NETWORK = "https://developer.inmarsat.com/technology/bgan/"

private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT700_WIKIPEDIA = "https://en.wikipedia.org/wiki/Helical_antenna"
private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT700_HONEYWELL_DRAWING = "https://fccid.io/m/e9ba808ff36eb7940746754d1b2a8028e9da0d3e1488a4020a0a2a743596d508.pdf#page=57"
private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT700_HONEYWELL_BROCHURE = "https://www.honeywellaerospace.com/content/dam/aerobt/en/documents/landing-pages/brochures/N61-1449-000-000-ASPIRE200HELO-bro.pdf#page=5"
private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT700_HONEYWELL_DATASHEET = "https://prod-edam.honeywell.com/content/dam/honeywell-edam/aero/en-us/products/cabin-and-cockpit/satellite-communications/antennas-and-diplexers/amt-700-antenna/documents/hon-aero-n61-1625-000-000-amt-700-brochure-en.pdf?download=false#page=1"
private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT700_HONEYWELL_INSTALL = "https://fccid.io/m/e9ba808ff36eb7940746754d1b2a8028e9da0d3e1488a4020a0a2a743596d508.pdf#page=83"

private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_WIKIPEDIA = "https://en.wikipedia.org/wiki/Phased_array"
private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_HONEYWELL_DRAWING = "https://fccid.io/m/e9ba808ff36eb7940746754d1b2a8028e9da0d3e1488a4020a0a2a743596d508.pdf#page=51"
private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_HONEYWELL_BROCHURE = "https://aerospace.honeywell.com/content/dam/aerobt/en/documents/learn/products/satellite-communications/broucheres/A60-1412-000-006-Aspire200-bro_New.pdf#page=4"
private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_HONEYWELL_DATASHEET = "https://performanceaccel.honeywell.com/~/media/Brochures/BizAvPlatforms/A60-1264-000-001-AMT1800%20Antenna.ashx#page=2"
private const val AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_HONEYWELL_PHOTO = "https://www.honeywellaerospace.com/content/dam/aerobt/en/documents/landing-pages/brochures/N61-1449-000-000-ASPIRE200HELO-bro.pdf#page=5"

private const val AIRCRAFT_SATCOM_SENSOR_S658282101_WIKIPEDIA = "https://en.wikipedia.org/wiki/Circular_polarization"
private const val AIRCRAFT_SATCOM_SENSOR_S658282101_SENSOR_DATASHEET = "https://www.sensorantennas.com/wp-content/uploads/2024/07/S65-8282-101.pdf#page=1"
private const val AIRCRAFT_SATCOM_SENSOR_S658282101_SENSOR_PRODUCT = "https://www.sensorantennas.com/product/inmarsat-aeroiridium-antenna/"
private const val AIRCRAFT_SATCOM_SENSOR_S658282101_INMARSAT_APPROVAL = "https://www.inmarsat.com/content/dam/inmarsat/corporate/support/SBB%20Type%20Approvals%20-10%20March%202023.pdf.coredownload.inline.pdf#page=34"

private const val AIRCRAFT_INMARSAT_AEROANTENNA_AT159513_WIKIPEDIA = "https://en.wikipedia.org/wiki/Diplexer"
private const val AIRCRAFT_INMARSAT_AEROANTENNA_AT159513_AEROANTENNA_MANUAL = "https://fccid.io/m/3a3a959da9f5c42bb3c83f4bd78ac3f0baf916f5cd033588b0bfd3bf9be90149.pdf#page=1"
private const val AIRCRAFT_INMARSAT_AEROANTENNA_AT159513_AEROANTENNA_DRAWING = "https://fcc.report/FCC-ID/K6KSATCOM5G/7162973.pdf#page=1"
private const val AIRCRAFT_INMARSAT_AEROANTENNA_AT159513_INMARSAT_APPROVAL = "https://www.inmarsat.com/content/dam/inmarsat/corporate/support/SBB%20Type%20Approvals%20-10%20March%202023.pdf.coredownload.inline.pdf#page=5"

private const val AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_WIKIPEDIA = "https://en.wikipedia.org/wiki/Patch_antenna"
private const val AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_FCC = "https://docs.fcc.gov/public/attachments/DOC-385903A1.pdf#page=20"
private const val AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_ASG = "https://asginc.net/wp-content/uploads/2021/03/ST04276AT.pdf#page=1"
private const val AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_GPS_WORLD = "https://www.gpsworld.com/wp-content/uploads/2017/02/GPS0217_S001_AntSurvey17_spreads-1.pdf#page=3"
private const val AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_SEA = "https://www.seaerospace.com/sales/product/AeroAntenna/AT1621-23/AT1621-23"
private const val AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_PHOTO = "https://baspartsales.com/products/at1621-23-aeroantenna-technology-dual-antenna"

private const val SATCOM_GPS_AEROANTENNA_AT1621262_WIKIPEDIA = "https://en.wikipedia.org/wiki/Bias_tee"
private const val SATCOM_GPS_AEROANTENNA_AT1621262_AEROANTENNA_DRAWING = "https://hypertech.co.il/wp-content/uploads/2015/12/AT1621-262.pdf#page=1"
private const val SATCOM_GPS_AEROANTENNA_AT1621262_APOLLO_PHOTO = "https://www.apollosatellite.com/products/aero-at1621-262-iridium-gps-patch-antenna"
private const val SATCOM_GPS_AEROANTENNA_AT1621262_HYPERTECH = "https://www.hypertech.co.il/product/gps-antennas/gps-iridium-antennas-aviation-marine-ground/"

private const val SATCOM_IRIDIUM_AEROANTENNA_AT162173_WIKIPEDIA = "https://en.wikipedia.org/wiki/Iridium_satellite_constellation"
private const val SATCOM_IRIDIUM_AEROANTENNA_AT162173_UNIVERSAT_DATASHEET = "https://universatitalia.it/wp-content/plugins/file-manager-plugin/serve-file.php?file=Iridium+Files%2FCommerciale%2FAccessories%2FIridium+Antennas%2FFixed+Mast+IRIDIUM+U-BOULT+Antenna.pdf#page=1"
private const val SATCOM_IRIDIUM_AEROANTENNA_AT162173_APOLLO_CATALOG = "https://www.apollosatellite.com/collections/antennas/products/iridium-mast-mount-u-bolt-antenna-at1621-73"
private const val SATCOM_IRIDIUM_AEROANTENNA_AT162173_SATTRANS_PHOTO = "https://www.mysatphone.com/products/iridium-fixed-mast-antenna-u-bolt"

private const val SATCOM_IRIDIUM_BEAM_RST740_WIKIPEDIA = "https://en.wikipedia.org/wiki/Bias_tee"
private const val SATCOM_IRIDIUM_BEAM_RST740_BEAM_PRODUCT = "https://beamcommunications.com/products/iridium-beam-active-antenna"
private const val SATCOM_IRIDIUM_BEAM_RST740_BEAM_INSTALL = "https://www.marinea.fi/files/products/RST740-install.pdf#page=2"
private const val SATCOM_IRIDIUM_BEAM_RST740_BEAM_DATASHEET = "https://www.marinea.fi/files/products/RST740-Active-Antenna021323500-1537966939.pdf#page=1"

private const val SATCOM_INMARSAT_BEAM_ISD700_WIKIPEDIA = "https://en.wikipedia.org/wiki/Geostationary_orbit"
private const val SATCOM_INMARSAT_BEAM_ISD700_BEAM_PRODUCT = "https://beamcommunications.com/products/inmarsat-beam-fixed-directional-antenna-passive"
private const val SATCOM_INMARSAT_BEAM_ISD700_BEAM_INSTALL = "https://www.remotesatellite.com/supportdocs/support/beam/Isat%20Dock%20Fixed%20Passive%20Antenna%20Quick%20Start%20Guide.pdf#page=2"
private const val SATCOM_INMARSAT_BEAM_ISD700_BEAM_DATASHEET = "https://www.marinea.fi/files/products/ISD700-Directional-Fixed-Antenna080966600-1537880379.pdf#page=1"

private const val SATCOM_INMARSAT_BEAM_ISD710_WIKIPEDIA = "https://en.wikipedia.org/wiki/Omnidirectional_antenna"
private const val SATCOM_INMARSAT_BEAM_ISD710_BEAM_PRODUCT = "https://beamcommunications.com/products/inmarsat-beam-mast-pole-marine-antenna-active"
private const val SATCOM_INMARSAT_BEAM_ISD710_BEAM_INSTALL = "https://m-cramer.shop/documents/0371_ISD710_Installation_manual.pdf#page=2"
private const val SATCOM_INMARSAT_BEAM_ISD710_BEAM_DATASHEET = "https://www.marinea.fi/files/products/ISD2MARINE-Manual-Web.pdf#page=17"

private const val SATCOM_INMARSAT_BEAM_ISD720_WIKIPEDIA = "https://en.wikipedia.org/wiki/Inmarsat"
private const val SATCOM_INMARSAT_BEAM_ISD720_BEAM_PRODUCT = "https://beamcommunications.com/products/inmarsat-beam-bolt-mount-transport-antenna-active"
private const val SATCOM_INMARSAT_BEAM_ISD720_BEAM_INSTALL = "https://cdn.shopify.com/s/files/1/1024/1235/3668/files/beam-482b0200dc24-USRMAN006302-BOLT-AntennaGuide-web.pdf?v=1792643856#page=2"
private const val SATCOM_INMARSAT_BEAM_ISD720_BEAM_DATASHEET = "https://cdn.shopify.com/s/files/1/1024/1235/3668/files/beam-c5f91d81a296-ISD720_Bolt_Mount_Transport_Antenna_Active_2.pdf?v=1792643856"

private const val SATCOM_IRIDIUM_BEAM_RST702_WIKIPEDIA = "https://en.wikipedia.org/wiki/Iridium_satellite_constellation"
private const val SATCOM_IRIDIUM_BEAM_RST702_BEAM_PRODUCT = "https://beamcommunications.com/products/iridium-beam-mast-dual-mode-antenna"
private const val SATCOM_IRIDIUM_BEAM_RST702_BEAM_INSTALL = "https://cdn.shopify.com/s/files/1/1024/1235/3668/files/beam-8e4ab9d38a5a-USRMAN004303_Beam_Antenna_RST700-702_Installation_Guide.pdf?v=1792643919"
private const val SATCOM_IRIDIUM_BEAM_RST702_BEAM_DATASHEET = "https://cdn.shopify.com/s/files/1/1024/1235/3668/files/beam-50f9ed80e25d-Installation_Guide_RST702.pdf?v=1792643919"

private const val SATCOM_IRIDIUM_BEAM_RST202_WIKIPEDIA = "https://en.wikipedia.org/wiki/Satellite_navigation"
private const val SATCOM_IRIDIUM_BEAM_RST202_BEAM_PRODUCT = "https://beamcommunications.com/products/beam-mast-pole-rail-mount-dual-mode-antenna"
private const val SATCOM_IRIDIUM_BEAM_RST202_BEAM_INSTALL = "https://cdn.shopify.com/s/files/1/1024/1235/3668/files/beam-9f6068fe92ff-rst202-beam-mast-pole-rail-installation-guide.pdf?v=1792643856#page=2"
private const val SATCOM_IRIDIUM_BEAM_RST202_BEAM_DATASHEET = "https://cdn.shopify.com/s/files/1/1024/1235/3668/files/beam-18e02be0a8d1-Certificate_of_Compliance_-_C65000_-_REV-A.pdf?v=1792643856"

private const val SATCOM_IRIDIUM_BEAM_RST205_WIKIPEDIA = "https://en.wikipedia.org/wiki/Iridium_satellite_constellation"
private const val SATCOM_IRIDIUM_BEAM_RST205_BEAM_PRODUCT = "https://beamcommunications.com/products/beam-magnetic-dual-mode-antenna-heavy-duty"
private const val SATCOM_IRIDIUM_BEAM_RST205_BEAM_INSTALL = "https://cdn.shopify.com/s/files/1/1024/1235/3668/files/beam-86e2db357a21-rst205-installation-guide.pdf?v=1792643856#page=2"
private const val SATCOM_IRIDIUM_BEAM_RST205_BEAM_DATASHEET = "https://cdn.shopify.com/s/files/1/1024/1235/3668/files/beam-6aad81837e85-rst205-beam-magnetic-dual-mode-antenna-datasheet.pdf?v=1792643856"

private const val SATCOM_IRIDIUM_BEAM_RST714B_WIKIPEDIA = "https://en.wikipedia.org/wiki/Iridium_satellite_constellation"
private const val SATCOM_IRIDIUM_BEAM_RST714B_BEAM_PRODUCT = "https://beamcommunications.com/products/beam-single-mode-whip-antenna"
private const val SATCOM_IRIDIUM_BEAM_RST714B_BEAM_INSTALL = "https://www.marinea.fi/files/products/rst714b-installation-guide.pdf#page=2"
private const val SATCOM_IRIDIUM_BEAM_RST714B_BEAM_DATASHEET = "https://www.marinea.fi/files/products/rst714B-datasheet.pdf#page=1"

private const val SATCOM_IRIDIUM_BEAM_RST703_WIKIPEDIA = "https://en.wikipedia.org/wiki/Patch_antenna"
private const val SATCOM_IRIDIUM_BEAM_RST703_BEAM_PRODUCT = "https://beamcommunications.com/products/iridium-beam-patch-dual-mode-antenna"
private const val SATCOM_IRIDIUM_BEAM_RST703_BEAM_INSTALL = "https://cdn.shopify.com/s/files/1/1024/1235/3668/files/beam-fa2bf33994fc-Beam_Antenna_RST703.pdf?v=1792643941"
private const val SATCOM_IRIDIUM_BEAM_RST703_BEAM_DATASHEET = "https://www.remotesatellite.com/supportdocs/support/iridium/IridiTRAK-Quick-Start-Guide.pdf#page=2"

private const val SATCOM_THURAYA_SCAN_62100_WIKIPEDIA = "https://en.wikipedia.org/wiki/Thuraya"
private const val SATCOM_THURAYA_SCAN_62100_BEAM_PRODUCT = "https://www.satcomdv.ru/files/thuraya_ip_antenna_userguide_en.pdf#page=5"
private const val SATCOM_THURAYA_SCAN_62100_BEAM_INSTALL = "https://www.satcomdv.ru/files/thuraya_ip_antenna_userguide_en.pdf#page=7"
private const val SATCOM_THURAYA_SCAN_62100_BEAM_DATASHEET = "https://www.asiasatellite.co/media/wysiwyg/PDFs/Internet/Thuraya/SCAN/Active-SCAN-Fact-Sheet-62100.pdf#page=2"

private const val SATCOM_THURAYA_SPACECOM_IP221_WIKIPEDIA = "https://en.wikipedia.org/wiki/Thuraya"
private const val SATCOM_THURAYA_SPACECOM_IP221_BEAM_PRODUCT = "https://www.spacecom.dk/_files/ugd/f850cd_29694060b76943c09c8f9de4887cbd76.pdf#page=3"
private const val SATCOM_THURAYA_SPACECOM_IP221_BEAM_INSTALL = "https://www.spacecom.dk/_files/ugd/f850cd_29694060b76943c09c8f9de4887cbd76.pdf#page=6"
private const val SATCOM_THURAYA_SPACECOM_IP221_BEAM_DATASHEET = "https://www.spacecom.dk/_files/ugd/f850cd_29694060b76943c09c8f9de4887cbd76.pdf#page=8"

private const val SATCOM_THURAYA_MARINESTAR_MNB01_WIKIPEDIA = "https://en.wikipedia.org/wiki/Omnidirectional_antenna"
private const val SATCOM_THURAYA_MARINESTAR_MNB01_BEAM_PRODUCT = "https://www.thuraya.com/en/products-list/marine/thuraya-marinestar/"
private const val SATCOM_THURAYA_MARINESTAR_MNB01_BEAM_INSTALL = "https://m-cramer-satellitenservices.de/wp-content/uploads/Marine-Star-Usermanual-2.0.pdf#page=22"
private const val SATCOM_THURAYA_MARINESTAR_MNB01_BEAM_DATASHEET = "https://m-cramer-satellitenservices.de/wp-content/uploads/Marine-Star-Usermanual-2.0.pdf#page=23"

private const val SATCOM_THURAYA_COBHAM_EA1426_WIKIPEDIA = "https://en.wikipedia.org/wiki/Panel_antenna"
private const val SATCOM_THURAYA_COBHAM_EA1426_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/1615/ds1426-160910.pdf#page=1"
private const val SATCOM_THURAYA_COBHAM_EA1426_BEAM_INSTALL = "https://european-antennas.co.uk/media/7050/ds1426i4.pdf#page=1"
private const val SATCOM_THURAYA_COBHAM_EA1426_BEAM_DATASHEET = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=2"

private const val SATCOM_THURAYA_COBHAM_EA1535_WIKIPEDIA = "https://en.wikipedia.org/wiki/Panel_antenna"
private const val SATCOM_THURAYA_COBHAM_EA1535_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/7057/ds1535i3r.pdf#page=1"
private const val SATCOM_THURAYA_COBHAM_EA1535_BEAM_INSTALL = "https://www.european-antennas.co.uk/media/1657/ds1535-080710.pdf#page=1"
private const val SATCOM_THURAYA_COBHAM_EA1535_BEAM_DATASHEET = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=2"

private const val SATCOM_THURAYA_COBHAM_HOA1548_WIKIPEDIA = "https://en.wikipedia.org/wiki/Omnidirectional_antenna"
private const val SATCOM_THURAYA_COBHAM_HOA1548_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/1663/ds1548-110310.pdf#page=1"
private const val SATCOM_THURAYA_COBHAM_HOA1548_BEAM_INSTALL = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=3"
private const val SATCOM_THURAYA_COBHAM_HOA1548_BEAM_DATASHEET = "https://www.european-antennas.co.uk/media/2988/chelton-ltd-antenna-theory-product-catalogue-2021-reduced-size-i1.pdf#page=12"

private const val SATCOM_THURAYA_COBHAM_LPA1459_WIKIPEDIA = "https://en.wikipedia.org/wiki/Directional_antenna"
private const val SATCOM_THURAYA_COBHAM_LPA1459_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=2"
private const val SATCOM_THURAYA_COBHAM_LPA1459_BEAM_INSTALL = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=3"
private const val SATCOM_THURAYA_COBHAM_LPA1459_BEAM_DATASHEET = "https://www.european-antennas.co.uk/media/2988/chelton-ltd-antenna-theory-product-catalogue-2021-reduced-size-i1.pdf#page=46"

private const val SATCOM_THURAYA_COBHAM_FPA1563_WIKIPEDIA = "https://en.wikipedia.org/wiki/Directional_antenna"
private const val SATCOM_THURAYA_COBHAM_FPA1563_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/1720/ds1563.pdf#page=1"
private const val SATCOM_THURAYA_COBHAM_FPA1563_BEAM_INSTALL = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=2"
private const val SATCOM_THURAYA_COBHAM_FPA1563_BEAM_DATASHEET = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=3"

private const val SATCOM_THURAYA_COBHAM_HOA1577_WIKIPEDIA = "https://en.wikipedia.org/wiki/Omnidirectional_antenna"
private const val SATCOM_THURAYA_COBHAM_HOA1577_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=3"
private const val SATCOM_THURAYA_COBHAM_HOA1577_BEAM_INSTALL = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=2"
private const val SATCOM_THURAYA_COBHAM_HOA1577_BEAM_DATASHEET = "https://www.european-antennas.co.uk/media/2988/chelton-ltd-antenna-theory-product-catalogue-2021-reduced-size-i1.pdf#page=56"

private const val SATCOM_THURAYA_COBHAM_HOA1486_WIKIPEDIA = "https://en.wikipedia.org/wiki/Omnidirectional_antenna"
private const val SATCOM_THURAYA_COBHAM_HOA1486_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/7198/ds1486-260210r.pdf#page=1"
private const val SATCOM_THURAYA_COBHAM_HOA1486_BEAM_INSTALL = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=2"
private const val SATCOM_THURAYA_COBHAM_HOA1486_BEAM_DATASHEET = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=3"

private const val SATCOM_THURAYA_COBHAM_FPA2019_WIKIPEDIA = "https://en.wikipedia.org/wiki/Directional_antenna"
private const val SATCOM_THURAYA_COBHAM_FPA2019_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=2"
private const val SATCOM_THURAYA_COBHAM_FPA2019_BEAM_INSTALL = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=3"
private const val SATCOM_THURAYA_COBHAM_FPA2019_BEAM_DATASHEET = "https://www.european-antennas.co.uk/markets/satellite/thuraya/"

private const val SATCOM_THURAYA_COBHAM_HOA1977_WIKIPEDIA = "https://en.wikipedia.org/wiki/Omnidirectional_antenna"
private const val SATCOM_THURAYA_COBHAM_HOA1977_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=3"
private const val SATCOM_THURAYA_COBHAM_HOA1977_BEAM_INSTALL = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=2"
private const val SATCOM_THURAYA_COBHAM_HOA1977_BEAM_DATASHEET = "https://www.european-antennas.co.uk/markets/satellite/thuraya/"

private const val SATCOM_THURAYA_COBHAM_HOA1404_WIKIPEDIA = "https://en.wikipedia.org/wiki/Omnidirectional_antenna"
private const val SATCOM_THURAYA_COBHAM_HOA1404_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/2988/chelton-ltd-antenna-theory-product-catalogue-2021-reduced-size-i1.pdf#page=12"
private const val SATCOM_THURAYA_COBHAM_HOA1404_BEAM_INSTALL = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=3"
private const val SATCOM_THURAYA_COBHAM_HOA1404_BEAM_DATASHEET = "https://www.european-antennas.co.uk/media/2988/chelton-ltd-antenna-theory-product-catalogue-2021-reduced-size-i1.pdf#page=56"

private const val SATCOM_THURAYA_COBHAM_LPA1405_WIKIPEDIA = "https://en.wikipedia.org/wiki/Directional_antenna"
private const val SATCOM_THURAYA_COBHAM_LPA1405_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/1733/ds1405.pdf"
private const val SATCOM_THURAYA_COBHAM_LPA1405_BEAM_INSTALL = "https://www.european-antennas.co.uk/media/1084/cobham-antenna-systems-antennas-for-thuraya-satellite-gps-gsm.pdf#page=3"
private const val SATCOM_THURAYA_COBHAM_LPA1405_BEAM_DATASHEET = "https://www.european-antennas.co.uk/media/2988/chelton-ltd-antenna-theory-product-catalogue-2021-reduced-size-i1.pdf#page=42"

private const val SATCOM_LBAND_CHELTON_FPA1265_WIKIPEDIA = "https://en.wikipedia.org/wiki/Directional_antenna"
private const val SATCOM_LBAND_CHELTON_FPA1265_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/7175/ds1265-230910r.pdf"
private const val SATCOM_LBAND_CHELTON_FPA1265_BEAM_INSTALL = "https://www.european-antennas.co.uk/markets/satellite/ground-fixed/"
private const val SATCOM_LBAND_CHELTON_FPA1265_BEAM_DATASHEET = "https://www.european-antennas.co.uk/media/2988/chelton-ltd-antenna-theory-product-catalogue-2021-reduced-size-i1.pdf#page=42"

private const val SATCOM_LBAND_CHELTON_FPA1258_WIKIPEDIA = "https://en.wikipedia.org/wiki/Directional_antenna"
private const val SATCOM_LBAND_CHELTON_FPA1258_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/6999/ds1258-161014r.pdf#page=1"
private const val SATCOM_LBAND_CHELTON_FPA1258_BEAM_INSTALL = "https://www.european-antennas.co.uk/media/1780/ds1258-230910.pdf#page=1"
private const val SATCOM_LBAND_CHELTON_FPA1258_BEAM_DATASHEET = "https://www.european-antennas.co.uk/media/2988/chelton-ltd-antenna-theory-product-catalogue-2021-reduced-size-i1.pdf#page=43"

private const val SATCOM_LBAND_CHELTON_AMH082_WIKIPEDIA = "https://en.wikipedia.org/wiki/Helical_antenna#Axial-mode_helical"
private const val SATCOM_LBAND_CHELTON_AMH082_BEAM_PRODUCT = "https://www.european-antennas.co.uk/media/7275/ds0082i5r.pdf"
private const val SATCOM_LBAND_CHELTON_AMH082_BEAM_INSTALL = "https://www.european-antennas.co.uk/markets/satellite/ground-fixed/"
private const val SATCOM_LBAND_CHELTON_AMH082_BEAM_DATASHEET = "https://www.european-antennas.co.uk/media/2988/chelton-ltd-antenna-theory-product-catalogue-2021-reduced-size-i1.pdf#page=47"

private const val SATCOM_AMATEUR_M2_436CP16_WIKIPEDIA = "https://en.wikipedia.org/wiki/Yagi%E2%80%93Uda_antenna#Theory_of_operation"
private const val SATCOM_AMATEUR_M2_436CP16_BEAM_PRODUCT = "https://www.m2inc.com/FG436CP16"
private const val SATCOM_AMATEUR_M2_436CP16_BEAM_INSTALL = "https://www.m2inc.com/content/PDF%20MANUALS/70CMANTS/436CP16MAN04-W.pdf#page=2"
private const val SATCOM_AMATEUR_M2_436CP16_BEAM_DATASHEET = "https://www.m2inc.com/content/PDF%20MANUALS/70CMANTS/436CP16MAN04-W.pdf#page=4"

private const val SATCOM_AMATEUR_M2_EB432_WIKIPEDIA = "https://en.wikipedia.org/wiki/Circular_polarization"
private const val SATCOM_AMATEUR_M2_EB432_BEAM_PRODUCT = "https://www.m2inc.com/FGEB432RK70CM"
private const val SATCOM_AMATEUR_M2_EB432_BEAM_INSTALL = "https://www.m2inc.com/content/PDF%20MANUALS/EGGBEATERS/EB432RK70CMMAN02-W.pdf#page=2"
private const val SATCOM_AMATEUR_M2_EB432_BEAM_DATASHEET = "https://www.m2inc.com/content/PDF%20MANUALS/EGGBEATERS/EB432RK70CMMAN02-W.pdf#page=5"

private const val SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM_WIKIPEDIA = "https://en.wikipedia.org/wiki/Circular_polarization"
private const val SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM_BEAM_PRODUCT = "https://www.klofas.com/amsat_symposium/2007_symposium.pdf#page=136"
private const val SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM_BEAM_INSTALL = "https://www.klofas.com/amsat_symposium/2007_symposium.pdf#page=146"
private const val SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM_BEAM_DATASHEET = "https://www.klofas.com/amsat_symposium/2007_symposium.pdf#page=147"

private const val SATCOM_AMATEUR_ARROW_II_146437_WIKIPEDIA = "https://en.wikipedia.org/wiki/Yagi%E2%80%93Uda_antenna#Theory_of_operation"
private const val SATCOM_AMATEUR_ARROW_II_146437_BEAM_PRODUCT = "https://www.arrowantennas.com/arrowii/146-437.html"
private const val SATCOM_AMATEUR_ARROW_II_146437_BEAM_INSTALL = "https://www.arrowantennas.com/inst/146437-10_All%20Suffixes_Instruction_Sheet.pdf#page=2"
private const val SATCOM_AMATEUR_ARROW_II_146437_BEAM_DATASHEET = "https://www.arrowantennas.com/inst/146437-10_All%20Suffixes_Instruction_Sheet.pdf#page=4"
private const val SATCOM_AMATEUR_ARROW_II_146437_PHOTO = "https://shop.amsat-uk.org/product/arrow-ii-146-437-10wbp-handheld-portable-satellite-antenna-%28with-duplexer%29"

private const val SATCOM_AMATEUR_ELK_2M440L5_WIKIPEDIA = "https://en.wikipedia.org/wiki/Log-periodic_antenna"
private const val SATCOM_AMATEUR_ELK_2M440L5_BEAM_PRODUCT = "https://elkantennas.com/product/dual-band-2m440l5-log-periodic-antenna/"
private const val SATCOM_AMATEUR_ELK_2M440L5_BEAM_INSTALL = "https://elkantennas.com/faq/element-color-schemes/"
private const val SATCOM_AMATEUR_ELK_2M440L5_BEAM_DATASHEET = "https://elkantennas.com/faq/"
private const val SATCOM_AMATEUR_ELK_2M440L5_PHOTO = "https://hamsinspace.com/resource/Sat_Radio_7_07_Dayton.pdf#page=33"

private const val VHF_M2_HO_LOOP_STACK_WIKIPEDIA = "https://en.wikipedia.org/wiki/Halo_antenna"
private const val VHF_M2_HO_LOOP_STACK_BEAM_PRODUCT = "https://www.m2inc.com/FG2MHOLOOP"
private const val VHF_M2_HO_LOOP_STACK_BEAM_INSTALL = "https://www.m2inc.com/content/PDF%20MANUALS/HO-LOOPS/FGMAN2MHOLOOP.A.pdf#page=3"
private const val VHF_M2_HO_LOOP_STACK_BEAM_DATASHEET = "https://www.m2inc.com/content/PDF%20MANUALS/HO-LOOPS/FGMAN2MHOLOOP.A.pdf#page=4"
private const val VHF_M2_HO_LOOP_STACK_PHOTO = "https://www.worldradiohistory.com/Archive-DX/VHF-Communications/VHF-COMM.2003.4.pdf#page=46"

private const val HF_FULL_WAVE_DIPOLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Dipole_antenna#Dipole_antennas_of_various_lengths"
private const val HF_FULL_WAVE_DIPOLE_RADIO_SCIENCE = "https://doi.org/10.1029/2010RS004353"

private const val HF_TWO_ELEMENT_WIRE_COLLINEAR_WIKIPEDIA = "https://en.wikipedia.org/wiki/Collinear_antenna_array"
private const val HF_TWO_ELEMENT_WIRE_COLLINEAR_ARRL = "https://qsl.net/wb4bxw/books/ARRL_Antenna_Book_1974.pdf#page=136"

private const val HF_WIRE_FRANKLIN_WIKIPEDIA = "https://en.wikipedia.org/wiki/Collinear_antenna_array"
private const val HF_WIRE_FRANKLIN_ARRL = "https://www.worldradiohistory.com/BOOKSHELF-ARH/Technology/ARRL/ARRL-W1FB%27s-Antenna-Notebook-1987-100824.pdf#page=40"

private const val HF_WIRE_LAZY_H_WIKIPEDIA = "https://en.wikipedia.org/wiki/Antenna_array"
private const val HF_WIRE_LAZY_H_AN_SOF = "https://antennasimulator.com/index.php/knowledge-base/the-lazy-h-antenna-a-10-meter-band-design-guide/"
private const val HF_WIRE_LAZY_H_QST = "https://www.rfcafe.com/references/qst/vhf-lazy-h-antenna-december-1966-qst.htm"

private const val HF_WIRE_BIDIRECTIONAL_BISQUARE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Loop_antenna#Large,_self-resonant_loop_antennas"
private const val HF_WIRE_BIDIRECTIONAL_BISQUARE_PRACTICAL_ARTICLE = "https://practicalantennas.com/designs/loops/bisquare/"

private const val HF_WIRE_STACKED_BENT_DIPOLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Antenna_array#Principle"
private const val HF_WIRE_STACKED_BENT_DIPOLE_LAPORT = "https://www.vias.org/radioanteng/radio_antenna_engineering_03_12.html"
private const val HF_WIRE_STACKED_BENT_DIPOLE_CARTER = "https://patents.google.com/patent/US2258406A/en"

private const val HF_WIRE_SIX_SHOOTER_WIKIPEDIA = "https://en.wikipedia.org/wiki/Antenna_array#Principle"
private const val HF_WIRE_SIX_SHOOTER_CARR = "https://www.worldradiohistory.com/Archive-Popular-Communications/00s/Popular-Communications-2000-05.pdf#page=57"

private const val YAGI_2M_CEBIK = "https://antenna2.github.io/cebik/content/wire/fdpl.html"

private const val HF_MATCHED_THREE_BAND_DIPOLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Quarter-wave_impedance_transformer"
private const val HF_MATCHED_THREE_BAND_DIPOLE_BUTLER = "https://www.ahars.au/vk5br/TLMatching/Merits%20Open%20Wire%20Lines/MeritsOWLine.html"

private const val HF_MATCHED_FOUR_BAND_DIPOLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Stub_(electronics)"

private const val HF_FAN_DIPOLE_SQUANCE = "https://electronicsandbooks.com/edt/manual/Magazine/R/RadCom%20RSGB%20UK/RSGB%20RadCom%201982/RSGB%20Radcom%201982%2003.pdf#page=39"

private const val HF_HB9KL_NESTED_DIPOLE_WIKIPEDIA = "https://de.wikipedia.org/wiki/HB9KL-Antenne"
private const val HF_HB9KL_NESTED_DIPOLE_OLD_MAN = "https://www.uska.ch/wp-content/uploads/2022/08/OM_1994_02.pdf"
private const val HF_HB9KL_NESTED_DIPOLE_DRAWING = "https://commons.wikimedia.org/wiki/File:HB9KL-Doppeldipol_(Robert_K%C3%A4gi).png"
private const val HF_HB9KL_NESTED_DIPOLE_SONES = "https://www.worldradiohistory.com/Archive-All-Communications/Communicationns-Quarterly/Communications-Quarterly-1995-04-Winter.pdf#page=85"

private const val HF_OVC26_NESTED_DIPOLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Dipole_antenna"
private const val HF_OVC26_NESTED_DIPOLE_ARRL = "https://www.arrl.org/files/file/Technology/tis/info/pdf/9106023.pdf#page=4"

private const val HF_MOR_GAIN_DIPOLE_PATENT = "https://patents.google.com/patent/US3229298A/en"
private const val HF_MOR_GAIN_DIPOLE_EA6XD = "https://fondohistorico.ure.es/wp-content/uploads/tainacan-items/337/30007/601-02-2005.pdf#page=13"
private const val HF_MOR_GAIN_DIPOLE_EA4DCU = "https://ea4dcu.jimdofree.com/montajes/antena-morgain/"

private const val HF_WIRE_PYRAMID_WIKIPEDIA = "https://en.wikipedia.org/wiki/Loop_antenna"
private const val HF_WIRE_PYRAMID_VESZPREMI = "https://www.worldradiohistory.com/INTERNATIONAL/Amaterske%20Radio/Amaterske%20Radio%201980-06.pdf#page=31"
private const val HF_WIRE_PYRAMID_THIEME = "https://www.worldradiohistory.com/INTERNATIONAL/FunkAmateur/FunkAmateur-2004-07.pdf#page=66"
private const val HF_CLOSED_BROADBAND_DIPOLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Traveling-wave_antenna"
private const val HF_CLOSED_BROADBAND_DIPOLE_GUERTLER_COLLYER = "https://www.americanradiohistory.com/AUSTRALIA/Amateur-Radio/Amateur-Radio-AU-1974.pdf#page=116"
private const val HF_CLOSED_BROADBAND_DIPOLE_RSGB = "https://electronicsandbooks.com/edt/manual/Magazine/R/RadCom%20RSGB%20UK/RSGB%20RadCom%201974/RSGB%20Radcom%201974%2006.pdf#page=29"
private const val LANDSTORFER_TRIBROKEN_DIPOLE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Radiation_pattern"
private const val LANDSTORFER_TRIBROKEN_DIPOLE_WIRELESS_WORLD = "https://worldradiohistory.com/UK/Wireless-World/80s/Wireless-World-1984-09.pdf#page=16"
private const val LANDSTORFER_TRIBROKEN_DIPOLE_TUM = "https://www.ee.cit.tum.de/en/hft/publications/publications-1976/"
private const val BENSCH_EXTENDED_DIPOLES_STEER = "https://eng.libretexts.org/Bookshelves/Electrical_Engineering/Electronics/Microwave_and_RF_Design_II_-_Transmission_Lines_%28Steer%29/02%3A_Transmission_Lines/2.04%3A_Special_Cases_of_Lossless_Terminated_Lines"
private const val DJ5XA_23CM_YAGI_ARTICLE = "https://www.worldradiohistory.com/Archive-DX/VHF-Communications/VHF-COMM.1975.2.pdf#page=44"
private const val DJ5XA_23CM_YAGI_DRAWING = "https://hf5l.pl/wp-content/uploads/2020/07/anteny_ukf.pdf#page=21"
private const val DK2LR_23CM_ARRAY_ARTICLE = "https://www.worldradiohistory.com/Archive-DX/VHF-Communications/VHF-COMM.1975.2.pdf#page=46"
private const val DK2LR_23CM_ARRAY_DRAWING = "https://hf5l.pl/wp-content/uploads/2020/07/anteny_ukf.pdf#page=44"
private const val DL3WR_23CM_LOOP_YAGI_ARTICLE = "https://www.robkalmeijer.nl/techniek/electronica/radiotechniek/hambladen/ukw-berichte/1977/page082/index.html"
private const val DL3WR_23CM_LOOP_YAGI_DRAWING = "https://hf5l.pl/wp-content/uploads/2020/07/anteny_ukf.pdf#page=71"
private const val DJ1SL_23CM_HELIX_ARTICLE = "https://www.worldradiohistory.com/Archive-DX/VHF-Communications/VHF-COMM.1983.3.pdf#page=58"
private const val DJ1SL_23CM_HELIX_DRAWING = "https://www.worldradiohistory.com/Archive-DX/VHF-Communications/VHF-COMM.1983.3.pdf#page=62"
private const val SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN_WIKIPEDIA = "https://en.wikipedia.org/wiki/Horn_antenna#Types"
private const val SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN_CATALOG = "https://nscainc.com/wp-content/uploads/pdf/SA_12-12.pdf"
private const val SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN_JPL = "https://ntrs.nasa.gov/api/citations/19780016269/downloads/19780016269.pdf#page=98"
private const val SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN_DTU = "https://www.ems.elektro.dtu.dk/da/research/dtu_esa_facility/sgh1"
private const val W3DZZ_TRIBAND_BEAM_QST = "https://www.robkalmeijer.nl/techniek/electronica/radiotechniek/hambladen/qst/1955/03/page22/index.html"
private const val W3DZZ_TRIBAND_BEAM_FUNKTECHNIK = "https://www.worldradiohistory.com/INTERNATIONAL/Funktechnik/50s/Funktechnik-1957-20.pdf#page=19"
private const val DL1FK_TRIBAND_BEAM_QST = "https://www.robkalmeijer.nl/techniek/electronica/radiotechniek/hambladen/qst/1961/02/page36/index.html"
private const val VK2AOU_TRIBAND_BEAM_AUTHOR = "https://www.americanradiohistory.com/AUSTRALIA/Amateur-Radio/Amateur-Radio-AU-1958.pdf#page=136"
private const val VK2AOU_TRIBAND_BEAM_RADIOUNIVERSE = "https://radiouniverse.ru/book/antenny/7-5-trehdiapazonnaya-vrashchayushchayasya-antenna-volnovoy-kanal-vk2aou"
private const val G4ZU_TRIBAND_BEAM_QST = "https://www.worldradiohistory.com/Archive-DX/QST/50s/QST-1959-06.pdf#page=20"
private const val G3YDX_MINI_QUAD_R3RT = "https://r3rt.ru/%D1%83%D0%BA%D0%BE%D1%80%D0%BE%D1%87%D0%B5%D0%BD%D0%BD%D0%B0%D1%8F-%D1%80%D0%B0%D0%BC%D0%BE%D1%87%D0%BD%D0%B0%D1%8F-%D0%B0%D0%BD%D1%82%D0%B5%D0%BD%D0%BD%D0%B0/"
private const val G3YDX_MINI_QUAD_CEBIK = "https://www.antentop.org/w4rnl.001/mu7a.html"
private const val TEN_METER_FIBERGLASS_BEAM_CEBIK = "https://www.antentop.org/w4rnl.001/fdim1.html"
private const val W8YIN_HELICAL_MINI_BEAM_PZK = "https://bpk.pzk.org.pl/2016/%5B32%5DUkryte-anteny.pdf#page=56"
private const val W8YIN_HELICAL_MINI_BEAM_MAGAZINE = "https://www.worldradiohistory.com/INTERNATIONAL/Radiovy-Konstrukter/Radiovy%20Konstrukter%201969-01.pdf#page=45"
private const val W8YIN_HELICAL_MINI_BEAM_DRESDEN = "https://dl0tud.tu-dresden.de/html/dm3vl_02.html"
private const val VK2AOU_LOADED_MINI_BEAM_ARTICLE = "https://worldradiohistory.com/AUSTRALIA/Amateur-Radio/Amateur-Radio-AU-1957.pdf#page=28"
private const val VK2AOU_LOADED_MINI_BEAM_TRIBAND = "https://www.americanradiohistory.com/AUSTRALIA/Amateur-Radio/Amateur-Radio-AU-1958.pdf#page=104"
private const val G3LDO_DOUBLE_D_QST = "https://www.introni.it/pdf/QST%201984_1992.pdf#page=92"
private const val G3LDO_DOUBLE_D_HAM_RADIO = "https://www.worldradiohistory.com/Archive-DX/Ham%20Radio/80s/Ham-Radio-198101.pdf#page=74"
private const val G3LDO_DOUBLE_D_CQ_SK = "https://cq.sk/en/magic-two-element-antennas-for-kv-6-double-delta-beam-according-to-g3ldo/"
private const val W9PNE_X_BEAM_WIKIPEDIA = "https://en.wikipedia.org/wiki/Yagi%E2%80%93Uda_antenna"
private const val W9PNE_X_BEAM_QSL = "https://www.qsl.net/qrp/ant/xbeam.htm"
private const val W9PNE_X_BEAM_MAGAZINE = "https://www.worldradiohistory.com/Archive-DX/73-magazine/73-magazine-1991/73-magazine-04-april-1991.pdf#page=54"
private const val W9PNE_X_BEAM_CEBIK = "https://www.antentop.org/w4rnl.001/mu1a.html"
private const val TERMINATED_LONG_WIRE_CEBIK = "https://antenna2.github.io/cebik/content/wire/lw2.html"
private const val K4EF_SIX_BAND_WIRE_WIKIPEDIA = "https://en.wikipedia.org/wiki/Twin-lead#Window_line_and_ladder_line"
private const val K4EF_SIX_BAND_WIRE_HAM_RADIO = "https://www.worldradiohistory.com/Archive-DX/Ham%20Radio/80s/Ham-Radio-198501.pdf#page=79"
private const val DL7AB_MULTIBAND_WIRE_DK7ZB = "https://www.funkamateur.de/tl_files/downloads/hefte/2022/DK7ZB_Hamradio_2022.pdf#page=27"
private const val DL7AB_MULTIBAND_WIRE_ARRL = "https://www.worldradiohistory.com/BOOKSHELF-ARH/Technology/ARRL/ARRL-Antenna-Handbook-1949.pdf#page=91"
private const val HORIZONTAL_VEE_BEAM_WIKIPEDIA = "https://en.wikipedia.org/wiki/Antenna_types"
private const val COMPOUND_VEE_PHILCO = "https://www.worldradiohistory.com/BOOKSHELF-ARH/Technology/Technology-Radio/Philco-Training-Manual-on-Antennas-1951.pdf#page=119"
private const val OBTUSE_VEE_ARRL = "https://www.worldradiohistory.com/BOOKSHELF-ARH/Technology/ARRL/ARRL-Antenna-Handbook-1949.pdf#page=175"
private const val OBTUSE_VEE_AMATEUR_RADIO = "https://www.worldradiohistory.com/UK/Amateur-Radio/Amateur-Radio-1984-02.pdf#page=61"
private const val COMPOUND_VEE_DK8JB = "https://dk8jb.darc.de/dx-referat/rhombus.pdf#page=4"
private const val HORIZONTAL_VEE_STAR_LZ2GL = "https://lz2gl.com/v-star-antenna/"
private const val HORIZONTAL_VEE_BEAM_CEBIK = "https://antenna2.github.io/cebik/content/gup/gup42.html"
private const val HORIZONTAL_VEE_BEAM_MUSICK_POINT = "https://musickpointradio.org/amateur-radio/vee-beam/"
private const val HORIZONTAL_VEE_BEAM_ARRL = "https://www.worldradiohistory.com/BOOKSHELF-ARH/Technology/ARRL/The-Radio-Amateur%27s-Handbook-ARRL-1943-20th.pdf#page=185"

internal val handbookSourceAddresses = setOf(
    HF_WIRE_PYRAMID_WIKIPEDIA, HF_WIRE_PYRAMID_VESZPREMI, HF_WIRE_PYRAMID_THIEME,
    HF_CLOSED_BROADBAND_DIPOLE_WIKIPEDIA, HF_CLOSED_BROADBAND_DIPOLE_GUERTLER_COLLYER, HF_CLOSED_BROADBAND_DIPOLE_RSGB,
    LANDSTORFER_TRIBROKEN_DIPOLE_WIKIPEDIA, LANDSTORFER_TRIBROKEN_DIPOLE_WIRELESS_WORLD, LANDSTORFER_TRIBROKEN_DIPOLE_TUM,
    DJ5XA_23CM_YAGI_ARTICLE, DJ5XA_23CM_YAGI_DRAWING,
    DK2LR_23CM_ARRAY_ARTICLE, DK2LR_23CM_ARRAY_DRAWING,
    DL3WR_23CM_LOOP_YAGI_ARTICLE, DL3WR_23CM_LOOP_YAGI_DRAWING,
    DJ1SL_23CM_HELIX_ARTICLE, DJ1SL_23CM_HELIX_DRAWING,
    SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN_WIKIPEDIA,
    SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN_CATALOG,
    SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN_JPL,
    SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN_DTU,
    W3DZZ_TRIBAND_BEAM_QST, W3DZZ_TRIBAND_BEAM_FUNKTECHNIK,
    DL1FK_TRIBAND_BEAM_QST,
    VK2AOU_TRIBAND_BEAM_AUTHOR, VK2AOU_TRIBAND_BEAM_RADIOUNIVERSE,
    G4ZU_TRIBAND_BEAM_QST,
    G3YDX_MINI_QUAD_R3RT, G3YDX_MINI_QUAD_CEBIK,
    TEN_METER_FIBERGLASS_BEAM_CEBIK,
    W8YIN_HELICAL_MINI_BEAM_PZK, W8YIN_HELICAL_MINI_BEAM_MAGAZINE, W8YIN_HELICAL_MINI_BEAM_DRESDEN,
    VK2AOU_LOADED_MINI_BEAM_ARTICLE, VK2AOU_LOADED_MINI_BEAM_TRIBAND,
    G3LDO_DOUBLE_D_QST, G3LDO_DOUBLE_D_HAM_RADIO, G3LDO_DOUBLE_D_CQ_SK,
    W9PNE_X_BEAM_WIKIPEDIA, W9PNE_X_BEAM_QSL, W9PNE_X_BEAM_MAGAZINE, W9PNE_X_BEAM_CEBIK,
    TERMINATED_LONG_WIRE_CEBIK,
    K4EF_SIX_BAND_WIRE_WIKIPEDIA, K4EF_SIX_BAND_WIRE_HAM_RADIO,
    DL7AB_MULTIBAND_WIRE_DK7ZB, DL7AB_MULTIBAND_WIRE_ARRL,
    HORIZONTAL_VEE_BEAM_WIKIPEDIA, HORIZONTAL_VEE_BEAM_CEBIK, HORIZONTAL_VEE_BEAM_MUSICK_POINT, HORIZONTAL_VEE_BEAM_ARRL,
    HORIZONTAL_VEE_STAR_LZ2GL,
    COMPOUND_VEE_PHILCO, COMPOUND_VEE_DK8JB,
    OBTUSE_VEE_ARRL, OBTUSE_VEE_AMATEUR_RADIO,
    HF_MOR_GAIN_DIPOLE_PATENT, HF_MOR_GAIN_DIPOLE_EA6XD, HF_MOR_GAIN_DIPOLE_EA4DCU,
    HF_OVC26_NESTED_DIPOLE_WIKIPEDIA,
    HF_HB9KL_NESTED_DIPOLE_WIKIPEDIA, HF_HB9KL_NESTED_DIPOLE_OLD_MAN, HF_HB9KL_NESTED_DIPOLE_DRAWING, HF_HB9KL_NESTED_DIPOLE_SONES,
    HF_FAN_DIPOLE_SQUANCE,
    HF_MATCHED_FOUR_BAND_DIPOLE_WIKIPEDIA,
    HF_MATCHED_THREE_BAND_DIPOLE_WIKIPEDIA, HF_MATCHED_THREE_BAND_DIPOLE_BUTLER,
    YAGI_2M_CEBIK,
    HF_WIRE_SIX_SHOOTER_WIKIPEDIA, HF_WIRE_SIX_SHOOTER_CARR,
    HF_WIRE_STACKED_BENT_DIPOLE_WIKIPEDIA, HF_WIRE_STACKED_BENT_DIPOLE_LAPORT, HF_WIRE_STACKED_BENT_DIPOLE_CARTER,
    HF_WIRE_BIDIRECTIONAL_BISQUARE_WIKIPEDIA, HF_WIRE_BIDIRECTIONAL_BISQUARE_PRACTICAL_ARTICLE,
    HF_WIRE_LAZY_H_WIKIPEDIA, HF_WIRE_LAZY_H_AN_SOF, HF_WIRE_LAZY_H_QST,
    HF_WIRE_FRANKLIN_WIKIPEDIA, HF_WIRE_FRANKLIN_ARRL,
    HF_TWO_ELEMENT_WIRE_COLLINEAR_WIKIPEDIA, HF_TWO_ELEMENT_WIRE_COLLINEAR_ARRL,
    HF_FULL_WAVE_DIPOLE_WIKIPEDIA, HF_FULL_WAVE_DIPOLE_RADIO_SCIENCE,
    VHF_M2_HO_LOOP_STACK_WIKIPEDIA, VHF_M2_HO_LOOP_STACK_BEAM_PRODUCT, VHF_M2_HO_LOOP_STACK_BEAM_INSTALL, VHF_M2_HO_LOOP_STACK_BEAM_DATASHEET, VHF_M2_HO_LOOP_STACK_PHOTO,
    SATCOM_AMATEUR_ELK_2M440L5_WIKIPEDIA, SATCOM_AMATEUR_ELK_2M440L5_BEAM_PRODUCT, SATCOM_AMATEUR_ELK_2M440L5_BEAM_INSTALL, SATCOM_AMATEUR_ELK_2M440L5_BEAM_DATASHEET, SATCOM_AMATEUR_ELK_2M440L5_PHOTO,
    SATCOM_AMATEUR_ARROW_II_146437_WIKIPEDIA, SATCOM_AMATEUR_ARROW_II_146437_BEAM_PRODUCT, SATCOM_AMATEUR_ARROW_II_146437_BEAM_INSTALL, SATCOM_AMATEUR_ARROW_II_146437_BEAM_DATASHEET, SATCOM_AMATEUR_ARROW_II_146437_PHOTO,
    SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM_WIKIPEDIA, SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM_BEAM_PRODUCT, SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM_BEAM_INSTALL, SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM_BEAM_DATASHEET,
    SATCOM_AMATEUR_M2_EB432_WIKIPEDIA, SATCOM_AMATEUR_M2_EB432_BEAM_PRODUCT, SATCOM_AMATEUR_M2_EB432_BEAM_INSTALL, SATCOM_AMATEUR_M2_EB432_BEAM_DATASHEET,
    SATCOM_AMATEUR_M2_436CP16_WIKIPEDIA, SATCOM_AMATEUR_M2_436CP16_BEAM_PRODUCT, SATCOM_AMATEUR_M2_436CP16_BEAM_INSTALL, SATCOM_AMATEUR_M2_436CP16_BEAM_DATASHEET,
    SATCOM_LBAND_CHELTON_AMH082_WIKIPEDIA, SATCOM_LBAND_CHELTON_AMH082_BEAM_PRODUCT, SATCOM_LBAND_CHELTON_AMH082_BEAM_INSTALL, SATCOM_LBAND_CHELTON_AMH082_BEAM_DATASHEET,
    SATCOM_LBAND_CHELTON_FPA1258_WIKIPEDIA, SATCOM_LBAND_CHELTON_FPA1258_BEAM_PRODUCT, SATCOM_LBAND_CHELTON_FPA1258_BEAM_INSTALL, SATCOM_LBAND_CHELTON_FPA1258_BEAM_DATASHEET,
    SATCOM_LBAND_CHELTON_FPA1265_WIKIPEDIA, SATCOM_LBAND_CHELTON_FPA1265_BEAM_PRODUCT, SATCOM_LBAND_CHELTON_FPA1265_BEAM_INSTALL, SATCOM_LBAND_CHELTON_FPA1265_BEAM_DATASHEET,
    SATCOM_THURAYA_COBHAM_LPA1405_WIKIPEDIA, SATCOM_THURAYA_COBHAM_LPA1405_BEAM_PRODUCT, SATCOM_THURAYA_COBHAM_LPA1405_BEAM_INSTALL, SATCOM_THURAYA_COBHAM_LPA1405_BEAM_DATASHEET,
    SATCOM_THURAYA_COBHAM_HOA1404_WIKIPEDIA, SATCOM_THURAYA_COBHAM_HOA1404_BEAM_PRODUCT, SATCOM_THURAYA_COBHAM_HOA1404_BEAM_INSTALL, SATCOM_THURAYA_COBHAM_HOA1404_BEAM_DATASHEET,
    SATCOM_THURAYA_COBHAM_HOA1977_WIKIPEDIA, SATCOM_THURAYA_COBHAM_HOA1977_BEAM_PRODUCT, SATCOM_THURAYA_COBHAM_HOA1977_BEAM_INSTALL, SATCOM_THURAYA_COBHAM_HOA1977_BEAM_DATASHEET,
    SATCOM_THURAYA_COBHAM_FPA2019_WIKIPEDIA, SATCOM_THURAYA_COBHAM_FPA2019_BEAM_PRODUCT, SATCOM_THURAYA_COBHAM_FPA2019_BEAM_INSTALL, SATCOM_THURAYA_COBHAM_FPA2019_BEAM_DATASHEET,
    SATCOM_THURAYA_COBHAM_HOA1486_WIKIPEDIA, SATCOM_THURAYA_COBHAM_HOA1486_BEAM_PRODUCT, SATCOM_THURAYA_COBHAM_HOA1486_BEAM_INSTALL, SATCOM_THURAYA_COBHAM_HOA1486_BEAM_DATASHEET,
    SATCOM_THURAYA_COBHAM_HOA1577_WIKIPEDIA, SATCOM_THURAYA_COBHAM_HOA1577_BEAM_PRODUCT, SATCOM_THURAYA_COBHAM_HOA1577_BEAM_INSTALL, SATCOM_THURAYA_COBHAM_HOA1577_BEAM_DATASHEET,
    SATCOM_THURAYA_COBHAM_FPA1563_WIKIPEDIA, SATCOM_THURAYA_COBHAM_FPA1563_BEAM_PRODUCT, SATCOM_THURAYA_COBHAM_FPA1563_BEAM_INSTALL, SATCOM_THURAYA_COBHAM_FPA1563_BEAM_DATASHEET,
    SATCOM_THURAYA_COBHAM_LPA1459_WIKIPEDIA, SATCOM_THURAYA_COBHAM_LPA1459_BEAM_PRODUCT, SATCOM_THURAYA_COBHAM_LPA1459_BEAM_INSTALL, SATCOM_THURAYA_COBHAM_LPA1459_BEAM_DATASHEET,
    SATCOM_THURAYA_COBHAM_HOA1548_WIKIPEDIA, SATCOM_THURAYA_COBHAM_HOA1548_BEAM_PRODUCT, SATCOM_THURAYA_COBHAM_HOA1548_BEAM_INSTALL, SATCOM_THURAYA_COBHAM_HOA1548_BEAM_DATASHEET,
    SATCOM_THURAYA_COBHAM_EA1535_WIKIPEDIA, SATCOM_THURAYA_COBHAM_EA1535_BEAM_PRODUCT, SATCOM_THURAYA_COBHAM_EA1535_BEAM_INSTALL, SATCOM_THURAYA_COBHAM_EA1535_BEAM_DATASHEET,
    SATCOM_THURAYA_COBHAM_EA1426_WIKIPEDIA, SATCOM_THURAYA_COBHAM_EA1426_BEAM_PRODUCT, SATCOM_THURAYA_COBHAM_EA1426_BEAM_INSTALL, SATCOM_THURAYA_COBHAM_EA1426_BEAM_DATASHEET,
    SATCOM_THURAYA_MARINESTAR_MNB01_WIKIPEDIA, SATCOM_THURAYA_MARINESTAR_MNB01_BEAM_PRODUCT, SATCOM_THURAYA_MARINESTAR_MNB01_BEAM_INSTALL, SATCOM_THURAYA_MARINESTAR_MNB01_BEAM_DATASHEET,
    SATCOM_THURAYA_SPACECOM_IP221_WIKIPEDIA, SATCOM_THURAYA_SPACECOM_IP221_BEAM_PRODUCT, SATCOM_THURAYA_SPACECOM_IP221_BEAM_INSTALL, SATCOM_THURAYA_SPACECOM_IP221_BEAM_DATASHEET,
    SATCOM_THURAYA_SCAN_62100_WIKIPEDIA, SATCOM_THURAYA_SCAN_62100_BEAM_PRODUCT, SATCOM_THURAYA_SCAN_62100_BEAM_INSTALL, SATCOM_THURAYA_SCAN_62100_BEAM_DATASHEET,
    SATCOM_IRIDIUM_BEAM_RST703_WIKIPEDIA, SATCOM_IRIDIUM_BEAM_RST703_BEAM_PRODUCT, SATCOM_IRIDIUM_BEAM_RST703_BEAM_INSTALL, SATCOM_IRIDIUM_BEAM_RST703_BEAM_DATASHEET,
    SATCOM_IRIDIUM_BEAM_RST714B_WIKIPEDIA, SATCOM_IRIDIUM_BEAM_RST714B_BEAM_PRODUCT, SATCOM_IRIDIUM_BEAM_RST714B_BEAM_INSTALL, SATCOM_IRIDIUM_BEAM_RST714B_BEAM_DATASHEET,
    SATCOM_IRIDIUM_BEAM_RST205_WIKIPEDIA, SATCOM_IRIDIUM_BEAM_RST205_BEAM_PRODUCT, SATCOM_IRIDIUM_BEAM_RST205_BEAM_INSTALL, SATCOM_IRIDIUM_BEAM_RST205_BEAM_DATASHEET,
    SATCOM_IRIDIUM_BEAM_RST202_WIKIPEDIA, SATCOM_IRIDIUM_BEAM_RST202_BEAM_PRODUCT, SATCOM_IRIDIUM_BEAM_RST202_BEAM_INSTALL, SATCOM_IRIDIUM_BEAM_RST202_BEAM_DATASHEET,
    SATCOM_IRIDIUM_BEAM_RST702_WIKIPEDIA, SATCOM_IRIDIUM_BEAM_RST702_BEAM_PRODUCT, SATCOM_IRIDIUM_BEAM_RST702_BEAM_INSTALL, SATCOM_IRIDIUM_BEAM_RST702_BEAM_DATASHEET,
    SATCOM_INMARSAT_BEAM_ISD720_WIKIPEDIA, SATCOM_INMARSAT_BEAM_ISD720_BEAM_PRODUCT, SATCOM_INMARSAT_BEAM_ISD720_BEAM_INSTALL, SATCOM_INMARSAT_BEAM_ISD720_BEAM_DATASHEET,
    SATCOM_INMARSAT_BEAM_ISD710_WIKIPEDIA, SATCOM_INMARSAT_BEAM_ISD710_BEAM_PRODUCT, SATCOM_INMARSAT_BEAM_ISD710_BEAM_INSTALL, SATCOM_INMARSAT_BEAM_ISD710_BEAM_DATASHEET,
    SATCOM_INMARSAT_BEAM_ISD700_WIKIPEDIA, SATCOM_INMARSAT_BEAM_ISD700_BEAM_PRODUCT, SATCOM_INMARSAT_BEAM_ISD700_BEAM_INSTALL, SATCOM_INMARSAT_BEAM_ISD700_BEAM_DATASHEET,
    SATCOM_IRIDIUM_BEAM_RST740_WIKIPEDIA, SATCOM_IRIDIUM_BEAM_RST740_BEAM_PRODUCT, SATCOM_IRIDIUM_BEAM_RST740_BEAM_INSTALL, SATCOM_IRIDIUM_BEAM_RST740_BEAM_DATASHEET,
    SATCOM_IRIDIUM_AEROANTENNA_AT162173_WIKIPEDIA, SATCOM_IRIDIUM_AEROANTENNA_AT162173_UNIVERSAT_DATASHEET, SATCOM_IRIDIUM_AEROANTENNA_AT162173_APOLLO_CATALOG, SATCOM_IRIDIUM_AEROANTENNA_AT162173_SATTRANS_PHOTO,
    SATCOM_GPS_AEROANTENNA_AT1621262_WIKIPEDIA, SATCOM_GPS_AEROANTENNA_AT1621262_AEROANTENNA_DRAWING, SATCOM_GPS_AEROANTENNA_AT1621262_APOLLO_PHOTO, SATCOM_GPS_AEROANTENNA_AT1621262_HYPERTECH,
    AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_WIKIPEDIA, AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_FCC, AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_ASG, AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_GPS_WORLD, AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_SEA, AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_PHOTO,
    AIRCRAFT_INMARSAT_AEROANTENNA_AT159513_WIKIPEDIA, AIRCRAFT_INMARSAT_AEROANTENNA_AT159513_AEROANTENNA_MANUAL, AIRCRAFT_INMARSAT_AEROANTENNA_AT159513_AEROANTENNA_DRAWING, AIRCRAFT_INMARSAT_AEROANTENNA_AT159513_INMARSAT_APPROVAL,
    AIRCRAFT_SATCOM_SENSOR_S658282101_WIKIPEDIA, AIRCRAFT_SATCOM_SENSOR_S658282101_SENSOR_DATASHEET, AIRCRAFT_SATCOM_SENSOR_S658282101_SENSOR_PRODUCT, AIRCRAFT_SATCOM_SENSOR_S658282101_INMARSAT_APPROVAL,
    AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_WIKIPEDIA, AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_HONEYWELL_DRAWING, AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_HONEYWELL_BROCHURE, AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_HONEYWELL_DATASHEET, AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_HONEYWELL_PHOTO,
    AIRCRAFT_INMARSAT_HONEYWELL_AMT700_WIKIPEDIA, AIRCRAFT_INMARSAT_HONEYWELL_AMT700_HONEYWELL_DRAWING, AIRCRAFT_INMARSAT_HONEYWELL_AMT700_HONEYWELL_BROCHURE, AIRCRAFT_INMARSAT_HONEYWELL_AMT700_HONEYWELL_DATASHEET, AIRCRAFT_INMARSAT_HONEYWELL_AMT700_HONEYWELL_INSTALL,
    AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_WIKIPEDIA, AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_HONEYWELL_DRAWING, AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_HONEYWELL_BROCHURE, AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_HONEYWELL_DATASHEET, AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_HONEYWELL_PRODUCT, AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_INMARSAT_NETWORK,
    AIRCRAFT_ADSB_RAMI_AV74_WIKIPEDIA, AIRCRAFT_ADSB_RAMI_AV74_RAMI_DATASHEET, AIRCRAFT_ADSB_RAMI_AV74_RAMI_INSTALL, AIRCRAFT_ADSB_RAMI_AV74_FAA_AC, AIRCRAFT_ADSB_RAMI_AV74_PHOTO,
    AIRCRAFT_STORMSCOPE_NY163_WIKIPEDIA, AIRCRAFT_STORMSCOPE_NY163_L3_DRAWING, AIRCRAFT_STORMSCOPE_NY163_L3_USER_GUIDE, AIRCRAFT_STORMSCOPE_NY163_L3_MOUNTING, AIRCRAFT_STORMSCOPE_NY163_PHOTO, AIRCRAFT_STORMSCOPE_NY163_WMO,
    AIRCRAFT_GPS_GARMIN_GA35_WIKIPEDIA, AIRCRAFT_GPS_GARMIN_GA35_GARMIN_DRAWING, AIRCRAFT_GPS_GARMIN_GA35_GARMIN_MANUAL, AIRCRAFT_GPS_GARMIN_GA35_FAA_AIM, AIRCRAFT_GPS_GARMIN_GA35_PHOTO, AIRCRAFT_GPS_GARMIN_GA35_GPS_INTERFACE,
    AIRCRAFT_IRIDIUM_COMANT_CI490_WIKIPEDIA, AIRCRAFT_IRIDIUM_COMANT_CI490_FLIGHTCELL_DRAWING, AIRCRAFT_IRIDIUM_COMANT_CI490_FLIGHTCELL_MANUAL, AIRCRAFT_IRIDIUM_COMANT_CI490_COMANT_DATASHEET,
    AIRCRAFT_ELT_ARTEX_110773_WIKIPEDIA, AIRCRAFT_ELT_ARTEX_110773_MANUFACTURER_MANUAL, AIRCRAFT_ELT_ARTEX_110773_MANUFACTURER_PRODUCT, AIRCRAFT_ELT_ARTEX_110773_NOAA_SARSAT, AIRCRAFT_ELT_ARTEX_110773_FAA_AIP, AIRCRAFT_ELT_ARTEX_110773_PHOTO,
    AIRCRAFT_TCAS_ANT67A_WIKIPEDIA, AIRCRAFT_TCAS_ANT67A_HONEYWELL_INSTALL, AIRCRAFT_TCAS_ANT67A_HONEYWELL_GUIDE, AIRCRAFT_TCAS_ANT67A_FAA_GUIDE, AIRCRAFT_TCAS_ANT67A_COLLINS_STC,
    AIRCRAFT_WEATHER_RADAR_GWX75_WIKIPEDIA, AIRCRAFT_WEATHER_RADAR_GWX75_TEXTRON_MANUAL, AIRCRAFT_WEATHER_RADAR_GWX75_GARMIN_CATALOG, AIRCRAFT_WEATHER_RADAR_GWX75_INSTALLATION_MANUAL, AIRCRAFT_WEATHER_RADAR_GWX75_PHENOM_MANUAL,
    AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_WIKIPEDIA, AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_RA_4000E_MANUAL, AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_RA_4000_MANUAL, AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_SENSOR_SYSTEMS, AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_INSTALLATION_PHOTO, AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_NTIA,
    AIRCRAFT_HF_FIN_A330_WIKIPEDIA, AIRCRAFT_HF_FIN_A330_AIRBUS, AIRCRAFT_HF_FIN_A330_BEA, AIRCRAFT_HF_FIN_A330_ATA_23, AIRCRAFT_HF_FIN_A330_PA0SNY, AIRCRAFT_HF_FIN_A330_ATA_55,
    AIRCRAFT_HF_TAILCONE_DC9_WIKIPEDIA, AIRCRAFT_HF_TAILCONE_DC9_CONFIGURATION_GUIDE, AIRCRAFT_HF_TAILCONE_DC9_TRAINING_MANUAL, AIRCRAFT_HF_TAILCONE_DC9_COLLINS_CATALOG, AIRCRAFT_HF_TAILCONE_DC9_INSTALLATION_PHOTO, AIRCRAFT_HF_TAILCONE_DC9_FAA,
    AIRCRAFT_HF_PROBE_747_WIKIPEDIA, AIRCRAFT_HF_PROBE_747_TRAINING_MANUAL, AIRCRAFT_HF_PROBE_747_ARCHIVE, AIRCRAFT_HF_PROBE_747_INSTALLATION_PHOTO, AIRCRAFT_HF_PROBE_747_RETROFIT,
    AIRCRAFT_LORAN_A_TRAILING_WIRE_WIKIPEDIA, AIRCRAFT_LORAN_A_TRAILING_WIRE_MIT, AIRCRAFT_LORAN_A_TRAILING_WIRE_RECEIVER_MANUAL, AIRCRAFT_LORAN_A_TRAILING_WIRE_REEL_MANUAL, AIRCRAFT_LORAN_A_TRAILING_WIRE_INSTALLATION_PHOTO,
    AIRCRAFT_OMEGA_WING_LOOPS_WIKIPEDIA, AIRCRAFT_OMEGA_WING_LOOPS_CATALOG, AIRCRAFT_OMEGA_WING_LOOPS_DRAWING, AIRCRAFT_OMEGA_WING_LOOPS_FAA, AIRCRAFT_OMEGA_WING_LOOPS_PATENT,
    AIRCRAFT_LORAN_A_TAIL_CAP_WIKIPEDIA, AIRCRAFT_LORAN_A_TAIL_CAP_CATALOG, AIRCRAFT_LORAN_A_TAIL_CAP_DRAWING, AIRCRAFT_LORAN_A_TAIL_CAP_FAA,
    AIRCRAFT_OMEGA_VLF_WHIP_WIKIPEDIA, AIRCRAFT_OMEGA_VLF_WHIP_CATALOG, AIRCRAFT_OMEGA_VLF_WHIP_DRAWING, AIRCRAFT_OMEGA_VLF_WHIP_FAA,
    AIRCRAFT_VHF_COM_SLOT_WIKIPEDIA, AIRCRAFT_VHF_COM_SLOT_CATALOG, AIRCRAFT_VHF_COM_SLOT_DRAWING, AIRCRAFT_VHF_COM_SLOT_FAA,
    AIRCRAFT_ADF_CROSSED_LOOP_WIKIPEDIA, AIRCRAFT_ADF_CROSSED_LOOP_CATALOG, AIRCRAFT_ADF_CROSSED_LOOP_DRAWING, AIRCRAFT_ADF_CROSSED_LOOP_FAA, AIRCRAFT_ADF_CROSSED_LOOP_SPECIFICATION,
    AIRCRAFT_HF_WIRE_WIKIPEDIA, AIRCRAFT_HF_WIRE_CATALOG, AIRCRAFT_HF_WIRE_DRAWING, AIRCRAFT_HF_WIRE_FAA,
    AIRCRAFT_COMBINED_COM_VOR_WIKIPEDIA, AIRCRAFT_COMBINED_COM_VOR_CATALOG, AIRCRAFT_COMBINED_COM_VOR_DRAWING, AIRCRAFT_COMBINED_COM_VOR_FAA,
    AIRCRAFT_SSR_ANNULAR_SLOT_WIKIPEDIA, AIRCRAFT_SSR_ANNULAR_SLOT_CATALOG, AIRCRAFT_SSR_ANNULAR_SLOT_DRAWING, AIRCRAFT_SSR_ANNULAR_SLOT_FAA,
    AIRCRAFT_SSR_TRANSPONDER_ROD_WIKIPEDIA, AIRCRAFT_SSR_TRANSPONDER_ROD_CATALOG, AIRCRAFT_SSR_TRANSPONDER_ROD_DRAWING, AIRCRAFT_SSR_TRANSPONDER_ROD_FAA,
    AIRCRAFT_DME_BLADE_WIKIPEDIA, AIRCRAFT_DME_BLADE_CATALOG, AIRCRAFT_DME_BLADE_DRAWING, AIRCRAFT_DME_BLADE_FAA,
    AIRCRAFT_ILS_GLIDE_SLOPE_WIKIPEDIA, AIRCRAFT_ILS_GLIDE_SLOPE_CATALOG, AIRCRAFT_ILS_GLIDE_SLOPE_FAA, AIRCRAFT_ILS_GLIDE_SLOPE_INSTALLATION,
    AIRCRAFT_ILS_MARKER_WIKIPEDIA, AIRCRAFT_ILS_MARKER_CATALOG, AIRCRAFT_ILS_MARKER_DRAWING, AIRCRAFT_ILS_MARKER_FAA,
    AIRCRAFT_VOR_LOC_WIKIPEDIA, AIRCRAFT_VOR_LOC_COMANT, AIRCRAFT_VOR_LOC_CSOBEECH, AIRCRAFT_VOR_LOC_FAA,
    AIRCRAFT_VHF_COM_BLADE_WIKIPEDIA, AIRCRAFT_VHF_COM_BLADE_COMANT, AIRCRAFT_VHF_COM_BLADE_FAA_HANDBOOK, AIRCRAFT_VHF_COM_BLADE_FAA_AC,
    GPS_L1_QUADRIFILAR_WIKIPEDIA, GPS_L1_QUADRIFILAR_RADIX, GPS_L1_QUADRIFILAR_QUECTEL, GPS_L1_QUADRIFILAR_ESA, GPS_L1_QUADRIFILAR_JOTRON, GPS_L1_QUADRIFILAR_KENT,
    DOPPLER_DF_ARRAY_WIKIPEDIA, DOPPLER_DF_ARRAY_AVITEC, DOPPLER_DF_ARRAY_MODELS, DOPPLER_DF_ARRAY_SUMMING,
    ADCOCK_H_DIRECTION_FINDER_WIKIPEDIA, ADCOCK_H_DIRECTION_FINDER_PATENT, ADCOCK_H_DIRECTION_FINDER_AN006, ADCOCK_H_DIRECTION_FINDER_RDF,
    MARINE_CROSSED_LOOP_DF_WIKIPEDIA, MARINE_CROSSED_LOOP_DF_MARCONI, MARINE_CROSSED_LOOP_DF_IALA, MARINE_CROSSED_LOOP_DF_NAVIGATION, MARINE_CROSSED_LOOP_DF_JAPAN,
    MARINE_HF_WHIP_WIKIPEDIA, MARINE_HF_WHIP_BANTEN, MARINE_HF_WHIP_ICOM, MARINE_HF_WHIP_MANUAL,
    MOBILE_UHF_COLLINEAR_WIKIPEDIA, MOBILE_UHF_COLLINEAR_PCTEL, MOBILE_UHF_COLLINEAR_DPD,
    PASSIVE_MICROWAVE_REFLECTOR_WIKIPEDIA, PASSIVE_MICROWAVE_REFLECTOR_NTIA, PASSIVE_MICROWAVE_REFLECTOR_MICROFLECT, PASSIVE_MICROWAVE_REFLECTOR_KTOO,
    HORN_REFLECTOR_RELAY_WIKIPEDIA, HORN_REFLECTOR_RELAY_BELL, HORN_REFLECTOR_RELAY_PHOTO, HORN_REFLECTOR_RELAY_LABS,
    UHF_FOUR_FACE_BROADCAST_ARRAY_WIKIPEDIA, UHF_FOUR_FACE_BROADCAST_ARRAY_KATHREIN, UHF_FOUR_FACE_BROADCAST_ARRAY_MARCONI, UHF_FOUR_FACE_BROADCAST_ARRAY_BBC,
    VHF_UHF_EIGHT_DIPOLE_PANEL_WIKIPEDIA, VHF_UHF_EIGHT_DIPOLE_PANEL_BELCO, VHF_UHF_EIGHT_DIPOLE_PANEL_BELCO_PAGE, VHF_UHF_EIGHT_DIPOLE_PANEL_MARCONI, VHF_UHF_EIGHT_DIPOLE_PANEL_ITU,
    VHF_FOUR_DIPOLE_PANEL_WIKIPEDIA, VHF_FOUR_DIPOLE_PANEL_MARCONI, VHF_FOUR_DIPOLE_PANEL_BELCO, VHF_FOUR_DIPOLE_PANEL_ITU,
    HF_CURTAIN_HRS_WIKIPEDIA, HF_CURTAIN_HRS_ITU, HF_CURTAIN_HRS_APC, HF_CURTAIN_HRS_MOOSBRUNN, HF_CURTAIN_HRS_BBC,
    HF_QUADRANT_WIKIPEDIA, HF_QUADRANT_WELLS, HF_QUADRANT_MOOSBRUNN, HF_QUADRANT_BEAUMONT, HF_QUADRANT_HQ,
    HF_FAN_DIPOLE_WIKIPEDIA, HF_FAN_DIPOLE_DK7ZB, HF_FAN_DIPOLE_JOTA,
    TWO_TOWER_MEDIUM_WAVE_ARRAY_WIKIPEDIA, TWO_TOWER_MEDIUM_WAVE_ARRAY_WILMOTTE, TWO_TOWER_MEDIUM_WAVE_ARRAY_HISTORY,
    TWO_TOWER_MEDIUM_WAVE_ARRAY_ERI, TWO_TOWER_MEDIUM_WAVE_ARRAY_PHOTO,
    FRANKLIN_BROADCAST_MAST_WIKIPEDIA, FRANKLIN_BROADCAST_MAST_BBC, FRANKLIN_BROADCAST_MAST_BROADCASTING,
    FRANKLIN_BROADCAST_MAST_ARCHIVE, FRANKLIN_BROADCAST_MAST_VISIT, FRANKLIN_BROADCAST_MAST_STATION,
    BROADCAST_MAST_RADIATOR_WIKIPEDIA, BROADCAST_MAST_RADIATOR_REGISTER,
    BROADCAST_MAST_RADIATOR_WSM, BROADCAST_MAST_RADIATOR_PHOTO,
    FLAT_SATELLITE_PANEL_WIKIPEDIA, FLAT_SATELLITE_PANEL_KATHREIN,
    FLAT_SATELLITE_PANEL_SUBARRAY, FLAT_SATELLITE_PANEL_PATENT,
    GREEN_BANK_WIKIPEDIA, GREEN_BANK_GUIDE, GREEN_BANK_SPECIFICATION, GREEN_BANK_RECEIVERS, GREEN_BANK_PHOTO,
    OFFSET_CASSEGRAIN_VLBA_REPORT, OFFSET_CASSEGRAIN_VLBA_PHOTOS,
    OFFSET_CASSEGRAIN_VLBA_FEEDS, OFFSET_CASSEGRAIN_VLBA_SIGNAL_PATH,
    GREGORIAN_WIKIPEDIA, GREGORIAN_NASA, GREGORIAN_PHOTOS,
    GREGORIAN_MIRRORS, GREGORIAN_RECEIVERS,
    CASSEGRAIN_WIKIPEDIA, CASSEGRAIN_NASA, CASSEGRAIN_NRAO, CASSEGRAIN_ESA,
    OFFSET_DISH_WIKIPEDIA, OFFSET_DISH_KATHREIN,
    PARABOLIC_ANTENNA_WIKIPEDIA, SATELLITE_DISH_EUMETSAT, PRIME_FOCUS_JONSA,
    G3JVQ_TWISTER_ARTICLE,
    MOONBOUNCER_ARCHIVE_PHOTO,
    TRANSVERSE_CROSS_YAGI_ARRL,
    V_MEANDER_LPA_PATENT, V_MEANDER_LPA_BROADCAST_RIYADH, V_MEANDER_LPA_BROADCAST_KNAPPICH, V_MEANDER_LPA_BROADCAST_MOOSBRUNN,
    TRIANGULAR_V_LPA_PATENT,
    SHORT_NORMAL_HELIX_TONG, SHORT_NORMAL_HELIX_WIKIPEDIA,
    OK1DE_ORIGINAL,
    DIPOLE_WIKIPEDIA, GROUND_PLANE_WIKIPEDIA, NIJ_ANTENNA_GUIDE,
    J_POLE_WIKIPEDIA, J_POLE_HUGGINS, COAXIAL_J_POLE_WIKIPEDIA, SLIM_JIM_WIKIPEDIA, SLIM_JIM_JUDD_VHF, SLIM_JIM_JUDD_HF,
    FULL_WAVE_LOOP_WIKIPEDIA, QUAD_CEBIK_LAYOUT, QUAD_CEBIK_MATCHING, DELTA_CEBIK_CUTTING, DELTA_CEBIK_FEED,
    "https://mwt-www.e-technik.uni-ulm.de/public/papers/2014/2014_GEMIC_WLAN_magn-Refl.pdf#page=1",
    HB9CV_WIKIPEDIA, YAGI_WIKIPEDIA, YAGI_UDA_PAPER,
    INVERTED_WIKIPEDIA, W2EGH_DELTA_WIKIPEDIA, INVERTED_CEBIK_SLOPE, INVERTED_CEBIK_PATTERNS,
    MOXON_WIKIPEDIA, MOXON_CEBIK_REVIEW,
    HALO_WIKIPEDIA, HALO_PATENT, HALO_CUSHCRAFT, TRAP_WIKIPEDIA, TRAP_ORIGINAL,
    CANTENNA_WIKIPEDIA, CantennaSource.MIT.url, CantennaSource.CHANGPUAK.url,
    DISCONE_WIKIPEDIA, DISCONE_PATENT, DISCONE_RESEARCH, STACKED_V_UHF_WIKIPEDIA,
    "https://antennasimulator.com/index.php/knowledge-base/directional-v-antenna/",
    FOLDED_WIKIPEDIA, FOLDED_CEBIK, FOLDED_NIST,
    G5RV_WIKIPEDIA, G5RV_VARNEY, G5RV_CEBIK,
    ZS6BKW_WIKIPEDIA, ZS6BKW_AUSTIN, ZS6BKW_CEBIK,
    LPDA_WIKIPEDIA, LPDA_CARREL, LPDA_ISBELL, LOG_YAG_ARRL, K4EWG_V_QST, TELERANA_QST, TELERANA_ARRL, SLEEVE_DIPOLE_WIKIPEDIA, SLEEVE_DIPOLE_PATENT, HILLE_T_WIKIPEDIA, HILLE_T_PATENT, COAX_VERTICAL_WIKIPEDIA, MULTEE_WIKIPEDIA, MULTEE_RSGB, SWITCHED_GROUND_PLANE_WIKIPEDIA, TRIBAND_GROUND_PLANE_WIKIPEDIA, WB1FSB_WIKIPEDIA, WB1FSB_QST, LA1EI_WIKIPEDIA, LA1EI_RADCOM, DL2EO_WIKIPEDIA, OD5CG_WIKIPEDIA, OD5CG_QST, VK2AZN_WIKIPEDIA, VK2AZN_RADCOM, TRAP_VERTICAL_QST,
    BICONICAL_WIKIPEDIA, BICONICAL_ETS, BICONICAL_NIST, W5WEU_CQ, TLDL_HAM_RADIO, HALF_DELTA_HAM_RADIO, HALF_DELTA_QST, PA0LU_WIKIPEDIA, QH_BEAM_QST, DL6WD_DELTA_DARC, DL4KCJ_HELIX_WIKIPEDIA, FERRIS_WHEEL_73, AMA2_DK5CZ_DK3BA, AMA2_DK5CZ_WIKIPEDIA, EMGL_DL2FA_RADCOM, EMGL_DL2FA_WIKIPEDIA, G0JXU_MOBILE_LOOP_VHF_COMMUNICATIONS, W5QJR_OCTAGONAL_LOOP_QST, G2BZQ_TOP_BAND_FERRITER_AMATEUR_RADIO, DL7PE_SQUARE_LOOP_CQ_DL, DL6RAL_COPPER_LOOP_CQ_DL, DF8UL_MOVING_PLATE_LOOP_CQ_DL,
    T2FD_WIKIPEDIA, T2FD_COUNTRYMAN, T2FD_CEBIK,
    RHOMBIC_WIKIPEDIA, RHOMBIC_BELL, RHOMBIC_CEBIK, OPEN_RHOMBIC_ARRL,
    BEVERAGE_WIKIPEDIA, BEVERAGE_PAPER, BEVERAGE_W8JI,
    SMALL_LOOP_WIKIPEDIA, SMALL_LOOP_AA5TB, SMALL_LOOP_VK5BR,
    TURNSTILE_WIKIPEDIA, TURNSTILE_BROWN, TURNSTILE_MATHWORKS,
    AXIAL_HELIX_WIKIPEDIA, AXIAL_HELIX_KRAUS, AXIAL_HELIX_CEBIK,
    MOBILE_DISTRIBUTED_HELIX_WIKIPEDIA,
    MOBILE_END_FED_HALF_WAVE_WIKIPEDIA,
    DIRECTION_FINDING_WIKIPEDIA, DIRECTION_FINDING_IARU,
    FERRITE_DIRECTION_FINDER_DARC,
    DIRECTION_FINDING_EQUIPMENT_IARU,
    G4NNA_DIRECTION_FINDER_RADCOM,
    BROADCAST_T_WIRE_WIKIPEDIA, BROADCAST_T_WIRE_ITU,
    BROADCAST_LONG_WIRE_WIKIPEDIA,
    DL2ANM_WIKIPEDIA,
    TV_VHF_WIKIPEDIA,
    TV_VHF_YAGI_WIKIPEDIA,
    CB_MINI_PHASED_BEAM_WIKIPEDIA,
    HANDHELD_CB_WHIP_WIKIPEDIA, HANDHELD_CB_WHIP_MIDLAND,
    MOBILE_CB_WHIP_SIRIO,
    CB_BASE_FIVE_EIGHTHS_WIKIPEDIA, CB_BASE_FIVE_EIGHTHS_SIRIO,
    QUAGI_OVERBECK_QST, QUAGI_OVERBECK_RETROSPECTIVE,
    DOUBLE_QUAD_WIKIPEDIA, DOUBLE_QUAD_CEBIK, LOW_BASE_QUAD_PATENT,
    "https://www.worldradiohistory.com/Archive-DX/QST/80s/QST-1984-12.pdf#page=191",
    "https://www.worldradiohistory.com/Archive-DX/VHF-Communications/VHF-COMM.1971.2.pdf#page=20",
    "https://www.waklam.de/amateurfunk/amateurfunk/70cm-doppelquad-antennen.php",
    "https://www.worldradiohistory.com/INTERNATIONAL/Funktechnik/70s/Funktechnik-1974-09.pdf#page=28",
    "https://www.worldradiohistory.com/INTERNATIONAL/Funktechnik/70s/Funktechnik-1974-09.pdf#page=26", "https://www.qsl.net/dl1yov/quad.pdf#page=1",
    "https://www.worldradiohistory.com/BOOKSHELF-ARH/Technology/The%20Radio%20Amateurs%20VHF%20Manual%201972.CV01.pdf#page=194",
    DIRECTIONAL_DELTA_HABIG_QST,
    BIG_WHEEL_WIKIPEDIA, BIG_WHEEL_ORIGINAL_QST, BIG_WHEEL_CEBIK,
    BATWING_WIKIPEDIA, BATWING_MASTERS_RCA, BATWING_PATENT,
    ALFORD_WIKIPEDIA, ALFORD_PATENT, ALFORD_ORIGINAL_PAPER,
    MALTESE_CROSS_WIKIPEDIA, MALTESE_CROSS_PATENT, MALTESE_CROSS_TAYLOR,
    PAIRED_HELIX_BROADCAST, DL7QZ_WIKIPEDIA, BOW_TIE_WIKIPEDIA, ROD_FAN_PRACTICAL, ANGLED_PLANAR_FUNKSCHAU, FLAT_REFLECTOR_WIKIPEDIA, STACKED_REFLECTOR_WIKIPEDIA,
    DL6MH_FUNKSCHAU, CORNER_REFLECTOR_WIKIPEDIA, CORNER_REFLECTOR_PATENT,
    LONG_BACKFIRE_WIKIPEDIA, LONG_BACKFIRE_STUDY,
    SHORT_BACKFIRE_WIKIPEDIA, SHORT_BACKFIRE_PATENT, PLANAR_SLOT_WIKIPEDIA, FOLDED_SLOT_BOOKER,
    CYLINDRICAL_SLOT_PATENT, CYLINDRICAL_SLOT_PATTERN, CONTOUR_SLOT_PATENT, FIVE_EIGHTHS_CEBIK, VERTICAL_COLLINEAR_WIKIPEDIA, DDRR_PATENT, HALF_WAVE_DDRR_WIKIPEDIA, HALF_WAVE_DDRR_HORN, X_QUAD_MANUAL,
    WINDOW_QUAD_DC4FS, WINDOW_QUAD_WIMO,
    MOBILE_HF_WHIP_WIKIPEDIA, MOBILE_HF_WHIP_ARRL,
    FERRITE_ROD_WIKIPEDIA, FERRITE_ROD_AN383,
    ACTIVE_MONOPOLE_WIKIPEDIA, ACTIVE_MONOPOLE_PA3FWM_PRINCIPLE, ACTIVE_MONOPOLE_PA3FWM_CIRCUIT,
    ACTIVE_LOOP_WIKIPEDIA, ACTIVE_LOOP_LZ1AQ_DESIGN, ACTIVE_LOOP_LZ1AQ_MODEL,
    RINGO_RANGER_MANUAL, ISOPOLE_MANUAL,
    WINDOM_WIKIPEDIA, WINDOM_QST,
    END_FED_ZEPP_WIKIPEDIA, END_FED_ZEPP_ARRL,
    FUCHS_WIKIPEDIA, FUCHS_QST, FUCHS_DARC,
    EXTENDED_DOUBLE_ZEPP_WIKIPEDIA, EXTENDED_DOUBLE_ZEPP_QST,
    INVERTED_L_WIRE_WIKIPEDIA, INVERTED_L_WIRE_QST, INVERTED_L_WIRE_ARRL,
    TERMINATED_V_WIKIPEDIA, TERMINATED_V_BRUCE, TERMINATED_V_CARTER,
    FOUR_BAY_VHF_ARRAY_WIKIPEDIA,
    BRUCE_ARRAY_WIKIPEDIA, BRUCE_ARRAY_PATENT, BRUCE_ARRAY_ARRL,
    STERBA_CURTAIN_WIKIPEDIA, STERBA_CURTAIN_PATENT, STERBA_CURTAIN_CEBIK,
    W1HBQ_WIKIPEDIA,
    W8JK_WIKIPEDIA, W8JK_QST,
    ZL_SPECIAL_WIKIPEDIA, ZL_SPECIAL_CEBIK, ZL_SPECIAL_PRICHARD,
    REVERSIBLE_BEAM_WIKIPEDIA, REVERSIBLE_BEAM_ARRL,
    G6LX_RECTANGULAR_LOOP_CEBIK,
    G4ZU_BIRDCAGE_CQ, G4ZU_BIRDCAGE_CEBIK,
    ANTENNA_ARTICLE_INDEX,
    QUAD_HISTORY_WIKIPEDIA, SWISS_QUAD_PATENT, SWISS_QUAD_BAUMGARTNER,
    DJ4VM_MULTIBAND_QUAD_BOLDT_HAM_RADIO, DJ4VM_MULTIBAND_QUAD_BOLDT_AMATEUR_RADIO,
    VK2AOU_TRIBAND_QUAD_RUCKERT_AMATEUR_RADIO, VK2AOU_TRIBAND_QUAD_RUCKERT_QST,
    DELTA_LOOP_GEOMETRY_WIKIPEDIA,
    HB9ADQ_MULTIBAND_DELTA_HAM_RADIO,
    KH6OR_DUAL_BAND_YAGI_ORR_HANDBOOK,
    W8FYR_DUAL_BAND_YAGI_CEBIK,
    CQPA_ORR,
    KC6T_QUAD_STEIN,
    W4NNQ_KRIDLER,
    VK2ABQ_CEBIK, VK2ABQ_PRITCHARD,
    WA0UDJ_TRIBAND_DELTA_GROSSMANN_QST, WA0UDJ_TRIBAND_DELTA_MCCOY_QST,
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
    val secondaryFamily: Int? = null,
    val artworkCaption: Int? = null,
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
        R.string.handbook_jpole_pages, R.string.handbook_jpole_wikipedia, J_POLE_WIKIPEDIA,
        artworkCaption = R.string.handbook_jpole_artwork_caption),
    SLIM_JIM("slim-jim", R.string.slim_jim_title, R.string.handbook_vertical,
        R.string.handbook_slim_jim_search, R.string.handbook_slim_jim_summary,
        R.drawable.handbook_thumbnail_slim_jim, R.drawable.handbook_slim_jim_illustration,
        R.string.handbook_slim_jim_illustration_description, R.string.handbook_slim_jim_intro,
        R.string.handbook_slim_jim_scenarios, R.string.handbook_slim_jim_frequencies,
        R.string.handbook_slim_jim_advantages, R.string.handbook_slim_jim_drawbacks,
        R.string.handbook_slim_jim_pages, R.string.handbook_slim_jim_wikipedia, SLIM_JIM_WIKIPEDIA,
        artworkCaption = R.string.handbook_slim_jim_artwork_caption),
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
    HEXBEAM("hexbeam", R.string.handbook_hexbeam_title, R.string.handbook_directional,
        R.string.handbook_hexbeam_search, R.string.handbook_hexbeam_summary,
        R.drawable.handbook_thumbnail_hexbeam, R.drawable.handbook_hexbeam_illustration,
        R.string.handbook_hexbeam_illustration_description, R.string.handbook_hexbeam_intro,
        R.string.handbook_hexbeam_scenarios, R.string.handbook_hexbeam_frequencies,
        R.string.handbook_hexbeam_advantages, R.string.handbook_hexbeam_drawbacks,
        R.string.handbook_hexbeam_pages, R.string.handbook_hexbeam_g3txq, HEXBEAM_BROADBAND_URL),
    HALO("halo", R.string.halo_title, R.string.handbook_wire,
        R.string.handbook_halo_search, R.string.handbook_halo_summary,
        R.drawable.handbook_thumbnail_halo, R.drawable.handbook_halo_illustration,
        R.string.handbook_halo_illustration_description, R.string.handbook_halo_intro,
        R.string.handbook_halo_scenarios, R.string.handbook_halo_frequencies,
        R.string.handbook_halo_advantages, R.string.handbook_halo_drawbacks,
        R.string.handbook_halo_pages, R.string.handbook_halo_wikipedia, HALO_WIKIPEDIA,
        artworkCaption = R.string.handbook_halo_artwork_caption),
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
        R.string.handbook_directional_delta_pages, R.string.handbook_directional_delta_wikipedia, SMALL_LOOP_WIKIPEDIA,
        artworkCaption = R.string.handbook_directional_delta_artwork_caption),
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
        R.string.handbook_turnstile_pages, R.string.handbook_turnstile_wikipedia, TURNSTILE_WIKIPEDIA,
        artworkCaption = R.string.handbook_turnstile_artwork_caption),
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
        R.string.handbook_maltese_cross_pages, R.string.handbook_maltese_cross_wikipedia, MALTESE_CROSS_WIKIPEDIA,
        artworkCaption = R.string.handbook_maltese_cross_artwork_caption),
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
        R.string.handbook_angled_planar_pages, R.string.handbook_angled_planar_wikipedia, BOW_TIE_WIKIPEDIA,
        artworkCaption = R.string.handbook_angled_planar_artwork_caption),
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
        R.string.handbook_folded_slot_pages, R.string.handbook_folded_slot_wikipedia, PLANAR_SLOT_WIKIPEDIA,
        artworkCaption = R.string.handbook_folded_slot_artwork_caption),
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
        R.string.handbook_contour_slot_pages, R.string.handbook_contour_slot_wikipedia, PLANAR_SLOT_WIKIPEDIA,
        artworkCaption = R.string.handbook_contour_slot_artwork_caption),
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
        R.string.handbook_ddrr_pages, R.string.handbook_ddrr_wikipedia, GROUND_PLANE_WIKIPEDIA,
        artworkCaption = R.string.handbook_ddrr_artwork_caption),
    X_QUAD("x-quad", R.string.handbook_x_quad_title, R.string.handbook_directional,
        R.string.handbook_x_quad_search, R.string.handbook_x_quad_summary,
        R.drawable.handbook_thumbnail_x_quad, R.drawable.handbook_x_quad_illustration,
        R.string.handbook_x_quad_illustration_description, R.string.handbook_x_quad_intro,
        R.string.handbook_x_quad_scenarios, R.string.handbook_x_quad_frequencies,
        R.string.handbook_x_quad_advantages, R.string.handbook_x_quad_drawbacks,
        R.string.handbook_x_quad_pages, R.string.handbook_x_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    DIRECTIONAL_VHF_RING("directional-vhf-ring", R.string.handbook_directional_vhf_ring_title, R.string.handbook_directional,
        R.string.handbook_directional_vhf_ring_search, R.string.handbook_directional_vhf_ring_summary,
        R.drawable.handbook_thumbnail_directional_vhf_ring, R.drawable.handbook_directional_vhf_ring_illustration,
        R.string.handbook_directional_vhf_ring_illustration_description, R.string.handbook_directional_vhf_ring_intro,
        R.string.handbook_directional_vhf_ring_scenarios, R.string.handbook_directional_vhf_ring_frequencies,
        R.string.handbook_directional_vhf_ring_advantages, R.string.handbook_directional_vhf_ring_drawbacks,
        R.string.handbook_directional_vhf_ring_pages, R.string.handbook_directional_vhf_ring_wikipedia, DOUBLE_QUAD_WIKIPEDIA,
        artworkCaption = R.string.handbook_directional_vhf_ring_artwork_caption),
    WINDOW_QUAD("window-quad", R.string.handbook_window_quad_title, R.string.handbook_loop,
        R.string.handbook_window_quad_search, R.string.handbook_window_quad_summary,
        R.drawable.handbook_thumbnail_window_quad, R.drawable.handbook_window_quad_illustration,
        R.string.handbook_window_quad_illustration_description, R.string.handbook_window_quad_intro,
        R.string.handbook_window_quad_scenarios, R.string.handbook_window_quad_frequencies,
        R.string.handbook_window_quad_advantages, R.string.handbook_window_quad_drawbacks,
        R.string.handbook_window_quad_pages, R.string.handbook_window_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    MOBILE_HF_WHIP("mobile-hf-whip", R.string.handbook_mobile_hf_whip_title, R.string.handbook_vertical,
        R.string.handbook_mobile_hf_whip_search, R.string.handbook_mobile_hf_whip_summary,
        R.drawable.handbook_thumbnail_mobile_hf_whip, R.drawable.handbook_mobile_hf_whip_illustration,
        R.string.handbook_mobile_hf_whip_illustration_description, R.string.handbook_mobile_hf_whip_intro,
        R.string.handbook_mobile_hf_whip_scenarios, R.string.handbook_mobile_hf_whip_frequencies,
        R.string.handbook_mobile_hf_whip_advantages, R.string.handbook_mobile_hf_whip_drawbacks,
        R.string.handbook_mobile_hf_whip_pages, R.string.handbook_mobile_hf_whip_wikipedia, MOBILE_HF_WHIP_WIKIPEDIA),
    FERRITE_ROD("ferrite-rod", R.string.handbook_ferrite_rod_title, R.string.handbook_special,
        R.string.handbook_ferrite_rod_search, R.string.handbook_ferrite_rod_summary,
        R.drawable.handbook_thumbnail_ferrite_rod, R.drawable.handbook_ferrite_rod_illustration,
        R.string.handbook_ferrite_rod_illustration_description, R.string.handbook_ferrite_rod_intro,
        R.string.handbook_ferrite_rod_scenarios, R.string.handbook_ferrite_rod_frequencies,
        R.string.handbook_ferrite_rod_advantages, R.string.handbook_ferrite_rod_drawbacks,
        R.string.handbook_ferrite_rod_pages, R.string.handbook_ferrite_rod_wikipedia, FERRITE_ROD_WIKIPEDIA),
    ACTIVE_MONOPOLE("active-monopole", R.string.handbook_active_monopole_title, R.string.handbook_special,
        R.string.handbook_active_monopole_search, R.string.handbook_active_monopole_summary,
        R.drawable.handbook_thumbnail_active_monopole, R.drawable.handbook_active_monopole_illustration,
        R.string.handbook_active_monopole_illustration_description, R.string.handbook_active_monopole_intro,
        R.string.handbook_active_monopole_scenarios, R.string.handbook_active_monopole_frequencies,
        R.string.handbook_active_monopole_advantages, R.string.handbook_active_monopole_drawbacks,
        R.string.handbook_active_monopole_pages, R.string.handbook_active_monopole_wikipedia, ACTIVE_MONOPOLE_WIKIPEDIA),
    ACTIVE_LOOP("active-loop", R.string.handbook_active_loop_title, R.string.handbook_loop,
        R.string.handbook_active_loop_search, R.string.handbook_active_loop_summary,
        R.drawable.handbook_thumbnail_active_loop, R.drawable.handbook_active_loop_illustration,
        R.string.handbook_active_loop_illustration_description, R.string.handbook_active_loop_intro,
        R.string.handbook_active_loop_scenarios, R.string.handbook_active_loop_frequencies,
        R.string.handbook_active_loop_advantages, R.string.handbook_active_loop_drawbacks,
        R.string.handbook_active_loop_pages, R.string.handbook_active_loop_wikipedia, ACTIVE_LOOP_WIKIPEDIA),
    WINDOM("windom", R.string.handbook_windom_title, R.string.handbook_wire,
        R.string.handbook_windom_search, R.string.handbook_windom_summary,
        R.drawable.handbook_thumbnail_windom, R.drawable.handbook_windom_illustration,
        R.string.handbook_windom_illustration_description, R.string.handbook_windom_intro,
        R.string.handbook_windom_scenarios, R.string.handbook_windom_frequencies,
        R.string.handbook_windom_advantages, R.string.handbook_windom_drawbacks,
        R.string.handbook_windom_pages, R.string.handbook_windom_wikipedia, WINDOM_WIKIPEDIA),
    END_FED_ZEPP("end-fed-zepp", R.string.handbook_end_fed_zepp_title, R.string.handbook_wire,
        R.string.handbook_end_fed_zepp_search, R.string.handbook_end_fed_zepp_summary,
        R.drawable.handbook_thumbnail_windom, R.drawable.handbook_end_fed_zepp_illustration,
        R.string.handbook_end_fed_zepp_illustration_description, R.string.handbook_end_fed_zepp_intro,
        R.string.handbook_end_fed_zepp_scenarios, R.string.handbook_end_fed_zepp_frequencies,
        R.string.handbook_end_fed_zepp_advantages, R.string.handbook_end_fed_zepp_drawbacks,
        R.string.handbook_end_fed_zepp_pages, R.string.handbook_end_fed_zepp_wikipedia, END_FED_ZEPP_WIKIPEDIA),
    FUCHS("fuchs", R.string.handbook_fuchs_title, R.string.handbook_wire,
        R.string.handbook_fuchs_search, R.string.handbook_fuchs_summary,
        R.drawable.handbook_thumbnail_windom, R.drawable.handbook_fuchs_illustration,
        R.string.handbook_fuchs_illustration_description, R.string.handbook_fuchs_intro,
        R.string.handbook_fuchs_scenarios, R.string.handbook_fuchs_frequencies,
        R.string.handbook_fuchs_advantages, R.string.handbook_fuchs_drawbacks,
        R.string.handbook_fuchs_pages, R.string.handbook_fuchs_wikipedia, FUCHS_WIKIPEDIA),
    EXTENDED_DOUBLE_ZEPP("extended-double-zepp", R.string.handbook_extended_double_zepp_title, R.string.handbook_wire,
        R.string.handbook_extended_double_zepp_search, R.string.handbook_extended_double_zepp_summary,
        R.drawable.handbook_thumbnail_windom, R.drawable.handbook_extended_double_zepp_illustration,
        R.string.handbook_extended_double_zepp_illustration_description, R.string.handbook_extended_double_zepp_intro,
        R.string.handbook_extended_double_zepp_scenarios, R.string.handbook_extended_double_zepp_frequencies,
        R.string.handbook_extended_double_zepp_advantages, R.string.handbook_extended_double_zepp_drawbacks,
        R.string.handbook_extended_double_zepp_pages, R.string.handbook_extended_double_zepp_wikipedia, EXTENDED_DOUBLE_ZEPP_WIKIPEDIA),
    INVERTED_L_WIRE("inverted-l-wire", R.string.handbook_inverted_l_wire_title, R.string.handbook_wire,
        R.string.handbook_inverted_l_wire_search, R.string.handbook_inverted_l_wire_summary,
        R.drawable.handbook_thumbnail_windom, R.drawable.handbook_inverted_l_wire_illustration,
        R.string.handbook_inverted_l_wire_illustration_description, R.string.handbook_inverted_l_wire_intro,
        R.string.handbook_inverted_l_wire_scenarios, R.string.handbook_inverted_l_wire_frequencies,
        R.string.handbook_inverted_l_wire_advantages, R.string.handbook_inverted_l_wire_drawbacks,
        R.string.handbook_inverted_l_wire_pages, R.string.handbook_inverted_l_wire_wikipedia, INVERTED_L_WIRE_WIKIPEDIA),
    TERMINATED_V("terminated-v", R.string.handbook_terminated_v_title, R.string.handbook_directional,
        R.string.handbook_terminated_v_search, R.string.handbook_terminated_v_summary,
        R.drawable.handbook_thumbnail_windom, R.drawable.handbook_terminated_v_illustration,
        R.string.handbook_terminated_v_illustration_description, R.string.handbook_terminated_v_intro,
        R.string.handbook_terminated_v_scenarios, R.string.handbook_terminated_v_frequencies,
        R.string.handbook_terminated_v_advantages, R.string.handbook_terminated_v_drawbacks,
        R.string.handbook_terminated_v_pages, R.string.handbook_terminated_v_wikipedia, TERMINATED_V_WIKIPEDIA,
        artworkCaption = R.string.handbook_terminated_v_artwork_caption),
    BRUCE_ARRAY("bruce-array", R.string.handbook_bruce_array_title, R.string.handbook_directional,
        R.string.handbook_bruce_array_search, R.string.handbook_bruce_array_summary,
        R.drawable.handbook_thumbnail_bruce_array, R.drawable.handbook_bruce_array_illustration,
        R.string.handbook_bruce_array_illustration_description, R.string.handbook_bruce_array_intro,
        R.string.handbook_bruce_array_scenarios, R.string.handbook_bruce_array_frequencies,
        R.string.handbook_bruce_array_advantages, R.string.handbook_bruce_array_drawbacks,
        R.string.handbook_bruce_array_pages, R.string.handbook_bruce_array_wikipedia, BRUCE_ARRAY_WIKIPEDIA,
        artworkCaption = R.string.handbook_bruce_array_artwork_caption),
    STERBA_CURTAIN("sterba-curtain", R.string.handbook_sterba_curtain_title, R.string.handbook_directional,
        R.string.handbook_sterba_curtain_search, R.string.handbook_sterba_curtain_summary,
        R.drawable.handbook_thumbnail_sterba_curtain, R.drawable.handbook_sterba_curtain_illustration,
        R.string.handbook_sterba_curtain_illustration_description, R.string.handbook_sterba_curtain_intro,
        R.string.handbook_sterba_curtain_scenarios, R.string.handbook_sterba_curtain_frequencies,
        R.string.handbook_sterba_curtain_advantages, R.string.handbook_sterba_curtain_drawbacks,
        R.string.handbook_sterba_curtain_pages, R.string.handbook_sterba_curtain_wikipedia, STERBA_CURTAIN_WIKIPEDIA),
    W8JK("w8jk", R.string.handbook_w8jk_title, R.string.handbook_directional,
        R.string.handbook_w8jk_search, R.string.handbook_w8jk_summary,
        R.drawable.handbook_thumbnail_w8jk, R.drawable.handbook_w8jk_illustration,
        R.string.handbook_w8jk_illustration_description, R.string.handbook_w8jk_intro,
        R.string.handbook_w8jk_scenarios, R.string.handbook_w8jk_frequencies,
        R.string.handbook_w8jk_advantages, R.string.handbook_w8jk_drawbacks,
        R.string.handbook_w8jk_pages, R.string.handbook_w8jk_wikipedia, W8JK_WIKIPEDIA),
    ZL_SPECIAL("zl-special", R.string.handbook_zl_special_title, R.string.handbook_directional,
        R.string.handbook_zl_special_search, R.string.handbook_zl_special_summary,
        R.drawable.handbook_thumbnail_zl_special, R.drawable.handbook_zl_special_illustration,
        R.string.handbook_zl_special_illustration_description, R.string.handbook_zl_special_intro,
        R.string.handbook_zl_special_scenarios, R.string.handbook_zl_special_frequencies,
        R.string.handbook_zl_special_advantages, R.string.handbook_zl_special_drawbacks,
        R.string.handbook_zl_special_pages, R.string.handbook_zl_special_wikipedia, ZL_SPECIAL_WIKIPEDIA),
    REVERSIBLE_BEAM("reversible-beam", R.string.handbook_reversible_beam_title, R.string.handbook_directional,
        R.string.handbook_reversible_beam_search, R.string.handbook_reversible_beam_summary,
        R.drawable.handbook_thumbnail_reversible_beam, R.drawable.handbook_reversible_beam_illustration,
        R.string.handbook_reversible_beam_illustration_description, R.string.handbook_reversible_beam_intro,
        R.string.handbook_reversible_beam_scenarios, R.string.handbook_reversible_beam_frequencies,
        R.string.handbook_reversible_beam_advantages, R.string.handbook_reversible_beam_drawbacks,
        R.string.handbook_reversible_beam_pages, R.string.handbook_reversible_beam_wikipedia, REVERSIBLE_BEAM_WIKIPEDIA,
        artworkCaption = R.string.handbook_reversible_beam_artwork_caption),
    G6LX_RECTANGULAR_LOOP("g6lx-rectangular-loop", R.string.handbook_g6lx_rectangular_loop_title, R.string.handbook_loop,
        R.string.handbook_g6lx_rectangular_loop_search, R.string.handbook_g6lx_rectangular_loop_summary,
        R.drawable.handbook_thumbnail_g6lx_rectangular_loop, R.drawable.handbook_g6lx_rectangular_loop_illustration,
        R.string.handbook_g6lx_rectangular_loop_illustration_description, R.string.handbook_g6lx_rectangular_loop_intro,
        R.string.handbook_g6lx_rectangular_loop_scenarios, R.string.handbook_g6lx_rectangular_loop_frequencies,
        R.string.handbook_g6lx_rectangular_loop_advantages, R.string.handbook_g6lx_rectangular_loop_drawbacks,
        R.string.handbook_g6lx_rectangular_loop_pages, R.string.handbook_g6lx_rectangular_loop_wikipedia, FULL_WAVE_LOOP_WIKIPEDIA),
    G4ZU_BIRDCAGE("g4zu-birdcage", R.string.handbook_g4zu_birdcage_title, R.string.handbook_directional,
        R.string.handbook_g4zu_birdcage_search, R.string.handbook_g4zu_birdcage_summary,
        R.drawable.handbook_thumbnail_g4zu_birdcage, R.drawable.handbook_g4zu_birdcage_illustration,
        R.string.handbook_g4zu_birdcage_illustration_description, R.string.handbook_g4zu_birdcage_intro,
        R.string.handbook_g4zu_birdcage_scenarios, R.string.handbook_g4zu_birdcage_frequencies,
        R.string.handbook_g4zu_birdcage_advantages, R.string.handbook_g4zu_birdcage_drawbacks,
        R.string.handbook_g4zu_birdcage_pages, R.string.handbook_g4zu_birdcage_wikipedia, DOUBLE_QUAD_WIKIPEDIA, secondaryFamily = R.string.handbook_loop,
        artworkCaption = R.string.handbook_g4zu_birdcage_artwork_caption),
    DL2FA_DRIVEN_QUAD("dl2fa-driven-quad", R.string.handbook_dl2fa_driven_quad_title, R.string.handbook_directional,
        R.string.handbook_dl2fa_driven_quad_search, R.string.handbook_dl2fa_driven_quad_summary,
        R.drawable.handbook_thumbnail_dl2fa_driven_quad, R.drawable.handbook_dl2fa_driven_quad_illustration,
        R.string.handbook_dl2fa_driven_quad_illustration_description, R.string.handbook_dl2fa_driven_quad_intro,
        R.string.handbook_dl2fa_driven_quad_scenarios, R.string.handbook_dl2fa_driven_quad_frequencies,
        R.string.handbook_dl2fa_driven_quad_advantages, R.string.handbook_dl2fa_driven_quad_drawbacks,
        R.string.handbook_dl2fa_driven_quad_pages, R.string.handbook_dl2fa_driven_quad_wikipedia, REVERSIBLE_BEAM_WIKIPEDIA, secondaryFamily = R.string.handbook_loop,
        artworkCaption = R.string.handbook_dl2fa_driven_quad_artwork_caption),
    SWISS_QUAD("swiss-quad", R.string.handbook_swiss_quad_title, R.string.handbook_directional,
        R.string.handbook_swiss_quad_search, R.string.handbook_swiss_quad_summary,
        R.drawable.handbook_thumbnail_swiss_quad, R.drawable.handbook_swiss_quad_illustration,
        R.string.handbook_swiss_quad_illustration_description, R.string.handbook_swiss_quad_intro,
        R.string.handbook_swiss_quad_scenarios, R.string.handbook_swiss_quad_frequencies,
        R.string.handbook_swiss_quad_advantages, R.string.handbook_swiss_quad_drawbacks,
        R.string.handbook_swiss_quad_pages, R.string.handbook_swiss_quad_wikipedia, QUAD_HISTORY_WIKIPEDIA, secondaryFamily = R.string.handbook_loop),
    DJ4VM_MULTIBAND_QUAD("dj4vm-multiband-quad", R.string.handbook_dj4vm_multiband_quad_title, R.string.handbook_directional,
        R.string.handbook_dj4vm_multiband_quad_search, R.string.handbook_dj4vm_multiband_quad_summary,
        R.drawable.handbook_thumbnail_dj4vm_multiband_quad, R.drawable.handbook_dj4vm_multiband_quad_illustration,
        R.string.handbook_dj4vm_multiband_quad_illustration_description, R.string.handbook_dj4vm_multiband_quad_intro,
        R.string.handbook_dj4vm_multiband_quad_scenarios, R.string.handbook_dj4vm_multiband_quad_frequencies,
        R.string.handbook_dj4vm_multiband_quad_advantages, R.string.handbook_dj4vm_multiband_quad_drawbacks,
        R.string.handbook_dj4vm_multiband_quad_pages, R.string.handbook_dj4vm_multiband_quad_wikipedia, QUAD_HISTORY_WIKIPEDIA, secondaryFamily = R.string.handbook_loop),
    VK2AOU_TRIBAND_QUAD("vk2aou-triband-quad", R.string.handbook_vk2aou_triband_quad_title, R.string.handbook_directional,
        R.string.handbook_vk2aou_triband_quad_search, R.string.handbook_vk2aou_triband_quad_summary,
        R.drawable.handbook_thumbnail_vk2aou_triband_quad, R.drawable.handbook_vk2aou_triband_quad_illustration,
        R.string.handbook_vk2aou_triband_quad_illustration_description, R.string.handbook_vk2aou_triband_quad_intro,
        R.string.handbook_vk2aou_triband_quad_scenarios, R.string.handbook_vk2aou_triband_quad_frequencies,
        R.string.handbook_vk2aou_triband_quad_advantages, R.string.handbook_vk2aou_triband_quad_drawbacks,
        R.string.handbook_vk2aou_triband_quad_pages, R.string.handbook_vk2aou_triband_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA, secondaryFamily = R.string.handbook_loop),
    COMPACT_DUAL_BAND_DELTA("compact-dual-band-delta", R.string.handbook_compact_dual_band_delta_title, R.string.handbook_directional,
        R.string.handbook_compact_dual_band_delta_search, R.string.handbook_compact_dual_band_delta_summary,
        R.drawable.handbook_thumbnail_compact_dual_band_delta, R.drawable.handbook_compact_dual_band_delta_illustration,
        R.string.handbook_compact_dual_band_delta_illustration_description, R.string.handbook_compact_dual_band_delta_intro,
        R.string.handbook_compact_dual_band_delta_scenarios, R.string.handbook_compact_dual_band_delta_frequencies,
        R.string.handbook_compact_dual_band_delta_advantages, R.string.handbook_compact_dual_band_delta_drawbacks,
        R.string.handbook_compact_dual_band_delta_pages, R.string.handbook_compact_dual_band_delta_wikipedia, DELTA_LOOP_GEOMETRY_WIKIPEDIA, secondaryFamily = R.string.handbook_loop),
    WA0UDJ_TRIBAND_DELTA("wa0udj-triband-delta", R.string.handbook_wa0udj_triband_delta_title, R.string.handbook_directional,
        R.string.handbook_wa0udj_triband_delta_search, R.string.handbook_wa0udj_triband_delta_summary,
        R.drawable.handbook_thumbnail_wa0udj_triband_delta, R.drawable.handbook_wa0udj_triband_delta_illustration,
        R.string.handbook_wa0udj_triband_delta_illustration_description, R.string.handbook_wa0udj_triband_delta_intro,
        R.string.handbook_wa0udj_triband_delta_scenarios, R.string.handbook_wa0udj_triband_delta_frequencies,
        R.string.handbook_wa0udj_triband_delta_advantages, R.string.handbook_wa0udj_triband_delta_drawbacks,
        R.string.handbook_wa0udj_triband_delta_pages, R.string.handbook_wa0udj_triband_delta_wikipedia, DELTA_LOOP_GEOMETRY_WIKIPEDIA, secondaryFamily = R.string.handbook_loop),
    HB9ADQ_MULTIBAND_DELTA("hb9adq-multiband-delta", R.string.handbook_hb9adq_multiband_delta_title, R.string.handbook_loop,
        R.string.handbook_hb9adq_multiband_delta_search, R.string.handbook_hb9adq_multiband_delta_summary,
        R.drawable.handbook_thumbnail_hb9adq_multiband_delta, R.drawable.handbook_hb9adq_multiband_delta_illustration,
        R.string.handbook_hb9adq_multiband_delta_illustration_description, R.string.handbook_hb9adq_multiband_delta_intro,
        R.string.handbook_hb9adq_multiband_delta_scenarios, R.string.handbook_hb9adq_multiband_delta_frequencies,
        R.string.handbook_hb9adq_multiband_delta_advantages, R.string.handbook_hb9adq_multiband_delta_drawbacks,
        R.string.handbook_hb9adq_multiband_delta_pages, R.string.handbook_hb9adq_multiband_delta_wikipedia, DELTA_LOOP_GEOMETRY_WIKIPEDIA),
    KH6OR_DUAL_BAND_YAGI("kh6or-dual-band-yagi", R.string.handbook_kh6or_dual_band_yagi_title, R.string.handbook_directional,
        R.string.handbook_kh6or_dual_band_yagi_search, R.string.handbook_kh6or_dual_band_yagi_summary,
        R.drawable.handbook_thumbnail_kh6or_dual_band_yagi, R.drawable.handbook_kh6or_dual_band_yagi_illustration,
        R.string.handbook_kh6or_dual_band_yagi_illustration_description, R.string.handbook_kh6or_dual_band_yagi_intro,
        R.string.handbook_kh6or_dual_band_yagi_scenarios, R.string.handbook_kh6or_dual_band_yagi_frequencies,
        R.string.handbook_kh6or_dual_band_yagi_advantages, R.string.handbook_kh6or_dual_band_yagi_drawbacks,
        R.string.handbook_kh6or_dual_band_yagi_pages, R.string.handbook_kh6or_dual_band_yagi_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_kh6or_dual_band_yagi_artwork_caption),
    W8FYR_DUAL_BAND_YAGI("w8fyr-dual-band-yagi", R.string.handbook_w8fyr_dual_band_yagi_title, R.string.handbook_directional,
        R.string.handbook_w8fyr_dual_band_yagi_search, R.string.handbook_w8fyr_dual_band_yagi_summary,
        R.drawable.handbook_thumbnail_w8fyr_dual_band_yagi, R.drawable.handbook_w8fyr_dual_band_yagi_illustration,
        R.string.handbook_w8fyr_dual_band_yagi_illustration_description, R.string.handbook_w8fyr_dual_band_yagi_intro,
        R.string.handbook_w8fyr_dual_band_yagi_scenarios, R.string.handbook_w8fyr_dual_band_yagi_frequencies,
        R.string.handbook_w8fyr_dual_band_yagi_advantages, R.string.handbook_w8fyr_dual_band_yagi_drawbacks,
        R.string.handbook_w8fyr_dual_band_yagi_pages, R.string.handbook_w8fyr_dual_band_yagi_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_w8fyr_dual_band_yagi_artwork_caption),
    W4KFC_DUAL_BAND_YAGI("w4kfc-dual-band-yagi", R.string.handbook_w4kfc_dual_band_yagi_title, R.string.handbook_directional,
        R.string.handbook_w4kfc_dual_band_yagi_search, R.string.handbook_w4kfc_dual_band_yagi_summary,
        R.drawable.handbook_thumbnail_w4kfc_dual_band_yagi, R.drawable.handbook_w4kfc_dual_band_yagi_illustration,
        R.string.handbook_w4kfc_dual_band_yagi_illustration_description, R.string.handbook_w4kfc_dual_band_yagi_intro,
        R.string.handbook_w4kfc_dual_band_yagi_scenarios, R.string.handbook_w4kfc_dual_band_yagi_frequencies,
        R.string.handbook_w4kfc_dual_band_yagi_advantages, R.string.handbook_w4kfc_dual_band_yagi_drawbacks,
        R.string.handbook_w4kfc_dual_band_yagi_pages, R.string.handbook_w4kfc_dual_band_yagi_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_w4kfc_dual_band_yagi_artwork_caption),
    VK2ABQ("vk2abq", R.string.handbook_vk2abq_title, R.string.handbook_directional,
        R.string.handbook_vk2abq_search, R.string.handbook_vk2abq_summary,
        R.drawable.handbook_thumbnail_vk2abq, R.drawable.handbook_vk2abq_illustration,
        R.string.handbook_vk2abq_illustration_description, R.string.handbook_vk2abq_intro,
        R.string.handbook_vk2abq_scenarios, R.string.handbook_vk2abq_frequencies,
        R.string.handbook_vk2abq_advantages, R.string.handbook_vk2abq_drawbacks,
        R.string.handbook_vk2abq_pages, R.string.handbook_vk2abq_wikipedia, MOXON_WIKIPEDIA),
    W4NNQ("w4nnq", R.string.handbook_w4nnq_title, R.string.handbook_directional,
        R.string.handbook_w4nnq_search, R.string.handbook_w4nnq_summary,
        R.drawable.handbook_thumbnail_w4nnq, R.drawable.handbook_w4nnq_illustration,
        R.string.handbook_w4nnq_illustration_description, R.string.handbook_w4nnq_intro,
        R.string.handbook_w4nnq_scenarios, R.string.handbook_w4nnq_frequencies,
        R.string.handbook_w4nnq_advantages, R.string.handbook_w4nnq_drawbacks,
        R.string.handbook_w4nnq_pages, R.string.handbook_w4nnq_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    CQPA("cqpa", R.string.handbook_cqpa_title, R.string.handbook_directional,
        R.string.handbook_cqpa_search, R.string.handbook_cqpa_summary,
        R.drawable.handbook_thumbnail_cqpa, R.drawable.handbook_cqpa_illustration,
        R.string.handbook_cqpa_illustration_description, R.string.handbook_cqpa_intro,
        R.string.handbook_cqpa_scenarios, R.string.handbook_cqpa_frequencies,
        R.string.handbook_cqpa_advantages, R.string.handbook_cqpa_drawbacks,
        R.string.handbook_cqpa_pages, R.string.handbook_cqpa_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    GUYED_QUAD("guyedQuad", R.string.handbook_guyed_quad_title, R.string.handbook_directional,
        R.string.handbook_guyed_quad_search, R.string.handbook_guyed_quad_summary,
        R.drawable.handbook_thumbnail_guyed_quad, R.drawable.handbook_guyed_quad_illustration,
        R.string.handbook_guyed_quad_illustration_description, R.string.handbook_guyed_quad_intro,
        R.string.handbook_guyed_quad_scenarios, R.string.handbook_guyed_quad_frequencies,
        R.string.handbook_guyed_quad_advantages, R.string.handbook_guyed_quad_drawbacks,
        R.string.handbook_guyed_quad_pages, R.string.handbook_guyed_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    FOUR_ELEMENT_QUAD("fourElementQuad", R.string.handbook_four_element_quad_title, R.string.handbook_directional,
        R.string.handbook_four_element_quad_search, R.string.handbook_four_element_quad_summary,
        R.drawable.handbook_thumbnail_four_element_quad, R.drawable.handbook_four_element_quad_illustration,
        R.string.handbook_four_element_quad_illustration_description, R.string.handbook_four_element_quad_intro,
        R.string.handbook_four_element_quad_scenarios, R.string.handbook_four_element_quad_frequencies,
        R.string.handbook_four_element_quad_advantages, R.string.handbook_four_element_quad_drawbacks,
        R.string.handbook_four_element_quad_pages, R.string.handbook_four_element_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    THREE_FIVE_ELEMENT_QUAD("threeFiveElementQuad", R.string.handbook_three_five_element_quad_title, R.string.handbook_directional,
        R.string.handbook_three_five_element_quad_search, R.string.handbook_three_five_element_quad_summary,
        R.drawable.handbook_thumbnail_three_five_element_quad, R.drawable.handbook_three_five_element_quad_illustration,
        R.string.handbook_three_five_element_quad_illustration_description, R.string.handbook_three_five_element_quad_intro,
        R.string.handbook_three_five_element_quad_scenarios, R.string.handbook_three_five_element_quad_frequencies,
        R.string.handbook_three_five_element_quad_advantages, R.string.handbook_three_five_element_quad_drawbacks,
        R.string.handbook_three_five_element_quad_pages, R.string.handbook_three_five_element_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    KC6T_QUAD("kc6tQuad", R.string.handbook_kc6t_quad_title, R.string.handbook_directional,
        R.string.handbook_kc6t_quad_search, R.string.handbook_kc6t_quad_summary,
        R.drawable.handbook_thumbnail_kc6t_quad, R.drawable.handbook_kc6t_quad_illustration,
        R.string.handbook_kc6t_quad_illustration_description, R.string.handbook_kc6t_quad_intro,
        R.string.handbook_kc6t_quad_scenarios, R.string.handbook_kc6t_quad_frequencies,
        R.string.handbook_kc6t_quad_advantages, R.string.handbook_kc6t_quad_drawbacks,
        R.string.handbook_kc6t_quad_pages, R.string.handbook_kc6t_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    NESTED_DUAL_BAND_DELTA("nestedDualBandDelta", R.string.handbook_nested_dual_band_delta_title, R.string.handbook_directional,
        R.string.handbook_nested_dual_band_delta_search, R.string.handbook_nested_dual_band_delta_summary,
        R.drawable.handbook_thumbnail_nested_dual_band_delta, R.drawable.handbook_nested_dual_band_delta_illustration,
        R.string.handbook_nested_dual_band_delta_illustration_description, R.string.handbook_nested_dual_band_delta_intro,
        R.string.handbook_nested_dual_band_delta_scenarios, R.string.handbook_nested_dual_band_delta_frequencies,
        R.string.handbook_nested_dual_band_delta_advantages, R.string.handbook_nested_dual_band_delta_drawbacks,
        R.string.handbook_nested_dual_band_delta_pages, R.string.handbook_nested_dual_band_delta_wikipedia, SMALL_LOOP_WIKIPEDIA),
    W2EGH_DELTA("w2eghDelta", R.string.handbook_w2egh_delta_title, R.string.handbook_loop,
        R.string.handbook_w2egh_delta_search, R.string.handbook_w2egh_delta_summary,
        R.drawable.handbook_thumbnail_w2egh_delta, R.drawable.handbook_w2egh_delta_illustration,
        R.string.handbook_w2egh_delta_illustration_description, R.string.handbook_w2egh_delta_intro,
        R.string.handbook_w2egh_delta_scenarios, R.string.handbook_w2egh_delta_frequencies,
        R.string.handbook_w2egh_delta_advantages, R.string.handbook_w2egh_delta_drawbacks,
        R.string.handbook_w2egh_delta_pages, R.string.handbook_w2egh_delta_wikipedia, W2EGH_DELTA_WIKIPEDIA),
    LOW_BASE_QUAD("lowBaseQuad", R.string.handbook_low_base_quad_title, R.string.handbook_directional,
        R.string.handbook_low_base_quad_search, R.string.handbook_low_base_quad_summary,
        R.drawable.handbook_thumbnail_low_base_quad, R.drawable.handbook_low_base_quad_illustration,
        R.string.handbook_low_base_quad_illustration_description, R.string.handbook_low_base_quad_intro,
        R.string.handbook_low_base_quad_scenarios, R.string.handbook_low_base_quad_frequencies,
        R.string.handbook_low_base_quad_advantages, R.string.handbook_low_base_quad_drawbacks,
        R.string.handbook_low_base_quad_pages, R.string.handbook_low_base_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    LOG_YAG("logYag", R.string.handbook_log_yag_title, R.string.handbook_directional,
        R.string.handbook_log_yag_search, R.string.handbook_log_yag_summary,
        R.drawable.handbook_thumbnail_log_yag, R.drawable.handbook_log_yag_illustration,
        R.string.handbook_log_yag_illustration_description, R.string.handbook_log_yag_intro,
        R.string.handbook_log_yag_scenarios, R.string.handbook_log_yag_frequencies,
        R.string.handbook_log_yag_advantages, R.string.handbook_log_yag_drawbacks,
        R.string.handbook_log_yag_pages, R.string.handbook_log_yag_wikipedia, LPDA_WIKIPEDIA),
    K4EWG_V("k4ewgV", R.string.handbook_k4ewg_v_title, R.string.handbook_directional,
        R.string.handbook_k4ewg_v_search, R.string.handbook_k4ewg_v_summary,
        R.drawable.handbook_thumbnail_k4ewg_v, R.drawable.handbook_k4ewg_v_illustration,
        R.string.handbook_k4ewg_v_illustration_description, R.string.handbook_k4ewg_v_intro,
        R.string.handbook_k4ewg_v_scenarios, R.string.handbook_k4ewg_v_frequencies,
        R.string.handbook_k4ewg_v_advantages, R.string.handbook_k4ewg_v_drawbacks,
        R.string.handbook_k4ewg_v_pages, R.string.handbook_k4ewg_v_wikipedia, LPDA_WIKIPEDIA),
    TELERANA("telerana", R.string.handbook_telerana_title, R.string.handbook_directional,
        R.string.handbook_telerana_search, R.string.handbook_telerana_summary,
        R.drawable.handbook_thumbnail_telerana, R.drawable.handbook_telerana_illustration,
        R.string.handbook_telerana_illustration_description, R.string.handbook_telerana_intro,
        R.string.handbook_telerana_scenarios, R.string.handbook_telerana_frequencies,
        R.string.handbook_telerana_advantages, R.string.handbook_telerana_drawbacks,
        R.string.handbook_telerana_pages, R.string.handbook_telerana_wikipedia, LPDA_WIKIPEDIA),
    SLEEVE_DIPOLE("sleeveDipole", R.string.handbook_sleeve_dipole_title, R.string.handbook_vertical,
        R.string.handbook_sleeve_dipole_search, R.string.handbook_sleeve_dipole_summary,
        R.drawable.handbook_thumbnail_sleeve_dipole, R.drawable.handbook_sleeve_dipole_illustration,
        R.string.handbook_sleeve_dipole_illustration_description, R.string.handbook_sleeve_dipole_intro,
        R.string.handbook_sleeve_dipole_scenarios, R.string.handbook_sleeve_dipole_frequencies,
        R.string.handbook_sleeve_dipole_advantages, R.string.handbook_sleeve_dipole_drawbacks,
        R.string.handbook_sleeve_dipole_pages, R.string.handbook_sleeve_dipole_wikipedia, SLEEVE_DIPOLE_WIKIPEDIA),
    HILLE_T("hilleT", R.string.handbook_hille_t_title, R.string.handbook_vertical,
        R.string.handbook_hille_t_search, R.string.handbook_hille_t_summary,
        R.drawable.handbook_thumbnail_hille_t, R.drawable.handbook_hille_t_illustration,
        R.string.handbook_hille_t_illustration_description, R.string.handbook_hille_t_intro,
        R.string.handbook_hille_t_scenarios, R.string.handbook_hille_t_frequencies,
        R.string.handbook_hille_t_advantages, R.string.handbook_hille_t_drawbacks,
        R.string.handbook_hille_t_pages, R.string.handbook_hille_t_wikipedia, HILLE_T_WIKIPEDIA),
    COAX_VERTICAL("coaxVertical", R.string.handbook_coax_vertical_title, R.string.handbook_vertical,
        R.string.handbook_coax_vertical_search, R.string.handbook_coax_vertical_summary,
        R.drawable.handbook_thumbnail_coax_vertical, R.drawable.handbook_coax_vertical_illustration,
        R.string.handbook_coax_vertical_illustration_description, R.string.handbook_coax_vertical_intro,
        R.string.handbook_coax_vertical_scenarios, R.string.handbook_coax_vertical_frequencies,
        R.string.handbook_coax_vertical_advantages, R.string.handbook_coax_vertical_drawbacks,
        R.string.handbook_coax_vertical_pages, R.string.handbook_coax_vertical_wikipedia, COAX_VERTICAL_WIKIPEDIA),
    MULTEE("multee", R.string.handbook_multee_title, R.string.handbook_vertical,
        R.string.handbook_multee_search, R.string.handbook_multee_summary,
        R.drawable.handbook_thumbnail_multee, R.drawable.handbook_multee_illustration,
        R.string.handbook_multee_illustration_description, R.string.handbook_multee_intro,
        R.string.handbook_multee_scenarios, R.string.handbook_multee_frequencies,
        R.string.handbook_multee_advantages, R.string.handbook_multee_drawbacks,
        R.string.handbook_multee_pages, R.string.handbook_multee_wikipedia, MULTEE_WIKIPEDIA),
    SWITCHED_GROUND_PLANE("switchedGroundPlane", R.string.handbook_switched_ground_plane_title, R.string.handbook_vertical,
        R.string.handbook_switched_ground_plane_search, R.string.handbook_switched_ground_plane_summary,
        R.drawable.handbook_thumbnail_switched_ground_plane, R.drawable.handbook_switched_ground_plane_illustration,
        R.string.handbook_switched_ground_plane_illustration_description, R.string.handbook_switched_ground_plane_intro,
        R.string.handbook_switched_ground_plane_scenarios, R.string.handbook_switched_ground_plane_frequencies,
        R.string.handbook_switched_ground_plane_advantages, R.string.handbook_switched_ground_plane_drawbacks,
        R.string.handbook_switched_ground_plane_pages, R.string.handbook_switched_ground_plane_wikipedia, SWITCHED_GROUND_PLANE_WIKIPEDIA),
    TRIBAND_GROUND_PLANE("tribandGroundPlane", R.string.handbook_triband_ground_plane_title, R.string.handbook_vertical,
        R.string.handbook_triband_ground_plane_search, R.string.handbook_triband_ground_plane_summary,
        R.drawable.handbook_thumbnail_triband_ground_plane, R.drawable.handbook_triband_ground_plane_illustration,
        R.string.handbook_triband_ground_plane_illustration_description, R.string.handbook_triband_ground_plane_intro,
        R.string.handbook_triband_ground_plane_scenarios, R.string.handbook_triband_ground_plane_frequencies,
        R.string.handbook_triband_ground_plane_advantages, R.string.handbook_triband_ground_plane_drawbacks,
        R.string.handbook_triband_ground_plane_pages, R.string.handbook_triband_ground_plane_wikipedia, TRIBAND_GROUND_PLANE_WIKIPEDIA),
    WB1FSB("wb1fsb", R.string.handbook_wb1fsb_title, R.string.handbook_vertical,
        R.string.handbook_wb1fsb_search, R.string.handbook_wb1fsb_summary,
        R.drawable.handbook_thumbnail_wb1fsb, R.drawable.handbook_wb1fsb_illustration,
        R.string.handbook_wb1fsb_illustration_description, R.string.handbook_wb1fsb_intro,
        R.string.handbook_wb1fsb_scenarios, R.string.handbook_wb1fsb_frequencies,
        R.string.handbook_wb1fsb_advantages, R.string.handbook_wb1fsb_drawbacks,
        R.string.handbook_wb1fsb_pages, R.string.handbook_wb1fsb_wikipedia, WB1FSB_WIKIPEDIA),
    LA1EI("la1ei", R.string.handbook_la1ei_title, R.string.handbook_vertical,
        R.string.handbook_la1ei_search, R.string.handbook_la1ei_summary,
        R.drawable.handbook_thumbnail_la1ei, R.drawable.handbook_la1ei_illustration,
        R.string.handbook_la1ei_illustration_description, R.string.handbook_la1ei_intro,
        R.string.handbook_la1ei_scenarios, R.string.handbook_la1ei_frequencies,
        R.string.handbook_la1ei_advantages, R.string.handbook_la1ei_drawbacks,
        R.string.handbook_la1ei_pages, R.string.handbook_la1ei_wikipedia, LA1EI_WIKIPEDIA),
    DL2EO("dl2eo", R.string.handbook_dl2eo_title, R.string.handbook_vertical,
        R.string.handbook_dl2eo_search, R.string.handbook_dl2eo_summary,
        R.drawable.handbook_thumbnail_dl2eo, R.drawable.handbook_dl2eo_illustration,
        R.string.handbook_dl2eo_illustration_description, R.string.handbook_dl2eo_intro,
        R.string.handbook_dl2eo_scenarios, R.string.handbook_dl2eo_frequencies,
        R.string.handbook_dl2eo_advantages, R.string.handbook_dl2eo_drawbacks,
        R.string.handbook_dl2eo_pages, R.string.handbook_dl2eo_wikipedia, DL2EO_WIKIPEDIA),
    OD5CG("od5cg", R.string.handbook_od5cg_title, R.string.handbook_vertical,
        R.string.handbook_od5cg_search, R.string.handbook_od5cg_summary,
        R.drawable.handbook_thumbnail_od5cg, R.drawable.handbook_od5cg_illustration,
        R.string.handbook_od5cg_illustration_description, R.string.handbook_od5cg_intro,
        R.string.handbook_od5cg_scenarios, R.string.handbook_od5cg_frequencies,
        R.string.handbook_od5cg_advantages, R.string.handbook_od5cg_drawbacks,
        R.string.handbook_od5cg_pages, R.string.handbook_od5cg_wikipedia, OD5CG_WIKIPEDIA),
    NO_SWITCH_GROUND_PLANE("noSwitchGroundPlane", R.string.handbook_no_switch_ground_plane_title, R.string.handbook_vertical,
        R.string.handbook_no_switch_ground_plane_search, R.string.handbook_no_switch_ground_plane_summary,
        R.drawable.handbook_thumbnail_no_switch_ground_plane, R.drawable.handbook_no_switch_ground_plane_illustration,
        R.string.handbook_no_switch_ground_plane_illustration_description, R.string.handbook_no_switch_ground_plane_intro,
        R.string.handbook_no_switch_ground_plane_scenarios, R.string.handbook_no_switch_ground_plane_frequencies,
        R.string.handbook_no_switch_ground_plane_advantages, R.string.handbook_no_switch_ground_plane_drawbacks,
        R.string.handbook_no_switch_ground_plane_pages, R.string.handbook_no_switch_ground_plane_wikipedia, GROUND_PLANE_WIKIPEDIA),
    VK2AZN("vk2azn", R.string.handbook_vk2azn_title, R.string.handbook_vertical,
        R.string.handbook_vk2azn_search, R.string.handbook_vk2azn_summary,
        R.drawable.handbook_thumbnail_vk2azn, R.drawable.handbook_vk2azn_illustration,
        R.string.handbook_vk2azn_illustration_description, R.string.handbook_vk2azn_intro,
        R.string.handbook_vk2azn_scenarios, R.string.handbook_vk2azn_frequencies,
        R.string.handbook_vk2azn_advantages, R.string.handbook_vk2azn_drawbacks,
        R.string.handbook_vk2azn_pages, R.string.handbook_vk2azn_wikipedia, VK2AZN_WIKIPEDIA),
    VK2AZN_DUAL("vk2azn-dual", R.string.handbook_vk2azn_dual_title, R.string.handbook_vertical,
        R.string.handbook_vk2azn_dual_search, R.string.handbook_vk2azn_dual_summary,
        R.drawable.handbook_thumbnail_vk2azn_dual, R.drawable.handbook_vk2azn_dual_illustration,
        R.string.handbook_vk2azn_dual_illustration_description, R.string.handbook_vk2azn_dual_intro,
        R.string.handbook_vk2azn_dual_scenarios, R.string.handbook_vk2azn_dual_frequencies,
        R.string.handbook_vk2azn_dual_advantages, R.string.handbook_vk2azn_dual_drawbacks,
        R.string.handbook_vk2azn_dual_pages, R.string.handbook_vk2azn_dual_wikipedia, SWITCHED_GROUND_PLANE_WIKIPEDIA),
    TRAP_VERTICAL("trap-vertical", R.string.handbook_trap_vertical_title, R.string.handbook_vertical,
        R.string.handbook_trap_vertical_search, R.string.handbook_trap_vertical_summary,
        R.drawable.handbook_thumbnail_trap_vertical, R.drawable.handbook_trap_vertical_illustration,
        R.string.handbook_trap_vertical_illustration_description, R.string.handbook_trap_vertical_intro,
        R.string.handbook_trap_vertical_scenarios, R.string.handbook_trap_vertical_frequencies,
        R.string.handbook_trap_vertical_advantages, R.string.handbook_trap_vertical_drawbacks,
        R.string.handbook_trap_vertical_pages, R.string.handbook_trap_vertical_wikipedia, VK2AZN_WIKIPEDIA),
    DK9FN("dk9fn", R.string.handbook_dk9fn_title, R.string.handbook_vertical,
        R.string.handbook_dk9fn_search, R.string.handbook_dk9fn_summary,
        R.drawable.handbook_thumbnail_dk9fn, R.drawable.handbook_dk9fn_illustration,
        R.string.handbook_dk9fn_illustration_description, R.string.handbook_dk9fn_intro,
        R.string.handbook_dk9fn_scenarios, R.string.handbook_dk9fn_frequencies,
        R.string.handbook_dk9fn_advantages, R.string.handbook_dk9fn_drawbacks,
        R.string.handbook_dk9fn_pages, R.string.handbook_dk9fn_wikipedia, VK2AZN_WIKIPEDIA),
    W1JF("w1jf", R.string.handbook_w1jf_title, R.string.handbook_vertical,
        R.string.handbook_w1jf_search, R.string.handbook_w1jf_summary,
        R.drawable.handbook_thumbnail_w1jf, R.drawable.handbook_w1jf_illustration,
        R.string.handbook_w1jf_illustration_description, R.string.handbook_w1jf_intro,
        R.string.handbook_w1jf_scenarios, R.string.handbook_w1jf_frequencies,
        R.string.handbook_w1jf_advantages, R.string.handbook_w1jf_drawbacks,
        R.string.handbook_w1jf_pages, R.string.handbook_w1jf_wikipedia, VERTICAL_COLLINEAR_WIKIPEDIA),
    HALF_WAVE_DDRR("half-wave-ddrr", R.string.handbook_half_wave_ddrr_title, R.string.handbook_special,
        R.string.handbook_half_wave_ddrr_search, R.string.handbook_half_wave_ddrr_summary,
        R.drawable.handbook_thumbnail_half_wave_ddrr, R.drawable.handbook_half_wave_ddrr_illustration,
        R.string.handbook_half_wave_ddrr_illustration_description, R.string.handbook_half_wave_ddrr_intro,
        R.string.handbook_half_wave_ddrr_scenarios, R.string.handbook_half_wave_ddrr_frequencies,
        R.string.handbook_half_wave_ddrr_advantages, R.string.handbook_half_wave_ddrr_drawbacks,
        R.string.handbook_half_wave_ddrr_pages, R.string.handbook_half_wave_ddrr_wikipedia, HALF_WAVE_DDRR_WIKIPEDIA,
        artworkCaption = R.string.handbook_half_wave_ddrr_artwork_caption),
    VERTICAL_T2FD("vertical-t2fd", R.string.handbook_vertical_t2fd_title, R.string.handbook_wire,
        R.string.handbook_vertical_t2fd_search, R.string.handbook_vertical_t2fd_summary,
        R.drawable.handbook_thumbnail_vertical_t2fd, R.drawable.handbook_vertical_t2fd_illustration,
        R.string.handbook_vertical_t2fd_illustration_description, R.string.handbook_vertical_t2fd_intro,
        R.string.handbook_vertical_t2fd_scenarios, R.string.handbook_vertical_t2fd_frequencies,
        R.string.handbook_vertical_t2fd_advantages, R.string.handbook_vertical_t2fd_drawbacks,
        R.string.handbook_vertical_t2fd_pages, R.string.handbook_vertical_t2fd_wikipedia, T2FD_WIKIPEDIA,
        artworkCaption = R.string.handbook_vertical_t2fd_artwork_caption),
    W5WEU("w5weu", R.string.handbook_w5weu_title, R.string.handbook_broadband,
        R.string.handbook_w5weu_search, R.string.handbook_w5weu_summary,
        R.drawable.handbook_thumbnail_w5weu, R.drawable.handbook_w5weu_illustration,
        R.string.handbook_w5weu_illustration_description, R.string.handbook_w5weu_intro,
        R.string.handbook_w5weu_scenarios, R.string.handbook_w5weu_frequencies,
        R.string.handbook_w5weu_advantages, R.string.handbook_w5weu_drawbacks,
        R.string.handbook_w5weu_pages, R.string.handbook_w5weu_wikipedia, BICONICAL_WIKIPEDIA,
        artworkCaption = R.string.handbook_w5weu_artwork_caption),
    TLDL("tldl", R.string.handbook_tldl_title, R.string.handbook_loop,
        R.string.handbook_tldl_search, R.string.handbook_tldl_summary,
        R.drawable.handbook_thumbnail_tldl, R.drawable.handbook_tldl_illustration,
        R.string.handbook_tldl_illustration_description, R.string.handbook_tldl_intro,
        R.string.handbook_tldl_scenarios, R.string.handbook_tldl_frequencies,
        R.string.handbook_tldl_advantages, R.string.handbook_tldl_drawbacks,
        R.string.handbook_tldl_pages, R.string.handbook_tldl_wikipedia, SMALL_LOOP_WIKIPEDIA,
        artworkCaption = R.string.handbook_tldl_artwork_caption),
    HALF_DELTA("half-delta", R.string.handbook_half_delta_title, R.string.handbook_loop,
        R.string.handbook_half_delta_search, R.string.handbook_half_delta_summary,
        R.drawable.handbook_thumbnail_half_delta, R.drawable.handbook_half_delta_illustration,
        R.string.handbook_half_delta_illustration_description, R.string.handbook_half_delta_intro,
        R.string.handbook_half_delta_scenarios, R.string.handbook_half_delta_frequencies,
        R.string.handbook_half_delta_advantages, R.string.handbook_half_delta_drawbacks,
        R.string.handbook_half_delta_pages, R.string.handbook_half_delta_wikipedia, HALF_WAVE_DDRR_WIKIPEDIA,
        artworkCaption = R.string.handbook_half_delta_artwork_caption),
    PA0LU("pa0lu", R.string.handbook_pa0lu_title, R.string.handbook_directional,
        R.string.handbook_pa0lu_search, R.string.handbook_pa0lu_summary,
        R.drawable.handbook_thumbnail_pa0lu, R.drawable.handbook_pa0lu_illustration,
        R.string.handbook_pa0lu_illustration_description, R.string.handbook_pa0lu_intro,
        R.string.handbook_pa0lu_scenarios, R.string.handbook_pa0lu_frequencies,
        R.string.handbook_pa0lu_advantages, R.string.handbook_pa0lu_drawbacks,
        R.string.handbook_pa0lu_pages, R.string.handbook_pa0lu_wikipedia, PA0LU_WIKIPEDIA,
        artworkCaption = R.string.handbook_pa0lu_artwork_caption),
    QH_BEAM("qh-beam", R.string.handbook_qh_beam_title, R.string.handbook_directional,
        R.string.handbook_qh_beam_search, R.string.handbook_qh_beam_summary,
        R.drawable.handbook_thumbnail_qh_beam, R.drawable.handbook_qh_beam_illustration,
        R.string.handbook_qh_beam_illustration_description, R.string.handbook_qh_beam_intro,
        R.string.handbook_qh_beam_scenarios, R.string.handbook_qh_beam_frequencies,
        R.string.handbook_qh_beam_advantages, R.string.handbook_qh_beam_drawbacks,
        R.string.handbook_qh_beam_pages, R.string.handbook_qh_beam_wikipedia, PA0LU_WIKIPEDIA,
        artworkCaption = R.string.handbook_qh_beam_artwork_caption),
    DL6WD_DELTA("dl6wd-delta", R.string.handbook_dl6wd_delta_title, R.string.handbook_directional,
        R.string.handbook_dl6wd_delta_search, R.string.handbook_dl6wd_delta_summary,
        R.drawable.handbook_thumbnail_dl6wd_delta, R.drawable.handbook_dl6wd_delta_illustration,
        R.string.handbook_dl6wd_delta_illustration_description, R.string.handbook_dl6wd_delta_intro,
        R.string.handbook_dl6wd_delta_scenarios, R.string.handbook_dl6wd_delta_frequencies,
        R.string.handbook_dl6wd_delta_advantages, R.string.handbook_dl6wd_delta_drawbacks,
        R.string.handbook_dl6wd_delta_pages, R.string.handbook_dl6wd_delta_wikipedia, REVERSIBLE_BEAM_WIKIPEDIA,
        artworkCaption = R.string.handbook_dl6wd_delta_artwork_caption),
    DL4KCJ_HELIX("dl4kcj-helix", R.string.handbook_dl4kcj_helix_title, R.string.handbook_vertical,
        R.string.handbook_dl4kcj_helix_search, R.string.handbook_dl4kcj_helix_summary,
        R.drawable.handbook_thumbnail_dl4kcj_helix, R.drawable.handbook_dl4kcj_helix_illustration,
        R.string.handbook_dl4kcj_helix_illustration_description, R.string.handbook_dl4kcj_helix_intro,
        R.string.handbook_dl4kcj_helix_scenarios, R.string.handbook_dl4kcj_helix_frequencies,
        R.string.handbook_dl4kcj_helix_advantages, R.string.handbook_dl4kcj_helix_drawbacks,
        R.string.handbook_dl4kcj_helix_pages, R.string.handbook_dl4kcj_helix_wikipedia, DL4KCJ_HELIX_WIKIPEDIA,
        artworkCaption = R.string.handbook_dl4kcj_helix_artwork_caption),
    FERRIS_WHEEL("ferris-wheel", R.string.handbook_ferris_wheel_title, R.string.handbook_loop,
        R.string.handbook_ferris_wheel_search, R.string.handbook_ferris_wheel_summary,
        R.drawable.handbook_thumbnail_ferris_wheel, R.drawable.handbook_ferris_wheel_illustration,
        R.string.handbook_ferris_wheel_illustration_description, R.string.handbook_ferris_wheel_intro,
        R.string.handbook_ferris_wheel_scenarios, R.string.handbook_ferris_wheel_frequencies,
        R.string.handbook_ferris_wheel_advantages, R.string.handbook_ferris_wheel_drawbacks,
        R.string.handbook_ferris_wheel_pages, R.string.handbook_ferris_wheel_wikipedia, SMALL_LOOP_WIKIPEDIA,
        artworkCaption = R.string.handbook_ferris_wheel_artwork_caption),
    AMA2_DK5CZ("ama2-dk5cz", R.string.handbook_ama2_dk5cz_title, R.string.handbook_loop,
        R.string.handbook_ama2_dk5cz_search, R.string.handbook_ama2_dk5cz_summary,
        R.drawable.handbook_thumbnail_ama2_dk5cz, R.drawable.handbook_ama2_dk5cz_illustration,
        R.string.handbook_ama2_dk5cz_illustration_description, R.string.handbook_ama2_dk5cz_intro,
        R.string.handbook_ama2_dk5cz_scenarios, R.string.handbook_ama2_dk5cz_frequencies,
        R.string.handbook_ama2_dk5cz_advantages, R.string.handbook_ama2_dk5cz_drawbacks,
        R.string.handbook_ama2_dk5cz_pages, R.string.handbook_ama2_dk5cz_wikipedia, AMA2_DK5CZ_WIKIPEDIA,
        artworkCaption = R.string.handbook_ama2_dk5cz_artwork_caption),
    EMGL_DL2FA("emgl-dl2fa", R.string.handbook_emgl_dl2fa_title, R.string.handbook_loop,
        R.string.handbook_emgl_dl2fa_search, R.string.handbook_emgl_dl2fa_summary,
        R.drawable.handbook_thumbnail_emgl_dl2fa, R.drawable.handbook_emgl_dl2fa_illustration,
        R.string.handbook_emgl_dl2fa_illustration_description, R.string.handbook_emgl_dl2fa_intro,
        R.string.handbook_emgl_dl2fa_scenarios, R.string.handbook_emgl_dl2fa_frequencies,
        R.string.handbook_emgl_dl2fa_advantages, R.string.handbook_emgl_dl2fa_drawbacks,
        R.string.handbook_emgl_dl2fa_pages, R.string.handbook_emgl_dl2fa_wikipedia, EMGL_DL2FA_WIKIPEDIA,
        artworkCaption = R.string.handbook_emgl_dl2fa_artwork_caption),
    DK1MM_SIX_METER_LOOP("dk1mm-six-meter-loop", R.string.handbook_dk1mm_six_meter_loop_title, R.string.handbook_loop,
        R.string.handbook_dk1mm_six_meter_loop_search, R.string.handbook_dk1mm_six_meter_loop_summary,
        R.drawable.handbook_thumbnail_dk1mm_six_meter_loop, R.drawable.handbook_dk1mm_six_meter_loop_illustration,
        R.string.handbook_dk1mm_six_meter_loop_illustration_description, R.string.handbook_dk1mm_six_meter_loop_intro,
        R.string.handbook_dk1mm_six_meter_loop_scenarios, R.string.handbook_dk1mm_six_meter_loop_frequencies,
        R.string.handbook_dk1mm_six_meter_loop_advantages, R.string.handbook_dk1mm_six_meter_loop_drawbacks,
        R.string.handbook_dk1mm_six_meter_loop_pages, R.string.handbook_dk1mm_six_meter_loop_wikipedia, AMA2_DK5CZ_WIKIPEDIA,
        artworkCaption = R.string.handbook_dk1mm_six_meter_loop_artwork_caption),
    G0JXU_MOBILE_LOOP("g0jxu-mobile-loop", R.string.handbook_g0jxu_mobile_loop_title, R.string.handbook_loop,
        R.string.handbook_g0jxu_mobile_loop_search, R.string.handbook_g0jxu_mobile_loop_summary,
        R.drawable.handbook_thumbnail_g0jxu_mobile_loop, R.drawable.handbook_g0jxu_mobile_loop_illustration,
        R.string.handbook_g0jxu_mobile_loop_illustration_description, R.string.handbook_g0jxu_mobile_loop_intro,
        R.string.handbook_g0jxu_mobile_loop_scenarios, R.string.handbook_g0jxu_mobile_loop_frequencies,
        R.string.handbook_g0jxu_mobile_loop_advantages, R.string.handbook_g0jxu_mobile_loop_drawbacks,
        R.string.handbook_g0jxu_mobile_loop_pages, R.string.handbook_g0jxu_mobile_loop_wikipedia, AMA2_DK5CZ_WIKIPEDIA,
        artworkCaption = R.string.handbook_g0jxu_mobile_loop_artwork_caption),
    W5QJR_OCTAGONAL_LOOP("w5qjr-octagonal-loop", R.string.handbook_w5qjr_octagonal_loop_title, R.string.handbook_loop,
        R.string.handbook_w5qjr_octagonal_loop_search, R.string.handbook_w5qjr_octagonal_loop_summary,
        R.drawable.handbook_thumbnail_w5qjr_octagonal_loop, R.drawable.handbook_w5qjr_octagonal_loop_illustration,
        R.string.handbook_w5qjr_octagonal_loop_illustration_description, R.string.handbook_w5qjr_octagonal_loop_intro,
        R.string.handbook_w5qjr_octagonal_loop_scenarios, R.string.handbook_w5qjr_octagonal_loop_frequencies,
        R.string.handbook_w5qjr_octagonal_loop_advantages, R.string.handbook_w5qjr_octagonal_loop_drawbacks,
        R.string.handbook_w5qjr_octagonal_loop_pages, R.string.handbook_w5qjr_octagonal_loop_wikipedia, AMA2_DK5CZ_WIKIPEDIA,
        artworkCaption = R.string.handbook_w5qjr_octagonal_loop_artwork_caption),
    G2BZQ_TOP_BAND_FERRITER("g2bzq-top-band-ferriter", R.string.handbook_g2bzq_top_band_ferriter_title, R.string.handbook_special,
        R.string.handbook_g2bzq_top_band_ferriter_search, R.string.handbook_g2bzq_top_band_ferriter_summary,
        R.drawable.handbook_thumbnail_g2bzq_top_band_ferriter, R.drawable.handbook_g2bzq_top_band_ferriter_illustration,
        R.string.handbook_g2bzq_top_band_ferriter_illustration_description, R.string.handbook_g2bzq_top_band_ferriter_intro,
        R.string.handbook_g2bzq_top_band_ferriter_scenarios, R.string.handbook_g2bzq_top_band_ferriter_frequencies,
        R.string.handbook_g2bzq_top_band_ferriter_advantages, R.string.handbook_g2bzq_top_band_ferriter_drawbacks,
        R.string.handbook_g2bzq_top_band_ferriter_pages, R.string.handbook_g2bzq_top_band_ferriter_wikipedia, FERRITE_ROD_WIKIPEDIA,
        artworkCaption = R.string.handbook_g2bzq_top_band_ferriter_artwork_caption),
    DL7PE_SQUARE_LOOP("dl7pe-square-loop", R.string.handbook_dl7pe_square_loop_title, R.string.handbook_loop,
        R.string.handbook_dl7pe_square_loop_search, R.string.handbook_dl7pe_square_loop_summary,
        R.drawable.handbook_thumbnail_dl7pe_square_loop, R.drawable.handbook_dl7pe_square_loop_illustration,
        R.string.handbook_dl7pe_square_loop_illustration_description, R.string.handbook_dl7pe_square_loop_intro,
        R.string.handbook_dl7pe_square_loop_scenarios, R.string.handbook_dl7pe_square_loop_frequencies,
        R.string.handbook_dl7pe_square_loop_advantages, R.string.handbook_dl7pe_square_loop_drawbacks,
        R.string.handbook_dl7pe_square_loop_pages, R.string.handbook_dl7pe_square_loop_wikipedia, AMA2_DK5CZ_WIKIPEDIA,
        artworkCaption = R.string.handbook_dl7pe_square_loop_artwork_caption),
    DL6RAL_COPPER_LOOP("dl6ral-copper-loop", R.string.handbook_dl6ral_copper_loop_title, R.string.handbook_loop,
        R.string.handbook_dl6ral_copper_loop_search, R.string.handbook_dl6ral_copper_loop_summary,
        R.drawable.handbook_thumbnail_dl6ral_copper_loop, R.drawable.handbook_dl6ral_copper_loop_illustration,
        R.string.handbook_dl6ral_copper_loop_illustration_description, R.string.handbook_dl6ral_copper_loop_intro,
        R.string.handbook_dl6ral_copper_loop_scenarios, R.string.handbook_dl6ral_copper_loop_frequencies,
        R.string.handbook_dl6ral_copper_loop_advantages, R.string.handbook_dl6ral_copper_loop_drawbacks,
        R.string.handbook_dl6ral_copper_loop_pages, R.string.handbook_dl6ral_copper_loop_wikipedia, AMA2_DK5CZ_WIKIPEDIA,
        artworkCaption = R.string.handbook_dl6ral_copper_loop_artwork_caption),
    DF8UL_MOVING_PLATE_LOOP("df8ul-moving-plate-loop", R.string.handbook_df8ul_moving_plate_loop_title, R.string.handbook_loop,
        R.string.handbook_df8ul_moving_plate_loop_search, R.string.handbook_df8ul_moving_plate_loop_summary,
        R.drawable.handbook_thumbnail_df8ul_moving_plate_loop, R.drawable.handbook_df8ul_moving_plate_loop_illustration,
        R.string.handbook_df8ul_moving_plate_loop_illustration_description, R.string.handbook_df8ul_moving_plate_loop_intro,
        R.string.handbook_df8ul_moving_plate_loop_scenarios, R.string.handbook_df8ul_moving_plate_loop_frequencies,
        R.string.handbook_df8ul_moving_plate_loop_advantages, R.string.handbook_df8ul_moving_plate_loop_drawbacks,
        R.string.handbook_df8ul_moving_plate_loop_pages, R.string.handbook_df8ul_moving_plate_loop_wikipedia, AMA2_DK5CZ_WIKIPEDIA,
        artworkCaption = R.string.handbook_df8ul_moving_plate_loop_artwork_caption),
    YAGI_145_FOLDED("yagi-145-folded", R.string.handbook_yagi_145_folded_title, R.string.handbook_directional,
        R.string.handbook_yagi_145_folded_search, R.string.handbook_yagi_145_folded_summary,
        R.drawable.handbook_thumbnail_yagi_145_folded, R.drawable.handbook_yagi_145_folded_illustration,
        R.string.handbook_yagi_145_folded_illustration_description, R.string.handbook_yagi_145_folded_intro,
        R.string.handbook_yagi_145_folded_scenarios, R.string.handbook_yagi_145_folded_frequencies,
        R.string.handbook_yagi_145_folded_advantages, R.string.handbook_yagi_145_folded_drawbacks,
        R.string.handbook_yagi_145_folded_pages, R.string.handbook_yagi_145_folded_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_yagi_145_folded_artwork_caption),
    YAGI_145_NARROW("yagi-145-narrow", R.string.handbook_yagi_145_narrow_title, R.string.handbook_directional,
        R.string.handbook_yagi_145_narrow_search, R.string.handbook_yagi_145_narrow_summary,
        R.drawable.handbook_thumbnail_yagi_145_narrow, R.drawable.handbook_yagi_145_narrow_illustration,
        R.string.handbook_yagi_145_narrow_illustration_description, R.string.handbook_yagi_145_narrow_intro,
        R.string.handbook_yagi_145_narrow_scenarios, R.string.handbook_yagi_145_narrow_frequencies,
        R.string.handbook_yagi_145_narrow_advantages, R.string.handbook_yagi_145_narrow_drawbacks,
        R.string.handbook_yagi_145_narrow_pages, R.string.handbook_yagi_145_narrow_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_yagi_145_narrow_artwork_caption),
    YAGI_145_SIX("yagi-145-six", R.string.handbook_yagi_145_six_title, R.string.handbook_directional,
        R.string.handbook_yagi_145_six_search, R.string.handbook_yagi_145_six_summary,
        R.drawable.handbook_thumbnail_yagi_145_six, R.drawable.handbook_yagi_145_six_illustration,
        R.string.handbook_yagi_145_six_illustration_description, R.string.handbook_yagi_145_six_intro,
        R.string.handbook_yagi_145_six_scenarios, R.string.handbook_yagi_145_six_frequencies,
        R.string.handbook_yagi_145_six_advantages, R.string.handbook_yagi_145_six_drawbacks,
        R.string.handbook_yagi_145_six_pages, R.string.handbook_yagi_145_six_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_yagi_145_six_artwork_caption),
    YAGI_145_NINE("yagi-145-nine", R.string.handbook_yagi_145_nine_title, R.string.handbook_directional,
        R.string.handbook_yagi_145_nine_search, R.string.handbook_yagi_145_nine_summary,
        R.drawable.handbook_thumbnail_yagi_145_nine, R.drawable.handbook_yagi_145_nine_illustration,
        R.string.handbook_yagi_145_nine_illustration_description, R.string.handbook_yagi_145_nine_intro,
        R.string.handbook_yagi_145_nine_scenarios, R.string.handbook_yagi_145_nine_frequencies,
        R.string.handbook_yagi_145_nine_advantages, R.string.handbook_yagi_145_nine_drawbacks,
        R.string.handbook_yagi_145_nine_pages, R.string.handbook_yagi_145_nine_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_yagi_145_nine_artwork_caption),
    YAGI_70CM_FOUR("yagi-70cm-four", R.string.handbook_yagi_70cm_four_title, R.string.handbook_directional,
        R.string.handbook_yagi_70cm_four_search, R.string.handbook_yagi_70cm_four_summary,
        R.drawable.handbook_thumbnail_yagi_70cm_four, R.drawable.handbook_yagi_70cm_four_illustration,
        R.string.handbook_yagi_70cm_four_illustration_description, R.string.handbook_yagi_70cm_four_intro,
        R.string.handbook_yagi_70cm_four_scenarios, R.string.handbook_yagi_70cm_four_frequencies,
        R.string.handbook_yagi_70cm_four_advantages, R.string.handbook_yagi_70cm_four_drawbacks,
        R.string.handbook_yagi_70cm_four_pages, R.string.handbook_yagi_70cm_four_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_yagi_70cm_four_artwork_caption),
    YAGI_70CM_SIX("yagi-70cm-six", R.string.handbook_yagi_70cm_six_title, R.string.handbook_directional,
        R.string.handbook_yagi_70cm_six_search, R.string.handbook_yagi_70cm_six_summary,
        R.drawable.handbook_thumbnail_yagi_70cm_six, R.drawable.handbook_yagi_70cm_six_illustration,
        R.string.handbook_yagi_70cm_six_illustration_description, R.string.handbook_yagi_70cm_six_intro,
        R.string.handbook_yagi_70cm_six_scenarios, R.string.handbook_yagi_70cm_six_frequencies,
        R.string.handbook_yagi_70cm_six_advantages, R.string.handbook_yagi_70cm_six_drawbacks,
        R.string.handbook_yagi_70cm_six_pages, R.string.handbook_yagi_70cm_six_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_yagi_70cm_six_artwork_caption),
    YAGI_DL2RSX("yagi-dl2rsx", R.string.handbook_yagi_dl2rsx_title, R.string.handbook_directional,
        R.string.handbook_yagi_dl2rsx_search, R.string.handbook_yagi_dl2rsx_summary,
        R.drawable.handbook_thumbnail_yagi_dl2rsx, R.drawable.handbook_yagi_dl2rsx_illustration,
        R.string.handbook_yagi_dl2rsx_illustration_description, R.string.handbook_yagi_dl2rsx_intro,
        R.string.handbook_yagi_dl2rsx_scenarios, R.string.handbook_yagi_dl2rsx_frequencies,
        R.string.handbook_yagi_dl2rsx_advantages, R.string.handbook_yagi_dl2rsx_drawbacks,
        R.string.handbook_yagi_dl2rsx_pages, R.string.handbook_yagi_dl2rsx_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_yagi_dl2rsx_artwork_caption),
    YAGI_DL6WU_2M("yagi-dl6wu-2m", R.string.handbook_yagi_dl6wu_2m_title, R.string.handbook_directional,
        R.string.handbook_yagi_dl6wu_2m_search, R.string.handbook_yagi_dl6wu_2m_summary,
        R.drawable.handbook_thumbnail_yagi_dl6wu_2m, R.drawable.handbook_yagi_dl6wu_2m_illustration,
        R.string.handbook_yagi_dl6wu_2m_illustration_description, R.string.handbook_yagi_dl6wu_2m_intro,
        R.string.handbook_yagi_dl6wu_2m_scenarios, R.string.handbook_yagi_dl6wu_2m_frequencies,
        R.string.handbook_yagi_dl6wu_2m_advantages, R.string.handbook_yagi_dl6wu_2m_drawbacks,
        R.string.handbook_yagi_dl6wu_2m_pages, R.string.handbook_yagi_dl6wu_2m_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_yagi_dl6wu_2m_artwork_caption),
    YAGI_2M_PORTABLE_SEVEN("yagi-2m-portable-seven", R.string.handbook_yagi_2m_portable_seven_title, R.string.handbook_directional,
        R.string.handbook_yagi_2m_portable_seven_search, R.string.handbook_yagi_2m_portable_seven_summary,
        R.drawable.handbook_thumbnail_yagi_2m_portable_seven, R.drawable.handbook_yagi_2m_portable_seven_illustration,
        R.string.handbook_yagi_2m_portable_seven_illustration_description, R.string.handbook_yagi_2m_portable_seven_intro,
        R.string.handbook_yagi_2m_portable_seven_scenarios, R.string.handbook_yagi_2m_portable_seven_frequencies,
        R.string.handbook_yagi_2m_portable_seven_advantages, R.string.handbook_yagi_2m_portable_seven_drawbacks,
        R.string.handbook_yagi_2m_portable_seven_pages, R.string.handbook_yagi_2m_portable_seven_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_yagi_2m_portable_seven_artwork_caption),
    YAGI_OK1DE("yagi-ok1de", R.string.handbook_yagi_ok1de_title, R.string.handbook_directional,
        R.string.handbook_yagi_ok1de_search, R.string.handbook_yagi_ok1de_summary,
        R.drawable.handbook_thumbnail_yagi_ok1de, R.drawable.handbook_yagi_ok1de_illustration,
        R.string.handbook_yagi_ok1de_illustration_description, R.string.handbook_yagi_ok1de_intro,
        R.string.handbook_yagi_ok1de_scenarios, R.string.handbook_yagi_ok1de_frequencies,
        R.string.handbook_yagi_ok1de_advantages, R.string.handbook_yagi_ok1de_drawbacks,
        R.string.handbook_yagi_ok1de_pages, R.string.handbook_yagi_ok1de_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_yagi_ok1de_artwork_caption),
    YAGI_DL6WU_70CM("yagi-dl6wu-70cm", R.string.handbook_yagi_dl6wu_70cm_title, R.string.handbook_directional,
        R.string.handbook_yagi_dl6wu_70cm_search, R.string.handbook_yagi_dl6wu_70cm_summary,
        R.drawable.handbook_thumbnail_yagi_dl6wu_70cm, R.drawable.handbook_yagi_dl6wu_70cm_illustration,
        R.string.handbook_yagi_dl6wu_70cm_illustration_description, R.string.handbook_yagi_dl6wu_70cm_intro,
        R.string.handbook_yagi_dl6wu_70cm_scenarios, R.string.handbook_yagi_dl6wu_70cm_frequencies,
        R.string.handbook_yagi_dl6wu_70cm_advantages, R.string.handbook_yagi_dl6wu_70cm_drawbacks,
        R.string.handbook_yagi_dl6wu_70cm_pages, R.string.handbook_yagi_dl6wu_70cm_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_yagi_dl6wu_70cm_artwork_caption),
    YAGI_70CM_WIDE("yagi-70cm-wide", R.string.handbook_yagi_70cm_wide_title, R.string.handbook_directional,
        R.string.handbook_yagi_70cm_wide_search, R.string.handbook_yagi_70cm_wide_summary,
        R.drawable.handbook_thumbnail_yagi_70cm_wide, R.drawable.handbook_yagi_70cm_wide_illustration,
        R.string.handbook_yagi_70cm_wide_illustration_description, R.string.handbook_yagi_70cm_wide_intro,
        R.string.handbook_yagi_70cm_wide_scenarios, R.string.handbook_yagi_70cm_wide_frequencies,
        R.string.handbook_yagi_70cm_wide_advantages, R.string.handbook_yagi_70cm_wide_drawbacks,
        R.string.handbook_yagi_70cm_wide_pages, R.string.handbook_yagi_70cm_wide_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_yagi_70cm_wide_artwork_caption),
    FOUR_BAY_VHF_ARRAY("four-bay-vhf-array", R.string.handbook_four_bay_vhf_array_title, R.string.handbook_directional,
        R.string.handbook_four_bay_vhf_array_search, R.string.handbook_four_bay_vhf_array_summary,
        R.drawable.handbook_thumbnail_four_bay_vhf_array, R.drawable.handbook_four_bay_vhf_array_illustration,
        R.string.handbook_four_bay_vhf_array_illustration_description, R.string.handbook_four_bay_vhf_array_intro,
        R.string.handbook_four_bay_vhf_array_scenarios, R.string.handbook_four_bay_vhf_array_frequencies,
        R.string.handbook_four_bay_vhf_array_advantages, R.string.handbook_four_bay_vhf_array_drawbacks,
        R.string.handbook_four_bay_vhf_array_pages, R.string.handbook_four_bay_vhf_array_wikipedia, FOUR_BAY_VHF_ARRAY_WIKIPEDIA,
        artworkCaption = R.string.handbook_four_bay_vhf_array_artwork_caption),
    FOUR_BAY_REFLECTOR_ARRAY("four-bay-reflector-array", R.string.handbook_four_bay_reflector_array_title, R.string.handbook_directional,
        R.string.handbook_four_bay_reflector_array_search, R.string.handbook_four_bay_reflector_array_summary,
        R.drawable.handbook_thumbnail_four_bay_reflector_array, R.drawable.handbook_four_bay_reflector_array_illustration,
        R.string.handbook_four_bay_reflector_array_illustration_description, R.string.handbook_four_bay_reflector_array_intro,
        R.string.handbook_four_bay_reflector_array_scenarios, R.string.handbook_four_bay_reflector_array_frequencies,
        R.string.handbook_four_bay_reflector_array_advantages, R.string.handbook_four_bay_reflector_array_drawbacks,
        R.string.handbook_four_bay_reflector_array_pages, R.string.handbook_four_bay_reflector_array_wikipedia, FOUR_BAY_VHF_ARRAY_WIKIPEDIA,
        artworkCaption = R.string.handbook_four_bay_reflector_array_artwork_caption),
    THREE_BAY_VHF_ARRAY("three-bay-vhf-array", R.string.handbook_three_bay_vhf_array_title, R.string.handbook_directional,
        R.string.handbook_three_bay_vhf_array_search, R.string.handbook_three_bay_vhf_array_summary,
        R.drawable.handbook_thumbnail_three_bay_vhf_array, R.drawable.handbook_three_bay_vhf_array_illustration,
        R.string.handbook_three_bay_vhf_array_illustration_description, R.string.handbook_three_bay_vhf_array_intro,
        R.string.handbook_three_bay_vhf_array_scenarios, R.string.handbook_three_bay_vhf_array_frequencies,
        R.string.handbook_three_bay_vhf_array_advantages, R.string.handbook_three_bay_vhf_array_drawbacks,
        R.string.handbook_three_bay_vhf_array_pages, R.string.handbook_three_bay_vhf_array_wikipedia, FOUR_BAY_VHF_ARRAY_WIKIPEDIA,
        artworkCaption = R.string.handbook_three_bay_vhf_array_artwork_caption),
    FIVE_BAY_VHF_ARRAY("five-bay-vhf-array", R.string.handbook_five_bay_vhf_array_title, R.string.handbook_directional,
        R.string.handbook_five_bay_vhf_array_search, R.string.handbook_five_bay_vhf_array_summary,
        R.drawable.handbook_thumbnail_five_bay_vhf_array, R.drawable.handbook_five_bay_vhf_array_illustration,
        R.string.handbook_five_bay_vhf_array_illustration_description, R.string.handbook_five_bay_vhf_array_intro,
        R.string.handbook_five_bay_vhf_array_scenarios, R.string.handbook_five_bay_vhf_array_frequencies,
        R.string.handbook_five_bay_vhf_array_advantages, R.string.handbook_five_bay_vhf_array_drawbacks,
        R.string.handbook_five_bay_vhf_array_pages, R.string.handbook_five_bay_vhf_array_wikipedia, FOUR_BAY_VHF_ARRAY_WIKIPEDIA,
        artworkCaption = R.string.handbook_five_bay_vhf_array_artwork_caption),
    SECTIONED_VHF_ARRAY("sectioned-vhf-array", R.string.handbook_sectioned_vhf_array_title, R.string.handbook_directional,
        R.string.handbook_sectioned_vhf_array_search, R.string.handbook_sectioned_vhf_array_summary,
        R.drawable.handbook_thumbnail_sectioned_vhf_array, R.drawable.handbook_sectioned_vhf_array_illustration,
        R.string.handbook_sectioned_vhf_array_illustration_description, R.string.handbook_sectioned_vhf_array_intro,
        R.string.handbook_sectioned_vhf_array_scenarios, R.string.handbook_sectioned_vhf_array_frequencies,
        R.string.handbook_sectioned_vhf_array_advantages, R.string.handbook_sectioned_vhf_array_drawbacks,
        R.string.handbook_sectioned_vhf_array_pages, R.string.handbook_sectioned_vhf_array_wikipedia, FOUR_BAY_VHF_ARRAY_WIKIPEDIA,
        artworkCaption = R.string.handbook_sectioned_vhf_array_artwork_caption),
    TWELVE_ELEMENT_VHF_ARRAY("twelve-element-vhf-array", R.string.handbook_twelve_element_vhf_array_title, R.string.handbook_directional,
        R.string.handbook_twelve_element_vhf_array_search, R.string.handbook_twelve_element_vhf_array_summary,
        R.drawable.handbook_thumbnail_twelve_element_vhf_array, R.drawable.handbook_twelve_element_vhf_array_illustration,
        R.string.handbook_twelve_element_vhf_array_illustration_description, R.string.handbook_twelve_element_vhf_array_intro,
        R.string.handbook_twelve_element_vhf_array_scenarios, R.string.handbook_twelve_element_vhf_array_frequencies,
        R.string.handbook_twelve_element_vhf_array_advantages, R.string.handbook_twelve_element_vhf_array_drawbacks,
        R.string.handbook_twelve_element_vhf_array_pages, R.string.handbook_twelve_element_vhf_array_wikipedia, FOUR_BAY_VHF_ARRAY_WIKIPEDIA,
        artworkCaption = R.string.handbook_twelve_element_vhf_array_artwork_caption),
    SIXTEEN_ELEMENT_VHF_ARRAY("sixteen-element-vhf-array", R.string.handbook_sixteen_element_vhf_array_title, R.string.handbook_directional,
        R.string.handbook_sixteen_element_vhf_array_search, R.string.handbook_sixteen_element_vhf_array_summary,
        R.drawable.handbook_thumbnail_sixteen_element_vhf_array, R.drawable.handbook_sixteen_element_vhf_array_illustration,
        R.string.handbook_sixteen_element_vhf_array_illustration_description, R.string.handbook_sixteen_element_vhf_array_intro,
        R.string.handbook_sixteen_element_vhf_array_scenarios, R.string.handbook_sixteen_element_vhf_array_frequencies,
        R.string.handbook_sixteen_element_vhf_array_advantages, R.string.handbook_sixteen_element_vhf_array_drawbacks,
        R.string.handbook_sixteen_element_vhf_array_pages, R.string.handbook_sixteen_element_vhf_array_wikipedia, STACKED_REFLECTOR_WIKIPEDIA,
        artworkCaption = R.string.handbook_sixteen_element_vhf_array_artwork_caption),
    TWELVE_ELEMENT_UHF_ARRAY("twelve-element-uhf-array", R.string.handbook_twelve_element_uhf_array_title, R.string.handbook_directional,
        R.string.handbook_twelve_element_uhf_array_search, R.string.handbook_twelve_element_uhf_array_summary,
        R.drawable.handbook_thumbnail_twelve_element_uhf_array, R.drawable.handbook_twelve_element_uhf_array_illustration,
        R.string.handbook_twelve_element_uhf_array_illustration_description, R.string.handbook_twelve_element_uhf_array_intro,
        R.string.handbook_twelve_element_uhf_array_scenarios, R.string.handbook_twelve_element_uhf_array_frequencies,
        R.string.handbook_twelve_element_uhf_array_advantages, R.string.handbook_twelve_element_uhf_array_drawbacks,
        R.string.handbook_twelve_element_uhf_array_pages, R.string.handbook_twelve_element_uhf_array_wikipedia, STACKED_REFLECTOR_WIKIPEDIA,
        artworkCaption = R.string.handbook_twelve_element_uhf_array_artwork_caption),
    HB9CV_FOUR_BAY("hb9cv-four-bay", R.string.handbook_hb9cv_four_bay_title, R.string.handbook_directional,
        R.string.handbook_hb9cv_four_bay_search, R.string.handbook_hb9cv_four_bay_summary,
        R.drawable.handbook_thumbnail_hb9cv_four_bay, R.drawable.handbook_hb9cv_four_bay_illustration,
        R.string.handbook_hb9cv_four_bay_illustration_description, R.string.handbook_hb9cv_four_bay_intro,
        R.string.handbook_hb9cv_four_bay_scenarios, R.string.handbook_hb9cv_four_bay_frequencies,
        R.string.handbook_hb9cv_four_bay_advantages, R.string.handbook_hb9cv_four_bay_drawbacks,
        R.string.handbook_hb9cv_four_bay_pages, R.string.handbook_hb9cv_four_bay_wikipedia, HB9CV_WIKIPEDIA),
    HB9CV_FOUR_BAY_VERTICAL("hb9cv-four-bay-vertical", R.string.handbook_hb9cv_four_bay_vertical_title, R.string.handbook_directional,
        R.string.handbook_hb9cv_four_bay_vertical_search, R.string.handbook_hb9cv_four_bay_vertical_summary,
        R.drawable.handbook_thumbnail_hb9cv_four_bay_vertical, R.drawable.handbook_hb9cv_four_bay_vertical_illustration,
        R.string.handbook_hb9cv_four_bay_vertical_illustration_description, R.string.handbook_hb9cv_four_bay_vertical_intro,
        R.string.handbook_hb9cv_four_bay_vertical_scenarios, R.string.handbook_hb9cv_four_bay_vertical_frequencies,
        R.string.handbook_hb9cv_four_bay_vertical_advantages, R.string.handbook_hb9cv_four_bay_vertical_drawbacks,
        R.string.handbook_hb9cv_four_bay_vertical_pages, R.string.handbook_hb9cv_four_bay_vertical_wikipedia, HB9CV_WIKIPEDIA),
    DL2RSX_TWO_BAY("dl2rsx-two-bay", R.string.handbook_dl2rsx_two_bay_title, R.string.handbook_directional,
        R.string.handbook_dl2rsx_two_bay_search, R.string.handbook_dl2rsx_two_bay_summary,
        R.drawable.handbook_thumbnail_dl2rsx_two_bay, R.drawable.handbook_dl2rsx_two_bay_illustration,
        R.string.handbook_dl2rsx_two_bay_illustration_description, R.string.handbook_dl2rsx_two_bay_intro,
        R.string.handbook_dl2rsx_two_bay_scenarios, R.string.handbook_dl2rsx_two_bay_frequencies,
        R.string.handbook_dl2rsx_two_bay_advantages, R.string.handbook_dl2rsx_two_bay_drawbacks,
        R.string.handbook_dl2rsx_two_bay_pages, R.string.handbook_dl2rsx_two_bay_wikipedia, YAGI_WIKIPEDIA),
    DL2RSX_SIDE_BY_SIDE("dl2rsx-side-by-side", R.string.handbook_dl2rsx_side_by_side_title, R.string.handbook_directional,
        R.string.handbook_dl2rsx_side_by_side_search, R.string.handbook_dl2rsx_side_by_side_summary,
        R.drawable.handbook_thumbnail_dl2rsx_side_by_side, R.drawable.handbook_dl2rsx_side_by_side_illustration,
        R.string.handbook_dl2rsx_side_by_side_illustration_description, R.string.handbook_dl2rsx_side_by_side_intro,
        R.string.handbook_dl2rsx_side_by_side_scenarios, R.string.handbook_dl2rsx_side_by_side_frequencies,
        R.string.handbook_dl2rsx_side_by_side_advantages, R.string.handbook_dl2rsx_side_by_side_drawbacks,
        R.string.handbook_dl2rsx_side_by_side_pages, R.string.handbook_dl2rsx_side_by_side_wikipedia, YAGI_WIKIPEDIA),
    DL2RSX_FOUR_BAY("dl2rsx-four-bay", R.string.handbook_dl2rsx_four_bay_title, R.string.handbook_directional,
        R.string.handbook_dl2rsx_four_bay_search, R.string.handbook_dl2rsx_four_bay_summary,
        R.drawable.handbook_thumbnail_dl2rsx_four_bay, R.drawable.handbook_dl2rsx_four_bay_illustration,
        R.string.handbook_dl2rsx_four_bay_illustration_description, R.string.handbook_dl2rsx_four_bay_intro,
        R.string.handbook_dl2rsx_four_bay_scenarios, R.string.handbook_dl2rsx_four_bay_frequencies,
        R.string.handbook_dl2rsx_four_bay_advantages, R.string.handbook_dl2rsx_four_bay_drawbacks,
        R.string.handbook_dl2rsx_four_bay_pages, R.string.handbook_dl2rsx_four_bay_wikipedia, YAGI_WIKIPEDIA),
    DL2RSX_MATRIX("dl2rsx-matrix", R.string.handbook_dl2rsx_matrix_title, R.string.handbook_directional,
        R.string.handbook_dl2rsx_matrix_search, R.string.handbook_dl2rsx_matrix_summary,
        R.drawable.handbook_thumbnail_dl2rsx_matrix, R.drawable.handbook_dl2rsx_matrix_illustration,
        R.string.handbook_dl2rsx_matrix_illustration_description, R.string.handbook_dl2rsx_matrix_intro,
        R.string.handbook_dl2rsx_matrix_scenarios, R.string.handbook_dl2rsx_matrix_frequencies,
        R.string.handbook_dl2rsx_matrix_advantages, R.string.handbook_dl2rsx_matrix_drawbacks,
        R.string.handbook_dl2rsx_matrix_pages, R.string.handbook_dl2rsx_matrix_wikipedia, YAGI_WIKIPEDIA),
    DL2RSX_SIX("dl2rsx-six", R.string.handbook_dl2rsx_six_title, R.string.handbook_directional,
        R.string.handbook_dl2rsx_six_search, R.string.handbook_dl2rsx_six_summary,
        R.drawable.handbook_thumbnail_dl2rsx_six, R.drawable.handbook_dl2rsx_six_illustration,
        R.string.handbook_dl2rsx_six_illustration_description, R.string.handbook_dl2rsx_six_intro,
        R.string.handbook_dl2rsx_six_scenarios, R.string.handbook_dl2rsx_six_frequencies,
        R.string.handbook_dl2rsx_six_advantages, R.string.handbook_dl2rsx_six_drawbacks,
        R.string.handbook_dl2rsx_six_pages, R.string.handbook_dl2rsx_six_wikipedia, YAGI_WIKIPEDIA),
    OH2EW_6X6("oh2ew-6x6", R.string.handbook_oh2ew_6x6_title, R.string.handbook_directional,
        R.string.handbook_oh2ew_6x6_search, R.string.handbook_oh2ew_6x6_summary,
        R.drawable.handbook_thumbnail_oh2ew_6x6, R.drawable.handbook_oh2ew_6x6_illustration,
        R.string.handbook_oh2ew_6x6_illustration_description, R.string.handbook_oh2ew_6x6_intro,
        R.string.handbook_oh2ew_6x6_scenarios, R.string.handbook_oh2ew_6x6_frequencies,
        R.string.handbook_oh2ew_6x6_advantages, R.string.handbook_oh2ew_6x6_drawbacks,
        R.string.handbook_oh2ew_6x6_pages, R.string.handbook_oh2ew_6x6_wikipedia, YAGI_WIKIPEDIA),
    SHORT_YAGI_4X4("short-yagi-4x4", R.string.handbook_short_yagi_4x4_title, R.string.handbook_directional,
        R.string.handbook_short_yagi_4x4_search, R.string.handbook_short_yagi_4x4_summary,
        R.drawable.handbook_thumbnail_short_yagi_4x4, R.drawable.handbook_short_yagi_4x4_illustration,
        R.string.handbook_short_yagi_4x4_illustration_description, R.string.handbook_short_yagi_4x4_intro,
        R.string.handbook_short_yagi_4x4_scenarios, R.string.handbook_short_yagi_4x4_frequencies,
        R.string.handbook_short_yagi_4x4_advantages, R.string.handbook_short_yagi_4x4_drawbacks,
        R.string.handbook_short_yagi_4x4_pages, R.string.handbook_short_yagi_4x4_wikipedia, YAGI_WIKIPEDIA),
    DL7KM_2M("dl7km-2m", R.string.handbook_dl7km_2m_title, R.string.handbook_directional,
        R.string.handbook_dl7km_2m_search, R.string.handbook_dl7km_2m_summary,
        R.drawable.handbook_thumbnail_dl7km_2m, R.drawable.handbook_dl7km_2m_illustration,
        R.string.handbook_dl7km_2m_illustration_description, R.string.handbook_dl7km_2m_intro,
        R.string.handbook_dl7km_2m_scenarios, R.string.handbook_dl7km_2m_frequencies,
        R.string.handbook_dl7km_2m_advantages, R.string.handbook_dl7km_2m_drawbacks,
        R.string.handbook_dl7km_2m_pages, R.string.handbook_dl7km_2m_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    DL7KM_70CM("dl7km-70cm", R.string.handbook_dl7km_70cm_title, R.string.handbook_directional,
        R.string.handbook_dl7km_70cm_search, R.string.handbook_dl7km_70cm_summary,
        R.drawable.handbook_thumbnail_dl7km_70cm, R.drawable.handbook_dl7km_70cm_illustration,
        R.string.handbook_dl7km_70cm_illustration_description, R.string.handbook_dl7km_70cm_intro,
        R.string.handbook_dl7km_70cm_scenarios, R.string.handbook_dl7km_70cm_frequencies,
        R.string.handbook_dl7km_70cm_advantages, R.string.handbook_dl7km_70cm_drawbacks,
        R.string.handbook_dl7km_70cm_pages, R.string.handbook_dl7km_70cm_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    COAXIAL_J_POLE("coaxial-j-pole", R.string.handbook_coaxial_j_pole_title, R.string.handbook_vertical,
        R.string.handbook_coaxial_j_pole_search, R.string.handbook_coaxial_j_pole_summary,
        R.drawable.handbook_thumbnail_coaxial_j_pole, R.drawable.handbook_coaxial_j_pole_illustration,
        R.string.handbook_coaxial_j_pole_illustration_description, R.string.handbook_coaxial_j_pole_intro,
        R.string.handbook_coaxial_j_pole_scenarios, R.string.handbook_coaxial_j_pole_frequencies,
        R.string.handbook_coaxial_j_pole_advantages, R.string.handbook_coaxial_j_pole_drawbacks,
        R.string.handbook_coaxial_j_pole_pages, R.string.handbook_coaxial_j_pole_wikipedia, COAXIAL_J_POLE_WIKIPEDIA),
    WB0QH_COLLINEAR("wb0qh-collinear", R.string.handbook_wb0qh_collinear_title, R.string.handbook_vertical,
        R.string.handbook_wb0qh_collinear_search, R.string.handbook_wb0qh_collinear_summary,
        R.drawable.handbook_thumbnail_wb0qh_collinear, R.drawable.handbook_wb0qh_collinear_illustration,
        R.string.handbook_wb0qh_collinear_illustration_description, R.string.handbook_wb0qh_collinear_intro,
        R.string.handbook_wb0qh_collinear_scenarios, R.string.handbook_wb0qh_collinear_frequencies,
        R.string.handbook_wb0qh_collinear_advantages, R.string.handbook_wb0qh_collinear_drawbacks,
        R.string.handbook_wb0qh_collinear_pages, R.string.handbook_wb0qh_collinear_wikipedia, VERTICAL_COLLINEAR_WIKIPEDIA),
    RINGO_RANGER("ringo-ranger", R.string.handbook_ringo_ranger_title, R.string.handbook_vertical,
        R.string.handbook_ringo_ranger_search, R.string.handbook_ringo_ranger_summary,
        R.drawable.handbook_thumbnail_ringo_ranger, R.drawable.handbook_ringo_ranger_illustration,
        R.string.handbook_ringo_ranger_illustration_description, R.string.handbook_ringo_ranger_intro,
        R.string.handbook_ringo_ranger_scenarios, R.string.handbook_ringo_ranger_frequencies,
        R.string.handbook_ringo_ranger_advantages, R.string.handbook_ringo_ranger_drawbacks,
        R.string.handbook_ringo_ranger_pages, R.string.handbook_ringo_ranger_wikipedia, VERTICAL_COLLINEAR_WIKIPEDIA),
    ISOPOLE("isopole", R.string.handbook_isopole_title, R.string.handbook_vertical,
        R.string.handbook_isopole_search, R.string.handbook_isopole_summary,
        R.drawable.handbook_thumbnail_isopole, R.drawable.handbook_isopole_illustration,
        R.string.handbook_isopole_illustration_description, R.string.handbook_isopole_intro,
        R.string.handbook_isopole_scenarios, R.string.handbook_isopole_frequencies,
        R.string.handbook_isopole_advantages, R.string.handbook_isopole_drawbacks,
        R.string.handbook_isopole_pages, R.string.handbook_isopole_wikipedia, VERTICAL_COLLINEAR_WIKIPEDIA),
    HALO_145("halo-145", R.string.handbook_halo_145_title, R.string.handbook_loop,
        R.string.handbook_halo_145_search, R.string.handbook_halo_145_summary,
        R.drawable.handbook_thumbnail_halo_145, R.drawable.handbook_halo_145_illustration,
        R.string.handbook_halo_145_illustration_description, R.string.handbook_halo_145_intro,
        R.string.handbook_halo_145_scenarios, R.string.handbook_halo_145_frequencies,
        R.string.handbook_halo_145_advantages, R.string.handbook_halo_145_drawbacks,
        R.string.handbook_halo_145_pages, R.string.handbook_halo_145_wikipedia, HALO_WIKIPEDIA),
    ANGULAR_FOLDED_DIPOLE("angular-folded-dipole", R.string.handbook_angular_folded_dipole_title, R.string.handbook_wire,
        R.string.handbook_angular_folded_dipole_search, R.string.handbook_angular_folded_dipole_summary,
        R.drawable.handbook_thumbnail_angular_folded_dipole, R.drawable.handbook_angular_folded_dipole_illustration,
        R.string.handbook_angular_folded_dipole_illustration_description, R.string.handbook_angular_folded_dipole_intro,
        R.string.handbook_angular_folded_dipole_scenarios, R.string.handbook_angular_folded_dipole_frequencies,
        R.string.handbook_angular_folded_dipole_advantages, R.string.handbook_angular_folded_dipole_drawbacks,
        R.string.handbook_angular_folded_dipole_pages, R.string.handbook_angular_folded_dipole_wikipedia, FOLDED_WIKIPEDIA),
    G3JVQ_TWISTER("g3jvq-twister", R.string.handbook_g3jvq_twister_title, R.string.handbook_directional,
        R.string.handbook_g3jvq_twister_search, R.string.handbook_g3jvq_twister_summary,
        R.drawable.handbook_thumbnail_g3jvq_twister, R.drawable.handbook_g3jvq_twister_illustration,
        R.string.handbook_g3jvq_twister_illustration_description, R.string.handbook_g3jvq_twister_intro,
        R.string.handbook_g3jvq_twister_scenarios, R.string.handbook_g3jvq_twister_frequencies,
        R.string.handbook_g3jvq_twister_advantages, R.string.handbook_g3jvq_twister_drawbacks,
        R.string.handbook_g3jvq_twister_pages, R.string.handbook_g3jvq_twister_wikipedia, YAGI_WIKIPEDIA),
    SEVEN_ELEMENT_CROSS_YAGI("seven-element-cross-yagi", R.string.handbook_seven_element_cross_yagi_title, R.string.handbook_directional,
        R.string.handbook_seven_element_cross_yagi_search, R.string.handbook_seven_element_cross_yagi_summary,
        R.drawable.handbook_thumbnail_seven_element_cross_yagi, R.drawable.handbook_seven_element_cross_yagi_illustration,
        R.string.handbook_seven_element_cross_yagi_illustration_description, R.string.handbook_seven_element_cross_yagi_intro,
        R.string.handbook_seven_element_cross_yagi_scenarios, R.string.handbook_seven_element_cross_yagi_frequencies,
        R.string.handbook_seven_element_cross_yagi_advantages, R.string.handbook_seven_element_cross_yagi_drawbacks,
        R.string.handbook_seven_element_cross_yagi_pages, R.string.handbook_seven_element_cross_yagi_wikipedia, YAGI_WIKIPEDIA),
    STAGGERED_CROSS_YAGI("staggered-cross-yagi", R.string.handbook_staggered_cross_yagi_title, R.string.handbook_directional,
        R.string.handbook_staggered_cross_yagi_search, R.string.handbook_staggered_cross_yagi_summary,
        R.drawable.handbook_thumbnail_staggered_cross_yagi, R.drawable.handbook_staggered_cross_yagi_illustration,
        R.string.handbook_staggered_cross_yagi_illustration_description, R.string.handbook_staggered_cross_yagi_intro,
        R.string.handbook_staggered_cross_yagi_scenarios, R.string.handbook_staggered_cross_yagi_frequencies,
        R.string.handbook_staggered_cross_yagi_advantages, R.string.handbook_staggered_cross_yagi_drawbacks,
        R.string.handbook_staggered_cross_yagi_pages, R.string.handbook_staggered_cross_yagi_wikipedia, YAGI_WIKIPEDIA),
    TRANSVERSE_CROSS_YAGI("transverse-cross-yagi", R.string.handbook_transverse_cross_yagi_title, R.string.handbook_directional,
        R.string.handbook_transverse_cross_yagi_search, R.string.handbook_transverse_cross_yagi_summary,
        R.drawable.handbook_thumbnail_transverse_cross_yagi, R.drawable.handbook_transverse_cross_yagi_illustration,
        R.string.handbook_transverse_cross_yagi_illustration_description, R.string.handbook_transverse_cross_yagi_intro,
        R.string.handbook_transverse_cross_yagi_scenarios, R.string.handbook_transverse_cross_yagi_frequencies,
        R.string.handbook_transverse_cross_yagi_advantages, R.string.handbook_transverse_cross_yagi_drawbacks,
        R.string.handbook_transverse_cross_yagi_pages, R.string.handbook_transverse_cross_yagi_wikipedia, YAGI_WIKIPEDIA),
    V_MEANDER_LPA("v-meander-lpa", R.string.handbook_v_meander_lpa_title, R.string.handbook_broadband,
        R.string.handbook_v_meander_lpa_search, R.string.handbook_v_meander_lpa_summary,
        R.drawable.handbook_thumbnail_v_meander_lpa, R.drawable.handbook_v_meander_lpa_illustration,
        R.string.handbook_v_meander_lpa_illustration_description, R.string.handbook_v_meander_lpa_intro,
        R.string.handbook_v_meander_lpa_scenarios, R.string.handbook_v_meander_lpa_frequencies,
        R.string.handbook_v_meander_lpa_advantages, R.string.handbook_v_meander_lpa_drawbacks,
        R.string.handbook_v_meander_lpa_pages, R.string.handbook_v_meander_lpa_wikipedia, LPDA_WIKIPEDIA),
    TRIANGULAR_V_LPA("triangular-v-lpa", R.string.handbook_triangular_v_lpa_title, R.string.handbook_broadband,
        R.string.handbook_triangular_v_lpa_search, R.string.handbook_triangular_v_lpa_summary,
        R.drawable.handbook_thumbnail_triangular_v_lpa, R.drawable.handbook_triangular_v_lpa_illustration,
        R.string.handbook_triangular_v_lpa_illustration_description, R.string.handbook_triangular_v_lpa_intro,
        R.string.handbook_triangular_v_lpa_scenarios, R.string.handbook_triangular_v_lpa_frequencies,
        R.string.handbook_triangular_v_lpa_advantages, R.string.handbook_triangular_v_lpa_drawbacks,
        R.string.handbook_triangular_v_lpa_pages, R.string.handbook_triangular_v_lpa_wikipedia, LPDA_WIKIPEDIA),
    SHORT_NORMAL_HELIX("short-normal-helix", R.string.handbook_short_normal_helix_title, R.string.handbook_vertical,
        R.string.handbook_short_normal_helix_search, R.string.handbook_short_normal_helix_summary,
        R.drawable.handbook_thumbnail_short_normal_helix, R.drawable.handbook_short_normal_helix_illustration,
        R.string.handbook_short_normal_helix_illustration_description, R.string.handbook_short_normal_helix_intro,
        R.string.handbook_short_normal_helix_scenarios, R.string.handbook_short_normal_helix_frequencies,
        R.string.handbook_short_normal_helix_advantages, R.string.handbook_short_normal_helix_drawbacks,
        R.string.handbook_short_normal_helix_pages, R.string.handbook_short_normal_helix_wikipedia, SHORT_NORMAL_HELIX_WIKIPEDIA),
    DOUBLE_NORMAL_HELIX("double-normal-helix", R.string.handbook_double_normal_helix_title, R.string.handbook_vertical,
        R.string.handbook_double_normal_helix_search, R.string.handbook_double_normal_helix_summary,
        R.drawable.handbook_thumbnail_double_normal_helix, R.drawable.handbook_double_normal_helix_illustration,
        R.string.handbook_double_normal_helix_illustration_description, R.string.handbook_double_normal_helix_intro,
        R.string.handbook_double_normal_helix_scenarios, R.string.handbook_double_normal_helix_frequencies,
        R.string.handbook_double_normal_helix_advantages, R.string.handbook_double_normal_helix_drawbacks,
        R.string.handbook_double_normal_helix_pages, R.string.handbook_double_normal_helix_wikipedia, AXIAL_HELIX_WIKIPEDIA),
    HELIKON("helikon", R.string.handbook_helikon_title, R.string.handbook_broadband,
        R.string.handbook_helikon_search, R.string.handbook_helikon_summary,
        R.drawable.handbook_thumbnail_helikon, R.drawable.handbook_helikon_illustration,
        R.string.handbook_helikon_illustration_description, R.string.handbook_helikon_intro,
        R.string.handbook_helikon_scenarios, R.string.handbook_helikon_frequencies,
        R.string.handbook_helikon_advantages, R.string.handbook_helikon_drawbacks,
        R.string.handbook_helikon_pages, R.string.handbook_helikon_wikipedia, DISCONE_WIKIPEDIA),
    STACKED_V_UHF("stacked-v-uhf", R.string.handbook_stacked_v_uhf_title, R.string.handbook_directional,
        R.string.handbook_stacked_v_uhf_search, R.string.handbook_stacked_v_uhf_summary,
        R.drawable.handbook_thumbnail_stacked_v_uhf, R.drawable.handbook_stacked_v_uhf_illustration,
        R.string.handbook_stacked_v_uhf_illustration_description, R.string.handbook_stacked_v_uhf_intro,
        R.string.handbook_stacked_v_uhf_scenarios, R.string.handbook_stacked_v_uhf_frequencies,
        R.string.handbook_stacked_v_uhf_advantages, R.string.handbook_stacked_v_uhf_drawbacks,
        R.string.handbook_stacked_v_uhf_pages, R.string.handbook_stacked_v_uhf_wikipedia, STACKED_V_UHF_WIKIPEDIA),
    UHF_RHOMBIC("uhf-rhombic", R.string.handbook_uhf_rhombic_title, R.string.handbook_directional,
        R.string.handbook_uhf_rhombic_search, R.string.handbook_uhf_rhombic_summary,
        R.drawable.handbook_thumbnail_uhf_rhombic, R.drawable.handbook_uhf_rhombic_illustration,
        R.string.handbook_uhf_rhombic_illustration_description, R.string.handbook_uhf_rhombic_intro,
        R.string.handbook_uhf_rhombic_scenarios, R.string.handbook_uhf_rhombic_frequencies,
        R.string.handbook_uhf_rhombic_advantages, R.string.handbook_uhf_rhombic_drawbacks,
        R.string.handbook_uhf_rhombic_pages, R.string.handbook_uhf_rhombic_wikipedia, RHOMBIC_WIKIPEDIA),
    STACKED_DOUBLE_QUAD("stacked-double-quad", R.string.handbook_stacked_double_quad_title, R.string.handbook_directional,
        R.string.handbook_stacked_double_quad_search, R.string.handbook_stacked_double_quad_summary,
        R.drawable.handbook_thumbnail_stacked_double_quad, R.drawable.handbook_stacked_double_quad_illustration,
        R.string.handbook_stacked_double_quad_illustration_description, R.string.handbook_stacked_double_quad_intro,
        R.string.handbook_stacked_double_quad_scenarios, R.string.handbook_stacked_double_quad_frequencies,
        R.string.handbook_stacked_double_quad_advantages, R.string.handbook_stacked_double_quad_drawbacks,
        R.string.handbook_stacked_double_quad_pages, R.string.handbook_stacked_double_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    FOUR_DOUBLE_QUAD_ARRAY("four-double-quad-array", R.string.handbook_four_double_quad_array_title, R.string.handbook_directional,
        R.string.handbook_four_double_quad_array_search, R.string.handbook_four_double_quad_array_summary,
        R.drawable.handbook_thumbnail_four_double_quad_array, R.drawable.handbook_four_double_quad_array_illustration,
        R.string.handbook_four_double_quad_array_illustration_description, R.string.handbook_four_double_quad_array_intro,
        R.string.handbook_four_double_quad_array_scenarios, R.string.handbook_four_double_quad_array_frequencies,
        R.string.handbook_four_double_quad_array_advantages, R.string.handbook_four_double_quad_array_drawbacks,
        R.string.handbook_four_double_quad_array_pages, R.string.handbook_four_double_quad_array_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    DOUBLE_DIAMOND_RADIATOR("double-diamond-radiator", R.string.handbook_double_diamond_radiator_title, R.string.handbook_loop,
        R.string.handbook_double_diamond_radiator_search, R.string.handbook_double_diamond_radiator_summary,
        R.drawable.handbook_thumbnail_double_diamond_radiator, R.drawable.handbook_double_diamond_radiator_illustration,
        R.string.handbook_double_diamond_radiator_illustration_description, R.string.handbook_double_diamond_radiator_intro,
        R.string.handbook_double_diamond_radiator_scenarios, R.string.handbook_double_diamond_radiator_frequencies,
        R.string.handbook_double_diamond_radiator_advantages, R.string.handbook_double_diamond_radiator_drawbacks,
        R.string.handbook_double_diamond_radiator_pages, R.string.handbook_double_diamond_radiator_wikipedia, FULL_WAVE_LOOP_WIKIPEDIA),
    DL7KM_HYBRID_DOUBLE_QUAD("dl7km-hybrid-double-quad", R.string.handbook_dl7km_hybrid_double_quad_title, R.string.handbook_directional,
        R.string.handbook_dl7km_hybrid_double_quad_search, R.string.handbook_dl7km_hybrid_double_quad_summary,
        R.drawable.handbook_thumbnail_dl7km_hybrid_double_quad, R.drawable.handbook_dl7km_hybrid_double_quad_illustration,
        R.string.handbook_dl7km_hybrid_double_quad_illustration_description, R.string.handbook_dl7km_hybrid_double_quad_intro,
        R.string.handbook_dl7km_hybrid_double_quad_scenarios, R.string.handbook_dl7km_hybrid_double_quad_frequencies,
        R.string.handbook_dl7km_hybrid_double_quad_advantages, R.string.handbook_dl7km_hybrid_double_quad_drawbacks,
        R.string.handbook_dl7km_hybrid_double_quad_pages, R.string.handbook_dl7km_hybrid_double_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    DL7KM_HYBRID_PAIR("dl7km-hybrid-pair", R.string.handbook_dl7km_hybrid_pair_title, R.string.handbook_directional,
        R.string.handbook_dl7km_hybrid_pair_search, R.string.handbook_dl7km_hybrid_pair_summary,
        R.drawable.handbook_thumbnail_dl7km_hybrid_pair, R.drawable.handbook_dl7km_hybrid_pair_illustration,
        R.string.handbook_dl7km_hybrid_pair_illustration_description, R.string.handbook_dl7km_hybrid_pair_intro,
        R.string.handbook_dl7km_hybrid_pair_scenarios, R.string.handbook_dl7km_hybrid_pair_frequencies,
        R.string.handbook_dl7km_hybrid_pair_advantages, R.string.handbook_dl7km_hybrid_pair_drawbacks,
        R.string.handbook_dl7km_hybrid_pair_pages, R.string.handbook_dl7km_hybrid_pair_wikipedia, FOUR_BAY_VHF_ARRAY_WIKIPEDIA),
    DL7KM_HYBRID_FOUR("dl7km-hybrid-four", R.string.handbook_dl7km_hybrid_four_title, R.string.handbook_directional,
        R.string.handbook_dl7km_hybrid_four_search, R.string.handbook_dl7km_hybrid_four_summary,
        R.drawable.handbook_thumbnail_dl7km_hybrid_four, R.drawable.handbook_dl7km_hybrid_four_illustration,
        R.string.handbook_dl7km_hybrid_four_illustration_description, R.string.handbook_dl7km_hybrid_four_intro,
        R.string.handbook_dl7km_hybrid_four_scenarios, R.string.handbook_dl7km_hybrid_four_frequencies,
        R.string.handbook_dl7km_hybrid_four_advantages, R.string.handbook_dl7km_hybrid_four_drawbacks,
        R.string.handbook_dl7km_hybrid_four_pages, R.string.handbook_dl7km_hybrid_four_wikipedia, FOUR_BAY_VHF_ARRAY_WIKIPEDIA),
    DL7KM_HYBRID_435("dl7km-hybrid-435", R.string.handbook_dl7km_hybrid_435_title, R.string.handbook_directional,
        R.string.handbook_dl7km_hybrid_435_search, R.string.handbook_dl7km_hybrid_435_summary,
        R.drawable.handbook_thumbnail_dl7km_hybrid_435, R.drawable.handbook_dl7km_hybrid_435_illustration,
        R.string.handbook_dl7km_hybrid_435_illustration_description, R.string.handbook_dl7km_hybrid_435_intro,
        R.string.handbook_dl7km_hybrid_435_scenarios, R.string.handbook_dl7km_hybrid_435_frequencies,
        R.string.handbook_dl7km_hybrid_435_advantages, R.string.handbook_dl7km_hybrid_435_drawbacks,
        R.string.handbook_dl7km_hybrid_435_pages, R.string.handbook_dl7km_hybrid_435_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    DL6DW_QUADRUPLE_QUAD("dl6dw-quadruple-quad", R.string.handbook_dl6dw_quadruple_quad_title, R.string.handbook_directional,
        R.string.handbook_dl6dw_quadruple_quad_search, R.string.handbook_dl6dw_quadruple_quad_summary,
        R.drawable.handbook_thumbnail_dl6dw_quadruple_quad, R.drawable.handbook_dl6dw_quadruple_quad_illustration,
        R.string.handbook_dl6dw_quadruple_quad_illustration_description, R.string.handbook_dl6dw_quadruple_quad_intro,
        R.string.handbook_dl6dw_quadruple_quad_scenarios, R.string.handbook_dl6dw_quadruple_quad_frequencies,
        R.string.handbook_dl6dw_quadruple_quad_advantages, R.string.handbook_dl6dw_quadruple_quad_drawbacks,
        R.string.handbook_dl6dw_quadruple_quad_pages, R.string.handbook_dl6dw_quadruple_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    VHF_MULTI_ELEMENT_QUAD("vhf-multi-element-quad", R.string.handbook_vhf_multi_element_quad_title, R.string.handbook_directional,
        R.string.handbook_vhf_multi_element_quad_search, R.string.handbook_vhf_multi_element_quad_summary,
        R.drawable.handbook_thumbnail_vhf_multi_element_quad, R.drawable.handbook_vhf_multi_element_quad_illustration,
        R.string.handbook_vhf_multi_element_quad_illustration_description, R.string.handbook_vhf_multi_element_quad_intro,
        R.string.handbook_vhf_multi_element_quad_scenarios, R.string.handbook_vhf_multi_element_quad_frequencies,
        R.string.handbook_vhf_multi_element_quad_advantages, R.string.handbook_vhf_multi_element_quad_drawbacks,
        R.string.handbook_vhf_multi_element_quad_pages, R.string.handbook_vhf_multi_element_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA),
    MOBILE_DISTRIBUTED_HELIX_15M("mobile-distributed-helix-15m", R.string.handbook_mobile_distributed_helix_15m_title, R.string.handbook_vertical,
        R.string.handbook_mobile_distributed_helix_15m_search, R.string.handbook_mobile_distributed_helix_15m_summary,
        R.drawable.handbook_thumbnail_mobile_distributed_helix_15m, R.drawable.handbook_mobile_distributed_helix_15m_illustration,
        R.string.handbook_mobile_distributed_helix_15m_illustration_description, R.string.handbook_mobile_distributed_helix_15m_intro,
        R.string.handbook_mobile_distributed_helix_15m_scenarios, R.string.handbook_mobile_distributed_helix_15m_frequencies,
        R.string.handbook_mobile_distributed_helix_15m_advantages, R.string.handbook_mobile_distributed_helix_15m_drawbacks,
        R.string.handbook_mobile_distributed_helix_15m_pages, R.string.handbook_mobile_distributed_helix_15m_wikipedia, MOBILE_DISTRIBUTED_HELIX_WIKIPEDIA),
    MOBILE_DISTRIBUTED_HELIX_80M("mobile-distributed-helix-80m", R.string.handbook_mobile_distributed_helix_80m_title, R.string.handbook_vertical,
        R.string.handbook_mobile_distributed_helix_80m_search, R.string.handbook_mobile_distributed_helix_80m_summary,
        R.drawable.handbook_thumbnail_mobile_distributed_helix_80m, R.drawable.handbook_mobile_distributed_helix_80m_illustration,
        R.string.handbook_mobile_distributed_helix_80m_illustration_description, R.string.handbook_mobile_distributed_helix_80m_intro,
        R.string.handbook_mobile_distributed_helix_80m_scenarios, R.string.handbook_mobile_distributed_helix_80m_frequencies,
        R.string.handbook_mobile_distributed_helix_80m_advantages, R.string.handbook_mobile_distributed_helix_80m_drawbacks,
        R.string.handbook_mobile_distributed_helix_80m_pages, R.string.handbook_mobile_distributed_helix_80m_wikipedia, MOBILE_DISTRIBUTED_HELIX_WIKIPEDIA),
    MOBILE_END_FED_HALF_WAVE_145("mobile-end-fed-half-wave-145", R.string.handbook_mobile_end_fed_half_wave_145_title, R.string.handbook_vertical,
        R.string.handbook_mobile_end_fed_half_wave_145_search, R.string.handbook_mobile_end_fed_half_wave_145_summary,
        R.drawable.handbook_thumbnail_mobile_end_fed_half_wave_145, R.drawable.handbook_mobile_end_fed_half_wave_145_illustration,
        R.string.handbook_mobile_end_fed_half_wave_145_illustration_description, R.string.handbook_mobile_end_fed_half_wave_145_intro,
        R.string.handbook_mobile_end_fed_half_wave_145_scenarios, R.string.handbook_mobile_end_fed_half_wave_145_frequencies,
        R.string.handbook_mobile_end_fed_half_wave_145_advantages, R.string.handbook_mobile_end_fed_half_wave_145_drawbacks,
        R.string.handbook_mobile_end_fed_half_wave_145_pages, R.string.handbook_mobile_end_fed_half_wave_145_wikipedia, MOBILE_END_FED_HALF_WAVE_WIKIPEDIA),
    DIRECTION_FINDING_LOOP_80M("80m-direction-finding-loop", R.string.handbook_80m_direction_finding_loop_title, R.string.handbook_special,
        R.string.handbook_80m_direction_finding_loop_search, R.string.handbook_80m_direction_finding_loop_summary,
        R.drawable.handbook_thumbnail_80m_direction_finding_loop, R.drawable.handbook_80m_direction_finding_loop_illustration,
        R.string.handbook_80m_direction_finding_loop_illustration_description, R.string.handbook_80m_direction_finding_loop_intro,
        R.string.handbook_80m_direction_finding_loop_scenarios, R.string.handbook_80m_direction_finding_loop_frequencies,
        R.string.handbook_80m_direction_finding_loop_advantages, R.string.handbook_80m_direction_finding_loop_drawbacks,
        R.string.handbook_80m_direction_finding_loop_pages, R.string.handbook_80m_direction_finding_loop_wikipedia, DIRECTION_FINDING_WIKIPEDIA),
    FERRITE_DIRECTION_FINDER_80M("80m-ferrite-direction-finder", R.string.handbook_80m_ferrite_direction_finder_title, R.string.handbook_special,
        R.string.handbook_80m_ferrite_direction_finder_search, R.string.handbook_80m_ferrite_direction_finder_summary,
        R.drawable.handbook_thumbnail_80m_ferrite_direction_finder, R.drawable.handbook_80m_ferrite_direction_finder_illustration,
        R.string.handbook_80m_ferrite_direction_finder_illustration_description, R.string.handbook_80m_ferrite_direction_finder_intro,
        R.string.handbook_80m_ferrite_direction_finder_scenarios, R.string.handbook_80m_ferrite_direction_finder_frequencies,
        R.string.handbook_80m_ferrite_direction_finder_advantages, R.string.handbook_80m_ferrite_direction_finder_drawbacks,
        R.string.handbook_80m_ferrite_direction_finder_pages, R.string.handbook_80m_ferrite_direction_finder_wikipedia, SMALL_LOOP_WIKIPEDIA, artworkCaption = R.string.handbook_80m_ferrite_direction_finder_caption),
    DJ0TR_HB9CV_DIRECTION_FINDER("dj0tr-hb9cv-direction-finder", R.string.handbook_dj0tr_hb9cv_direction_finder_title, R.string.handbook_directional,
        R.string.handbook_dj0tr_hb9cv_direction_finder_search, R.string.handbook_dj0tr_hb9cv_direction_finder_summary,
        R.drawable.handbook_thumbnail_dj0tr_hb9cv_direction_finder, R.drawable.handbook_dj0tr_hb9cv_direction_finder_illustration,
        R.string.handbook_dj0tr_hb9cv_direction_finder_illustration_description, R.string.handbook_dj0tr_hb9cv_direction_finder_intro,
        R.string.handbook_dj0tr_hb9cv_direction_finder_scenarios, R.string.handbook_dj0tr_hb9cv_direction_finder_frequencies,
        R.string.handbook_dj0tr_hb9cv_direction_finder_advantages, R.string.handbook_dj0tr_hb9cv_direction_finder_drawbacks,
        R.string.handbook_dj0tr_hb9cv_direction_finder_pages, R.string.handbook_dj0tr_hb9cv_direction_finder_wikipedia, HB9CV_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    G4NNA_MINIATURE_DIRECTION_FINDER("g4nna-miniature-direction-finder", R.string.handbook_g4nna_miniature_direction_finder_title, R.string.handbook_directional,
        R.string.handbook_g4nna_miniature_direction_finder_search, R.string.handbook_g4nna_miniature_direction_finder_summary,
        R.drawable.handbook_thumbnail_g4nna_miniature_direction_finder, R.drawable.handbook_g4nna_miniature_direction_finder_illustration,
        R.string.handbook_g4nna_miniature_direction_finder_illustration_description, R.string.handbook_g4nna_miniature_direction_finder_intro,
        R.string.handbook_g4nna_miniature_direction_finder_scenarios, R.string.handbook_g4nna_miniature_direction_finder_frequencies,
        R.string.handbook_g4nna_miniature_direction_finder_advantages, R.string.handbook_g4nna_miniature_direction_finder_drawbacks,
        R.string.handbook_g4nna_miniature_direction_finder_pages, R.string.handbook_g4nna_miniature_direction_finder_wikipedia, HB9CV_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    PRIME_FOCUS_SATELLITE_DISH("prime-focus-satellite-dish", R.string.handbook_prime_focus_satellite_dish_title, R.string.handbook_special,
        R.string.handbook_prime_focus_satellite_dish_search, R.string.handbook_prime_focus_satellite_dish_summary,
        R.drawable.handbook_thumbnail_prime_focus_satellite_dish, R.drawable.handbook_prime_focus_satellite_dish_illustration,
        R.string.handbook_prime_focus_satellite_dish_illustration_description, R.string.handbook_prime_focus_satellite_dish_intro,
        R.string.handbook_prime_focus_satellite_dish_scenarios, R.string.handbook_prime_focus_satellite_dish_frequencies,
        R.string.handbook_prime_focus_satellite_dish_advantages, R.string.handbook_prime_focus_satellite_dish_drawbacks,
        R.string.handbook_prime_focus_satellite_dish_pages, R.string.handbook_prime_focus_satellite_dish_wikipedia, PARABOLIC_ANTENNA_WIKIPEDIA,
        secondaryFamily = R.string.handbook_directional),
    OFFSET_SATELLITE_DISH("offset-satellite-dish", R.string.handbook_offset_satellite_dish_title, R.string.handbook_special,
        R.string.handbook_offset_satellite_dish_search, R.string.handbook_offset_satellite_dish_summary,
        R.drawable.handbook_thumbnail_offset_satellite_dish, R.drawable.handbook_offset_satellite_dish_illustration,
        R.string.handbook_offset_satellite_dish_illustration_description, R.string.handbook_offset_satellite_dish_intro,
        R.string.handbook_offset_satellite_dish_scenarios, R.string.handbook_offset_satellite_dish_frequencies,
        R.string.handbook_offset_satellite_dish_advantages, R.string.handbook_offset_satellite_dish_drawbacks,
        R.string.handbook_offset_satellite_dish_pages, R.string.handbook_offset_satellite_dish_wikipedia, OFFSET_DISH_WIKIPEDIA,
        secondaryFamily = R.string.handbook_directional),
    CASSEGRAIN_SATELLITE_DISH("cassegrain-satellite-dish", R.string.handbook_cassegrain_satellite_dish_title, R.string.handbook_special,
        R.string.handbook_cassegrain_satellite_dish_search, R.string.handbook_cassegrain_satellite_dish_summary,
        R.drawable.handbook_thumbnail_cassegrain_satellite_dish, R.drawable.handbook_cassegrain_satellite_dish_illustration,
        R.string.handbook_cassegrain_satellite_dish_illustration_description, R.string.handbook_cassegrain_satellite_dish_intro,
        R.string.handbook_cassegrain_satellite_dish_scenarios, R.string.handbook_cassegrain_satellite_dish_frequencies,
        R.string.handbook_cassegrain_satellite_dish_advantages, R.string.handbook_cassegrain_satellite_dish_drawbacks,
        R.string.handbook_cassegrain_satellite_dish_pages, R.string.handbook_cassegrain_satellite_dish_wikipedia, CASSEGRAIN_WIKIPEDIA,
        secondaryFamily = R.string.handbook_directional),
    OFFSET_CASSEGRAIN_VLBA("offset-cassegrain-vlba", R.string.handbook_offset_cassegrain_vlba_title, R.string.handbook_special,
        R.string.handbook_offset_cassegrain_vlba_search, R.string.handbook_offset_cassegrain_vlba_summary,
        R.drawable.handbook_thumbnail_offset_cassegrain_vlba, R.drawable.handbook_offset_cassegrain_vlba_illustration,
        R.string.handbook_offset_cassegrain_vlba_illustration_description, R.string.handbook_offset_cassegrain_vlba_intro,
        R.string.handbook_offset_cassegrain_vlba_scenarios, R.string.handbook_offset_cassegrain_vlba_frequencies,
        R.string.handbook_offset_cassegrain_vlba_advantages, R.string.handbook_offset_cassegrain_vlba_drawbacks,
        R.string.handbook_offset_cassegrain_vlba_pages, R.string.handbook_offset_cassegrain_vlba_wikipedia, CASSEGRAIN_WIKIPEDIA,
        secondaryFamily = R.string.handbook_directional),
    OFFSET_GREGORIAN_GREEN_BANK("offset-gregorian-green-bank", R.string.handbook_offset_gregorian_green_bank_title, R.string.handbook_special,
        R.string.handbook_offset_gregorian_green_bank_search, R.string.handbook_offset_gregorian_green_bank_summary,
        R.drawable.handbook_thumbnail_offset_gregorian_green_bank, R.drawable.handbook_offset_gregorian_green_bank_illustration,
        R.string.handbook_offset_gregorian_green_bank_illustration_description, R.string.handbook_offset_gregorian_green_bank_intro,
        R.string.handbook_offset_gregorian_green_bank_scenarios, R.string.handbook_offset_gregorian_green_bank_frequencies,
        R.string.handbook_offset_gregorian_green_bank_advantages, R.string.handbook_offset_gregorian_green_bank_drawbacks,
        R.string.handbook_offset_gregorian_green_bank_pages, R.string.handbook_offset_gregorian_green_bank_wikipedia, GREEN_BANK_WIKIPEDIA,
        secondaryFamily = R.string.handbook_directional),
    FLAT_SATELLITE_PANEL("flat-satellite-panel", R.string.handbook_flat_satellite_panel_title, R.string.handbook_special,
        R.string.handbook_flat_satellite_panel_search, R.string.handbook_flat_satellite_panel_summary,
        R.drawable.handbook_thumbnail_flat_satellite_panel, R.drawable.handbook_flat_satellite_panel_illustration,
        R.string.handbook_flat_satellite_panel_illustration_description, R.string.handbook_flat_satellite_panel_intro,
        R.string.handbook_flat_satellite_panel_scenarios, R.string.handbook_flat_satellite_panel_frequencies,
        R.string.handbook_flat_satellite_panel_advantages, R.string.handbook_flat_satellite_panel_drawbacks,
        R.string.handbook_flat_satellite_panel_pages, R.string.handbook_flat_satellite_panel_wikipedia, FLAT_SATELLITE_PANEL_WIKIPEDIA,
        secondaryFamily = R.string.handbook_directional),
    BROADCAST_MAST_RADIATOR("broadcast-mast-radiator", R.string.handbook_broadcast_mast_radiator_title, R.string.handbook_vertical,
        R.string.handbook_broadcast_mast_radiator_search, R.string.handbook_broadcast_mast_radiator_summary,
        R.drawable.handbook_thumbnail_broadcast_mast_radiator, R.drawable.handbook_broadcast_mast_radiator_illustration,
        R.string.handbook_broadcast_mast_radiator_illustration_description, R.string.handbook_broadcast_mast_radiator_intro,
        R.string.handbook_broadcast_mast_radiator_scenarios, R.string.handbook_broadcast_mast_radiator_frequencies,
        R.string.handbook_broadcast_mast_radiator_advantages, R.string.handbook_broadcast_mast_radiator_drawbacks,
        R.string.handbook_broadcast_mast_radiator_pages, R.string.handbook_broadcast_mast_radiator_wikipedia, BROADCAST_MAST_RADIATOR_WIKIPEDIA,
        secondaryFamily = R.string.handbook_special),
    FRANKLIN_BROADCAST_MAST("franklin-broadcast-mast", R.string.handbook_franklin_broadcast_mast_title, R.string.handbook_vertical,
        R.string.handbook_franklin_broadcast_mast_search, R.string.handbook_franklin_broadcast_mast_summary,
        R.drawable.handbook_thumbnail_franklin_broadcast_mast, R.drawable.handbook_franklin_broadcast_mast_illustration,
        R.string.handbook_franklin_broadcast_mast_illustration_description, R.string.handbook_franklin_broadcast_mast_intro,
        R.string.handbook_franklin_broadcast_mast_scenarios, R.string.handbook_franklin_broadcast_mast_frequencies,
        R.string.handbook_franklin_broadcast_mast_advantages, R.string.handbook_franklin_broadcast_mast_drawbacks,
        R.string.handbook_franklin_broadcast_mast_pages, R.string.handbook_franklin_broadcast_mast_wikipedia, FRANKLIN_BROADCAST_MAST_WIKIPEDIA,
        secondaryFamily = R.string.handbook_special),
    HF_WIRE_SIX_SHOOTER("hf-wire-six-shooter", R.string.handbook_hf_wire_six_shooter_title, R.string.handbook_directional,
        R.string.handbook_hf_wire_six_shooter_search, R.string.handbook_hf_wire_six_shooter_summary,
        R.drawable.handbook_thumbnail_hf_wire_six_shooter, R.drawable.handbook_hf_wire_six_shooter_illustration,
        R.string.handbook_hf_wire_six_shooter_illustration_description, R.string.handbook_hf_wire_six_shooter_intro,
        R.string.handbook_hf_wire_six_shooter_scenarios, R.string.handbook_hf_wire_six_shooter_frequencies,
        R.string.handbook_hf_wire_six_shooter_advantages, R.string.handbook_hf_wire_six_shooter_drawbacks,
        R.string.handbook_hf_wire_six_shooter_pages, R.string.handbook_hf_wire_six_shooter_wikipedia, HF_WIRE_SIX_SHOOTER_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_wire_six_shooter_caption),
    HF_WIRE_STACKED_BENT_DIPOLE("hf-wire-stacked-bent-dipole", R.string.handbook_hf_wire_stacked_bent_dipole_title, R.string.handbook_directional,
        R.string.handbook_hf_wire_stacked_bent_dipole_search, R.string.handbook_hf_wire_stacked_bent_dipole_summary,
        R.drawable.handbook_thumbnail_hf_wire_stacked_bent_dipole, R.drawable.handbook_hf_wire_stacked_bent_dipole_illustration,
        R.string.handbook_hf_wire_stacked_bent_dipole_illustration_description, R.string.handbook_hf_wire_stacked_bent_dipole_intro,
        R.string.handbook_hf_wire_stacked_bent_dipole_scenarios, R.string.handbook_hf_wire_stacked_bent_dipole_frequencies,
        R.string.handbook_hf_wire_stacked_bent_dipole_advantages, R.string.handbook_hf_wire_stacked_bent_dipole_drawbacks,
        R.string.handbook_hf_wire_stacked_bent_dipole_pages, R.string.handbook_hf_wire_stacked_bent_dipole_wikipedia, HF_WIRE_STACKED_BENT_DIPOLE_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_wire_stacked_bent_dipole_caption),
    HF_WIRE_BIDIRECTIONAL_BISQUARE("hf-wire-bidirectional-bisquare", R.string.handbook_hf_wire_bidirectional_bisquare_title, R.string.handbook_directional,
        R.string.handbook_hf_wire_bidirectional_bisquare_search, R.string.handbook_hf_wire_bidirectional_bisquare_summary,
        R.drawable.handbook_thumbnail_hf_wire_bidirectional_bisquare, R.drawable.handbook_hf_wire_bidirectional_bisquare_illustration,
        R.string.handbook_hf_wire_bidirectional_bisquare_illustration_description, R.string.handbook_hf_wire_bidirectional_bisquare_intro,
        R.string.handbook_hf_wire_bidirectional_bisquare_scenarios, R.string.handbook_hf_wire_bidirectional_bisquare_frequencies,
        R.string.handbook_hf_wire_bidirectional_bisquare_advantages, R.string.handbook_hf_wire_bidirectional_bisquare_drawbacks,
        R.string.handbook_hf_wire_bidirectional_bisquare_pages, R.string.handbook_hf_wire_bidirectional_bisquare_wikipedia, HF_WIRE_BIDIRECTIONAL_BISQUARE_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_wire_bidirectional_bisquare_caption),
    HF_WIRE_LAZY_H("hf-wire-lazy-h", R.string.handbook_hf_wire_lazy_h_title, R.string.handbook_directional,
        R.string.handbook_hf_wire_lazy_h_search, R.string.handbook_hf_wire_lazy_h_summary,
        R.drawable.handbook_thumbnail_hf_wire_lazy_h, R.drawable.handbook_hf_wire_lazy_h_illustration,
        R.string.handbook_hf_wire_lazy_h_illustration_description, R.string.handbook_hf_wire_lazy_h_intro,
        R.string.handbook_hf_wire_lazy_h_scenarios, R.string.handbook_hf_wire_lazy_h_frequencies,
        R.string.handbook_hf_wire_lazy_h_advantages, R.string.handbook_hf_wire_lazy_h_drawbacks,
        R.string.handbook_hf_wire_lazy_h_pages, R.string.handbook_hf_wire_lazy_h_wikipedia, HF_WIRE_LAZY_H_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_wire_lazy_h_caption),
    HF_WIRE_FRANKLIN("hf-wire-franklin", R.string.handbook_hf_wire_franklin_title, R.string.handbook_directional,
        R.string.handbook_hf_wire_franklin_search, R.string.handbook_hf_wire_franklin_summary,
        R.drawable.handbook_thumbnail_hf_wire_franklin, R.drawable.handbook_hf_wire_franklin_illustration,
        R.string.handbook_hf_wire_franklin_illustration_description, R.string.handbook_hf_wire_franklin_intro,
        R.string.handbook_hf_wire_franklin_scenarios, R.string.handbook_hf_wire_franklin_frequencies,
        R.string.handbook_hf_wire_franklin_advantages, R.string.handbook_hf_wire_franklin_drawbacks,
        R.string.handbook_hf_wire_franklin_pages, R.string.handbook_hf_wire_franklin_wikipedia, HF_WIRE_FRANKLIN_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_wire_franklin_caption),
    HF_TWO_ELEMENT_WIRE_COLLINEAR("hf-two-element-wire-collinear", R.string.handbook_hf_two_element_wire_collinear_title, R.string.handbook_directional,
        R.string.handbook_hf_two_element_wire_collinear_search, R.string.handbook_hf_two_element_wire_collinear_summary,
        R.drawable.handbook_thumbnail_hf_two_element_wire_collinear, R.drawable.handbook_hf_two_element_wire_collinear_illustration,
        R.string.handbook_hf_two_element_wire_collinear_illustration_description, R.string.handbook_hf_two_element_wire_collinear_intro,
        R.string.handbook_hf_two_element_wire_collinear_scenarios, R.string.handbook_hf_two_element_wire_collinear_frequencies,
        R.string.handbook_hf_two_element_wire_collinear_advantages, R.string.handbook_hf_two_element_wire_collinear_drawbacks,
        R.string.handbook_hf_two_element_wire_collinear_pages, R.string.handbook_hf_two_element_wire_collinear_wikipedia, HF_TWO_ELEMENT_WIRE_COLLINEAR_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_two_element_wire_collinear_caption),
    HF_FULL_WAVE_DIPOLE("hf-full-wave-dipole", R.string.handbook_hf_full_wave_dipole_title, R.string.handbook_wire,
        R.string.handbook_hf_full_wave_dipole_search, R.string.handbook_hf_full_wave_dipole_summary,
        R.drawable.handbook_thumbnail_hf_full_wave_dipole, R.drawable.handbook_hf_full_wave_dipole_illustration,
        R.string.handbook_hf_full_wave_dipole_illustration_description, R.string.handbook_hf_full_wave_dipole_intro,
        R.string.handbook_hf_full_wave_dipole_scenarios, R.string.handbook_hf_full_wave_dipole_frequencies,
        R.string.handbook_hf_full_wave_dipole_advantages, R.string.handbook_hf_full_wave_dipole_drawbacks,
        R.string.handbook_hf_full_wave_dipole_pages, R.string.handbook_hf_full_wave_dipole_wikipedia, HF_FULL_WAVE_DIPOLE_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_full_wave_dipole_caption),
    VHF_M2_HO_LOOP_STACK("vhf-m2-2m-ho-loop-stack", R.string.handbook_vhf_m2_ho_loop_stack_title, R.string.handbook_loop,
        R.string.handbook_vhf_m2_ho_loop_stack_search, R.string.handbook_vhf_m2_ho_loop_stack_summary,
        R.drawable.handbook_thumbnail_vhf_m2_ho_loop_stack, R.drawable.handbook_vhf_m2_ho_loop_stack_illustration,
        R.string.handbook_vhf_m2_ho_loop_stack_illustration_description, R.string.handbook_vhf_m2_ho_loop_stack_intro,
        R.string.handbook_vhf_m2_ho_loop_stack_scenarios, R.string.handbook_vhf_m2_ho_loop_stack_frequencies,
        R.string.handbook_vhf_m2_ho_loop_stack_advantages, R.string.handbook_vhf_m2_ho_loop_stack_drawbacks,
        R.string.handbook_vhf_m2_ho_loop_stack_pages, R.string.handbook_vhf_m2_ho_loop_stack_wikipedia, VHF_M2_HO_LOOP_STACK_WIKIPEDIA,
        artworkCaption = R.string.handbook_vhf_m2_ho_loop_stack_caption),
    SATCOM_AMATEUR_ELK_2M440L5("satcom-amateur-elk-2m440l5", R.string.handbook_satcom_amateur_elk_2m440l5_title, R.string.handbook_directional,
        R.string.handbook_satcom_amateur_elk_2m440l5_search, R.string.handbook_satcom_amateur_elk_2m440l5_summary,
        R.drawable.handbook_thumbnail_satcom_amateur_elk_2m440l5, R.drawable.handbook_satcom_amateur_elk_2m440l5_illustration,
        R.string.handbook_satcom_amateur_elk_2m440l5_illustration_description, R.string.handbook_satcom_amateur_elk_2m440l5_intro,
        R.string.handbook_satcom_amateur_elk_2m440l5_scenarios, R.string.handbook_satcom_amateur_elk_2m440l5_frequencies,
        R.string.handbook_satcom_amateur_elk_2m440l5_advantages, R.string.handbook_satcom_amateur_elk_2m440l5_drawbacks,
        R.string.handbook_satcom_amateur_elk_2m440l5_pages, R.string.handbook_satcom_amateur_elk_2m440l5_wikipedia, SATCOM_AMATEUR_ELK_2M440L5_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_amateur_elk_2m440l5_caption),
    SATCOM_AMATEUR_ARROW_II_146437("satcom-amateur-arrow-ii-146437", R.string.handbook_satcom_amateur_arrow_ii_146437_title, R.string.handbook_directional,
        R.string.handbook_satcom_amateur_arrow_ii_146437_search, R.string.handbook_satcom_amateur_arrow_ii_146437_summary,
        R.drawable.handbook_thumbnail_satcom_amateur_arrow_ii_146437, R.drawable.handbook_satcom_amateur_arrow_ii_146437_illustration,
        R.string.handbook_satcom_amateur_arrow_ii_146437_illustration_description, R.string.handbook_satcom_amateur_arrow_ii_146437_intro,
        R.string.handbook_satcom_amateur_arrow_ii_146437_scenarios, R.string.handbook_satcom_amateur_arrow_ii_146437_frequencies,
        R.string.handbook_satcom_amateur_arrow_ii_146437_advantages, R.string.handbook_satcom_amateur_arrow_ii_146437_drawbacks,
        R.string.handbook_satcom_amateur_arrow_ii_146437_pages, R.string.handbook_satcom_amateur_arrow_ii_146437_wikipedia, SATCOM_AMATEUR_ARROW_II_146437_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_amateur_arrow_ii_146437_caption),
    SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM("satcom-amateur-aa2tx-lindenblad-70cm", R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_title, R.string.handbook_special,
        R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_search, R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_summary,
        R.drawable.handbook_thumbnail_satcom_amateur_aa2tx_lindenblad_70cm, R.drawable.handbook_satcom_amateur_aa2tx_lindenblad_70cm_illustration,
        R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_illustration_description, R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_intro,
        R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_scenarios, R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_frequencies,
        R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_advantages, R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_drawbacks,
        R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_pages, R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_wikipedia, SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_caption),
    SATCOM_AMATEUR_M2_EB432("satcom-amateur-m2-eb432", R.string.handbook_satcom_amateur_m2_eb432_title, R.string.handbook_loop,
        R.string.handbook_satcom_amateur_m2_eb432_search, R.string.handbook_satcom_amateur_m2_eb432_summary,
        R.drawable.handbook_thumbnail_satcom_amateur_m2_eb432, R.drawable.handbook_satcom_amateur_m2_eb432_illustration,
        R.string.handbook_satcom_amateur_m2_eb432_illustration_description, R.string.handbook_satcom_amateur_m2_eb432_intro,
        R.string.handbook_satcom_amateur_m2_eb432_scenarios, R.string.handbook_satcom_amateur_m2_eb432_frequencies,
        R.string.handbook_satcom_amateur_m2_eb432_advantages, R.string.handbook_satcom_amateur_m2_eb432_drawbacks,
        R.string.handbook_satcom_amateur_m2_eb432_pages, R.string.handbook_satcom_amateur_m2_eb432_wikipedia, SATCOM_AMATEUR_M2_EB432_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_amateur_m2_eb432_caption),
    SATCOM_AMATEUR_M2_436CP16("satcom-amateur-m2-436cp16", R.string.handbook_satcom_amateur_m2_436cp16_title, R.string.handbook_directional,
        R.string.handbook_satcom_amateur_m2_436cp16_search, R.string.handbook_satcom_amateur_m2_436cp16_summary,
        R.drawable.handbook_thumbnail_satcom_amateur_m2_436cp16, R.drawable.handbook_satcom_amateur_m2_436cp16_illustration,
        R.string.handbook_satcom_amateur_m2_436cp16_illustration_description, R.string.handbook_satcom_amateur_m2_436cp16_intro,
        R.string.handbook_satcom_amateur_m2_436cp16_scenarios, R.string.handbook_satcom_amateur_m2_436cp16_frequencies,
        R.string.handbook_satcom_amateur_m2_436cp16_advantages, R.string.handbook_satcom_amateur_m2_436cp16_drawbacks,
        R.string.handbook_satcom_amateur_m2_436cp16_pages, R.string.handbook_satcom_amateur_m2_436cp16_wikipedia, SATCOM_AMATEUR_M2_436CP16_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_amateur_m2_436cp16_caption),
    SATCOM_LBAND_CHELTON_AMH082("satcom-lband-chelton-amh082", R.string.handbook_satcom_lband_chelton_amh082_title, R.string.handbook_special,
        R.string.handbook_satcom_lband_chelton_amh082_search, R.string.handbook_satcom_lband_chelton_amh082_summary,
        R.drawable.handbook_thumbnail_satcom_lband_chelton_amh082, R.drawable.handbook_satcom_lband_chelton_amh082_illustration,
        R.string.handbook_satcom_lband_chelton_amh082_illustration_description, R.string.handbook_satcom_lband_chelton_amh082_intro,
        R.string.handbook_satcom_lband_chelton_amh082_scenarios, R.string.handbook_satcom_lband_chelton_amh082_frequencies,
        R.string.handbook_satcom_lband_chelton_amh082_advantages, R.string.handbook_satcom_lband_chelton_amh082_drawbacks,
        R.string.handbook_satcom_lband_chelton_amh082_pages, R.string.handbook_satcom_lband_chelton_amh082_wikipedia, SATCOM_LBAND_CHELTON_AMH082_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_lband_chelton_amh082_caption),
    SATCOM_LBAND_CHELTON_FPA1258("satcom-lband-chelton-fpa1258", R.string.handbook_satcom_lband_chelton_fpa1258_title, R.string.handbook_special,
        R.string.handbook_satcom_lband_chelton_fpa1258_search, R.string.handbook_satcom_lband_chelton_fpa1258_summary,
        R.drawable.handbook_thumbnail_satcom_lband_chelton_fpa1258, R.drawable.handbook_satcom_lband_chelton_fpa1258_illustration,
        R.string.handbook_satcom_lband_chelton_fpa1258_illustration_description, R.string.handbook_satcom_lband_chelton_fpa1258_intro,
        R.string.handbook_satcom_lband_chelton_fpa1258_scenarios, R.string.handbook_satcom_lband_chelton_fpa1258_frequencies,
        R.string.handbook_satcom_lband_chelton_fpa1258_advantages, R.string.handbook_satcom_lband_chelton_fpa1258_drawbacks,
        R.string.handbook_satcom_lband_chelton_fpa1258_pages, R.string.handbook_satcom_lband_chelton_fpa1258_wikipedia, SATCOM_LBAND_CHELTON_FPA1258_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_lband_chelton_fpa1258_caption),
    SATCOM_LBAND_CHELTON_FPA1265("satcom-lband-chelton-fpa1265", R.string.handbook_satcom_lband_chelton_fpa1265_title, R.string.handbook_special,
        R.string.handbook_satcom_lband_chelton_fpa1265_search, R.string.handbook_satcom_lband_chelton_fpa1265_summary,
        R.drawable.handbook_thumbnail_satcom_lband_chelton_fpa1265, R.drawable.handbook_satcom_lband_chelton_fpa1265_illustration,
        R.string.handbook_satcom_lband_chelton_fpa1265_illustration_description, R.string.handbook_satcom_lband_chelton_fpa1265_intro,
        R.string.handbook_satcom_lband_chelton_fpa1265_scenarios, R.string.handbook_satcom_lband_chelton_fpa1265_frequencies,
        R.string.handbook_satcom_lband_chelton_fpa1265_advantages, R.string.handbook_satcom_lband_chelton_fpa1265_drawbacks,
        R.string.handbook_satcom_lband_chelton_fpa1265_pages, R.string.handbook_satcom_lband_chelton_fpa1265_wikipedia, SATCOM_LBAND_CHELTON_FPA1265_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_lband_chelton_fpa1265_caption),
    SATCOM_THURAYA_COBHAM_LPA1405("satcom-thuraya-cobham-lpa1405", R.string.handbook_satcom_thuraya_cobham_lpa1405_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_cobham_lpa1405_search, R.string.handbook_satcom_thuraya_cobham_lpa1405_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_cobham_lpa1405, R.drawable.handbook_satcom_thuraya_cobham_lpa1405_illustration,
        R.string.handbook_satcom_thuraya_cobham_lpa1405_illustration_description, R.string.handbook_satcom_thuraya_cobham_lpa1405_intro,
        R.string.handbook_satcom_thuraya_cobham_lpa1405_scenarios, R.string.handbook_satcom_thuraya_cobham_lpa1405_frequencies,
        R.string.handbook_satcom_thuraya_cobham_lpa1405_advantages, R.string.handbook_satcom_thuraya_cobham_lpa1405_drawbacks,
        R.string.handbook_satcom_thuraya_cobham_lpa1405_pages, R.string.handbook_satcom_thuraya_cobham_lpa1405_wikipedia, SATCOM_THURAYA_COBHAM_LPA1405_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_cobham_lpa1405_caption),
    SATCOM_THURAYA_COBHAM_HOA1404("satcom-thuraya-cobham-hoa1404", R.string.handbook_satcom_thuraya_cobham_hoa1404_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_cobham_hoa1404_search, R.string.handbook_satcom_thuraya_cobham_hoa1404_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_cobham_hoa1404, R.drawable.handbook_satcom_thuraya_cobham_hoa1404_illustration,
        R.string.handbook_satcom_thuraya_cobham_hoa1404_illustration_description, R.string.handbook_satcom_thuraya_cobham_hoa1404_intro,
        R.string.handbook_satcom_thuraya_cobham_hoa1404_scenarios, R.string.handbook_satcom_thuraya_cobham_hoa1404_frequencies,
        R.string.handbook_satcom_thuraya_cobham_hoa1404_advantages, R.string.handbook_satcom_thuraya_cobham_hoa1404_drawbacks,
        R.string.handbook_satcom_thuraya_cobham_hoa1404_pages, R.string.handbook_satcom_thuraya_cobham_hoa1404_wikipedia, SATCOM_THURAYA_COBHAM_HOA1404_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_cobham_hoa1404_caption),
    SATCOM_THURAYA_COBHAM_HOA1977("satcom-thuraya-cobham-hoa1977", R.string.handbook_satcom_thuraya_cobham_hoa1977_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_cobham_hoa1977_search, R.string.handbook_satcom_thuraya_cobham_hoa1977_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_cobham_hoa1977, R.drawable.handbook_satcom_thuraya_cobham_hoa1977_illustration,
        R.string.handbook_satcom_thuraya_cobham_hoa1977_illustration_description, R.string.handbook_satcom_thuraya_cobham_hoa1977_intro,
        R.string.handbook_satcom_thuraya_cobham_hoa1977_scenarios, R.string.handbook_satcom_thuraya_cobham_hoa1977_frequencies,
        R.string.handbook_satcom_thuraya_cobham_hoa1977_advantages, R.string.handbook_satcom_thuraya_cobham_hoa1977_drawbacks,
        R.string.handbook_satcom_thuraya_cobham_hoa1977_pages, R.string.handbook_satcom_thuraya_cobham_hoa1977_wikipedia, SATCOM_THURAYA_COBHAM_HOA1977_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_cobham_hoa1977_caption),
    SATCOM_THURAYA_COBHAM_FPA2019("satcom-thuraya-cobham-fpa2019", R.string.handbook_satcom_thuraya_cobham_fpa2019_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_cobham_fpa2019_search, R.string.handbook_satcom_thuraya_cobham_fpa2019_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_cobham_fpa2019, R.drawable.handbook_satcom_thuraya_cobham_fpa2019_illustration,
        R.string.handbook_satcom_thuraya_cobham_fpa2019_illustration_description, R.string.handbook_satcom_thuraya_cobham_fpa2019_intro,
        R.string.handbook_satcom_thuraya_cobham_fpa2019_scenarios, R.string.handbook_satcom_thuraya_cobham_fpa2019_frequencies,
        R.string.handbook_satcom_thuraya_cobham_fpa2019_advantages, R.string.handbook_satcom_thuraya_cobham_fpa2019_drawbacks,
        R.string.handbook_satcom_thuraya_cobham_fpa2019_pages, R.string.handbook_satcom_thuraya_cobham_fpa2019_wikipedia, SATCOM_THURAYA_COBHAM_FPA2019_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_cobham_fpa2019_caption),
    SATCOM_THURAYA_COBHAM_HOA1486("satcom-thuraya-cobham-hoa1486", R.string.handbook_satcom_thuraya_cobham_hoa1486_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_cobham_hoa1486_search, R.string.handbook_satcom_thuraya_cobham_hoa1486_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_cobham_hoa1486, R.drawable.handbook_satcom_thuraya_cobham_hoa1486_illustration,
        R.string.handbook_satcom_thuraya_cobham_hoa1486_illustration_description, R.string.handbook_satcom_thuraya_cobham_hoa1486_intro,
        R.string.handbook_satcom_thuraya_cobham_hoa1486_scenarios, R.string.handbook_satcom_thuraya_cobham_hoa1486_frequencies,
        R.string.handbook_satcom_thuraya_cobham_hoa1486_advantages, R.string.handbook_satcom_thuraya_cobham_hoa1486_drawbacks,
        R.string.handbook_satcom_thuraya_cobham_hoa1486_pages, R.string.handbook_satcom_thuraya_cobham_hoa1486_wikipedia, SATCOM_THURAYA_COBHAM_HOA1486_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_cobham_hoa1486_caption),
    SATCOM_THURAYA_COBHAM_HOA1577("satcom-thuraya-cobham-hoa1577", R.string.handbook_satcom_thuraya_cobham_hoa1577_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_cobham_hoa1577_search, R.string.handbook_satcom_thuraya_cobham_hoa1577_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_cobham_hoa1577, R.drawable.handbook_satcom_thuraya_cobham_hoa1577_illustration,
        R.string.handbook_satcom_thuraya_cobham_hoa1577_illustration_description, R.string.handbook_satcom_thuraya_cobham_hoa1577_intro,
        R.string.handbook_satcom_thuraya_cobham_hoa1577_scenarios, R.string.handbook_satcom_thuraya_cobham_hoa1577_frequencies,
        R.string.handbook_satcom_thuraya_cobham_hoa1577_advantages, R.string.handbook_satcom_thuraya_cobham_hoa1577_drawbacks,
        R.string.handbook_satcom_thuraya_cobham_hoa1577_pages, R.string.handbook_satcom_thuraya_cobham_hoa1577_wikipedia, SATCOM_THURAYA_COBHAM_HOA1577_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_cobham_hoa1577_caption),
    SATCOM_THURAYA_COBHAM_FPA1563("satcom-thuraya-cobham-fpa1563", R.string.handbook_satcom_thuraya_cobham_fpa1563_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_cobham_fpa1563_search, R.string.handbook_satcom_thuraya_cobham_fpa1563_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_cobham_fpa1563, R.drawable.handbook_satcom_thuraya_cobham_fpa1563_illustration,
        R.string.handbook_satcom_thuraya_cobham_fpa1563_illustration_description, R.string.handbook_satcom_thuraya_cobham_fpa1563_intro,
        R.string.handbook_satcom_thuraya_cobham_fpa1563_scenarios, R.string.handbook_satcom_thuraya_cobham_fpa1563_frequencies,
        R.string.handbook_satcom_thuraya_cobham_fpa1563_advantages, R.string.handbook_satcom_thuraya_cobham_fpa1563_drawbacks,
        R.string.handbook_satcom_thuraya_cobham_fpa1563_pages, R.string.handbook_satcom_thuraya_cobham_fpa1563_wikipedia, SATCOM_THURAYA_COBHAM_FPA1563_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_cobham_fpa1563_caption),
    SATCOM_THURAYA_COBHAM_LPA1459("satcom-thuraya-cobham-lpa1459", R.string.handbook_satcom_thuraya_cobham_lpa1459_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_cobham_lpa1459_search, R.string.handbook_satcom_thuraya_cobham_lpa1459_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_cobham_lpa1459, R.drawable.handbook_satcom_thuraya_cobham_lpa1459_illustration,
        R.string.handbook_satcom_thuraya_cobham_lpa1459_illustration_description, R.string.handbook_satcom_thuraya_cobham_lpa1459_intro,
        R.string.handbook_satcom_thuraya_cobham_lpa1459_scenarios, R.string.handbook_satcom_thuraya_cobham_lpa1459_frequencies,
        R.string.handbook_satcom_thuraya_cobham_lpa1459_advantages, R.string.handbook_satcom_thuraya_cobham_lpa1459_drawbacks,
        R.string.handbook_satcom_thuraya_cobham_lpa1459_pages, R.string.handbook_satcom_thuraya_cobham_lpa1459_wikipedia, SATCOM_THURAYA_COBHAM_LPA1459_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_cobham_lpa1459_caption),
    SATCOM_THURAYA_COBHAM_HOA1548("satcom-thuraya-cobham-hoa1548", R.string.handbook_satcom_thuraya_cobham_hoa1548_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_cobham_hoa1548_search, R.string.handbook_satcom_thuraya_cobham_hoa1548_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_cobham_hoa1548, R.drawable.handbook_satcom_thuraya_cobham_hoa1548_illustration,
        R.string.handbook_satcom_thuraya_cobham_hoa1548_illustration_description, R.string.handbook_satcom_thuraya_cobham_hoa1548_intro,
        R.string.handbook_satcom_thuraya_cobham_hoa1548_scenarios, R.string.handbook_satcom_thuraya_cobham_hoa1548_frequencies,
        R.string.handbook_satcom_thuraya_cobham_hoa1548_advantages, R.string.handbook_satcom_thuraya_cobham_hoa1548_drawbacks,
        R.string.handbook_satcom_thuraya_cobham_hoa1548_pages, R.string.handbook_satcom_thuraya_cobham_hoa1548_wikipedia, SATCOM_THURAYA_COBHAM_HOA1548_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_cobham_hoa1548_caption),
    SATCOM_THURAYA_COBHAM_EA1535("satcom-thuraya-cobham-ea1535", R.string.handbook_satcom_thuraya_cobham_ea1535_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_cobham_ea1535_search, R.string.handbook_satcom_thuraya_cobham_ea1535_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_cobham_ea1535, R.drawable.handbook_satcom_thuraya_cobham_ea1535_illustration,
        R.string.handbook_satcom_thuraya_cobham_ea1535_illustration_description, R.string.handbook_satcom_thuraya_cobham_ea1535_intro,
        R.string.handbook_satcom_thuraya_cobham_ea1535_scenarios, R.string.handbook_satcom_thuraya_cobham_ea1535_frequencies,
        R.string.handbook_satcom_thuraya_cobham_ea1535_advantages, R.string.handbook_satcom_thuraya_cobham_ea1535_drawbacks,
        R.string.handbook_satcom_thuraya_cobham_ea1535_pages, R.string.handbook_satcom_thuraya_cobham_ea1535_wikipedia, SATCOM_THURAYA_COBHAM_EA1535_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_cobham_ea1535_caption),
    SATCOM_THURAYA_COBHAM_EA1426("satcom-thuraya-cobham-ea1426", R.string.handbook_satcom_thuraya_cobham_ea1426_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_cobham_ea1426_search, R.string.handbook_satcom_thuraya_cobham_ea1426_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_cobham_ea1426, R.drawable.handbook_satcom_thuraya_cobham_ea1426_illustration,
        R.string.handbook_satcom_thuraya_cobham_ea1426_illustration_description, R.string.handbook_satcom_thuraya_cobham_ea1426_intro,
        R.string.handbook_satcom_thuraya_cobham_ea1426_scenarios, R.string.handbook_satcom_thuraya_cobham_ea1426_frequencies,
        R.string.handbook_satcom_thuraya_cobham_ea1426_advantages, R.string.handbook_satcom_thuraya_cobham_ea1426_drawbacks,
        R.string.handbook_satcom_thuraya_cobham_ea1426_pages, R.string.handbook_satcom_thuraya_cobham_ea1426_wikipedia, SATCOM_THURAYA_COBHAM_EA1426_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_cobham_ea1426_caption),
    SATCOM_THURAYA_MARINESTAR_MNB01("satcom-thuraya-marinestar-mnb01", R.string.handbook_satcom_thuraya_marinestar_mnb01_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_marinestar_mnb01_search, R.string.handbook_satcom_thuraya_marinestar_mnb01_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_marinestar_mnb01, R.drawable.handbook_satcom_thuraya_marinestar_mnb01_illustration,
        R.string.handbook_satcom_thuraya_marinestar_mnb01_illustration_description, R.string.handbook_satcom_thuraya_marinestar_mnb01_intro,
        R.string.handbook_satcom_thuraya_marinestar_mnb01_scenarios, R.string.handbook_satcom_thuraya_marinestar_mnb01_frequencies,
        R.string.handbook_satcom_thuraya_marinestar_mnb01_advantages, R.string.handbook_satcom_thuraya_marinestar_mnb01_drawbacks,
        R.string.handbook_satcom_thuraya_marinestar_mnb01_pages, R.string.handbook_satcom_thuraya_marinestar_mnb01_wikipedia, SATCOM_THURAYA_MARINESTAR_MNB01_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_marinestar_mnb01_caption),
    SATCOM_THURAYA_SPACECOM_IP221("satcom-thuraya-spacecom-ip221", R.string.handbook_satcom_thuraya_spacecom_ip221_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_spacecom_ip221_search, R.string.handbook_satcom_thuraya_spacecom_ip221_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_spacecom_ip221, R.drawable.handbook_satcom_thuraya_spacecom_ip221_illustration,
        R.string.handbook_satcom_thuraya_spacecom_ip221_illustration_description, R.string.handbook_satcom_thuraya_spacecom_ip221_intro,
        R.string.handbook_satcom_thuraya_spacecom_ip221_scenarios, R.string.handbook_satcom_thuraya_spacecom_ip221_frequencies,
        R.string.handbook_satcom_thuraya_spacecom_ip221_advantages, R.string.handbook_satcom_thuraya_spacecom_ip221_drawbacks,
        R.string.handbook_satcom_thuraya_spacecom_ip221_pages, R.string.handbook_satcom_thuraya_spacecom_ip221_wikipedia, SATCOM_THURAYA_SPACECOM_IP221_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_spacecom_ip221_caption),
    SATCOM_THURAYA_SCAN_62100("satcom-thuraya-scan-62100", R.string.handbook_satcom_thuraya_scan_62100_title, R.string.handbook_special,
        R.string.handbook_satcom_thuraya_scan_62100_search, R.string.handbook_satcom_thuraya_scan_62100_summary,
        R.drawable.handbook_thumbnail_satcom_thuraya_scan_62100, R.drawable.handbook_satcom_thuraya_scan_62100_illustration,
        R.string.handbook_satcom_thuraya_scan_62100_illustration_description, R.string.handbook_satcom_thuraya_scan_62100_intro,
        R.string.handbook_satcom_thuraya_scan_62100_scenarios, R.string.handbook_satcom_thuraya_scan_62100_frequencies,
        R.string.handbook_satcom_thuraya_scan_62100_advantages, R.string.handbook_satcom_thuraya_scan_62100_drawbacks,
        R.string.handbook_satcom_thuraya_scan_62100_pages, R.string.handbook_satcom_thuraya_scan_62100_wikipedia, SATCOM_THURAYA_SCAN_62100_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_thuraya_scan_62100_caption),
    SATCOM_IRIDIUM_BEAM_RST703("satcom-iridium-beam-rst703", R.string.handbook_satcom_iridium_beam_rst703_title, R.string.handbook_special,
        R.string.handbook_satcom_iridium_beam_rst703_search, R.string.handbook_satcom_iridium_beam_rst703_summary,
        R.drawable.handbook_thumbnail_satcom_iridium_beam_rst703, R.drawable.handbook_satcom_iridium_beam_rst703_illustration,
        R.string.handbook_satcom_iridium_beam_rst703_illustration_description, R.string.handbook_satcom_iridium_beam_rst703_intro,
        R.string.handbook_satcom_iridium_beam_rst703_scenarios, R.string.handbook_satcom_iridium_beam_rst703_frequencies,
        R.string.handbook_satcom_iridium_beam_rst703_advantages, R.string.handbook_satcom_iridium_beam_rst703_drawbacks,
        R.string.handbook_satcom_iridium_beam_rst703_pages, R.string.handbook_satcom_iridium_beam_rst703_wikipedia, SATCOM_IRIDIUM_BEAM_RST703_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_iridium_beam_rst703_caption),
    SATCOM_IRIDIUM_BEAM_RST714B("satcom-iridium-beam-rst714b", R.string.handbook_satcom_iridium_beam_rst714b_title, R.string.handbook_special,
        R.string.handbook_satcom_iridium_beam_rst714b_search, R.string.handbook_satcom_iridium_beam_rst714b_summary,
        R.drawable.handbook_thumbnail_satcom_iridium_beam_rst714b, R.drawable.handbook_satcom_iridium_beam_rst714b_illustration,
        R.string.handbook_satcom_iridium_beam_rst714b_illustration_description, R.string.handbook_satcom_iridium_beam_rst714b_intro,
        R.string.handbook_satcom_iridium_beam_rst714b_scenarios, R.string.handbook_satcom_iridium_beam_rst714b_frequencies,
        R.string.handbook_satcom_iridium_beam_rst714b_advantages, R.string.handbook_satcom_iridium_beam_rst714b_drawbacks,
        R.string.handbook_satcom_iridium_beam_rst714b_pages, R.string.handbook_satcom_iridium_beam_rst714b_wikipedia, SATCOM_IRIDIUM_BEAM_RST714B_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_iridium_beam_rst714b_caption),
    SATCOM_IRIDIUM_BEAM_RST205("satcom-iridium-beam-rst205", R.string.handbook_satcom_iridium_beam_rst205_title, R.string.handbook_special,
        R.string.handbook_satcom_iridium_beam_rst205_search, R.string.handbook_satcom_iridium_beam_rst205_summary,
        R.drawable.handbook_thumbnail_satcom_iridium_beam_rst205, R.drawable.handbook_satcom_iridium_beam_rst205_illustration,
        R.string.handbook_satcom_iridium_beam_rst205_illustration_description, R.string.handbook_satcom_iridium_beam_rst205_intro,
        R.string.handbook_satcom_iridium_beam_rst205_scenarios, R.string.handbook_satcom_iridium_beam_rst205_frequencies,
        R.string.handbook_satcom_iridium_beam_rst205_advantages, R.string.handbook_satcom_iridium_beam_rst205_drawbacks,
        R.string.handbook_satcom_iridium_beam_rst205_pages, R.string.handbook_satcom_iridium_beam_rst205_wikipedia, SATCOM_IRIDIUM_BEAM_RST205_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_iridium_beam_rst205_caption),
    SATCOM_IRIDIUM_BEAM_RST202("satcom-iridium-beam-rst202", R.string.handbook_satcom_iridium_beam_rst202_title, R.string.handbook_special,
        R.string.handbook_satcom_iridium_beam_rst202_search, R.string.handbook_satcom_iridium_beam_rst202_summary,
        R.drawable.handbook_thumbnail_satcom_iridium_beam_rst202, R.drawable.handbook_satcom_iridium_beam_rst202_illustration,
        R.string.handbook_satcom_iridium_beam_rst202_illustration_description, R.string.handbook_satcom_iridium_beam_rst202_intro,
        R.string.handbook_satcom_iridium_beam_rst202_scenarios, R.string.handbook_satcom_iridium_beam_rst202_frequencies,
        R.string.handbook_satcom_iridium_beam_rst202_advantages, R.string.handbook_satcom_iridium_beam_rst202_drawbacks,
        R.string.handbook_satcom_iridium_beam_rst202_pages, R.string.handbook_satcom_iridium_beam_rst202_wikipedia, SATCOM_IRIDIUM_BEAM_RST202_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_iridium_beam_rst202_caption),
    SATCOM_IRIDIUM_BEAM_RST702("satcom-iridium-beam-rst702", R.string.handbook_satcom_iridium_beam_rst702_title, R.string.handbook_special,
        R.string.handbook_satcom_iridium_beam_rst702_search, R.string.handbook_satcom_iridium_beam_rst702_summary,
        R.drawable.handbook_thumbnail_satcom_iridium_beam_rst702, R.drawable.handbook_satcom_iridium_beam_rst702_illustration,
        R.string.handbook_satcom_iridium_beam_rst702_illustration_description, R.string.handbook_satcom_iridium_beam_rst702_intro,
        R.string.handbook_satcom_iridium_beam_rst702_scenarios, R.string.handbook_satcom_iridium_beam_rst702_frequencies,
        R.string.handbook_satcom_iridium_beam_rst702_advantages, R.string.handbook_satcom_iridium_beam_rst702_drawbacks,
        R.string.handbook_satcom_iridium_beam_rst702_pages, R.string.handbook_satcom_iridium_beam_rst702_wikipedia, SATCOM_IRIDIUM_BEAM_RST702_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_iridium_beam_rst702_caption),
    SATCOM_INMARSAT_BEAM_ISD720("satcom-inmarsat-beam-isd720", R.string.handbook_satcom_inmarsat_beam_isd720_title, R.string.handbook_special,
        R.string.handbook_satcom_inmarsat_beam_isd720_search, R.string.handbook_satcom_inmarsat_beam_isd720_summary,
        R.drawable.handbook_thumbnail_satcom_inmarsat_beam_isd720, R.drawable.handbook_satcom_inmarsat_beam_isd720_illustration,
        R.string.handbook_satcom_inmarsat_beam_isd720_illustration_description, R.string.handbook_satcom_inmarsat_beam_isd720_intro,
        R.string.handbook_satcom_inmarsat_beam_isd720_scenarios, R.string.handbook_satcom_inmarsat_beam_isd720_frequencies,
        R.string.handbook_satcom_inmarsat_beam_isd720_advantages, R.string.handbook_satcom_inmarsat_beam_isd720_drawbacks,
        R.string.handbook_satcom_inmarsat_beam_isd720_pages, R.string.handbook_satcom_inmarsat_beam_isd720_wikipedia, SATCOM_INMARSAT_BEAM_ISD720_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_inmarsat_beam_isd720_caption),
    SATCOM_INMARSAT_BEAM_ISD710("satcom-inmarsat-beam-isd710", R.string.handbook_satcom_inmarsat_beam_isd710_title, R.string.handbook_special,
        R.string.handbook_satcom_inmarsat_beam_isd710_search, R.string.handbook_satcom_inmarsat_beam_isd710_summary,
        R.drawable.handbook_thumbnail_satcom_inmarsat_beam_isd710, R.drawable.handbook_satcom_inmarsat_beam_isd710_illustration,
        R.string.handbook_satcom_inmarsat_beam_isd710_illustration_description, R.string.handbook_satcom_inmarsat_beam_isd710_intro,
        R.string.handbook_satcom_inmarsat_beam_isd710_scenarios, R.string.handbook_satcom_inmarsat_beam_isd710_frequencies,
        R.string.handbook_satcom_inmarsat_beam_isd710_advantages, R.string.handbook_satcom_inmarsat_beam_isd710_drawbacks,
        R.string.handbook_satcom_inmarsat_beam_isd710_pages, R.string.handbook_satcom_inmarsat_beam_isd710_wikipedia, SATCOM_INMARSAT_BEAM_ISD710_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_inmarsat_beam_isd710_caption),
    SATCOM_INMARSAT_BEAM_ISD700("satcom-inmarsat-beam-isd700", R.string.handbook_satcom_inmarsat_beam_isd700_title, R.string.handbook_special,
        R.string.handbook_satcom_inmarsat_beam_isd700_search, R.string.handbook_satcom_inmarsat_beam_isd700_summary,
        R.drawable.handbook_thumbnail_satcom_inmarsat_beam_isd700, R.drawable.handbook_satcom_inmarsat_beam_isd700_illustration,
        R.string.handbook_satcom_inmarsat_beam_isd700_illustration_description, R.string.handbook_satcom_inmarsat_beam_isd700_intro,
        R.string.handbook_satcom_inmarsat_beam_isd700_scenarios, R.string.handbook_satcom_inmarsat_beam_isd700_frequencies,
        R.string.handbook_satcom_inmarsat_beam_isd700_advantages, R.string.handbook_satcom_inmarsat_beam_isd700_drawbacks,
        R.string.handbook_satcom_inmarsat_beam_isd700_pages, R.string.handbook_satcom_inmarsat_beam_isd700_wikipedia, SATCOM_INMARSAT_BEAM_ISD700_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_inmarsat_beam_isd700_caption),
    SATCOM_IRIDIUM_BEAM_RST740("satcom-iridium-beam-rst740", R.string.handbook_satcom_iridium_beam_rst740_title, R.string.handbook_special,
        R.string.handbook_satcom_iridium_beam_rst740_search, R.string.handbook_satcom_iridium_beam_rst740_summary,
        R.drawable.handbook_thumbnail_satcom_iridium_beam_rst740, R.drawable.handbook_satcom_iridium_beam_rst740_illustration,
        R.string.handbook_satcom_iridium_beam_rst740_illustration_description, R.string.handbook_satcom_iridium_beam_rst740_intro,
        R.string.handbook_satcom_iridium_beam_rst740_scenarios, R.string.handbook_satcom_iridium_beam_rst740_frequencies,
        R.string.handbook_satcom_iridium_beam_rst740_advantages, R.string.handbook_satcom_iridium_beam_rst740_drawbacks,
        R.string.handbook_satcom_iridium_beam_rst740_pages, R.string.handbook_satcom_iridium_beam_rst740_wikipedia, SATCOM_IRIDIUM_BEAM_RST740_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_iridium_beam_rst740_caption),
    SATCOM_IRIDIUM_AEROANTENNA_AT162173("satcom-iridium-aeroantenna-at1621-73", R.string.handbook_satcom_iridium_aeroantenna_at162173_title, R.string.handbook_special,
        R.string.handbook_satcom_iridium_aeroantenna_at162173_search, R.string.handbook_satcom_iridium_aeroantenna_at162173_summary,
        R.drawable.handbook_thumbnail_satcom_iridium_aeroantenna_at162173, R.drawable.handbook_satcom_iridium_aeroantenna_at162173_illustration,
        R.string.handbook_satcom_iridium_aeroantenna_at162173_illustration_description, R.string.handbook_satcom_iridium_aeroantenna_at162173_intro,
        R.string.handbook_satcom_iridium_aeroantenna_at162173_scenarios, R.string.handbook_satcom_iridium_aeroantenna_at162173_frequencies,
        R.string.handbook_satcom_iridium_aeroantenna_at162173_advantages, R.string.handbook_satcom_iridium_aeroantenna_at162173_drawbacks,
        R.string.handbook_satcom_iridium_aeroantenna_at162173_pages, R.string.handbook_satcom_iridium_aeroantenna_at162173_wikipedia, SATCOM_IRIDIUM_AEROANTENNA_AT162173_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_iridium_aeroantenna_at162173_caption),
    SATCOM_GPS_AEROANTENNA_AT1621262("satcom-gps-aeroantenna-at1621-262", R.string.handbook_satcom_gps_aeroantenna_at1621262_title, R.string.handbook_special,
        R.string.handbook_satcom_gps_aeroantenna_at1621262_search, R.string.handbook_satcom_gps_aeroantenna_at1621262_summary,
        R.drawable.handbook_thumbnail_satcom_gps_aeroantenna_at1621262, R.drawable.handbook_satcom_gps_aeroantenna_at1621262_illustration,
        R.string.handbook_satcom_gps_aeroantenna_at1621262_illustration_description, R.string.handbook_satcom_gps_aeroantenna_at1621262_intro,
        R.string.handbook_satcom_gps_aeroantenna_at1621262_scenarios, R.string.handbook_satcom_gps_aeroantenna_at1621262_frequencies,
        R.string.handbook_satcom_gps_aeroantenna_at1621262_advantages, R.string.handbook_satcom_gps_aeroantenna_at1621262_drawbacks,
        R.string.handbook_satcom_gps_aeroantenna_at1621262_pages, R.string.handbook_satcom_gps_aeroantenna_at1621262_wikipedia, SATCOM_GPS_AEROANTENNA_AT1621262_WIKIPEDIA,
        artworkCaption = R.string.handbook_satcom_gps_aeroantenna_at1621262_caption),
    AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123("aircraft-iridium-aeroantenna-at1621-23", R.string.handbook_aircraft_iridium_aeroantenna_at162123_title, R.string.handbook_special,
        R.string.handbook_aircraft_iridium_aeroantenna_at162123_search, R.string.handbook_aircraft_iridium_aeroantenna_at162123_summary,
        R.drawable.handbook_thumbnail_aircraft_iridium_aeroantenna_at162123, R.drawable.handbook_aircraft_iridium_aeroantenna_at162123_illustration,
        R.string.handbook_aircraft_iridium_aeroantenna_at162123_illustration_description, R.string.handbook_aircraft_iridium_aeroantenna_at162123_intro,
        R.string.handbook_aircraft_iridium_aeroantenna_at162123_scenarios, R.string.handbook_aircraft_iridium_aeroantenna_at162123_frequencies,
        R.string.handbook_aircraft_iridium_aeroantenna_at162123_advantages, R.string.handbook_aircraft_iridium_aeroantenna_at162123_drawbacks,
        R.string.handbook_aircraft_iridium_aeroantenna_at162123_pages, R.string.handbook_aircraft_iridium_aeroantenna_at162123_wikipedia, AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_iridium_aeroantenna_at162123_caption),
    AIRCRAFT_INMARSAT_AEROANTENNA_AT159513("aircraft-inmarsat-aeroantenna-at1595-13", R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_title, R.string.handbook_special,
        R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_search, R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_summary,
        R.drawable.handbook_thumbnail_aircraft_inmarsat_aeroantenna_at159513, R.drawable.handbook_aircraft_inmarsat_aeroantenna_at159513_illustration,
        R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_illustration_description, R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_intro,
        R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_scenarios, R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_frequencies,
        R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_advantages, R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_drawbacks,
        R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_pages, R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_wikipedia, AIRCRAFT_INMARSAT_AEROANTENNA_AT159513_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_caption),
    AIRCRAFT_SATCOM_SENSOR_S658282101("aircraft-satcom-sensor-s65-8282-101", R.string.handbook_aircraft_satcom_sensor_s658282101_title, R.string.handbook_special,
        R.string.handbook_aircraft_satcom_sensor_s658282101_search, R.string.handbook_aircraft_satcom_sensor_s658282101_summary,
        R.drawable.handbook_thumbnail_aircraft_satcom_sensor_s658282101, R.drawable.handbook_aircraft_satcom_sensor_s658282101_illustration,
        R.string.handbook_aircraft_satcom_sensor_s658282101_illustration_description, R.string.handbook_aircraft_satcom_sensor_s658282101_intro,
        R.string.handbook_aircraft_satcom_sensor_s658282101_scenarios, R.string.handbook_aircraft_satcom_sensor_s658282101_frequencies,
        R.string.handbook_aircraft_satcom_sensor_s658282101_advantages, R.string.handbook_aircraft_satcom_sensor_s658282101_drawbacks,
        R.string.handbook_aircraft_satcom_sensor_s658282101_pages, R.string.handbook_aircraft_satcom_sensor_s658282101_wikipedia, AIRCRAFT_SATCOM_SENSOR_S658282101_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_satcom_sensor_s658282101_caption),
    AIRCRAFT_INMARSAT_HONEYWELL_AMT1800("aircraft-inmarsat-honeywell-amt1800", R.string.handbook_aircraft_inmarsat_honeywell_amt1800_title, R.string.handbook_special,
        R.string.handbook_aircraft_inmarsat_honeywell_amt1800_search, R.string.handbook_aircraft_inmarsat_honeywell_amt1800_summary,
        R.drawable.handbook_thumbnail_aircraft_inmarsat_honeywell_amt1800, R.drawable.handbook_aircraft_inmarsat_honeywell_amt1800_illustration,
        R.string.handbook_aircraft_inmarsat_honeywell_amt1800_illustration_description, R.string.handbook_aircraft_inmarsat_honeywell_amt1800_intro,
        R.string.handbook_aircraft_inmarsat_honeywell_amt1800_scenarios, R.string.handbook_aircraft_inmarsat_honeywell_amt1800_frequencies,
        R.string.handbook_aircraft_inmarsat_honeywell_amt1800_advantages, R.string.handbook_aircraft_inmarsat_honeywell_amt1800_drawbacks,
        R.string.handbook_aircraft_inmarsat_honeywell_amt1800_pages, R.string.handbook_aircraft_inmarsat_honeywell_amt1800_wikipedia, AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_inmarsat_honeywell_amt1800_caption),
    AIRCRAFT_INMARSAT_HONEYWELL_AMT700("aircraft-inmarsat-honeywell-amt700", R.string.handbook_aircraft_inmarsat_honeywell_amt700_title, R.string.handbook_special,
        R.string.handbook_aircraft_inmarsat_honeywell_amt700_search, R.string.handbook_aircraft_inmarsat_honeywell_amt700_summary,
        R.drawable.handbook_thumbnail_aircraft_inmarsat_honeywell_amt700, R.drawable.handbook_aircraft_inmarsat_honeywell_amt700_illustration,
        R.string.handbook_aircraft_inmarsat_honeywell_amt700_illustration_description, R.string.handbook_aircraft_inmarsat_honeywell_amt700_intro,
        R.string.handbook_aircraft_inmarsat_honeywell_amt700_scenarios, R.string.handbook_aircraft_inmarsat_honeywell_amt700_frequencies,
        R.string.handbook_aircraft_inmarsat_honeywell_amt700_advantages, R.string.handbook_aircraft_inmarsat_honeywell_amt700_drawbacks,
        R.string.handbook_aircraft_inmarsat_honeywell_amt700_pages, R.string.handbook_aircraft_inmarsat_honeywell_amt700_wikipedia, AIRCRAFT_INMARSAT_HONEYWELL_AMT700_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_inmarsat_honeywell_amt700_caption),
    AIRCRAFT_INMARSAT_HONEYWELL_AMT3800("aircraft-inmarsat-honeywell-amt3800", R.string.handbook_aircraft_inmarsat_honeywell_amt3800_title, R.string.handbook_special,
        R.string.handbook_aircraft_inmarsat_honeywell_amt3800_search, R.string.handbook_aircraft_inmarsat_honeywell_amt3800_summary,
        R.drawable.handbook_thumbnail_aircraft_inmarsat_honeywell_amt3800, R.drawable.handbook_aircraft_inmarsat_honeywell_amt3800_illustration,
        R.string.handbook_aircraft_inmarsat_honeywell_amt3800_illustration_description, R.string.handbook_aircraft_inmarsat_honeywell_amt3800_intro,
        R.string.handbook_aircraft_inmarsat_honeywell_amt3800_scenarios, R.string.handbook_aircraft_inmarsat_honeywell_amt3800_frequencies,
        R.string.handbook_aircraft_inmarsat_honeywell_amt3800_advantages, R.string.handbook_aircraft_inmarsat_honeywell_amt3800_drawbacks,
        R.string.handbook_aircraft_inmarsat_honeywell_amt3800_pages, R.string.handbook_aircraft_inmarsat_honeywell_amt3800_wikipedia, AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_inmarsat_honeywell_amt3800_caption),
    AIRCRAFT_ADSB_RAMI_AV74("aircraft-adsb-rami-av74", R.string.handbook_aircraft_adsb_rami_av74_title, R.string.handbook_special,
        R.string.handbook_aircraft_adsb_rami_av74_search, R.string.handbook_aircraft_adsb_rami_av74_summary,
        R.drawable.handbook_thumbnail_aircraft_adsb_rami_av74, R.drawable.handbook_aircraft_adsb_rami_av74_illustration,
        R.string.handbook_aircraft_adsb_rami_av74_illustration_description, R.string.handbook_aircraft_adsb_rami_av74_intro,
        R.string.handbook_aircraft_adsb_rami_av74_scenarios, R.string.handbook_aircraft_adsb_rami_av74_frequencies,
        R.string.handbook_aircraft_adsb_rami_av74_advantages, R.string.handbook_aircraft_adsb_rami_av74_drawbacks,
        R.string.handbook_aircraft_adsb_rami_av74_pages, R.string.handbook_aircraft_adsb_rami_av74_wikipedia, AIRCRAFT_ADSB_RAMI_AV74_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_adsb_rami_av74_caption),
    AIRCRAFT_STORMSCOPE_NY163("aircraft-stormscope-ny163", R.string.handbook_aircraft_stormscope_ny163_title, R.string.handbook_special,
        R.string.handbook_aircraft_stormscope_ny163_search, R.string.handbook_aircraft_stormscope_ny163_summary,
        R.drawable.handbook_thumbnail_aircraft_stormscope_ny163, R.drawable.handbook_aircraft_stormscope_ny163_illustration,
        R.string.handbook_aircraft_stormscope_ny163_illustration_description, R.string.handbook_aircraft_stormscope_ny163_intro,
        R.string.handbook_aircraft_stormscope_ny163_scenarios, R.string.handbook_aircraft_stormscope_ny163_frequencies,
        R.string.handbook_aircraft_stormscope_ny163_advantages, R.string.handbook_aircraft_stormscope_ny163_drawbacks,
        R.string.handbook_aircraft_stormscope_ny163_pages, R.string.handbook_aircraft_stormscope_ny163_wikipedia, AIRCRAFT_STORMSCOPE_NY163_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_stormscope_ny163_caption),
    AIRCRAFT_GPS_GARMIN_GA35("aircraft-gps-garmin-ga35", R.string.handbook_aircraft_gps_garmin_ga35_title, R.string.handbook_special,
        R.string.handbook_aircraft_gps_garmin_ga35_search, R.string.handbook_aircraft_gps_garmin_ga35_summary,
        R.drawable.handbook_thumbnail_aircraft_gps_garmin_ga35, R.drawable.handbook_aircraft_gps_garmin_ga35_illustration,
        R.string.handbook_aircraft_gps_garmin_ga35_illustration_description, R.string.handbook_aircraft_gps_garmin_ga35_intro,
        R.string.handbook_aircraft_gps_garmin_ga35_scenarios, R.string.handbook_aircraft_gps_garmin_ga35_frequencies,
        R.string.handbook_aircraft_gps_garmin_ga35_advantages, R.string.handbook_aircraft_gps_garmin_ga35_drawbacks,
        R.string.handbook_aircraft_gps_garmin_ga35_pages, R.string.handbook_aircraft_gps_garmin_ga35_wikipedia, AIRCRAFT_GPS_GARMIN_GA35_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_gps_garmin_ga35_caption),
    AIRCRAFT_IRIDIUM_COMANT_CI490("aircraft-iridium-comant-ci490", R.string.handbook_aircraft_iridium_comant_ci490_title, R.string.handbook_special,
        R.string.handbook_aircraft_iridium_comant_ci490_search, R.string.handbook_aircraft_iridium_comant_ci490_summary,
        R.drawable.handbook_thumbnail_aircraft_iridium_comant_ci490, R.drawable.handbook_aircraft_iridium_comant_ci490_illustration,
        R.string.handbook_aircraft_iridium_comant_ci490_illustration_description, R.string.handbook_aircraft_iridium_comant_ci490_intro,
        R.string.handbook_aircraft_iridium_comant_ci490_scenarios, R.string.handbook_aircraft_iridium_comant_ci490_frequencies,
        R.string.handbook_aircraft_iridium_comant_ci490_advantages, R.string.handbook_aircraft_iridium_comant_ci490_drawbacks,
        R.string.handbook_aircraft_iridium_comant_ci490_pages, R.string.handbook_aircraft_iridium_comant_ci490_wikipedia, AIRCRAFT_IRIDIUM_COMANT_CI490_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_iridium_comant_ci490_caption),
    AIRCRAFT_ELT_ARTEX_110773("aircraft-elt-artex-110773", R.string.handbook_aircraft_elt_artex_110773_title, R.string.handbook_special,
        R.string.handbook_aircraft_elt_artex_110773_search, R.string.handbook_aircraft_elt_artex_110773_summary,
        R.drawable.handbook_thumbnail_aircraft_elt_artex_110773, R.drawable.handbook_aircraft_elt_artex_110773_illustration,
        R.string.handbook_aircraft_elt_artex_110773_illustration_description, R.string.handbook_aircraft_elt_artex_110773_intro,
        R.string.handbook_aircraft_elt_artex_110773_scenarios, R.string.handbook_aircraft_elt_artex_110773_frequencies,
        R.string.handbook_aircraft_elt_artex_110773_advantages, R.string.handbook_aircraft_elt_artex_110773_drawbacks,
        R.string.handbook_aircraft_elt_artex_110773_pages, R.string.handbook_aircraft_elt_artex_110773_wikipedia, AIRCRAFT_ELT_ARTEX_110773_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_elt_artex_110773_caption),
    AIRCRAFT_TCAS_ANT67A("aircraft-tcas-ant67a", R.string.handbook_aircraft_tcas_ant67a_title, R.string.handbook_special,
        R.string.handbook_aircraft_tcas_ant67a_search, R.string.handbook_aircraft_tcas_ant67a_summary,
        R.drawable.handbook_thumbnail_aircraft_tcas_ant67a, R.drawable.handbook_aircraft_tcas_ant67a_illustration,
        R.string.handbook_aircraft_tcas_ant67a_illustration_description, R.string.handbook_aircraft_tcas_ant67a_intro,
        R.string.handbook_aircraft_tcas_ant67a_scenarios, R.string.handbook_aircraft_tcas_ant67a_frequencies,
        R.string.handbook_aircraft_tcas_ant67a_advantages, R.string.handbook_aircraft_tcas_ant67a_drawbacks,
        R.string.handbook_aircraft_tcas_ant67a_pages, R.string.handbook_aircraft_tcas_ant67a_wikipedia, AIRCRAFT_TCAS_ANT67A_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_tcas_ant67a_caption),
    AIRCRAFT_WEATHER_RADAR_GWX75("aircraft-weather-radar-gwx75", R.string.handbook_aircraft_weather_radar_gwx75_title, R.string.handbook_special,
        R.string.handbook_aircraft_weather_radar_gwx75_search, R.string.handbook_aircraft_weather_radar_gwx75_summary,
        R.drawable.handbook_thumbnail_aircraft_weather_radar_gwx75, R.drawable.handbook_aircraft_weather_radar_gwx75_illustration,
        R.string.handbook_aircraft_weather_radar_gwx75_illustration_description, R.string.handbook_aircraft_weather_radar_gwx75_intro,
        R.string.handbook_aircraft_weather_radar_gwx75_scenarios, R.string.handbook_aircraft_weather_radar_gwx75_frequencies,
        R.string.handbook_aircraft_weather_radar_gwx75_advantages, R.string.handbook_aircraft_weather_radar_gwx75_drawbacks,
        R.string.handbook_aircraft_weather_radar_gwx75_pages, R.string.handbook_aircraft_weather_radar_gwx75_wikipedia, AIRCRAFT_WEATHER_RADAR_GWX75_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_weather_radar_gwx75_caption),
    AIRCRAFT_RADIO_ALTIMETER_ANTENNAS("aircraft-radio-altimeter-antennas", R.string.handbook_aircraft_radio_altimeter_antennas_title, R.string.handbook_special,
        R.string.handbook_aircraft_radio_altimeter_antennas_search, R.string.handbook_aircraft_radio_altimeter_antennas_summary,
        R.drawable.handbook_thumbnail_aircraft_radio_altimeter_antennas, R.drawable.handbook_aircraft_radio_altimeter_antennas_illustration,
        R.string.handbook_aircraft_radio_altimeter_antennas_illustration_description, R.string.handbook_aircraft_radio_altimeter_antennas_intro,
        R.string.handbook_aircraft_radio_altimeter_antennas_scenarios, R.string.handbook_aircraft_radio_altimeter_antennas_frequencies,
        R.string.handbook_aircraft_radio_altimeter_antennas_advantages, R.string.handbook_aircraft_radio_altimeter_antennas_drawbacks,
        R.string.handbook_aircraft_radio_altimeter_antennas_pages, R.string.handbook_aircraft_radio_altimeter_antennas_wikipedia, AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_radio_altimeter_antennas_caption),
    AIRCRAFT_HF_FIN_A330("aircraft-hf-fin-a330", R.string.handbook_aircraft_hf_fin_a330_title, R.string.handbook_special,
        R.string.handbook_aircraft_hf_fin_a330_search, R.string.handbook_aircraft_hf_fin_a330_summary,
        R.drawable.handbook_thumbnail_aircraft_hf_fin_a330, R.drawable.handbook_aircraft_hf_fin_a330_illustration,
        R.string.handbook_aircraft_hf_fin_a330_illustration_description, R.string.handbook_aircraft_hf_fin_a330_intro,
        R.string.handbook_aircraft_hf_fin_a330_scenarios, R.string.handbook_aircraft_hf_fin_a330_frequencies,
        R.string.handbook_aircraft_hf_fin_a330_advantages, R.string.handbook_aircraft_hf_fin_a330_drawbacks,
        R.string.handbook_aircraft_hf_fin_a330_pages, R.string.handbook_aircraft_hf_fin_a330_wikipedia, AIRCRAFT_HF_FIN_A330_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_hf_fin_a330_caption),
    AIRCRAFT_HF_TAILCONE_DC9("aircraft-hf-tailcone-dc9", R.string.handbook_aircraft_hf_tailcone_dc9_title, R.string.handbook_special,
        R.string.handbook_aircraft_hf_tailcone_dc9_search, R.string.handbook_aircraft_hf_tailcone_dc9_summary,
        R.drawable.handbook_thumbnail_aircraft_hf_tailcone_dc9, R.drawable.handbook_aircraft_hf_tailcone_dc9_illustration,
        R.string.handbook_aircraft_hf_tailcone_dc9_illustration_description, R.string.handbook_aircraft_hf_tailcone_dc9_intro,
        R.string.handbook_aircraft_hf_tailcone_dc9_scenarios, R.string.handbook_aircraft_hf_tailcone_dc9_frequencies,
        R.string.handbook_aircraft_hf_tailcone_dc9_advantages, R.string.handbook_aircraft_hf_tailcone_dc9_drawbacks,
        R.string.handbook_aircraft_hf_tailcone_dc9_pages, R.string.handbook_aircraft_hf_tailcone_dc9_wikipedia, AIRCRAFT_HF_TAILCONE_DC9_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_hf_tailcone_dc9_caption),
    AIRCRAFT_HF_PROBE_747("aircraft-hf-probe-747", R.string.handbook_aircraft_hf_probe_747_title, R.string.handbook_special,
        R.string.handbook_aircraft_hf_probe_747_search, R.string.handbook_aircraft_hf_probe_747_summary,
        R.drawable.handbook_thumbnail_aircraft_hf_probe_747, R.drawable.handbook_aircraft_hf_probe_747_illustration,
        R.string.handbook_aircraft_hf_probe_747_illustration_description, R.string.handbook_aircraft_hf_probe_747_intro,
        R.string.handbook_aircraft_hf_probe_747_scenarios, R.string.handbook_aircraft_hf_probe_747_frequencies,
        R.string.handbook_aircraft_hf_probe_747_advantages, R.string.handbook_aircraft_hf_probe_747_drawbacks,
        R.string.handbook_aircraft_hf_probe_747_pages, R.string.handbook_aircraft_hf_probe_747_wikipedia, AIRCRAFT_HF_PROBE_747_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_hf_probe_747_caption),
    AIRCRAFT_LORAN_A_TRAILING_WIRE("aircraft-loran-a-trailing-wire", R.string.handbook_aircraft_loran_a_trailing_wire_title, R.string.handbook_special,
        R.string.handbook_aircraft_loran_a_trailing_wire_search, R.string.handbook_aircraft_loran_a_trailing_wire_summary,
        R.drawable.handbook_thumbnail_aircraft_loran_a_trailing_wire, R.drawable.handbook_aircraft_loran_a_trailing_wire_illustration,
        R.string.handbook_aircraft_loran_a_trailing_wire_illustration_description, R.string.handbook_aircraft_loran_a_trailing_wire_intro,
        R.string.handbook_aircraft_loran_a_trailing_wire_scenarios, R.string.handbook_aircraft_loran_a_trailing_wire_frequencies,
        R.string.handbook_aircraft_loran_a_trailing_wire_advantages, R.string.handbook_aircraft_loran_a_trailing_wire_drawbacks,
        R.string.handbook_aircraft_loran_a_trailing_wire_pages, R.string.handbook_aircraft_loran_a_trailing_wire_wikipedia, AIRCRAFT_LORAN_A_TRAILING_WIRE_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_loran_a_trailing_wire_caption),
    AIRCRAFT_OMEGA_WING_LOOPS("aircraft-omega-wing-loops", R.string.handbook_aircraft_omega_wing_loops_title, R.string.handbook_special,
        R.string.handbook_aircraft_omega_wing_loops_search, R.string.handbook_aircraft_omega_wing_loops_summary,
        R.drawable.handbook_thumbnail_aircraft_omega_wing_loops, R.drawable.handbook_aircraft_omega_wing_loops_illustration,
        R.string.handbook_aircraft_omega_wing_loops_illustration_description, R.string.handbook_aircraft_omega_wing_loops_intro,
        R.string.handbook_aircraft_omega_wing_loops_scenarios, R.string.handbook_aircraft_omega_wing_loops_frequencies,
        R.string.handbook_aircraft_omega_wing_loops_advantages, R.string.handbook_aircraft_omega_wing_loops_drawbacks,
        R.string.handbook_aircraft_omega_wing_loops_pages, R.string.handbook_aircraft_omega_wing_loops_wikipedia, AIRCRAFT_OMEGA_WING_LOOPS_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_omega_wing_loops_caption),
    AIRCRAFT_LORAN_A_TAIL_CAP("aircraft-loran-a-tail-cap", R.string.handbook_aircraft_loran_a_tail_cap_title, R.string.handbook_special,
        R.string.handbook_aircraft_loran_a_tail_cap_search, R.string.handbook_aircraft_loran_a_tail_cap_summary,
        R.drawable.handbook_thumbnail_aircraft_loran_a_tail_cap, R.drawable.handbook_aircraft_loran_a_tail_cap_illustration,
        R.string.handbook_aircraft_loran_a_tail_cap_illustration_description, R.string.handbook_aircraft_loran_a_tail_cap_intro,
        R.string.handbook_aircraft_loran_a_tail_cap_scenarios, R.string.handbook_aircraft_loran_a_tail_cap_frequencies,
        R.string.handbook_aircraft_loran_a_tail_cap_advantages, R.string.handbook_aircraft_loran_a_tail_cap_drawbacks,
        R.string.handbook_aircraft_loran_a_tail_cap_pages, R.string.handbook_aircraft_loran_a_tail_cap_wikipedia, AIRCRAFT_LORAN_A_TAIL_CAP_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_loran_a_tail_cap_caption),
    AIRCRAFT_OMEGA_VLF_WHIP("aircraft-omega-vlf-whip", R.string.handbook_aircraft_omega_vlf_whip_title, R.string.handbook_special,
        R.string.handbook_aircraft_omega_vlf_whip_search, R.string.handbook_aircraft_omega_vlf_whip_summary,
        R.drawable.handbook_thumbnail_aircraft_omega_vlf_whip, R.drawable.handbook_aircraft_omega_vlf_whip_illustration,
        R.string.handbook_aircraft_omega_vlf_whip_illustration_description, R.string.handbook_aircraft_omega_vlf_whip_intro,
        R.string.handbook_aircraft_omega_vlf_whip_scenarios, R.string.handbook_aircraft_omega_vlf_whip_frequencies,
        R.string.handbook_aircraft_omega_vlf_whip_advantages, R.string.handbook_aircraft_omega_vlf_whip_drawbacks,
        R.string.handbook_aircraft_omega_vlf_whip_pages, R.string.handbook_aircraft_omega_vlf_whip_wikipedia, AIRCRAFT_OMEGA_VLF_WHIP_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_omega_vlf_whip_caption),
    AIRCRAFT_VHF_COM_SLOT("aircraft-vhf-com-slot", R.string.handbook_aircraft_vhf_com_slot_title, R.string.handbook_special,
        R.string.handbook_aircraft_vhf_com_slot_search, R.string.handbook_aircraft_vhf_com_slot_summary,
        R.drawable.handbook_thumbnail_aircraft_vhf_com_slot, R.drawable.handbook_aircraft_vhf_com_slot_illustration,
        R.string.handbook_aircraft_vhf_com_slot_illustration_description, R.string.handbook_aircraft_vhf_com_slot_intro,
        R.string.handbook_aircraft_vhf_com_slot_scenarios, R.string.handbook_aircraft_vhf_com_slot_frequencies,
        R.string.handbook_aircraft_vhf_com_slot_advantages, R.string.handbook_aircraft_vhf_com_slot_drawbacks,
        R.string.handbook_aircraft_vhf_com_slot_pages, R.string.handbook_aircraft_vhf_com_slot_wikipedia, AIRCRAFT_VHF_COM_SLOT_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_vhf_com_slot_caption),
    AIRCRAFT_ADF_CROSSED_LOOP("aircraft-adf-crossed-loop", R.string.handbook_aircraft_adf_crossed_loop_title, R.string.handbook_special,
        R.string.handbook_aircraft_adf_crossed_loop_search, R.string.handbook_aircraft_adf_crossed_loop_summary,
        R.drawable.handbook_thumbnail_aircraft_adf_crossed_loop, R.drawable.handbook_aircraft_adf_crossed_loop_illustration,
        R.string.handbook_aircraft_adf_crossed_loop_illustration_description, R.string.handbook_aircraft_adf_crossed_loop_intro,
        R.string.handbook_aircraft_adf_crossed_loop_scenarios, R.string.handbook_aircraft_adf_crossed_loop_frequencies,
        R.string.handbook_aircraft_adf_crossed_loop_advantages, R.string.handbook_aircraft_adf_crossed_loop_drawbacks,
        R.string.handbook_aircraft_adf_crossed_loop_pages, R.string.handbook_aircraft_adf_crossed_loop_wikipedia, AIRCRAFT_ADF_CROSSED_LOOP_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_adf_crossed_loop_caption),
    AIRCRAFT_HF_WIRE("aircraft-hf-wire", R.string.handbook_aircraft_hf_wire_title, R.string.handbook_special,
        R.string.handbook_aircraft_hf_wire_search, R.string.handbook_aircraft_hf_wire_summary,
        R.drawable.handbook_thumbnail_aircraft_hf_wire, R.drawable.handbook_aircraft_hf_wire_illustration,
        R.string.handbook_aircraft_hf_wire_illustration_description, R.string.handbook_aircraft_hf_wire_intro,
        R.string.handbook_aircraft_hf_wire_scenarios, R.string.handbook_aircraft_hf_wire_frequencies,
        R.string.handbook_aircraft_hf_wire_advantages, R.string.handbook_aircraft_hf_wire_drawbacks,
        R.string.handbook_aircraft_hf_wire_pages, R.string.handbook_aircraft_hf_wire_wikipedia, AIRCRAFT_HF_WIRE_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_hf_wire_caption),
    AIRCRAFT_COMBINED_COM_VOR("aircraft-combined-com-vor", R.string.handbook_aircraft_combined_com_vor_title, R.string.handbook_special,
        R.string.handbook_aircraft_combined_com_vor_search, R.string.handbook_aircraft_combined_com_vor_summary,
        R.drawable.handbook_thumbnail_aircraft_combined_com_vor, R.drawable.handbook_aircraft_combined_com_vor_illustration,
        R.string.handbook_aircraft_combined_com_vor_illustration_description, R.string.handbook_aircraft_combined_com_vor_intro,
        R.string.handbook_aircraft_combined_com_vor_scenarios, R.string.handbook_aircraft_combined_com_vor_frequencies,
        R.string.handbook_aircraft_combined_com_vor_advantages, R.string.handbook_aircraft_combined_com_vor_drawbacks,
        R.string.handbook_aircraft_combined_com_vor_pages, R.string.handbook_aircraft_combined_com_vor_wikipedia, AIRCRAFT_COMBINED_COM_VOR_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_combined_com_vor_caption),
    AIRCRAFT_SSR_ANNULAR_SLOT("aircraft-ssr-annular-slot", R.string.handbook_aircraft_ssr_annular_slot_title, R.string.handbook_special,
        R.string.handbook_aircraft_ssr_annular_slot_search, R.string.handbook_aircraft_ssr_annular_slot_summary,
        R.drawable.handbook_thumbnail_aircraft_ssr_annular_slot, R.drawable.handbook_aircraft_ssr_annular_slot_illustration,
        R.string.handbook_aircraft_ssr_annular_slot_illustration_description, R.string.handbook_aircraft_ssr_annular_slot_intro,
        R.string.handbook_aircraft_ssr_annular_slot_scenarios, R.string.handbook_aircraft_ssr_annular_slot_frequencies,
        R.string.handbook_aircraft_ssr_annular_slot_advantages, R.string.handbook_aircraft_ssr_annular_slot_drawbacks,
        R.string.handbook_aircraft_ssr_annular_slot_pages, R.string.handbook_aircraft_ssr_annular_slot_wikipedia, AIRCRAFT_SSR_ANNULAR_SLOT_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_ssr_annular_slot_caption),
    AIRCRAFT_SSR_TRANSPONDER_ROD("aircraft-ssr-transponder-rod", R.string.handbook_aircraft_ssr_transponder_rod_title, R.string.handbook_special,
        R.string.handbook_aircraft_ssr_transponder_rod_search, R.string.handbook_aircraft_ssr_transponder_rod_summary,
        R.drawable.handbook_thumbnail_aircraft_ssr_transponder_rod, R.drawable.handbook_aircraft_ssr_transponder_rod_illustration,
        R.string.handbook_aircraft_ssr_transponder_rod_illustration_description, R.string.handbook_aircraft_ssr_transponder_rod_intro,
        R.string.handbook_aircraft_ssr_transponder_rod_scenarios, R.string.handbook_aircraft_ssr_transponder_rod_frequencies,
        R.string.handbook_aircraft_ssr_transponder_rod_advantages, R.string.handbook_aircraft_ssr_transponder_rod_drawbacks,
        R.string.handbook_aircraft_ssr_transponder_rod_pages, R.string.handbook_aircraft_ssr_transponder_rod_wikipedia, AIRCRAFT_SSR_TRANSPONDER_ROD_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_ssr_transponder_rod_caption),
    AIRCRAFT_DME_BLADE("aircraft-dme-blade", R.string.handbook_aircraft_dme_blade_title, R.string.handbook_special,
        R.string.handbook_aircraft_dme_blade_search, R.string.handbook_aircraft_dme_blade_summary,
        R.drawable.handbook_thumbnail_aircraft_dme_blade, R.drawable.handbook_aircraft_dme_blade_illustration,
        R.string.handbook_aircraft_dme_blade_illustration_description, R.string.handbook_aircraft_dme_blade_intro,
        R.string.handbook_aircraft_dme_blade_scenarios, R.string.handbook_aircraft_dme_blade_frequencies,
        R.string.handbook_aircraft_dme_blade_advantages, R.string.handbook_aircraft_dme_blade_drawbacks,
        R.string.handbook_aircraft_dme_blade_pages, R.string.handbook_aircraft_dme_blade_wikipedia, AIRCRAFT_DME_BLADE_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_dme_blade_caption),
    AIRCRAFT_ILS_GLIDE_SLOPE("aircraft-ils-glide-slope", R.string.handbook_aircraft_ils_glide_slope_title, R.string.handbook_special,
        R.string.handbook_aircraft_ils_glide_slope_search, R.string.handbook_aircraft_ils_glide_slope_summary,
        R.drawable.handbook_thumbnail_aircraft_ils_glide_slope, R.drawable.handbook_aircraft_ils_glide_slope_illustration,
        R.string.handbook_aircraft_ils_glide_slope_illustration_description, R.string.handbook_aircraft_ils_glide_slope_intro,
        R.string.handbook_aircraft_ils_glide_slope_scenarios, R.string.handbook_aircraft_ils_glide_slope_frequencies,
        R.string.handbook_aircraft_ils_glide_slope_advantages, R.string.handbook_aircraft_ils_glide_slope_drawbacks,
        R.string.handbook_aircraft_ils_glide_slope_pages, R.string.handbook_aircraft_ils_glide_slope_wikipedia, AIRCRAFT_ILS_GLIDE_SLOPE_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_ils_glide_slope_caption),
    AIRCRAFT_ILS_MARKER("aircraft-ils-marker", R.string.handbook_aircraft_ils_marker_title, R.string.handbook_special,
        R.string.handbook_aircraft_ils_marker_search, R.string.handbook_aircraft_ils_marker_summary,
        R.drawable.handbook_thumbnail_aircraft_ils_marker, R.drawable.handbook_aircraft_ils_marker_illustration,
        R.string.handbook_aircraft_ils_marker_illustration_description, R.string.handbook_aircraft_ils_marker_intro,
        R.string.handbook_aircraft_ils_marker_scenarios, R.string.handbook_aircraft_ils_marker_frequencies,
        R.string.handbook_aircraft_ils_marker_advantages, R.string.handbook_aircraft_ils_marker_drawbacks,
        R.string.handbook_aircraft_ils_marker_pages, R.string.handbook_aircraft_ils_marker_wikipedia, AIRCRAFT_ILS_MARKER_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_ils_marker_caption),
    AIRCRAFT_VOR_LOC("aircraft-vor-loc", R.string.handbook_aircraft_vor_loc_title, R.string.handbook_special,
        R.string.handbook_aircraft_vor_loc_search, R.string.handbook_aircraft_vor_loc_summary,
        R.drawable.handbook_thumbnail_aircraft_vor_loc, R.drawable.handbook_aircraft_vor_loc_illustration,
        R.string.handbook_aircraft_vor_loc_illustration_description, R.string.handbook_aircraft_vor_loc_intro,
        R.string.handbook_aircraft_vor_loc_scenarios, R.string.handbook_aircraft_vor_loc_frequencies,
        R.string.handbook_aircraft_vor_loc_advantages, R.string.handbook_aircraft_vor_loc_drawbacks,
        R.string.handbook_aircraft_vor_loc_pages, R.string.handbook_aircraft_vor_loc_wikipedia, AIRCRAFT_VOR_LOC_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_vor_loc_caption),
    AIRCRAFT_VHF_COM_BLADE("aircraft-vhf-com-blade", R.string.handbook_aircraft_vhf_com_blade_title, R.string.handbook_special,
        R.string.handbook_aircraft_vhf_com_blade_search, R.string.handbook_aircraft_vhf_com_blade_summary,
        R.drawable.handbook_thumbnail_aircraft_vhf_com_blade, R.drawable.handbook_aircraft_vhf_com_blade_illustration,
        R.string.handbook_aircraft_vhf_com_blade_illustration_description, R.string.handbook_aircraft_vhf_com_blade_intro,
        R.string.handbook_aircraft_vhf_com_blade_scenarios, R.string.handbook_aircraft_vhf_com_blade_frequencies,
        R.string.handbook_aircraft_vhf_com_blade_advantages, R.string.handbook_aircraft_vhf_com_blade_drawbacks,
        R.string.handbook_aircraft_vhf_com_blade_pages, R.string.handbook_aircraft_vhf_com_blade_wikipedia, AIRCRAFT_VHF_COM_BLADE_WIKIPEDIA,
        artworkCaption = R.string.handbook_aircraft_vhf_com_blade_caption),
    GPS_L1_QUADRIFILAR("gps-l1-quadrifilar", R.string.handbook_gps_l1_quadrifilar_title, R.string.handbook_special,
        R.string.handbook_gps_l1_quadrifilar_search, R.string.handbook_gps_l1_quadrifilar_summary,
        R.drawable.handbook_thumbnail_gps_l1_quadrifilar, R.drawable.handbook_gps_l1_quadrifilar_illustration,
        R.string.handbook_gps_l1_quadrifilar_illustration_description, R.string.handbook_gps_l1_quadrifilar_intro,
        R.string.handbook_gps_l1_quadrifilar_scenarios, R.string.handbook_gps_l1_quadrifilar_frequencies,
        R.string.handbook_gps_l1_quadrifilar_advantages, R.string.handbook_gps_l1_quadrifilar_drawbacks,
        R.string.handbook_gps_l1_quadrifilar_pages, R.string.handbook_gps_l1_quadrifilar_wikipedia, GPS_L1_QUADRIFILAR_WIKIPEDIA,
        artworkCaption = R.string.handbook_gps_l1_quadrifilar_caption),
    DOPPLER_DF_ARRAY("doppler-df-array", R.string.handbook_doppler_df_array_title, R.string.handbook_special,
        R.string.handbook_doppler_df_array_search, R.string.handbook_doppler_df_array_summary,
        R.drawable.handbook_thumbnail_doppler_df_array, R.drawable.handbook_doppler_df_array_illustration,
        R.string.handbook_doppler_df_array_illustration_description, R.string.handbook_doppler_df_array_intro,
        R.string.handbook_doppler_df_array_scenarios, R.string.handbook_doppler_df_array_frequencies,
        R.string.handbook_doppler_df_array_advantages, R.string.handbook_doppler_df_array_drawbacks,
        R.string.handbook_doppler_df_array_pages, R.string.handbook_doppler_df_array_wikipedia, DOPPLER_DF_ARRAY_WIKIPEDIA,
        artworkCaption = R.string.handbook_doppler_df_array_caption),
    ADCOCK_H_DIRECTION_FINDER("adcock-h-direction-finder", R.string.handbook_adcock_h_direction_finder_title, R.string.handbook_special,
        R.string.handbook_adcock_h_direction_finder_search, R.string.handbook_adcock_h_direction_finder_summary,
        R.drawable.handbook_thumbnail_adcock_h_direction_finder, R.drawable.handbook_adcock_h_direction_finder_illustration,
        R.string.handbook_adcock_h_direction_finder_illustration_description, R.string.handbook_adcock_h_direction_finder_intro,
        R.string.handbook_adcock_h_direction_finder_scenarios, R.string.handbook_adcock_h_direction_finder_frequencies,
        R.string.handbook_adcock_h_direction_finder_advantages, R.string.handbook_adcock_h_direction_finder_drawbacks,
        R.string.handbook_adcock_h_direction_finder_pages, R.string.handbook_adcock_h_direction_finder_wikipedia, ADCOCK_H_DIRECTION_FINDER_WIKIPEDIA,
        artworkCaption = R.string.handbook_adcock_h_direction_finder_caption),
    MARINE_CROSSED_LOOP_DF("marine-crossed-loop-df", R.string.handbook_marine_crossed_loop_df_title, R.string.handbook_special,
        R.string.handbook_marine_crossed_loop_df_search, R.string.handbook_marine_crossed_loop_df_summary,
        R.drawable.handbook_thumbnail_marine_crossed_loop_df, R.drawable.handbook_marine_crossed_loop_df_illustration,
        R.string.handbook_marine_crossed_loop_df_illustration_description, R.string.handbook_marine_crossed_loop_df_intro,
        R.string.handbook_marine_crossed_loop_df_scenarios, R.string.handbook_marine_crossed_loop_df_frequencies,
        R.string.handbook_marine_crossed_loop_df_advantages, R.string.handbook_marine_crossed_loop_df_drawbacks,
        R.string.handbook_marine_crossed_loop_df_pages, R.string.handbook_marine_crossed_loop_df_wikipedia, MARINE_CROSSED_LOOP_DF_WIKIPEDIA,
        artworkCaption = R.string.handbook_marine_crossed_loop_df_caption),
    MARINE_HF_WHIP("marine-hf-whip", R.string.handbook_marine_hf_whip_title, R.string.handbook_vertical,
        R.string.handbook_marine_hf_whip_search, R.string.handbook_marine_hf_whip_summary,
        R.drawable.handbook_thumbnail_marine_hf_whip, R.drawable.handbook_marine_hf_whip_illustration,
        R.string.handbook_marine_hf_whip_illustration_description, R.string.handbook_marine_hf_whip_intro,
        R.string.handbook_marine_hf_whip_scenarios, R.string.handbook_marine_hf_whip_frequencies,
        R.string.handbook_marine_hf_whip_advantages, R.string.handbook_marine_hf_whip_drawbacks,
        R.string.handbook_marine_hf_whip_pages, R.string.handbook_marine_hf_whip_wikipedia, MARINE_HF_WHIP_WIKIPEDIA,
        artworkCaption = R.string.handbook_marine_hf_whip_caption),
    MOBILE_UHF_COLLINEAR("mobile-uhf-collinear", R.string.handbook_mobile_uhf_collinear_title, R.string.handbook_vertical,
        R.string.handbook_mobile_uhf_collinear_search, R.string.handbook_mobile_uhf_collinear_summary,
        R.drawable.handbook_thumbnail_mobile_uhf_collinear, R.drawable.handbook_mobile_uhf_collinear_illustration,
        R.string.handbook_mobile_uhf_collinear_illustration_description, R.string.handbook_mobile_uhf_collinear_intro,
        R.string.handbook_mobile_uhf_collinear_scenarios, R.string.handbook_mobile_uhf_collinear_frequencies,
        R.string.handbook_mobile_uhf_collinear_advantages, R.string.handbook_mobile_uhf_collinear_drawbacks,
        R.string.handbook_mobile_uhf_collinear_pages, R.string.handbook_mobile_uhf_collinear_wikipedia, MOBILE_UHF_COLLINEAR_WIKIPEDIA,
        artworkCaption = R.string.handbook_mobile_uhf_collinear_caption),
    PASSIVE_MICROWAVE_REFLECTOR("passive-microwave-reflector", R.string.handbook_passive_microwave_reflector_title, R.string.handbook_directional,
        R.string.handbook_passive_microwave_reflector_search, R.string.handbook_passive_microwave_reflector_summary,
        R.drawable.handbook_thumbnail_passive_microwave_reflector, R.drawable.handbook_passive_microwave_reflector_illustration,
        R.string.handbook_passive_microwave_reflector_illustration_description, R.string.handbook_passive_microwave_reflector_intro,
        R.string.handbook_passive_microwave_reflector_scenarios, R.string.handbook_passive_microwave_reflector_frequencies,
        R.string.handbook_passive_microwave_reflector_advantages, R.string.handbook_passive_microwave_reflector_drawbacks,
        R.string.handbook_passive_microwave_reflector_pages, R.string.handbook_passive_microwave_reflector_wikipedia, PASSIVE_MICROWAVE_REFLECTOR_WIKIPEDIA,
        artworkCaption = R.string.handbook_passive_microwave_reflector_caption),
    HORN_REFLECTOR_RELAY("horn-reflector-relay", R.string.handbook_horn_reflector_relay_title, R.string.handbook_directional,
        R.string.handbook_horn_reflector_relay_search, R.string.handbook_horn_reflector_relay_summary,
        R.drawable.handbook_thumbnail_horn_reflector_relay, R.drawable.handbook_horn_reflector_relay_illustration,
        R.string.handbook_horn_reflector_relay_illustration_description, R.string.handbook_horn_reflector_relay_intro,
        R.string.handbook_horn_reflector_relay_scenarios, R.string.handbook_horn_reflector_relay_frequencies,
        R.string.handbook_horn_reflector_relay_advantages, R.string.handbook_horn_reflector_relay_drawbacks,
        R.string.handbook_horn_reflector_relay_pages, R.string.handbook_horn_reflector_relay_wikipedia, HORN_REFLECTOR_RELAY_WIKIPEDIA,
        artworkCaption = R.string.handbook_horn_reflector_relay_caption),
    UHF_FOUR_FACE_BROADCAST_ARRAY("uhf-four-face-broadcast-array", R.string.handbook_uhf_four_face_broadcast_array_title, R.string.handbook_directional,
        R.string.handbook_uhf_four_face_broadcast_array_search, R.string.handbook_uhf_four_face_broadcast_array_summary,
        R.drawable.handbook_thumbnail_uhf_four_face_broadcast_array, R.drawable.handbook_uhf_four_face_broadcast_array_illustration,
        R.string.handbook_uhf_four_face_broadcast_array_illustration_description, R.string.handbook_uhf_four_face_broadcast_array_intro,
        R.string.handbook_uhf_four_face_broadcast_array_scenarios, R.string.handbook_uhf_four_face_broadcast_array_frequencies,
        R.string.handbook_uhf_four_face_broadcast_array_advantages, R.string.handbook_uhf_four_face_broadcast_array_drawbacks,
        R.string.handbook_uhf_four_face_broadcast_array_pages, R.string.handbook_uhf_four_face_broadcast_array_wikipedia, UHF_FOUR_FACE_BROADCAST_ARRAY_WIKIPEDIA,
        artworkCaption = R.string.handbook_uhf_four_face_broadcast_array_caption),
    VHF_UHF_EIGHT_DIPOLE_PANEL("vhf-uhf-eight-dipole-panel", R.string.handbook_vhf_uhf_eight_dipole_panel_title, R.string.handbook_directional,
        R.string.handbook_vhf_uhf_eight_dipole_panel_search, R.string.handbook_vhf_uhf_eight_dipole_panel_summary,
        R.drawable.handbook_thumbnail_vhf_uhf_eight_dipole_panel, R.drawable.handbook_vhf_uhf_eight_dipole_panel_illustration,
        R.string.handbook_vhf_uhf_eight_dipole_panel_illustration_description, R.string.handbook_vhf_uhf_eight_dipole_panel_intro,
        R.string.handbook_vhf_uhf_eight_dipole_panel_scenarios, R.string.handbook_vhf_uhf_eight_dipole_panel_frequencies,
        R.string.handbook_vhf_uhf_eight_dipole_panel_advantages, R.string.handbook_vhf_uhf_eight_dipole_panel_drawbacks,
        R.string.handbook_vhf_uhf_eight_dipole_panel_pages, R.string.handbook_vhf_uhf_eight_dipole_panel_wikipedia, VHF_UHF_EIGHT_DIPOLE_PANEL_WIKIPEDIA,
        artworkCaption = R.string.handbook_vhf_uhf_eight_dipole_panel_caption),
    VHF_FOUR_DIPOLE_PANEL("vhf-four-dipole-panel", R.string.handbook_vhf_four_dipole_panel_title, R.string.handbook_directional,
        R.string.handbook_vhf_four_dipole_panel_search, R.string.handbook_vhf_four_dipole_panel_summary,
        R.drawable.handbook_thumbnail_vhf_four_dipole_panel, R.drawable.handbook_vhf_four_dipole_panel_illustration,
        R.string.handbook_vhf_four_dipole_panel_illustration_description, R.string.handbook_vhf_four_dipole_panel_intro,
        R.string.handbook_vhf_four_dipole_panel_scenarios, R.string.handbook_vhf_four_dipole_panel_frequencies,
        R.string.handbook_vhf_four_dipole_panel_advantages, R.string.handbook_vhf_four_dipole_panel_drawbacks,
        R.string.handbook_vhf_four_dipole_panel_pages, R.string.handbook_vhf_four_dipole_panel_wikipedia, VHF_FOUR_DIPOLE_PANEL_WIKIPEDIA,
        artworkCaption = R.string.handbook_vhf_four_dipole_panel_caption),
    HF_CURTAIN_HRS("hf-curtain-hrs", R.string.handbook_hf_curtain_hrs_title, R.string.handbook_directional,
        R.string.handbook_hf_curtain_hrs_search, R.string.handbook_hf_curtain_hrs_summary,
        R.drawable.handbook_thumbnail_hf_curtain_hrs, R.drawable.handbook_hf_curtain_hrs_illustration,
        R.string.handbook_hf_curtain_hrs_illustration_description, R.string.handbook_hf_curtain_hrs_intro,
        R.string.handbook_hf_curtain_hrs_scenarios, R.string.handbook_hf_curtain_hrs_frequencies,
        R.string.handbook_hf_curtain_hrs_advantages, R.string.handbook_hf_curtain_hrs_drawbacks,
        R.string.handbook_hf_curtain_hrs_pages, R.string.handbook_hf_curtain_hrs_wikipedia, HF_CURTAIN_HRS_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_curtain_hrs_caption),
    HF_QUADRANT("hf-quadrant", R.string.handbook_hf_quadrant_title, R.string.handbook_wire,
        R.string.handbook_hf_quadrant_search, R.string.handbook_hf_quadrant_summary,
        R.drawable.handbook_thumbnail_hf_quadrant, R.drawable.handbook_hf_quadrant_illustration,
        R.string.handbook_hf_quadrant_illustration_description, R.string.handbook_hf_quadrant_intro,
        R.string.handbook_hf_quadrant_scenarios, R.string.handbook_hf_quadrant_frequencies,
        R.string.handbook_hf_quadrant_advantages, R.string.handbook_hf_quadrant_drawbacks,
        R.string.handbook_hf_quadrant_pages, R.string.handbook_hf_quadrant_wikipedia, HF_QUADRANT_WIKIPEDIA),
    HF_FAN_DIPOLE("hf-fan-dipole", R.string.handbook_hf_fan_dipole_title, R.string.handbook_wire,
        R.string.handbook_hf_fan_dipole_search, R.string.handbook_hf_fan_dipole_summary,
        R.drawable.handbook_thumbnail_hf_fan_dipole, R.drawable.handbook_hf_fan_dipole_illustration,
        R.string.handbook_hf_fan_dipole_illustration_description, R.string.handbook_hf_fan_dipole_intro,
        R.string.handbook_hf_fan_dipole_scenarios, R.string.handbook_hf_fan_dipole_frequencies,
        R.string.handbook_hf_fan_dipole_advantages, R.string.handbook_hf_fan_dipole_drawbacks,
        R.string.handbook_hf_fan_dipole_pages, R.string.handbook_hf_fan_dipole_wikipedia, HF_FAN_DIPOLE_WIKIPEDIA),
    HF_MATCHED_THREE_BAND_DIPOLE("hf-matched-three-band-dipole", R.string.handbook_hf_matched_three_band_dipole_title, R.string.handbook_wire,
        R.string.handbook_hf_matched_three_band_dipole_search, R.string.handbook_hf_matched_three_band_dipole_summary,
        R.drawable.handbook_thumbnail_hf_fan_dipole, R.drawable.handbook_hf_matched_three_band_dipole_illustration,
        R.string.handbook_hf_matched_three_band_dipole_illustration_description, R.string.handbook_hf_matched_three_band_dipole_intro,
        R.string.handbook_hf_matched_three_band_dipole_scenarios, R.string.handbook_hf_matched_three_band_dipole_frequencies,
        R.string.handbook_hf_matched_three_band_dipole_advantages, R.string.handbook_hf_matched_three_band_dipole_drawbacks,
        R.string.handbook_hf_matched_three_band_dipole_pages, R.string.handbook_hf_matched_three_band_dipole_wikipedia, HF_MATCHED_THREE_BAND_DIPOLE_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_matched_three_band_dipole_caption),
    HF_MATCHED_FOUR_BAND_DIPOLE("hf-matched-four-band-dipole", R.string.handbook_hf_matched_four_band_dipole_title, R.string.handbook_wire,
        R.string.handbook_hf_matched_four_band_dipole_search, R.string.handbook_hf_matched_four_band_dipole_summary,
        R.drawable.handbook_thumbnail_hf_fan_dipole, R.drawable.handbook_hf_matched_four_band_dipole_illustration,
        R.string.handbook_hf_matched_four_band_dipole_illustration_description, R.string.handbook_hf_matched_four_band_dipole_intro,
        R.string.handbook_hf_matched_four_band_dipole_scenarios, R.string.handbook_hf_matched_four_band_dipole_frequencies,
        R.string.handbook_hf_matched_four_band_dipole_advantages, R.string.handbook_hf_matched_four_band_dipole_drawbacks,
        R.string.handbook_hf_matched_four_band_dipole_pages, R.string.handbook_hf_matched_four_band_dipole_wikipedia, HF_MATCHED_FOUR_BAND_DIPOLE_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_matched_four_band_dipole_caption),
    HF_HB9KL_NESTED_DIPOLE("hf-hb9kl-nested-dipole", R.string.handbook_hf_hb9kl_nested_dipole_title, R.string.handbook_wire,
        R.string.handbook_hf_hb9kl_nested_dipole_search, R.string.handbook_hf_hb9kl_nested_dipole_summary,
        R.drawable.handbook_thumbnail_hf_fan_dipole, R.drawable.handbook_hf_hb9kl_nested_dipole_illustration,
        R.string.handbook_hf_hb9kl_nested_dipole_illustration_description, R.string.handbook_hf_hb9kl_nested_dipole_intro,
        R.string.handbook_hf_hb9kl_nested_dipole_scenarios, R.string.handbook_hf_hb9kl_nested_dipole_frequencies,
        R.string.handbook_hf_hb9kl_nested_dipole_advantages, R.string.handbook_hf_hb9kl_nested_dipole_drawbacks,
        R.string.handbook_hf_hb9kl_nested_dipole_pages, R.string.handbook_hf_hb9kl_nested_dipole_wikipedia, HF_HB9KL_NESTED_DIPOLE_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_hb9kl_nested_dipole_caption),
    HF_OVC26_NESTED_DIPOLE("hf-ovc26-nested-dipole", R.string.handbook_hf_ovc26_nested_dipole_title, R.string.handbook_wire,
        R.string.handbook_hf_ovc26_nested_dipole_search, R.string.handbook_hf_ovc26_nested_dipole_summary,
        R.drawable.handbook_thumbnail_hf_fan_dipole, R.drawable.handbook_hf_ovc26_nested_dipole_illustration,
        R.string.handbook_hf_ovc26_nested_dipole_illustration_description, R.string.handbook_hf_ovc26_nested_dipole_intro,
        R.string.handbook_hf_ovc26_nested_dipole_scenarios, R.string.handbook_hf_ovc26_nested_dipole_frequencies,
        R.string.handbook_hf_ovc26_nested_dipole_advantages, R.string.handbook_hf_ovc26_nested_dipole_drawbacks,
        R.string.handbook_hf_ovc26_nested_dipole_pages, R.string.handbook_hf_ovc26_nested_dipole_wikipedia, HF_OVC26_NESTED_DIPOLE_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_ovc26_nested_dipole_caption),
    HF_MOR_GAIN_DIPOLE("hf-mor-gain-dipole", R.string.handbook_hf_mor_gain_dipole_title, R.string.handbook_wire,
        R.string.handbook_hf_mor_gain_dipole_search, R.string.handbook_hf_mor_gain_dipole_summary,
        R.drawable.handbook_thumbnail_hf_fan_dipole, R.drawable.handbook_hf_mor_gain_dipole_illustration,
        R.string.handbook_hf_mor_gain_dipole_illustration_description, R.string.handbook_hf_mor_gain_dipole_intro,
        R.string.handbook_hf_mor_gain_dipole_scenarios, R.string.handbook_hf_mor_gain_dipole_frequencies,
        R.string.handbook_hf_mor_gain_dipole_advantages, R.string.handbook_hf_mor_gain_dipole_drawbacks,
        R.string.handbook_hf_mor_gain_dipole_pages, R.string.handbook_hf_mor_gain_dipole_wikipedia, HF_MATCHED_FOUR_BAND_DIPOLE_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_mor_gain_dipole_caption),
    HF_WIRE_PYRAMID("hf-wire-pyramid", R.string.handbook_hf_wire_pyramid_title, R.string.handbook_wire,
        R.string.handbook_hf_wire_pyramid_search, R.string.handbook_hf_wire_pyramid_summary,
        R.drawable.handbook_thumbnail_hf_fan_dipole, R.drawable.handbook_hf_wire_pyramid_illustration,
        R.string.handbook_hf_wire_pyramid_illustration_description, R.string.handbook_hf_wire_pyramid_intro,
        R.string.handbook_hf_wire_pyramid_scenarios, R.string.handbook_hf_wire_pyramid_frequencies,
        R.string.handbook_hf_wire_pyramid_advantages, R.string.handbook_hf_wire_pyramid_drawbacks,
        R.string.handbook_hf_wire_pyramid_pages, R.string.handbook_hf_wire_pyramid_wikipedia, HF_WIRE_PYRAMID_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_wire_pyramid_caption),
    HF_CLOSED_BROADBAND_DIPOLE("hf-closed-broadband-dipole", R.string.handbook_hf_closed_broadband_dipole_title, R.string.handbook_wire,
        R.string.handbook_hf_closed_broadband_dipole_search, R.string.handbook_hf_closed_broadband_dipole_summary,
        R.drawable.handbook_thumbnail_hf_closed_broadband_dipole, R.drawable.handbook_hf_closed_broadband_dipole_illustration,
        R.string.handbook_hf_closed_broadband_dipole_illustration_description, R.string.handbook_hf_closed_broadband_dipole_intro,
        R.string.handbook_hf_closed_broadband_dipole_scenarios, R.string.handbook_hf_closed_broadband_dipole_frequencies,
        R.string.handbook_hf_closed_broadband_dipole_advantages, R.string.handbook_hf_closed_broadband_dipole_drawbacks,
        R.string.handbook_hf_closed_broadband_dipole_pages, R.string.handbook_hf_closed_broadband_dipole_wikipedia, HF_CLOSED_BROADBAND_DIPOLE_WIKIPEDIA,
        artworkCaption = R.string.handbook_hf_closed_broadband_dipole_caption),
    LANDSTORFER_TRIBROKEN_DIPOLE("landstorfer-tribroken-dipole", R.string.handbook_landstorfer_tribroken_dipole_title, R.string.handbook_wire,
        R.string.handbook_landstorfer_tribroken_dipole_search, R.string.handbook_landstorfer_tribroken_dipole_summary,
        R.drawable.handbook_thumbnail_landstorfer_tribroken_dipole, R.drawable.handbook_landstorfer_tribroken_dipole_illustration,
        R.string.handbook_landstorfer_tribroken_dipole_illustration_description, R.string.handbook_landstorfer_tribroken_dipole_intro,
        R.string.handbook_landstorfer_tribroken_dipole_scenarios, R.string.handbook_landstorfer_tribroken_dipole_frequencies,
        R.string.handbook_landstorfer_tribroken_dipole_advantages, R.string.handbook_landstorfer_tribroken_dipole_drawbacks,
        R.string.handbook_landstorfer_tribroken_dipole_pages, R.string.handbook_landstorfer_tribroken_dipole_wikipedia, LANDSTORFER_TRIBROKEN_DIPOLE_WIKIPEDIA,
        artworkCaption = R.string.handbook_landstorfer_tribroken_dipole_caption),
    BENSCH_EXTENDED_DIPOLES("bensch-extended-dipoles", R.string.handbook_bensch_extended_dipoles_title, R.string.handbook_wire,
        R.string.handbook_bensch_extended_dipoles_search, R.string.handbook_bensch_extended_dipoles_summary,
        R.drawable.handbook_thumbnail_bensch_extended_dipoles, R.drawable.handbook_bensch_extended_dipoles_illustration,
        R.string.handbook_bensch_extended_dipoles_illustration_description, R.string.handbook_bensch_extended_dipoles_intro,
        R.string.handbook_bensch_extended_dipoles_scenarios, R.string.handbook_bensch_extended_dipoles_frequencies,
        R.string.handbook_bensch_extended_dipoles_advantages, R.string.handbook_bensch_extended_dipoles_drawbacks,
        R.string.handbook_bensch_extended_dipoles_pages, R.string.handbook_bensch_extended_dipoles_wikipedia, HF_MATCHED_THREE_BAND_DIPOLE_WIKIPEDIA,
        artworkCaption = R.string.handbook_bensch_extended_dipoles_caption),
    DJ5XA_23CM_YAGI("dj5xa-23cm-yagi", R.string.handbook_dj5xa_23cm_yagi_title, R.string.handbook_directional,
        R.string.handbook_dj5xa_23cm_yagi_search, R.string.handbook_dj5xa_23cm_yagi_summary,
        R.drawable.handbook_thumbnail_dj5xa_23cm_yagi, R.drawable.handbook_dj5xa_23cm_yagi_illustration,
        R.string.handbook_dj5xa_23cm_yagi_illustration_description, R.string.handbook_dj5xa_23cm_yagi_intro,
        R.string.handbook_dj5xa_23cm_yagi_scenarios, R.string.handbook_dj5xa_23cm_yagi_frequencies,
        R.string.handbook_dj5xa_23cm_yagi_advantages, R.string.handbook_dj5xa_23cm_yagi_drawbacks,
        R.string.handbook_dj5xa_23cm_yagi_pages, R.string.handbook_dj5xa_23cm_yagi_wikipedia, YAGI_WIKIPEDIA),
    DK2LR_23CM_ARRAY("dk2lr-23cm-array", R.string.handbook_dk2lr_23cm_array_title, R.string.handbook_directional,
        R.string.handbook_dk2lr_23cm_array_search, R.string.handbook_dk2lr_23cm_array_summary,
        R.drawable.handbook_thumbnail_dk2lr_23cm_array, R.drawable.handbook_dk2lr_23cm_array_illustration,
        R.string.handbook_dk2lr_23cm_array_illustration_description, R.string.handbook_dk2lr_23cm_array_intro,
        R.string.handbook_dk2lr_23cm_array_scenarios, R.string.handbook_dk2lr_23cm_array_frequencies,
        R.string.handbook_dk2lr_23cm_array_advantages, R.string.handbook_dk2lr_23cm_array_drawbacks,
        R.string.handbook_dk2lr_23cm_array_pages, R.string.handbook_dk2lr_23cm_array_wikipedia, "https://en.wikipedia.org/wiki/Collinear_antenna_array"),
    DL3WR_23CM_LOOP_YAGI("dl3wr-23cm-loop-yagi", R.string.handbook_dl3wr_23cm_loop_yagi_title, R.string.handbook_directional,
        R.string.handbook_dl3wr_23cm_loop_yagi_search, R.string.handbook_dl3wr_23cm_loop_yagi_summary,
        R.drawable.handbook_thumbnail_dl3wr_23cm_loop_yagi, R.drawable.handbook_dl3wr_23cm_loop_yagi_illustration,
        R.string.handbook_dl3wr_23cm_loop_yagi_illustration_description, R.string.handbook_dl3wr_23cm_loop_yagi_intro,
        R.string.handbook_dl3wr_23cm_loop_yagi_scenarios, R.string.handbook_dl3wr_23cm_loop_yagi_frequencies,
        R.string.handbook_dl3wr_23cm_loop_yagi_advantages, R.string.handbook_dl3wr_23cm_loop_yagi_drawbacks,
        R.string.handbook_dl3wr_23cm_loop_yagi_pages, R.string.handbook_dl3wr_23cm_loop_yagi_wikipedia, YAGI_WIKIPEDIA),
    DJ1SL_23CM_HELIX("dj1sl-23cm-helix", R.string.handbook_dj1sl_23cm_helix_title, R.string.handbook_directional,
        R.string.handbook_dj1sl_23cm_helix_search, R.string.handbook_dj1sl_23cm_helix_summary,
        R.drawable.handbook_thumbnail_dj1sl_23cm_helix, R.drawable.handbook_dj1sl_23cm_helix_illustration,
        R.string.handbook_dj1sl_23cm_helix_illustration_description, R.string.handbook_dj1sl_23cm_helix_intro,
        R.string.handbook_dj1sl_23cm_helix_scenarios, R.string.handbook_dj1sl_23cm_helix_frequencies,
        R.string.handbook_dj1sl_23cm_helix_advantages, R.string.handbook_dj1sl_23cm_helix_drawbacks,
        R.string.handbook_dj1sl_23cm_helix_pages, R.string.handbook_dj1sl_23cm_helix_wikipedia, "https://en.wikipedia.org/wiki/Helical_antenna"),
    SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN("scientific-atlanta-standard-gain-horn", R.string.handbook_scientific_atlanta_standard_gain_horn_title, R.string.handbook_special,
        R.string.handbook_scientific_atlanta_standard_gain_horn_search, R.string.handbook_scientific_atlanta_standard_gain_horn_summary,
        R.drawable.handbook_thumbnail_scientific_atlanta_standard_gain_horn, R.drawable.handbook_scientific_atlanta_standard_gain_horn_illustration,
        R.string.handbook_scientific_atlanta_standard_gain_horn_illustration_description, R.string.handbook_scientific_atlanta_standard_gain_horn_intro,
        R.string.handbook_scientific_atlanta_standard_gain_horn_scenarios, R.string.handbook_scientific_atlanta_standard_gain_horn_frequencies,
        R.string.handbook_scientific_atlanta_standard_gain_horn_advantages, R.string.handbook_scientific_atlanta_standard_gain_horn_drawbacks,
        R.string.handbook_scientific_atlanta_standard_gain_horn_pages, R.string.handbook_scientific_atlanta_standard_gain_horn_wikipedia, SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN_WIKIPEDIA,
        artworkCaption = R.string.handbook_scientific_atlanta_standard_gain_horn_caption),
    W3DZZ_TRIBAND_BEAM("w3dzz-triband-beam", R.string.handbook_w3dzz_triband_beam_title, R.string.handbook_directional,
        R.string.handbook_w3dzz_triband_beam_search, R.string.handbook_w3dzz_triband_beam_summary,
        R.drawable.handbook_thumbnail_w3dzz_triband_beam, R.drawable.handbook_w3dzz_triband_beam_illustration,
        R.string.handbook_w3dzz_triband_beam_illustration_description, R.string.handbook_w3dzz_triband_beam_intro,
        R.string.handbook_w3dzz_triband_beam_scenarios, R.string.handbook_w3dzz_triband_beam_frequencies,
        R.string.handbook_w3dzz_triband_beam_advantages, R.string.handbook_w3dzz_triband_beam_drawbacks,
        R.string.handbook_w3dzz_triband_beam_pages, R.string.handbook_w3dzz_triband_beam_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_w3dzz_triband_beam_caption),
    DL1FK_TRIBAND_BEAM("dl1fk-triband-beam", R.string.handbook_dl1fk_triband_beam_title, R.string.handbook_directional,
        R.string.handbook_dl1fk_triband_beam_search, R.string.handbook_dl1fk_triband_beam_summary,
        R.drawable.handbook_thumbnail_dl1fk_triband_beam, R.drawable.handbook_dl1fk_triband_beam_illustration,
        R.string.handbook_dl1fk_triband_beam_illustration_description, R.string.handbook_dl1fk_triband_beam_intro,
        R.string.handbook_dl1fk_triband_beam_scenarios, R.string.handbook_dl1fk_triband_beam_frequencies,
        R.string.handbook_dl1fk_triband_beam_advantages, R.string.handbook_dl1fk_triband_beam_drawbacks,
        R.string.handbook_dl1fk_triband_beam_pages, R.string.handbook_dl1fk_triband_beam_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_dl1fk_triband_beam_caption),
    VK2AOU_TRIBAND_BEAM("vk2aou-triband-beam", R.string.handbook_vk2aou_triband_beam_title, R.string.handbook_directional,
        R.string.handbook_vk2aou_triband_beam_search, R.string.handbook_vk2aou_triband_beam_summary,
        R.drawable.handbook_thumbnail_vk2aou_triband_beam, R.drawable.handbook_vk2aou_triband_beam_illustration,
        R.string.handbook_vk2aou_triband_beam_illustration_description, R.string.handbook_vk2aou_triband_beam_intro,
        R.string.handbook_vk2aou_triband_beam_scenarios, R.string.handbook_vk2aou_triband_beam_frequencies,
        R.string.handbook_vk2aou_triband_beam_advantages, R.string.handbook_vk2aou_triband_beam_drawbacks,
        R.string.handbook_vk2aou_triband_beam_pages, R.string.handbook_vk2aou_triband_beam_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_vk2aou_triband_beam_caption),
    G4ZU_TRIBAND_BEAM("g4zu-triband-beam", R.string.handbook_g4zu_triband_beam_title, R.string.handbook_directional,
        R.string.handbook_g4zu_triband_beam_search, R.string.handbook_g4zu_triband_beam_summary,
        R.drawable.handbook_thumbnail_g4zu_triband_beam, R.drawable.handbook_g4zu_triband_beam_illustration,
        R.string.handbook_g4zu_triband_beam_illustration_description, R.string.handbook_g4zu_triband_beam_intro,
        R.string.handbook_g4zu_triband_beam_scenarios, R.string.handbook_g4zu_triband_beam_frequencies,
        R.string.handbook_g4zu_triband_beam_advantages, R.string.handbook_g4zu_triband_beam_drawbacks,
        R.string.handbook_g4zu_triband_beam_pages, R.string.handbook_g4zu_triband_beam_wikipedia, YAGI_WIKIPEDIA,
        artworkCaption = R.string.handbook_g4zu_triband_beam_caption),
    G3YDX_MINI_QUAD("g3ydx-mini-quad", R.string.handbook_g3ydx_mini_quad_title, R.string.handbook_loop,
        R.string.handbook_g3ydx_mini_quad_search, R.string.handbook_g3ydx_mini_quad_summary,
        R.drawable.handbook_thumbnail_g3ydx_mini_quad, R.drawable.handbook_g3ydx_mini_quad_illustration,
        R.string.handbook_g3ydx_mini_quad_illustration_description, R.string.handbook_g3ydx_mini_quad_intro,
        R.string.handbook_g3ydx_mini_quad_scenarios, R.string.handbook_g3ydx_mini_quad_frequencies,
        R.string.handbook_g3ydx_mini_quad_advantages, R.string.handbook_g3ydx_mini_quad_drawbacks,
        R.string.handbook_g3ydx_mini_quad_pages, R.string.handbook_g3ydx_mini_quad_wikipedia, DOUBLE_QUAD_WIKIPEDIA,
        artworkCaption = R.string.handbook_g3ydx_mini_quad_caption),
    TEN_METER_FIBERGLASS_BEAM("ten-meter-fiberglass-beam", R.string.handbook_ten_meter_fiberglass_beam_title, R.string.handbook_directional,
        R.string.handbook_ten_meter_fiberglass_beam_search, R.string.handbook_ten_meter_fiberglass_beam_summary,
        R.drawable.handbook_thumbnail_ten_meter_fiberglass_beam, R.drawable.handbook_ten_meter_fiberglass_beam_illustration,
        R.string.handbook_ten_meter_fiberglass_beam_illustration_description, R.string.handbook_ten_meter_fiberglass_beam_intro,
        R.string.handbook_ten_meter_fiberglass_beam_scenarios, R.string.handbook_ten_meter_fiberglass_beam_frequencies,
        R.string.handbook_ten_meter_fiberglass_beam_advantages, R.string.handbook_ten_meter_fiberglass_beam_drawbacks,
        R.string.handbook_ten_meter_fiberglass_beam_pages, R.string.handbook_ten_meter_fiberglass_beam_wikipedia, YAGI_WIKIPEDIA),
    W8YIN_HELICAL_MINI_BEAM("w8yin-helical-mini-beam", R.string.handbook_w8yin_helical_mini_beam_title, R.string.handbook_directional,
        R.string.handbook_w8yin_helical_mini_beam_search, R.string.handbook_w8yin_helical_mini_beam_summary,
        R.drawable.handbook_thumbnail_w8yin_helical_mini_beam, R.drawable.handbook_w8yin_helical_mini_beam_illustration,
        R.string.handbook_w8yin_helical_mini_beam_illustration_description, R.string.handbook_w8yin_helical_mini_beam_intro,
        R.string.handbook_w8yin_helical_mini_beam_scenarios, R.string.handbook_w8yin_helical_mini_beam_frequencies,
        R.string.handbook_w8yin_helical_mini_beam_advantages, R.string.handbook_w8yin_helical_mini_beam_drawbacks,
        R.string.handbook_w8yin_helical_mini_beam_pages, R.string.handbook_w8yin_helical_mini_beam_wikipedia, YAGI_WIKIPEDIA),
    VK2AOU_LOADED_MINI_BEAM("vk2aou-loaded-mini-beam", R.string.handbook_vk2aou_loaded_mini_beam_title, R.string.handbook_directional,
        R.string.handbook_vk2aou_loaded_mini_beam_search, R.string.handbook_vk2aou_loaded_mini_beam_summary,
        R.drawable.handbook_thumbnail_vk2aou_loaded_mini_beam, R.drawable.handbook_vk2aou_loaded_mini_beam_illustration,
        R.string.handbook_vk2aou_loaded_mini_beam_illustration_description, R.string.handbook_vk2aou_loaded_mini_beam_intro,
        R.string.handbook_vk2aou_loaded_mini_beam_scenarios, R.string.handbook_vk2aou_loaded_mini_beam_frequencies,
        R.string.handbook_vk2aou_loaded_mini_beam_advantages, R.string.handbook_vk2aou_loaded_mini_beam_drawbacks,
        R.string.handbook_vk2aou_loaded_mini_beam_pages, R.string.handbook_vk2aou_loaded_mini_beam_wikipedia, YAGI_WIKIPEDIA),
    G3LDO_DOUBLE_D("g3ldo-double-d", R.string.handbook_g3ldo_double_d_title, R.string.handbook_directional,
        R.string.handbook_g3ldo_double_d_search, R.string.handbook_g3ldo_double_d_summary,
        R.drawable.handbook_thumbnail_g3ldo_double_d, R.drawable.handbook_g3ldo_double_d_illustration,
        R.string.handbook_g3ldo_double_d_illustration_description, R.string.handbook_g3ldo_double_d_intro,
        R.string.handbook_g3ldo_double_d_scenarios, R.string.handbook_g3ldo_double_d_frequencies,
        R.string.handbook_g3ldo_double_d_advantages, R.string.handbook_g3ldo_double_d_drawbacks,
        R.string.handbook_g3ldo_double_d_pages, R.string.handbook_g3ldo_double_d_wikipedia, YAGI_WIKIPEDIA),
    W9PNE_X_BEAM("w9pne-x-beam", R.string.handbook_w9pne_x_beam_title, R.string.handbook_directional,
        R.string.handbook_w9pne_x_beam_search, R.string.handbook_w9pne_x_beam_summary,
        R.drawable.handbook_thumbnail_w9pne_x_beam, R.drawable.handbook_w9pne_x_beam_illustration,
        R.string.handbook_w9pne_x_beam_illustration_description, R.string.handbook_w9pne_x_beam_intro,
        R.string.handbook_w9pne_x_beam_scenarios, R.string.handbook_w9pne_x_beam_frequencies,
        R.string.handbook_w9pne_x_beam_advantages, R.string.handbook_w9pne_x_beam_drawbacks,
        R.string.handbook_w9pne_x_beam_pages, R.string.handbook_w9pne_x_beam_wikipedia, W9PNE_X_BEAM_WIKIPEDIA),
    TERMINATED_LONG_WIRE("terminated-long-wire", R.string.handbook_terminated_long_wire_title, R.string.handbook_wire,
        R.string.handbook_terminated_long_wire_search, R.string.handbook_terminated_long_wire_summary,
        R.drawable.handbook_thumbnail_terminated_long_wire, R.drawable.handbook_terminated_long_wire_illustration,
        R.string.handbook_terminated_long_wire_illustration_description, R.string.handbook_terminated_long_wire_intro,
        R.string.handbook_terminated_long_wire_scenarios, R.string.handbook_terminated_long_wire_frequencies,
        R.string.handbook_terminated_long_wire_advantages, R.string.handbook_terminated_long_wire_drawbacks,
        R.string.handbook_terminated_long_wire_pages, R.string.handbook_terminated_long_wire_wikipedia, BEVERAGE_WIKIPEDIA,
        artworkCaption = R.string.handbook_terminated_long_wire_caption),
    K4EF_SIX_BAND_WIRE("k4ef-six-band-wire", R.string.handbook_k4ef_six_band_wire_title, R.string.handbook_wire,
        R.string.handbook_k4ef_six_band_wire_search, R.string.handbook_k4ef_six_band_wire_summary,
        R.drawable.handbook_thumbnail_k4ef_six_band_wire, R.drawable.handbook_k4ef_six_band_wire_illustration,
        R.string.handbook_k4ef_six_band_wire_illustration_description, R.string.handbook_k4ef_six_band_wire_intro,
        R.string.handbook_k4ef_six_band_wire_scenarios, R.string.handbook_k4ef_six_band_wire_frequencies,
        R.string.handbook_k4ef_six_band_wire_advantages, R.string.handbook_k4ef_six_band_wire_drawbacks,
        R.string.handbook_k4ef_six_band_wire_pages, R.string.handbook_k4ef_six_band_wire_wikipedia, K4EF_SIX_BAND_WIRE_WIKIPEDIA),
    DL7AB_MULTIBAND_WIRE("dl7ab-multiband-wire", R.string.handbook_dl7ab_multiband_wire_title, R.string.handbook_wire,
        R.string.handbook_dl7ab_multiband_wire_search, R.string.handbook_dl7ab_multiband_wire_summary,
        R.drawable.handbook_thumbnail_dl7ab_multiband_wire, R.drawable.handbook_dl7ab_multiband_wire_illustration,
        R.string.handbook_dl7ab_multiband_wire_illustration_description, R.string.handbook_dl7ab_multiband_wire_intro,
        R.string.handbook_dl7ab_multiband_wire_scenarios, R.string.handbook_dl7ab_multiband_wire_frequencies,
        R.string.handbook_dl7ab_multiband_wire_advantages, R.string.handbook_dl7ab_multiband_wire_drawbacks,
        R.string.handbook_dl7ab_multiband_wire_pages, R.string.handbook_dl7ab_multiband_wire_wikipedia, BROADCAST_LONG_WIRE_WIKIPEDIA,
        artworkCaption = R.string.handbook_dl7ab_multiband_wire_caption),
    HORIZONTAL_VEE_BEAM("horizontal-vee-beam", R.string.handbook_horizontal_vee_beam_title, R.string.handbook_directional,
        R.string.handbook_horizontal_vee_beam_search, R.string.handbook_horizontal_vee_beam_summary,
        R.drawable.handbook_thumbnail_horizontal_vee_beam, R.drawable.handbook_horizontal_vee_beam_illustration,
        R.string.handbook_horizontal_vee_beam_illustration_description, R.string.handbook_horizontal_vee_beam_intro,
        R.string.handbook_horizontal_vee_beam_scenarios, R.string.handbook_horizontal_vee_beam_frequencies,
        R.string.handbook_horizontal_vee_beam_advantages, R.string.handbook_horizontal_vee_beam_drawbacks,
        R.string.handbook_horizontal_vee_beam_pages, R.string.handbook_horizontal_vee_beam_wikipedia, HORIZONTAL_VEE_BEAM_WIKIPEDIA,
        artworkCaption = R.string.handbook_horizontal_vee_beam_caption),
    TWO_TOWER_MEDIUM_WAVE_ARRAY("two-tower-medium-wave-array", R.string.handbook_two_tower_medium_wave_array_title, R.string.handbook_directional,
        R.string.handbook_two_tower_medium_wave_array_search, R.string.handbook_two_tower_medium_wave_array_summary,
        R.drawable.handbook_thumbnail_two_tower_medium_wave_array, R.drawable.handbook_two_tower_medium_wave_array_illustration,
        R.string.handbook_two_tower_medium_wave_array_illustration_description, R.string.handbook_two_tower_medium_wave_array_intro,
        R.string.handbook_two_tower_medium_wave_array_scenarios, R.string.handbook_two_tower_medium_wave_array_frequencies,
        R.string.handbook_two_tower_medium_wave_array_advantages, R.string.handbook_two_tower_medium_wave_array_drawbacks,
        R.string.handbook_two_tower_medium_wave_array_pages, R.string.handbook_two_tower_medium_wave_array_wikipedia, TWO_TOWER_MEDIUM_WAVE_ARRAY_WIKIPEDIA,
        secondaryFamily = R.string.handbook_special),
    GREGORIAN_SATELLITE_DISH("gregorian-satellite-dish", R.string.handbook_gregorian_satellite_dish_title, R.string.handbook_special,
        R.string.handbook_gregorian_satellite_dish_search, R.string.handbook_gregorian_satellite_dish_summary,
        R.drawable.handbook_thumbnail_gregorian_satellite_dish, R.drawable.handbook_gregorian_satellite_dish_illustration,
        R.string.handbook_gregorian_satellite_dish_illustration_description, R.string.handbook_gregorian_satellite_dish_intro,
        R.string.handbook_gregorian_satellite_dish_scenarios, R.string.handbook_gregorian_satellite_dish_frequencies,
        R.string.handbook_gregorian_satellite_dish_advantages, R.string.handbook_gregorian_satellite_dish_drawbacks,
        R.string.handbook_gregorian_satellite_dish_pages, R.string.handbook_gregorian_satellite_dish_wikipedia, GREGORIAN_WIKIPEDIA,
        secondaryFamily = R.string.handbook_directional),
    TV_UHF_TWENTY_FOUR_ELEMENT("tv-uhf-twenty-four-element", R.string.handbook_tv_uhf_twenty_four_element_title, R.string.handbook_directional,
        R.string.handbook_tv_uhf_twenty_four_element_search, R.string.handbook_tv_uhf_twenty_four_element_summary,
        R.drawable.handbook_thumbnail_tv_uhf_twenty_four_element, R.drawable.handbook_tv_uhf_twenty_four_element_illustration,
        R.string.handbook_tv_uhf_twenty_four_element_illustration_description, R.string.handbook_tv_uhf_twenty_four_element_intro,
        R.string.handbook_tv_uhf_twenty_four_element_scenarios, R.string.handbook_tv_uhf_twenty_four_element_frequencies,
        R.string.handbook_tv_uhf_twenty_four_element_advantages, R.string.handbook_tv_uhf_twenty_four_element_drawbacks,
        R.string.handbook_tv_uhf_twenty_four_element_pages, R.string.handbook_tv_uhf_twenty_four_element_wikipedia, TV_VHF_YAGI_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_UHF_SIXTEEN_ELEMENT("tv-uhf-sixteen-element", R.string.handbook_tv_uhf_sixteen_element_title, R.string.handbook_directional,
        R.string.handbook_tv_uhf_sixteen_element_search, R.string.handbook_tv_uhf_sixteen_element_summary,
        R.drawable.handbook_thumbnail_tv_uhf_sixteen_element, R.drawable.handbook_tv_uhf_sixteen_element_illustration,
        R.string.handbook_tv_uhf_sixteen_element_illustration_description, R.string.handbook_tv_uhf_sixteen_element_intro,
        R.string.handbook_tv_uhf_sixteen_element_scenarios, R.string.handbook_tv_uhf_sixteen_element_frequencies,
        R.string.handbook_tv_uhf_sixteen_element_advantages, R.string.handbook_tv_uhf_sixteen_element_drawbacks,
        R.string.handbook_tv_uhf_sixteen_element_pages, R.string.handbook_tv_uhf_sixteen_element_wikipedia, TV_VHF_YAGI_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_UHF_EIGHT_ELEMENT("tv-uhf-eight-element", R.string.handbook_tv_uhf_eight_element_title, R.string.handbook_directional,
        R.string.handbook_tv_uhf_eight_element_search, R.string.handbook_tv_uhf_eight_element_summary,
        R.drawable.handbook_thumbnail_tv_uhf_eight_element, R.drawable.handbook_tv_uhf_eight_element_illustration,
        R.string.handbook_tv_uhf_eight_element_illustration_description, R.string.handbook_tv_uhf_eight_element_intro,
        R.string.handbook_tv_uhf_eight_element_scenarios, R.string.handbook_tv_uhf_eight_element_frequencies,
        R.string.handbook_tv_uhf_eight_element_advantages, R.string.handbook_tv_uhf_eight_element_drawbacks,
        R.string.handbook_tv_uhf_eight_element_pages, R.string.handbook_tv_uhf_eight_element_wikipedia, TV_VHF_YAGI_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_VHF_TWO_BY_TWO_YAGI_ARRAY("tv-vhf-2x2-yagi-array", R.string.handbook_tv_vhf_2x2_yagi_array_title, R.string.handbook_directional,
        R.string.handbook_tv_vhf_2x2_yagi_array_search, R.string.handbook_tv_vhf_2x2_yagi_array_summary,
        R.drawable.handbook_thumbnail_tv_vhf_2x2_yagi_array, R.drawable.handbook_tv_vhf_2x2_yagi_array_illustration,
        R.string.handbook_tv_vhf_2x2_yagi_array_illustration_description, R.string.handbook_tv_vhf_2x2_yagi_array_intro,
        R.string.handbook_tv_vhf_2x2_yagi_array_scenarios, R.string.handbook_tv_vhf_2x2_yagi_array_frequencies,
        R.string.handbook_tv_vhf_2x2_yagi_array_advantages, R.string.handbook_tv_vhf_2x2_yagi_array_drawbacks,
        R.string.handbook_tv_vhf_2x2_yagi_array_pages, R.string.handbook_tv_vhf_2x2_yagi_array_wikipedia, FOUR_BAY_VHF_ARRAY_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_VHF_FOUR_TIER_YAGI("tv-vhf-four-tier-yagi", R.string.handbook_tv_vhf_four_tier_yagi_title, R.string.handbook_directional,
        R.string.handbook_tv_vhf_four_tier_yagi_search, R.string.handbook_tv_vhf_four_tier_yagi_summary,
        R.drawable.handbook_thumbnail_tv_vhf_four_tier_yagi, R.drawable.handbook_tv_vhf_four_tier_yagi_illustration,
        R.string.handbook_tv_vhf_four_tier_yagi_illustration_description, R.string.handbook_tv_vhf_four_tier_yagi_intro,
        R.string.handbook_tv_vhf_four_tier_yagi_scenarios, R.string.handbook_tv_vhf_four_tier_yagi_frequencies,
        R.string.handbook_tv_vhf_four_tier_yagi_advantages, R.string.handbook_tv_vhf_four_tier_yagi_drawbacks,
        R.string.handbook_tv_vhf_four_tier_yagi_pages, R.string.handbook_tv_vhf_four_tier_yagi_wikipedia, FOUR_BAY_VHF_ARRAY_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_VHF_TWO_TIER_YAGI("tv-vhf-two-tier-yagi", R.string.handbook_tv_vhf_two_tier_yagi_title, R.string.handbook_directional,
        R.string.handbook_tv_vhf_two_tier_yagi_search, R.string.handbook_tv_vhf_two_tier_yagi_summary,
        R.drawable.handbook_thumbnail_tv_vhf_two_tier_yagi, R.drawable.handbook_tv_vhf_two_tier_yagi_illustration,
        R.string.handbook_tv_vhf_two_tier_yagi_illustration_description, R.string.handbook_tv_vhf_two_tier_yagi_intro,
        R.string.handbook_tv_vhf_two_tier_yagi_scenarios, R.string.handbook_tv_vhf_two_tier_yagi_frequencies,
        R.string.handbook_tv_vhf_two_tier_yagi_advantages, R.string.handbook_tv_vhf_two_tier_yagi_drawbacks,
        R.string.handbook_tv_vhf_two_tier_yagi_pages, R.string.handbook_tv_vhf_two_tier_yagi_wikipedia, FOUR_BAY_VHF_ARRAY_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_VHF_TWELVE_ELEMENT_ARRAY("tv-vhf-twelve-element-array", R.string.handbook_tv_vhf_twelve_element_array_title, R.string.handbook_directional,
        R.string.handbook_tv_vhf_twelve_element_array_search, R.string.handbook_tv_vhf_twelve_element_array_summary,
        R.drawable.handbook_thumbnail_tv_vhf_twelve_element_array, R.drawable.handbook_tv_vhf_twelve_element_array_illustration,
        R.string.handbook_tv_vhf_twelve_element_array_illustration_description, R.string.handbook_tv_vhf_twelve_element_array_intro,
        R.string.handbook_tv_vhf_twelve_element_array_scenarios, R.string.handbook_tv_vhf_twelve_element_array_frequencies,
        R.string.handbook_tv_vhf_twelve_element_array_advantages, R.string.handbook_tv_vhf_twelve_element_array_drawbacks,
        R.string.handbook_tv_vhf_twelve_element_array_pages, R.string.handbook_tv_vhf_twelve_element_array_wikipedia, FOUR_BAY_VHF_ARRAY_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_VHF_TWENTY_ELEMENT("tv-vhf-twenty-element", R.string.handbook_tv_vhf_twenty_element_title, R.string.handbook_directional,
        R.string.handbook_tv_vhf_twenty_element_search, R.string.handbook_tv_vhf_twenty_element_summary,
        R.drawable.handbook_thumbnail_tv_vhf_twenty_element, R.drawable.handbook_tv_vhf_twenty_element_illustration,
        R.string.handbook_tv_vhf_twenty_element_illustration_description, R.string.handbook_tv_vhf_twenty_element_intro,
        R.string.handbook_tv_vhf_twenty_element_scenarios, R.string.handbook_tv_vhf_twenty_element_frequencies,
        R.string.handbook_tv_vhf_twenty_element_advantages, R.string.handbook_tv_vhf_twenty_element_drawbacks,
        R.string.handbook_tv_vhf_twenty_element_pages, R.string.handbook_tv_vhf_twenty_element_wikipedia, TV_VHF_YAGI_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_VHF_THIRTEEN_ELEMENT("tv-vhf-thirteen-element", R.string.handbook_tv_vhf_thirteen_element_title, R.string.handbook_directional,
        R.string.handbook_tv_vhf_thirteen_element_search, R.string.handbook_tv_vhf_thirteen_element_summary,
        R.drawable.handbook_thumbnail_tv_vhf_thirteen_element, R.drawable.handbook_tv_vhf_thirteen_element_illustration,
        R.string.handbook_tv_vhf_thirteen_element_illustration_description, R.string.handbook_tv_vhf_thirteen_element_intro,
        R.string.handbook_tv_vhf_thirteen_element_scenarios, R.string.handbook_tv_vhf_thirteen_element_frequencies,
        R.string.handbook_tv_vhf_thirteen_element_advantages, R.string.handbook_tv_vhf_thirteen_element_drawbacks,
        R.string.handbook_tv_vhf_thirteen_element_pages, R.string.handbook_tv_vhf_thirteen_element_wikipedia, TV_VHF_YAGI_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_VHF_NINE_ELEMENT("tv-vhf-nine-element", R.string.handbook_tv_vhf_nine_element_title, R.string.handbook_directional,
        R.string.handbook_tv_vhf_nine_element_search, R.string.handbook_tv_vhf_nine_element_summary,
        R.drawable.handbook_thumbnail_tv_vhf_nine_element, R.drawable.handbook_tv_vhf_nine_element_illustration,
        R.string.handbook_tv_vhf_nine_element_illustration_description, R.string.handbook_tv_vhf_nine_element_intro,
        R.string.handbook_tv_vhf_nine_element_scenarios, R.string.handbook_tv_vhf_nine_element_frequencies,
        R.string.handbook_tv_vhf_nine_element_advantages, R.string.handbook_tv_vhf_nine_element_drawbacks,
        R.string.handbook_tv_vhf_nine_element_pages, R.string.handbook_tv_vhf_nine_element_wikipedia, TV_VHF_YAGI_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_VHF_EIGHT_ELEMENT("tv-vhf-eight-element", R.string.handbook_tv_vhf_eight_element_title, R.string.handbook_directional,
        R.string.handbook_tv_vhf_eight_element_search, R.string.handbook_tv_vhf_eight_element_summary,
        R.drawable.handbook_thumbnail_tv_vhf_eight_element, R.drawable.handbook_tv_vhf_eight_element_illustration,
        R.string.handbook_tv_vhf_eight_element_illustration_description, R.string.handbook_tv_vhf_eight_element_intro,
        R.string.handbook_tv_vhf_eight_element_scenarios, R.string.handbook_tv_vhf_eight_element_frequencies,
        R.string.handbook_tv_vhf_eight_element_advantages, R.string.handbook_tv_vhf_eight_element_drawbacks,
        R.string.handbook_tv_vhf_eight_element_pages, R.string.handbook_tv_vhf_eight_element_wikipedia, TV_VHF_YAGI_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_VHF_SIX_ELEMENT("tv-vhf-six-element", R.string.handbook_tv_vhf_six_element_title, R.string.handbook_directional,
        R.string.handbook_tv_vhf_six_element_search, R.string.handbook_tv_vhf_six_element_summary,
        R.drawable.handbook_thumbnail_tv_vhf_six_element, R.drawable.handbook_tv_vhf_six_element_illustration,
        R.string.handbook_tv_vhf_six_element_illustration_description, R.string.handbook_tv_vhf_six_element_intro,
        R.string.handbook_tv_vhf_six_element_scenarios, R.string.handbook_tv_vhf_six_element_frequencies,
        R.string.handbook_tv_vhf_six_element_advantages, R.string.handbook_tv_vhf_six_element_drawbacks,
        R.string.handbook_tv_vhf_six_element_pages, R.string.handbook_tv_vhf_six_element_wikipedia, TV_VHF_YAGI_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_VHF_FOUR_ELEMENT("tv-vhf-four-element", R.string.handbook_tv_vhf_four_element_title, R.string.handbook_directional,
        R.string.handbook_tv_vhf_four_element_search, R.string.handbook_tv_vhf_four_element_summary,
        R.drawable.handbook_thumbnail_tv_vhf_four_element, R.drawable.handbook_tv_vhf_four_element_illustration,
        R.string.handbook_tv_vhf_four_element_illustration_description, R.string.handbook_tv_vhf_four_element_intro,
        R.string.handbook_tv_vhf_four_element_scenarios, R.string.handbook_tv_vhf_four_element_frequencies,
        R.string.handbook_tv_vhf_four_element_advantages, R.string.handbook_tv_vhf_four_element_drawbacks,
        R.string.handbook_tv_vhf_four_element_pages, R.string.handbook_tv_vhf_four_element_wikipedia, TV_VHF_YAGI_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_VHF_THREE_ELEMENT("tv-vhf-three-element", R.string.handbook_tv_vhf_three_element_title, R.string.handbook_directional,
        R.string.handbook_tv_vhf_three_element_search, R.string.handbook_tv_vhf_three_element_summary,
        R.drawable.handbook_thumbnail_tv_vhf_three_element, R.drawable.handbook_tv_vhf_three_element_illustration,
        R.string.handbook_tv_vhf_three_element_illustration_description, R.string.handbook_tv_vhf_three_element_intro,
        R.string.handbook_tv_vhf_three_element_scenarios, R.string.handbook_tv_vhf_three_element_frequencies,
        R.string.handbook_tv_vhf_three_element_advantages, R.string.handbook_tv_vhf_three_element_drawbacks,
        R.string.handbook_tv_vhf_three_element_pages, R.string.handbook_tv_vhf_three_element_wikipedia, TV_VHF_YAGI_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    TV_VHF_TWO_ELEMENT("tv-vhf-two-element", R.string.handbook_tv_vhf_two_element_title, R.string.handbook_directional,
        R.string.handbook_tv_vhf_two_element_search, R.string.handbook_tv_vhf_two_element_summary,
        R.drawable.handbook_thumbnail_tv_vhf_two_element, R.drawable.handbook_tv_vhf_two_element_illustration,
        R.string.handbook_tv_vhf_two_element_illustration_description, R.string.handbook_tv_vhf_two_element_intro,
        R.string.handbook_tv_vhf_two_element_scenarios, R.string.handbook_tv_vhf_two_element_frequencies,
        R.string.handbook_tv_vhf_two_element_advantages, R.string.handbook_tv_vhf_two_element_drawbacks,
        R.string.handbook_tv_vhf_two_element_pages, R.string.handbook_tv_vhf_two_element_wikipedia, TV_VHF_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    CAR_BROADCAST_TELESCOPIC_WHIP("car-broadcast-telescopic-whip", R.string.handbook_car_broadcast_telescopic_whip_title, R.string.handbook_special,
        R.string.handbook_car_broadcast_telescopic_whip_search, R.string.handbook_car_broadcast_telescopic_whip_summary,
        R.drawable.handbook_thumbnail_car_broadcast_telescopic_whip, R.drawable.handbook_car_broadcast_telescopic_whip_illustration,
        R.string.handbook_car_broadcast_telescopic_whip_illustration_description, R.string.handbook_car_broadcast_telescopic_whip_intro,
        R.string.handbook_car_broadcast_telescopic_whip_scenarios, R.string.handbook_car_broadcast_telescopic_whip_frequencies,
        R.string.handbook_car_broadcast_telescopic_whip_advantages, R.string.handbook_car_broadcast_telescopic_whip_drawbacks,
        R.string.handbook_car_broadcast_telescopic_whip_pages, R.string.handbook_car_broadcast_telescopic_whip_wikipedia, MOBILE_END_FED_HALF_WAVE_WIKIPEDIA, secondaryFamily = R.string.handbook_vertical, artworkCaption = R.string.handbook_car_broadcast_telescopic_whip_caption),
    DL2ANM_WIDEBAND_RECEIVE("dl2anm-wideband-receive", R.string.handbook_dl2anm_wideband_receive_title, R.string.handbook_broadband,
        R.string.handbook_dl2anm_wideband_receive_search, R.string.handbook_dl2anm_wideband_receive_summary,
        R.drawable.handbook_thumbnail_dl2anm_wideband_receive, R.drawable.handbook_dl2anm_wideband_receive_illustration,
        R.string.handbook_dl2anm_wideband_receive_illustration_description, R.string.handbook_dl2anm_wideband_receive_intro,
        R.string.handbook_dl2anm_wideband_receive_scenarios, R.string.handbook_dl2anm_wideband_receive_frequencies,
        R.string.handbook_dl2anm_wideband_receive_advantages, R.string.handbook_dl2anm_wideband_receive_drawbacks,
        R.string.handbook_dl2anm_wideband_receive_pages, R.string.handbook_dl2anm_wideband_receive_wikipedia, DL2ANM_WIKIPEDIA, secondaryFamily = R.string.handbook_special),
    BROADCAST_PASSIVE_WHIP("broadcast-passive-whip", R.string.handbook_broadcast_passive_whip_title, R.string.handbook_special,
        R.string.handbook_broadcast_passive_whip_search, R.string.handbook_broadcast_passive_whip_summary,
        R.drawable.handbook_thumbnail_broadcast_passive_whip, R.drawable.handbook_broadcast_passive_whip_illustration,
        R.string.handbook_broadcast_passive_whip_illustration_description, R.string.handbook_broadcast_passive_whip_intro,
        R.string.handbook_broadcast_passive_whip_scenarios, R.string.handbook_broadcast_passive_whip_frequencies,
        R.string.handbook_broadcast_passive_whip_advantages, R.string.handbook_broadcast_passive_whip_drawbacks,
        R.string.handbook_broadcast_passive_whip_pages, R.string.handbook_broadcast_passive_whip_wikipedia, MOBILE_END_FED_HALF_WAVE_WIKIPEDIA, secondaryFamily = R.string.handbook_vertical),
    BROADCAST_LONG_WIRE_TRANSFORMER("broadcast-long-wire-transformer", R.string.handbook_broadcast_long_wire_transformer_title, R.string.handbook_special,
        R.string.handbook_broadcast_long_wire_transformer_search, R.string.handbook_broadcast_long_wire_transformer_summary,
        R.drawable.handbook_thumbnail_broadcast_long_wire_transformer, R.drawable.handbook_broadcast_long_wire_transformer_illustration,
        R.string.handbook_broadcast_long_wire_transformer_illustration_description, R.string.handbook_broadcast_long_wire_transformer_intro,
        R.string.handbook_broadcast_long_wire_transformer_scenarios, R.string.handbook_broadcast_long_wire_transformer_frequencies,
        R.string.handbook_broadcast_long_wire_transformer_advantages, R.string.handbook_broadcast_long_wire_transformer_drawbacks,
        R.string.handbook_broadcast_long_wire_transformer_pages, R.string.handbook_broadcast_long_wire_transformer_wikipedia, BROADCAST_LONG_WIRE_WIKIPEDIA),
    BROADCAST_T_RECEIVE_WIRE("broadcast-t-receive-wire", R.string.handbook_broadcast_t_receive_wire_title, R.string.handbook_special,
        R.string.handbook_broadcast_t_receive_wire_search, R.string.handbook_broadcast_t_receive_wire_summary,
        R.drawable.handbook_thumbnail_broadcast_t_receive_wire, R.drawable.handbook_broadcast_t_receive_wire_illustration,
        R.string.handbook_broadcast_t_receive_wire_illustration_description, R.string.handbook_broadcast_t_receive_wire_intro,
        R.string.handbook_broadcast_t_receive_wire_scenarios, R.string.handbook_broadcast_t_receive_wire_frequencies,
        R.string.handbook_broadcast_t_receive_wire_advantages, R.string.handbook_broadcast_t_receive_wire_drawbacks,
        R.string.handbook_broadcast_t_receive_wire_pages, R.string.handbook_broadcast_t_receive_wire_wikipedia, BROADCAST_T_WIRE_WIKIPEDIA, secondaryFamily = R.string.handbook_vertical),
    CB_MINI_PHASED_BEAM_27("cb-mini-phased-beam-27", R.string.handbook_cb_mini_phased_beam_27_title, R.string.handbook_directional,
        R.string.handbook_cb_mini_phased_beam_27_search, R.string.handbook_cb_mini_phased_beam_27_summary,
        R.drawable.handbook_thumbnail_cb_mini_phased_beam_27, R.drawable.handbook_cb_mini_phased_beam_27_illustration,
        R.string.handbook_cb_mini_phased_beam_27_illustration_description, R.string.handbook_cb_mini_phased_beam_27_intro,
        R.string.handbook_cb_mini_phased_beam_27_scenarios, R.string.handbook_cb_mini_phased_beam_27_frequencies,
        R.string.handbook_cb_mini_phased_beam_27_advantages, R.string.handbook_cb_mini_phased_beam_27_drawbacks,
        R.string.handbook_cb_mini_phased_beam_27_pages, R.string.handbook_cb_mini_phased_beam_27_wikipedia, CB_MINI_PHASED_BEAM_WIKIPEDIA, artworkCaption = R.string.handbook_cb_mini_phased_beam_27_caption),
    HANDHELD_CB_WHIP_27("handheld-cb-whip-27", R.string.handbook_handheld_cb_whip_27_title, R.string.handbook_vertical,
        R.string.handbook_handheld_cb_whip_27_search, R.string.handbook_handheld_cb_whip_27_summary,
        R.drawable.handbook_thumbnail_handheld_cb_whip_27, R.drawable.handbook_handheld_cb_whip_27_illustration,
        R.string.handbook_handheld_cb_whip_27_illustration_description, R.string.handbook_handheld_cb_whip_27_intro,
        R.string.handbook_handheld_cb_whip_27_scenarios, R.string.handbook_handheld_cb_whip_27_frequencies,
        R.string.handbook_handheld_cb_whip_27_advantages, R.string.handbook_handheld_cb_whip_27_drawbacks,
        R.string.handbook_handheld_cb_whip_27_pages, R.string.handbook_handheld_cb_whip_27_wikipedia, HANDHELD_CB_WHIP_WIKIPEDIA),
    MOBILE_CB_LOADED_WHIP_27("mobile-cb-loaded-whip-27", R.string.handbook_mobile_cb_loaded_whip_27_title, R.string.handbook_vertical,
        R.string.handbook_mobile_cb_loaded_whip_27_search, R.string.handbook_mobile_cb_loaded_whip_27_summary,
        R.drawable.handbook_thumbnail_mobile_cb_loaded_whip_27, R.drawable.handbook_mobile_cb_loaded_whip_27_illustration,
        R.string.handbook_mobile_cb_loaded_whip_27_illustration_description, R.string.handbook_mobile_cb_loaded_whip_27_intro,
        R.string.handbook_mobile_cb_loaded_whip_27_scenarios, R.string.handbook_mobile_cb_loaded_whip_27_frequencies,
        R.string.handbook_mobile_cb_loaded_whip_27_advantages, R.string.handbook_mobile_cb_loaded_whip_27_drawbacks,
        R.string.handbook_mobile_cb_loaded_whip_27_pages, R.string.handbook_mobile_cb_loaded_whip_27_wikipedia, HANDHELD_CB_WHIP_WIKIPEDIA),
    CB_BASE_FIVE_EIGHTHS_27("cb-base-five-eighths-27", R.string.handbook_cb_base_five_eighths_27_title, R.string.handbook_vertical,
        R.string.handbook_cb_base_five_eighths_27_search, R.string.handbook_cb_base_five_eighths_27_summary,
        R.drawable.handbook_thumbnail_cb_base_five_eighths_27, R.drawable.handbook_cb_base_five_eighths_27_illustration,
        R.string.handbook_cb_base_five_eighths_27_illustration_description, R.string.handbook_cb_base_five_eighths_27_intro,
        R.string.handbook_cb_base_five_eighths_27_scenarios, R.string.handbook_cb_base_five_eighths_27_frequencies,
        R.string.handbook_cb_base_five_eighths_27_advantages, R.string.handbook_cb_base_five_eighths_27_drawbacks,
        R.string.handbook_cb_base_five_eighths_27_pages, R.string.handbook_cb_base_five_eighths_27_wikipedia, CB_BASE_FIVE_EIGHTHS_WIKIPEDIA),
    W1HBQ_CURTAIN_QUAD("w1hbq-curtain-quad", R.string.handbook_w1hbq_curtain_quad_title, R.string.handbook_directional,
        R.string.handbook_w1hbq_curtain_quad_search, R.string.handbook_w1hbq_curtain_quad_summary,
        R.drawable.handbook_thumbnail_w1hbq_curtain_quad, R.drawable.handbook_w1hbq_curtain_quad_illustration,
        R.string.handbook_w1hbq_curtain_quad_illustration_description, R.string.handbook_w1hbq_curtain_quad_intro,
        R.string.handbook_w1hbq_curtain_quad_scenarios, R.string.handbook_w1hbq_curtain_quad_frequencies,
        R.string.handbook_w1hbq_curtain_quad_advantages, R.string.handbook_w1hbq_curtain_quad_drawbacks,
        R.string.handbook_w1hbq_curtain_quad_pages, R.string.handbook_w1hbq_curtain_quad_wikipedia, W1HBQ_WIKIPEDIA),
    DL6MH_REFLECTOR_ARRAY("dl6mh-reflector-array", R.string.handbook_dl6mh_reflector_array_title, R.string.handbook_directional,
        R.string.handbook_dl6mh_reflector_array_search, R.string.handbook_dl6mh_reflector_array_summary,
        R.drawable.handbook_thumbnail_dl6mh_reflector_array, R.drawable.handbook_dl6mh_reflector_array_illustration,
        R.string.handbook_dl6mh_reflector_array_illustration_description, R.string.handbook_dl6mh_reflector_array_intro,
        R.string.handbook_dl6mh_reflector_array_scenarios, R.string.handbook_dl6mh_reflector_array_frequencies,
        R.string.handbook_dl6mh_reflector_array_advantages, R.string.handbook_dl6mh_reflector_array_drawbacks,
        R.string.handbook_dl6mh_reflector_array_pages, R.string.handbook_dl6mh_reflector_array_wikipedia, STACKED_REFLECTOR_WIKIPEDIA,
        artworkCaption = R.string.handbook_dl6mh_reflector_array_artwork_caption),
}

internal val handbookAntennasById = HandbookAntenna.entries.associateBy { it.id }

internal class HandbookBookmarkControls(
    val savedIds: Set<String>,
    val onSetSaved: (HandbookAntenna, Boolean) -> Unit,
)

internal val LocalHandbookBookmarkControls = compositionLocalOf<HandbookBookmarkControls?> { null }

@Composable
private fun HandbookBookmarkButton(antenna: HandbookAntenna) {
    val controls = LocalHandbookBookmarkControls.current ?: return
    val saved = antenna.catalogVariants.any { it.id in controls.savedIds }
    OutlinedButton(
        modifier = Modifier.heightIn(min = 48.dp).testTag("handbook-toggle-bookmark"),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        onClick = { controls.onSetSaved(antenna, !saved) },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painterResource(if (saved) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark_outline),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Text(stringResource(if (saved) R.string.handbook_bookmark_remove else R.string.handbook_bookmark_add))
        }
    }
}

@Composable
internal fun HandbookCardScreen(
    initialAntenna: HandbookAntenna,
    onOpenCalculator: (() -> Unit)? = null,
    onOpenRelated: (() -> Unit)? = null,
    onOpenHb9cvPublished: (() -> Unit)? = null,
    showVehicleGuideFirst: Boolean = false,
) {
    val variants = initialAntenna.catalogVariants
    var selectedId by rememberSaveable(initialAntenna.id) { mutableStateOf(initialAntenna.id) }
    val antenna = variants.firstOrNull { it.id == selectedId } ?: initialAntenna
    var showArtwork by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val title = stringResource(antenna.title)
    val feedbackSubject = stringResource(R.string.handbook_feedback_subject, title)
    val description = stringResource(antenna.description)
    val dipole = antenna == HandbookAntenna.DIPOLE
    val constructionExampleAnchor = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberPageScrollState())
            .padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 20.dp)
            .testTag("handbook-${antenna.id}"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(antenna.family),
            style = MaterialTheme.typography.bodyMedium,
            color = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
                Color(0xFF91B5CC)
            } else {
                Color(0xFF466579)
            },
            modifier = Modifier.testTag("handbook-card-family"),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            HandbookBookmarkButton(antenna)
            OutlinedButton(
                onClick = { openHandbookFeedback(context, feedbackSubject) },
                modifier = Modifier.heightIn(min = 48.dp).testTag("handbook-send-feedback"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(R.drawable.ic_mail_outline),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(stringResource(R.string.handbook_send_feedback))
                }
            }
        }
        if (variants.size > 1) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (variant in variants) {
                    FilterChip(
                        selected = variant == antenna,
                        onClick = { selectedId = variant.id },
                        label = { Text(stringResource(variant.catalogVariantLabel)) },
                        modifier = Modifier.testTag("handbook-variant-${variant.id}"),
                    )
                }
            }
        }
        if (antenna == HandbookAntenna.MOBILE_UHF_COLLINEAR && showVehicleGuideFirst) VehicleRadiationGuide()
        if (antenna == HandbookAntenna.RHOMBIC) {
            Text(
                stringResource(R.string.handbook_open_rhombic_terminated_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
        }
        if (antenna == HandbookAntenna.HEXBEAM) {
            HexbeamGallery()
        } else Image(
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
                if (antenna == HandbookAntenna.HEXBEAM) HexbeamHandbookPanel()
                if (antenna == HandbookAntenna.YAGI) {
                    TextButton(
                        onClick = { scope.launch { constructionExampleAnchor.bringIntoView() } },
                        modifier = Modifier.testTag("handbook-yagi-2m-jump"),
                    ) {
                        Text(stringResource(R.string.handbook_yagi_2m_title))
                    }
                }
                if (antenna == HandbookAntenna.HF_FAN_DIPOLE) {
                    TextButton(
                        onClick = { scope.launch { constructionExampleAnchor.bringIntoView() } },
                        modifier = Modifier.testTag("handbook-fan-dipole-parallel-jump"),
                    ) {
                        Text(stringResource(R.string.handbook_hf_fan_dipole_parallel_title))
                    }
                }
                if (antenna == HandbookAntenna.PRIME_FOCUS_SATELLITE_DISH) {
                    TextButton(onClick = { scope.launch { constructionExampleAnchor.bringIntoView() } }) {
                        Text(stringResource(R.string.handbook_csa_dish_title))
                    }
                }
                antenna.artworkCaption?.let { caption ->
                    Text(
                        text = stringResource(caption),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HandbookFacts(antenna)
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        when (antenna) {
                            HandbookAntenna.DIPOLE -> SharedHandbookSections(R.array.handbook_dipole_sections)
                            HandbookAntenna.GROUND_PLANE -> SharedHandbookSections(R.array.handbook_ground_plane_sections)
                            HandbookAntenna.J_POLE -> SharedHandbookSections(R.array.handbook_jpole_sections)
                            HandbookAntenna.SLIM_JIM -> SharedHandbookSections(R.array.handbook_slim_jim_sections)
                            HandbookAntenna.QUAD -> SharedHandbookSections(R.array.handbook_quad_sections)
                            HandbookAntenna.DELTA -> SharedHandbookSections(R.array.handbook_delta_sections)
                            HandbookAntenna.HB9CV -> SharedHandbookSections(R.array.handbook_hb9cv_sections)
                            HandbookAntenna.YAGI -> SharedHandbookSections(R.array.handbook_yagi_sections, R.string.handbook_yagi_2m_title, Modifier.bringIntoViewRequester(constructionExampleAnchor).testTag("handbook-yagi-2m-example"))
                            HandbookAntenna.INVERTED_V -> SharedHandbookSections(R.array.handbook_inverted_sections)
                            HandbookAntenna.MOXON -> SharedHandbookSections(R.array.handbook_moxon_sections)
                            HandbookAntenna.HEXBEAM -> SharedHandbookSections(R.array.handbook_hexbeam_sections)
                            HandbookAntenna.HALO -> SharedHandbookSections(R.array.handbook_halo_sections)
                            HandbookAntenna.TRAP -> SharedHandbookSections(R.array.handbook_trap_sections)
                            HandbookAntenna.CANTENNA -> SharedHandbookSections(R.array.handbook_cantenna_sections)
                            HandbookAntenna.DISCONE -> SharedHandbookSections(R.array.handbook_discone_sections)
                            HandbookAntenna.FOLDED -> SharedHandbookSections(R.array.handbook_folded_sections)
                            HandbookAntenna.G5RV -> SharedHandbookSections(R.array.handbook_g5rv_sections)
                            HandbookAntenna.ZS6BKW -> SharedHandbookSections(R.array.handbook_zs6bkw_sections)
                            HandbookAntenna.LPDA -> SharedHandbookSections(R.array.handbook_lpda_sections)
                            HandbookAntenna.BICONICAL -> SharedHandbookSections(R.array.handbook_biconical_sections)
                            HandbookAntenna.T2FD -> SharedHandbookSections(R.array.handbook_t2fd_sections)
                            HandbookAntenna.RHOMBIC -> SharedHandbookSections(R.array.handbook_rhombic_sections)
                            HandbookAntenna.BEVERAGE -> SharedHandbookSections(R.array.handbook_beverage_sections)
                            HandbookAntenna.SMALL_LOOP -> SharedHandbookSections(R.array.handbook_small_loop_sections)
                            HandbookAntenna.TURNSTILE -> SharedHandbookSections(R.array.handbook_turnstile_sections)
                            HandbookAntenna.AXIAL_HELIX -> SharedHandbookSections(R.array.handbook_axial_helix_sections)
                            HandbookAntenna.QUAGI -> SharedHandbookSections(R.array.handbook_quagi_sections)
                            HandbookAntenna.DOUBLE_QUAD -> SharedHandbookSections(R.array.handbook_double_quad_sections)
                            HandbookAntenna.DIRECTIONAL_DELTA -> SharedHandbookSections(R.array.handbook_directional_delta_sections)
                            HandbookAntenna.BIG_WHEEL -> SharedHandbookSections(R.array.handbook_big_wheel_sections)
                            HandbookAntenna.BATWING -> SharedHandbookSections(R.array.handbook_batwing_sections)
                            HandbookAntenna.ALFORD -> SharedHandbookSections(R.array.handbook_alford_sections)
                            HandbookAntenna.MALTESE_CROSS -> SharedHandbookSections(R.array.handbook_maltese_cross_sections)
                            HandbookAntenna.PAIRED_HELIX -> SharedHandbookSections(R.array.handbook_paired_helix_sections)
                            HandbookAntenna.DL7QZ -> SharedHandbookSections(R.array.handbook_dl7qz_sections)
                            HandbookAntenna.BOW_TIE -> SharedHandbookSections(R.array.handbook_bow_tie_sections)
                            HandbookAntenna.ROD_FAN -> SharedHandbookSections(R.array.handbook_rod_fan_sections)
                            HandbookAntenna.ANGLED_PLANAR -> SharedHandbookSections(R.array.handbook_angled_planar_sections)
                            HandbookAntenna.FLAT_REFLECTOR -> SharedHandbookSections(R.array.handbook_flat_reflector_sections)
                            HandbookAntenna.STACKED_REFLECTOR -> SharedHandbookSections(R.array.handbook_stacked_reflector_sections)
                            HandbookAntenna.CORNER_REFLECTOR -> SharedHandbookSections(R.array.handbook_corner_reflector_sections)
                            HandbookAntenna.LONG_BACKFIRE -> SharedHandbookSections(R.array.handbook_long_backfire_sections)
                            HandbookAntenna.SHORT_BACKFIRE -> SharedHandbookSections(R.array.handbook_short_backfire_sections)
                            HandbookAntenna.PLANAR_SLOT -> SharedHandbookSections(R.array.handbook_planar_slot_sections)
                            HandbookAntenna.FOLDED_SLOT -> SharedHandbookSections(R.array.handbook_folded_slot_sections)
                            HandbookAntenna.CYLINDRICAL_SLOT -> SharedHandbookSections(R.array.handbook_cylindrical_slot_sections)
                            HandbookAntenna.CONTOUR_SLOT -> SharedHandbookSections(R.array.handbook_contour_slot_sections)
                            HandbookAntenna.FIVE_EIGHTHS -> SharedHandbookSections(R.array.handbook_five_eighths_sections)
                            HandbookAntenna.VERTICAL_COLLINEAR -> SharedHandbookSections(R.array.handbook_vertical_collinear_sections)
                            HandbookAntenna.DDRR -> SharedHandbookSections(R.array.handbook_ddrr_sections)
                            HandbookAntenna.X_QUAD -> SharedHandbookSections(R.array.handbook_x_quad_sections)
                            HandbookAntenna.DIRECTIONAL_VHF_RING -> SharedHandbookSections(R.array.handbook_directional_vhf_ring_sections)
                            HandbookAntenna.WINDOW_QUAD -> SharedHandbookSections(R.array.handbook_window_quad_sections)
                            HandbookAntenna.MOBILE_HF_WHIP -> SharedHandbookSections(R.array.handbook_mobile_hf_whip_sections)
                            HandbookAntenna.FERRITE_ROD -> SharedHandbookSections(R.array.handbook_ferrite_rod_sections)
                            HandbookAntenna.ACTIVE_MONOPOLE -> SharedHandbookSections(R.array.handbook_active_monopole_sections)
                            HandbookAntenna.ACTIVE_LOOP -> SharedHandbookSections(R.array.handbook_active_loop_sections)
                            HandbookAntenna.WINDOM -> SharedHandbookSections(R.array.handbook_windom_sections)
                            HandbookAntenna.END_FED_ZEPP -> SharedHandbookSections(R.array.handbook_end_fed_zepp_sections)
                            HandbookAntenna.FUCHS -> SharedHandbookSections(R.array.handbook_fuchs_sections)
                            HandbookAntenna.EXTENDED_DOUBLE_ZEPP -> SharedHandbookSections(R.array.handbook_extended_double_zepp_sections)
                            HandbookAntenna.INVERTED_L_WIRE -> SharedHandbookSections(R.array.handbook_inverted_l_wire_sections)
                            HandbookAntenna.TERMINATED_V -> SharedHandbookSections(R.array.handbook_terminated_v_sections)
                            HandbookAntenna.BRUCE_ARRAY -> SharedHandbookSections(R.array.handbook_bruce_array_sections)
                            HandbookAntenna.STERBA_CURTAIN -> SharedHandbookSections(R.array.handbook_sterba_curtain_sections)
                            HandbookAntenna.W8JK -> SharedHandbookSections(R.array.handbook_w8jk_sections)
                            HandbookAntenna.ZL_SPECIAL -> SharedHandbookSections(R.array.handbook_zl_special_sections)
                            HandbookAntenna.REVERSIBLE_BEAM -> SharedHandbookSections(R.array.handbook_reversible_beam_sections)
                            HandbookAntenna.G6LX_RECTANGULAR_LOOP -> SharedHandbookSections(R.array.handbook_g6lx_rectangular_loop_sections)
                            HandbookAntenna.G4ZU_BIRDCAGE -> SharedHandbookSections(R.array.handbook_g4zu_birdcage_sections)
                            HandbookAntenna.DL2FA_DRIVEN_QUAD -> SharedHandbookSections(R.array.handbook_dl2fa_driven_quad_sections)
                            HandbookAntenna.SWISS_QUAD -> SharedHandbookSections(R.array.handbook_swiss_quad_sections)
                            HandbookAntenna.DJ4VM_MULTIBAND_QUAD -> SharedHandbookSections(R.array.handbook_dj4vm_multiband_quad_sections)
                            HandbookAntenna.VK2AOU_TRIBAND_QUAD -> SharedHandbookSections(R.array.handbook_vk2aou_triband_quad_sections)
                            HandbookAntenna.COMPACT_DUAL_BAND_DELTA -> SharedHandbookSections(R.array.handbook_compact_dual_band_delta_sections)
                            HandbookAntenna.WA0UDJ_TRIBAND_DELTA -> SharedHandbookSections(R.array.handbook_wa0udj_triband_delta_sections)
                            HandbookAntenna.HB9ADQ_MULTIBAND_DELTA -> SharedHandbookSections(R.array.handbook_hb9adq_multiband_delta_sections)
                            HandbookAntenna.KH6OR_DUAL_BAND_YAGI -> SharedHandbookSections(R.array.handbook_kh6or_dual_band_yagi_sections)
                            HandbookAntenna.W8FYR_DUAL_BAND_YAGI -> SharedHandbookSections(R.array.handbook_w8fyr_dual_band_yagi_sections)
                            HandbookAntenna.W4KFC_DUAL_BAND_YAGI -> SharedHandbookSections(R.array.handbook_w4kfc_dual_band_yagi_sections)
                            HandbookAntenna.VK2AZN -> SharedHandbookSections(R.array.handbook_vk2azn_sections)
                            HandbookAntenna.VK2AZN_DUAL -> SharedHandbookSections(R.array.handbook_vk2azn_dual_sections)
                            HandbookAntenna.TRAP_VERTICAL -> SharedHandbookSections(R.array.handbook_trap_vertical_sections)
                            HandbookAntenna.DK9FN -> SharedHandbookSections(R.array.handbook_dk9fn_sections)
                            HandbookAntenna.W1JF -> SharedHandbookSections(R.array.handbook_w1jf_sections)
                            HandbookAntenna.HALF_WAVE_DDRR -> SharedHandbookSections(R.array.handbook_half_wave_ddrr_sections)
                            HandbookAntenna.VERTICAL_T2FD -> SharedHandbookSections(R.array.handbook_vertical_t2fd_sections)
                            HandbookAntenna.W5WEU -> SharedHandbookSections(R.array.handbook_w5weu_sections)
                            HandbookAntenna.TLDL -> SharedHandbookSections(R.array.handbook_tldl_sections)
                            HandbookAntenna.HALF_DELTA -> SharedHandbookSections(R.array.handbook_half_delta_sections)
                            HandbookAntenna.PA0LU -> SharedHandbookSections(R.array.handbook_pa0lu_sections)
                            HandbookAntenna.QH_BEAM -> SharedHandbookSections(R.array.handbook_qh_beam_sections)
                            HandbookAntenna.DL6WD_DELTA -> SharedHandbookSections(R.array.handbook_dl6wd_delta_sections)
                            HandbookAntenna.DL4KCJ_HELIX -> SharedHandbookSections(R.array.handbook_dl4kcj_helix_sections)
                            HandbookAntenna.FERRIS_WHEEL -> SharedHandbookSections(R.array.handbook_ferris_wheel_sections)
                            HandbookAntenna.AMA2_DK5CZ -> SharedHandbookSections(R.array.handbook_ama2_dk5cz_sections)
                            HandbookAntenna.EMGL_DL2FA -> SharedHandbookSections(R.array.handbook_emgl_dl2fa_sections)
                            HandbookAntenna.DK1MM_SIX_METER_LOOP -> SharedHandbookSections(R.array.handbook_dk1mm_six_meter_loop_sections)
                            HandbookAntenna.G0JXU_MOBILE_LOOP -> SharedHandbookSections(R.array.handbook_g0jxu_mobile_loop_sections)
                            HandbookAntenna.W5QJR_OCTAGONAL_LOOP -> SharedHandbookSections(R.array.handbook_w5qjr_octagonal_loop_sections)
                            HandbookAntenna.G2BZQ_TOP_BAND_FERRITER -> SharedHandbookSections(R.array.handbook_g2bzq_top_band_ferriter_sections)
                            HandbookAntenna.DL7PE_SQUARE_LOOP -> SharedHandbookSections(R.array.handbook_dl7pe_square_loop_sections)
                            HandbookAntenna.DL6RAL_COPPER_LOOP -> SharedHandbookSections(R.array.handbook_dl6ral_copper_loop_sections)
                            HandbookAntenna.DF8UL_MOVING_PLATE_LOOP -> SharedHandbookSections(R.array.handbook_df8ul_moving_plate_loop_sections)
                            HandbookAntenna.YAGI_145_FOLDED -> SharedHandbookSections(R.array.handbook_yagi_145_folded_sections)
                            HandbookAntenna.YAGI_145_NARROW -> SharedHandbookSections(R.array.handbook_yagi_145_narrow_sections)
                            HandbookAntenna.YAGI_145_SIX -> SharedHandbookSections(R.array.handbook_yagi_145_six_sections)
                            HandbookAntenna.YAGI_145_NINE -> SharedHandbookSections(R.array.handbook_yagi_145_nine_sections)
                            HandbookAntenna.YAGI_70CM_FOUR -> SharedHandbookSections(R.array.handbook_yagi_70cm_four_sections)
                            HandbookAntenna.YAGI_70CM_SIX -> SharedHandbookSections(R.array.handbook_yagi_70cm_six_sections)
                            HandbookAntenna.YAGI_DL2RSX -> SharedHandbookSections(R.array.handbook_yagi_dl2rsx_sections)
                            HandbookAntenna.YAGI_DL6WU_2M -> SharedHandbookSections(R.array.handbook_yagi_dl6wu_2m_sections)
                            HandbookAntenna.YAGI_2M_PORTABLE_SEVEN -> SharedHandbookSections(R.array.handbook_yagi_2m_portable_seven_sections)
                            HandbookAntenna.YAGI_OK1DE -> SharedHandbookSections(R.array.handbook_yagi_ok1de_sections)
                            HandbookAntenna.YAGI_DL6WU_70CM -> SharedHandbookSections(R.array.handbook_yagi_dl6wu_70cm_sections)
                            HandbookAntenna.YAGI_70CM_WIDE -> SharedHandbookSections(R.array.handbook_yagi_70cm_wide_sections)
                            HandbookAntenna.FOUR_BAY_VHF_ARRAY -> SharedHandbookSections(R.array.handbook_four_bay_vhf_array_sections)
                            HandbookAntenna.FOUR_BAY_REFLECTOR_ARRAY -> SharedHandbookSections(R.array.handbook_four_bay_reflector_array_sections)
                            HandbookAntenna.THREE_BAY_VHF_ARRAY -> SharedHandbookSections(R.array.handbook_three_bay_vhf_array_sections)
                            HandbookAntenna.FIVE_BAY_VHF_ARRAY -> SharedHandbookSections(R.array.handbook_five_bay_vhf_array_sections)
                            HandbookAntenna.SECTIONED_VHF_ARRAY -> SharedHandbookSections(R.array.handbook_sectioned_vhf_array_sections)
                            HandbookAntenna.TWELVE_ELEMENT_VHF_ARRAY -> SharedHandbookSections(R.array.handbook_twelve_element_vhf_array_sections)
                            HandbookAntenna.SIXTEEN_ELEMENT_VHF_ARRAY -> SharedHandbookSections(R.array.handbook_sixteen_element_vhf_array_sections)
                            HandbookAntenna.TWELVE_ELEMENT_UHF_ARRAY -> SharedHandbookSections(R.array.handbook_twelve_element_uhf_array_sections)
                            HandbookAntenna.HB9CV_FOUR_BAY -> SharedHandbookSections(R.array.handbook_hb9cv_four_bay_sections)
                            HandbookAntenna.HB9CV_FOUR_BAY_VERTICAL -> SharedHandbookSections(R.array.handbook_hb9cv_four_bay_vertical_sections)
                            HandbookAntenna.DL2RSX_TWO_BAY -> SharedHandbookSections(R.array.handbook_dl2rsx_two_bay_sections)
                            HandbookAntenna.DL2RSX_SIDE_BY_SIDE -> SharedHandbookSections(R.array.handbook_dl2rsx_side_by_side_sections)
                            HandbookAntenna.DL2RSX_FOUR_BAY -> SharedHandbookSections(R.array.handbook_dl2rsx_four_bay_sections)
                            HandbookAntenna.DL2RSX_MATRIX -> SharedHandbookSections(R.array.handbook_dl2rsx_matrix_sections)
                            HandbookAntenna.DL2RSX_SIX -> SharedHandbookSections(R.array.handbook_dl2rsx_six_sections)
                            HandbookAntenna.OH2EW_6X6 -> SharedHandbookSections(R.array.handbook_oh2ew_6x6_sections)
                            HandbookAntenna.SHORT_YAGI_4X4 -> SharedHandbookSections(R.array.handbook_short_yagi_4x4_sections)
                            HandbookAntenna.DL7KM_2M -> SharedHandbookSections(R.array.handbook_dl7km_2m_sections)
                            HandbookAntenna.DL7KM_70CM -> SharedHandbookSections(R.array.handbook_dl7km_70cm_sections)
                            HandbookAntenna.COAXIAL_J_POLE -> SharedHandbookSections(R.array.handbook_coaxial_j_pole_sections)
                            HandbookAntenna.WB0QH_COLLINEAR -> SharedHandbookSections(R.array.handbook_wb0qh_collinear_sections)
                            HandbookAntenna.RINGO_RANGER -> SharedHandbookSections(R.array.handbook_ringo_ranger_sections)
                            HandbookAntenna.ISOPOLE -> SharedHandbookSections(R.array.handbook_isopole_sections)
                            HandbookAntenna.HALO_145 -> SharedHandbookSections(R.array.handbook_halo_145_sections)
                            HandbookAntenna.ANGULAR_FOLDED_DIPOLE -> SharedHandbookSections(R.array.handbook_angular_folded_dipole_sections)
                            HandbookAntenna.G3JVQ_TWISTER -> SharedHandbookSections(R.array.handbook_g3jvq_twister_sections)
                            HandbookAntenna.SEVEN_ELEMENT_CROSS_YAGI -> SharedHandbookSections(R.array.handbook_seven_element_cross_yagi_sections)
                            HandbookAntenna.STAGGERED_CROSS_YAGI -> SharedHandbookSections(R.array.handbook_staggered_cross_yagi_sections)
                            HandbookAntenna.TRANSVERSE_CROSS_YAGI -> SharedHandbookSections(R.array.handbook_transverse_cross_yagi_sections)
                            HandbookAntenna.V_MEANDER_LPA -> SharedHandbookSections(R.array.handbook_v_meander_lpa_sections)
                            HandbookAntenna.TRIANGULAR_V_LPA -> SharedHandbookSections(R.array.handbook_triangular_v_lpa_sections)
                            HandbookAntenna.SHORT_NORMAL_HELIX -> SharedHandbookSections(R.array.handbook_short_normal_helix_sections)
                            HandbookAntenna.DOUBLE_NORMAL_HELIX -> SharedHandbookSections(R.array.handbook_double_normal_helix_sections)
                            HandbookAntenna.HELIKON -> SharedHandbookSections(R.array.handbook_helikon_sections)
                            HandbookAntenna.STACKED_V_UHF -> SharedHandbookSections(R.array.handbook_stacked_v_uhf_sections)
                            HandbookAntenna.UHF_RHOMBIC -> SharedHandbookSections(R.array.handbook_uhf_rhombic_sections)
                            HandbookAntenna.STACKED_DOUBLE_QUAD -> SharedHandbookSections(R.array.handbook_stacked_double_quad_sections)
                            HandbookAntenna.FOUR_DOUBLE_QUAD_ARRAY -> SharedHandbookSections(R.array.handbook_four_double_quad_array_sections)
                            HandbookAntenna.DOUBLE_DIAMOND_RADIATOR -> SharedHandbookSections(R.array.handbook_double_diamond_radiator_sections)
                            HandbookAntenna.DL7KM_HYBRID_DOUBLE_QUAD -> SharedHandbookSections(R.array.handbook_dl7km_hybrid_double_quad_sections)
                            HandbookAntenna.DL7KM_HYBRID_PAIR -> SharedHandbookSections(R.array.handbook_dl7km_hybrid_pair_sections)
                            HandbookAntenna.DL7KM_HYBRID_FOUR -> SharedHandbookSections(R.array.handbook_dl7km_hybrid_four_sections)
                            HandbookAntenna.DL7KM_HYBRID_435 -> SharedHandbookSections(R.array.handbook_dl7km_hybrid_435_sections)
                            HandbookAntenna.DL6DW_QUADRUPLE_QUAD -> SharedHandbookSections(R.array.handbook_dl6dw_quadruple_quad_sections)
                            HandbookAntenna.VHF_MULTI_ELEMENT_QUAD -> SharedHandbookSections(R.array.handbook_vhf_multi_element_quad_sections)
                            HandbookAntenna.MOBILE_DISTRIBUTED_HELIX_15M -> SharedHandbookSections(R.array.handbook_mobile_distributed_helix_15m_sections)
                            HandbookAntenna.MOBILE_DISTRIBUTED_HELIX_80M -> SharedHandbookSections(R.array.handbook_mobile_distributed_helix_80m_sections)
                            HandbookAntenna.MOBILE_END_FED_HALF_WAVE_145 -> SharedHandbookSections(R.array.handbook_mobile_end_fed_half_wave_145_sections)
                            HandbookAntenna.DIRECTION_FINDING_LOOP_80M -> SharedHandbookSections(R.array.handbook_80m_direction_finding_loop_sections)
                            HandbookAntenna.FERRITE_DIRECTION_FINDER_80M -> SharedHandbookSections(R.array.handbook_80m_ferrite_direction_finder_sections)
                            HandbookAntenna.DJ0TR_HB9CV_DIRECTION_FINDER -> SharedHandbookSections(R.array.handbook_dj0tr_hb9cv_direction_finder_sections)
                            HandbookAntenna.G4NNA_MINIATURE_DIRECTION_FINDER -> SharedHandbookSections(R.array.handbook_g4nna_miniature_direction_finder_sections)
                            HandbookAntenna.PRIME_FOCUS_SATELLITE_DISH -> SharedHandbookSections(R.array.handbook_prime_focus_satellite_dish_sections, R.string.handbook_csa_dish_title, Modifier.bringIntoViewRequester(constructionExampleAnchor))
                            HandbookAntenna.OFFSET_SATELLITE_DISH -> SharedHandbookSections(R.array.handbook_offset_satellite_dish_sections)
                            HandbookAntenna.CASSEGRAIN_SATELLITE_DISH -> SharedHandbookSections(R.array.handbook_cassegrain_satellite_dish_sections)
                            HandbookAntenna.OFFSET_CASSEGRAIN_VLBA -> SharedHandbookSections(R.array.handbook_offset_cassegrain_vlba_sections)
                            HandbookAntenna.OFFSET_GREGORIAN_GREEN_BANK -> SharedHandbookSections(R.array.handbook_offset_gregorian_green_bank_sections)
                            HandbookAntenna.FLAT_SATELLITE_PANEL -> SharedHandbookSections(R.array.handbook_flat_satellite_panel_sections)
                            HandbookAntenna.BROADCAST_MAST_RADIATOR -> SharedHandbookSections(R.array.handbook_broadcast_mast_radiator_sections)
                            HandbookAntenna.FRANKLIN_BROADCAST_MAST -> SharedHandbookSections(R.array.handbook_franklin_broadcast_mast_sections)
                            HandbookAntenna.HF_WIRE_SIX_SHOOTER -> SharedHandbookSections(R.array.handbook_hf_wire_six_shooter_sections)
                            HandbookAntenna.HF_WIRE_STACKED_BENT_DIPOLE -> SharedHandbookSections(R.array.handbook_hf_wire_stacked_bent_dipole_sections)
                            HandbookAntenna.HF_WIRE_BIDIRECTIONAL_BISQUARE -> SharedHandbookSections(R.array.handbook_hf_wire_bidirectional_bisquare_sections)
                            HandbookAntenna.HF_WIRE_LAZY_H -> SharedHandbookSections(R.array.handbook_hf_wire_lazy_h_sections)
                            HandbookAntenna.HF_WIRE_FRANKLIN -> SharedHandbookSections(R.array.handbook_hf_wire_franklin_sections)
                            HandbookAntenna.HF_TWO_ELEMENT_WIRE_COLLINEAR -> SharedHandbookSections(R.array.handbook_hf_two_element_wire_collinear_sections)
                            HandbookAntenna.HF_FULL_WAVE_DIPOLE -> SharedHandbookSections(R.array.handbook_hf_full_wave_dipole_sections)
                            HandbookAntenna.VHF_M2_HO_LOOP_STACK -> SharedHandbookSections(R.array.handbook_vhf_m2_ho_loop_stack_sections)
                            HandbookAntenna.SATCOM_AMATEUR_ELK_2M440L5 -> SharedHandbookSections(R.array.handbook_satcom_amateur_elk_2m440l5_sections)
                            HandbookAntenna.SATCOM_AMATEUR_ARROW_II_146437 -> SharedHandbookSections(R.array.handbook_satcom_amateur_arrow_ii_146437_sections)
                            HandbookAntenna.SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM -> SharedHandbookSections(R.array.handbook_satcom_amateur_aa2tx_lindenblad_70cm_sections)
                            HandbookAntenna.SATCOM_AMATEUR_M2_EB432 -> SharedHandbookSections(R.array.handbook_satcom_amateur_m2_eb432_sections)
                            HandbookAntenna.SATCOM_AMATEUR_M2_436CP16 -> SharedHandbookSections(R.array.handbook_satcom_amateur_m2_436cp16_sections)
                            HandbookAntenna.SATCOM_LBAND_CHELTON_AMH082 -> SharedHandbookSections(R.array.handbook_satcom_lband_chelton_amh082_sections)
                            HandbookAntenna.SATCOM_LBAND_CHELTON_FPA1258 -> SharedHandbookSections(R.array.handbook_satcom_lband_chelton_fpa1258_sections)
                            HandbookAntenna.SATCOM_LBAND_CHELTON_FPA1265 -> SharedHandbookSections(R.array.handbook_satcom_lband_chelton_fpa1265_sections)
                            HandbookAntenna.SATCOM_THURAYA_COBHAM_LPA1405 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_cobham_lpa1405_sections)
                            HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1404 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_cobham_hoa1404_sections)
                            HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1977 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_cobham_hoa1977_sections)
                            HandbookAntenna.SATCOM_THURAYA_COBHAM_FPA2019 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_cobham_fpa2019_sections)
                            HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1486 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_cobham_hoa1486_sections)
                            HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1577 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_cobham_hoa1577_sections)
                            HandbookAntenna.SATCOM_THURAYA_COBHAM_FPA1563 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_cobham_fpa1563_sections)
                            HandbookAntenna.SATCOM_THURAYA_COBHAM_LPA1459 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_cobham_lpa1459_sections)
                            HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1548 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_cobham_hoa1548_sections)
                            HandbookAntenna.SATCOM_THURAYA_COBHAM_EA1535 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_cobham_ea1535_sections)
                            HandbookAntenna.SATCOM_THURAYA_COBHAM_EA1426 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_cobham_ea1426_sections)
                            HandbookAntenna.SATCOM_THURAYA_MARINESTAR_MNB01 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_marinestar_mnb01_sections)
                            HandbookAntenna.SATCOM_THURAYA_SPACECOM_IP221 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_spacecom_ip221_sections)
                            HandbookAntenna.SATCOM_THURAYA_SCAN_62100 -> SharedHandbookSections(R.array.handbook_satcom_thuraya_scan_62100_sections)
                            HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST703 -> SharedHandbookSections(R.array.handbook_satcom_iridium_beam_rst703_sections)
                            HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST714B -> SharedHandbookSections(R.array.handbook_satcom_iridium_beam_rst714b_sections)
                            HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST205 -> SharedHandbookSections(R.array.handbook_satcom_iridium_beam_rst205_sections)
                            HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST202 -> SharedHandbookSections(R.array.handbook_satcom_iridium_beam_rst202_sections)
                            HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST702 -> SharedHandbookSections(R.array.handbook_satcom_iridium_beam_rst702_sections)
                            HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD720 -> SharedHandbookSections(R.array.handbook_satcom_inmarsat_beam_isd720_sections)
                            HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD710 -> SharedHandbookSections(R.array.handbook_satcom_inmarsat_beam_isd710_sections)
                            HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD700 -> SharedHandbookSections(R.array.handbook_satcom_inmarsat_beam_isd700_sections)
                            HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST740 -> SharedHandbookSections(R.array.handbook_satcom_iridium_beam_rst740_sections)
                            HandbookAntenna.SATCOM_IRIDIUM_AEROANTENNA_AT162173 -> SharedHandbookSections(R.array.handbook_satcom_iridium_aeroantenna_at162173_sections)
                            HandbookAntenna.SATCOM_GPS_AEROANTENNA_AT1621262 -> SharedHandbookSections(R.array.handbook_satcom_gps_aeroantenna_at1621262_sections)
                            HandbookAntenna.AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123 -> SharedHandbookSections(R.array.handbook_aircraft_iridium_aeroantenna_at162123_sections)
                            HandbookAntenna.AIRCRAFT_INMARSAT_AEROANTENNA_AT159513 -> SharedHandbookSections(R.array.handbook_aircraft_inmarsat_aeroantenna_at159513_sections)
                            HandbookAntenna.AIRCRAFT_SATCOM_SENSOR_S658282101 -> SharedHandbookSections(R.array.handbook_aircraft_satcom_sensor_s658282101_sections)
                            HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT1800 -> SharedHandbookSections(R.array.handbook_aircraft_inmarsat_honeywell_amt1800_sections)
                            HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT700 -> SharedHandbookSections(R.array.handbook_aircraft_inmarsat_honeywell_amt700_sections)
                            HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT3800 -> SharedHandbookSections(R.array.handbook_aircraft_inmarsat_honeywell_amt3800_sections)
                            HandbookAntenna.AIRCRAFT_ADSB_RAMI_AV74 -> SharedHandbookSections(R.array.handbook_aircraft_adsb_rami_av74_sections)
                            HandbookAntenna.AIRCRAFT_STORMSCOPE_NY163 -> SharedHandbookSections(R.array.handbook_aircraft_stormscope_ny163_sections)
                            HandbookAntenna.AIRCRAFT_GPS_GARMIN_GA35 -> SharedHandbookSections(R.array.handbook_aircraft_gps_garmin_ga35_sections)
                            HandbookAntenna.AIRCRAFT_IRIDIUM_COMANT_CI490 -> SharedHandbookSections(R.array.handbook_aircraft_iridium_comant_ci490_sections)
                            HandbookAntenna.AIRCRAFT_ELT_ARTEX_110773 -> SharedHandbookSections(R.array.handbook_aircraft_elt_artex_110773_sections)
                            HandbookAntenna.AIRCRAFT_TCAS_ANT67A -> SharedHandbookSections(R.array.handbook_aircraft_tcas_ant67a_sections)
                            HandbookAntenna.AIRCRAFT_WEATHER_RADAR_GWX75 -> SharedHandbookSections(R.array.handbook_aircraft_weather_radar_gwx75_sections)
                            HandbookAntenna.AIRCRAFT_RADIO_ALTIMETER_ANTENNAS -> SharedHandbookSections(R.array.handbook_aircraft_radio_altimeter_antennas_sections)
                            HandbookAntenna.AIRCRAFT_HF_FIN_A330 -> SharedHandbookSections(R.array.handbook_aircraft_hf_fin_a330_sections)
                            HandbookAntenna.AIRCRAFT_HF_TAILCONE_DC9 -> SharedHandbookSections(R.array.handbook_aircraft_hf_tailcone_dc9_sections)
                            HandbookAntenna.AIRCRAFT_HF_PROBE_747 -> SharedHandbookSections(R.array.handbook_aircraft_hf_probe_747_sections)
                            HandbookAntenna.AIRCRAFT_LORAN_A_TRAILING_WIRE -> SharedHandbookSections(R.array.handbook_aircraft_loran_a_trailing_wire_sections)
                            HandbookAntenna.AIRCRAFT_OMEGA_WING_LOOPS -> SharedHandbookSections(R.array.handbook_aircraft_omega_wing_loops_sections)
                            HandbookAntenna.AIRCRAFT_LORAN_A_TAIL_CAP -> SharedHandbookSections(R.array.handbook_aircraft_loran_a_tail_cap_sections)
                            HandbookAntenna.AIRCRAFT_OMEGA_VLF_WHIP -> SharedHandbookSections(R.array.handbook_aircraft_omega_vlf_whip_sections)
                            HandbookAntenna.AIRCRAFT_VHF_COM_SLOT -> SharedHandbookSections(R.array.handbook_aircraft_vhf_com_slot_sections)
                            HandbookAntenna.AIRCRAFT_ADF_CROSSED_LOOP -> SharedHandbookSections(R.array.handbook_aircraft_adf_crossed_loop_sections)
                            HandbookAntenna.AIRCRAFT_HF_WIRE -> SharedHandbookSections(R.array.handbook_aircraft_hf_wire_sections)
                            HandbookAntenna.AIRCRAFT_COMBINED_COM_VOR -> SharedHandbookSections(R.array.handbook_aircraft_combined_com_vor_sections)
                            HandbookAntenna.AIRCRAFT_SSR_ANNULAR_SLOT -> SharedHandbookSections(R.array.handbook_aircraft_ssr_annular_slot_sections)
                            HandbookAntenna.AIRCRAFT_SSR_TRANSPONDER_ROD -> SharedHandbookSections(R.array.handbook_aircraft_ssr_transponder_rod_sections)
                            HandbookAntenna.AIRCRAFT_DME_BLADE -> SharedHandbookSections(R.array.handbook_aircraft_dme_blade_sections)
                            HandbookAntenna.AIRCRAFT_ILS_GLIDE_SLOPE -> SharedHandbookSections(R.array.handbook_aircraft_ils_glide_slope_sections)
                            HandbookAntenna.AIRCRAFT_ILS_MARKER -> SharedHandbookSections(R.array.handbook_aircraft_ils_marker_sections)
                            HandbookAntenna.AIRCRAFT_VOR_LOC -> SharedHandbookSections(R.array.handbook_aircraft_vor_loc_sections)
                            HandbookAntenna.AIRCRAFT_VHF_COM_BLADE -> SharedHandbookSections(R.array.handbook_aircraft_vhf_com_blade_sections)
                            HandbookAntenna.GPS_L1_QUADRIFILAR -> SharedHandbookSections(R.array.handbook_gps_l1_quadrifilar_sections)
                            HandbookAntenna.DOPPLER_DF_ARRAY -> SharedHandbookSections(R.array.handbook_doppler_df_array_sections)
                            HandbookAntenna.ADCOCK_H_DIRECTION_FINDER -> SharedHandbookSections(R.array.handbook_adcock_h_direction_finder_sections)
                            HandbookAntenna.MARINE_CROSSED_LOOP_DF -> SharedHandbookSections(R.array.handbook_marine_crossed_loop_df_sections)
                            HandbookAntenna.MARINE_HF_WHIP -> SharedHandbookSections(R.array.handbook_marine_hf_whip_sections)
                            HandbookAntenna.MOBILE_UHF_COLLINEAR -> {
                                if (!showVehicleGuideFirst) VehicleRadiationGuide()
                                SharedHandbookSections(R.array.handbook_mobile_uhf_collinear_sections)
                            }
                            HandbookAntenna.PASSIVE_MICROWAVE_REFLECTOR -> SharedHandbookSections(R.array.handbook_passive_microwave_reflector_sections)
                            HandbookAntenna.HORN_REFLECTOR_RELAY -> SharedHandbookSections(R.array.handbook_horn_reflector_relay_sections)
                            HandbookAntenna.UHF_FOUR_FACE_BROADCAST_ARRAY -> SharedHandbookSections(R.array.handbook_uhf_four_face_broadcast_array_sections)
                            HandbookAntenna.VHF_UHF_EIGHT_DIPOLE_PANEL -> SharedHandbookSections(R.array.handbook_vhf_uhf_eight_dipole_panel_sections)
                            HandbookAntenna.VHF_FOUR_DIPOLE_PANEL -> SharedHandbookSections(R.array.handbook_vhf_four_dipole_panel_sections)
                            HandbookAntenna.HF_CURTAIN_HRS -> SharedHandbookSections(R.array.handbook_hf_curtain_hrs_sections)
                            HandbookAntenna.HF_QUADRANT -> SharedHandbookSections(R.array.handbook_hf_quadrant_sections)
                            HandbookAntenna.HF_FAN_DIPOLE -> SharedHandbookSections(R.array.handbook_hf_fan_dipole_sections, R.string.handbook_hf_fan_dipole_parallel_title, Modifier.bringIntoViewRequester(constructionExampleAnchor).testTag("handbook-fan-dipole-parallel-blocks"))
                            HandbookAntenna.HF_MATCHED_THREE_BAND_DIPOLE -> SharedHandbookSections(R.array.handbook_hf_matched_three_band_dipole_sections)
                            HandbookAntenna.HF_MATCHED_FOUR_BAND_DIPOLE -> SharedHandbookSections(R.array.handbook_hf_matched_four_band_dipole_sections)
                            HandbookAntenna.HF_HB9KL_NESTED_DIPOLE -> SharedHandbookSections(R.array.handbook_hf_hb9kl_nested_dipole_sections)
                            HandbookAntenna.HF_OVC26_NESTED_DIPOLE -> SharedHandbookSections(R.array.handbook_hf_ovc26_nested_dipole_sections)
                            HandbookAntenna.HF_MOR_GAIN_DIPOLE -> SharedHandbookSections(R.array.handbook_hf_mor_gain_dipole_sections)
                            HandbookAntenna.HF_WIRE_PYRAMID -> SharedHandbookSections(R.array.handbook_hf_wire_pyramid_sections)
                            HandbookAntenna.HF_CLOSED_BROADBAND_DIPOLE -> SharedHandbookSections(R.array.handbook_hf_closed_broadband_dipole_sections)
                            HandbookAntenna.LANDSTORFER_TRIBROKEN_DIPOLE -> SharedHandbookSections(R.array.handbook_landstorfer_tribroken_dipole_sections)
                            HandbookAntenna.BENSCH_EXTENDED_DIPOLES -> SharedHandbookSections(R.array.handbook_bensch_extended_dipoles_sections)
                            HandbookAntenna.DJ5XA_23CM_YAGI -> SharedHandbookSections(R.array.handbook_dj5xa_23cm_yagi_sections)
                            HandbookAntenna.DK2LR_23CM_ARRAY -> SharedHandbookSections(R.array.handbook_dk2lr_23cm_array_sections)
                            HandbookAntenna.DL3WR_23CM_LOOP_YAGI -> SharedHandbookSections(R.array.handbook_dl3wr_23cm_loop_yagi_sections)
                            HandbookAntenna.DJ1SL_23CM_HELIX -> SharedHandbookSections(R.array.handbook_dj1sl_23cm_helix_sections)
                            HandbookAntenna.SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN -> SharedHandbookSections(R.array.handbook_scientific_atlanta_standard_gain_horn_sections)
                            HandbookAntenna.W3DZZ_TRIBAND_BEAM -> SharedHandbookSections(R.array.handbook_w3dzz_triband_beam_sections)
                            HandbookAntenna.DL1FK_TRIBAND_BEAM -> SharedHandbookSections(R.array.handbook_dl1fk_triband_beam_sections)
                            HandbookAntenna.VK2AOU_TRIBAND_BEAM -> SharedHandbookSections(R.array.handbook_vk2aou_triband_beam_sections)
                            HandbookAntenna.G4ZU_TRIBAND_BEAM -> SharedHandbookSections(R.array.handbook_g4zu_triband_beam_sections)
                            HandbookAntenna.G3YDX_MINI_QUAD -> SharedHandbookSections(R.array.handbook_g3ydx_mini_quad_sections)
                            HandbookAntenna.TEN_METER_FIBERGLASS_BEAM -> SharedHandbookSections(R.array.handbook_ten_meter_fiberglass_beam_sections)
                            HandbookAntenna.W8YIN_HELICAL_MINI_BEAM -> SharedHandbookSections(R.array.handbook_w8yin_helical_mini_beam_sections)
                            HandbookAntenna.VK2AOU_LOADED_MINI_BEAM -> SharedHandbookSections(R.array.handbook_vk2aou_loaded_mini_beam_sections)
                            HandbookAntenna.G3LDO_DOUBLE_D -> SharedHandbookSections(R.array.handbook_g3ldo_double_d_sections)
                            HandbookAntenna.W9PNE_X_BEAM -> SharedHandbookSections(R.array.handbook_w9pne_x_beam_sections)
                            HandbookAntenna.TERMINATED_LONG_WIRE -> SharedHandbookSections(R.array.handbook_terminated_long_wire_sections)
                            HandbookAntenna.K4EF_SIX_BAND_WIRE -> SharedHandbookSections(R.array.handbook_k4ef_six_band_wire_sections)
                            HandbookAntenna.DL7AB_MULTIBAND_WIRE -> SharedHandbookSections(R.array.handbook_dl7ab_multiband_wire_sections)
                            HandbookAntenna.HORIZONTAL_VEE_BEAM -> SharedHandbookSections(R.array.handbook_horizontal_vee_beam_sections)
                            HandbookAntenna.TWO_TOWER_MEDIUM_WAVE_ARRAY -> SharedHandbookSections(R.array.handbook_two_tower_medium_wave_array_sections)
                            HandbookAntenna.GREGORIAN_SATELLITE_DISH -> SharedHandbookSections(R.array.handbook_gregorian_satellite_dish_sections)
                            HandbookAntenna.TV_UHF_TWENTY_FOUR_ELEMENT -> SharedHandbookSections(R.array.handbook_tv_uhf_twenty_four_element_sections)
                            HandbookAntenna.TV_UHF_SIXTEEN_ELEMENT -> SharedHandbookSections(R.array.handbook_tv_uhf_sixteen_element_sections)
                            HandbookAntenna.TV_UHF_EIGHT_ELEMENT -> SharedHandbookSections(R.array.handbook_tv_uhf_eight_element_sections)
                            HandbookAntenna.TV_VHF_TWO_BY_TWO_YAGI_ARRAY -> SharedHandbookSections(R.array.handbook_tv_vhf_2x2_yagi_array_sections)
                            HandbookAntenna.TV_VHF_FOUR_TIER_YAGI -> SharedHandbookSections(R.array.handbook_tv_vhf_four_tier_yagi_sections)
                            HandbookAntenna.TV_VHF_TWO_TIER_YAGI -> SharedHandbookSections(R.array.handbook_tv_vhf_two_tier_yagi_sections)
                            HandbookAntenna.TV_VHF_TWELVE_ELEMENT_ARRAY -> SharedHandbookSections(R.array.handbook_tv_vhf_twelve_element_array_sections)
                            HandbookAntenna.TV_VHF_TWENTY_ELEMENT -> SharedHandbookSections(R.array.handbook_tv_vhf_twenty_element_sections)
                            HandbookAntenna.TV_VHF_THIRTEEN_ELEMENT -> SharedHandbookSections(R.array.handbook_tv_vhf_thirteen_element_sections)
                            HandbookAntenna.TV_VHF_NINE_ELEMENT -> SharedHandbookSections(R.array.handbook_tv_vhf_nine_element_sections)
                            HandbookAntenna.TV_VHF_EIGHT_ELEMENT -> SharedHandbookSections(R.array.handbook_tv_vhf_eight_element_sections)
                            HandbookAntenna.TV_VHF_SIX_ELEMENT -> SharedHandbookSections(R.array.handbook_tv_vhf_six_element_sections)
                            HandbookAntenna.TV_VHF_FOUR_ELEMENT -> SharedHandbookSections(R.array.handbook_tv_vhf_four_element_sections)
                            HandbookAntenna.TV_VHF_THREE_ELEMENT -> SharedHandbookSections(R.array.handbook_tv_vhf_three_element_sections)
                            HandbookAntenna.TV_VHF_TWO_ELEMENT -> SharedHandbookSections(R.array.handbook_tv_vhf_two_element_sections)
                            HandbookAntenna.CAR_BROADCAST_TELESCOPIC_WHIP -> SharedHandbookSections(R.array.handbook_car_broadcast_telescopic_whip_sections)
                            HandbookAntenna.DL2ANM_WIDEBAND_RECEIVE -> SharedHandbookSections(R.array.handbook_dl2anm_wideband_receive_sections)
                            HandbookAntenna.BROADCAST_PASSIVE_WHIP -> SharedHandbookSections(R.array.handbook_broadcast_passive_whip_sections)
                            HandbookAntenna.BROADCAST_LONG_WIRE_TRANSFORMER -> SharedHandbookSections(R.array.handbook_broadcast_long_wire_transformer_sections)
                            HandbookAntenna.BROADCAST_T_RECEIVE_WIRE -> SharedHandbookSections(R.array.handbook_broadcast_t_receive_wire_sections)
                            HandbookAntenna.CB_MINI_PHASED_BEAM_27 -> SharedHandbookSections(R.array.handbook_cb_mini_phased_beam_27_sections)
                            HandbookAntenna.HANDHELD_CB_WHIP_27 -> SharedHandbookSections(R.array.handbook_handheld_cb_whip_27_sections)
                            HandbookAntenna.MOBILE_CB_LOADED_WHIP_27 -> SharedHandbookSections(R.array.handbook_mobile_cb_loaded_whip_27_sections)
                            HandbookAntenna.CB_BASE_FIVE_EIGHTHS_27 -> SharedHandbookSections(R.array.handbook_cb_base_five_eighths_27_sections)
                            HandbookAntenna.W1HBQ_CURTAIN_QUAD -> SharedHandbookSections(R.array.handbook_w1hbq_curtain_quad_sections)
                            HandbookAntenna.DL6MH_REFLECTOR_ARRAY -> SharedHandbookSections(R.array.handbook_dl6mh_reflector_array_sections)
                            HandbookAntenna.NO_SWITCH_GROUND_PLANE -> SharedHandbookSections(R.array.handbook_no_switch_ground_plane_sections)
                            HandbookAntenna.OD5CG -> SharedHandbookSections(R.array.handbook_od5cg_sections)
                            HandbookAntenna.DL2EO -> SharedHandbookSections(R.array.handbook_dl2eo_sections)
                            HandbookAntenna.LA1EI -> SharedHandbookSections(R.array.handbook_la1ei_sections)
                            HandbookAntenna.WB1FSB -> SharedHandbookSections(R.array.handbook_wb1fsb_sections)
                            HandbookAntenna.TRIBAND_GROUND_PLANE -> SharedHandbookSections(R.array.handbook_triband_ground_plane_sections)
                            HandbookAntenna.SWITCHED_GROUND_PLANE -> SharedHandbookSections(R.array.handbook_switched_ground_plane_sections)
                            HandbookAntenna.MULTEE -> SharedHandbookSections(R.array.handbook_multee_sections)
                            HandbookAntenna.COAX_VERTICAL -> SharedHandbookSections(R.array.handbook_coax_vertical_sections)
                            HandbookAntenna.HILLE_T -> SharedHandbookSections(R.array.handbook_hille_t_sections)
                            HandbookAntenna.SLEEVE_DIPOLE -> SharedHandbookSections(R.array.handbook_sleeve_dipole_sections)
                            HandbookAntenna.TELERANA -> SharedHandbookSections(R.array.handbook_telerana_sections)
                            HandbookAntenna.K4EWG_V -> SharedHandbookSections(R.array.handbook_k4ewg_v_sections)
                            HandbookAntenna.LOG_YAG -> SharedHandbookSections(R.array.handbook_log_yag_sections)
                            HandbookAntenna.LOW_BASE_QUAD -> SharedHandbookSections(R.array.handbook_low_base_quad_sections)
                            HandbookAntenna.W2EGH_DELTA -> SharedHandbookSections(R.array.handbook_w2egh_delta_sections)
                            HandbookAntenna.NESTED_DUAL_BAND_DELTA -> SharedHandbookSections(R.array.handbook_nested_dual_band_delta_sections)
                            HandbookAntenna.KC6T_QUAD -> SharedHandbookSections(R.array.handbook_kc6t_quad_sections)
                            HandbookAntenna.THREE_FIVE_ELEMENT_QUAD -> SharedHandbookSections(R.array.handbook_three_five_element_quad_sections)
                            HandbookAntenna.FOUR_ELEMENT_QUAD -> SharedHandbookSections(R.array.handbook_four_element_quad_sections)
                            HandbookAntenna.GUYED_QUAD -> SharedHandbookSections(R.array.handbook_guyed_quad_sections)
                            HandbookAntenna.CQPA -> SharedHandbookSections(R.array.handbook_cqpa_sections)
                            HandbookAntenna.W4NNQ -> SharedHandbookSections(R.array.handbook_w4nnq_sections)
                            HandbookAntenna.VK2ABQ -> SharedHandbookSections(R.array.handbook_vk2abq_sections)
                        }
                    }
                }
            }
        }
        if (onOpenRelated != null) {
            OutlinedButton(onClick = onOpenRelated, modifier = Modifier.testTag("handbook-open-related-franklin-mast")) {
                Text(stringResource(R.string.handbook_franklin_broadcast_mast_title))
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
                    if (antenna == HandbookAntenna.HEXBEAM) {
                        Text(stringResource(antenna.pages))
                    } else {
                        Text(stringResource(R.string.handbook_rothammel) + "\n" + stringResource(antenna.pages),
                            modifier = Modifier.testTag("handbook-book-source"))
                    }
                    if (antenna == HandbookAntenna.YAGI) {
                        Text(stringResource(R.string.handbook_yagi_2m_pages))
                    }
                    if (antenna == HandbookAntenna.HF_FAN_DIPOLE) {
                        Text(stringResource(R.string.handbook_hf_fan_dipole_parallel_pages))
                    }
                    if (antenna == HandbookAntenna.V_MEANDER_LPA) {
                        Text(stringResource(R.string.handbook_v_meander_broadcast_book))
                    }
                    HandbookSourceLink(antenna.wikipediaLabel, antenna.wikipediaUrl,
                        if (antenna == HandbookAntenna.HEXBEAM) "handbook-hexbeam-g3txq" else "handbook-wikipedia")
                    when (antenna) {
                        HandbookAntenna.ISOPOLE -> HandbookSourceLink(
                            R.string.handbook_isopole_manual, ISOPOLE_MANUAL, "handbook-isopole-manual"
                        )
                        HandbookAntenna.RINGO_RANGER -> HandbookSourceLink(
                            R.string.handbook_ringo_ranger_manual, RINGO_RANGER_MANUAL, "handbook-ringo-ranger-manual"
                        )
                        HandbookAntenna.DIPOLE, HandbookAntenna.DL7QZ, HandbookAntenna.BOW_TIE,
                        HandbookAntenna.FLAT_REFLECTOR, HandbookAntenna.STACKED_REFLECTOR, HandbookAntenna.PLANAR_SLOT,
                        HandbookAntenna.VERTICAL_COLLINEAR, HandbookAntenna.DIRECTIONAL_VHF_RING,
                        HandbookAntenna.COMPACT_DUAL_BAND_DELTA, HandbookAntenna.GUYED_QUAD, HandbookAntenna.FOUR_ELEMENT_QUAD, HandbookAntenna.THREE_FIVE_ELEMENT_QUAD, HandbookAntenna.NESTED_DUAL_BAND_DELTA,
                        HandbookAntenna.SWITCHED_GROUND_PLANE, HandbookAntenna.TRIBAND_GROUND_PLANE,
                        HandbookAntenna.NO_SWITCH_GROUND_PLANE, HandbookAntenna.PA0LU,
                        HandbookAntenna.YAGI_145_FOLDED, HandbookAntenna.YAGI_145_NARROW, HandbookAntenna.YAGI_145_SIX, HandbookAntenna.YAGI_145_NINE, HandbookAntenna.YAGI_70CM_FOUR, HandbookAntenna.YAGI_70CM_SIX, HandbookAntenna.YAGI_DL2RSX, HandbookAntenna.YAGI_DL6WU_2M, HandbookAntenna.YAGI_2M_PORTABLE_SEVEN, HandbookAntenna.YAGI_DL6WU_70CM, HandbookAntenna.YAGI_70CM_WIDE, HandbookAntenna.FOUR_BAY_VHF_ARRAY, HandbookAntenna.FOUR_BAY_REFLECTOR_ARRAY, HandbookAntenna.THREE_BAY_VHF_ARRAY, HandbookAntenna.FIVE_BAY_VHF_ARRAY, HandbookAntenna.SECTIONED_VHF_ARRAY, HandbookAntenna.TWELVE_ELEMENT_VHF_ARRAY, HandbookAntenna.SIXTEEN_ELEMENT_VHF_ARRAY, HandbookAntenna.TWELVE_ELEMENT_UHF_ARRAY, HandbookAntenna.HB9CV_FOUR_BAY, HandbookAntenna.HB9CV_FOUR_BAY_VERTICAL, HandbookAntenna.DL2RSX_TWO_BAY, HandbookAntenna.DL2RSX_SIDE_BY_SIDE, HandbookAntenna.DL2RSX_FOUR_BAY, HandbookAntenna.DL2RSX_MATRIX, HandbookAntenna.DL2RSX_SIX, HandbookAntenna.OH2EW_6X6, HandbookAntenna.SHORT_YAGI_4X4, HandbookAntenna.DL7KM_2M, HandbookAntenna.DL7KM_70CM, HandbookAntenna.COAXIAL_J_POLE, HandbookAntenna.WB0QH_COLLINEAR, HandbookAntenna.RINGO_RANGER, HandbookAntenna.ISOPOLE, HandbookAntenna.HALO_145, HandbookAntenna.ANGULAR_FOLDED_DIPOLE -> Unit
                        HandbookAntenna.SEVEN_ELEMENT_CROSS_YAGI -> Unit
                        HandbookAntenna.DOUBLE_NORMAL_HELIX -> Unit
                        HandbookAntenna.UHF_RHOMBIC -> Unit
                        HandbookAntenna.MOBILE_END_FED_HALF_WAVE_145 -> Unit
                        HandbookAntenna.CB_BASE_FIVE_EIGHTHS_27 -> HandbookSourceLink(R.string.handbook_cb_base_five_eighths_27_article, CB_BASE_FIVE_EIGHTHS_SIRIO, "handbook-cb-base-sirio")
                        HandbookAntenna.MOBILE_CB_LOADED_WHIP_27 -> HandbookSourceLink(R.string.handbook_mobile_cb_loaded_whip_27_article, MOBILE_CB_WHIP_SIRIO, "handbook-mobile-cb-sirio")
                        HandbookAntenna.HANDHELD_CB_WHIP_27 -> HandbookSourceLink(R.string.handbook_handheld_cb_whip_27_article, HANDHELD_CB_WHIP_MIDLAND, "handbook-handheld-cb-midland")
                        HandbookAntenna.CB_MINI_PHASED_BEAM_27 -> Unit
                        HandbookAntenna.BROADCAST_T_RECEIVE_WIRE -> HandbookSourceLink(R.string.handbook_broadcast_t_receive_wire_article, BROADCAST_T_WIRE_ITU, "handbook-broadcast-t-wire-itu")
                        HandbookAntenna.BROADCAST_LONG_WIRE_TRANSFORMER -> Unit
                        HandbookAntenna.BROADCAST_PASSIVE_WHIP -> Unit
                        HandbookAntenna.DL2ANM_WIDEBAND_RECEIVE -> Unit
                        HandbookAntenna.CAR_BROADCAST_TELESCOPIC_WHIP -> Unit
                        HandbookAntenna.TV_VHF_TWO_ELEMENT -> Unit
                        HandbookAntenna.TV_VHF_THREE_ELEMENT -> Unit
                        HandbookAntenna.TV_VHF_FOUR_ELEMENT -> Unit
                        HandbookAntenna.TV_VHF_SIX_ELEMENT -> Unit
                        HandbookAntenna.TV_VHF_EIGHT_ELEMENT -> Unit
                        HandbookAntenna.TV_VHF_NINE_ELEMENT -> Unit
                        HandbookAntenna.TV_VHF_THIRTEEN_ELEMENT -> Unit
                        HandbookAntenna.TV_VHF_TWENTY_ELEMENT -> Unit
                        HandbookAntenna.TV_VHF_TWELVE_ELEMENT_ARRAY -> Unit
                        HandbookAntenna.TV_VHF_TWO_TIER_YAGI -> Unit
                        HandbookAntenna.TV_VHF_FOUR_TIER_YAGI -> Unit
                        HandbookAntenna.TV_VHF_TWO_BY_TWO_YAGI_ARRAY -> Unit
                        HandbookAntenna.TV_UHF_EIGHT_ELEMENT -> Unit
                        HandbookAntenna.TV_UHF_SIXTEEN_ELEMENT -> Unit
                        HandbookAntenna.GREGORIAN_SATELLITE_DISH -> {
                            HandbookSourceLink(R.string.handbook_gregorian_satellite_dish_nasa, GREGORIAN_NASA, "handbook-gregorian-nasa")
                            HandbookSourceLink(R.string.handbook_gregorian_satellite_dish_photos, GREGORIAN_PHOTOS, "handbook-gregorian-photos")
                            HandbookSourceLink(R.string.handbook_gregorian_satellite_dish_mirrors, GREGORIAN_MIRRORS, "handbook-gregorian-mirrors")
                            HandbookSourceLink(R.string.handbook_gregorian_satellite_dish_receivers, GREGORIAN_RECEIVERS, "handbook-gregorian-receivers")
                        }
                        HandbookAntenna.HF_WIRE_SIX_SHOOTER -> {
                            HandbookSourceLink(R.string.handbook_hf_wire_six_shooter_carr, HF_WIRE_SIX_SHOOTER_CARR, "handbook-hf-wire-six-shooter-carr")
                        }
                        HandbookAntenna.HF_WIRE_STACKED_BENT_DIPOLE -> {
                            HandbookSourceLink(R.string.handbook_hf_wire_stacked_bent_dipole_laport, HF_WIRE_STACKED_BENT_DIPOLE_LAPORT, "handbook-hf-wire-stacked-bent-dipole-laport")
                            HandbookSourceLink(R.string.handbook_hf_wire_stacked_bent_dipole_carter, HF_WIRE_STACKED_BENT_DIPOLE_CARTER, "handbook-hf-wire-stacked-bent-dipole-carter")
                        }
                        HandbookAntenna.HF_WIRE_BIDIRECTIONAL_BISQUARE -> {
                            HandbookSourceLink(R.string.handbook_hf_wire_bidirectional_bisquare_practical_article, HF_WIRE_BIDIRECTIONAL_BISQUARE_PRACTICAL_ARTICLE, "handbook-hf-wire-bidirectional-bisquare-practical_article")
                        }
                        HandbookAntenna.HF_WIRE_LAZY_H -> {
                            HandbookSourceLink(R.string.handbook_hf_wire_lazy_h_an_sof, HF_WIRE_LAZY_H_AN_SOF, "handbook-hf-wire-lazy-h-an_sof")
                            HandbookSourceLink(R.string.handbook_hf_wire_lazy_h_qst, HF_WIRE_LAZY_H_QST, "handbook-hf-wire-lazy-h-qst")
                        }
                        HandbookAntenna.HF_WIRE_FRANKLIN -> {
                            HandbookSourceLink(R.string.handbook_hf_wire_franklin_arrl, HF_WIRE_FRANKLIN_ARRL, "handbook-hf-wire-franklin-arrl")
                        }
                        HandbookAntenna.HF_TWO_ELEMENT_WIRE_COLLINEAR -> {
                            HandbookSourceLink(R.string.handbook_hf_two_element_wire_collinear_arrl, HF_TWO_ELEMENT_WIRE_COLLINEAR_ARRL, "handbook-hf-two-element-wire-collinear-arrl")
                        }
                        HandbookAntenna.HF_FULL_WAVE_DIPOLE -> {
                            HandbookSourceLink(R.string.handbook_hf_full_wave_dipole_radio_science, HF_FULL_WAVE_DIPOLE_RADIO_SCIENCE, "handbook-hf-full-wave-dipole-radio_science")
                        }
                        HandbookAntenna.VHF_M2_HO_LOOP_STACK -> {
                            HandbookSourceLink(R.string.handbook_vhf_m2_ho_loop_stack_beam_product, VHF_M2_HO_LOOP_STACK_BEAM_PRODUCT, "handbook-vhf-m2-2m-ho-loop-stack-beam_product")
                            HandbookSourceLink(R.string.handbook_vhf_m2_ho_loop_stack_beam_install, VHF_M2_HO_LOOP_STACK_BEAM_INSTALL, "handbook-vhf-m2-2m-ho-loop-stack-beam_install")
                            HandbookSourceLink(R.string.handbook_vhf_m2_ho_loop_stack_beam_datasheet, VHF_M2_HO_LOOP_STACK_BEAM_DATASHEET, "handbook-vhf-m2-2m-ho-loop-stack-beam_datasheet")
                            HandbookSourceLink(R.string.handbook_vhf_m2_ho_loop_stack_photo, VHF_M2_HO_LOOP_STACK_PHOTO, "handbook-vhf-m2-2m-ho-loop-stack-photo")
                        }
                        HandbookAntenna.SATCOM_AMATEUR_ELK_2M440L5 -> {
                            HandbookSourceLink(R.string.handbook_satcom_amateur_elk_2m440l5_beam_product, SATCOM_AMATEUR_ELK_2M440L5_BEAM_PRODUCT, "handbook-satcom-amateur-elk-2m440l5-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_amateur_elk_2m440l5_beam_install, SATCOM_AMATEUR_ELK_2M440L5_BEAM_INSTALL, "handbook-satcom-amateur-elk-2m440l5-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_amateur_elk_2m440l5_beam_datasheet, SATCOM_AMATEUR_ELK_2M440L5_BEAM_DATASHEET, "handbook-satcom-amateur-elk-2m440l5-beam_datasheet")
                            HandbookSourceLink(R.string.handbook_satcom_amateur_elk_2m440l5_photo, SATCOM_AMATEUR_ELK_2M440L5_PHOTO, "handbook-satcom-amateur-elk-2m440l5-photo")
                        }
                        HandbookAntenna.SATCOM_AMATEUR_ARROW_II_146437 -> {
                            HandbookSourceLink(R.string.handbook_satcom_amateur_arrow_ii_146437_beam_product, SATCOM_AMATEUR_ARROW_II_146437_BEAM_PRODUCT, "handbook-satcom-amateur-arrow-ii-146437-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_amateur_arrow_ii_146437_beam_install, SATCOM_AMATEUR_ARROW_II_146437_BEAM_INSTALL, "handbook-satcom-amateur-arrow-ii-146437-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_amateur_arrow_ii_146437_beam_datasheet, SATCOM_AMATEUR_ARROW_II_146437_BEAM_DATASHEET, "handbook-satcom-amateur-arrow-ii-146437-beam_datasheet")
                            HandbookSourceLink(R.string.handbook_satcom_amateur_arrow_ii_146437_photo, SATCOM_AMATEUR_ARROW_II_146437_PHOTO, "handbook-satcom-amateur-arrow-ii-146437-photo")
                        }
                        HandbookAntenna.SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM -> {
                            HandbookSourceLink(R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_beam_product, SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM_BEAM_PRODUCT, "handbook-satcom-amateur-aa2tx-lindenblad-70cm-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_beam_install, SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM_BEAM_INSTALL, "handbook-satcom-amateur-aa2tx-lindenblad-70cm-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_amateur_aa2tx_lindenblad_70cm_beam_datasheet, SATCOM_AMATEUR_AA2TX_LINDENBLAD_70CM_BEAM_DATASHEET, "handbook-satcom-amateur-aa2tx-lindenblad-70cm-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_AMATEUR_M2_EB432 -> {
                            HandbookSourceLink(R.string.handbook_satcom_amateur_m2_eb432_beam_product, SATCOM_AMATEUR_M2_EB432_BEAM_PRODUCT, "handbook-satcom-amateur-m2-eb432-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_amateur_m2_eb432_beam_install, SATCOM_AMATEUR_M2_EB432_BEAM_INSTALL, "handbook-satcom-amateur-m2-eb432-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_amateur_m2_eb432_beam_datasheet, SATCOM_AMATEUR_M2_EB432_BEAM_DATASHEET, "handbook-satcom-amateur-m2-eb432-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_AMATEUR_M2_436CP16 -> {
                            HandbookSourceLink(R.string.handbook_satcom_amateur_m2_436cp16_beam_product, SATCOM_AMATEUR_M2_436CP16_BEAM_PRODUCT, "handbook-satcom-amateur-m2-436cp16-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_amateur_m2_436cp16_beam_install, SATCOM_AMATEUR_M2_436CP16_BEAM_INSTALL, "handbook-satcom-amateur-m2-436cp16-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_amateur_m2_436cp16_beam_datasheet, SATCOM_AMATEUR_M2_436CP16_BEAM_DATASHEET, "handbook-satcom-amateur-m2-436cp16-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_LBAND_CHELTON_AMH082 -> {
                            HandbookSourceLink(R.string.handbook_satcom_lband_chelton_amh082_beam_product, SATCOM_LBAND_CHELTON_AMH082_BEAM_PRODUCT, "handbook-satcom-lband-chelton-amh082-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_lband_chelton_amh082_beam_install, SATCOM_LBAND_CHELTON_AMH082_BEAM_INSTALL, "handbook-satcom-lband-chelton-amh082-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_lband_chelton_amh082_beam_datasheet, SATCOM_LBAND_CHELTON_AMH082_BEAM_DATASHEET, "handbook-satcom-lband-chelton-amh082-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_LBAND_CHELTON_FPA1258 -> {
                            HandbookSourceLink(R.string.handbook_satcom_lband_chelton_fpa1258_beam_product, SATCOM_LBAND_CHELTON_FPA1258_BEAM_PRODUCT, "handbook-satcom-lband-chelton-fpa1258-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_lband_chelton_fpa1258_beam_install, SATCOM_LBAND_CHELTON_FPA1258_BEAM_INSTALL, "handbook-satcom-lband-chelton-fpa1258-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_lband_chelton_fpa1258_beam_datasheet, SATCOM_LBAND_CHELTON_FPA1258_BEAM_DATASHEET, "handbook-satcom-lband-chelton-fpa1258-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_LBAND_CHELTON_FPA1265 -> {
                            HandbookSourceLink(R.string.handbook_satcom_lband_chelton_fpa1265_beam_product, SATCOM_LBAND_CHELTON_FPA1265_BEAM_PRODUCT, "handbook-satcom-lband-chelton-fpa1265-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_lband_chelton_fpa1265_beam_install, SATCOM_LBAND_CHELTON_FPA1265_BEAM_INSTALL, "handbook-satcom-lband-chelton-fpa1265-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_lband_chelton_fpa1265_beam_datasheet, SATCOM_LBAND_CHELTON_FPA1265_BEAM_DATASHEET, "handbook-satcom-lband-chelton-fpa1265-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_LPA1405 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_lpa1405_beam_product, SATCOM_THURAYA_COBHAM_LPA1405_BEAM_PRODUCT, "handbook-satcom-thuraya-cobham-lpa1405-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_lpa1405_beam_install, SATCOM_THURAYA_COBHAM_LPA1405_BEAM_INSTALL, "handbook-satcom-thuraya-cobham-lpa1405-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_lpa1405_beam_datasheet, SATCOM_THURAYA_COBHAM_LPA1405_BEAM_DATASHEET, "handbook-satcom-thuraya-cobham-lpa1405-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1404 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1404_beam_product, SATCOM_THURAYA_COBHAM_HOA1404_BEAM_PRODUCT, "handbook-satcom-thuraya-cobham-hoa1404-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1404_beam_install, SATCOM_THURAYA_COBHAM_HOA1404_BEAM_INSTALL, "handbook-satcom-thuraya-cobham-hoa1404-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1404_beam_datasheet, SATCOM_THURAYA_COBHAM_HOA1404_BEAM_DATASHEET, "handbook-satcom-thuraya-cobham-hoa1404-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1977 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1977_beam_product, SATCOM_THURAYA_COBHAM_HOA1977_BEAM_PRODUCT, "handbook-satcom-thuraya-cobham-hoa1977-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1977_beam_install, SATCOM_THURAYA_COBHAM_HOA1977_BEAM_INSTALL, "handbook-satcom-thuraya-cobham-hoa1977-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1977_beam_datasheet, SATCOM_THURAYA_COBHAM_HOA1977_BEAM_DATASHEET, "handbook-satcom-thuraya-cobham-hoa1977-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_FPA2019 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_fpa2019_beam_product, SATCOM_THURAYA_COBHAM_FPA2019_BEAM_PRODUCT, "handbook-satcom-thuraya-cobham-fpa2019-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_fpa2019_beam_install, SATCOM_THURAYA_COBHAM_FPA2019_BEAM_INSTALL, "handbook-satcom-thuraya-cobham-fpa2019-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_fpa2019_beam_datasheet, SATCOM_THURAYA_COBHAM_FPA2019_BEAM_DATASHEET, "handbook-satcom-thuraya-cobham-fpa2019-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1486 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1486_beam_product, SATCOM_THURAYA_COBHAM_HOA1486_BEAM_PRODUCT, "handbook-satcom-thuraya-cobham-hoa1486-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1486_beam_install, SATCOM_THURAYA_COBHAM_HOA1486_BEAM_INSTALL, "handbook-satcom-thuraya-cobham-hoa1486-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1486_beam_datasheet, SATCOM_THURAYA_COBHAM_HOA1486_BEAM_DATASHEET, "handbook-satcom-thuraya-cobham-hoa1486-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1577 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1577_beam_product, SATCOM_THURAYA_COBHAM_HOA1577_BEAM_PRODUCT, "handbook-satcom-thuraya-cobham-hoa1577-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1577_beam_install, SATCOM_THURAYA_COBHAM_HOA1577_BEAM_INSTALL, "handbook-satcom-thuraya-cobham-hoa1577-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1577_beam_datasheet, SATCOM_THURAYA_COBHAM_HOA1577_BEAM_DATASHEET, "handbook-satcom-thuraya-cobham-hoa1577-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_FPA1563 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_fpa1563_beam_product, SATCOM_THURAYA_COBHAM_FPA1563_BEAM_PRODUCT, "handbook-satcom-thuraya-cobham-fpa1563-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_fpa1563_beam_install, SATCOM_THURAYA_COBHAM_FPA1563_BEAM_INSTALL, "handbook-satcom-thuraya-cobham-fpa1563-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_fpa1563_beam_datasheet, SATCOM_THURAYA_COBHAM_FPA1563_BEAM_DATASHEET, "handbook-satcom-thuraya-cobham-fpa1563-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_LPA1459 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_lpa1459_beam_product, SATCOM_THURAYA_COBHAM_LPA1459_BEAM_PRODUCT, "handbook-satcom-thuraya-cobham-lpa1459-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_lpa1459_beam_install, SATCOM_THURAYA_COBHAM_LPA1459_BEAM_INSTALL, "handbook-satcom-thuraya-cobham-lpa1459-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_lpa1459_beam_datasheet, SATCOM_THURAYA_COBHAM_LPA1459_BEAM_DATASHEET, "handbook-satcom-thuraya-cobham-lpa1459-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_HOA1548 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1548_beam_product, SATCOM_THURAYA_COBHAM_HOA1548_BEAM_PRODUCT, "handbook-satcom-thuraya-cobham-hoa1548-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1548_beam_install, SATCOM_THURAYA_COBHAM_HOA1548_BEAM_INSTALL, "handbook-satcom-thuraya-cobham-hoa1548-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_hoa1548_beam_datasheet, SATCOM_THURAYA_COBHAM_HOA1548_BEAM_DATASHEET, "handbook-satcom-thuraya-cobham-hoa1548-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_EA1535 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_ea1535_beam_product, SATCOM_THURAYA_COBHAM_EA1535_BEAM_PRODUCT, "handbook-satcom-thuraya-cobham-ea1535-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_ea1535_beam_install, SATCOM_THURAYA_COBHAM_EA1535_BEAM_INSTALL, "handbook-satcom-thuraya-cobham-ea1535-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_ea1535_beam_datasheet, SATCOM_THURAYA_COBHAM_EA1535_BEAM_DATASHEET, "handbook-satcom-thuraya-cobham-ea1535-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_COBHAM_EA1426 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_ea1426_beam_product, SATCOM_THURAYA_COBHAM_EA1426_BEAM_PRODUCT, "handbook-satcom-thuraya-cobham-ea1426-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_ea1426_beam_install, SATCOM_THURAYA_COBHAM_EA1426_BEAM_INSTALL, "handbook-satcom-thuraya-cobham-ea1426-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_cobham_ea1426_beam_datasheet, SATCOM_THURAYA_COBHAM_EA1426_BEAM_DATASHEET, "handbook-satcom-thuraya-cobham-ea1426-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_MARINESTAR_MNB01 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_marinestar_mnb01_beam_product, SATCOM_THURAYA_MARINESTAR_MNB01_BEAM_PRODUCT, "handbook-satcom-thuraya-marinestar-mnb01-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_marinestar_mnb01_beam_install, SATCOM_THURAYA_MARINESTAR_MNB01_BEAM_INSTALL, "handbook-satcom-thuraya-marinestar-mnb01-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_marinestar_mnb01_beam_datasheet, SATCOM_THURAYA_MARINESTAR_MNB01_BEAM_DATASHEET, "handbook-satcom-thuraya-marinestar-mnb01-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_SPACECOM_IP221 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_spacecom_ip221_beam_product, SATCOM_THURAYA_SPACECOM_IP221_BEAM_PRODUCT, "handbook-satcom-thuraya-spacecom-ip221-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_spacecom_ip221_beam_install, SATCOM_THURAYA_SPACECOM_IP221_BEAM_INSTALL, "handbook-satcom-thuraya-spacecom-ip221-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_spacecom_ip221_beam_datasheet, SATCOM_THURAYA_SPACECOM_IP221_BEAM_DATASHEET, "handbook-satcom-thuraya-spacecom-ip221-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_THURAYA_SCAN_62100 -> {
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_scan_62100_beam_product, SATCOM_THURAYA_SCAN_62100_BEAM_PRODUCT, "handbook-satcom-thuraya-scan-62100-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_scan_62100_beam_install, SATCOM_THURAYA_SCAN_62100_BEAM_INSTALL, "handbook-satcom-thuraya-scan-62100-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_thuraya_scan_62100_beam_datasheet, SATCOM_THURAYA_SCAN_62100_BEAM_DATASHEET, "handbook-satcom-thuraya-scan-62100-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST703 -> {
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst703_beam_product, SATCOM_IRIDIUM_BEAM_RST703_BEAM_PRODUCT, "handbook-satcom-iridium-beam-rst703-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst703_beam_install, SATCOM_IRIDIUM_BEAM_RST703_BEAM_INSTALL, "handbook-satcom-iridium-beam-rst703-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst703_beam_datasheet, SATCOM_IRIDIUM_BEAM_RST703_BEAM_DATASHEET, "handbook-satcom-iridium-beam-rst703-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST714B -> {
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst714b_beam_product, SATCOM_IRIDIUM_BEAM_RST714B_BEAM_PRODUCT, "handbook-satcom-iridium-beam-rst714b-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst714b_beam_install, SATCOM_IRIDIUM_BEAM_RST714B_BEAM_INSTALL, "handbook-satcom-iridium-beam-rst714b-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst714b_beam_datasheet, SATCOM_IRIDIUM_BEAM_RST714B_BEAM_DATASHEET, "handbook-satcom-iridium-beam-rst714b-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST205 -> {
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst205_beam_product, SATCOM_IRIDIUM_BEAM_RST205_BEAM_PRODUCT, "handbook-satcom-iridium-beam-rst205-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst205_beam_install, SATCOM_IRIDIUM_BEAM_RST205_BEAM_INSTALL, "handbook-satcom-iridium-beam-rst205-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst205_beam_datasheet, SATCOM_IRIDIUM_BEAM_RST205_BEAM_DATASHEET, "handbook-satcom-iridium-beam-rst205-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST202 -> {
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst202_beam_product, SATCOM_IRIDIUM_BEAM_RST202_BEAM_PRODUCT, "handbook-satcom-iridium-beam-rst202-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst202_beam_install, SATCOM_IRIDIUM_BEAM_RST202_BEAM_INSTALL, "handbook-satcom-iridium-beam-rst202-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst202_beam_datasheet, SATCOM_IRIDIUM_BEAM_RST202_BEAM_DATASHEET, "handbook-satcom-iridium-beam-rst202-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST702 -> {
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst702_beam_product, SATCOM_IRIDIUM_BEAM_RST702_BEAM_PRODUCT, "handbook-satcom-iridium-beam-rst702-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst702_beam_install, SATCOM_IRIDIUM_BEAM_RST702_BEAM_INSTALL, "handbook-satcom-iridium-beam-rst702-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst702_beam_datasheet, SATCOM_IRIDIUM_BEAM_RST702_BEAM_DATASHEET, "handbook-satcom-iridium-beam-rst702-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD720 -> {
                            HandbookSourceLink(R.string.handbook_satcom_inmarsat_beam_isd720_beam_product, SATCOM_INMARSAT_BEAM_ISD720_BEAM_PRODUCT, "handbook-satcom-inmarsat-beam-isd720-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_inmarsat_beam_isd720_beam_install, SATCOM_INMARSAT_BEAM_ISD720_BEAM_INSTALL, "handbook-satcom-inmarsat-beam-isd720-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_inmarsat_beam_isd720_beam_datasheet, SATCOM_INMARSAT_BEAM_ISD720_BEAM_DATASHEET, "handbook-satcom-inmarsat-beam-isd720-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD710 -> {
                            HandbookSourceLink(R.string.handbook_satcom_inmarsat_beam_isd710_beam_product, SATCOM_INMARSAT_BEAM_ISD710_BEAM_PRODUCT, "handbook-satcom-inmarsat-beam-isd710-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_inmarsat_beam_isd710_beam_install, SATCOM_INMARSAT_BEAM_ISD710_BEAM_INSTALL, "handbook-satcom-inmarsat-beam-isd710-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_inmarsat_beam_isd710_beam_datasheet, SATCOM_INMARSAT_BEAM_ISD710_BEAM_DATASHEET, "handbook-satcom-inmarsat-beam-isd710-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_INMARSAT_BEAM_ISD700 -> {
                            HandbookSourceLink(R.string.handbook_satcom_inmarsat_beam_isd700_beam_product, SATCOM_INMARSAT_BEAM_ISD700_BEAM_PRODUCT, "handbook-satcom-inmarsat-beam-isd700-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_inmarsat_beam_isd700_beam_install, SATCOM_INMARSAT_BEAM_ISD700_BEAM_INSTALL, "handbook-satcom-inmarsat-beam-isd700-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_inmarsat_beam_isd700_beam_datasheet, SATCOM_INMARSAT_BEAM_ISD700_BEAM_DATASHEET, "handbook-satcom-inmarsat-beam-isd700-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_IRIDIUM_BEAM_RST740 -> {
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst740_beam_product, SATCOM_IRIDIUM_BEAM_RST740_BEAM_PRODUCT, "handbook-satcom-iridium-beam-rst740-beam_product")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst740_beam_install, SATCOM_IRIDIUM_BEAM_RST740_BEAM_INSTALL, "handbook-satcom-iridium-beam-rst740-beam_install")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_beam_rst740_beam_datasheet, SATCOM_IRIDIUM_BEAM_RST740_BEAM_DATASHEET, "handbook-satcom-iridium-beam-rst740-beam_datasheet")
                        }
                        HandbookAntenna.SATCOM_IRIDIUM_AEROANTENNA_AT162173 -> {
                            HandbookSourceLink(R.string.handbook_satcom_iridium_aeroantenna_at162173_universat_datasheet, SATCOM_IRIDIUM_AEROANTENNA_AT162173_UNIVERSAT_DATASHEET, "handbook-satcom-iridium-aeroantenna-at1621-73-universat_datasheet")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_aeroantenna_at162173_apollo_catalog, SATCOM_IRIDIUM_AEROANTENNA_AT162173_APOLLO_CATALOG, "handbook-satcom-iridium-aeroantenna-at1621-73-apollo_catalog")
                            HandbookSourceLink(R.string.handbook_satcom_iridium_aeroantenna_at162173_sattrans_photo, SATCOM_IRIDIUM_AEROANTENNA_AT162173_SATTRANS_PHOTO, "handbook-satcom-iridium-aeroantenna-at1621-73-sattrans_photo")
                        }
                        HandbookAntenna.SATCOM_GPS_AEROANTENNA_AT1621262 -> {
                            HandbookSourceLink(R.string.handbook_satcom_gps_aeroantenna_at1621262_aeroantenna_drawing, SATCOM_GPS_AEROANTENNA_AT1621262_AEROANTENNA_DRAWING, "handbook-satcom-gps-aeroantenna-at1621-262-aeroantenna_drawing")
                            HandbookSourceLink(R.string.handbook_satcom_gps_aeroantenna_at1621262_apollo_photo, SATCOM_GPS_AEROANTENNA_AT1621262_APOLLO_PHOTO, "handbook-satcom-gps-aeroantenna-at1621-262-apollo_photo")
                            HandbookSourceLink(R.string.handbook_satcom_gps_aeroantenna_at1621262_hypertech, SATCOM_GPS_AEROANTENNA_AT1621262_HYPERTECH, "handbook-satcom-gps-aeroantenna-at1621-262-hypertech")
                        }
                        HandbookAntenna.AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_iridium_aeroantenna_at162123_fcc, AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_FCC, "handbook-aircraft-iridium-aeroantenna-at1621-23-fcc")
                            HandbookSourceLink(R.string.handbook_aircraft_iridium_aeroantenna_at162123_asg, AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_ASG, "handbook-aircraft-iridium-aeroantenna-at1621-23-asg")
                            HandbookSourceLink(R.string.handbook_aircraft_iridium_aeroantenna_at162123_gps_world, AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_GPS_WORLD, "handbook-aircraft-iridium-aeroantenna-at1621-23-gps_world")
                            HandbookSourceLink(R.string.handbook_aircraft_iridium_aeroantenna_at162123_sea, AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_SEA, "handbook-aircraft-iridium-aeroantenna-at1621-23-sea")
                            HandbookSourceLink(R.string.handbook_aircraft_iridium_aeroantenna_at162123_photo, AIRCRAFT_IRIDIUM_AEROANTENNA_AT162123_PHOTO, "handbook-aircraft-iridium-aeroantenna-at1621-23-photo")
                        }
                        HandbookAntenna.AIRCRAFT_INMARSAT_AEROANTENNA_AT159513 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_aeroantenna_manual, AIRCRAFT_INMARSAT_AEROANTENNA_AT159513_AEROANTENNA_MANUAL, "handbook-aircraft-inmarsat-aeroantenna-at1595-13-aeroantenna_manual")
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_aeroantenna_drawing, AIRCRAFT_INMARSAT_AEROANTENNA_AT159513_AEROANTENNA_DRAWING, "handbook-aircraft-inmarsat-aeroantenna-at1595-13-aeroantenna_drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_aeroantenna_at159513_inmarsat_approval, AIRCRAFT_INMARSAT_AEROANTENNA_AT159513_INMARSAT_APPROVAL, "handbook-aircraft-inmarsat-aeroantenna-at1595-13-inmarsat_approval")
                        }
                        HandbookAntenna.AIRCRAFT_SATCOM_SENSOR_S658282101 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_satcom_sensor_s658282101_sensor_datasheet, AIRCRAFT_SATCOM_SENSOR_S658282101_SENSOR_DATASHEET, "handbook-aircraft-satcom-sensor-s65-8282-101-sensor_datasheet")
                            HandbookSourceLink(R.string.handbook_aircraft_satcom_sensor_s658282101_sensor_product, AIRCRAFT_SATCOM_SENSOR_S658282101_SENSOR_PRODUCT, "handbook-aircraft-satcom-sensor-s65-8282-101-sensor_product")
                            HandbookSourceLink(R.string.handbook_aircraft_satcom_sensor_s658282101_inmarsat_approval, AIRCRAFT_SATCOM_SENSOR_S658282101_INMARSAT_APPROVAL, "handbook-aircraft-satcom-sensor-s65-8282-101-inmarsat_approval")
                        }
                        HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT1800 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_honeywell_amt1800_honeywell_drawing, AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_HONEYWELL_DRAWING, "handbook-aircraft-inmarsat-honeywell-amt1800-honeywell_drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_honeywell_amt1800_honeywell_brochure, AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_HONEYWELL_BROCHURE, "handbook-aircraft-inmarsat-honeywell-amt1800-honeywell_brochure")
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_honeywell_amt1800_honeywell_datasheet, AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_HONEYWELL_DATASHEET, "handbook-aircraft-inmarsat-honeywell-amt1800-honeywell_datasheet")
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_honeywell_amt1800_honeywell_photo, AIRCRAFT_INMARSAT_HONEYWELL_AMT1800_HONEYWELL_PHOTO, "handbook-aircraft-inmarsat-honeywell-amt1800-honeywell_photo")
                        }
                        HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT700 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_honeywell_amt700_honeywell_drawing, AIRCRAFT_INMARSAT_HONEYWELL_AMT700_HONEYWELL_DRAWING, "handbook-aircraft-inmarsat-honeywell-amt700-honeywell_drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_honeywell_amt700_honeywell_brochure, AIRCRAFT_INMARSAT_HONEYWELL_AMT700_HONEYWELL_BROCHURE, "handbook-aircraft-inmarsat-honeywell-amt700-honeywell_brochure")
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_honeywell_amt700_honeywell_datasheet, AIRCRAFT_INMARSAT_HONEYWELL_AMT700_HONEYWELL_DATASHEET, "handbook-aircraft-inmarsat-honeywell-amt700-honeywell_datasheet")
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_honeywell_amt700_honeywell_install, AIRCRAFT_INMARSAT_HONEYWELL_AMT700_HONEYWELL_INSTALL, "handbook-aircraft-inmarsat-honeywell-amt700-honeywell_install")
                        }
                        HandbookAntenna.AIRCRAFT_INMARSAT_HONEYWELL_AMT3800 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_honeywell_amt3800_honeywell_drawing, AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_HONEYWELL_DRAWING, "handbook-aircraft-inmarsat-honeywell-amt3800-honeywell_drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_honeywell_amt3800_honeywell_brochure, AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_HONEYWELL_BROCHURE, "handbook-aircraft-inmarsat-honeywell-amt3800-honeywell_brochure")
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_honeywell_amt3800_honeywell_datasheet, AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_HONEYWELL_DATASHEET, "handbook-aircraft-inmarsat-honeywell-amt3800-honeywell_datasheet")
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_honeywell_amt3800_honeywell_product, AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_HONEYWELL_PRODUCT, "handbook-aircraft-inmarsat-honeywell-amt3800-honeywell_product")
                            HandbookSourceLink(R.string.handbook_aircraft_inmarsat_honeywell_amt3800_inmarsat_network, AIRCRAFT_INMARSAT_HONEYWELL_AMT3800_INMARSAT_NETWORK, "handbook-aircraft-inmarsat-honeywell-amt3800-inmarsat_network")
                        }
                        HandbookAntenna.AIRCRAFT_ADSB_RAMI_AV74 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_adsb_rami_av74_rami_datasheet, AIRCRAFT_ADSB_RAMI_AV74_RAMI_DATASHEET, "handbook-aircraft-adsb-rami-av74-rami_datasheet")
                            HandbookSourceLink(R.string.handbook_aircraft_adsb_rami_av74_rami_install, AIRCRAFT_ADSB_RAMI_AV74_RAMI_INSTALL, "handbook-aircraft-adsb-rami-av74-rami_install")
                            HandbookSourceLink(R.string.handbook_aircraft_adsb_rami_av74_faa_ac, AIRCRAFT_ADSB_RAMI_AV74_FAA_AC, "handbook-aircraft-adsb-rami-av74-faa_ac")
                            HandbookSourceLink(R.string.handbook_aircraft_adsb_rami_av74_photo, AIRCRAFT_ADSB_RAMI_AV74_PHOTO, "handbook-aircraft-adsb-rami-av74-photo")
                        }
                        HandbookAntenna.AIRCRAFT_STORMSCOPE_NY163 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_stormscope_ny163_l3_drawing, AIRCRAFT_STORMSCOPE_NY163_L3_DRAWING, "handbook-aircraft-stormscope-ny163-l3_drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_stormscope_ny163_l3_user_guide, AIRCRAFT_STORMSCOPE_NY163_L3_USER_GUIDE, "handbook-aircraft-stormscope-ny163-l3_user_guide")
                            HandbookSourceLink(R.string.handbook_aircraft_stormscope_ny163_l3_mounting, AIRCRAFT_STORMSCOPE_NY163_L3_MOUNTING, "handbook-aircraft-stormscope-ny163-l3_mounting")
                            HandbookSourceLink(R.string.handbook_aircraft_stormscope_ny163_photo, AIRCRAFT_STORMSCOPE_NY163_PHOTO, "handbook-aircraft-stormscope-ny163-photo")
                            HandbookSourceLink(R.string.handbook_aircraft_stormscope_ny163_wmo, AIRCRAFT_STORMSCOPE_NY163_WMO, "handbook-aircraft-stormscope-ny163-wmo")
                        }
                        HandbookAntenna.AIRCRAFT_GPS_GARMIN_GA35 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_gps_garmin_ga35_garmin_drawing, AIRCRAFT_GPS_GARMIN_GA35_GARMIN_DRAWING, "handbook-aircraft-gps-garmin-ga35-garmin_drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_gps_garmin_ga35_garmin_manual, AIRCRAFT_GPS_GARMIN_GA35_GARMIN_MANUAL, "handbook-aircraft-gps-garmin-ga35-garmin_manual")
                            HandbookSourceLink(R.string.handbook_aircraft_gps_garmin_ga35_faa_aim, AIRCRAFT_GPS_GARMIN_GA35_FAA_AIM, "handbook-aircraft-gps-garmin-ga35-faa_aim")
                            HandbookSourceLink(R.string.handbook_aircraft_gps_garmin_ga35_photo, AIRCRAFT_GPS_GARMIN_GA35_PHOTO, "handbook-aircraft-gps-garmin-ga35-photo")
                            HandbookSourceLink(R.string.handbook_aircraft_gps_garmin_ga35_gps_interface, AIRCRAFT_GPS_GARMIN_GA35_GPS_INTERFACE, "handbook-aircraft-gps-garmin-ga35-gps_interface")
                        }
                        HandbookAntenna.AIRCRAFT_IRIDIUM_COMANT_CI490 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_iridium_comant_ci490_flightcell_drawing, AIRCRAFT_IRIDIUM_COMANT_CI490_FLIGHTCELL_DRAWING, "handbook-aircraft-iridium-comant-ci490-flightcell_drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_iridium_comant_ci490_flightcell_manual, AIRCRAFT_IRIDIUM_COMANT_CI490_FLIGHTCELL_MANUAL, "handbook-aircraft-iridium-comant-ci490-flightcell_manual")
                            HandbookSourceLink(R.string.handbook_aircraft_iridium_comant_ci490_comant_datasheet, AIRCRAFT_IRIDIUM_COMANT_CI490_COMANT_DATASHEET, "handbook-aircraft-iridium-comant-ci490-comant_datasheet")
                        }
                        HandbookAntenna.AIRCRAFT_ELT_ARTEX_110773 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_elt_artex_110773_manufacturer_manual, AIRCRAFT_ELT_ARTEX_110773_MANUFACTURER_MANUAL, "handbook-aircraft-elt-artex-110773-manufacturer_manual")
                            HandbookSourceLink(R.string.handbook_aircraft_elt_artex_110773_manufacturer_product, AIRCRAFT_ELT_ARTEX_110773_MANUFACTURER_PRODUCT, "handbook-aircraft-elt-artex-110773-manufacturer_product")
                            HandbookSourceLink(R.string.handbook_aircraft_elt_artex_110773_noaa_sarsat, AIRCRAFT_ELT_ARTEX_110773_NOAA_SARSAT, "handbook-aircraft-elt-artex-110773-noaa_sarsat")
                            HandbookSourceLink(R.string.handbook_aircraft_elt_artex_110773_faa_aip, AIRCRAFT_ELT_ARTEX_110773_FAA_AIP, "handbook-aircraft-elt-artex-110773-faa_aip")
                            HandbookSourceLink(R.string.handbook_aircraft_elt_artex_110773_photo, AIRCRAFT_ELT_ARTEX_110773_PHOTO, "handbook-aircraft-elt-artex-110773-photo")
                        }
                        HandbookAntenna.AIRCRAFT_TCAS_ANT67A -> {
                            HandbookSourceLink(R.string.handbook_aircraft_tcas_ant67a_honeywell_install, AIRCRAFT_TCAS_ANT67A_HONEYWELL_INSTALL, "handbook-aircraft-tcas-ant67a-honeywell_install")
                            HandbookSourceLink(R.string.handbook_aircraft_tcas_ant67a_honeywell_guide, AIRCRAFT_TCAS_ANT67A_HONEYWELL_GUIDE, "handbook-aircraft-tcas-ant67a-honeywell_guide")
                            HandbookSourceLink(R.string.handbook_aircraft_tcas_ant67a_faa_guide, AIRCRAFT_TCAS_ANT67A_FAA_GUIDE, "handbook-aircraft-tcas-ant67a-faa_guide")
                            HandbookSourceLink(R.string.handbook_aircraft_tcas_ant67a_collins_stc, AIRCRAFT_TCAS_ANT67A_COLLINS_STC, "handbook-aircraft-tcas-ant67a-collins_stc")
                        }
                        HandbookAntenna.AIRCRAFT_WEATHER_RADAR_GWX75 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_weather_radar_gwx75_textron_manual, AIRCRAFT_WEATHER_RADAR_GWX75_TEXTRON_MANUAL, "handbook-aircraft-weather-radar-gwx75-textron_manual")
                            HandbookSourceLink(R.string.handbook_aircraft_weather_radar_gwx75_garmin_catalog, AIRCRAFT_WEATHER_RADAR_GWX75_GARMIN_CATALOG, "handbook-aircraft-weather-radar-gwx75-garmin_catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_weather_radar_gwx75_installation_manual, AIRCRAFT_WEATHER_RADAR_GWX75_INSTALLATION_MANUAL, "handbook-aircraft-weather-radar-gwx75-installation_manual")
                            HandbookSourceLink(R.string.handbook_aircraft_weather_radar_gwx75_phenom_manual, AIRCRAFT_WEATHER_RADAR_GWX75_PHENOM_MANUAL, "handbook-aircraft-weather-radar-gwx75-phenom_manual")
                        }
                        HandbookAntenna.AIRCRAFT_RADIO_ALTIMETER_ANTENNAS -> {
                            HandbookSourceLink(R.string.handbook_aircraft_radio_altimeter_antennas_ra_4000e_manual, AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_RA_4000E_MANUAL, "handbook-aircraft-radio-altimeter-antennas-ra_4000e_manual")
                            HandbookSourceLink(R.string.handbook_aircraft_radio_altimeter_antennas_ra_4000_manual, AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_RA_4000_MANUAL, "handbook-aircraft-radio-altimeter-antennas-ra_4000_manual")
                            HandbookSourceLink(R.string.handbook_aircraft_radio_altimeter_antennas_sensor_systems, AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_SENSOR_SYSTEMS, "handbook-aircraft-radio-altimeter-antennas-sensor_systems")
                            HandbookSourceLink(R.string.handbook_aircraft_radio_altimeter_antennas_installation_photo, AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_INSTALLATION_PHOTO, "handbook-aircraft-radio-altimeter-antennas-installation_photo")
                            HandbookSourceLink(R.string.handbook_aircraft_radio_altimeter_antennas_ntia, AIRCRAFT_RADIO_ALTIMETER_ANTENNAS_NTIA, "handbook-aircraft-radio-altimeter-antennas-ntia")
                        }
                        HandbookAntenna.AIRCRAFT_HF_FIN_A330 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_hf_fin_a330_airbus, AIRCRAFT_HF_FIN_A330_AIRBUS, "handbook-aircraft-hf-fin-a330-airbus")
                            HandbookSourceLink(R.string.handbook_aircraft_hf_fin_a330_bea, AIRCRAFT_HF_FIN_A330_BEA, "handbook-aircraft-hf-fin-a330-bea")
                            HandbookSourceLink(R.string.handbook_aircraft_hf_fin_a330_ata_23, AIRCRAFT_HF_FIN_A330_ATA_23, "handbook-aircraft-hf-fin-a330-ata_23")
                            HandbookSourceLink(R.string.handbook_aircraft_hf_fin_a330_pa0sny, AIRCRAFT_HF_FIN_A330_PA0SNY, "handbook-aircraft-hf-fin-a330-pa0sny")
                            HandbookSourceLink(R.string.handbook_aircraft_hf_fin_a330_ata_55, AIRCRAFT_HF_FIN_A330_ATA_55, "handbook-aircraft-hf-fin-a330-ata_55")
                        }
                        HandbookAntenna.AIRCRAFT_HF_TAILCONE_DC9 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_hf_tailcone_dc9_configuration_guide, AIRCRAFT_HF_TAILCONE_DC9_CONFIGURATION_GUIDE, "handbook-aircraft-hf-tailcone-dc9-configuration_guide")
                            HandbookSourceLink(R.string.handbook_aircraft_hf_tailcone_dc9_training_manual, AIRCRAFT_HF_TAILCONE_DC9_TRAINING_MANUAL, "handbook-aircraft-hf-tailcone-dc9-training_manual")
                            HandbookSourceLink(R.string.handbook_aircraft_hf_tailcone_dc9_collins_catalog, AIRCRAFT_HF_TAILCONE_DC9_COLLINS_CATALOG, "handbook-aircraft-hf-tailcone-dc9-collins_catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_hf_tailcone_dc9_installation_photo, AIRCRAFT_HF_TAILCONE_DC9_INSTALLATION_PHOTO, "handbook-aircraft-hf-tailcone-dc9-installation_photo")
                            HandbookSourceLink(R.string.handbook_aircraft_hf_tailcone_dc9_faa, AIRCRAFT_HF_TAILCONE_DC9_FAA, "handbook-aircraft-hf-tailcone-dc9-faa")
                        }
                        HandbookAntenna.AIRCRAFT_HF_PROBE_747 -> {
                            HandbookSourceLink(R.string.handbook_aircraft_hf_probe_747_training_manual, AIRCRAFT_HF_PROBE_747_TRAINING_MANUAL, "handbook-aircraft-hf-probe-747-training_manual")
                            HandbookSourceLink(R.string.handbook_aircraft_hf_probe_747_archive, AIRCRAFT_HF_PROBE_747_ARCHIVE, "handbook-aircraft-hf-probe-747-archive")
                            HandbookSourceLink(R.string.handbook_aircraft_hf_probe_747_installation_photo, AIRCRAFT_HF_PROBE_747_INSTALLATION_PHOTO, "handbook-aircraft-hf-probe-747-installation_photo")
                            HandbookSourceLink(R.string.handbook_aircraft_hf_probe_747_retrofit, AIRCRAFT_HF_PROBE_747_RETROFIT, "handbook-aircraft-hf-probe-747-retrofit")
                        }
                        HandbookAntenna.AIRCRAFT_LORAN_A_TRAILING_WIRE -> {
                            HandbookSourceLink(R.string.handbook_aircraft_loran_a_trailing_wire_mit, AIRCRAFT_LORAN_A_TRAILING_WIRE_MIT, "handbook-aircraft-loran-a-trailing-wire-mit")
                            HandbookSourceLink(R.string.handbook_aircraft_loran_a_trailing_wire_receiver_manual, AIRCRAFT_LORAN_A_TRAILING_WIRE_RECEIVER_MANUAL, "handbook-aircraft-loran-a-trailing-wire-receiver_manual")
                            HandbookSourceLink(R.string.handbook_aircraft_loran_a_trailing_wire_reel_manual, AIRCRAFT_LORAN_A_TRAILING_WIRE_REEL_MANUAL, "handbook-aircraft-loran-a-trailing-wire-reel_manual")
                            HandbookSourceLink(R.string.handbook_aircraft_loran_a_trailing_wire_installation_photo, AIRCRAFT_LORAN_A_TRAILING_WIRE_INSTALLATION_PHOTO, "handbook-aircraft-loran-a-trailing-wire-installation_photo")
                        }
                        HandbookAntenna.AIRCRAFT_OMEGA_WING_LOOPS -> {
                            HandbookSourceLink(R.string.handbook_aircraft_omega_wing_loops_catalog, AIRCRAFT_OMEGA_WING_LOOPS_CATALOG, "handbook-aircraft-omega-wing-loops-catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_omega_wing_loops_drawing, AIRCRAFT_OMEGA_WING_LOOPS_DRAWING, "handbook-aircraft-omega-wing-loops-drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_omega_wing_loops_faa, AIRCRAFT_OMEGA_WING_LOOPS_FAA, "handbook-aircraft-omega-wing-loops-faa")
                            HandbookSourceLink(R.string.handbook_aircraft_omega_wing_loops_patent, AIRCRAFT_OMEGA_WING_LOOPS_PATENT, "handbook-aircraft-omega-wing-loops-patent")
                        }
                        HandbookAntenna.AIRCRAFT_LORAN_A_TAIL_CAP -> {
                            HandbookSourceLink(R.string.handbook_aircraft_loran_a_tail_cap_catalog, AIRCRAFT_LORAN_A_TAIL_CAP_CATALOG, "handbook-aircraft-loran-a-tail-cap-catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_loran_a_tail_cap_drawing, AIRCRAFT_LORAN_A_TAIL_CAP_DRAWING, "handbook-aircraft-loran-a-tail-cap-drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_loran_a_tail_cap_faa, AIRCRAFT_LORAN_A_TAIL_CAP_FAA, "handbook-aircraft-loran-a-tail-cap-faa")
                        }
                        HandbookAntenna.AIRCRAFT_OMEGA_VLF_WHIP -> {
                            HandbookSourceLink(R.string.handbook_aircraft_omega_vlf_whip_catalog, AIRCRAFT_OMEGA_VLF_WHIP_CATALOG, "handbook-aircraft-omega-vlf-whip-catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_omega_vlf_whip_drawing, AIRCRAFT_OMEGA_VLF_WHIP_DRAWING, "handbook-aircraft-omega-vlf-whip-drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_omega_vlf_whip_faa, AIRCRAFT_OMEGA_VLF_WHIP_FAA, "handbook-aircraft-omega-vlf-whip-faa")
                        }
                        HandbookAntenna.AIRCRAFT_VHF_COM_SLOT -> {
                            HandbookSourceLink(R.string.handbook_aircraft_vhf_com_slot_catalog, AIRCRAFT_VHF_COM_SLOT_CATALOG, "handbook-aircraft-vhf-com-slot-catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_vhf_com_slot_drawing, AIRCRAFT_VHF_COM_SLOT_DRAWING, "handbook-aircraft-vhf-com-slot-drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_vhf_com_slot_faa, AIRCRAFT_VHF_COM_SLOT_FAA, "handbook-aircraft-vhf-com-slot-faa")
                        }
                        HandbookAntenna.AIRCRAFT_ADF_CROSSED_LOOP -> {
                            HandbookSourceLink(R.string.handbook_aircraft_adf_crossed_loop_catalog, AIRCRAFT_ADF_CROSSED_LOOP_CATALOG, "handbook-aircraft-adf-crossed-loop-catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_adf_crossed_loop_drawing, AIRCRAFT_ADF_CROSSED_LOOP_DRAWING, "handbook-aircraft-adf-crossed-loop-drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_adf_crossed_loop_faa, AIRCRAFT_ADF_CROSSED_LOOP_FAA, "handbook-aircraft-adf-crossed-loop-faa")
                            HandbookSourceLink(R.string.handbook_aircraft_adf_crossed_loop_specification, AIRCRAFT_ADF_CROSSED_LOOP_SPECIFICATION, "handbook-aircraft-adf-crossed-loop-specification")
                        }
                        HandbookAntenna.AIRCRAFT_HF_WIRE -> {
                            HandbookSourceLink(R.string.handbook_aircraft_hf_wire_catalog, AIRCRAFT_HF_WIRE_CATALOG, "handbook-aircraft-hf-wire-catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_hf_wire_drawing, AIRCRAFT_HF_WIRE_DRAWING, "handbook-aircraft-hf-wire-drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_hf_wire_faa, AIRCRAFT_HF_WIRE_FAA, "handbook-aircraft-hf-wire-faa")
                        }
                        HandbookAntenna.AIRCRAFT_COMBINED_COM_VOR -> {
                            HandbookSourceLink(R.string.handbook_aircraft_combined_com_vor_catalog, AIRCRAFT_COMBINED_COM_VOR_CATALOG, "handbook-aircraft-combined-com-vor-catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_combined_com_vor_drawing, AIRCRAFT_COMBINED_COM_VOR_DRAWING, "handbook-aircraft-combined-com-vor-drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_combined_com_vor_faa, AIRCRAFT_COMBINED_COM_VOR_FAA, "handbook-aircraft-combined-com-vor-faa")
                        }
                        HandbookAntenna.AIRCRAFT_SSR_ANNULAR_SLOT -> {
                            HandbookSourceLink(R.string.handbook_aircraft_ssr_annular_slot_catalog, AIRCRAFT_SSR_ANNULAR_SLOT_CATALOG, "handbook-aircraft-ssr-annular-slot-catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_ssr_annular_slot_drawing, AIRCRAFT_SSR_ANNULAR_SLOT_DRAWING, "handbook-aircraft-ssr-annular-slot-drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_ssr_annular_slot_faa, AIRCRAFT_SSR_ANNULAR_SLOT_FAA, "handbook-aircraft-ssr-annular-slot-faa")
                        }
                        HandbookAntenna.AIRCRAFT_SSR_TRANSPONDER_ROD -> {
                            HandbookSourceLink(R.string.handbook_aircraft_ssr_transponder_rod_catalog, AIRCRAFT_SSR_TRANSPONDER_ROD_CATALOG, "handbook-aircraft-ssr-transponder-rod-catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_ssr_transponder_rod_drawing, AIRCRAFT_SSR_TRANSPONDER_ROD_DRAWING, "handbook-aircraft-ssr-transponder-rod-drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_ssr_transponder_rod_faa, AIRCRAFT_SSR_TRANSPONDER_ROD_FAA, "handbook-aircraft-ssr-transponder-rod-faa")
                        }
                        HandbookAntenna.AIRCRAFT_DME_BLADE -> {
                            HandbookSourceLink(R.string.handbook_aircraft_dme_blade_catalog, AIRCRAFT_DME_BLADE_CATALOG, "handbook-aircraft-dme-blade-catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_dme_blade_drawing, AIRCRAFT_DME_BLADE_DRAWING, "handbook-aircraft-dme-blade-drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_dme_blade_faa, AIRCRAFT_DME_BLADE_FAA, "handbook-aircraft-dme-blade-faa")
                        }
                        HandbookAntenna.AIRCRAFT_ILS_GLIDE_SLOPE -> {
                            HandbookSourceLink(R.string.handbook_aircraft_ils_glide_slope_catalog, AIRCRAFT_ILS_GLIDE_SLOPE_CATALOG, "handbook-aircraft-ils-glide-slope-catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_ils_glide_slope_faa, AIRCRAFT_ILS_GLIDE_SLOPE_FAA, "handbook-aircraft-ils-glide-slope-faa")
                            HandbookSourceLink(R.string.handbook_aircraft_ils_glide_slope_installation, AIRCRAFT_ILS_GLIDE_SLOPE_INSTALLATION, "handbook-aircraft-ils-glide-slope-installation")
                        }
                        HandbookAntenna.AIRCRAFT_ILS_MARKER -> {
                            HandbookSourceLink(R.string.handbook_aircraft_ils_marker_catalog, AIRCRAFT_ILS_MARKER_CATALOG, "handbook-aircraft-ils-marker-catalog")
                            HandbookSourceLink(R.string.handbook_aircraft_ils_marker_drawing, AIRCRAFT_ILS_MARKER_DRAWING, "handbook-aircraft-ils-marker-drawing")
                            HandbookSourceLink(R.string.handbook_aircraft_ils_marker_faa, AIRCRAFT_ILS_MARKER_FAA, "handbook-aircraft-ils-marker-faa")
                        }
                        HandbookAntenna.AIRCRAFT_VOR_LOC -> {
                            HandbookSourceLink(R.string.handbook_aircraft_vor_loc_comant, AIRCRAFT_VOR_LOC_COMANT, "handbook-aircraft-vor-loc-comant")
                            HandbookSourceLink(R.string.handbook_aircraft_vor_loc_csobeech, AIRCRAFT_VOR_LOC_CSOBEECH, "handbook-aircraft-vor-loc-csobeech")
                            HandbookSourceLink(R.string.handbook_aircraft_vor_loc_faa, AIRCRAFT_VOR_LOC_FAA, "handbook-aircraft-vor-loc-faa")
                        }
                        HandbookAntenna.AIRCRAFT_VHF_COM_BLADE -> {
                            HandbookSourceLink(R.string.handbook_aircraft_vhf_com_blade_comant, AIRCRAFT_VHF_COM_BLADE_COMANT, "handbook-aircraft-vhf-com-blade-comant")
                            HandbookSourceLink(R.string.handbook_aircraft_vhf_com_blade_faa_handbook, AIRCRAFT_VHF_COM_BLADE_FAA_HANDBOOK, "handbook-aircraft-vhf-com-blade-faa_handbook")
                            HandbookSourceLink(R.string.handbook_aircraft_vhf_com_blade_faa_ac, AIRCRAFT_VHF_COM_BLADE_FAA_AC, "handbook-aircraft-vhf-com-blade-faa_ac")
                        }
                        HandbookAntenna.GPS_L1_QUADRIFILAR -> {
                            HandbookSourceLink(R.string.handbook_gps_l1_quadrifilar_radix, GPS_L1_QUADRIFILAR_RADIX, "handbook-gps-l1-quadrifilar-radix")
                            HandbookSourceLink(R.string.handbook_gps_l1_quadrifilar_quectel, GPS_L1_QUADRIFILAR_QUECTEL, "handbook-gps-l1-quadrifilar-quectel")
                            HandbookSourceLink(R.string.handbook_gps_l1_quadrifilar_esa, GPS_L1_QUADRIFILAR_ESA, "handbook-gps-l1-quadrifilar-esa")
                            HandbookSourceLink(R.string.handbook_gps_l1_quadrifilar_jotron, GPS_L1_QUADRIFILAR_JOTRON, "handbook-gps-l1-quadrifilar-jotron")
                            HandbookSourceLink(R.string.handbook_gps_l1_quadrifilar_kent, GPS_L1_QUADRIFILAR_KENT, "handbook-gps-l1-quadrifilar-kent")
                        }
                        HandbookAntenna.DOPPLER_DF_ARRAY -> {
                            HandbookSourceLink(R.string.handbook_doppler_df_array_avitec, DOPPLER_DF_ARRAY_AVITEC, "handbook-doppler-df-array-avitec")
                            HandbookSourceLink(R.string.handbook_doppler_df_array_models, DOPPLER_DF_ARRAY_MODELS, "handbook-doppler-df-array-models")
                            HandbookSourceLink(R.string.handbook_doppler_df_array_summing, DOPPLER_DF_ARRAY_SUMMING, "handbook-doppler-df-array-summing")
                        }
                        HandbookAntenna.ADCOCK_H_DIRECTION_FINDER -> {
                            HandbookSourceLink(R.string.handbook_adcock_h_direction_finder_patent, ADCOCK_H_DIRECTION_FINDER_PATENT, "handbook-adcock-h-direction-finder-patent")
                            HandbookSourceLink(R.string.handbook_adcock_h_direction_finder_an006, ADCOCK_H_DIRECTION_FINDER_AN006, "handbook-adcock-h-direction-finder-an006")
                            HandbookSourceLink(R.string.handbook_adcock_h_direction_finder_rdf, ADCOCK_H_DIRECTION_FINDER_RDF, "handbook-adcock-h-direction-finder-rdf")
                        }
                        HandbookAntenna.MARINE_CROSSED_LOOP_DF -> {
                            HandbookSourceLink(R.string.handbook_marine_crossed_loop_df_marconi, MARINE_CROSSED_LOOP_DF_MARCONI, "handbook-marine-crossed-loop-df-marconi")
                            HandbookSourceLink(R.string.handbook_marine_crossed_loop_df_iala, MARINE_CROSSED_LOOP_DF_IALA, "handbook-marine-crossed-loop-df-iala")
                            HandbookSourceLink(R.string.handbook_marine_crossed_loop_df_navigation, MARINE_CROSSED_LOOP_DF_NAVIGATION, "handbook-marine-crossed-loop-df-navigation")
                            HandbookSourceLink(R.string.handbook_marine_crossed_loop_df_japan, MARINE_CROSSED_LOOP_DF_JAPAN, "handbook-marine-crossed-loop-df-japan")
                        }
                        HandbookAntenna.MARINE_HF_WHIP -> {
                            HandbookSourceLink(R.string.handbook_marine_hf_whip_banten, MARINE_HF_WHIP_BANTEN, "handbook-marine-hf-whip-banten")
                            HandbookSourceLink(R.string.handbook_marine_hf_whip_icom, MARINE_HF_WHIP_ICOM, "handbook-marine-hf-whip-icom")
                            HandbookSourceLink(R.string.handbook_marine_hf_whip_manual, MARINE_HF_WHIP_MANUAL, "handbook-marine-hf-whip-manual")
                        }
                        HandbookAntenna.MOBILE_UHF_COLLINEAR -> {
                            HandbookSourceLink(R.string.handbook_mobile_uhf_collinear_pctel, MOBILE_UHF_COLLINEAR_PCTEL, "handbook-mobile-uhf-collinear-pctel")
                            HandbookSourceLink(R.string.handbook_mobile_uhf_collinear_dpd, MOBILE_UHF_COLLINEAR_DPD, "handbook-mobile-uhf-collinear-dpd")
                        }
                        HandbookAntenna.PASSIVE_MICROWAVE_REFLECTOR -> {
                            HandbookSourceLink(R.string.handbook_passive_microwave_reflector_ntia, PASSIVE_MICROWAVE_REFLECTOR_NTIA, "handbook-passive-microwave-reflector-ntia")
                            HandbookSourceLink(R.string.handbook_passive_microwave_reflector_microflect, PASSIVE_MICROWAVE_REFLECTOR_MICROFLECT, "handbook-passive-microwave-reflector-microflect")
                            HandbookSourceLink(R.string.handbook_passive_microwave_reflector_ktoo, PASSIVE_MICROWAVE_REFLECTOR_KTOO, "handbook-passive-microwave-reflector-ktoo")
                        }
                        HandbookAntenna.HORN_REFLECTOR_RELAY -> {
                            HandbookSourceLink(R.string.handbook_horn_reflector_relay_bell, HORN_REFLECTOR_RELAY_BELL, "handbook-horn-reflector-relay-bell")
                            HandbookSourceLink(R.string.handbook_horn_reflector_relay_photo, HORN_REFLECTOR_RELAY_PHOTO, "handbook-horn-reflector-relay-photo")
                            HandbookSourceLink(R.string.handbook_horn_reflector_relay_labs, HORN_REFLECTOR_RELAY_LABS, "handbook-horn-reflector-relay-labs")
                        }
                        HandbookAntenna.UHF_FOUR_FACE_BROADCAST_ARRAY -> {
                            HandbookSourceLink(R.string.handbook_uhf_four_face_broadcast_array_kathrein, UHF_FOUR_FACE_BROADCAST_ARRAY_KATHREIN, "handbook-uhf-four-face-broadcast-array-kathrein")
                            HandbookSourceLink(R.string.handbook_uhf_four_face_broadcast_array_marconi, UHF_FOUR_FACE_BROADCAST_ARRAY_MARCONI, "handbook-uhf-four-face-broadcast-array-marconi")
                            HandbookSourceLink(R.string.handbook_uhf_four_face_broadcast_array_bbc, UHF_FOUR_FACE_BROADCAST_ARRAY_BBC, "handbook-uhf-four-face-broadcast-array-bbc")
                        }
                        HandbookAntenna.VHF_UHF_EIGHT_DIPOLE_PANEL -> {
                            HandbookSourceLink(R.string.handbook_vhf_uhf_eight_dipole_panel_belco, VHF_UHF_EIGHT_DIPOLE_PANEL_BELCO, "handbook-vhf-uhf-eight-dipole-panel-belco")
                            HandbookSourceLink(R.string.handbook_vhf_uhf_eight_dipole_panel_belco_page, VHF_UHF_EIGHT_DIPOLE_PANEL_BELCO_PAGE, "handbook-vhf-uhf-eight-dipole-panel-belco_page")
                            HandbookSourceLink(R.string.handbook_vhf_uhf_eight_dipole_panel_marconi, VHF_UHF_EIGHT_DIPOLE_PANEL_MARCONI, "handbook-vhf-uhf-eight-dipole-panel-marconi")
                            HandbookSourceLink(R.string.handbook_vhf_uhf_eight_dipole_panel_itu, VHF_UHF_EIGHT_DIPOLE_PANEL_ITU, "handbook-vhf-uhf-eight-dipole-panel-itu")
                        }
                        HandbookAntenna.VHF_FOUR_DIPOLE_PANEL -> {
                            HandbookSourceLink(R.string.handbook_vhf_four_dipole_panel_marconi, VHF_FOUR_DIPOLE_PANEL_MARCONI, "handbook-vhf-four-dipole-panel-marconi")
                            HandbookSourceLink(R.string.handbook_vhf_four_dipole_panel_belco, VHF_FOUR_DIPOLE_PANEL_BELCO, "handbook-vhf-four-dipole-panel-belco")
                            HandbookSourceLink(R.string.handbook_vhf_four_dipole_panel_itu, VHF_FOUR_DIPOLE_PANEL_ITU, "handbook-vhf-four-dipole-panel-itu")
                        }
                        HandbookAntenna.HF_CURTAIN_HRS -> {
                            HandbookSourceLink(R.string.handbook_hf_curtain_hrs_itu, HF_CURTAIN_HRS_ITU, "handbook-hf-curtain-hrs-itu")
                            HandbookSourceLink(R.string.handbook_hf_curtain_hrs_apc, HF_CURTAIN_HRS_APC, "handbook-hf-curtain-hrs-apc")
                            HandbookSourceLink(R.string.handbook_hf_curtain_hrs_moosbrunn, HF_CURTAIN_HRS_MOOSBRUNN, "handbook-hf-curtain-hrs-moosbrunn")
                            HandbookSourceLink(R.string.handbook_hf_curtain_hrs_bbc, HF_CURTAIN_HRS_BBC, "handbook-hf-curtain-hrs-bbc")
                        }
                        HandbookAntenna.HF_QUADRANT -> {
                            HandbookSourceLink(R.string.handbook_hf_quadrant_wells, HF_QUADRANT_WELLS, "handbook-hf-quadrant-wells")
                            HandbookSourceLink(R.string.handbook_hf_quadrant_moosbrunn, HF_QUADRANT_MOOSBRUNN, "handbook-hf-quadrant-moosbrunn")
                            HandbookSourceLink(R.string.handbook_hf_quadrant_beaumont, HF_QUADRANT_BEAUMONT, "handbook-hf-quadrant-beaumont")
                            HandbookSourceLink(R.string.handbook_hf_quadrant_hq, HF_QUADRANT_HQ, "handbook-hf-quadrant-hq")
                        }
                        HandbookAntenna.HF_WIRE_PYRAMID -> {
                            HandbookSourceLink(R.string.handbook_hf_wire_pyramid_veszpremi, HF_WIRE_PYRAMID_VESZPREMI, "handbook-hf-wire-pyramid-veszpremi")
                            HandbookSourceLink(R.string.handbook_hf_wire_pyramid_thieme, HF_WIRE_PYRAMID_THIEME, "handbook-hf-wire-pyramid-thieme")
                        }
                        HandbookAntenna.HF_CLOSED_BROADBAND_DIPOLE -> {
                            HandbookSourceLink(R.string.handbook_hf_closed_broadband_dipole_guertler_collyer, HF_CLOSED_BROADBAND_DIPOLE_GUERTLER_COLLYER, "handbook-hf-closed-broadband-dipole-guertler_collyer")
                            HandbookSourceLink(R.string.handbook_hf_closed_broadband_dipole_rsgb, HF_CLOSED_BROADBAND_DIPOLE_RSGB, "handbook-hf-closed-broadband-dipole-rsgb")
                        }
                        HandbookAntenna.LANDSTORFER_TRIBROKEN_DIPOLE -> {
                            Text(stringResource(R.string.handbook_landstorfer_tribroken_dipole_publication))
                            HandbookSourceLink(R.string.handbook_landstorfer_tribroken_dipole_wireless_world, LANDSTORFER_TRIBROKEN_DIPOLE_WIRELESS_WORLD, "handbook-landstorfer-tribroken-dipole-wireless_world")
                            HandbookSourceLink(R.string.handbook_landstorfer_tribroken_dipole_tum, LANDSTORFER_TRIBROKEN_DIPOLE_TUM, "handbook-landstorfer-tribroken-dipole-tum")
                        }
                        HandbookAntenna.BENSCH_EXTENDED_DIPOLES -> {
                            Text(stringResource(R.string.handbook_bensch_extended_dipoles_publication))
                            HandbookSourceLink(R.string.handbook_bensch_extended_dipoles_steer, BENSCH_EXTENDED_DIPOLES_STEER, "handbook-bensch-extended-dipoles-steer")
                        }
                        HandbookAntenna.DJ5XA_23CM_YAGI -> {
                            HandbookSourceLink(R.string.handbook_dj5xa_23cm_yagi_article, DJ5XA_23CM_YAGI_ARTICLE, "handbook-dj5xa-23cm-yagi-article")
                            HandbookSourceLink(R.string.handbook_dj5xa_23cm_yagi_drawing, DJ5XA_23CM_YAGI_DRAWING, "handbook-dj5xa-23cm-yagi-drawing")
                        }
                        HandbookAntenna.DK2LR_23CM_ARRAY -> {
                            HandbookSourceLink(R.string.handbook_dk2lr_23cm_array_article, DK2LR_23CM_ARRAY_ARTICLE, "handbook-dk2lr-23cm-array-article")
                            HandbookSourceLink(R.string.handbook_dk2lr_23cm_array_drawing, DK2LR_23CM_ARRAY_DRAWING, "handbook-dk2lr-23cm-array-drawing")
                        }
                        HandbookAntenna.DL3WR_23CM_LOOP_YAGI -> {
                            HandbookSourceLink(R.string.handbook_dl3wr_23cm_loop_yagi_article, DL3WR_23CM_LOOP_YAGI_ARTICLE, "handbook-dl3wr-23cm-loop-yagi-article")
                            HandbookSourceLink(R.string.handbook_dl3wr_23cm_loop_yagi_drawing, DL3WR_23CM_LOOP_YAGI_DRAWING, "handbook-dl3wr-23cm-loop-yagi-drawing")
                        }
                        HandbookAntenna.DJ1SL_23CM_HELIX -> {
                            HandbookSourceLink(R.string.handbook_dj1sl_23cm_helix_article, DJ1SL_23CM_HELIX_ARTICLE, "handbook-dj1sl-23cm-helix-article")
                            HandbookSourceLink(R.string.handbook_dj1sl_23cm_helix_drawing, DJ1SL_23CM_HELIX_DRAWING, "handbook-dj1sl-23cm-helix-drawing")
                        }
                        HandbookAntenna.SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN -> {
                            HandbookSourceLink(R.string.handbook_scientific_atlanta_standard_gain_horn_catalog, SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN_CATALOG, "handbook-scientific-atlanta-standard-gain-horn-catalog")
                            HandbookSourceLink(R.string.handbook_scientific_atlanta_standard_gain_horn_jpl, SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN_JPL, "handbook-scientific-atlanta-standard-gain-horn-jpl")
                            HandbookSourceLink(R.string.handbook_scientific_atlanta_standard_gain_horn_dtu, SCIENTIFIC_ATLANTA_STANDARD_GAIN_HORN_DTU, "handbook-scientific-atlanta-standard-gain-horn-dtu")
                        }
                        HandbookAntenna.W3DZZ_TRIBAND_BEAM -> {
                            HandbookSourceLink(R.string.handbook_w3dzz_triband_beam_qst, W3DZZ_TRIBAND_BEAM_QST, "handbook-w3dzz-triband-beam-qst")
                            HandbookSourceLink(R.string.handbook_w3dzz_triband_beam_funktechnik, W3DZZ_TRIBAND_BEAM_FUNKTECHNIK, "handbook-w3dzz-triband-beam-funktechnik")
                        }
                        HandbookAntenna.DL1FK_TRIBAND_BEAM ->
                            HandbookSourceLink(R.string.handbook_dl1fk_triband_beam_qst, DL1FK_TRIBAND_BEAM_QST, "handbook-dl1fk-triband-beam-qst")
                        HandbookAntenna.VK2AOU_TRIBAND_BEAM -> {
                            HandbookSourceLink(R.string.handbook_vk2aou_triband_beam_author, VK2AOU_TRIBAND_BEAM_AUTHOR, "handbook-vk2aou-triband-beam-author")
                            HandbookSourceLink(R.string.handbook_vk2aou_triband_beam_radiouniverse, VK2AOU_TRIBAND_BEAM_RADIOUNIVERSE, "handbook-vk2aou-triband-beam-radiouniverse")
                        }
                        HandbookAntenna.G4ZU_TRIBAND_BEAM ->
                            HandbookSourceLink(R.string.handbook_g4zu_triband_beam_qst, G4ZU_TRIBAND_BEAM_QST, "handbook-g4zu-triband-beam-qst")
                        HandbookAntenna.G3YDX_MINI_QUAD -> {
                            HandbookSourceLink(R.string.handbook_g3ydx_mini_quad_r3rt, G3YDX_MINI_QUAD_R3RT, "handbook-g3ydx-mini-quad-r3rt")
                            HandbookSourceLink(R.string.handbook_g3ydx_mini_quad_cebik, G3YDX_MINI_QUAD_CEBIK, "handbook-g3ydx-mini-quad-cebik")
                        }
                        HandbookAntenna.TEN_METER_FIBERGLASS_BEAM ->
                            HandbookSourceLink(R.string.handbook_ten_meter_fiberglass_beam_cebik, TEN_METER_FIBERGLASS_BEAM_CEBIK, "handbook-ten-meter-fiberglass-beam-cebik")
                        HandbookAntenna.W8YIN_HELICAL_MINI_BEAM -> {
                            HandbookSourceLink(R.string.handbook_w8yin_helical_mini_beam_pzk, W8YIN_HELICAL_MINI_BEAM_PZK, "handbook-w8yin-helical-mini-beam-pzk")
                            HandbookSourceLink(R.string.handbook_w8yin_helical_mini_beam_magazine, W8YIN_HELICAL_MINI_BEAM_MAGAZINE, "handbook-w8yin-helical-mini-beam-magazine")
                            HandbookSourceLink(R.string.handbook_w8yin_helical_mini_beam_dresden, W8YIN_HELICAL_MINI_BEAM_DRESDEN, "handbook-w8yin-helical-mini-beam-dresden")
                        }
                        HandbookAntenna.VK2AOU_LOADED_MINI_BEAM -> {
                            HandbookSourceLink(R.string.handbook_vk2aou_loaded_mini_beam_article, VK2AOU_LOADED_MINI_BEAM_ARTICLE, "handbook-vk2aou-loaded-mini-beam-article")
                            HandbookSourceLink(R.string.handbook_vk2aou_loaded_mini_beam_triband, VK2AOU_LOADED_MINI_BEAM_TRIBAND, "handbook-vk2aou-loaded-mini-beam-triband")
                        }
                        HandbookAntenna.G3LDO_DOUBLE_D -> {
                            HandbookSourceLink(R.string.handbook_g3ldo_double_d_qst, G3LDO_DOUBLE_D_QST, "handbook-g3ldo-double-d-qst")
                            HandbookSourceLink(R.string.handbook_g3ldo_double_d_ham_radio, G3LDO_DOUBLE_D_HAM_RADIO, "handbook-g3ldo-double-d-ham-radio")
                            HandbookSourceLink(R.string.handbook_g3ldo_double_d_cq_sk, G3LDO_DOUBLE_D_CQ_SK, "handbook-g3ldo-double-d-cq-sk")
                        }
                        HandbookAntenna.W9PNE_X_BEAM -> {
                            HandbookSourceLink(R.string.handbook_w9pne_x_beam_qsl, W9PNE_X_BEAM_QSL, "handbook-w9pne-x-beam-qsl")
                            HandbookSourceLink(R.string.handbook_w9pne_x_beam_magazine, W9PNE_X_BEAM_MAGAZINE, "handbook-w9pne-x-beam-magazine")
                            HandbookSourceLink(R.string.handbook_w9pne_x_beam_cebik, W9PNE_X_BEAM_CEBIK, "handbook-w9pne-x-beam-cebik")
                        }
                        HandbookAntenna.TERMINATED_LONG_WIRE ->
                            HandbookSourceLink(R.string.handbook_terminated_long_wire_cebik, TERMINATED_LONG_WIRE_CEBIK, "handbook-terminated-long-wire-cebik")
                        HandbookAntenna.K4EF_SIX_BAND_WIRE ->
                            HandbookSourceLink(R.string.handbook_k4ef_six_band_wire_ham_radio, K4EF_SIX_BAND_WIRE_HAM_RADIO, "handbook-k4ef-six-band-wire-ham-radio")
                        HandbookAntenna.DL7AB_MULTIBAND_WIRE -> {
                            HandbookSourceLink(R.string.handbook_dl7ab_multiband_wire_arrl, DL7AB_MULTIBAND_WIRE_ARRL, "handbook-dl7ab-multiband-wire-arrl")
                            HandbookSourceLink(R.string.handbook_dl7ab_multiband_wire_dk7zb, DL7AB_MULTIBAND_WIRE_DK7ZB, "handbook-dl7ab-multiband-wire-dk7zb")
                        }
                        HandbookAntenna.HORIZONTAL_VEE_BEAM -> {
                            Text(stringResource(R.string.handbook_obtuse_vee_pages))
                            HandbookSourceLink(R.string.handbook_obtuse_vee_arrl, OBTUSE_VEE_ARRL, "handbook-obtuse-vee-arrl")
                            HandbookSourceLink(R.string.handbook_obtuse_vee_amateur_radio, OBTUSE_VEE_AMATEUR_RADIO, "handbook-obtuse-vee-amateur-radio")
                            Text(stringResource(R.string.handbook_compound_vee_pages))
                            HandbookSourceLink(R.string.handbook_compound_vee_philco, COMPOUND_VEE_PHILCO, "handbook-compound-vee-philco")
                            HandbookSourceLink(R.string.handbook_compound_vee_dk8jb, COMPOUND_VEE_DK8JB, "handbook-compound-vee-dk8jb")
                            Text(stringResource(R.string.handbook_horizontal_vee_star_pages))
                            HandbookSourceLink(R.string.handbook_horizontal_vee_star_lz2gl, HORIZONTAL_VEE_STAR_LZ2GL, "handbook-horizontal-vee-star-lz2gl")
                            HandbookSourceLink(R.string.handbook_horizontal_vee_beam_cebik, HORIZONTAL_VEE_BEAM_CEBIK, "handbook-horizontal-vee-beam-cebik")
                            HandbookSourceLink(R.string.handbook_horizontal_vee_beam_musick_point, HORIZONTAL_VEE_BEAM_MUSICK_POINT, "handbook-horizontal-vee-beam-musick-point")
                            HandbookSourceLink(R.string.handbook_horizontal_vee_beam_arrl, HORIZONTAL_VEE_BEAM_ARRL, "handbook-horizontal-vee-beam-arrl")
                        }
                        HandbookAntenna.HF_MOR_GAIN_DIPOLE -> {
                            HandbookSourceLink(R.string.handbook_hf_mor_gain_dipole_patent, HF_MOR_GAIN_DIPOLE_PATENT, "handbook-hf-mor-gain-dipole-patent")
                            HandbookSourceLink(R.string.handbook_hf_mor_gain_dipole_ea6xd, HF_MOR_GAIN_DIPOLE_EA6XD, "handbook-hf-mor-gain-dipole-ea6xd")
                            HandbookSourceLink(R.string.handbook_hf_mor_gain_dipole_ea4dcu, HF_MOR_GAIN_DIPOLE_EA4DCU, "handbook-hf-mor-gain-dipole-ea4dcu")
                        }
                        HandbookAntenna.HF_OVC26_NESTED_DIPOLE -> HandbookSourceLink(
                            R.string.handbook_hf_ovc26_nested_dipole_arrl, HF_OVC26_NESTED_DIPOLE_ARRL, "handbook-hf-ovc26-nested-dipole-arrl"
                        )
                        HandbookAntenna.HF_HB9KL_NESTED_DIPOLE -> {
                            HandbookSourceLink(R.string.handbook_hf_hb9kl_nested_dipole_old_man, HF_HB9KL_NESTED_DIPOLE_OLD_MAN, "handbook-hf-hb9kl-nested-dipole-old-man")
                            HandbookSourceLink(R.string.handbook_hf_hb9kl_nested_dipole_drawing, HF_HB9KL_NESTED_DIPOLE_DRAWING, "handbook-hf-hb9kl-nested-dipole-drawing")
                            HandbookSourceLink(R.string.handbook_hf_hb9kl_nested_dipole_sones, HF_HB9KL_NESTED_DIPOLE_SONES, "handbook-hf-hb9kl-nested-dipole-sones")
                        }
                        HandbookAntenna.HF_MATCHED_FOUR_BAND_DIPOLE -> {
                            HandbookSourceLink(R.string.handbook_hf_matched_four_band_dipole_butler, HF_MATCHED_THREE_BAND_DIPOLE_BUTLER, "handbook-hf-matched-four-band-dipole-butler")
                        }
                        HandbookAntenna.HF_MATCHED_THREE_BAND_DIPOLE -> {
                            HandbookSourceLink(R.string.handbook_hf_matched_three_band_dipole_butler, HF_MATCHED_THREE_BAND_DIPOLE_BUTLER, "handbook-hf-matched-three-band-dipole-butler")
                        }
                        HandbookAntenna.HF_FAN_DIPOLE -> {
                            HandbookSourceLink(R.string.handbook_hf_fan_dipole_dk7zb, HF_FAN_DIPOLE_DK7ZB, "handbook-hf-fan-dipole-dk7zb")
                            HandbookSourceLink(R.string.handbook_hf_fan_dipole_jota, HF_FAN_DIPOLE_JOTA, "handbook-hf-fan-dipole-jota")
                            HandbookSourceLink(R.string.handbook_hf_fan_dipole_parallel_squance, HF_FAN_DIPOLE_SQUANCE, "handbook-fan-dipole-squance")
                            Text(stringResource(R.string.handbook_hf_fan_dipole_parallel_farrar))
                            Text(stringResource(R.string.handbook_hf_fan_dipole_parallel_claudet_paper))
                        }
                        HandbookAntenna.TWO_TOWER_MEDIUM_WAVE_ARRAY -> {
                            HandbookSourceLink(R.string.handbook_two_tower_medium_wave_array_wilmotte, TWO_TOWER_MEDIUM_WAVE_ARRAY_WILMOTTE, "handbook-two-tower-medium-wave-array-wilmotte")
                            HandbookSourceLink(R.string.handbook_two_tower_medium_wave_array_history, TWO_TOWER_MEDIUM_WAVE_ARRAY_HISTORY, "handbook-two-tower-medium-wave-array-history")
                            HandbookSourceLink(R.string.handbook_two_tower_medium_wave_array_eri, TWO_TOWER_MEDIUM_WAVE_ARRAY_ERI, "handbook-two-tower-medium-wave-array-eri")
                            HandbookSourceLink(R.string.handbook_two_tower_medium_wave_array_photo, TWO_TOWER_MEDIUM_WAVE_ARRAY_PHOTO, "handbook-two-tower-medium-wave-array-photo")
                        }
                        HandbookAntenna.FRANKLIN_BROADCAST_MAST -> {
                            HandbookSourceLink(R.string.handbook_franklin_broadcast_mast_bbc, FRANKLIN_BROADCAST_MAST_BBC, "handbook-franklin-broadcast-mast-bbc")
                            HandbookSourceLink(R.string.handbook_franklin_broadcast_mast_broadcasting, FRANKLIN_BROADCAST_MAST_BROADCASTING, "handbook-franklin-broadcast-mast-broadcasting")
                            HandbookSourceLink(R.string.handbook_franklin_broadcast_mast_archive, FRANKLIN_BROADCAST_MAST_ARCHIVE, "handbook-franklin-broadcast-mast-archive")
                            HandbookSourceLink(R.string.handbook_franklin_broadcast_mast_visit, FRANKLIN_BROADCAST_MAST_VISIT, "handbook-franklin-broadcast-mast-visit")
                            HandbookSourceLink(R.string.handbook_franklin_broadcast_mast_station, FRANKLIN_BROADCAST_MAST_STATION, "handbook-franklin-broadcast-mast-station")
                        }
                        HandbookAntenna.BROADCAST_MAST_RADIATOR -> {
                            HandbookSourceLink(R.string.handbook_broadcast_mast_radiator_register, BROADCAST_MAST_RADIATOR_REGISTER, "handbook-broadcast-mast-register")
                            HandbookSourceLink(R.string.handbook_broadcast_mast_radiator_wsm, BROADCAST_MAST_RADIATOR_WSM, "handbook-broadcast-mast-wsm")
                            HandbookSourceLink(R.string.handbook_broadcast_mast_radiator_photo, BROADCAST_MAST_RADIATOR_PHOTO, "handbook-broadcast-mast-photo")
                        }
                        HandbookAntenna.FLAT_SATELLITE_PANEL -> {
                            HandbookSourceLink(R.string.handbook_flat_satellite_panel_kathrein, FLAT_SATELLITE_PANEL_KATHREIN, "handbook-flat-satellite-panel-kathrein")
                            HandbookSourceLink(R.string.handbook_flat_satellite_panel_subarray, FLAT_SATELLITE_PANEL_SUBARRAY, "handbook-flat-satellite-panel-subarray")
                            HandbookSourceLink(R.string.handbook_flat_satellite_panel_patent, FLAT_SATELLITE_PANEL_PATENT, "handbook-flat-satellite-panel-patent")
                        }
                        HandbookAntenna.OFFSET_GREGORIAN_GREEN_BANK -> {
                            HandbookSourceLink(R.string.handbook_offset_gregorian_green_bank_guide, GREEN_BANK_GUIDE, "handbook-green-bank-guide")
                            HandbookSourceLink(R.string.handbook_offset_gregorian_green_bank_specification, GREEN_BANK_SPECIFICATION, "handbook-green-bank-specification")
                            HandbookSourceLink(R.string.handbook_offset_gregorian_green_bank_receivers, GREEN_BANK_RECEIVERS, "handbook-green-bank-receivers")
                            HandbookSourceLink(R.string.handbook_offset_gregorian_green_bank_photo, GREEN_BANK_PHOTO, "handbook-green-bank-photo")
                        }
                        HandbookAntenna.OFFSET_CASSEGRAIN_VLBA -> {
                            HandbookSourceLink(R.string.handbook_offset_cassegrain_vlba_report, OFFSET_CASSEGRAIN_VLBA_REPORT, "handbook-vlba-report")
                            HandbookSourceLink(R.string.handbook_offset_cassegrain_vlba_photos, OFFSET_CASSEGRAIN_VLBA_PHOTOS, "handbook-vlba-photos")
                            HandbookSourceLink(R.string.handbook_offset_cassegrain_vlba_feeds, OFFSET_CASSEGRAIN_VLBA_FEEDS, "handbook-vlba-feeds")
                            HandbookSourceLink(R.string.handbook_offset_cassegrain_vlba_signal_path, OFFSET_CASSEGRAIN_VLBA_SIGNAL_PATH, "handbook-vlba-signal-path")
                        }
                        HandbookAntenna.CASSEGRAIN_SATELLITE_DISH -> {
                            HandbookSourceLink(R.string.handbook_cassegrain_satellite_dish_nasa, CASSEGRAIN_NASA, "handbook-cassegrain-nasa")
                            HandbookSourceLink(R.string.handbook_cassegrain_satellite_dish_nrao, CASSEGRAIN_NRAO, "handbook-cassegrain-nrao")
                            HandbookSourceLink(R.string.handbook_cassegrain_satellite_dish_esa, CASSEGRAIN_ESA, "handbook-cassegrain-esa")
                        }
                        HandbookAntenna.OFFSET_SATELLITE_DISH -> {
                            HandbookSourceLink(R.string.handbook_offset_satellite_dish_eumetsat, SATELLITE_DISH_EUMETSAT, "handbook-offset-dish-eumetsat")
                            HandbookSourceLink(R.string.handbook_offset_satellite_dish_kathrein, OFFSET_DISH_KATHREIN, "handbook-offset-dish-kathrein")
                        }
                        HandbookAntenna.PRIME_FOCUS_SATELLITE_DISH -> {
                            HandbookSourceLink(R.string.handbook_prime_focus_satellite_dish_eumetsat, SATELLITE_DISH_EUMETSAT, "handbook-satellite-dish-eumetsat")
                            HandbookSourceLink(R.string.handbook_prime_focus_satellite_dish_jonsa, PRIME_FOCUS_JONSA, "handbook-prime-focus-jonsa")
                            Text(stringResource(R.string.handbook_csa_dish_book))
                        }
                        HandbookAntenna.TV_UHF_TWENTY_FOUR_ELEMENT -> Unit
                        HandbookAntenna.G4NNA_MINIATURE_DIRECTION_FINDER -> HandbookSourceLink(R.string.handbook_g4nna_miniature_direction_finder_article, G4NNA_DIRECTION_FINDER_RADCOM, "handbook-g4nna-radcom")
                        HandbookAntenna.DJ0TR_HB9CV_DIRECTION_FINDER -> HandbookSourceLink(R.string.handbook_dj0tr_hb9cv_direction_finder_article, DIRECTION_FINDING_EQUIPMENT_IARU, "handbook-dj0tr-hb9cv-iaru")
                        HandbookAntenna.FERRITE_DIRECTION_FINDER_80M -> HandbookSourceLink(R.string.handbook_80m_ferrite_direction_finder_article, FERRITE_DIRECTION_FINDER_DARC, "handbook-ferrite-direction-finder-darc")
                        HandbookAntenna.DIRECTION_FINDING_LOOP_80M -> HandbookSourceLink(R.string.handbook_80m_direction_finding_loop_article, DIRECTION_FINDING_IARU, "handbook-direction-finding-iaru")
                        HandbookAntenna.MOBILE_DISTRIBUTED_HELIX_80M -> Unit
                        HandbookAntenna.MOBILE_DISTRIBUTED_HELIX_15M -> Unit
                        HandbookAntenna.VHF_MULTI_ELEMENT_QUAD -> Unit
                        HandbookAntenna.W1HBQ_CURTAIN_QUAD -> HandbookSourceLink(R.string.handbook_w1hbq_curtain_quad_article, "https://www.worldradiohistory.com/Archive-DX/QST/80s/QST-1984-12.pdf#page=191", "handbook-w1hbq-curtain-quad-article")
                        HandbookAntenna.DL6DW_QUADRUPLE_QUAD -> HandbookSourceLink(R.string.handbook_dl6dw_quadruple_quad_article, "https://www.worldradiohistory.com/Archive-DX/VHF-Communications/VHF-COMM.1971.2.pdf#page=20", "handbook-dl6dw-quadruple-quad-article")
                        HandbookAntenna.DL7KM_HYBRID_435 -> {
                            HandbookSourceLink(R.string.handbook_dl7km_hybrid_435_drawing, "https://www.qsl.net/dl1yov/quad.pdf#page=1", "handbook-dl7km-435-drawing")
                            HandbookSourceLink(R.string.handbook_dl7km_hybrid_435_comparison, "https://www.waklam.de/amateurfunk/amateurfunk/70cm-doppelquad-antennen.php", "handbook-dl7km-435-comparison")
                        }
                        HandbookAntenna.DL7KM_HYBRID_FOUR -> HandbookSourceLink(R.string.handbook_dl7km_hybrid_four_article, "https://www.worldradiohistory.com/INTERNATIONAL/Funktechnik/70s/Funktechnik-1974-09.pdf#page=28", "handbook-dl7km-hybrid-four-article")
                        HandbookAntenna.DL7KM_HYBRID_PAIR -> HandbookSourceLink(R.string.handbook_dl7km_hybrid_pair_article, "https://www.worldradiohistory.com/INTERNATIONAL/Funktechnik/70s/Funktechnik-1974-09.pdf#page=28", "handbook-dl7km-hybrid-pair-article")
                        HandbookAntenna.DL7KM_HYBRID_DOUBLE_QUAD -> {
                            HandbookSourceLink(R.string.handbook_dl7km_hybrid_double_quad_article, "https://www.worldradiohistory.com/INTERNATIONAL/Funktechnik/70s/Funktechnik-1974-09.pdf#page=26", "handbook-dl7km-hybrid-article")
                            HandbookSourceLink(R.string.handbook_dl7km_hybrid_double_quad_drawing, "https://www.qsl.net/dl1yov/quad.pdf#page=1", "handbook-dl7km-hybrid-drawing")
                        }
                        HandbookAntenna.DOUBLE_DIAMOND_RADIATOR -> HandbookSourceLink(R.string.handbook_double_diamond_radiator_ulm, "https://mwt-www.e-technik.uni-ulm.de/public/papers/2014/2014_GEMIC_WLAN_magn-Refl.pdf#page=1", "handbook-double-diamond-radiator-ulm")
                        HandbookAntenna.FOUR_DOUBLE_QUAD_ARRAY -> HandbookSourceLink(R.string.handbook_four_double_quad_array_arrl, "https://www.worldradiohistory.com/BOOKSHELF-ARH/Technology/The%20Radio%20Amateurs%20VHF%20Manual%201972.CV01.pdf#page=194", "handbook-four-double-quad-array-arrl")
                        HandbookAntenna.STACKED_DOUBLE_QUAD -> HandbookSourceLink(R.string.handbook_stacked_double_quad_arrl, "https://www.worldradiohistory.com/BOOKSHELF-ARH/Technology/The%20Radio%20Amateurs%20VHF%20Manual%201972.CV01.pdf#page=194", "handbook-stacked-double-quad-arrl")
                        HandbookAntenna.STACKED_V_UHF -> HandbookSourceLink(R.string.handbook_stacked_v_uhf_an_sof, "https://antennasimulator.com/index.php/knowledge-base/directional-v-antenna/", "handbook-stacked-v-uhf-an-sof")
                        HandbookAntenna.HELIKON -> HandbookSourceLink(R.string.handbook_helikon_racal_catalogue, "https://www.radiomanual.info/schemi/Surplus_Handbooks/Racal_antennas_catalogue_1986.pdf#page=28", "handbook-helikon-racal-catalogue")
                        HandbookAntenna.SHORT_NORMAL_HELIX -> HandbookSourceLink(
                            R.string.handbook_short_normal_helix_article, SHORT_NORMAL_HELIX_TONG, "handbook-short-normal-helix-tong",
                        )
                        HandbookAntenna.TRIANGULAR_V_LPA -> HandbookSourceLink(
                            R.string.handbook_triangular_v_lpa_article, TRIANGULAR_V_LPA_PATENT, "handbook-triangular-v-lpa-patent",
                        )
                        HandbookAntenna.V_MEANDER_LPA -> {
                            HandbookSourceLink(R.string.handbook_v_meander_lpa_article, V_MEANDER_LPA_PATENT, "handbook-v-meander-lpa-patent")
                            HandbookSourceLink(R.string.handbook_v_meander_broadcast_riyadh, V_MEANDER_LPA_BROADCAST_RIYADH, "handbook-v-meander-broadcast-riyadh")
                            HandbookSourceLink(R.string.handbook_v_meander_broadcast_knappich, V_MEANDER_LPA_BROADCAST_KNAPPICH, "handbook-v-meander-broadcast-knappich")
                            HandbookSourceLink(R.string.handbook_v_meander_broadcast_moosbrunn, V_MEANDER_LPA_BROADCAST_MOOSBRUNN, "handbook-v-meander-broadcast-moosbrunn")
                        }
                        HandbookAntenna.TRANSVERSE_CROSS_YAGI -> HandbookSourceLink(
                            R.string.handbook_transverse_cross_yagi_article, TRANSVERSE_CROSS_YAGI_ARRL, "handbook-transverse-yagi-arrl",
                        )
                        HandbookAntenna.STAGGERED_CROSS_YAGI -> {
                            HandbookSourceLink(R.string.handbook_staggered_cross_yagi_article, G3JVQ_TWISTER_ARTICLE, "handbook-staggered-yagi-article")
                            HandbookSourceLink(R.string.handbook_staggered_cross_yagi_archive_photo, MOONBOUNCER_ARCHIVE_PHOTO, "handbook-staggered-yagi-archive-photo")
                        }
                        HandbookAntenna.G3JVQ_TWISTER -> HandbookSourceLink(
                            R.string.handbook_g3jvq_twister_publication, G3JVQ_TWISTER_ARTICLE, "handbook-g3jvq-twister-publication",
                        )
                        HandbookAntenna.DL6MH_REFLECTOR_ARRAY -> HandbookSourceLink(R.string.handbook_dl6mh_reflector_array_publication, DL6MH_FUNKSCHAU, "handbook-dl6mh-funkschau")
                        HandbookAntenna.YAGI_OK1DE -> HandbookSourceLink(R.string.handbook_yagi_ok1de_publication, OK1DE_ORIGINAL, "handbook-ok1de-original")
                        HandbookAntenna.QH_BEAM -> HandbookSourceLink(R.string.handbook_qh_beam_article, QH_BEAM_QST, "handbook-qh-beam-qst")
                        HandbookAntenna.DL4KCJ_HELIX -> Text(stringResource(R.string.handbook_dl4kcj_helix_publication))
                        HandbookAntenna.FERRIS_WHEEL -> HandbookSourceLink(R.string.handbook_ferris_wheel_publication, FERRIS_WHEEL_73, "handbook-ferris-wheel-73")
                        HandbookAntenna.AMA2_DK5CZ -> HandbookSourceLink(R.string.handbook_ama2_dk5cz_publication, AMA2_DK5CZ_DK3BA, "handbook-ama2-dk5cz-dk3ba")
                        HandbookAntenna.EMGL_DL2FA -> {
                            Text(stringResource(R.string.handbook_emgl_dl2fa_publication))
                            HandbookSourceLink(R.string.handbook_emgl_dl2fa_radcom, EMGL_DL2FA_RADCOM, "handbook-emgl-dl2fa-radcom")
                        }
                        HandbookAntenna.DK1MM_SIX_METER_LOOP -> Text(stringResource(R.string.handbook_dk1mm_six_meter_loop_publication))
                        HandbookAntenna.G0JXU_MOBILE_LOOP -> HandbookSourceLink(R.string.handbook_g0jxu_mobile_loop_publication, G0JXU_MOBILE_LOOP_VHF_COMMUNICATIONS, "handbook-g0jxu-mobile-loop-vhf-communications")
                        HandbookAntenna.W5QJR_OCTAGONAL_LOOP -> HandbookSourceLink(R.string.handbook_w5qjr_octagonal_loop_publication, W5QJR_OCTAGONAL_LOOP_QST, "handbook-w5qjr-octagonal-loop-qst")
                        HandbookAntenna.G2BZQ_TOP_BAND_FERRITER -> HandbookSourceLink(R.string.handbook_g2bzq_top_band_ferriter_publication, G2BZQ_TOP_BAND_FERRITER_AMATEUR_RADIO, "handbook-g2bzq-top-band-ferriter-amateur-radio")
                        HandbookAntenna.DL7PE_SQUARE_LOOP -> HandbookSourceLink(R.string.handbook_dl7pe_square_loop_publication, DL7PE_SQUARE_LOOP_CQ_DL, "handbook-dl7pe-square-loop-cq-dl")
                        HandbookAntenna.DL6RAL_COPPER_LOOP -> HandbookSourceLink(R.string.handbook_dl6ral_copper_loop_publication, DL6RAL_COPPER_LOOP_CQ_DL, "handbook-dl6ral-copper-loop-cq-dl")
                        HandbookAntenna.DF8UL_MOVING_PLATE_LOOP -> HandbookSourceLink(R.string.handbook_df8ul_moving_plate_loop_publication, DF8UL_MOVING_PLATE_LOOP_CQ_DL, "handbook-df8ul-moving-plate-loop-cq-dl")
                        HandbookAntenna.DL6WD_DELTA -> {
                            Text(stringResource(R.string.handbook_dl6wd_delta_publication))
                            HandbookSourceLink(R.string.handbook_dl6wd_delta_article, DL6WD_DELTA_DARC, "handbook-dl6wd-delta-darc")
                        }
                        HandbookAntenna.K4EWG_V -> HandbookSourceLink(R.string.handbook_k4ewg_v_qst, K4EWG_V_QST, "handbook-k4ewg-v-qst")
                        HandbookAntenna.SLEEVE_DIPOLE -> HandbookSourceLink(R.string.handbook_sleeve_dipole_patent, SLEEVE_DIPOLE_PATENT, "handbook-sleeve-dipole-patent")
                        HandbookAntenna.COAX_VERTICAL -> Text(stringResource(R.string.handbook_coax_vertical_article))
                        HandbookAntenna.WB1FSB -> HandbookSourceLink(R.string.handbook_wb1fsb_article, WB1FSB_QST, "handbook-wb1fsb-qst")
                        HandbookAntenna.LA1EI -> HandbookSourceLink(R.string.handbook_la1ei_article, LA1EI_RADCOM, "handbook-la1ei-radcom")
                        HandbookAntenna.DL2EO -> Text(stringResource(R.string.handbook_dl2eo_article))
                        HandbookAntenna.OD5CG -> HandbookSourceLink(R.string.handbook_od5cg_article, OD5CG_QST, "handbook-od5cg-qst")
                        HandbookAntenna.VK2AZN -> {
                            Text(stringResource(R.string.handbook_vk2azn_publication))
                            HandbookSourceLink(R.string.handbook_vk2azn_article, VK2AZN_RADCOM, "handbook-vk2azn-radcom")
                        }
                        HandbookAntenna.VK2AZN_DUAL -> HandbookSourceLink(R.string.handbook_vk2azn_dual_article, VK2AZN_RADCOM, "handbook-vk2azn-dual-radcom")
                        HandbookAntenna.TRAP_VERTICAL -> HandbookSourceLink(R.string.handbook_trap_vertical_article, TRAP_VERTICAL_QST, "handbook-trap-vertical-qst")
                        HandbookAntenna.DK9FN -> Text(stringResource(R.string.handbook_dk9fn_publication))
                        HandbookAntenna.W1JF -> Text(stringResource(R.string.handbook_w1jf_publication))
                        HandbookAntenna.HALF_WAVE_DDRR -> HandbookSourceLink(R.string.handbook_half_wave_ddrr_article, HALF_WAVE_DDRR_HORN, "handbook-half-wave-ddrr-horn")
                        HandbookAntenna.VERTICAL_T2FD -> HandbookSourceLink(R.string.handbook_vertical_t2fd_article, T2FD_CEBIK, "handbook-vertical-t2fd-cebik")
                        HandbookAntenna.W5WEU -> HandbookSourceLink(R.string.handbook_w5weu_article, W5WEU_CQ, "handbook-w5weu-cq")
                        HandbookAntenna.TLDL -> HandbookSourceLink(R.string.handbook_tldl_article, TLDL_HAM_RADIO, "handbook-tldl-ham-radio")
                        HandbookAntenna.HALF_DELTA -> {
                            HandbookSourceLink(R.string.handbook_half_delta_article, HALF_DELTA_HAM_RADIO, "handbook-half-delta-ham-radio")
                            HandbookSourceLink(R.string.handbook_half_delta_qst, HALF_DELTA_QST, "handbook-half-delta-qst")
                        }
                        HandbookAntenna.MULTEE -> {
                            HandbookSourceLink(R.string.handbook_multee_article, MULTEE_RSGB, "handbook-multee-rsgb")
                            Text(stringResource(R.string.handbook_multee_book))
                        }
                        HandbookAntenna.HILLE_T -> {
                            Text(stringResource(R.string.handbook_hille_t_article))
                            HandbookSourceLink(R.string.handbook_hille_t_patent, HILLE_T_PATENT, "handbook-hille-t-patent")
                        }
                        HandbookAntenna.TELERANA -> {
                            HandbookSourceLink(R.string.handbook_telerana_qst, TELERANA_QST, "handbook-telerana-qst")
                            HandbookSourceLink(R.string.handbook_telerana_arrl, TELERANA_ARRL, "handbook-telerana-arrl")
                        }
                        HandbookAntenna.LOG_YAG -> {
                            Text(stringResource(R.string.handbook_log_yag_qst))
                            HandbookSourceLink(R.string.handbook_log_yag_arrl, LOG_YAG_ARRL, "handbook-log-yag-arrl")
                        }
                        HandbookAntenna.W2EGH_DELTA -> Text(stringResource(R.string.handbook_w2egh_delta_qst))
                        HandbookAntenna.LOW_BASE_QUAD -> HandbookSourceLink(R.string.handbook_low_base_quad_patent, LOW_BASE_QUAD_PATENT, "handbook-low-base-quad-patent")
                        HandbookAntenna.WA0UDJ_TRIBAND_DELTA -> {
                            HandbookSourceLink(R.string.handbook_wa0udj_triband_delta_grossmann_qst, WA0UDJ_TRIBAND_DELTA_GROSSMANN_QST, "handbook-wa0udj-triband-delta-grossmann-qst")
                            HandbookSourceLink(R.string.handbook_wa0udj_triband_delta_mccoy_qst, WA0UDJ_TRIBAND_DELTA_MCCOY_QST, "handbook-wa0udj-triband-delta-mccoy-qst")
                        }
                        HandbookAntenna.HB9ADQ_MULTIBAND_DELTA -> {
                            HandbookSourceLink(R.string.handbook_hb9adq_multiband_delta_richartz_index, ANTENNA_ARTICLE_INDEX, "handbook-hb9adq-multiband-delta-richartz-index")
                            HandbookSourceLink(R.string.handbook_hb9adq_multiband_delta_ham_radio, HB9ADQ_MULTIBAND_DELTA_HAM_RADIO, "handbook-hb9adq-multiband-delta-ham-radio")
                        }
                        HandbookAntenna.KH6OR_DUAL_BAND_YAGI -> HandbookSourceLink(
                            R.string.handbook_kh6or_dual_band_yagi_orr_handbook, KH6OR_DUAL_BAND_YAGI_ORR_HANDBOOK, "handbook-kh6or-dual-band-yagi-orr-handbook"
                        )
                        HandbookAntenna.W8FYR_DUAL_BAND_YAGI -> HandbookSourceLink(
                            R.string.handbook_w8fyr_dual_band_yagi_cebik, W8FYR_DUAL_BAND_YAGI_CEBIK, "handbook-w8fyr-dual-band-yagi-cebik"
                        )
                        HandbookAntenna.VK2ABQ -> {
                            HandbookSourceLink(R.string.handbook_vk2abq_cebik, VK2ABQ_CEBIK, "handbook-vk2abq-cebik")
                            HandbookSourceLink(R.string.handbook_vk2abq_pritchard, VK2ABQ_PRITCHARD, "handbook-vk2abq-pritchard")
                        }
                        HandbookAntenna.W4NNQ -> {
                            HandbookSourceLink(R.string.handbook_w4nnq_kridler, W4NNQ_KRIDLER, "handbook-w4nnq-kridler")
                        }
                        HandbookAntenna.CQPA -> {
                            HandbookSourceLink(R.string.handbook_cqpa_orr, CQPA_ORR, "handbook-cqpa-orr")
                        }
                        HandbookAntenna.KC6T_QUAD -> HandbookSourceLink(
                            R.string.handbook_kc6t_quad_stein, KC6T_QUAD_STEIN, "handbook-kc6t-quad-stein"
                        )
                        HandbookAntenna.W4KFC_DUAL_BAND_YAGI -> HandbookSourceLink(
                            R.string.handbook_w4kfc_dual_band_yagi_orr_handbook, KH6OR_DUAL_BAND_YAGI_ORR_HANDBOOK, "handbook-w4kfc-dual-band-yagi-orr-handbook"
                        )
                        HandbookAntenna.TERMINATED_V -> {
                            HandbookSourceLink(R.string.handbook_terminated_v_bruce, TERMINATED_V_BRUCE, "handbook-terminated-v-bruce")
                            HandbookSourceLink(R.string.handbook_terminated_v_carter, TERMINATED_V_CARTER, "handbook-terminated-v-carter")
                        }
                        HandbookAntenna.BRUCE_ARRAY -> {
                            HandbookSourceLink(R.string.handbook_bruce_array_patent, BRUCE_ARRAY_PATENT, "handbook-bruce-array-patent")
                            HandbookSourceLink(R.string.handbook_bruce_array_arrl, BRUCE_ARRAY_ARRL, "handbook-bruce-array-arrl")
                        }
                        HandbookAntenna.STERBA_CURTAIN -> {
                            HandbookSourceLink(R.string.handbook_sterba_curtain_patent, STERBA_CURTAIN_PATENT, "handbook-sterba-curtain-patent")
                            HandbookSourceLink(R.string.handbook_sterba_curtain_cebik, STERBA_CURTAIN_CEBIK, "handbook-sterba-curtain-cebik")
                        }
                        HandbookAntenna.W8JK -> {
                            HandbookSourceLink(R.string.handbook_w8jk_qst, W8JK_QST, "handbook-w8jk-qst")
                        }
                        HandbookAntenna.ZL_SPECIAL -> {
                            HandbookSourceLink(R.string.handbook_zl_special_cebik, ZL_SPECIAL_CEBIK, "handbook-zl-special-cebik")
                            HandbookSourceLink(R.string.handbook_zl_special_prichard, ZL_SPECIAL_PRICHARD, "handbook-zl-special-prichard")
                        }
                        HandbookAntenna.REVERSIBLE_BEAM -> {
                            HandbookSourceLink(R.string.handbook_reversible_beam_arrl, REVERSIBLE_BEAM_ARRL, "handbook-reversible-beam-arrl")
                        }
                        HandbookAntenna.G6LX_RECTANGULAR_LOOP -> {
                            HandbookSourceLink(R.string.handbook_g6lx_rectangular_loop_cebik, G6LX_RECTANGULAR_LOOP_CEBIK, "handbook-g6lx-rectangular-loop-cebik")
                        }
                        HandbookAntenna.G4ZU_BIRDCAGE -> {
                            HandbookSourceLink(R.string.handbook_g4zu_birdcage_cebik, G4ZU_BIRDCAGE_CEBIK, "handbook-g4zu-birdcage-cebik")
                            HandbookSourceLink(R.string.handbook_g4zu_birdcage_cq, G4ZU_BIRDCAGE_CQ, "handbook-g4zu-birdcage-cq")
                        }
                        HandbookAntenna.DL2FA_DRIVEN_QUAD -> {
                            HandbookSourceLink(R.string.handbook_dl2fa_driven_quad_wuertz, ANTENNA_ARTICLE_INDEX, "handbook-dl2fa-driven-quad-wuertz")
                        }
                        HandbookAntenna.SWISS_QUAD -> {
                            HandbookSourceLink(R.string.handbook_swiss_quad_patent, SWISS_QUAD_PATENT, "handbook-swiss-quad-patent")
                            HandbookSourceLink(R.string.handbook_swiss_quad_baumgartner, SWISS_QUAD_BAUMGARTNER, "handbook-swiss-quad-baumgartner")
                        }
                        HandbookAntenna.DJ4VM_MULTIBAND_QUAD -> {
                            HandbookSourceLink(R.string.handbook_dj4vm_multiband_quad_boldt_ham_radio, DJ4VM_MULTIBAND_QUAD_BOLDT_HAM_RADIO, "handbook-dj4vm-multiband-quad-boldt-ham-radio")
                            HandbookSourceLink(R.string.handbook_dj4vm_multiband_quad_boldt_amateur_radio, DJ4VM_MULTIBAND_QUAD_BOLDT_AMATEUR_RADIO, "handbook-dj4vm-multiband-quad-boldt-amateur-radio")
                        }
                        HandbookAntenna.VK2AOU_TRIBAND_QUAD -> {
                            HandbookSourceLink(R.string.handbook_vk2aou_triband_quad_ruckert_amateur_radio, VK2AOU_TRIBAND_QUAD_RUCKERT_AMATEUR_RADIO, "handbook-vk2aou-triband-quad-ruckert-amateur-radio")
                            HandbookSourceLink(R.string.handbook_vk2aou_triband_quad_ruckert_qst, VK2AOU_TRIBAND_QUAD_RUCKERT_QST, "handbook-vk2aou-triband-quad-ruckert-qst")
                        }
                        HandbookAntenna.INVERTED_L_WIRE -> {
                            HandbookSourceLink(
                                R.string.handbook_inverted_l_wire_qst, INVERTED_L_WIRE_QST,
                                "handbook-inverted-l-wire-qst"
                            )
                            HandbookSourceLink(
                                R.string.handbook_inverted_l_wire_arrl, INVERTED_L_WIRE_ARRL,
                                "handbook-inverted-l-wire-arrl"
                            )
                        }
                        HandbookAntenna.EXTENDED_DOUBLE_ZEPP -> HandbookSourceLink(
                            R.string.handbook_extended_double_zepp_qst, EXTENDED_DOUBLE_ZEPP_QST,
                            "handbook-extended-double-zepp-qst"
                        )
                        HandbookAntenna.FUCHS -> {
                            HandbookSourceLink(R.string.handbook_fuchs_qst, FUCHS_QST, "handbook-fuchs-qst")
                            HandbookSourceLink(R.string.handbook_fuchs_darc, FUCHS_DARC, "handbook-fuchs-darc")
                        }
                        HandbookAntenna.END_FED_ZEPP -> HandbookSourceLink(
                            R.string.handbook_end_fed_zepp_arrl, END_FED_ZEPP_ARRL,
                            "handbook-end-fed-zepp-arrl"
                        )
                        HandbookAntenna.WINDOM -> HandbookSourceLink(
                            R.string.handbook_windom_qst, WINDOM_QST, "handbook-windom-qst"
                        )
                        HandbookAntenna.ACTIVE_LOOP -> {
                            HandbookSourceLink(
                                R.string.handbook_active_loop_lz1aq_design,
                                ACTIVE_LOOP_LZ1AQ_DESIGN, "handbook-active-loop-design"
                            )
                            HandbookSourceLink(
                                R.string.handbook_active_loop_lz1aq_model,
                                ACTIVE_LOOP_LZ1AQ_MODEL, "handbook-active-loop-model"
                            )
                        }
                        HandbookAntenna.ACTIVE_MONOPOLE -> {
                            HandbookSourceLink(
                                R.string.handbook_active_monopole_pa3fwm_principle,
                                ACTIVE_MONOPOLE_PA3FWM_PRINCIPLE, "handbook-active-monopole-principle"
                            )
                            HandbookSourceLink(
                                R.string.handbook_active_monopole_pa3fwm_circuit,
                                ACTIVE_MONOPOLE_PA3FWM_CIRCUIT, "handbook-active-monopole-circuit"
                            )
                        }
                        HandbookAntenna.FERRITE_ROD -> HandbookSourceLink(
                            R.string.handbook_ferrite_rod_an383, FERRITE_ROD_AN383, "handbook-ferrite-rod-an383"
                        )
                        HandbookAntenna.MOBILE_HF_WHIP -> HandbookSourceLink(
                            R.string.handbook_mobile_hf_whip_arrl, MOBILE_HF_WHIP_ARRL, "handbook-mobile-hf-whip-arrl"
                        )
                        HandbookAntenna.WINDOW_QUAD -> {
                            HandbookSourceLink(R.string.handbook_window_quad_dc4fs, WINDOW_QUAD_DC4FS, "handbook-window-quad-dc4fs")
                            HandbookSourceLink(R.string.handbook_window_quad_wimo, WINDOW_QUAD_WIMO, "handbook-window-quad-wimo")
                        }
                        HandbookAntenna.X_QUAD -> HandbookSourceLink(
                            R.string.handbook_x_quad_manual, X_QUAD_MANUAL, "handbook-x-quad-manual",
                        )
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
                            if (onOpenHb9cvPublished != null) {
                                TextButton(onClick = onOpenHb9cvPublished) {
                                    Text(stringResource(R.string.model_hb9cv_open_published))
                                }
                            }
                            HandbookSourceLink(R.string.model_hb9cv_source, Hb9cvSource.ROTH_2M.url, "handbook-hb9cv-rothammel")
                            HandbookSourceLink(R.string.handbook_hb9cv_baumgartner, Hb9cvSource.BAUM.url, "handbook-hb9cv-baumgartner")
                            HandbookSourceLink(R.string.handbook_hb9cv_aerial, Hb9cvSource.AERIAL.url, "handbook-hb9cv-aerial")
                            HandbookSourceLink(R.string.handbook_hb9cv_cebik, Hb9cvSource.CEBIK.url, "handbook-hb9cv-cebik")
                        }
                        HandbookAntenna.YAGI -> {
                            HandbookSourceLink(R.string.handbook_yagi_original, YAGI_UDA_PAPER, "handbook-yagi-original")
                            HandbookSourceLink(R.string.handbook_yagi_r3udk, LIZAALERT_YAGI_URL, "handbook-yagi-r3udk")
                            HandbookSourceLink(R.string.handbook_yagi_2m_cebik, YAGI_2M_CEBIK, "handbook-yagi-2m-cebik")
                        }
                        HandbookAntenna.INVERTED_V -> {
                            HandbookSourceLink(R.string.handbook_inverted_cebik_slope, INVERTED_CEBIK_SLOPE, "handbook-inverted-slope")
                            HandbookSourceLink(R.string.handbook_inverted_cebik_patterns, INVERTED_CEBIK_PATTERNS, "handbook-inverted-patterns")
                        }
                        HandbookAntenna.HEXBEAM -> {
                            HandbookSourceLink(R.string.handbook_hexbeam_specs, HEXBEAM_SPECS_URL, "handbook-hexbeam-specs")
                            HandbookSourceLink(R.string.handbook_hexbeam_frame, "$HEXBEAM_MANUAL_URL#page=12", "handbook-hexbeam-frame")
                            HandbookSourceLink(R.string.handbook_hexbeam_wires, "$HEXBEAM_MANUAL_URL#page=17", "handbook-hexbeam-wires")
                            HandbookSourceLink(R.string.handbook_hexbeam_assembly, HEXBEAM_ASSEMBLY_URL, "handbook-hexbeam-assembly")
                            HandbookSourceLink(R.string.handbook_hexbeam_bands, HEXBEAM_FREQUENCIES_URL, "handbook-hexbeam-bands")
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
                            Text(stringResource(R.string.handbook_open_rhombic_pages))
                            HandbookSourceLink(R.string.handbook_open_rhombic_arrl, OPEN_RHOMBIC_ARRL, "handbook-open-rhombic-arrl")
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
private fun SharedHandbookSections(
    @ArrayRes sectionArray: Int,
    anchoredHeading: Int? = null,
    anchorModifier: Modifier = Modifier,
) {
    val resources = LocalResources.current
    val sections = remember(resources, sectionArray) {
        resources.obtainTypedArray(sectionArray).use { sections ->
            List(sections.length()) { index ->
                resources.obtainTypedArray(sections.getResourceId(index, 0)).use { items ->
                    List(items.length()) { items.getResourceId(it, 0) }
                }
            }
        }
    }
    for (section in sections) {
        val heading = section.first()
        HandbookSection(heading, if (heading == anchoredHeading) anchorModifier else Modifier) {
            SharedHandbookBlocks(section.drop(1))
        }
    }
}

// obtainTypedArray reads plain XML arrays here, whose indices are defined by the handbook schema.
@SuppressLint("ResourceType")
@Composable
private fun SharedHandbookBlocks(blocks: List<Int>) {
    val resources = LocalResources.current
    for (resource in blocks) {
        when (resources.getResourceTypeName(resource)) {
            "drawable" -> HandbookVectorDiagram(resource)
            "string" -> Text(stringResource(resource))
            "array" -> resources.obtainTypedArray(resource).use { items ->
                when (items.getResourceId(0, 0)) {
                    R.id.handbook_block_original_colors -> HandbookVectorDiagram(
                        items.getResourceId(1, 0), tint = false,
                        aspectRatio = if (items.length() == 4) {
                            items.getInt(2, 320).toFloat() / items.getInt(3, 110)
                        } else {
                            320f / 110f
                        },
                    )
                    R.id.handbook_block_section_artwork -> HandbookSectionArtwork(
                        items.getResourceId(1, 0), items.getResourceId(2, 0), items.getResourceId(3, 0),
                    )
                    R.id.handbook_block_subheading -> Text(
                        stringResource(items.getResourceId(1, 0)), style = MaterialTheme.typography.titleSmall,
                    )
                    R.id.handbook_block_subsection -> {
                        val heading = items.getResourceId(1, 0)
                        val children = (2 until items.length()).map { items.getResourceId(it, 0) }
                        HandbookSection(heading) { SharedHandbookBlocks(children) }
                    }
                    R.id.handbook_block_caption -> Text(
                        stringResource(items.getResourceId(1, 0)), color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    R.id.handbook_block_measurement_table -> {
                        val labelWeight = items.getInt(1, 10) / 10f
                        for (index in 2 until items.length()) {
                            val cells = stringArrayResource(items.getResourceId(index, 0))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(cells[0], modifier = Modifier.weight(labelWeight))
                                for (value in cells.drop(1)) {
                                    Text(value, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    else -> repeat(items.length()) { index ->
                        Text("${index + 1}. " + stringResource(items.getResourceId(index, 0)))
                    }
                }
            }
            "id" -> when (resource) {
                R.id.handbook_diagram_dipole_geometry -> AntennaDiagram(dipole = true)
                R.id.handbook_yagi_diagram_geometry -> YagiHandbookGeometry()
                R.id.handbook_block_vee_star_selector -> HandbookVeeStarSelector()
                R.id.handbook_halo_diagram_geometry -> HaloHandbookGeometry()
                R.id.handbook_halo_diagram_gamma -> HaloDiagram(HaloDiagramType.GAMMA)
                R.id.handbook_halo_diagram_pattern -> HaloHandbookPattern()
                R.id.handbook_moxon_diagram_geometry -> MoxonHandbookDiagram()
                R.id.handbook_folded_diagram_geometry -> FoldedHandbookGeometry()
                R.id.handbook_discone_diagram_geometry -> DisconeHandbookGeometry()
                R.id.handbook_discone_diagram_pattern -> DisconeHandbookPattern()
                R.id.handbook_cantenna_diagram_geometry -> CantennaHandbookGeometry()
                R.id.handbook_cantenna_diagram_pattern -> CantennaHandbookPattern()
                R.id.handbook_g5rv_diagram_wire -> G5rvHandbookDiagram(G5rvDiagram.WIRE)
                R.id.handbook_g5rv_diagram_matching_line -> G5rvHandbookDiagram(G5rvDiagram.MATCHING_LINE)
                R.id.handbook_g5rv_diagram_current -> G5rvHandbookDiagram(G5rvDiagram.CURRENT)
                R.id.handbook_zs6bkw_diagram_wire -> G5rvHandbookDiagram(G5rvDiagram.WIRE, zs6bkw = true)
                R.id.handbook_zs6bkw_diagram_matching_line -> G5rvHandbookDiagram(G5rvDiagram.MATCHING_LINE, zs6bkw = true)
                R.id.handbook_jpole_diagram_geometry -> JPoleHandbookGeometry()
                R.id.handbook_slim_jim_diagram_geometry -> SlimJimHandbookGeometry()
                R.id.handbook_quad_diagram_geometry -> QuadHandbookGeometry()
                R.id.handbook_hb9cv_diagram_geometry -> Hb9cvHandbookGeometry()
                R.id.handbook_delta_diagram_bottom -> DeltaFeedDiagram(sideFeed = false)
                R.id.handbook_delta_diagram_side -> DeltaFeedDiagram(sideFeed = true)
                R.id.handbook_diagram_loop_pattern -> HandbookBidirectionalPattern(showLoopPlane = true)
                R.id.handbook_diagram_vertical_pattern -> VerticalAzimuthPattern()
                R.id.handbook_diagram_forward_pattern -> ForwardAzimuthPattern()
                R.id.handbook_inverted_diagram_geometry -> InvertedVHandbookGeometry()
                R.id.handbook_inverted_diagram_pattern -> InvertedVHandbookPattern()
                R.id.handbook_trap_diagram_geometry -> TrapHandbookGeometry()
                R.id.handbook_trap_diagram_circuit -> TrapCircuitDiagram(coaxial = false)
                R.id.handbook_diagram_bidirectional_pattern -> HandbookBidirectionalPattern()
                else -> error("Unsupported handbook diagram")
            }
            else -> error("Unsupported handbook resource type")
        }
    }
}

@Composable
private fun JPoleHandbookGeometry() {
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
}

@Composable
private fun SlimJimHandbookGeometry() {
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
}

@Composable
private fun QuadHandbookGeometry() {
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
private fun Hb9cvHandbookGeometry() {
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
}

@Composable
private fun YagiHandbookGeometry() {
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
}

@Composable
private fun InvertedVHandbookGeometry() {
    val conductor = MaterialTheme.colorScheme.primary
    val guide = MaterialTheme.colorScheme.outline
    val feed = MaterialTheme.colorScheme.tertiary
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
}

@Composable
private fun InvertedVHandbookPattern() {
    val conductor = MaterialTheme.colorScheme.primary
    val guide = MaterialTheme.colorScheme.outline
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
private fun HaloHandbookPattern() {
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
private fun HandbookVeeStarSelector() {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val pairs = (0 until 5).map { index -> listOf(index + 1, (index + 1) % 5 + 1) }
    val connected = pairs[selected]
    val open = (1..5).filterNot(connected::contains)
    val state = stringResource(
        R.string.handbook_horizontal_vee_star_state,
        connected.first(),
        connected.last(),
        open.joinToString(", "),
    )
    HorizontalVeeStarDiagram(connected, state)
    Text(stringResource(R.string.handbook_horizontal_vee_star_geometry))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        pairs.forEachIndexed { index, pair ->
            FilterChip(
                selected = selected == index,
                onClick = { selected = index },
                label = { Text(pair.joinToString("–")) },
            )
        }
    }
    Text(state)
}

@Composable
private fun HorizontalVeeStarDiagram(connected: List<Int>, description: String) {
    val colors = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    Canvas(
        Modifier.fillMaxWidth().aspectRatio(224f / 264f)
            .semantics { contentDescription = description },
    ) {
        val scale = size.width / 224f
        val center = Offset(112f * scale, 109f * scale)
        val interval = 2 * PI / 5
        val bearing = interval * (connected.first() - 0.5)
        fun direction(angle: Double) = Offset(sin(angle).toFloat(), -cos(angle).toFloat())
        fun drawNumber(number: Int, anchor: Offset, color: androidx.compose.ui.graphics.Color) {
            val label = measurer.measure(number.toString(), TextStyle(color = color, fontSize = 12.sp))
            drawText(label, topLeft = anchor - Offset(label.size.width / 2f, label.size.height / 2f))
        }
        val axis = direction(bearing)
        drawLine(colors.tertiary, center + axis * (86f * scale), center - axis * (86f * scale), 1.6f * scale)
        for (end in listOf(axis, axis * -1f)) {
            val tip = center + end * (88f * scale)
            val normal = Offset(-end.y, end.x)
            val edge = tip - end * (7f * scale)
            drawLine(colors.tertiary, tip, edge + normal * (4f * scale), 1.6f * scale)
            drawLine(colors.tertiary, tip, edge - normal * (4f * scale), 1.6f * scale)
        }
        for (number in 1..5) {
            val active = number in connected
            val color = if (active) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.63f)
            val ray = direction(interval * (number - 1))
            val inner = center + ray * (9f * scale)
            val outer = center + ray * (72f * scale)
            drawLine(color, inner, outer, (if (active) 2.4f else 1.5f) * scale)
            drawCircle(color, 2.6f * scale, inner, style = Stroke(1.3f * scale))
            drawCircle(color, 3f * scale, outer, style = Stroke(1.3f * scale))
            drawNumber(number, center + ray * (96f * scale), color)
            val socket = Offset((34f + 39f * (number - 1)) * scale, 233f * scale)
            drawNumber(number, socket - Offset(0f, 15f * scale), color)
            drawCircle(color, 4f * scale, socket, style = Stroke(1.5f * scale))
            if (active) drawLine(color, socket + Offset(0f, 5f * scale), socket + Offset(0f, 23f * scale), 2f * scale)
        }
    }
}




@Composable
private fun HandbookSectionArtwork(artwork: Int, description: Int, title: Int) {
    var showArtwork by rememberSaveable { mutableStateOf(false) }
    val artworkDescription = stringResource(description)
    Image(
        painter = painterResource(artwork),
        contentDescription = artworkDescription,
        contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxWidth().aspectRatio(1.5f)
            .clip(MaterialTheme.shapes.large)
            .clickable(
                onClickLabel = stringResource(R.string.handbook_open_artwork),
                role = Role.Button,
                onClick = { showArtwork = true },
            ),
    )
    if (showArtwork) {
        FullscreenImage(
            ImageBitmap.imageResource(artwork),
            artworkDescription,
            { showArtwork = false },
            stringResource(title),
        )
    }
}

@Composable
private fun HandbookVectorDiagram(
    drawable: Int,
    tint: Boolean = true,
    aspectRatio: Float = 320f / 110f,
) {
    Image(
        painterResource(drawable),
        contentDescription = null,
        modifier = Modifier.fillMaxWidth().aspectRatio(aspectRatio),
        colorFilter = if (tint) ColorFilter.tint(MaterialTheme.colorScheme.primary) else null,
    )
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
private fun HandbookSection(title: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
