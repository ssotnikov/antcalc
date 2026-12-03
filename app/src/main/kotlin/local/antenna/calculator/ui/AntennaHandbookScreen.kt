package local.antenna.calculator.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import local.antenna.calculator.R

private val families = listOf(
    R.string.handbook_all_families, R.string.handbook_wire, R.string.handbook_vertical,
    R.string.handbook_loop, R.string.handbook_directional, R.string.handbook_broadband, R.string.handbook_special,
)
private val bands = listOf(
    R.string.handbook_all_bands, R.string.handbook_hf, R.string.handbook_vhf, R.string.handbook_uhf,
    R.string.handbook_lf_mf,
)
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

internal val handbookSourceAddresses = setOf(
    OK1DE_ORIGINAL,
    DIPOLE_WIKIPEDIA, GROUND_PLANE_WIKIPEDIA, NIJ_ANTENNA_GUIDE,
    J_POLE_WIKIPEDIA, J_POLE_HUGGINS, SLIM_JIM_WIKIPEDIA, SLIM_JIM_JUDD_VHF, SLIM_JIM_JUDD_HF,
    FULL_WAVE_LOOP_WIKIPEDIA, QUAD_CEBIK_LAYOUT, QUAD_CEBIK_MATCHING, DELTA_CEBIK_CUTTING, DELTA_CEBIK_FEED,
    HB9CV_WIKIPEDIA, YAGI_WIKIPEDIA, YAGI_UDA_PAPER,
    INVERTED_WIKIPEDIA, W2EGH_DELTA_WIKIPEDIA, INVERTED_CEBIK_SLOPE, INVERTED_CEBIK_PATTERNS,
    MOXON_WIKIPEDIA, MOXON_CEBIK_REVIEW,
    HALO_WIKIPEDIA, HALO_PATENT, HALO_CUSHCRAFT, TRAP_WIKIPEDIA, TRAP_ORIGINAL,
    CANTENNA_WIKIPEDIA, CantennaSource.MIT.url, CantennaSource.CHANGPUAK.url,
    DISCONE_WIKIPEDIA, DISCONE_PATENT, DISCONE_RESEARCH,
    FOLDED_WIKIPEDIA, FOLDED_CEBIK, FOLDED_NIST,
    G5RV_WIKIPEDIA, G5RV_VARNEY, G5RV_CEBIK,
    ZS6BKW_WIKIPEDIA, ZS6BKW_AUSTIN, ZS6BKW_CEBIK,
    LPDA_WIKIPEDIA, LPDA_CARREL, LPDA_ISBELL, LOG_YAG_ARRL, K4EWG_V_QST, TELERANA_QST, TELERANA_ARRL, SLEEVE_DIPOLE_WIKIPEDIA, SLEEVE_DIPOLE_PATENT, HILLE_T_WIKIPEDIA, HILLE_T_PATENT, COAX_VERTICAL_WIKIPEDIA, MULTEE_WIKIPEDIA, MULTEE_RSGB, SWITCHED_GROUND_PLANE_WIKIPEDIA, TRIBAND_GROUND_PLANE_WIKIPEDIA, WB1FSB_WIKIPEDIA, WB1FSB_QST, LA1EI_WIKIPEDIA, LA1EI_RADCOM, DL2EO_WIKIPEDIA, OD5CG_WIKIPEDIA, OD5CG_QST, VK2AZN_WIKIPEDIA, VK2AZN_RADCOM, TRAP_VERTICAL_QST,
    BICONICAL_WIKIPEDIA, BICONICAL_ETS, BICONICAL_NIST, W5WEU_CQ, TLDL_HAM_RADIO, HALF_DELTA_HAM_RADIO, HALF_DELTA_QST, PA0LU_WIKIPEDIA, QH_BEAM_QST, DL6WD_DELTA_DARC, DL4KCJ_HELIX_WIKIPEDIA, FERRIS_WHEEL_73, AMA2_DK5CZ_DK3BA, AMA2_DK5CZ_WIKIPEDIA, EMGL_DL2FA_RADCOM, EMGL_DL2FA_WIKIPEDIA, G0JXU_MOBILE_LOOP_VHF_COMMUNICATIONS, W5QJR_OCTAGONAL_LOOP_QST, G2BZQ_TOP_BAND_FERRITER_AMATEUR_RADIO, DL7PE_SQUARE_LOOP_CQ_DL, DL6RAL_COPPER_LOOP_CQ_DL, DF8UL_MOVING_PLATE_LOOP_CQ_DL,
    T2FD_WIKIPEDIA, T2FD_COUNTRYMAN, T2FD_CEBIK,
    RHOMBIC_WIKIPEDIA, RHOMBIC_BELL, RHOMBIC_CEBIK,
    BEVERAGE_WIKIPEDIA, BEVERAGE_PAPER, BEVERAGE_W8JI,
    SMALL_LOOP_WIKIPEDIA, SMALL_LOOP_AA5TB, SMALL_LOOP_VK5BR,
    TURNSTILE_WIKIPEDIA, TURNSTILE_BROWN, TURNSTILE_MATHWORKS,
    AXIAL_HELIX_WIKIPEDIA, AXIAL_HELIX_KRAUS, AXIAL_HELIX_CEBIK,
    QUAGI_OVERBECK_QST, QUAGI_OVERBECK_RETROSPECTIVE,
    DOUBLE_QUAD_WIKIPEDIA, DOUBLE_QUAD_CEBIK, LOW_BASE_QUAD_PATENT,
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
    WINDOM_WIKIPEDIA, WINDOM_QST,
    END_FED_ZEPP_WIKIPEDIA, END_FED_ZEPP_ARRL,
    FUCHS_WIKIPEDIA, FUCHS_QST, FUCHS_DARC,
    EXTENDED_DOUBLE_ZEPP_WIKIPEDIA, EXTENDED_DOUBLE_ZEPP_QST,
    INVERTED_L_WIRE_WIKIPEDIA, INVERTED_L_WIRE_QST, INVERTED_L_WIRE_ARRL,
    TERMINATED_V_WIKIPEDIA, TERMINATED_V_BRUCE, TERMINATED_V_CARTER,
    FOUR_BAY_VHF_ARRAY_WIKIPEDIA,
    BRUCE_ARRAY_WIKIPEDIA, BRUCE_ARRAY_PATENT, BRUCE_ARRAY_ARRL,
    STERBA_CURTAIN_WIKIPEDIA, STERBA_CURTAIN_PATENT, STERBA_CURTAIN_CEBIK,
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
    DL6MH_REFLECTOR_ARRAY("dl6mh-reflector-array", R.string.handbook_dl6mh_reflector_array_title, R.string.handbook_directional,
        R.string.handbook_dl6mh_reflector_array_search, R.string.handbook_dl6mh_reflector_array_summary,
        R.drawable.handbook_thumbnail_dl6mh_reflector_array, R.drawable.handbook_dl6mh_reflector_array_illustration,
        R.string.handbook_dl6mh_reflector_array_illustration_description, R.string.handbook_dl6mh_reflector_array_intro,
        R.string.handbook_dl6mh_reflector_array_scenarios, R.string.handbook_dl6mh_reflector_array_frequencies,
        R.string.handbook_dl6mh_reflector_array_advantages, R.string.handbook_dl6mh_reflector_array_drawbacks,
        R.string.handbook_dl6mh_reflector_array_pages, R.string.handbook_dl6mh_reflector_array_wikipedia, STACKED_REFLECTOR_WIKIPEDIA,
        artworkCaption = R.string.handbook_dl6mh_reflector_array_artwork_caption),
}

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

    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberPageScrollState())
            .padding(20.dp).testTag("antenna-handbook"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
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
        val searchQuery = query.trim()
        val selectedBand = bands[band]
        val matches = HandbookAntenna.entries.filter { antenna ->
            val title = stringResource(antenna.title)
            val aliases = stringResource(antenna.search)
            val matchesFamily = family == 0 || families[family] == antenna.family || families[family] == antenna.secondaryFamily
            val matchesUse = when (uses[use]) {
                R.string.handbook_mobile -> antenna == HandbookAntenna.HALO ||
                    antenna == HandbookAntenna.BIG_WHEEL || antenna == HandbookAntenna.MOBILE_HF_WHIP
                R.string.handbook_transmit -> antenna != HandbookAntenna.BEVERAGE &&
                    antenna != HandbookAntenna.FERRITE_ROD && antenna != HandbookAntenna.G2BZQ_TOP_BAND_FERRITER &&
                    antenna != HandbookAntenna.ACTIVE_MONOPOLE && antenna != HandbookAntenna.ACTIVE_LOOP
                else -> true
            }
            val matchesBand = if (selectedBand == R.string.handbook_lf_mf) {
                antenna == HandbookAntenna.FERRITE_ROD || antenna == HandbookAntenna.ACTIVE_MONOPOLE ||
                    antenna == HandbookAntenna.ACTIVE_LOOP || antenna == HandbookAntenna.G2BZQ_TOP_BAND_FERRITER
            } else when (antenna) {
                HandbookAntenna.FERRITE_ROD, HandbookAntenna.G2BZQ_TOP_BAND_FERRITER -> band == 0
                HandbookAntenna.DL7QZ, HandbookAntenna.ROD_FAN, HandbookAntenna.DIRECTIONAL_VHF_RING,
                HandbookAntenna.DK1MM_SIX_METER_LOOP, HandbookAntenna.G0JXU_MOBILE_LOOP, HandbookAntenna.YAGI_145_FOLDED, HandbookAntenna.YAGI_145_NARROW, HandbookAntenna.YAGI_145_SIX, HandbookAntenna.YAGI_145_NINE, HandbookAntenna.YAGI_DL2RSX, HandbookAntenna.YAGI_DL6WU_2M, HandbookAntenna.YAGI_2M_PORTABLE_SEVEN, HandbookAntenna.YAGI_OK1DE ->
                    band == 0 || selectedBand == R.string.handbook_vhf
                HandbookAntenna.J_POLE -> selectedBand != R.string.handbook_hf
                HandbookAntenna.DELTA, HandbookAntenna.DOUBLE_QUAD -> selectedBand != R.string.handbook_uhf
                HandbookAntenna.DIRECTIONAL_DELTA -> band == 0 || selectedBand == R.string.handbook_hf
                HandbookAntenna.INVERTED_V, HandbookAntenna.HALO, HandbookAntenna.TRAP ->
                    band == 0 || selectedBand == R.string.handbook_hf
                HandbookAntenna.CORNER_REFLECTOR, HandbookAntenna.LONG_BACKFIRE ->
                    band == 0 || selectedBand != R.string.handbook_hf
                HandbookAntenna.CANTENNA, HandbookAntenna.FLAT_REFLECTOR, HandbookAntenna.STACKED_REFLECTOR,
                HandbookAntenna.TWELVE_ELEMENT_UHF_ARRAY, HandbookAntenna.SHORT_BACKFIRE, HandbookAntenna.PLANAR_SLOT, HandbookAntenna.FOLDED_SLOT, HandbookAntenna.YAGI_70CM_FOUR, HandbookAntenna.YAGI_70CM_SIX, HandbookAntenna.YAGI_DL6WU_70CM, HandbookAntenna.YAGI_70CM_WIDE, HandbookAntenna.FOUR_BAY_VHF_ARRAY, HandbookAntenna.FOUR_BAY_REFLECTOR_ARRAY, HandbookAntenna.THREE_BAY_VHF_ARRAY, HandbookAntenna.FIVE_BAY_VHF_ARRAY, HandbookAntenna.SECTIONED_VHF_ARRAY, HandbookAntenna.TWELVE_ELEMENT_VHF_ARRAY, HandbookAntenna.DL6MH_REFLECTOR_ARRAY, HandbookAntenna.SIXTEEN_ELEMENT_VHF_ARRAY ->
                    band == 0 || selectedBand == R.string.handbook_uhf
                HandbookAntenna.DDRR, HandbookAntenna.W5WEU -> selectedBand != R.string.handbook_uhf
                HandbookAntenna.TLDL, HandbookAntenna.HALF_DELTA, HandbookAntenna.PA0LU, HandbookAntenna.QH_BEAM,
                HandbookAntenna.DL6WD_DELTA, HandbookAntenna.DL4KCJ_HELIX, HandbookAntenna.FERRIS_WHEEL, HandbookAntenna.AMA2_DK5CZ, HandbookAntenna.EMGL_DL2FA, HandbookAntenna.W5QJR_OCTAGONAL_LOOP, HandbookAntenna.DL7PE_SQUARE_LOOP, HandbookAntenna.DL6RAL_COPPER_LOOP, HandbookAntenna.DF8UL_MOVING_PLATE_LOOP -> band == 0 || selectedBand == R.string.handbook_hf
                HandbookAntenna.DISCONE, HandbookAntenna.TURNSTILE, HandbookAntenna.AXIAL_HELIX,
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
                    band == 0 || selectedBand == R.string.handbook_hf
                HandbookAntenna.SWISS_QUAD -> selectedBand != R.string.handbook_uhf
                HandbookAntenna.DJ4VM_MULTIBAND_QUAD -> band == 0 || selectedBand == R.string.handbook_hf
                HandbookAntenna.VK2AOU_TRIBAND_QUAD, HandbookAntenna.COMPACT_DUAL_BAND_DELTA,
                HandbookAntenna.WA0UDJ_TRIBAND_DELTA, HandbookAntenna.HB9ADQ_MULTIBAND_DELTA, HandbookAntenna.KH6OR_DUAL_BAND_YAGI, HandbookAntenna.W8FYR_DUAL_BAND_YAGI, HandbookAntenna.W4KFC_DUAL_BAND_YAGI -> band == 0 || selectedBand == R.string.handbook_hf
                HandbookAntenna.G5RV, HandbookAntenna.ZS6BKW, HandbookAntenna.VK2ABQ, HandbookAntenna.W4NNQ, HandbookAntenna.CQPA, HandbookAntenna.GUYED_QUAD, HandbookAntenna.FOUR_ELEMENT_QUAD, HandbookAntenna.THREE_FIVE_ELEMENT_QUAD, HandbookAntenna.KC6T_QUAD, HandbookAntenna.NESTED_DUAL_BAND_DELTA, HandbookAntenna.W2EGH_DELTA, HandbookAntenna.LOW_BASE_QUAD, HandbookAntenna.LOG_YAG, HandbookAntenna.K4EWG_V, HandbookAntenna.TELERANA, HandbookAntenna.HILLE_T, HandbookAntenna.COAX_VERTICAL, HandbookAntenna.MULTEE, HandbookAntenna.SWITCHED_GROUND_PLANE, HandbookAntenna.TRIBAND_GROUND_PLANE, HandbookAntenna.WB1FSB, HandbookAntenna.LA1EI, HandbookAntenna.DL2EO, HandbookAntenna.OD5CG, HandbookAntenna.NO_SWITCH_GROUND_PLANE, HandbookAntenna.VK2AZN, HandbookAntenna.VK2AZN_DUAL, HandbookAntenna.TRAP_VERTICAL, HandbookAntenna.DK9FN, HandbookAntenna.W1JF, HandbookAntenna.VERTICAL_T2FD ->
                    band == 0 || selectedBand == R.string.handbook_hf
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
                            stringResource(R.string.handbook_family_count, stringResource(familyTitle), members.size),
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

internal val handbookAntennasById = HandbookAntenna.entries.associateBy { it.id }

internal class HandbookBookmarkControls(
    val savedIds: Set<String>,
    val onSetSaved: (HandbookAntenna, Boolean) -> Unit,
)

internal val LocalHandbookBookmarkControls = compositionLocalOf<HandbookBookmarkControls?> { null }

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
private fun HandbookBookmarkButton(antenna: HandbookAntenna) {
    val controls = LocalHandbookBookmarkControls.current ?: return
    val saved = antenna.id in controls.savedIds
    OutlinedButton(
        modifier = Modifier.heightIn(min = 48.dp).testTag("handbook-toggle-bookmark"),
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

@Composable
internal fun HandbookCardScreen(antenna: HandbookAntenna, onOpenCalculator: (() -> Unit)? = null) {
    var showArtwork by rememberSaveable { mutableStateOf(false) }
    val title = stringResource(antenna.title)
    val description = stringResource(antenna.description)
    val dipole = antenna == HandbookAntenna.DIPOLE
    Column(
        Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberPageScrollState())
            .padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 20.dp)
            .testTag("handbook-${antenna.id}"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(antenna.family),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("handbook-card-family"),
        )
        HandbookBookmarkButton(antenna)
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
                            HandbookAntenna.X_QUAD -> XQuadHandbookDetails()
                            HandbookAntenna.DIRECTIONAL_VHF_RING -> DirectionalVhfRingHandbookDetails()
                            HandbookAntenna.WINDOW_QUAD -> WindowQuadHandbookDetails()
                            HandbookAntenna.MOBILE_HF_WHIP -> MobileHfWhipHandbookDetails()
                            HandbookAntenna.FERRITE_ROD -> FerriteRodHandbookDetails()
                            HandbookAntenna.ACTIVE_MONOPOLE -> ActiveMonopoleHandbookDetails()
                            HandbookAntenna.ACTIVE_LOOP -> ActiveLoopHandbookDetails()
                            HandbookAntenna.WINDOM -> WindomHandbookDetails()
                            HandbookAntenna.END_FED_ZEPP -> EndFedZeppHandbookDetails()
                            HandbookAntenna.FUCHS -> FuchsHandbookDetails()
                            HandbookAntenna.EXTENDED_DOUBLE_ZEPP -> ExtendedDoubleZeppHandbookDetails()
                            HandbookAntenna.INVERTED_L_WIRE -> InvertedLWireHandbookDetails()
                            HandbookAntenna.TERMINATED_V -> TerminatedVHandbookDetails()
                            HandbookAntenna.BRUCE_ARRAY -> BruceArrayHandbookDetails()
                            HandbookAntenna.STERBA_CURTAIN -> SterbaCurtainHandbookDetails()
                            HandbookAntenna.W8JK -> W8jkHandbookDetails()
                            HandbookAntenna.ZL_SPECIAL -> ZlSpecialHandbookDetails()
                            HandbookAntenna.REVERSIBLE_BEAM -> ReversibleBeamHandbookDetails()
                            HandbookAntenna.G6LX_RECTANGULAR_LOOP -> G6lxRectangularLoopHandbookDetails()
                            HandbookAntenna.G4ZU_BIRDCAGE -> G4zuBirdcageHandbookDetails()
                            HandbookAntenna.DL2FA_DRIVEN_QUAD -> Dl2faDrivenQuadHandbookDetails()
                            HandbookAntenna.SWISS_QUAD -> SwissQuadHandbookDetails()
                            HandbookAntenna.DJ4VM_MULTIBAND_QUAD -> Dj4vmMultibandQuadHandbookDetails()
                            HandbookAntenna.VK2AOU_TRIBAND_QUAD -> Vk2aouTribandQuadHandbookDetails()
                            HandbookAntenna.COMPACT_DUAL_BAND_DELTA -> CompactDualBandDeltaHandbookDetails()
                            HandbookAntenna.WA0UDJ_TRIBAND_DELTA -> Wa0udjTribandDeltaHandbookDetails()
                            HandbookAntenna.HB9ADQ_MULTIBAND_DELTA -> Hb9adqMultibandDeltaHandbookDetails()
                            HandbookAntenna.KH6OR_DUAL_BAND_YAGI -> Kh6orDualBandYagiHandbookDetails()
                            HandbookAntenna.W8FYR_DUAL_BAND_YAGI -> W8fyrDualBandYagiHandbookDetails()
                            HandbookAntenna.W4KFC_DUAL_BAND_YAGI -> W4kfcDualBandYagiHandbookDetails()
                            HandbookAntenna.VK2AZN -> Vk2aznHandbookDetails()
                            HandbookAntenna.VK2AZN_DUAL -> Vk2aznDualHandbookDetails()
                            HandbookAntenna.TRAP_VERTICAL -> TrapVerticalHandbookDetails()
                            HandbookAntenna.DK9FN -> Dk9fnHandbookDetails()
                            HandbookAntenna.W1JF -> W1jfHandbookDetails()
                            HandbookAntenna.HALF_WAVE_DDRR -> HalfWaveDdrrHandbookDetails()
                            HandbookAntenna.VERTICAL_T2FD -> VerticalT2fdHandbookDetails()
                            HandbookAntenna.W5WEU -> W5weuHandbookDetails()
                            HandbookAntenna.TLDL -> TldlHandbookDetails()
                            HandbookAntenna.HALF_DELTA -> HalfDeltaHandbookDetails()
                            HandbookAntenna.PA0LU -> Pa0luHandbookDetails()
                            HandbookAntenna.QH_BEAM -> QhBeamHandbookDetails()
                            HandbookAntenna.DL6WD_DELTA -> Dl6wdDeltaHandbookDetails()
                            HandbookAntenna.DL4KCJ_HELIX -> Dl4kcjHelixHandbookDetails()
                            HandbookAntenna.FERRIS_WHEEL -> FerrisWheelHandbookDetails()
                            HandbookAntenna.AMA2_DK5CZ -> Ama2Dk5czHandbookDetails()
                            HandbookAntenna.EMGL_DL2FA -> EmglDl2faHandbookDetails()
                            HandbookAntenna.DK1MM_SIX_METER_LOOP -> Dk1mmSixMeterLoopHandbookDetails()
                            HandbookAntenna.G0JXU_MOBILE_LOOP -> G0jxuMobileLoopHandbookDetails()
                            HandbookAntenna.W5QJR_OCTAGONAL_LOOP -> W5qjrOctagonalLoopHandbookDetails()
                            HandbookAntenna.G2BZQ_TOP_BAND_FERRITER -> G2bzqTopBandFerriterHandbookDetails()
                            HandbookAntenna.DL7PE_SQUARE_LOOP -> Dl7peSquareLoopHandbookDetails()
                            HandbookAntenna.DL6RAL_COPPER_LOOP -> Dl6ralCopperLoopHandbookDetails()
                            HandbookAntenna.DF8UL_MOVING_PLATE_LOOP -> Df8ulMovingPlateLoopHandbookDetails()
                            HandbookAntenna.YAGI_145_FOLDED -> Yagi145FoldedHandbookDetails()
                            HandbookAntenna.YAGI_145_NARROW -> Yagi145NarrowHandbookDetails()
                            HandbookAntenna.YAGI_145_SIX -> Yagi145SixHandbookDetails()
                            HandbookAntenna.YAGI_145_NINE -> Yagi145NineHandbookDetails()
                            HandbookAntenna.YAGI_70CM_FOUR -> Yagi70cmFourHandbookDetails()
                            HandbookAntenna.YAGI_70CM_SIX -> Yagi70cmSixHandbookDetails()
                            HandbookAntenna.YAGI_DL2RSX -> YagiDl2rsxHandbookDetails()
                            HandbookAntenna.YAGI_DL6WU_2M -> YagiDl6wu2mHandbookDetails()
                            HandbookAntenna.YAGI_2M_PORTABLE_SEVEN -> Yagi2mPortableSevenHandbookDetails()
                            HandbookAntenna.YAGI_OK1DE -> YagiOk1deHandbookDetails()
                            HandbookAntenna.YAGI_DL6WU_70CM -> YagiDl6wu70cmHandbookDetails()
                            HandbookAntenna.YAGI_70CM_WIDE -> Yagi70cmWideHandbookDetails()
                            HandbookAntenna.FOUR_BAY_VHF_ARRAY -> FourBayVhfArrayHandbookDetails()
                            HandbookAntenna.FOUR_BAY_REFLECTOR_ARRAY -> FourBayReflectorArrayHandbookDetails()
                            HandbookAntenna.THREE_BAY_VHF_ARRAY -> ThreeBayVhfArrayHandbookDetails()
                            HandbookAntenna.FIVE_BAY_VHF_ARRAY -> FiveBayVhfArrayHandbookDetails()
                            HandbookAntenna.SECTIONED_VHF_ARRAY -> SectionedVhfArrayHandbookDetails()
                            HandbookAntenna.TWELVE_ELEMENT_VHF_ARRAY -> TwelveElementVhfArrayHandbookDetails()
                            HandbookAntenna.SIXTEEN_ELEMENT_VHF_ARRAY -> SixteenElementVhfArrayHandbookDetails()
                            HandbookAntenna.TWELVE_ELEMENT_UHF_ARRAY -> TwelveElementUhfArrayHandbookDetails()
                            HandbookAntenna.DL6MH_REFLECTOR_ARRAY -> Dl6mhReflectorArrayHandbookDetails()
                            HandbookAntenna.NO_SWITCH_GROUND_PLANE -> NoSwitchGroundPlaneHandbookDetails()
                            HandbookAntenna.OD5CG -> Od5cgHandbookDetails()
                            HandbookAntenna.DL2EO -> Dl2eoHandbookDetails()
                            HandbookAntenna.LA1EI -> La1eiHandbookDetails()
                            HandbookAntenna.WB1FSB -> Wb1fsbHandbookDetails()
                            HandbookAntenna.TRIBAND_GROUND_PLANE -> TribandGroundPlaneHandbookDetails()
                            HandbookAntenna.SWITCHED_GROUND_PLANE -> SwitchedGroundPlaneHandbookDetails()
                            HandbookAntenna.MULTEE -> MulteeHandbookDetails()
                            HandbookAntenna.COAX_VERTICAL -> CoaxVerticalHandbookDetails()
                            HandbookAntenna.HILLE_T -> HilleTHandbookDetails()
                            HandbookAntenna.SLEEVE_DIPOLE -> SleeveDipoleHandbookDetails()
                            HandbookAntenna.TELERANA -> TeleranaHandbookDetails()
                            HandbookAntenna.K4EWG_V -> K4ewgVHandbookDetails()
                            HandbookAntenna.LOG_YAG -> LogYagHandbookDetails()
                            HandbookAntenna.LOW_BASE_QUAD -> LowBaseQuadHandbookDetails()
                            HandbookAntenna.W2EGH_DELTA -> W2eghDeltaHandbookDetails()
                            HandbookAntenna.NESTED_DUAL_BAND_DELTA -> NestedDualBandDeltaHandbookDetails()
                            HandbookAntenna.KC6T_QUAD -> Kc6tQuadHandbookDetails()
                            HandbookAntenna.THREE_FIVE_ELEMENT_QUAD -> ThreeFiveElementQuadHandbookDetails()
                            HandbookAntenna.FOUR_ELEMENT_QUAD -> FourElementQuadHandbookDetails()
                            HandbookAntenna.GUYED_QUAD -> GuyedQuadHandbookDetails()
                            HandbookAntenna.CQPA -> CqpaHandbookDetails()
                            HandbookAntenna.W4NNQ -> W4nnqHandbookDetails()
                            HandbookAntenna.VK2ABQ -> Vk2abqHandbookDetails()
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
                        HandbookAntenna.VERTICAL_COLLINEAR, HandbookAntenna.DIRECTIONAL_VHF_RING,
                        HandbookAntenna.COMPACT_DUAL_BAND_DELTA, HandbookAntenna.GUYED_QUAD, HandbookAntenna.FOUR_ELEMENT_QUAD, HandbookAntenna.THREE_FIVE_ELEMENT_QUAD, HandbookAntenna.NESTED_DUAL_BAND_DELTA,
                        HandbookAntenna.SWITCHED_GROUND_PLANE, HandbookAntenna.TRIBAND_GROUND_PLANE,
                        HandbookAntenna.NO_SWITCH_GROUND_PLANE, HandbookAntenna.PA0LU,
                        HandbookAntenna.YAGI_145_FOLDED, HandbookAntenna.YAGI_145_NARROW, HandbookAntenna.YAGI_145_SIX, HandbookAntenna.YAGI_145_NINE, HandbookAntenna.YAGI_70CM_FOUR, HandbookAntenna.YAGI_70CM_SIX, HandbookAntenna.YAGI_DL2RSX, HandbookAntenna.YAGI_DL6WU_2M, HandbookAntenna.YAGI_2M_PORTABLE_SEVEN, HandbookAntenna.YAGI_DL6WU_70CM, HandbookAntenna.YAGI_70CM_WIDE, HandbookAntenna.FOUR_BAY_VHF_ARRAY, HandbookAntenna.FOUR_BAY_REFLECTOR_ARRAY, HandbookAntenna.THREE_BAY_VHF_ARRAY, HandbookAntenna.FIVE_BAY_VHF_ARRAY, HandbookAntenna.SECTIONED_VHF_ARRAY, HandbookAntenna.TWELVE_ELEMENT_VHF_ARRAY, HandbookAntenna.SIXTEEN_ELEMENT_VHF_ARRAY, HandbookAntenna.TWELVE_ELEMENT_UHF_ARRAY -> Unit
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
private fun MobileHfWhipHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_mobile_hf_whip_layout)
        Text(stringResource(R.string.handbook_mobile_hf_whip_geometry))
        HandbookVectorDiagram(R.drawable.handbook_mobile_hf_whip_connections)
        Text(stringResource(R.string.handbook_mobile_hf_whip_connections))
        Text(stringResource(R.string.handbook_mobile_hf_whip_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_mobile_hf_whip_dimensions))
        Text(stringResource(R.string.handbook_mobile_hf_whip_example))
        Text(stringResource(R.string.handbook_mobile_hf_whip_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_mobile_hf_whip_step_one))
        Text("2. " + stringResource(R.string.handbook_mobile_hf_whip_step_two))
        Text("3. " + stringResource(R.string.handbook_mobile_hf_whip_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_mobile_hf_whip_limits))
        Text(stringResource(R.string.handbook_mobile_hf_whip_practical))
    }
}

@Composable
private fun FerriteRodHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_ferrite_rod_layout)
        Text(stringResource(R.string.handbook_ferrite_rod_geometry))
        HandbookVectorDiagram(R.drawable.handbook_ferrite_rod_connections)
        Text(stringResource(R.string.handbook_ferrite_rod_connections))
        Text(stringResource(R.string.handbook_ferrite_rod_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_ferrite_rod_dimensions))
        Text(stringResource(R.string.handbook_ferrite_rod_example))
        Text(stringResource(R.string.handbook_ferrite_rod_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_ferrite_rod_step_one))
        Text("2. " + stringResource(R.string.handbook_ferrite_rod_step_two))
        Text("3. " + stringResource(R.string.handbook_ferrite_rod_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_ferrite_rod_limits))
        Text(stringResource(R.string.handbook_ferrite_rod_practical))
    }
}

