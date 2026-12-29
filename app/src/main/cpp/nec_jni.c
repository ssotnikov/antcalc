#include <jni.h>

#include "nec_solver.h"

JNIEXPORT jdoubleArray JNICALL Java_local_antenna_calculator_nec_OpenNec_solvePoint(
    JNIEnv *env, jobject instance, jdoubleArray geometry, jintArray segment_counts,
    jint feed, jdouble frequency_mhz
) {
    (void) instance;
    if (!geometry || !segment_counts) return NULL;
    jsize count = (*env)->GetArrayLength(env, segment_counts);
    if (count < 1 || count > NEC_MAX_WIRES || (*env)->GetArrayLength(env, geometry) != count * 3) return NULL;

    jdouble packed[NEC_MAX_WIRES * 3];
    jint segments[NEC_MAX_WIRES];
    (*env)->GetDoubleArrayRegion(env, geometry, 0, count * 3, packed);
    (*env)->GetIntArrayRegion(env, segment_counts, 0, count, segments);
    if ((*env)->ExceptionCheck(env)) return NULL;

    nec_wire_t wires[NEC_MAX_WIRES];
    for (jsize i = 0; i < count; ++i) {
        wires[i] = (nec_wire_t) {packed[i * 3], packed[i * 3 + 1], packed[i * 3 + 2], segments[i]};
    }
    double result[NEC_RESULT_SIZE];
    if (!antcalc_nec_solve(wires, count, feed, frequency_mhz, result)) return NULL;
    jdoubleArray array = (*env)->NewDoubleArray(env, NEC_RESULT_SIZE);
    if (array) (*env)->SetDoubleArrayRegion(env, array, 0, NEC_RESULT_SIZE, result);
    return array;
}

JNIEXPORT jdoubleArray JNICALL Java_local_antenna_calculator_nec_VerticalNative_solve(
    JNIEnv *env, jobject instance, jboolean ground_plane, jdouble whip_m, jdouble radial_m,
    jint angle_tenths, jdouble diameter_m, jint whip_segments, jint radial_segments, jlong frequency_hz
) {
    (void) instance;
    if (ground_plane != JNI_FALSE && ground_plane != JNI_TRUE) return NULL;
    const nec_vertical_t model = {
        .ground_plane = ground_plane == JNI_TRUE,
        .whip_m = whip_m, .radial_m = radial_m, .angle_tenths = angle_tenths,
        .diameter_m = diameter_m, .whip_segments = whip_segments, .radial_segments = radial_segments
    };
    double result[NEC_VERTICAL_RESULT_SIZE];
    int count = antcalc_nec_solve_vertical(&model, frequency_hz, result);
    if (count != 2 + (model.ground_plane ? NEC_GP_POINTS : NEC_WHIP_POINTS)) return NULL;
    jdoubleArray array = (*env)->NewDoubleArray(env, count);
    if (array) (*env)->SetDoubleArrayRegion(env, array, 0, count, result);
    return array;
}
