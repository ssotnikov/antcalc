package local.antenna.calculator.nec

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** R, X and total gain at 5° theta steps from the zenith, along the first radial. */
internal object VerticalNative {
    suspend fun point(
        groundPlane: Boolean,
        whipMeters: Double,
        radialMeters: Double,
        angleTenths: Int,
        diameterMeters: Double,
        whipSegments: Int,
        radialSegments: Int,
        frequencyHz: Long,
    ): DoubleArray? = withContext(Dispatchers.Default) {
        if (!OpenNec.available) return@withContext null
        val coroutine = currentCoroutineContext()
        val result = synchronized(OpenNec) {
            coroutine.ensureActive()
            solve(
                groundPlane, whipMeters, radialMeters, angleTenths, diameterMeters,
                whipSegments, radialSegments, frequencyHz,
            )
        }
        coroutine.ensureActive()
        result
    }

    private external fun solve(
        groundPlane: Boolean, whipMeters: Double, radialMeters: Double, angleTenths: Int,
        diameterMeters: Double, whipSegments: Int, radialSegments: Int, frequencyHz: Long,
    ): DoubleArray?
}