@Composable
private fun ActiveMonopoleHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_active_monopole_layout)
        Text(stringResource(R.string.handbook_active_monopole_geometry))
        HandbookVectorDiagram(R.drawable.handbook_active_monopole_connections)
        Text(stringResource(R.string.handbook_active_monopole_connections))
        Text(stringResource(R.string.handbook_active_monopole_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_active_monopole_dimensions))
        Text(stringResource(R.string.handbook_active_monopole_example))
        Text(stringResource(R.string.handbook_active_monopole_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_active_monopole_step_one))
        Text("2. " + stringResource(R.string.handbook_active_monopole_step_two))
        Text("3. " + stringResource(R.string.handbook_active_monopole_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_active_monopole_limits))
        Text(stringResource(R.string.handbook_active_monopole_practical))
    }
}

@Composable
private fun ActiveLoopHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_active_loop_layout)
        Text(stringResource(R.string.handbook_active_loop_geometry))
        HandbookVectorDiagram(R.drawable.handbook_active_loop_connections)
        Text(stringResource(R.string.handbook_active_loop_connections))
        Text(stringResource(R.string.handbook_active_loop_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_active_loop_dimensions))
        Text(stringResource(R.string.handbook_active_loop_example))
        Text(stringResource(R.string.handbook_active_loop_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_active_loop_step_one))
        Text("2. " + stringResource(R.string.handbook_active_loop_step_two))
        Text("3. " + stringResource(R.string.handbook_active_loop_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_active_loop_limits))
        Text(stringResource(R.string.handbook_active_loop_practical))
    }
}

