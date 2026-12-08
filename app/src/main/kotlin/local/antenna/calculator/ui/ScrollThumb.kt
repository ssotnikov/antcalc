package local.antenna.calculator.ui

import androidx.compose.foundation.ScrollState

internal val ScrollState.scrollFraction: Float
    get() = (value.toFloat() / maxValue.coerceAtLeast(1)).coerceIn(0f, 1f)

internal fun ScrollState.scrollThumbLength(trackLength: Float, minimumLength: Float): Float {
    val viewport = viewportSize.toFloat()
    val contentLength = viewport + maxValue
    val proportionalLength = if (contentLength > 0f) trackLength * (viewport / contentLength) else trackLength
    return proportionalLength.coerceIn(minimumLength.coerceAtMost(trackLength), trackLength)
}
