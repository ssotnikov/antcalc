#include "nec_solver.h"

#include <locale.h>
#include <stdarg.h>

#include "opennec.h"
#include "internals.h"

static bool add_card(deck_t *deck, const char *format, ...) {
    char card[MAX_LINE_LEN];
    va_list values;
    va_start(values, format);
    int length = vsnprintf(card, sizeof(card), format, values);
    va_end(values);
    if (length <= 0 || length >= (int) sizeof(card) || append_card_from_text(deck, card) != 0) return false;
    // The parser rebuilds these fields from orig_str for programmatically added cards.
    card_t *raw = &deck->cards[deck->num_cards - 1];
    free(raw->card_str);
    raw->card_str = NULL;
    free(raw->comment);
    raw->comment = NULL;
    return true;
}

static bool contains_error(const errors_list_t *errors) {
    for (int i = 0; i < errors->num_errors; ++i) {
        if (errors->errors[i].severity >= ONEC_SEV_ERROR) return true;
    }
    return false;
}

static void discard_log(void *unused, int level, const char *message) {
    (void) unused;
    (void) level;
    (void) message;
}

typedef struct {
    int segments;
    double x1, y1, z1, x2, y2, z2, radius_m;
} wire_path_t;

typedef enum { ARRAY_AZIMUTH, PEC_ELEVATION, GP_ELEVATION } pattern_t;

static bool run_model(const wire_path_t *paths, int count, int feed_tag, int feed_segment,
                      pattern_t pattern, double frequency_mhz, double *result);

bool antcalc_nec_solve(const nec_wire_t *wires, int wire_count, int feed,
                      double frequency_mhz, double result[NEC_RESULT_SIZE]) {
    if (!wires || !result || wire_count < 1 || wire_count > NEC_MAX_WIRES || feed < 0 || feed >= wire_count ||
        !isfinite(frequency_mhz) || frequency_mhz < 0.1 || frequency_mhz > 6000) return false;

    wire_path_t paths[NEC_MAX_WIRES];
    int segments = 0;
    double previous = -1.0;
    double previous_radius = 0.0;
    for (int i = 0; i < wire_count; ++i) {
        const nec_wire_t wire = wires[i];
        const double radius = wire.diameter_m / 2;
        if (!isfinite(wire.position_m) || wire.position_m < 0 || wire.position_m > 1000 ||
            (i > 0 && wire.position_m - previous <= radius + previous_radius) ||
            !isfinite(wire.length_m) || wire.length_m <= 0 || wire.length_m > 1000 ||
            !isfinite(radius) || radius <= 0 ||
            wire.segments < 3 || wire.segments > NEC_MAX_SEGMENTS || wire.segments % 2 != 1 ||
            wire.length_m / wire.segments < 4 * radius ||
            wire.length_m / wire.segments > 0.1 * CVEL / frequency_mhz) return false;
        segments += wire.segments;
        if (segments > NEC_MAX_SEGMENTS) return false;
        previous = wire.position_m;
        previous_radius = radius;
        paths[i] = (wire_path_t) {
            wire.segments, wire.position_m, -wire.length_m / 2, 0,
            wire.position_m, wire.length_m / 2, 0, radius
        };
    }
    return run_model(paths, wire_count, feed + 1, wires[feed].segments / 2 + 1,
                     ARRAY_AZIMUTH, frequency_mhz, result);
}

static bool valid_wire(double length, int segments, double min_step, double max_step) {
    if (!isfinite(length) || length <= 0 || length > 1000 ||
        segments < 11 || segments > NEC_MAX_SEGMENTS || segments % 2 == 0) return false;
    double step = length / segments;
    return step >= min_step && step <= max_step;
}