@Composable
private fun WindomHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_windom_layout)
        Text(stringResource(R.string.handbook_windom_geometry))
        HandbookVectorDiagram(R.drawable.handbook_windom_connections)
        Text(stringResource(R.string.handbook_windom_connections))
        Text(stringResource(R.string.handbook_windom_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_windom_dimensions))
        Text(stringResource(R.string.handbook_windom_example))
        Text(stringResource(R.string.handbook_windom_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_windom_step_one))
        Text("2. " + stringResource(R.string.handbook_windom_step_two))
        Text("3. " + stringResource(R.string.handbook_windom_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_windom_limits))
        Text(stringResource(R.string.handbook_windom_practical))
    }
}

@Composable
private fun EndFedZeppHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_end_fed_zepp_layout)
        Text(stringResource(R.string.handbook_end_fed_zepp_geometry))
        HandbookVectorDiagram(R.drawable.handbook_end_fed_zepp_connections)
        Text(stringResource(R.string.handbook_end_fed_zepp_connections))
        Text(stringResource(R.string.handbook_end_fed_zepp_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_end_fed_zepp_dimensions))
        Text(stringResource(R.string.handbook_end_fed_zepp_example))
        Text(stringResource(R.string.handbook_end_fed_zepp_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_end_fed_zepp_step_one))
        Text("2. " + stringResource(R.string.handbook_end_fed_zepp_step_two))
        Text("3. " + stringResource(R.string.handbook_end_fed_zepp_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_end_fed_zepp_limits))
        Text(stringResource(R.string.handbook_end_fed_zepp_practical))
    }
}

@Composable
private fun FuchsHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_fuchs_layout)
        Text(stringResource(R.string.handbook_fuchs_geometry))
        HandbookVectorDiagram(R.drawable.handbook_fuchs_connections)
        Text(stringResource(R.string.handbook_fuchs_connections))
        Text(stringResource(R.string.handbook_fuchs_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_fuchs_dimensions))
        Text(stringResource(R.string.handbook_fuchs_example))
        Text(stringResource(R.string.handbook_fuchs_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_fuchs_step_one))
        Text("2. " + stringResource(R.string.handbook_fuchs_step_two))
        Text("3. " + stringResource(R.string.handbook_fuchs_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_fuchs_limits))
        Text(stringResource(R.string.handbook_fuchs_practical))
    }
}

@Composable
private fun ExtendedDoubleZeppHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_extended_double_zepp_layout)
        Text(stringResource(R.string.handbook_extended_double_zepp_geometry))
        HandbookVectorDiagram(R.drawable.handbook_extended_double_zepp_connections)
        Text(stringResource(R.string.handbook_extended_double_zepp_connections))
        Text(stringResource(R.string.handbook_extended_double_zepp_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_extended_double_zepp_dimensions))
        Text(stringResource(R.string.handbook_extended_double_zepp_example))
        Text(stringResource(R.string.handbook_extended_double_zepp_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_extended_double_zepp_step_one))
        Text("2. " + stringResource(R.string.handbook_extended_double_zepp_step_two))
        Text("3. " + stringResource(R.string.handbook_extended_double_zepp_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_extended_double_zepp_limits))
        Text(stringResource(R.string.handbook_extended_double_zepp_practical))
    }
}

@Composable
private fun InvertedLWireHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_inverted_l_wire_layout)
        Text(stringResource(R.string.handbook_inverted_l_wire_geometry))
        HandbookVectorDiagram(R.drawable.handbook_inverted_l_wire_connections)
        Text(stringResource(R.string.handbook_inverted_l_wire_connections))
        Text(stringResource(R.string.handbook_inverted_l_wire_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_inverted_l_wire_dimensions))
        Text(stringResource(R.string.handbook_inverted_l_wire_example))
        Text(stringResource(R.string.handbook_inverted_l_wire_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_inverted_l_wire_step_one))
        Text("2. " + stringResource(R.string.handbook_inverted_l_wire_step_two))
        Text("3. " + stringResource(R.string.handbook_inverted_l_wire_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_inverted_l_wire_limits))
        Text(stringResource(R.string.handbook_inverted_l_wire_practical))
    }
}

@Composable
private fun TerminatedVHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_terminated_v_layout)
        Text(stringResource(R.string.handbook_terminated_v_geometry))
        HandbookVectorDiagram(R.drawable.handbook_terminated_v_connections)
        Text(stringResource(R.string.handbook_terminated_v_connections))
        Text(stringResource(R.string.handbook_terminated_v_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_terminated_v_dimensions))
        Text(stringResource(R.string.handbook_terminated_v_example))
        Text(stringResource(R.string.handbook_terminated_v_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_terminated_v_step_one))
        Text("2. " + stringResource(R.string.handbook_terminated_v_step_two))
        Text("3. " + stringResource(R.string.handbook_terminated_v_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_terminated_v_limits))
        Text(stringResource(R.string.handbook_terminated_v_practical))
    }
}

@Composable
private fun BruceArrayHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_bruce_array_layout)
        Text(stringResource(R.string.handbook_bruce_array_geometry))
        HandbookVectorDiagram(R.drawable.handbook_bruce_array_connections)
        Text(stringResource(R.string.handbook_bruce_array_connections))
        Text(stringResource(R.string.handbook_bruce_array_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_bruce_array_dimensions))
        Text(stringResource(R.string.handbook_bruce_array_example))
        Text(stringResource(R.string.handbook_bruce_array_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_bruce_array_step_one))
        Text("2. " + stringResource(R.string.handbook_bruce_array_step_two))
        Text("3. " + stringResource(R.string.handbook_bruce_array_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_bruce_array_limits))
        Text(stringResource(R.string.handbook_bruce_array_practical))
    }
}

@Composable
private fun SterbaCurtainHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_sterba_curtain_layout)
        Text(stringResource(R.string.handbook_sterba_curtain_geometry))
        HandbookVectorDiagram(R.drawable.handbook_sterba_curtain_connections)
        Text(stringResource(R.string.handbook_sterba_curtain_connections))
        Text(stringResource(R.string.handbook_sterba_curtain_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_sterba_curtain_dimensions))
        Text(stringResource(R.string.handbook_sterba_curtain_example))
        Text(stringResource(R.string.handbook_sterba_curtain_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_sterba_curtain_step_one))
        Text("2. " + stringResource(R.string.handbook_sterba_curtain_step_two))
        Text("3. " + stringResource(R.string.handbook_sterba_curtain_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_sterba_curtain_limits))
        Text(stringResource(R.string.handbook_sterba_curtain_practical))
    }
}

@Composable
private fun W8jkHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_w8jk_layout)
        Text(stringResource(R.string.handbook_w8jk_geometry))
        HandbookVectorDiagram(R.drawable.handbook_w8jk_connections)
        Text(stringResource(R.string.handbook_w8jk_connections))
        Text(stringResource(R.string.handbook_w8jk_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_w8jk_dimensions))
        Text(stringResource(R.string.handbook_w8jk_example))
        Text(stringResource(R.string.handbook_w8jk_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_w8jk_step_one))
        Text("2. " + stringResource(R.string.handbook_w8jk_step_two))
        Text("3. " + stringResource(R.string.handbook_w8jk_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_w8jk_limits))
        Text(stringResource(R.string.handbook_w8jk_practical))
    }
}

@Composable
private fun ZlSpecialHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_zl_special_layout)
        Text(stringResource(R.string.handbook_zl_special_geometry))
        HandbookVectorDiagram(R.drawable.handbook_zl_special_connections)
        Text(stringResource(R.string.handbook_zl_special_connections))
        Text(stringResource(R.string.handbook_zl_special_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_zl_special_dimensions))
        Text(stringResource(R.string.handbook_zl_special_example))
        Text(stringResource(R.string.handbook_zl_special_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_zl_special_step_one))
        Text("2. " + stringResource(R.string.handbook_zl_special_step_two))
        Text("3. " + stringResource(R.string.handbook_zl_special_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_zl_special_limits))
        Text(stringResource(R.string.handbook_zl_special_practical))
    }
}

@Composable
private fun ReversibleBeamHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_reversible_beam_layout)
        Text(stringResource(R.string.handbook_reversible_beam_geometry))
        HandbookVectorDiagram(R.drawable.handbook_reversible_beam_connections)
        Text(stringResource(R.string.handbook_reversible_beam_connections))
        Text(stringResource(R.string.handbook_reversible_beam_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_reversible_beam_dimensions))
        Text(stringResource(R.string.handbook_reversible_beam_example))
        Text(stringResource(R.string.handbook_reversible_beam_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_reversible_beam_step_one))
        Text("2. " + stringResource(R.string.handbook_reversible_beam_step_two))
        Text("3. " + stringResource(R.string.handbook_reversible_beam_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_reversible_beam_limits))
        Text(stringResource(R.string.handbook_reversible_beam_practical))
    }
}

@Composable
private fun G6lxRectangularLoopHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_g6lx_rectangular_loop_layout)
        Text(stringResource(R.string.handbook_g6lx_rectangular_loop_geometry))
        HandbookVectorDiagram(R.drawable.handbook_g6lx_rectangular_loop_connections)
        Text(stringResource(R.string.handbook_g6lx_rectangular_loop_connections))
        Text(stringResource(R.string.handbook_g6lx_rectangular_loop_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_g6lx_rectangular_loop_dimensions))
        Text(stringResource(R.string.handbook_g6lx_rectangular_loop_example))
        Text(stringResource(R.string.handbook_g6lx_rectangular_loop_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_g6lx_rectangular_loop_step_one))
        Text("2. " + stringResource(R.string.handbook_g6lx_rectangular_loop_step_two))
        Text("3. " + stringResource(R.string.handbook_g6lx_rectangular_loop_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_g6lx_rectangular_loop_limits))
        Text(stringResource(R.string.handbook_g6lx_rectangular_loop_practical))
    }
}

@Composable
private fun G4zuBirdcageHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_g4zu_birdcage_layout)
        Text(stringResource(R.string.handbook_g4zu_birdcage_geometry))
        HandbookVectorDiagram(R.drawable.handbook_g4zu_birdcage_connections)
        Text(stringResource(R.string.handbook_g4zu_birdcage_connections))
        Text(stringResource(R.string.handbook_g4zu_birdcage_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_g4zu_birdcage_dimensions))
        Text(stringResource(R.string.handbook_g4zu_birdcage_example))
        Text(stringResource(R.string.handbook_g4zu_birdcage_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_g4zu_birdcage_step_one))
        Text("2. " + stringResource(R.string.handbook_g4zu_birdcage_step_two))
        Text("3. " + stringResource(R.string.handbook_g4zu_birdcage_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_g4zu_birdcage_limits))
        Text(stringResource(R.string.handbook_g4zu_birdcage_practical))
    }
}

