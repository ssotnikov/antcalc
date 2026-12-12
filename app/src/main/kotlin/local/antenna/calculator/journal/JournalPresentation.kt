package local.antenna.calculator.journal

import android.content.Context
import local.antenna.calculator.core.layout.YagiMatchingCable
import local.antenna.calculator.core.Hb9cvAerial
import local.antenna.calculator.ui.HB9CV_AERIAL_CAPACITANCE
import local.antenna.calculator.ui.HB9CV_AERIAL_WAVE
import local.antenna.calculator.ui.HB9CV_ROTHAMMEL_MODEL
import local.antenna.calculator.ui.Hb9cvSource
import local.antenna.calculator.ui.CantennaDesign
import local.antenna.calculator.ui.CantennaSource
import local.antenna.calculator.ui.CantennaText
import local.antenna.calculator.ui.HALO_CB_MODEL
import local.antenna.calculator.ui.TRAP_DIPOLE_MODEL
import local.antenna.calculator.ui.COAX_DIPOLE_MODEL
import local.antenna.calculator.core.layout.YagiScaling
import local.antenna.calculator.ui.YAGI_SCALING_URL
import local.antenna.calculator.ui.YAGI_SCALING_BOOK
import local.antenna.calculator.ui.scalingLabel
import local.antenna.calculator.ui.trapMetricLabel
import local.antenna.calculator.ui.trapMetricDisplay
import local.antenna.calculator.ui.HaloGammaField
import local.antenna.calculator.ui.haloMetricLabel
import local.antenna.calculator.ui.hb9cvAerialLength
import local.antenna.calculator.ui.hb9cvAerialNumber
import local.antenna.calculator.ui.YagiProfile
import local.antenna.calculator.ui.label
import local.antenna.calculator.ui.yagiElementLabelOrNull
import local.antenna.calculator.ui.yagiLength
import local.antenna.calculator.ui.FrequencyNumberFormat
import local.antenna.calculator.ui.labelResource
import local.antenna.calculator.ui.formatLength
import local.antenna.calculator.core.units.LengthUnit
import java.text.NumberFormat
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import local.antenna.calculator.R
import local.antenna.calculator.core.layout.LoopFeed
import local.antenna.calculator.core.layout.LoopModel
import local.antenna.calculator.core.layout.LoopShape
import local.antenna.calculator.ui.loopLabel
import local.antenna.calculator.core.journal.*
import local.antenna.calculator.ui.SlimJimProfile
import local.antenna.calculator.ui.MoxonDimension
import local.antenna.calculator.ui.MoxonProfile
import local.antenna.calculator.ui.moxonProfiles
import local.antenna.calculator.ui.moxonStockLabel
import local.antenna.calculator.ui.Ok1ikeJPoleModel
import local.antenna.calculator.ui.ok1ikeRows
import local.antenna.calculator.core.layout.MoxonEstimate
import local.antenna.calculator.ui.connectionText
import local.antenna.calculator.core.trimming.AntennaType

internal fun AntennaType.journalLabel(): Int = when (this) {
    AntennaType.MONOPOLE -> R.string.monopole
    AntennaType.SYMMETRIC_DIPOLE -> R.string.dipole
    AntennaType.SLIM_JIM -> R.string.slim_jim_title
    AntennaType.MOXON -> R.string.moxon_title
    AntennaType.HB9CV -> R.string.hb9cv_title
    AntennaType.CANTENNA -> R.string.cantenna_title
    AntennaType.HALO_CB -> R.string.halo_title
    AntennaType.TRAP_DIPOLE -> R.string.trap_title
    AntennaType.COAX_DIPOLE -> R.string.coax_guide_title
    AntennaType.YAGI -> R.string.yagi_title
    AntennaType.J_POLE -> R.string.jpole_title
    AntennaType.FULL_WAVE_LOOP -> R.string.loop_title
}

internal fun MeasurementPoint.journalLabel(): Int = when (this) {
    MeasurementPoint.FEED_POINT -> R.string.journal_point_feed
    MeasurementPoint.TRANSCEIVER -> R.string.journal_point_radio
    MeasurementPoint.UNSPECIFIED -> R.string.journal_point_unknown
}

internal fun JournalProblem.label(): Int = when (this) {
    JournalProblem.INVALID -> R.string.journal_problem_invalid
    JournalProblem.UNSUPPORTED -> R.string.journal_problem_unsupported
    JournalProblem.LIMIT -> R.string.journal_problem_limit
    JournalProblem.READ -> R.string.journal_problem_read
    JournalProblem.WRITE -> R.string.journal_problem_write
    JournalProblem.MISSING -> R.string.journal_problem_missing
}

