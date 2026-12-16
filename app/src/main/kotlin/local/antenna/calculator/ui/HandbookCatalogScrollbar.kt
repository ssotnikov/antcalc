package local.antenna.calculator.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import local.antenna.calculator.R
import kotlin.math.roundToInt

@Composable
internal fun HandbookCatalogScrollbar(scroll: LazyListState, modifier: Modifier) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val thumbColor = if (dark) Color(0xFF6E899A) else Color(0xFF5C7587)
    val activeThumbColor = if (dark) Color(0xFFA0C3D7) else Color(0xFF2D526B)
    var dragging by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    val trackColor = if (dark) Color(0xFF2D424E) else Color(0xFFC2D2DB)
    val minimumThumb = with(LocalDensity.current) { 42.dp.toPx() }
    val arrowStep = with(LocalDensity.current) { 40.dp.roundToPx() }
    val scope = rememberCoroutineScope()
    val label = stringResource(R.string.handbook_scrollbar)

    Canvas(
        modifier.padding(vertical = 8.dp)
            .pointerInput(scroll, minimumThumb) {
                detectTapGestures { point ->
                    val rail = size.height.toFloat()
                    val thumb = scroll.scrollThumbLength(rail, minimumThumb)
                    val top = thumbTop(scroll, rail - thumb)
                    if (point.y !in top..(top + thumb)) {
                        val target = scrollAt(scroll, rail - thumb, point.y - thumb / 2)
                        scroll.seek(target)
                    }
                }
            }
            .pointerInput(scroll, minimumThumb) {
                var grabOffset = 0f
                detectVerticalDragGestures(
                    onDragStart = { point ->
                        dragging = true
                        scope.launch(start = CoroutineStart.UNDISPATCHED) {
                            scroll.scroll(MutatePriority.UserInput) {}
                        }
                        val rail = size.height.toFloat()
                        val thumb = scroll.scrollThumbLength(rail, minimumThumb)
                        val top = thumbTop(scroll, rail - thumb)
                        grabOffset = if (point.y in top..(top + thumb)) point.y - top else thumb / 2
                    },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                ) { change, _ ->
                    val rail = size.height.toFloat()
                    val travel = rail - scroll.scrollThumbLength(rail, minimumThumb)
                    if (travel > 0f) {
                        val target = scrollAt(scroll, travel, change.position.y - grabOffset)
                        scroll.seek(target)
                    }
                }
            }
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val page = scroll.layoutInfo.viewportSize.height
                when (event.key) {
                    Key.MoveHome -> scroll.seek(0f)
                    Key.MoveEnd -> scroll.seek(1f)
                    Key.DirectionUp -> scope.launch { scroll.scrollBy(-arrowStep.toFloat()) }
                    Key.DirectionDown -> scope.launch { scroll.scrollBy(arrowStep.toFloat()) }
                    Key.PageUp -> scope.launch { scroll.scrollBy(-page.toFloat()) }
                    Key.PageDown -> scope.launch { scroll.scrollBy(page.toFloat()) }
                    else -> return@onKeyEvent false
                }
                true
            }
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .semantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(scroll.scrollFraction, 0f..1f)
                setProgress { progress ->
                    scroll.seek(progress)
                    true
                }
            }
            .testTag("handbook-vertical-scrollbar"),
    ) {
        val track = 3.dp.toPx()
        val thumbWidth = 6.dp.toPx()
        val thumb = scroll.scrollThumbLength(size.height, minimumThumb)
        drawRoundRect(
            trackColor, Offset((size.width - track) / 2, 0f),
            Size(track, size.height), CornerRadius(track / 2),
        )
        drawRoundRect(
            if (dragging || focused) activeThumbColor else thumbColor,
            Offset((size.width - thumbWidth) / 2, thumbTop(scroll, size.height - thumb)),
            Size(thumbWidth, thumb), CornerRadius(thumbWidth / 2),
        )
    }
}

private fun thumbTop(scroll: LazyListState, travel: Float): Float = travel * scroll.scrollFraction

private fun scrollAt(scroll: LazyListState, travel: Float, thumbTop: Float): Float =
    if (travel > 0f) (thumbTop / travel).coerceIn(0f, 1f) else scroll.scrollFraction

// Work in item units so a drag can jump across the catalog without measuring skipped rows.
private val LazyListState.visibleSpan: Float
    get() = with(layoutInfo) {
        val first = visibleItemsInfo.firstOrNull() ?: return 0f
        val last = visibleItemsInfo.last()
        val clippedStart = ((viewportStartOffset - first.offset).toFloat() / first.size.coerceAtLeast(1)).coerceIn(0f, 1f)
        val clippedEnd = ((last.offset + last.size - viewportEndOffset).toFloat() / last.size.coerceAtLeast(1)).coerceIn(0f, 1f)
        (last.index - first.index + 1f - clippedStart - clippedEnd).coerceAtLeast(0f)
    }

private val LazyListState.scrollFraction: Float
    get() {
        if (!canScrollBackward) return 0f
        if (!canScrollForward) return 1f
        val first = layoutInfo.visibleItemsInfo.firstOrNull() ?: return 0f
        val offset = (layoutInfo.viewportStartOffset - first.offset).toFloat() / first.size.coerceAtLeast(1)
        return ((first.index + offset) / (layoutInfo.totalItemsCount - visibleSpan).coerceAtLeast(.01f)).coerceIn(0f, 1f)
    }

private fun LazyListState.scrollThumbLength(rail: Float, minimum: Float): Float =
    (rail * visibleSpan / layoutInfo.totalItemsCount.coerceAtLeast(1)).coerceIn(minimum.coerceAtMost(rail), rail)

private fun LazyListState.seek(progress: Float) {
    val total = layoutInfo.totalItemsCount
    if (total == 0) return
    val position = progress.coerceIn(0f, 1f) * (total - visibleSpan)
    val index = if (progress >= 1f) total - 1 else position.toInt().coerceIn(0, total - 1)
    val height = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }?.size ?: 0
    requestScrollToItem(index, ((position - index).coerceAtLeast(0f) * height).roundToInt())
}