@Composable
private fun Dl2faDrivenQuadHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_dl2fa_driven_quad_layout)
        Text(stringResource(R.string.handbook_dl2fa_driven_quad_geometry))
        HandbookVectorDiagram(R.drawable.handbook_dl2fa_driven_quad_connections)
        Text(stringResource(R.string.handbook_dl2fa_driven_quad_connections))
        Text(stringResource(R.string.handbook_dl2fa_driven_quad_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_dl2fa_driven_quad_dimensions))
        Text(stringResource(R.string.handbook_dl2fa_driven_quad_example))
        Text(stringResource(R.string.handbook_dl2fa_driven_quad_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_dl2fa_driven_quad_step_one))
        Text("2. " + stringResource(R.string.handbook_dl2fa_driven_quad_step_two))
        Text("3. " + stringResource(R.string.handbook_dl2fa_driven_quad_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_dl2fa_driven_quad_limits))
        Text(stringResource(R.string.handbook_dl2fa_driven_quad_practical))
    }
}

@Composable
private fun SwissQuadHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_swiss_quad_layout)
        Text(stringResource(R.string.handbook_swiss_quad_geometry))
        HandbookVectorDiagram(R.drawable.handbook_swiss_quad_connections)
        Text(stringResource(R.string.handbook_swiss_quad_connections))
        Text(stringResource(R.string.handbook_swiss_quad_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_swiss_quad_dimensions))
        Text(stringResource(R.string.handbook_swiss_quad_example))
        Text(stringResource(R.string.handbook_swiss_quad_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_swiss_quad_step_one))
        Text("2. " + stringResource(R.string.handbook_swiss_quad_step_two))
        Text("3. " + stringResource(R.string.handbook_swiss_quad_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_swiss_quad_limits))
        Text(stringResource(R.string.handbook_swiss_quad_practical))
    }
}

@Composable
private fun Dj4vmMultibandQuadHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_dj4vm_multiband_quad_layout)
        Text(stringResource(R.string.handbook_dj4vm_multiband_quad_geometry))
        HandbookVectorDiagram(R.drawable.handbook_dj4vm_multiband_quad_connections)
        Text(stringResource(R.string.handbook_dj4vm_multiband_quad_connections))
        Text(stringResource(R.string.handbook_dj4vm_multiband_quad_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_dj4vm_multiband_quad_dimensions))
        Text(stringResource(R.string.handbook_dj4vm_multiband_quad_example))
        Text(stringResource(R.string.handbook_dj4vm_multiband_quad_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_dj4vm_multiband_quad_step_one))
        Text("2. " + stringResource(R.string.handbook_dj4vm_multiband_quad_step_two))
        Text("3. " + stringResource(R.string.handbook_dj4vm_multiband_quad_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_dj4vm_multiband_quad_limits))
        Text(stringResource(R.string.handbook_dj4vm_multiband_quad_practical))
    }
}

@Composable
private fun Vk2aouTribandQuadHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_vk2aou_triband_quad_layout)
        Text(stringResource(R.string.handbook_vk2aou_triband_quad_geometry))
        HandbookVectorDiagram(R.drawable.handbook_vk2aou_triband_quad_connections)
        Text(stringResource(R.string.handbook_vk2aou_triband_quad_connections))
        Text(stringResource(R.string.handbook_vk2aou_triband_quad_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_vk2aou_triband_quad_dimensions))
        Text(stringResource(R.string.handbook_vk2aou_triband_quad_example))
        Text(stringResource(R.string.handbook_vk2aou_triband_quad_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_vk2aou_triband_quad_step_one))
        Text("2. " + stringResource(R.string.handbook_vk2aou_triband_quad_step_two))
        Text("3. " + stringResource(R.string.handbook_vk2aou_triband_quad_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_vk2aou_triband_quad_limits))
        Text(stringResource(R.string.handbook_vk2aou_triband_quad_practical))
    }
}

@Composable
private fun CompactDualBandDeltaHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_compact_dual_band_delta_layout)
        Text(stringResource(R.string.handbook_compact_dual_band_delta_geometry))
        HandbookVectorDiagram(R.drawable.handbook_compact_dual_band_delta_connections)
        Text(stringResource(R.string.handbook_compact_dual_band_delta_connections))
        Text(stringResource(R.string.handbook_compact_dual_band_delta_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_compact_dual_band_delta_dimensions))
        Text(stringResource(R.string.handbook_compact_dual_band_delta_example))
        Text(stringResource(R.string.handbook_compact_dual_band_delta_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_compact_dual_band_delta_step_one))
        Text("2. " + stringResource(R.string.handbook_compact_dual_band_delta_step_two))
        Text("3. " + stringResource(R.string.handbook_compact_dual_band_delta_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_compact_dual_band_delta_limits))
        Text(stringResource(R.string.handbook_compact_dual_band_delta_practical))
    }
}

@Composable
private fun Wa0udjTribandDeltaHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_wa0udj_triband_delta_layout)
        Text(stringResource(R.string.handbook_wa0udj_triband_delta_geometry))
        HandbookVectorDiagram(R.drawable.handbook_wa0udj_triband_delta_connections)
        Text(stringResource(R.string.handbook_wa0udj_triband_delta_connections))
        Text(stringResource(R.string.handbook_wa0udj_triband_delta_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_wa0udj_triband_delta_dimensions))
        Text(stringResource(R.string.handbook_wa0udj_triband_delta_example))
        Text(stringResource(R.string.handbook_wa0udj_triband_delta_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_wa0udj_triband_delta_step_one))
        Text("2. " + stringResource(R.string.handbook_wa0udj_triband_delta_step_two))
        Text("3. " + stringResource(R.string.handbook_wa0udj_triband_delta_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_wa0udj_triband_delta_limits))
        Text(stringResource(R.string.handbook_wa0udj_triband_delta_practical))
    }
}

@Composable
private fun Hb9adqMultibandDeltaHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_hb9adq_multiband_delta_layout)
        Text(stringResource(R.string.handbook_hb9adq_multiband_delta_geometry))
        HandbookVectorDiagram(R.drawable.handbook_hb9adq_multiband_delta_connections)
        Text(stringResource(R.string.handbook_hb9adq_multiband_delta_connections))
        Text(stringResource(R.string.handbook_hb9adq_multiband_delta_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_hb9adq_multiband_delta_dimensions))
        Text(stringResource(R.string.handbook_hb9adq_multiband_delta_example))
        Text(stringResource(R.string.handbook_hb9adq_multiband_delta_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_hb9adq_multiband_delta_step_one))
        Text("2. " + stringResource(R.string.handbook_hb9adq_multiband_delta_step_two))
        Text("3. " + stringResource(R.string.handbook_hb9adq_multiband_delta_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_hb9adq_multiband_delta_limits))
        Text(stringResource(R.string.handbook_hb9adq_multiband_delta_practical))
    }
}

@Composable
private fun Kh6orDualBandYagiHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_kh6or_dual_band_yagi_layout)
        Text(stringResource(R.string.handbook_kh6or_dual_band_yagi_geometry))
        HandbookVectorDiagram(R.drawable.handbook_kh6or_dual_band_yagi_connections)
        Text(stringResource(R.string.handbook_kh6or_dual_band_yagi_connections))
        Text(stringResource(R.string.handbook_kh6or_dual_band_yagi_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_kh6or_dual_band_yagi_dimensions))
        Text(stringResource(R.string.handbook_kh6or_dual_band_yagi_example))
        Text(stringResource(R.string.handbook_kh6or_dual_band_yagi_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_kh6or_dual_band_yagi_step_one))
        Text("2. " + stringResource(R.string.handbook_kh6or_dual_band_yagi_step_two))
        Text("3. " + stringResource(R.string.handbook_kh6or_dual_band_yagi_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_kh6or_dual_band_yagi_limits))
        Text(stringResource(R.string.handbook_kh6or_dual_band_yagi_practical))
    }
}

@Composable
private fun W8fyrDualBandYagiHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_w8fyr_dual_band_yagi_layout)
        Text(stringResource(R.string.handbook_w8fyr_dual_band_yagi_geometry))
        HandbookVectorDiagram(R.drawable.handbook_w8fyr_dual_band_yagi_connections)
        Text(stringResource(R.string.handbook_w8fyr_dual_band_yagi_connections))
        Text(stringResource(R.string.handbook_w8fyr_dual_band_yagi_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_w8fyr_dual_band_yagi_dimensions))
        Text(stringResource(R.string.handbook_w8fyr_dual_band_yagi_example))
        Text(stringResource(R.string.handbook_w8fyr_dual_band_yagi_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_w8fyr_dual_band_yagi_step_one))
        Text("2. " + stringResource(R.string.handbook_w8fyr_dual_band_yagi_step_two))
        Text("3. " + stringResource(R.string.handbook_w8fyr_dual_band_yagi_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_w8fyr_dual_band_yagi_limits))
        Text(stringResource(R.string.handbook_w8fyr_dual_band_yagi_practical))
    }
}

@Composable
private fun Vk2abqHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_vk2abq_layout)
        Text(stringResource(R.string.handbook_vk2abq_geometry))
        HandbookVectorDiagram(R.drawable.handbook_vk2abq_connections)
        Text(stringResource(R.string.handbook_vk2abq_connections))
        Text(stringResource(R.string.handbook_vk2abq_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_vk2abq_dimensions))
        Text(stringResource(R.string.handbook_vk2abq_example))
        Text(stringResource(R.string.handbook_vk2abq_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_vk2abq_step_one))
        Text("2. " + stringResource(R.string.handbook_vk2abq_step_two))
        Text("3. " + stringResource(R.string.handbook_vk2abq_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_vk2abq_limits))
        Text(stringResource(R.string.handbook_vk2abq_practical))
    }
}

@Composable
private fun W4nnqHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_w4nnq_layout)
        Text(stringResource(R.string.handbook_w4nnq_geometry))
        HandbookVectorDiagram(R.drawable.handbook_w4nnq_connections)
        Text(stringResource(R.string.handbook_w4nnq_connections))
        Text(stringResource(R.string.handbook_w4nnq_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_w4nnq_dimensions))
        Text(stringResource(R.string.handbook_w4nnq_example))
        Text(stringResource(R.string.handbook_w4nnq_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_w4nnq_step_one))
        Text("2. " + stringResource(R.string.handbook_w4nnq_step_two))
        Text("3. " + stringResource(R.string.handbook_w4nnq_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_w4nnq_limits))
        Text(stringResource(R.string.handbook_w4nnq_practical))
    }
}

@Composable
private fun CqpaHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_cqpa_layout)
        Text(stringResource(R.string.handbook_cqpa_geometry))
        HandbookVectorDiagram(R.drawable.handbook_cqpa_connections)
        Text(stringResource(R.string.handbook_cqpa_connections))
        Text(stringResource(R.string.handbook_cqpa_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_cqpa_dimensions))
        Text(stringResource(R.string.handbook_cqpa_example))
        Text(stringResource(R.string.handbook_cqpa_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_cqpa_step_one))
        Text("2. " + stringResource(R.string.handbook_cqpa_step_two))
        Text("3. " + stringResource(R.string.handbook_cqpa_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_cqpa_limits))
        Text(stringResource(R.string.handbook_cqpa_practical))
    }
}

@Composable
private fun GuyedQuadHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_guyed_quad_layout)
        Text(stringResource(R.string.handbook_guyed_quad_geometry))
        HandbookVectorDiagram(R.drawable.handbook_guyed_quad_connections)
        Text(stringResource(R.string.handbook_guyed_quad_connections))
        Text(stringResource(R.string.handbook_guyed_quad_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_guyed_quad_dimensions))
        Text(stringResource(R.string.handbook_guyed_quad_example))
        Text(stringResource(R.string.handbook_guyed_quad_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_guyed_quad_step_one))
        Text("2. " + stringResource(R.string.handbook_guyed_quad_step_two))
        Text("3. " + stringResource(R.string.handbook_guyed_quad_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_guyed_quad_limits))
        Text(stringResource(R.string.handbook_guyed_quad_practical))
    }
}

@Composable
private fun FourElementQuadHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_four_element_quad_layout)
        Text(stringResource(R.string.handbook_four_element_quad_geometry))
        HandbookVectorDiagram(R.drawable.handbook_four_element_quad_connections)
        Text(stringResource(R.string.handbook_four_element_quad_connections))
        Text(stringResource(R.string.handbook_four_element_quad_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_four_element_quad_dimensions))
        Text(stringResource(R.string.handbook_four_element_quad_example))
        Text(stringResource(R.string.handbook_four_element_quad_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_four_element_quad_step_one))
        Text("2. " + stringResource(R.string.handbook_four_element_quad_step_two))
        Text("3. " + stringResource(R.string.handbook_four_element_quad_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_four_element_quad_limits))
        Text(stringResource(R.string.handbook_four_element_quad_practical))
    }
}

@Composable
private fun ThreeFiveElementQuadHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_three_five_element_quad_layout)
        Text(stringResource(R.string.handbook_three_five_element_quad_geometry))
        HandbookVectorDiagram(R.drawable.handbook_three_five_element_quad_connections)
        Text(stringResource(R.string.handbook_three_five_element_quad_connections))
        Text(stringResource(R.string.handbook_three_five_element_quad_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_three_five_element_quad_dimensions))
        Text(stringResource(R.string.handbook_three_five_element_quad_example))
        Text(stringResource(R.string.handbook_three_five_element_quad_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_three_five_element_quad_step_one))
        Text("2. " + stringResource(R.string.handbook_three_five_element_quad_step_two))
        Text("3. " + stringResource(R.string.handbook_three_five_element_quad_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_three_five_element_quad_limits))
        Text(stringResource(R.string.handbook_three_five_element_quad_practical))
    }
}