internal data class JournalSnapshotFields(
    val model: Pair<String, String>,
    val inputs: List<Pair<String, String>>,
    val outputs: List<Pair<String, String>>,
    val metadata: List<Pair<String, String>>,
)

internal class JournalPresentation(private val context: Context) {
    private val locale = context.resources.configuration.locales[0]
    private val frequencies = FrequencyNumberFormat(locale)
    private fun text(id: Int): String = context.getString(id)

    fun date(value: OffsetDateTime): String =
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).withLocale(locale).format(value) + " (UTC" +
            (if (value.offset.totalSeconds == 0) "+00:00" else value.offset.id) + ")"

    fun number(value: Number, digits: Int = 9): String = NumberFormat.getNumberInstance(locale).apply {
        isGroupingUsed = false
        maximumFractionDigits = digits
    }.format(value)

    fun frequency(hertz: Number): String = context.getString(R.string.value_unit, frequencies.megahertz(hertz), text(R.string.mhz))
    fun length(nanometers: Long): String = formatLength(context, nanometers / 1e9, LengthUnit.CENTIMETERS)
    private fun withUnit(value: Number, unit: Int) = context.getString(R.string.value_unit, number(value), text(unit))

    fun formatFields(details: List<Pair<String, String>>): String =
        details.joinToString("\n") { (label, value) -> context.getString(R.string.label_value, label, value) }

    fun projectDetails(p: AntennaProject, includeNote: Boolean = true): List<Pair<String, String>> = buildList {
        add(text(R.string.antenna_type) to text(p.antennaType.journalLabel()))
        p.target?.let { add(text(R.string.target_frequency) to frequency(it.hertz)) }
        p.initialLength?.let { add(text(R.string.journal_length) to length(it.nanometers)) }
        if (p.installation.isNotBlank()) add(text(R.string.journal_installation) to p.installation)
        if (p.feedline.isNotBlank()) add(text(R.string.journal_feedline) to p.feedline)
        if (includeNote && p.note.isNotBlank()) add(text(R.string.journal_note) to p.note)
    }

    fun recordDetails(r: JournalRecord): List<Pair<String, String>> = buildList {
        addAll(recordFacts(r))
        r.calculation?.let { addAll(snapshotDetails(it, r.antennaType)) }
        recordNote(r)?.let(::add)
    }

    fun recordFacts(r: JournalRecord): List<Pair<String, String>> = buildList {
        add(text(R.string.journal_date) to date(r.time))
        add(text(R.string.antenna_type) to text(r.antennaType.journalLabel()))
        if (r.installation.isNotBlank()) add(text(R.string.journal_installation) to r.installation)
        if (r.feedline.isNotBlank()) add(text(R.string.journal_feedline) to r.feedline)
        r.measurement?.let { m ->
            add(text(R.string.journal_point) to text(m.point.journalLabel()))
            m.length?.let { add(text(R.string.journal_length) to length(it.nanometers)) }
            m.resonance?.let { add(text(R.string.measured_frequency) to frequency(it.hertz)) }
            m.testFrequency?.let { add(text(R.string.journal_test_frequency_label) to frequency(it.hertz)) }
            m.swr?.let { add(text(R.string.matching_swr) to number(it)) }
            m.referenceOhms?.let { add(text(R.string.journal_reference) to withUnit(it, R.string.journal_ohms)) }
            m.resistanceOhms?.let { add(text(R.string.journal_r_label) to withUnit(it, R.string.journal_ohms)) }
            m.reactanceOhms?.let { add(text(R.string.journal_x_label) to withUnit(it, R.string.journal_ohms)) }
        }
    }

    fun recordNote(r: JournalRecord): Pair<String, String>? =
        r.note.takeIf { it.isNotBlank() }?.let { text(R.string.journal_note) to it }

    fun snapshotDetails(s: CalculationSnapshot, type: AntennaType): List<Pair<String, String>> =
        snapshotFields(s, type).let { fields ->
            listOf(fields.model) +
                fields.inputs.map { (label, value) -> "${text(R.string.journal_calculation_input)}$CALCULATION_LABEL_SEPARATOR$label" to value } +
                fields.outputs.map { (label, value) -> "${text(R.string.journal_calculation_output)}$CALCULATION_LABEL_SEPARATOR$label" to value } +
                fields.metadata
        }

    fun snapshotFields(s: CalculationSnapshot, type: AntennaType): JournalSnapshotFields {
        val profile = SlimJimProfile.entries.firstOrNull { it.model == s.model && it.revision == s.revision }
        val yagi = YagiProfile.entries.firstOrNull { it.design.model == s.model }
        val moxon = moxonProfiles.firstOrNull { it.id == s.model && it.revision == s.revision }
        val cantenna = CantennaDesign.entries.firstOrNull { it.model == s.model && s.revision == 1 }
        val cantennaText = CantennaText(context.resources).takeIf { s.model.startsWith("cantenna_") }
        val label = profile?.let { text(it.title) } ?: when (s.model) {
            "sizing" -> text(R.string.journal_sizing_model)
            "trimming" -> text(R.string.journal_trim_model)
            "ground_plane" -> text(R.string.ground_plane_title)
            "yagi_r3udk" -> text(R.string.yagi_record_model)
            "j_pole" -> text(R.string.jpole_title)
            Ok1ikeJPoleModel -> text(R.string.jpole_ok1ike_profile)
            "full_wave_loop" -> text(R.string.loop_title)
            "inverted_v" -> text(R.string.inverted_v_title)
            MoxonEstimate.MODEL -> text(R.string.moxon_estimate)
            Hb9cvAerial.MODEL -> text(R.string.hb9cv_aerial_name)
            HB9CV_ROTHAMMEL_MODEL -> text(R.string.model_hb9cv_name)
            "cantenna_calculated" -> text(R.string.cantenna_title)
            HALO_CB_MODEL -> text(R.string.halo_estimate)
            TRAP_DIPOLE_MODEL -> text(R.string.trap_title)
            COAX_DIPOLE_MODEL -> text(R.string.coax_guide_title)
            YagiScaling.MODEL -> text(R.string.ys_title)
            "cantenna_mit", "cantenna_ve4ma", "cantenna_flare" -> cantenna?.let { text(it.title) } ?: s.model
            else -> yagi?.label ?: moxon?.name ?: if (s.model.startsWith("hb9cv_")) text(R.string.hb9cv_title) else s.model
        }
        val model = text(R.string.journal_calculation) to context.getString(R.string.journal_model, label, s.revision)
        val aerialMhz = if (s.model == Hb9cvAerial.MODEL) {
            s.inputs.firstOrNull { it.key == "frequency" && it.unit == SnapshotUnit.HERTZ }?.value?.div(1e6)
        } else null
        fun fieldLabel(key: String): String? {
            if (yagi == YagiProfile.NT1K && key == "frequency") return text(R.string.yagi_nt1k_measure_frequency)
            if (yagi?.dualPlane == true) return yagiMetricLabel(key, dualPlane = true)
            if (s.model == COAX_DIPOLE_MODEL) {
                val labelResource = when (key) {
                    "second_frequency" -> R.string.coax_guide_second_band
                    "tip_length" -> R.string.coax_guide_tip_length
                    "unshielded_length" -> R.string.coax_guide_unshielded
                    "shielded_length" -> R.string.coax_guide_shielded
                    "upper_turns" -> R.string.coax_guide_upper_turns
                    "lower_turns" -> R.string.coax_guide_lower_turns
                    "former_diameter" -> R.string.coax_guide_former_diameter
                    "former_length" -> R.string.coax_guide_former_length
                    else -> return null
                }
                return text(labelResource)
            }
            if (s.model != YagiScaling.MODEL) return null
            val simple = when (key) {
                "ys_source" -> R.string.ys_source_hz
                "frequency" -> R.string.ys_target_hz
                "ys_mode" -> R.string.ys_mode
                "ys_geometry" -> R.string.ys_geometry
                "ys_unit" -> R.string.ys_unit
                "ys_gap" -> R.string.ys_gap
                "ys_factor" -> R.string.ys_scale_name
                "ys_nec_version" -> R.string.opennec_version
                else -> null
            }
            if (simple != null) return text(simple)
            val index = key.substringAfterLast('_').toIntOrNull() ?: return null
            val element = when (index) {
                1 -> text(R.string.ys_reflector)
                2 -> text(R.string.ys_driven)
                else -> context.getString(R.string.ys_director, index - 2)
            }
            val field = when (key.substringBeforeLast('_')) {
                "ys_pos" -> R.string.ys_position
                "ys_len" -> R.string.ys_length
                "ys_dia" -> R.string.ys_d
                "ys_analytic_len" -> R.string.opennec_analytic_length
                else -> return null
            }
            return "$element · ${text(field)}"
        }
        fun render(metric: SnapshotValue): String {
            if (s.model == YagiScaling.MODEL) {
                if (metric.key == "ys_nec_version") return local.antenna.calculator.nec.necVersion(metric.value.toInt())
                if (metric.key == "ys_mode") YagiScaling.Mode.entries.firstOrNull { it.ordinal.toDouble() == metric.value }
                    ?.let { return text(it.scalingLabel()) }
                if (metric.key == "ys_geometry") YagiScaling.Geometry.entries.firstOrNull { it.ordinal.toDouble() == metric.value }
                    ?.let { return text(it.scalingLabel()) }
                if (metric.key == "ys_unit") local.antenna.calculator.core.units.LengthUnit.entries
                    .firstOrNull { it.ordinal.toDouble() == metric.value }?.let { return text(it.labelResource()) }
                if (metric.unit == SnapshotUnit.METERS) return CantennaText(context.resources).mm(metric.value)
            }
            if (s.model == TRAP_DIPOLE_MODEL) {
                trapMetricDisplay(context.resources, metric, ::trapNumberFormat)?.let { return it }
            }
            if (s.model == HALO_CB_MODEL) {
                if (metric.key == "halo_shape") return when (metric.value) {
                    1.0 -> text(R.string.halo_round)
                    2.0 -> text(R.string.halo_square)
                    else -> metricValue(metric)
                }
                if (metric.unit == SnapshotUnit.METERS &&
                    (metric.key == "halo_gap" || HaloGammaField.entries.any { it.key == metric.key })) {
                    return CantennaText(context.resources).mm(metric.value)
                }
            }
            if (cantennaText != null) {
                if (metric.key == "cantenna_objective") return text(if (metric.value == 1.0) R.string.cantenna_gain else R.string.cantenna_noise)
                if (metric.unit == SnapshotUnit.METERS) return cantennaText.mm(metric.value)
            }
            if (s.model == COAX_DIPOLE_MODEL && metric.unit == SnapshotUnit.METERS) {
                return CantennaText(context.resources).mm(metric.value)
            }
            return metricValue(metric, aerialMhz)
        }
        val inputs = s.inputs.map { metric -> (fieldLabel(metric.key) ?: metricLabel(metric.key, type)) to render(metric) }
        val outputs = s.outputsForAntenna(type).map { metric ->
            val ok1ikeLabel = if (s.model == Ok1ikeJPoleModel) {
                ok1ikeRows.firstOrNull { it.first == metric.key }?.second
            } else null
            val metricName = ok1ikeLabel?.let(::text) ?: fieldLabel(metric.key) ?: metricLabel(metric.key, type, moxon)
            metricName to render(metric)
        }
        val metadata = snapshotMetadata(s, cantennaText, cantenna, profile)
        return JournalSnapshotFields(model, inputs, outputs, metadata)
    }

    private fun snapshotMetadata(
        s: CalculationSnapshot, cantennaText: CantennaText?, cantenna: CantennaDesign?, profile: SlimJimProfile?,
    ): List<Pair<String, String>> = buildList {
        if (s.model == YagiScaling.MODEL) {
            add(text(R.string.ys_article) to YAGI_SCALING_URL)
            if (s.inputs.firstOrNull { it.key == "ys_mode" }?.value in setOf(1.0, 2.0))
                add(text(R.string.ys_book) to YAGI_SCALING_BOOK)
        }
        if (cantennaText != null) add(text(R.string.cantenna_reference) to (cantenna?.source ?: CantennaSource.CHANGPUAK).url)
        if (s.model == Hb9cvAerial.MODEL) {
            add(text(R.string.hb9cv_source) to Hb9cvSource.AERIAL.url)
        }
        if (s.model == HB9CV_ROTHAMMEL_MODEL) {
            add(text(R.string.hb9cv_source) to Hb9cvSource.ROTH_2M.url)
        }
        if (profile != null) {
            add(text(R.string.slim_jim_construction) to text(profile.material))
            add(text(R.string.slim_jim_diagram) to text(profile.connectionText()))
            add(text(R.string.slim_jim_sizes) to text(profile.explanation))
            add(text(R.string.slim_jim_source) to text(profile.sourceUrl))
        }
        for (warning in s.warnings) {
            val message = when (warning) {
                "YAGI_PARTIAL_CUT_LIST" -> text(R.string.yagi_partial_cut_list)
                "LARGE_FREQUENCY_CHANGE" -> text(R.string.large_change_note)
                "RESULT_OUTSIDE_INPUT_LENGTH_RANGE" -> text(R.string.outside_length_note)
                "LENGTH_DIFFERS_FROM_MODEL" -> text(R.string.trimming_model_warning)
                "RADIALS_TOUCH_GROUND" -> text(R.string.ground_plane_contact)
                "ENDS_TOUCH_GROUND" -> text(R.string.inverted_v_ground_contact)
                "CANTENNA_BELOW" -> text(R.string.cantenna_below)
                "CANTENNA_HIGHER" -> text(R.string.cantenna_higher)
                "CANTENNA_BAND" -> text(R.string.cantenna_misses)
                "CANTENNA_SHORT" -> text(R.string.cantenna_short)
                "CANTENNA_CONTACT" -> text(R.string.cantenna_contact_long)
                "CANTENNA_TOLERANCE" -> text(R.string.cantenna_offset_loss)
                else -> warning
            }
            add(text(R.string.approximate) to message)
        }
    }

    fun changes(c: JournalComparison): List<Pair<String, String>> = buildList {
        c.resonanceDeltaHz?.let { add(text(R.string.measured_frequency) to change(it.toDouble(), frequency(it))) }
        c.lengthDeltaNm?.let {
            val formatted = if (it != 0L && kotlin.math.abs(it) < 10_000_000L)
                withUnit(it / 1e6, R.string.mm) else length(it)
            add(text(R.string.journal_length) to change(it.toDouble(), formatted))
        }
        c.swrDelta?.let { add(text(R.string.matching_swr) to change(it, number(it))) }
    }

    fun change(value: Double, formatted: String): String = if (value == 0.0) {
        "(${text(R.string.journal_compare_unchanged)})"
    } else {
        "(${if (value > 0) "+" else "−"}${formatted.removePrefix("-").removePrefix("−")})"
    }

    private fun trapNumberFormat(value: Double, digits: Int): String =
        java.text.NumberFormat.getNumberInstance(context.resources.configuration.locales[0]).apply {
            maximumFractionDigits = digits
            isGroupingUsed = false
        }.format(value)

    private fun metricLabel(key: String, type: AntennaType, moxon: MoxonProfile? = null): String =
        if (key.startsWith("trap_")) trapMetricLabel(context.resources, key) else haloMetricLabel(key)?.let(::text) ?: when (key) {
        "frequency" -> text(R.string.frequency)
        "cantenna_te11" -> "TE₁₁"
        "cantenna_tm01" -> "TM₀₁"
        "cantenna_focal", "cantenna_objective" -> "f/D"
        "cantenna_offset_min" -> "${text(R.string.cantenna_offset_range)} · min"
        "cantenna_offset_max" -> "${text(R.string.cantenna_offset_range)} · max"
        "cantenna_low" -> text(R.string.cantenna_low)
        "cantenna_high" -> text(R.string.cantenna_high)
        "cantenna_diameter" -> text(R.string.cantenna_diameter)
        "cantenna_depth" -> text(R.string.cantenna_depth)
        "cantenna_tolerance" -> text(R.string.cantenna_tolerance)
        "cantenna_contact" -> text(R.string.cantenna_contact)
        "cantenna_probe_d" -> text(R.string.cantenna_probe_d)
        "cantenna_mouth" -> text(R.string.cantenna_mouth)
        "cantenna_throat" -> text(R.string.cantenna_throat)
        "cantenna_flare_l" -> text(R.string.cantenna_flare_l)
        "cantenna_seam" -> text(R.string.cantenna_seam)
        "cantenna_wave" -> text(R.string.cantenna_wave)
        "cantenna_guide" -> text(R.string.cantenna_guide)
        "cantenna_low_margin" -> text(R.string.cantenna_low_margin)
        "cantenna_high_margin" -> text(R.string.cantenna_high_margin)
        "cantenna_probe" -> text(R.string.cantenna_probe)
        "cantenna_offset" -> text(R.string.cantenna_offset)
        "cantenna_suggest" -> text(R.string.cantenna_suggest)
        "cantenna_clearance" -> text(R.string.cantenna_clearance)
        "cantenna_added" -> text(R.string.cantenna_added)
        "cantenna_ring_d" -> text(R.string.cantenna_ring_d)
        "cantenna_ring_l" -> text(R.string.cantenna_ring_l)
        "cantenna_ring_p" -> text(R.string.cantenna_ring_p)
        "cantenna_pin_h" -> text(R.string.cantenna_pin_h)
        "cantenna_pin_spacing" -> text(R.string.cantenna_pin_spacing)
        "cantenna_slant" -> text(R.string.cantenna_slant)
        "cantenna_inner" -> text(R.string.cantenna_inner)
        "cantenna_outer" -> text(R.string.cantenna_outer)
        "cantenna_angle" -> text(R.string.cantenna_angle)
        HB9CV_AERIAL_WAVE -> text(R.string.hb9cv_aerial_wavelength)
        HB9CV_AERIAL_CAPACITANCE -> text(R.string.hb9cv_aerial_capacitance)
        "hb9cv_aerial_position_rear" -> text(R.string.hb9cv_aerial_position_rear)
        "hb9cv_aerial_position_front" -> text(R.string.hb9cv_aerial_position_front)
        "hb9cv_adjusted_capacitance" -> text(R.string.model_hb9cv_adjusted_capacitance)
        "hb9cv_r" -> "R"
        "hb9cv_s" -> "S"
        "hb9cv_spacing" -> "A"
        "hb9cv_rtap" -> "RS"
        "hb9cv_stap" -> "SS"
        "hb9cv_gap" -> "h"
        "hb9cv_boom" -> text(R.string.hb9cv_boom)
        "hb9cv_position_r" -> text(R.string.hb9cv_position_r)
        "hb9cv_position_s" -> text(R.string.hb9cv_position_s)
        "hb9cv_branch_r", "hb9cv_rear_cable" -> text(R.string.hb9cv_branch_r)
        "hb9cv_branch_s", "hb9cv_front_cable" -> text(R.string.hb9cv_branch_s)
        "hb9cv_rear" -> text(R.string.hb9cv_rear)
        "hb9cv_front" -> text(R.string.hb9cv_front)
        "hb9cv_boom_width" -> text(R.string.hb9cv_boom_width)
        "hb9cv_tip" -> text(R.string.hb9cv_tip)
        "hb9cv_center" -> text(R.string.hb9cv_center)
        "hb9cv_center_cut" -> text(R.string.hb9cv_center_pair)
        "hb9cv_overlap" -> text(R.string.hb9cv_overlap)
        "hb9cv_cut_r" -> text(R.string.hb9cv_cut_r)
        "hb9cv_cut_s" -> text(R.string.hb9cv_cut_s)
        "hb9cv_vf" -> "VF"
        "hb9cv_allowance" -> text(R.string.hb9cv_allowance)
        "hb9cv_hinge_r" -> text(R.string.hb9cv_hinge_r)
        "hb9cv_hinge_s" -> text(R.string.hb9cv_hinge_s)
        "hb9cv_hinge_margin" -> text(R.string.hb9cv_hinge_margin)
        "hb9cv_line", "hb9cv_line_length" -> text(R.string.hb9cv_jo_line)
        "hb9cv_u5_inner" -> text(R.string.hb9cv_u5_inner)
        "hb9cv_u5_outer" -> text(R.string.hb9cv_u5_outer)
        "hb9cv_strip_r" -> "R · ${text(R.string.hb9cv_cut_r)}"
        "hb9cv_strip_s" -> "S · ${text(R.string.hb9cv_cut_s)}"
        "moxon_band" -> text(R.string.moxon_band)
        "moxon_diameter" -> text(R.string.moxon_diameter)
        "moxon_allowance" -> text(R.string.moxon_allowance)
        "moxon_unit" -> text(R.string.loop_output_unit)
        "moxon_second_frequency" -> text(R.string.moxon_second_frequency)
        "factor" -> text(R.string.factor)
        "target" -> text(R.string.target_frequency)
        "resonance" -> text(R.string.measured_frequency)
        "length" -> text(R.string.journal_length)
        "wavelength" -> text(R.string.wavelength)
        "ideal_quarter" -> text(if (type == AntennaType.MONOPOLE) R.string.journal_ideal_quarter_monopole else R.string.journal_ideal_quarter_arm)
        "ideal_half" -> text(R.string.ideal_half)
        "ideal_five_eighths" -> text(R.string.ideal_five_eighths)
        "monopole_length" -> text(R.string.radiator_length)
        "dipole_total" -> text(R.string.dipole_total)
        "dipole_arm" -> text(R.string.dipole_arm)
        "new_length" -> text(if (type == AntennaType.MONOPOLE) R.string.new_length else R.string.new_total)
        "new_arm" -> text(R.string.new_arm)
        "adjustment" -> text(R.string.adjustment)
        "arm_adjustment" -> text(R.string.arm_adjustment)
        "loop_shape" -> text(R.string.loop_shape)
        "loop_model" -> text(R.string.loop_model)
        "loop_feed" -> text(R.string.loop_feed)
        "loop_factor" -> text(R.string.loop_factor)
        "loop_frequency" -> text(R.string.loop_calculated_frequency)
        "slim_jim_height" -> text(R.string.slim_jim_height)
        "slim_jim_stub" -> text(R.string.slim_jim_stub)
        "slim_jim_return" -> text(R.string.slim_jim_return)
        "slim_jim_gap" -> text(R.string.slim_jim_gap)
        "slim_jim_spacing" -> text(R.string.slim_jim_spacing)
        "slim_jim_tap" -> text(R.string.slim_jim_tap)
        "slim_jim_line_stock" -> text(R.string.slim_jim_line_stock)
        "slim_jim_gap_start" -> text(R.string.slim_jim_gap_start)
        "slim_jim_gap_end" -> text(R.string.slim_jim_gap_end)
        "slim_jim_slimtenna_height" -> text(R.string.slim_jim_slimtenna_height)
        "slim_jim_separate_stub" -> text(R.string.slim_jim_separate_stub)
        "slim_jim_stub_vf" -> text(R.string.slim_jim_stub_vf)
        "slim_jim_wire_stock" -> text(R.string.slim_jim_wire_stock)
        "jpole_long" -> text(R.string.jpole_long)
        "jpole_stub" -> text(R.string.jpole_stub)
        "jpole_radiator" -> text(R.string.jpole_radiator)
        "jpole_spacing" -> text(R.string.jpole_spacing)
        "jpole_tap" -> text(R.string.jpole_tap)
        "jpole_coax_min" -> text(R.string.jpole_ok1ike_coax)
        "loop_perimeter" -> text(R.string.loop_perimeter)
        "loop_side" -> text(R.string.loop_side)
        "loop_width" -> text(R.string.loop_width)
        "loop_height" -> text(R.string.loop_height)
        "gp_base" -> text(R.string.ground_plane_height)
        "gp_slope" -> text(R.string.ground_plane_angle)
        "gp_whip_factor" -> text(R.string.ground_plane_whip_factor)
        "gp_radial_factor" -> text(R.string.ground_plane_radial_factor)
        "gp_whip" -> text(R.string.ground_plane_whip)
        "gp_radial" -> text(R.string.ground_plane_radial)
        "gp_radius" -> text(R.string.ground_plane_radius)
        "gp_diameter" -> text(R.string.ground_plane_diameter)
        "gp_drop" -> text(R.string.ground_plane_drop)
        "gp_end_height" -> text(R.string.ground_plane_end_height)
        "gp_tip" -> text(R.string.ground_plane_tip)
        "gp_wire" -> text(R.string.ground_plane_wire)
        "apex_height" -> text(R.string.inverted_v_height)
        "included_angle" -> text(R.string.inverted_v_angle)
        "end_span" -> text(R.string.inverted_v_span)
        "end_height" -> text(R.string.inverted_v_end_height)
        "yagi_unit" -> text(R.string.yagi_record_unit)
        "yagi_allowance" -> text(R.string.yagi_allowance)
        "yagi_rear" -> text(R.string.yagi_rear)
        "yagi_front" -> text(R.string.yagi_front)
        "yagi_span" -> text(R.string.yagi_span)
        "yagi_boom" -> text(R.string.yagi_boom)
        "yagi_driven_gap" -> text(R.string.yagi_driven_gap)
        "yagi_driven_half_blank" -> text(R.string.yagi_driven_two_halves)
        "yagi_driven_bend" -> text(R.string.yagi_bend)
        "yagi_driven_setback" -> text(R.string.yagi_setback)
        "yagi_hdriven_gap" -> "${text(R.string.yagi_horizontal_plane)} · ${text(R.string.yagi_driven_gap)}"
        "yagi_vdriven_gap" -> "${text(R.string.yagi_vertical_plane)} · ${text(R.string.yagi_driven_gap)}"
        "yagi_hdriven_half_blank" -> "${text(R.string.yagi_horizontal_plane)} · ${text(R.string.yagi_driven_two_halves)}"
        "yagi_vdriven_half_blank" -> "${text(R.string.yagi_vertical_plane)} · ${text(R.string.yagi_driven_two_halves)}"
        "yagi_hdriven_bend" -> "${text(R.string.yagi_horizontal_plane)} · ${text(R.string.yagi_bend)}"
        "yagi_vdriven_bend" -> "${text(R.string.yagi_vertical_plane)} · ${text(R.string.yagi_bend)}"
        "yagi_hdriven_setback" -> "${text(R.string.yagi_horizontal_plane)} · ${text(R.string.yagi_setback)}"
        "yagi_vdriven_setback" -> "${text(R.string.yagi_vertical_plane)} · ${text(R.string.yagi_setback)}"
        "yagi_band_1_low" -> text(R.string.yagi_band_1_low)
        "yagi_band_1_high" -> text(R.string.yagi_band_1_high)
        "yagi_band_2_low" -> text(R.string.yagi_band_2_low)
        "yagi_band_2_high" -> text(R.string.yagi_band_2_high)
        else -> Hb9cvAerial.Dimension.entries.firstOrNull { it.key == key }?.let { text(it.labelResource()) }
            ?: yagiMetricLabel(key) ?: moxonMetricLabel(key, moxon) ?: key
    }

    private fun moxonMetricLabel(key: String, profile: MoxonProfile?): String? {
        MoxonDimension.entries.firstOrNull { it.metric == key }?.let { return "${it.mark} · ${text(it.label)}" }
        val index = key.substringAfterLast('_').toIntOrNull() ?: return null
        if (key.startsWith("moxon_stock_")) {
            val part = profile?.stock?.getOrNull(index) ?: return null
            if (part.boom && !key.startsWith("moxon_stock_boom_")) return text(R.string.moxon_stock_boom)
            return context.moxonStockLabel(part)
        }
        val dimension = when {
            key.startsWith("moxon_yagi_position_") -> R.string.moxon_position
            key.startsWith("moxon_yagi_length_") -> R.string.moxon_element_length
            else -> return null
        }
        val element = if (index == 0) text(R.string.moxon_coupled) else context.getString(R.string.moxon_director, index)
        return "$element · ${text(dimension)}"
    }

    private fun yagiMetricLabel(key: String, dualPlane: Boolean = false): String? {
        if (!key.startsWith("yagi_")) return null
        YagiMatchingCable.entries.firstOrNull { it.metricKey == key }?.let { return text(it.label()) }
        val id = key.removePrefix("yagi_").substringBefore('_')
        val vertical = id.startsWith("v")
        val element = yagiElementLabelOrNull(if (vertical) id.removePrefix("v") else id) ?: return null
        val column = when (key.substringAfterLast('_')) {
            "position" -> if (dualPlane) R.string.yagi_gtv_position else R.string.yagi_position
            "overall" -> R.string.yagi_overall
            "table" -> R.string.yagi_gtv_table_length
            "diameter" -> R.string.yagi_diameter
            "width" -> R.string.yagi_tape_width
            "blank" -> R.string.yagi_record_blank
            else -> return null
        }
        val label = context.getString(R.string.yagi_record_column, text(element), text(column))
        return when {
            vertical -> "${text(R.string.yagi_vertical_plane)} · $label"
            dualPlane && column != R.string.yagi_diameter -> "${text(R.string.yagi_horizontal_plane)} · $label"
            else -> label
        }
    }

    private fun metricValue(metric: SnapshotValue, aerialMhz: Double? = null): String {
        if (metric.unit == SnapshotUnit.METERS && metric.key in setOf("adjustment", "arm_adjustment")) {
            val magnitude = kotlin.math.abs(metric.value)
            if (magnitude == 0.0) return text(R.string.unchanged)
            val unit = if (magnitude < .01) LengthUnit.MILLIMETERS else LengthUnit.CENTIMETERS
            val value = magnitude * 1e9 / unit.nanometersPerUnit
            val label = when {
                metric.value < 0 && value < .01 -> R.string.shorten_less
                metric.value < 0 -> R.string.shorten
                value < .01 -> R.string.lengthen_less
                else -> R.string.lengthen
            }
            return context.getString(label, context.getString(R.string.value_unit,
                number(maxOf(value, .01), 2), text(unit.labelResource())))
        }
        if (aerialMhz != null && metric.unit == SnapshotUnit.METERS) {
            return hb9cvAerialLength(locale, metric.key, metric.value, aerialMhz,
                text(R.string.hb9cv_aerial_mm), text(R.string.hb9cv_aerial_m))
        }
        if (YagiMatchingCable.entries.any { it.metricKey == metric.key }) {
            return context.getString(R.string.yagi_matching_pair, yagiLength(context, metric.value * 1000, LengthUnit.MILLIMETERS))
        }
        if ((metric.key.startsWith("yagi_") || metric.key.startsWith("moxon_") && metric.key != "moxon_band") &&
            metric.unit == SnapshotUnit.METERS) {
            return yagiLength(context, metric.value * 1000, LengthUnit.MILLIMETERS)
        }
        if (metric.key == "yagi_unit" || metric.key == "moxon_unit") {
            LengthUnit.entries.firstOrNull { it.ordinal.toDouble() == metric.value }?.let { return text(it.labelResource()) }
        }
        val label = when (metric.key) {
            "loop_shape" -> LoopShape.entries.firstOrNull { it.sides.toDouble() == metric.value }?.loopLabel()
            "loop_model" -> LoopModel.entries.firstOrNull { it.ordinal.toDouble() == metric.value }?.loopLabel()
            "loop_feed" -> LoopFeed.entries.firstOrNull { it.ordinal.toDouble() == metric.value }?.loopLabel()
            else -> null
        }
        if (label != null) return text(label)
        return when (metric.unit) {
        SnapshotUnit.HERTZ -> frequency(metric.value)
        SnapshotUnit.NANOMETERS -> formatLength(context, metric.value / 1e9, LengthUnit.CENTIMETERS)
        SnapshotUnit.METERS -> formatLength(context, metric.value, LengthUnit.METERS)
        SnapshotUnit.FACTOR -> number(metric.value)
        SnapshotUnit.DEGREES -> context.getString(R.string.inverted_v_degrees, number(metric.value))
        SnapshotUnit.PICOFARADS -> "${hb9cvAerialNumber(locale, metric.value, 1)} ${text(R.string.hb9cv_aerial_pf)}"
        }
    }
}
