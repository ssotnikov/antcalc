#ifndef ANTCALC_NEC_SOLVER_H
#define ANTCALC_NEC_SOLVER_H

#include <stdbool.h>
#include <stdint.h>

enum {
    NEC_MAX_WIRES = 24,
    NEC_MAX_SEGMENTS = 241,
    NEC_AZIMUTH_POINTS = 73,
    NEC_RESULT_SIZE = 2 + NEC_AZIMUTH_POINTS,
    NEC_WHIP_POINTS = 90 / 5 + 1,
    NEC_GP_POINTS = 180 / 5 + 1,
    NEC_VERTICAL_RESULT_SIZE = 2 + NEC_GP_POINTS
};

typedef struct {
    double position_m;
    double length_m;
    double diameter_m;
    int segments;
} nec_wire_t;

bool antcalc_nec_solve(const nec_wire_t *wires, int wire_count, int feed,
                       double frequency_mhz, double result[NEC_RESULT_SIZE]);

// ground_plane selects four equal radials in free space. For the PEC monopole
// all radial parameters must be zero. The angle is measured below horizontal.
typedef struct {
    bool ground_plane;
    double whip_m;
    double radial_m;
    int angle_tenths;
    double diameter_m;
    int whip_segments;
    int radial_segments;
} nec_vertical_t;

// Returns the number of doubles written (R, X, then gtot at theta = 0, 5, ...),
// or zero on failure. As for antcalc_nec_solve, callers serialize access.
int antcalc_nec_solve_vertical(const nec_vertical_t *model, int64_t frequency_hz,
                              double result[NEC_VERTICAL_RESULT_SIZE]);

#endif