@Composable
private fun Kc6tQuadHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_kc6t_quad_layout)
        Text(stringResource(R.string.handbook_kc6t_quad_geometry))
        HandbookVectorDiagram(R.drawable.handbook_kc6t_quad_connections)
        Text(stringResource(R.string.handbook_kc6t_quad_connections))
        Text(stringResource(R.string.handbook_kc6t_quad_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_kc6t_quad_dimensions))
        Text(stringResource(R.string.handbook_kc6t_quad_example))
        Text(stringResource(R.string.handbook_kc6t_quad_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_kc6t_quad_step_one))
        Text("2. " + stringResource(R.string.handbook_kc6t_quad_step_two))
        Text("3. " + stringResource(R.string.handbook_kc6t_quad_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_kc6t_quad_limits))
        Text(stringResource(R.string.handbook_kc6t_quad_practical))
    }
}

@Composable
private fun NestedDualBandDeltaHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_nested_dual_band_delta_layout)
        Text(stringResource(R.string.handbook_nested_dual_band_delta_geometry))
        HandbookVectorDiagram(R.drawable.handbook_nested_dual_band_delta_connections)
        Text(stringResource(R.string.handbook_nested_dual_band_delta_connections))
        Text(stringResource(R.string.handbook_nested_dual_band_delta_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_nested_dual_band_delta_dimensions))
        Text(stringResource(R.string.handbook_nested_dual_band_delta_example))
        Text(stringResource(R.string.handbook_nested_dual_band_delta_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_nested_dual_band_delta_step_one))
        Text("2. " + stringResource(R.string.handbook_nested_dual_band_delta_step_two))
        Text("3. " + stringResource(R.string.handbook_nested_dual_band_delta_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_nested_dual_band_delta_limits))
        Text(stringResource(R.string.handbook_nested_dual_band_delta_practical))
    }
}

@Composable
private fun W2eghDeltaHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_w2egh_delta_layout)
        Text(stringResource(R.string.handbook_w2egh_delta_geometry))
        HandbookVectorDiagram(R.drawable.handbook_w2egh_delta_connections)
        Text(stringResource(R.string.handbook_w2egh_delta_connections))
        Text(stringResource(R.string.handbook_w2egh_delta_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_w2egh_delta_dimensions))
        Text(stringResource(R.string.handbook_w2egh_delta_example))
        Text(stringResource(R.string.handbook_w2egh_delta_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_w2egh_delta_step_one))
        Text("2. " + stringResource(R.string.handbook_w2egh_delta_step_two))
        Text("3. " + stringResource(R.string.handbook_w2egh_delta_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_w2egh_delta_limits))
        Text(stringResource(R.string.handbook_w2egh_delta_practical))
    }
}

@Composable
private fun LowBaseQuadHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_low_base_quad_layout)
        Text(stringResource(R.string.handbook_low_base_quad_geometry))
        HandbookVectorDiagram(R.drawable.handbook_low_base_quad_connections)
        Text(stringResource(R.string.handbook_low_base_quad_connections))
        Text(stringResource(R.string.handbook_low_base_quad_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_low_base_quad_dimensions))
        Text(stringResource(R.string.handbook_low_base_quad_example))
        Text(stringResource(R.string.handbook_low_base_quad_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_low_base_quad_step_one))
        Text("2. " + stringResource(R.string.handbook_low_base_quad_step_two))
        Text("3. " + stringResource(R.string.handbook_low_base_quad_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_low_base_quad_limits))
        Text(stringResource(R.string.handbook_low_base_quad_practical))
    }
}

@Composable
private fun LogYagHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_log_yag_layout)
        Text(stringResource(R.string.handbook_log_yag_geometry))
        HandbookVectorDiagram(R.drawable.handbook_log_yag_connections)
        Text(stringResource(R.string.handbook_log_yag_connections))
        Text(stringResource(R.string.handbook_log_yag_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_log_yag_dimensions))
        Text(stringResource(R.string.handbook_log_yag_example))
        Text(stringResource(R.string.handbook_log_yag_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_log_yag_step_one))
        Text("2. " + stringResource(R.string.handbook_log_yag_step_two))
        Text("3. " + stringResource(R.string.handbook_log_yag_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_log_yag_limits))
        Text(stringResource(R.string.handbook_log_yag_practical))
    }
}

@Composable
private fun K4ewgVHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_k4ewg_v_layout)
        Text(stringResource(R.string.handbook_k4ewg_v_geometry))
        HandbookVectorDiagram(R.drawable.handbook_k4ewg_v_connections)
        Text(stringResource(R.string.handbook_k4ewg_v_connections))
        Text(stringResource(R.string.handbook_k4ewg_v_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_k4ewg_v_dimensions))
        Text(stringResource(R.string.handbook_k4ewg_v_example))
        Text(stringResource(R.string.handbook_k4ewg_v_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_k4ewg_v_step_one))
        Text("2. " + stringResource(R.string.handbook_k4ewg_v_step_two))
        Text("3. " + stringResource(R.string.handbook_k4ewg_v_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_k4ewg_v_limits))
        Text(stringResource(R.string.handbook_k4ewg_v_practical))
    }
}

@Composable
private fun TeleranaHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_telerana_layout)
        Text(stringResource(R.string.handbook_telerana_geometry))
        HandbookVectorDiagram(R.drawable.handbook_telerana_connections)
        Text(stringResource(R.string.handbook_telerana_connections))
        Text(stringResource(R.string.handbook_telerana_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_telerana_dimensions))
        Text(stringResource(R.string.handbook_telerana_example))
        Text(stringResource(R.string.handbook_telerana_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_telerana_step_one))
        Text("2. " + stringResource(R.string.handbook_telerana_step_two))
        Text("3. " + stringResource(R.string.handbook_telerana_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_telerana_limits))
        Text(stringResource(R.string.handbook_telerana_practical))
    }
}

@Composable
private fun SleeveDipoleHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_sleeve_dipole_layout)
        Text(stringResource(R.string.handbook_sleeve_dipole_geometry))
        HandbookVectorDiagram(R.drawable.handbook_sleeve_dipole_connections)
        Text(stringResource(R.string.handbook_sleeve_dipole_connections))
        Text(stringResource(R.string.handbook_sleeve_dipole_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_sleeve_dipole_dimensions))
        Text(stringResource(R.string.handbook_sleeve_dipole_example))
        Text(stringResource(R.string.handbook_sleeve_dipole_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_sleeve_dipole_step_one))
        Text("2. " + stringResource(R.string.handbook_sleeve_dipole_step_two))
        Text("3. " + stringResource(R.string.handbook_sleeve_dipole_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_sleeve_dipole_limits))
        Text(stringResource(R.string.handbook_sleeve_dipole_practical))
    }
}

@Composable
private fun HilleTHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_hille_t_layout)
        Text(stringResource(R.string.handbook_hille_t_geometry))
        HandbookVectorDiagram(R.drawable.handbook_hille_t_connections)
        Text(stringResource(R.string.handbook_hille_t_connections))
        Text(stringResource(R.string.handbook_hille_t_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_hille_t_dimensions))
        Text(stringResource(R.string.handbook_hille_t_example))
        Text(stringResource(R.string.handbook_hille_t_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_hille_t_step_one))
        Text("2. " + stringResource(R.string.handbook_hille_t_step_two))
        Text("3. " + stringResource(R.string.handbook_hille_t_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_hille_t_limits))
        Text(stringResource(R.string.handbook_hille_t_practical))
    }
}

@Composable
private fun CoaxVerticalHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_coax_vertical_layout)
        Text(stringResource(R.string.handbook_coax_vertical_geometry))
        HandbookVectorDiagram(R.drawable.handbook_coax_vertical_connections)
        Text(stringResource(R.string.handbook_coax_vertical_connections))
        Text(stringResource(R.string.handbook_coax_vertical_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_coax_vertical_dimensions))
        Text(stringResource(R.string.handbook_coax_vertical_example))
        Text(stringResource(R.string.handbook_coax_vertical_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_coax_vertical_step_one))
        Text("2. " + stringResource(R.string.handbook_coax_vertical_step_two))
        Text("3. " + stringResource(R.string.handbook_coax_vertical_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_coax_vertical_limits))
        Text(stringResource(R.string.handbook_coax_vertical_practical))
    }
}

@Composable
private fun MulteeHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_multee_layout)
        Text(stringResource(R.string.handbook_multee_geometry))
        HandbookVectorDiagram(R.drawable.handbook_multee_connections)
        Text(stringResource(R.string.handbook_multee_connections))
        Text(stringResource(R.string.handbook_multee_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_multee_dimensions))
        Text(stringResource(R.string.handbook_multee_example))
        Text(stringResource(R.string.handbook_multee_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_multee_step_one))
        Text("2. " + stringResource(R.string.handbook_multee_step_two))
        Text("3. " + stringResource(R.string.handbook_multee_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_multee_limits))
        Text(stringResource(R.string.handbook_multee_practical))
    }
}

@Composable
private fun SwitchedGroundPlaneHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_switched_ground_plane_layout)
        Text(stringResource(R.string.handbook_switched_ground_plane_geometry))
        HandbookVectorDiagram(R.drawable.handbook_switched_ground_plane_connections)
        Text(stringResource(R.string.handbook_switched_ground_plane_connections))
        Text(stringResource(R.string.handbook_switched_ground_plane_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_switched_ground_plane_dimensions))
        Text(stringResource(R.string.handbook_switched_ground_plane_example))
        Text(stringResource(R.string.handbook_switched_ground_plane_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_switched_ground_plane_step_one))
        Text("2. " + stringResource(R.string.handbook_switched_ground_plane_step_two))
        Text("3. " + stringResource(R.string.handbook_switched_ground_plane_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_switched_ground_plane_limits))
        Text(stringResource(R.string.handbook_switched_ground_plane_practical))
    }
}

@Composable
private fun TribandGroundPlaneHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_triband_ground_plane_layout)
        Text(stringResource(R.string.handbook_triband_ground_plane_geometry))
        HandbookVectorDiagram(R.drawable.handbook_triband_ground_plane_connections)
        Text(stringResource(R.string.handbook_triband_ground_plane_connections))
        Text(stringResource(R.string.handbook_triband_ground_plane_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_triband_ground_plane_dimensions))
        Text(stringResource(R.string.handbook_triband_ground_plane_example))
        Text(stringResource(R.string.handbook_triband_ground_plane_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_triband_ground_plane_step_one))
        Text("2. " + stringResource(R.string.handbook_triband_ground_plane_step_two))
        Text("3. " + stringResource(R.string.handbook_triband_ground_plane_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_triband_ground_plane_limits))
        Text(stringResource(R.string.handbook_triband_ground_plane_practical))
    }
}

@Composable
private fun Wb1fsbHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_wb1fsb_layout)
        Text(stringResource(R.string.handbook_wb1fsb_geometry))
        HandbookVectorDiagram(R.drawable.handbook_wb1fsb_connections)
        Text(stringResource(R.string.handbook_wb1fsb_connections))
        Text(stringResource(R.string.handbook_wb1fsb_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_wb1fsb_dimensions))
        Text(stringResource(R.string.handbook_wb1fsb_example))
        Text(stringResource(R.string.handbook_wb1fsb_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_wb1fsb_step_one))
        Text("2. " + stringResource(R.string.handbook_wb1fsb_step_two))
        Text("3. " + stringResource(R.string.handbook_wb1fsb_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_wb1fsb_limits))
        Text(stringResource(R.string.handbook_wb1fsb_practical))
    }
}

@Composable
private fun La1eiHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_la1ei_layout)
        Text(stringResource(R.string.handbook_la1ei_geometry))
        HandbookVectorDiagram(R.drawable.handbook_la1ei_connections)
        Text(stringResource(R.string.handbook_la1ei_connections))
        Text(stringResource(R.string.handbook_la1ei_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_la1ei_dimensions))
        Text(stringResource(R.string.handbook_la1ei_example))
        Text(stringResource(R.string.handbook_la1ei_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_la1ei_step_one))
        Text("2. " + stringResource(R.string.handbook_la1ei_step_two))
        Text("3. " + stringResource(R.string.handbook_la1ei_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_la1ei_limits))
        Text(stringResource(R.string.handbook_la1ei_practical))
    }
}

@Composable
private fun Dl2eoHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_dl2eo_layout)
        Text(stringResource(R.string.handbook_dl2eo_geometry))
        HandbookVectorDiagram(R.drawable.handbook_dl2eo_connections)
        Text(stringResource(R.string.handbook_dl2eo_connections))
        Text(stringResource(R.string.handbook_dl2eo_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_dl2eo_dimensions))
        Text(stringResource(R.string.handbook_dl2eo_example))
        Text(stringResource(R.string.handbook_dl2eo_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_dl2eo_step_one))
        Text("2. " + stringResource(R.string.handbook_dl2eo_step_two))
        Text("3. " + stringResource(R.string.handbook_dl2eo_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_dl2eo_limits))
        Text(stringResource(R.string.handbook_dl2eo_practical))
    }
}

@Composable
private fun Od5cgHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_od5cg_layout)
        Text(stringResource(R.string.handbook_od5cg_geometry))
        HandbookVectorDiagram(R.drawable.handbook_od5cg_connections)
        Text(stringResource(R.string.handbook_od5cg_connections))
        Text(stringResource(R.string.handbook_od5cg_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_od5cg_dimensions))
        Text(stringResource(R.string.handbook_od5cg_example))
        Text(stringResource(R.string.handbook_od5cg_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_od5cg_step_one))
        Text("2. " + stringResource(R.string.handbook_od5cg_step_two))
        Text("3. " + stringResource(R.string.handbook_od5cg_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_od5cg_limits))
        Text(stringResource(R.string.handbook_od5cg_practical))
    }
}

@Composable
private fun NoSwitchGroundPlaneHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_no_switch_ground_plane_layout)
        Text(stringResource(R.string.handbook_no_switch_ground_plane_geometry))
        HandbookVectorDiagram(R.drawable.handbook_no_switch_ground_plane_connections)
        Text(stringResource(R.string.handbook_no_switch_ground_plane_connections))
        Text(stringResource(R.string.handbook_no_switch_ground_plane_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_no_switch_ground_plane_dimensions))
        Text(stringResource(R.string.handbook_no_switch_ground_plane_example))
        Text(stringResource(R.string.handbook_no_switch_ground_plane_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_no_switch_ground_plane_step_one))
        Text("2. " + stringResource(R.string.handbook_no_switch_ground_plane_step_two))
        Text("3. " + stringResource(R.string.handbook_no_switch_ground_plane_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_no_switch_ground_plane_limits))
        Text(stringResource(R.string.handbook_no_switch_ground_plane_practical))
    }
}

