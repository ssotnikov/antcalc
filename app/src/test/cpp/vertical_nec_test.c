// Host-only comparison against decks read directly by the vendored OpenNEC.
#include "nec_solver.h"
#include "opennec.h"
#include "internals.h"

#include <limits.h>
#include <math.h>
#include <stdio.h>
#include <stdlib.h>

#define CHECK(condition) do { if (!(condition)) { \
    fprintf(stderr, "%s:%d: %s\n", __FILE__, __LINE__, #condition); exit(EXIT_FAILURE); \
} } while (0)

// Control dimensions in metres: k = 0.95 at 145 MHz. Independent coordinates
// keep the reference free of the production angle conversion and path builder.
static const double length_m = 0.491039370862;
static const struct { int angle; double reach, drop; } cases[] = {
    {-1, 0, 0}, // PEC monopole
    {0,   0.491039370862, 0},
    {300, 0.425252569425, 0.245519685431},
    {450, 0.347217268966, 0.347217268966},
};

static double swr(double r, double x) {
    double reflection = hypot(r - 50, x) / hypot(r + 50, x);
    return (1 + reflection) / (1 - reflection);
}

static void check_point(int variant, int n, double radius, int64_t hz) {
    bool gp = variant != 0;
    nec_vertical_t input = {
        gp, 299792458.0 / 145e6 * .95 / 4, gp ? 299792458.0 / 145e6 * .95 / 4 : 0,
        gp ? cases[variant].angle : 0, 2 * radius, n, gp ? n : 0
    };
    int angles = gp ? 37 : 19;
    double actual[NEC_VERTICAL_RESULT_SIZE];
    CHECK(antcalc_nec_solve_vertical(&input, hz, actual) == 2 + angles);

    FILE *file = tmpfile();
    CHECK(file);
    fprintf(file, "CM Vertical control\nCE\nGW 1 %d 0 0 0 0 0 %.12f %.3f\n", n, length_m, radius);
    if (gp) {
        double x = cases[variant].reach, z = -cases[variant].drop;
        fprintf(file, "GW 2 %d 0 0 0 %.12f 0 %.12f %.3f\n", n, x, z, radius);
        fprintf(file, "GW 3 %d 0 0 0 0 %.12f %.12f %.3f\n", n, x, z, radius);
        fprintf(file, "GW 4 %d 0 0 0 %.12f 0 %.12f %.3f\n", n, -x, z, radius);
        fprintf(file, "GW 5 %d 0 0 0 0 %.12f %.12f %.3f\nGE 0\n", n, -x, z, radius);
    } else {
        fputs("GE 1\nGN 1\n", file);
    }
    fprintf(file, "EX 0 1 1 0 1 0\nFR 0 1 0 0 %.3f\nRP 0 %d 4 1000 0 0 5 90\nEN\n", hz / 1e6, angles);
    rewind(file);
    context_t *ctx = create_context();
    CHECK(ctx);
    deck_t deck;
    init_deck(&deck);
    errors_list_t errors = {0};
    read_deck(ctx, &deck, file);
    fclose(file);
    parse_deck(ctx, &deck, &errors);
    for (int i = 0; i < errors.num_errors; i++) CHECK(errors.errors[i].severity < ONEC_SEV_ERROR);
    CHECK(run_simulation(ctx, &deck) == 0);
    CHECK(ctx->netcx.ninp == 1 && ctx->rpat.num_points == 4 * angles);
    const double r = creal(ctx->netcx.inp_z[0]), x = cimag(ctx->netcx.inp_z[0]);
    CHECK(fabs(actual[0] - r) <= .01);
    CHECK(fabs(actual[1] - x) <= .01);
    CHECK(fabs(swr(actual[0], actual[1]) - swr(r, x)) <= .001);

    // The four cuts through the cardinal directions must agree. Check the
    // nulls separately to avoid mistaking the sentinel for a physical gain.
    for (int cut = 0; cut < 4; ++cut) {
        const rpat_point_t *points = ctx->rpat.points + cut * angles;
        double peak = points[0].gtot;
        for (int i = 1; i < angles; ++i) peak = fmax(peak, points[i].gtot);
        CHECK(peak > 0);
        for (int i = 0; i < angles; ++i) {
            double gain = actual[i + 2], expected = points[i].gtot;
            if (i == 0 || (gp && i == 36)) CHECK(gain < -90 && expected < -90);
            if (fmax(gain, expected) >= peak - 40) CHECK(fabs(gain - expected) <= .05);
        }
    }
    for (int i = 0; i < errors.num_errors; i++) free(errors.errors[i].message);
    free(errors.errors);
    destroy_deck(&deck);
    destroy_context(ctx);
}

static void check_invalid_inputs(void) {
    nec_vertical_t gp = {true, .49, .49, 450, .008, 11, 11};
    double out[NEC_VERTICAL_RESULT_SIZE];
    CHECK(!antcalc_nec_solve_vertical(NULL, 145000000, out));
    CHECK(!antcalc_nec_solve_vertical(&gp, 145000000, NULL));
    CHECK(!antcalc_nec_solve_vertical(&gp, 99999, out));
    CHECK(!antcalc_nec_solve_vertical(&gp, 6000000001LL, out));
#define REJECT(field, value) do { nec_vertical_t bad = gp; bad.field = (value); \
    CHECK(!antcalc_nec_solve_vertical(&bad, 145000000, out)); } while (0)
    REJECT(ground_plane, false);
    REJECT(whip_m, NAN);
    REJECT(radial_m, INFINITY);
    REJECT(diameter_m, NAN);
    REJECT(diameter_m, 0);
    REJECT(diameter_m, .015); // step < 3D
    REJECT(whip_segments, 9);
    REJECT(whip_segments, 12);
    REJECT(radial_segments, INT_MAX);
    REJECT(whip_segments, 0);
    REJECT(radial_m, .99); // adjacent lengths differ by more than a factor of two
    REJECT(whip_m, 1.2);   // step > lambda/20
    REJECT(angle_tenths, -1);
    REJECT(angle_tenths, 899); // adjacent radials overlap
    REJECT(angle_tenths, 900);
    gp = (nec_vertical_t) {true, .49, .49, 0, .002, 49, 49};
    REJECT(whip_segments, 49); // aggregate limit
#undef REJECT
}

int main(void) {
    check_invalid_inputs();
    for (int variant = 0; variant < 4; ++variant)
        for (int n = 11; n <= 19; n += 8)
            for (int mm = 2; mm <= 4; mm += 2)
                for (int i = -10; i <= 10; ++i)
                    check_point(variant, n, mm / 1000.0, 145000000 + i * 725000);
    puts("336 vertical points and four azimuth cuts verified");
    return 0;
}