int antcalc_nec_solve_vertical(const nec_vertical_t *model, int64_t frequency_hz,
                              double result[NEC_VERTICAL_RESULT_SIZE]) {
    if (!model || !result || frequency_hz < 100000 || frequency_hz > 6000000000LL ||
        !isfinite(model->diameter_m) || model->diameter_m / 2 <= 0) return 0;
    double min_step = (model->ground_plane ? 3 : 2) * model->diameter_m;
    double max_step = 0.05 * (299792458.0 / frequency_hz);
    if (!valid_wire(model->whip_m, model->whip_segments, min_step, max_step)) return 0;

    double radius = model->diameter_m / 2;
    wire_path_t paths[5] = {{model->whip_segments, 0, 0, 0, 0, 0, model->whip_m, radius}};
    if (model->ground_plane) {
        int n = model->radial_segments;
        if (model->angle_tenths < 0 || model->angle_tenths >= 900 ||
            !valid_wire(model->radial_m, n, min_step, max_step) ||
            model->whip_segments + 4 * n > NEC_MAX_SEGMENTS) return 0;
        double angle = model->angle_tenths * (acos(-1.0) / 1800.0);
        double a = model->whip_m / model->whip_segments;
        double b = model->radial_m / n;
        // Check the spacing of adjacent radials at the first segment boundary.
        if (a > 2 * b || b > 2 * a || sqrt(2.0) * b * cos(angle) < model->diameter_m) return 0;
        double reach = model->radial_m * cos(angle);
        double drop = -model->radial_m * sin(angle);
        paths[1] = (wire_path_t) {n, 0, 0, 0,  reach, 0, drop, radius};
        paths[2] = (wire_path_t) {n, 0, 0, 0, 0,  reach, drop, radius};
        paths[3] = (wire_path_t) {n, 0, 0, 0, -reach, 0, drop, radius};
        paths[4] = (wire_path_t) {n, 0, 0, 0, 0, -reach, drop, radius};
    } else if (model->radial_m != 0 || model->radial_segments != 0 || model->angle_tenths != 0) {
        return 0;
    }

    // Both verticals start at the origin and use the first segment on tag 1.
    bool gp = model->ground_plane;
    if (!run_model(paths, gp ? 5 : 1, 1, 1, gp ? GP_ELEVATION : PEC_ELEVATION,
                   frequency_hz / 1e6, result)) return 0;
    if (result[0] > 1e6 || fabs(result[1]) > 1e6) return 0;
    return 2 + (gp ? NEC_GP_POINTS : NEC_WHIP_POINTS);
}

static bool run_model(const wire_path_t *paths, int count, int feed_tag, int feed_segment,
                      pattern_t pattern, double frequency_mhz, double *result) {
    context_t *ctx = create_context();
    if (!ctx) return false;
    locale_t c_locale = newlocale(LC_NUMERIC_MASK, "C", (locale_t) 0);
    if (!c_locale) {
        destroy_context(ctx);
        return false;
    }
    locale_t old_locale = uselocale(c_locale);
    if (!old_locale) {
        freelocale(c_locale);
        destroy_context(ctx);
        return false;
    }
    set_log_callback(ctx, discard_log, NULL);
    deck_t deck;
    init_deck(&deck);
    errors_list_t errors = {0};
    bool success = add_card(&deck, "CM AntCalc wire model") && add_card(&deck, "CE");
    for (int i = 0; i < count && success; ++i) {
        const wire_path_t *p = &paths[i];
        success = add_card(&deck, "GW %d %d %.12g %.12g %.12g %.12g %.12g %.12g %.12g",
                           i + 1, p->segments, p->x1, p->y1, p->z1, p->x2, p->y2, p->z2, p->radius_m);
    }
    if (pattern == PEC_ELEVATION) {
        success = success && add_card(&deck, "GE 1") && add_card(&deck, "GN 1");
    } else {
        success = success && add_card(&deck, "GE 0");
    }
    // OpenNEC treats a pattern card immediately after EX as an orphaned request.
    success = success && add_card(&deck, "EX 0 %d %d 0 1 0", feed_tag, feed_segment) &&
        add_card(&deck, "FR 0 1 0 0 %.12g", frequency_mhz);
    int samples = pattern == ARRAY_AZIMUTH ? NEC_AZIMUTH_POINTS :
                  pattern == PEC_ELEVATION ? NEC_WHIP_POINTS : NEC_GP_POINTS;
    bool azimuth = pattern == ARRAY_AZIMUTH;
    success = success && (azimuth ? add_card(&deck, "RP 0 1 %d 1000 90 0 0 5", samples)
                                   : add_card(&deck, "RP 0 %d 1 1000 0 0 5 0", samples)) &&
              add_card(&deck, "EN");
    if (success) {
        parse_deck(ctx, &deck, &errors);
        success = !contains_error(&errors) && run_simulation(ctx, &deck) == 0 &&
            !contains_error(&ctx->errors) && ctx->netcx.ninp == 1 &&
            ctx->rpat.num_points == samples;
    }
    if (success) {
        result[0] = creal(ctx->netcx.inp_z[0]);
        result[1] = cimag(ctx->netcx.inp_z[0]);
        for (int i = 0; i < samples; ++i) result[2 + i] = ctx->rpat.points[i].gtot;
        success = azimuth ? result[0] > 0 : result[0] >= 0;
        for (int i = 0; i < 2 + samples && success; ++i) success = isfinite(result[i]);
    }
    for (int i = 0; i < errors.num_errors; ++i) free(errors.errors[i].message);
    free(errors.errors);
    destroy_deck(&deck);
    destroy_context(ctx);
    uselocale(old_locale);
    freelocale(c_locale);
    return success;
}