@Composable
private fun Vk2aznHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_vk2azn_layout)
        Text(stringResource(R.string.handbook_vk2azn_geometry))
        HandbookVectorDiagram(R.drawable.handbook_vk2azn_connections)
        Text(stringResource(R.string.handbook_vk2azn_connections))
        Text(stringResource(R.string.handbook_vk2azn_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_vk2azn_dimensions))
        Text(stringResource(R.string.handbook_vk2azn_example))
        Text(stringResource(R.string.handbook_vk2azn_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_vk2azn_step_one))
        Text("2. " + stringResource(R.string.handbook_vk2azn_step_two))
        Text("3. " + stringResource(R.string.handbook_vk2azn_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_vk2azn_limits))
        Text(stringResource(R.string.handbook_vk2azn_practical))
    }
}

@Composable
private fun Vk2aznDualHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_vk2azn_dual_layout)
        Text(stringResource(R.string.handbook_vk2azn_dual_geometry))
        HandbookVectorDiagram(R.drawable.handbook_vk2azn_dual_connections)
        Text(stringResource(R.string.handbook_vk2azn_dual_connections))
        Text(stringResource(R.string.handbook_vk2azn_dual_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_vk2azn_dual_dimensions))
        Text(stringResource(R.string.handbook_vk2azn_dual_example))
        Text(stringResource(R.string.handbook_vk2azn_dual_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_vk2azn_dual_step_one))
        Text("2. " + stringResource(R.string.handbook_vk2azn_dual_step_two))
        Text("3. " + stringResource(R.string.handbook_vk2azn_dual_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_vk2azn_dual_limits))
        Text(stringResource(R.string.handbook_vk2azn_dual_practical))
    }
}

@Composable
private fun HalfDeltaHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_half_delta_layout)
        Text(stringResource(R.string.handbook_half_delta_geometry))
        HandbookVectorDiagram(R.drawable.handbook_half_delta_connections)
        Text(stringResource(R.string.handbook_half_delta_connections))
        Text(stringResource(R.string.handbook_half_delta_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_half_delta_dimensions))
        Text(stringResource(R.string.handbook_half_delta_example))
        Text(stringResource(R.string.handbook_half_delta_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_half_delta_step_one))
        Text("2. " + stringResource(R.string.handbook_half_delta_step_two))
        Text("3. " + stringResource(R.string.handbook_half_delta_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_half_delta_limits))
        Text(stringResource(R.string.handbook_half_delta_practical))
    }
}

@Composable
private fun Pa0luHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_pa0lu_layout)
        Text(stringResource(R.string.handbook_pa0lu_geometry))
        HandbookVectorDiagram(R.drawable.handbook_pa0lu_connections)
        Text(stringResource(R.string.handbook_pa0lu_connections))
        Text(stringResource(R.string.handbook_pa0lu_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_pa0lu_dimensions))
        Text(stringResource(R.string.handbook_pa0lu_example))
        Text(stringResource(R.string.handbook_pa0lu_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_pa0lu_step_one))
        Text("2. " + stringResource(R.string.handbook_pa0lu_step_two))
        Text("3. " + stringResource(R.string.handbook_pa0lu_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_pa0lu_limits))
        Text(stringResource(R.string.handbook_pa0lu_practical))
    }
}

@Composable
private fun QhBeamHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_qh_beam_layout)
        Text(stringResource(R.string.handbook_qh_beam_geometry))
        HandbookVectorDiagram(R.drawable.handbook_qh_beam_connections)
        Text(stringResource(R.string.handbook_qh_beam_connections))
        Text(stringResource(R.string.handbook_qh_beam_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_qh_beam_dimensions))
        Text(stringResource(R.string.handbook_qh_beam_example))
        Text(stringResource(R.string.handbook_qh_beam_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_qh_beam_step_one))
        Text("2. " + stringResource(R.string.handbook_qh_beam_step_two))
        Text("3. " + stringResource(R.string.handbook_qh_beam_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_qh_beam_limits))
        Text(stringResource(R.string.handbook_qh_beam_practical))
    }
}

@Composable
private fun Dl6wdDeltaHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_dl6wd_delta_layout)
        Text(stringResource(R.string.handbook_dl6wd_delta_geometry))
        HandbookVectorDiagram(R.drawable.handbook_dl6wd_delta_connections)
        Text(stringResource(R.string.handbook_dl6wd_delta_connections))
        Text(stringResource(R.string.handbook_dl6wd_delta_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_dl6wd_delta_dimensions))
        Text(stringResource(R.string.handbook_dl6wd_delta_example))
        Text(stringResource(R.string.handbook_dl6wd_delta_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_dl6wd_delta_step_one))
        Text("2. " + stringResource(R.string.handbook_dl6wd_delta_step_two))
        Text("3. " + stringResource(R.string.handbook_dl6wd_delta_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_dl6wd_delta_limits))
        Text(stringResource(R.string.handbook_dl6wd_delta_practical))
    }
}

@Composable
private fun Dl4kcjHelixHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_dl4kcj_helix_layout)
        Text(stringResource(R.string.handbook_dl4kcj_helix_geometry))
        HandbookVectorDiagram(R.drawable.handbook_dl4kcj_helix_connections)
        Text(stringResource(R.string.handbook_dl4kcj_helix_connections))
        Text(stringResource(R.string.handbook_dl4kcj_helix_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_dl4kcj_helix_dimensions))
        Text(stringResource(R.string.handbook_dl4kcj_helix_example))
        Text(stringResource(R.string.handbook_dl4kcj_helix_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_dl4kcj_helix_step_one))
        Text("2. " + stringResource(R.string.handbook_dl4kcj_helix_step_two))
        Text("3. " + stringResource(R.string.handbook_dl4kcj_helix_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_dl4kcj_helix_limits))
        Text(stringResource(R.string.handbook_dl4kcj_helix_practical))
    }
}

@Composable
private fun FerrisWheelHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_ferris_wheel_layout)
        Text(stringResource(R.string.handbook_ferris_wheel_geometry))
        HandbookVectorDiagram(R.drawable.handbook_ferris_wheel_connections)
        Text(stringResource(R.string.handbook_ferris_wheel_connections))
        Text(stringResource(R.string.handbook_ferris_wheel_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_ferris_wheel_dimensions))
        Text(stringResource(R.string.handbook_ferris_wheel_example))
        Text(stringResource(R.string.handbook_ferris_wheel_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_ferris_wheel_step_one))
        Text("2. " + stringResource(R.string.handbook_ferris_wheel_step_two))
        Text("3. " + stringResource(R.string.handbook_ferris_wheel_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_ferris_wheel_limits))
        Text(stringResource(R.string.handbook_ferris_wheel_practical))
    }
}

@Composable
private fun Ama2Dk5czHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_ama2_dk5cz_layout)
        Text(stringResource(R.string.handbook_ama2_dk5cz_geometry))
        HandbookVectorDiagram(R.drawable.handbook_ama2_dk5cz_connections)
        Text(stringResource(R.string.handbook_ama2_dk5cz_connections))
        Text(stringResource(R.string.handbook_ama2_dk5cz_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_ama2_dk5cz_dimensions))
        Text(stringResource(R.string.handbook_ama2_dk5cz_example))
        Text(stringResource(R.string.handbook_ama2_dk5cz_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_ama2_dk5cz_step_one))
        Text("2. " + stringResource(R.string.handbook_ama2_dk5cz_step_two))
        Text("3. " + stringResource(R.string.handbook_ama2_dk5cz_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_ama2_dk5cz_limits))
        Text(stringResource(R.string.handbook_ama2_dk5cz_practical))
    }
}

@Composable
private fun EmglDl2faHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_emgl_dl2fa_layout)
        Text(stringResource(R.string.handbook_emgl_dl2fa_geometry))
        HandbookVectorDiagram(R.drawable.handbook_emgl_dl2fa_connections)
        Text(stringResource(R.string.handbook_emgl_dl2fa_connections))
        Text(stringResource(R.string.handbook_emgl_dl2fa_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_emgl_dl2fa_dimensions))
        Text(stringResource(R.string.handbook_emgl_dl2fa_example))
        Text(stringResource(R.string.handbook_emgl_dl2fa_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_emgl_dl2fa_step_one))
        Text("2. " + stringResource(R.string.handbook_emgl_dl2fa_step_two))
        Text("3. " + stringResource(R.string.handbook_emgl_dl2fa_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_emgl_dl2fa_limits))
        Text(stringResource(R.string.handbook_emgl_dl2fa_practical))
    }
}

@Composable
private fun Dk1mmSixMeterLoopHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_dk1mm_six_meter_loop_layout)
        Text(stringResource(R.string.handbook_dk1mm_six_meter_loop_geometry))
        HandbookVectorDiagram(R.drawable.handbook_dk1mm_six_meter_loop_connections)
        Text(stringResource(R.string.handbook_dk1mm_six_meter_loop_connections))
        Text(stringResource(R.string.handbook_dk1mm_six_meter_loop_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_dk1mm_six_meter_loop_dimensions))
        Text(stringResource(R.string.handbook_dk1mm_six_meter_loop_example))
        Text(stringResource(R.string.handbook_dk1mm_six_meter_loop_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_dk1mm_six_meter_loop_step_one))
        Text("2. " + stringResource(R.string.handbook_dk1mm_six_meter_loop_step_two))
        Text("3. " + stringResource(R.string.handbook_dk1mm_six_meter_loop_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_dk1mm_six_meter_loop_limits))
        Text(stringResource(R.string.handbook_dk1mm_six_meter_loop_practical))
    }
}

@Composable
private fun G0jxuMobileLoopHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_g0jxu_mobile_loop_layout)
        Text(stringResource(R.string.handbook_g0jxu_mobile_loop_geometry))
        HandbookVectorDiagram(R.drawable.handbook_g0jxu_mobile_loop_connections)
        Text(stringResource(R.string.handbook_g0jxu_mobile_loop_connections))
        Text(stringResource(R.string.handbook_g0jxu_mobile_loop_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_g0jxu_mobile_loop_dimensions))
        Text(stringResource(R.string.handbook_g0jxu_mobile_loop_example))
        Text(stringResource(R.string.handbook_g0jxu_mobile_loop_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_g0jxu_mobile_loop_step_one))
        Text("2. " + stringResource(R.string.handbook_g0jxu_mobile_loop_step_two))
        Text("3. " + stringResource(R.string.handbook_g0jxu_mobile_loop_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_g0jxu_mobile_loop_limits))
        Text(stringResource(R.string.handbook_g0jxu_mobile_loop_practical))
    }
}

@Composable
private fun W5qjrOctagonalLoopHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_w5qjr_octagonal_loop_layout)
        Text(stringResource(R.string.handbook_w5qjr_octagonal_loop_geometry))
        HandbookVectorDiagram(R.drawable.handbook_w5qjr_octagonal_loop_connections)
        Text(stringResource(R.string.handbook_w5qjr_octagonal_loop_connections))
        Text(stringResource(R.string.handbook_w5qjr_octagonal_loop_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_w5qjr_octagonal_loop_dimensions))
        Text(stringResource(R.string.handbook_w5qjr_octagonal_loop_example))
        Text(stringResource(R.string.handbook_w5qjr_octagonal_loop_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_w5qjr_octagonal_loop_step_one))
        Text("2. " + stringResource(R.string.handbook_w5qjr_octagonal_loop_step_two))
        Text("3. " + stringResource(R.string.handbook_w5qjr_octagonal_loop_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_w5qjr_octagonal_loop_limits))
        Text(stringResource(R.string.handbook_w5qjr_octagonal_loop_practical))
    }
}

@Composable
private fun G2bzqTopBandFerriterHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_g2bzq_top_band_ferriter_layout)
        Text(stringResource(R.string.handbook_g2bzq_top_band_ferriter_geometry))
        HandbookVectorDiagram(R.drawable.handbook_g2bzq_top_band_ferriter_connections)
        Text(stringResource(R.string.handbook_g2bzq_top_band_ferriter_connections))
        Text(stringResource(R.string.handbook_g2bzq_top_band_ferriter_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_g2bzq_top_band_ferriter_dimensions))
        Text(stringResource(R.string.handbook_g2bzq_top_band_ferriter_example))
        Text(stringResource(R.string.handbook_g2bzq_top_band_ferriter_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_g2bzq_top_band_ferriter_step_one))
        Text("2. " + stringResource(R.string.handbook_g2bzq_top_band_ferriter_step_two))
        Text("3. " + stringResource(R.string.handbook_g2bzq_top_band_ferriter_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_g2bzq_top_band_ferriter_limits))
        Text(stringResource(R.string.handbook_g2bzq_top_band_ferriter_practical))
    }
}

@Composable
private fun Dl7peSquareLoopHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_dl7pe_square_loop_layout)
        Text(stringResource(R.string.handbook_dl7pe_square_loop_geometry))
        HandbookVectorDiagram(R.drawable.handbook_dl7pe_square_loop_connections)
        Text(stringResource(R.string.handbook_dl7pe_square_loop_connections))
        Text(stringResource(R.string.handbook_dl7pe_square_loop_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_dl7pe_square_loop_dimensions))
        Text(stringResource(R.string.handbook_dl7pe_square_loop_example))
        Text(stringResource(R.string.handbook_dl7pe_square_loop_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_dl7pe_square_loop_step_one))
        Text("2. " + stringResource(R.string.handbook_dl7pe_square_loop_step_two))
        Text("3. " + stringResource(R.string.handbook_dl7pe_square_loop_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_dl7pe_square_loop_limits))
        Text(stringResource(R.string.handbook_dl7pe_square_loop_practical))
    }
}

@Composable
private fun Dl6ralCopperLoopHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_dl6ral_copper_loop_layout)
        Text(stringResource(R.string.handbook_dl6ral_copper_loop_geometry))
        HandbookVectorDiagram(R.drawable.handbook_dl6ral_copper_loop_connections)
        Text(stringResource(R.string.handbook_dl6ral_copper_loop_connections))
        Text(stringResource(R.string.handbook_dl6ral_copper_loop_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_dl6ral_copper_loop_dimensions))
        Text(stringResource(R.string.handbook_dl6ral_copper_loop_example))
        Text(stringResource(R.string.handbook_dl6ral_copper_loop_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_dl6ral_copper_loop_step_one))
        Text("2. " + stringResource(R.string.handbook_dl6ral_copper_loop_step_two))
        Text("3. " + stringResource(R.string.handbook_dl6ral_copper_loop_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_dl6ral_copper_loop_limits))
        Text(stringResource(R.string.handbook_dl6ral_copper_loop_practical))
    }
}

@Composable
private fun Df8ulMovingPlateLoopHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_df8ul_moving_plate_loop_layout)
        Text(stringResource(R.string.handbook_df8ul_moving_plate_loop_geometry))
        HandbookVectorDiagram(R.drawable.handbook_df8ul_moving_plate_loop_connections)
        Text(stringResource(R.string.handbook_df8ul_moving_plate_loop_connections))
        Text(stringResource(R.string.handbook_df8ul_moving_plate_loop_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_df8ul_moving_plate_loop_dimensions))
        Text(stringResource(R.string.handbook_df8ul_moving_plate_loop_example))
        Text(stringResource(R.string.handbook_df8ul_moving_plate_loop_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_df8ul_moving_plate_loop_step_one))
        Text("2. " + stringResource(R.string.handbook_df8ul_moving_plate_loop_step_two))
        Text("3. " + stringResource(R.string.handbook_df8ul_moving_plate_loop_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_df8ul_moving_plate_loop_limits))
        Text(stringResource(R.string.handbook_df8ul_moving_plate_loop_practical))
    }
}

@Composable
private fun Yagi145FoldedHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_yagi_145_folded_layout)
        Text(stringResource(R.string.handbook_yagi_145_folded_geometry))
        Text(stringResource(R.string.handbook_yagi_145_folded_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_yagi_145_folded_dimensions))
        Text(stringResource(R.string.handbook_yagi_145_folded_spacing))
        Text(stringResource(R.string.handbook_yagi_145_folded_example))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_yagi_145_folded_step_one))
        Text("2. " + stringResource(R.string.handbook_yagi_145_folded_step_two))
        Text("3. " + stringResource(R.string.handbook_yagi_145_folded_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_yagi_145_folded_limits))
        Text(stringResource(R.string.handbook_yagi_145_folded_practical))
    }
}

@Composable
private fun Yagi145NarrowHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_yagi_145_narrow_layout)
        Text(stringResource(R.string.handbook_yagi_145_narrow_geometry))
        HandbookVectorDiagram(R.drawable.handbook_yagi_145_narrow_alternative)
        Text(stringResource(R.string.handbook_yagi_145_narrow_alternative))
        Text(stringResource(R.string.handbook_yagi_145_narrow_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_yagi_145_narrow_dimensions))
        Text(stringResource(R.string.handbook_yagi_145_narrow_spacing))
        Text(stringResource(R.string.handbook_yagi_145_narrow_example))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_yagi_145_narrow_step_one))
        Text("2. " + stringResource(R.string.handbook_yagi_145_narrow_step_two))
        Text("3. " + stringResource(R.string.handbook_yagi_145_narrow_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_yagi_145_narrow_limits))
        Text(stringResource(R.string.handbook_yagi_145_narrow_practical))
    }
}

@Composable
private fun Yagi145SixHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_yagi_145_six_layout)
        Text(stringResource(R.string.handbook_yagi_145_six_geometry))
        Text(stringResource(R.string.handbook_yagi_145_six_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_yagi_145_six_dimensions))
        Text(stringResource(R.string.handbook_yagi_145_six_spacing))
        Text(stringResource(R.string.handbook_yagi_145_six_example))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_yagi_145_six_step_one))
        Text("2. " + stringResource(R.string.handbook_yagi_145_six_step_two))
        Text("3. " + stringResource(R.string.handbook_yagi_145_six_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_yagi_145_six_limits))
        Text(stringResource(R.string.handbook_yagi_145_six_practical))
    }
}

@Composable
private fun Yagi145NineHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_yagi_145_nine_layout)
        Text(stringResource(R.string.handbook_yagi_145_nine_geometry))
        Text(stringResource(R.string.handbook_yagi_145_nine_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_yagi_145_nine_dimensions))
        Text(stringResource(R.string.handbook_yagi_145_nine_spacing))
        Text(stringResource(R.string.handbook_yagi_145_nine_example))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_yagi_145_nine_step_one))
        Text("2. " + stringResource(R.string.handbook_yagi_145_nine_step_two))
        Text("3. " + stringResource(R.string.handbook_yagi_145_nine_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_yagi_145_nine_limits))
        Text(stringResource(R.string.handbook_yagi_145_nine_practical))
    }
}

@Composable
private fun Yagi70cmFourHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_yagi_70cm_four_layout)
        Text(stringResource(R.string.handbook_yagi_70cm_four_geometry))
        Text(stringResource(R.string.handbook_yagi_70cm_four_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_yagi_70cm_four_dimensions))
        Text(stringResource(R.string.handbook_yagi_70cm_four_spacing))
        Text(stringResource(R.string.handbook_yagi_70cm_four_example))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_yagi_70cm_four_step_one))
        Text("2. " + stringResource(R.string.handbook_yagi_70cm_four_step_two))
        Text("3. " + stringResource(R.string.handbook_yagi_70cm_four_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_yagi_70cm_four_limits))
        Text(stringResource(R.string.handbook_yagi_70cm_four_practical))
    }
}

@Composable
private fun Yagi70cmSixHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_yagi_70cm_six_layout)
        Text(stringResource(R.string.handbook_yagi_70cm_six_geometry))
        Text(stringResource(R.string.handbook_yagi_70cm_six_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_yagi_70cm_six_dimensions))
        Text(stringResource(R.string.handbook_yagi_70cm_six_spacing))
        Text(stringResource(R.string.handbook_yagi_70cm_six_example))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_yagi_70cm_six_step_one))
        Text("2. " + stringResource(R.string.handbook_yagi_70cm_six_step_two))
        Text("3. " + stringResource(R.string.handbook_yagi_70cm_six_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_yagi_70cm_six_limits))
        Text(stringResource(R.string.handbook_yagi_70cm_six_practical))
    }
}

@Composable
private fun YagiDl2rsxHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_yagi_dl2rsx_layout)
        Text(stringResource(R.string.handbook_yagi_dl2rsx_geometry))
        Text(stringResource(R.string.handbook_yagi_dl2rsx_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_yagi_dl2rsx_dimensions))
        Text(stringResource(R.string.handbook_yagi_dl2rsx_spacing))
        Text(stringResource(R.string.handbook_yagi_dl2rsx_example))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_yagi_dl2rsx_step_one))
        Text("2. " + stringResource(R.string.handbook_yagi_dl2rsx_step_two))
        Text("3. " + stringResource(R.string.handbook_yagi_dl2rsx_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_yagi_dl2rsx_limits))
        Text(stringResource(R.string.handbook_yagi_dl2rsx_practical))
    }
}

@Composable
private fun YagiDl6wu2mHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_yagi_dl6wu_2m_layout)
        Text(stringResource(R.string.handbook_yagi_dl6wu_2m_geometry))
        Text(stringResource(R.string.handbook_yagi_dl6wu_2m_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_yagi_dl6wu_2m_dimensions))
        Text(stringResource(R.string.handbook_yagi_dl6wu_2m_spacing))
        Text(stringResource(R.string.handbook_yagi_dl6wu_2m_example))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_yagi_dl6wu_2m_step_one))
        Text("2. " + stringResource(R.string.handbook_yagi_dl6wu_2m_step_two))
        Text("3. " + stringResource(R.string.handbook_yagi_dl6wu_2m_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_yagi_dl6wu_2m_limits))
        Text(stringResource(R.string.handbook_yagi_dl6wu_2m_practical))
    }
}

@Composable
private fun Yagi2mPortableSevenHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_yagi_2m_portable_seven_layout)
        Text(stringResource(R.string.handbook_yagi_2m_portable_seven_geometry))
        HandbookVectorDiagram(R.drawable.handbook_yagi_2m_portable_seven_mount)
        Text(stringResource(R.string.handbook_yagi_2m_portable_seven_mount))
        Text(stringResource(R.string.handbook_yagi_2m_portable_seven_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_yagi_2m_portable_seven_dimensions))
        Text(stringResource(R.string.handbook_yagi_2m_portable_seven_spacing))
        Text(stringResource(R.string.handbook_yagi_2m_portable_seven_example))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_yagi_2m_portable_seven_step_one))
        Text("2. " + stringResource(R.string.handbook_yagi_2m_portable_seven_step_two))
        Text("3. " + stringResource(R.string.handbook_yagi_2m_portable_seven_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_yagi_2m_portable_seven_limits))
        Text(stringResource(R.string.handbook_yagi_2m_portable_seven_practical))
    }
}

@Composable
private fun YagiOk1deHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_yagi_ok1de_layout)
        Text(stringResource(R.string.handbook_yagi_ok1de_geometry))
        HandbookVectorDiagram(R.drawable.handbook_yagi_ok1de_mount)
        Text(stringResource(R.string.handbook_yagi_ok1de_mount))
        Text(stringResource(R.string.handbook_yagi_ok1de_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_yagi_ok1de_dimensions))
        Text(stringResource(R.string.handbook_yagi_ok1de_spacing))
        Text(stringResource(R.string.handbook_yagi_ok1de_example))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_yagi_ok1de_step_one))
        Text("2. " + stringResource(R.string.handbook_yagi_ok1de_step_two))
        Text("3. " + stringResource(R.string.handbook_yagi_ok1de_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_yagi_ok1de_limits))
        Text(stringResource(R.string.handbook_yagi_ok1de_practical))
    }
}

@Composable
private fun YagiDl6wu70cmHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_yagi_dl6wu_70cm_layout)
        Text(stringResource(R.string.handbook_yagi_dl6wu_70cm_geometry))
        HandbookVectorDiagram(R.drawable.handbook_yagi_dl6wu_70cm_mount)
        Text(stringResource(R.string.handbook_yagi_dl6wu_70cm_mount))
        Text(stringResource(R.string.handbook_yagi_dl6wu_70cm_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_yagi_dl6wu_70cm_dimensions))
        Text(stringResource(R.string.handbook_yagi_dl6wu_70cm_spacing))
        Text(stringResource(R.string.handbook_yagi_dl6wu_70cm_example))
        Text(stringResource(R.string.handbook_yagi_dl6wu_70cm_double_reflector))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_yagi_dl6wu_70cm_step_one))
        Text("2. " + stringResource(R.string.handbook_yagi_dl6wu_70cm_step_two))
        Text("3. " + stringResource(R.string.handbook_yagi_dl6wu_70cm_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_yagi_dl6wu_70cm_limits))
        Text(stringResource(R.string.handbook_yagi_dl6wu_70cm_practical))
    }
}

@Composable
private fun Yagi70cmWideHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_yagi_70cm_wide_layout)
        Text(stringResource(R.string.handbook_yagi_70cm_wide_geometry))
        HandbookVectorDiagram(R.drawable.handbook_yagi_70cm_wide_mount)
        Text(stringResource(R.string.handbook_yagi_70cm_wide_mount))
        Text(stringResource(R.string.handbook_yagi_70cm_wide_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_yagi_70cm_wide_dimensions))
        Text(stringResource(R.string.handbook_yagi_70cm_wide_spacing))
        Text(stringResource(R.string.handbook_yagi_70cm_wide_example))
        Text(stringResource(R.string.handbook_yagi_70cm_wide_element_mounting))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_yagi_70cm_wide_step_one))
        Text("2. " + stringResource(R.string.handbook_yagi_70cm_wide_step_two))
        Text("3. " + stringResource(R.string.handbook_yagi_70cm_wide_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_yagi_70cm_wide_limits))
        Text(stringResource(R.string.handbook_yagi_70cm_wide_practical))
    }
}

@Composable
private fun FourBayVhfArrayHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_four_bay_vhf_array_layout)
        Text(stringResource(R.string.handbook_four_bay_vhf_array_geometry))
        Text(stringResource(R.string.handbook_four_bay_vhf_array_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_four_bay_vhf_array_dimensions))
        Text(stringResource(R.string.handbook_four_bay_vhf_array_spacing))
        Text(stringResource(R.string.handbook_four_bay_vhf_array_example))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_four_bay_vhf_array_step_one))
        Text("2. " + stringResource(R.string.handbook_four_bay_vhf_array_step_two))
        Text("3. " + stringResource(R.string.handbook_four_bay_vhf_array_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_four_bay_vhf_array_limits))
        Text(stringResource(R.string.handbook_four_bay_vhf_array_practical))
    }
}

@Composable
private fun FourBayReflectorArrayHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_four_bay_reflector_array_layout)
        Text(stringResource(R.string.handbook_four_bay_reflector_array_geometry))
        HandbookVectorDiagram(R.drawable.handbook_four_bay_reflector_array_mount)
        Text(stringResource(R.string.handbook_four_bay_reflector_array_mount))
        Text(stringResource(R.string.handbook_four_bay_reflector_array_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_four_bay_reflector_array_dimensions))
        Text(stringResource(R.string.handbook_four_bay_reflector_array_spacing))
        Text(stringResource(R.string.handbook_four_bay_reflector_array_example))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_four_bay_reflector_array_step_one))
        Text("2. " + stringResource(R.string.handbook_four_bay_reflector_array_step_two))
        Text("3. " + stringResource(R.string.handbook_four_bay_reflector_array_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_four_bay_reflector_array_limits))
        Text(stringResource(R.string.handbook_four_bay_reflector_array_practical))
    }
}

@Composable
private fun ThreeBayVhfArrayHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_three_bay_vhf_array_layout)
        Text(stringResource(R.string.handbook_three_bay_vhf_array_geometry))
        Text(stringResource(R.string.handbook_three_bay_vhf_array_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_three_bay_vhf_array_dimensions))
        Text(stringResource(R.string.handbook_three_bay_vhf_array_spacing))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_three_bay_vhf_array_step_one))
        Text("2. " + stringResource(R.string.handbook_three_bay_vhf_array_step_two))
        Text("3. " + stringResource(R.string.handbook_three_bay_vhf_array_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_three_bay_vhf_array_limits))
        Text(stringResource(R.string.handbook_three_bay_vhf_array_practical))
    }
}

@Composable
private fun FiveBayVhfArrayHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_five_bay_vhf_array_layout)
        Text(stringResource(R.string.handbook_five_bay_vhf_array_geometry))
        Text(stringResource(R.string.handbook_five_bay_vhf_array_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_five_bay_vhf_array_dimensions))
        Text(stringResource(R.string.handbook_five_bay_vhf_array_spacing))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_five_bay_vhf_array_step_one))
        Text("2. " + stringResource(R.string.handbook_five_bay_vhf_array_step_two))
        Text("3. " + stringResource(R.string.handbook_five_bay_vhf_array_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_five_bay_vhf_array_limits))
        Text(stringResource(R.string.handbook_five_bay_vhf_array_practical))
    }
}

@Composable
private fun SectionedVhfArrayHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_sectioned_vhf_array_layout)
        Text(stringResource(R.string.handbook_sectioned_vhf_array_geometry))
        Text(stringResource(R.string.handbook_sectioned_vhf_array_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_sectioned_vhf_array_dimensions))
        Text(stringResource(R.string.handbook_sectioned_vhf_array_spacing))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_sectioned_vhf_array_step_one))
        Text("2. " + stringResource(R.string.handbook_sectioned_vhf_array_step_two))
        Text("3. " + stringResource(R.string.handbook_sectioned_vhf_array_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_sectioned_vhf_array_limits))
        Text(stringResource(R.string.handbook_sectioned_vhf_array_practical))
    }
}

@Composable
private fun TwelveElementVhfArrayHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_twelve_element_vhf_array_layout)
        Text(stringResource(R.string.handbook_twelve_element_vhf_array_geometry))
        Text(stringResource(R.string.handbook_twelve_element_vhf_array_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_twelve_element_vhf_array_dimensions))
        Text(stringResource(R.string.handbook_twelve_element_vhf_array_spacing))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_twelve_element_vhf_array_step_one))
        Text("2. " + stringResource(R.string.handbook_twelve_element_vhf_array_step_two))
        Text("3. " + stringResource(R.string.handbook_twelve_element_vhf_array_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_twelve_element_vhf_array_limits))
        Text(stringResource(R.string.handbook_twelve_element_vhf_array_practical))
    }
}

@Composable
private fun SixteenElementVhfArrayHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_sixteen_element_vhf_array_layout)
        Text(stringResource(R.string.handbook_sixteen_element_vhf_array_geometry))
        Text(stringResource(R.string.handbook_sixteen_element_vhf_array_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_sixteen_element_vhf_array_dimensions))
        Text(stringResource(R.string.handbook_sixteen_element_vhf_array_spacing))
        Text(stringResource(R.string.handbook_sixteen_element_vhf_array_feed_spacing))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_sixteen_element_vhf_array_step_one))
        Text("2. " + stringResource(R.string.handbook_sixteen_element_vhf_array_step_two))
        Text("3. " + stringResource(R.string.handbook_sixteen_element_vhf_array_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_sixteen_element_vhf_array_limits))
        Text(stringResource(R.string.handbook_sixteen_element_vhf_array_practical))
    }
}

@Composable
private fun TwelveElementUhfArrayHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_twelve_element_uhf_array_layout)
        Text(stringResource(R.string.handbook_twelve_element_uhf_array_geometry))
        Text(stringResource(R.string.handbook_twelve_element_uhf_array_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_twelve_element_uhf_array_dimensions))
        Text(stringResource(R.string.handbook_twelve_element_uhf_array_spacing))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_twelve_element_uhf_array_step_one))
        Text("2. " + stringResource(R.string.handbook_twelve_element_uhf_array_step_two))
        Text("3. " + stringResource(R.string.handbook_twelve_element_uhf_array_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_twelve_element_uhf_array_limits))
        Text(stringResource(R.string.handbook_twelve_element_uhf_array_practical))
    }
}

@Composable
private fun Dl6mhReflectorArrayHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_dl6mh_reflector_array_layout)
        Text(stringResource(R.string.handbook_dl6mh_reflector_array_geometry))
        HandbookVectorDiagram(R.drawable.handbook_dl6mh_reflector_array_connections)
        Text(stringResource(R.string.handbook_dl6mh_reflector_array_connections))
        Text(stringResource(R.string.handbook_dl6mh_reflector_array_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_dl6mh_reflector_array_dimensions))
        Text(stringResource(R.string.handbook_dl6mh_reflector_array_spacing))
        Text(stringResource(R.string.handbook_dl6mh_reflector_array_matching_dimensions))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_dl6mh_reflector_array_step_one))
        Text("2. " + stringResource(R.string.handbook_dl6mh_reflector_array_step_two))
        Text("3. " + stringResource(R.string.handbook_dl6mh_reflector_array_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_dl6mh_reflector_array_limits))
        Text(stringResource(R.string.handbook_dl6mh_reflector_array_practical))
    }
}

@Composable
private fun TldlHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_tldl_layout)
        Text(stringResource(R.string.handbook_tldl_geometry))
        HandbookVectorDiagram(R.drawable.handbook_tldl_connections)
        Text(stringResource(R.string.handbook_tldl_connections))
        Text(stringResource(R.string.handbook_tldl_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_tldl_dimensions))
        Text(stringResource(R.string.handbook_tldl_example))
        Text(stringResource(R.string.handbook_tldl_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_tldl_step_one))
        Text("2. " + stringResource(R.string.handbook_tldl_step_two))
        Text("3. " + stringResource(R.string.handbook_tldl_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_tldl_limits))
        Text(stringResource(R.string.handbook_tldl_practical))
    }
}

@Composable
private fun W5weuHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_w5weu_layout)
        Text(stringResource(R.string.handbook_w5weu_geometry))
        HandbookVectorDiagram(R.drawable.handbook_w5weu_connections)
        Text(stringResource(R.string.handbook_w5weu_connections))
        Text(stringResource(R.string.handbook_w5weu_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_w5weu_dimensions))
        Text(stringResource(R.string.handbook_w5weu_example))
        Text(stringResource(R.string.handbook_w5weu_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_w5weu_step_one))
        Text("2. " + stringResource(R.string.handbook_w5weu_step_two))
        Text("3. " + stringResource(R.string.handbook_w5weu_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_w5weu_limits))
        Text(stringResource(R.string.handbook_w5weu_practical))
    }
}

@Composable
private fun VerticalT2fdHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_vertical_t2fd_layout)
        Text(stringResource(R.string.handbook_vertical_t2fd_geometry))
        Text(stringResource(R.string.handbook_vertical_t2fd_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_vertical_t2fd_dimensions))
        Text(stringResource(R.string.handbook_vertical_t2fd_example))
        Text(stringResource(R.string.handbook_vertical_t2fd_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_vertical_t2fd_step_one))
        Text("2. " + stringResource(R.string.handbook_vertical_t2fd_step_two))
        Text("3. " + stringResource(R.string.handbook_vertical_t2fd_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_vertical_t2fd_limits))
        Text(stringResource(R.string.handbook_vertical_t2fd_practical))
    }
}

@Composable
private fun HalfWaveDdrrHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_half_wave_ddrr_layout)
        Text(stringResource(R.string.handbook_half_wave_ddrr_geometry))
        HandbookVectorDiagram(R.drawable.handbook_half_wave_ddrr_connections)
        Text(stringResource(R.string.handbook_half_wave_ddrr_connections))
        Text(stringResource(R.string.handbook_half_wave_ddrr_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_half_wave_ddrr_dimensions))
        Text(stringResource(R.string.handbook_half_wave_ddrr_example))
        Text(stringResource(R.string.handbook_half_wave_ddrr_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_half_wave_ddrr_step_one))
        Text("2. " + stringResource(R.string.handbook_half_wave_ddrr_step_two))
        Text("3. " + stringResource(R.string.handbook_half_wave_ddrr_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_half_wave_ddrr_limits))
        Text(stringResource(R.string.handbook_half_wave_ddrr_practical))
    }
}

@Composable
private fun W1jfHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_w1jf_layout)
        Text(stringResource(R.string.handbook_w1jf_geometry))
        Text(stringResource(R.string.handbook_w1jf_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_w1jf_dimensions))
        Text(stringResource(R.string.handbook_w1jf_example))
        Text(stringResource(R.string.handbook_w1jf_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_w1jf_step_one))
        Text("2. " + stringResource(R.string.handbook_w1jf_step_two))
        Text("3. " + stringResource(R.string.handbook_w1jf_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_w1jf_limits))
        Text(stringResource(R.string.handbook_w1jf_practical))
    }
}

@Composable
private fun Dk9fnHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_dk9fn_layout)
        Text(stringResource(R.string.handbook_dk9fn_geometry))
        HandbookVectorDiagram(R.drawable.handbook_dk9fn_connections)
        Text(stringResource(R.string.handbook_dk9fn_connections))
        Text(stringResource(R.string.handbook_dk9fn_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_dk9fn_dimensions))
        Text(stringResource(R.string.handbook_dk9fn_example))
        Text(stringResource(R.string.handbook_dk9fn_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_dk9fn_step_one))
        Text("2. " + stringResource(R.string.handbook_dk9fn_step_two))
        Text("3. " + stringResource(R.string.handbook_dk9fn_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_dk9fn_limits))
        Text(stringResource(R.string.handbook_dk9fn_practical))
    }
}

@Composable
private fun TrapVerticalHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_trap_vertical_layout)
        Text(stringResource(R.string.handbook_trap_vertical_geometry))
        Text(stringResource(R.string.handbook_trap_vertical_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_trap_vertical_dimensions))
        Text(stringResource(R.string.handbook_trap_vertical_example))
        Text(stringResource(R.string.handbook_trap_vertical_adjustment))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_trap_vertical_step_one))
        Text("2. " + stringResource(R.string.handbook_trap_vertical_step_two))
        Text("3. " + stringResource(R.string.handbook_trap_vertical_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_trap_vertical_limits))
        Text(stringResource(R.string.handbook_trap_vertical_practical))
    }
}

@Composable
private fun W4kfcDualBandYagiHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_w4kfc_dual_band_yagi_layout)
        Text(stringResource(R.string.handbook_w4kfc_dual_band_yagi_geometry))
        HandbookVectorDiagram(R.drawable.handbook_w4kfc_dual_band_yagi_connections)
        Text(stringResource(R.string.handbook_w4kfc_dual_band_yagi_connections))
        Text(stringResource(R.string.handbook_w4kfc_dual_band_yagi_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_w4kfc_dual_band_yagi_dimensions))
        Text(stringResource(R.string.handbook_w4kfc_dual_band_yagi_example))
        Text(stringResource(R.string.handbook_w4kfc_dual_band_yagi_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_w4kfc_dual_band_yagi_step_one))
        Text("2. " + stringResource(R.string.handbook_w4kfc_dual_band_yagi_step_two))
        Text("3. " + stringResource(R.string.handbook_w4kfc_dual_band_yagi_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_w4kfc_dual_band_yagi_limits))
        Text(stringResource(R.string.handbook_w4kfc_dual_band_yagi_practical))
    }
}

@Composable
private fun WindowQuadHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_window_quad_layout)
        Text(stringResource(R.string.handbook_window_quad_geometry))
        HandbookVectorDiagram(R.drawable.handbook_window_quad_connections)
        Text(stringResource(R.string.handbook_window_quad_connections))
        Text(stringResource(R.string.handbook_window_quad_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_window_quad_dimensions))
        Text(stringResource(R.string.handbook_window_quad_example))
        Text(stringResource(R.string.handbook_window_quad_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_window_quad_step_one))
        Text("2. " + stringResource(R.string.handbook_window_quad_step_two))
        Text("3. " + stringResource(R.string.handbook_window_quad_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_window_quad_limits))
        Text(stringResource(R.string.handbook_window_quad_practical))
    }
}

@Composable
private fun DirectionalVhfRingHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_directional_vhf_ring_layout)
        Text(stringResource(R.string.handbook_directional_vhf_ring_geometry))
        HandbookVectorDiagram(R.drawable.handbook_directional_vhf_ring_connections)
        Text(stringResource(R.string.handbook_directional_vhf_ring_connections))
        Text(stringResource(R.string.handbook_directional_vhf_ring_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_directional_vhf_ring_dimensions))
        Text(stringResource(R.string.handbook_directional_vhf_ring_example))
        Text(stringResource(R.string.handbook_directional_vhf_ring_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_directional_vhf_ring_step_one))
        Text("2. " + stringResource(R.string.handbook_directional_vhf_ring_step_two))
        Text("3. " + stringResource(R.string.handbook_directional_vhf_ring_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_directional_vhf_ring_limits))
        Text(stringResource(R.string.handbook_directional_vhf_ring_practical))
    }
}

@Composable
private fun XQuadHandbookDetails() {
    HandbookSection(R.string.handbook_layout) {
        HandbookVectorDiagram(R.drawable.handbook_x_quad_layout)
        Text(stringResource(R.string.handbook_x_quad_geometry))
        HandbookVectorDiagram(R.drawable.handbook_x_quad_connections)
        Text(stringResource(R.string.handbook_x_quad_connections))
        Text(stringResource(R.string.handbook_x_quad_feed))
    }
    HandbookSection(R.string.handbook_dimensions) {
        Text(stringResource(R.string.handbook_x_quad_dimensions))
        Text(stringResource(R.string.handbook_x_quad_example))
        Text(stringResource(R.string.handbook_x_quad_results))
    }
    HandbookSection(R.string.handbook_assembly) {
        Text("1. " + stringResource(R.string.handbook_x_quad_step_one))
        Text("2. " + stringResource(R.string.handbook_x_quad_step_two))
        Text("3. " + stringResource(R.string.handbook_x_quad_step_three))
    }
    HandbookSection(R.string.handbook_limits) {
        Text(stringResource(R.string.handbook_x_quad_limits))
        Text(stringResource(R.string.handbook_x_quad_practical))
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
