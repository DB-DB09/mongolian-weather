package org.mnweather.ui.settings

import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import org.mnweather.ui.DragHandleIcon
import org.mnweather.ui.text.sideways

/** For an item in a list that's reordered by dragging: [item] goes on the item, [handle] on its grip. */
internal class Reorder(val item: Modifier, val handle: Modifier)

/**
 * Lets the item at [index] of [count] be dragged along the list. It follows the finger, and past
 * half of its neighbour the two change places. [gap] is the space between items. Each item needs
 * its own `key`, so that it keeps being dragged after changing places.
 */
@Composable
internal fun rememberReorder(index: Int, count: Int, gap: Dp, onMove: (Int, Int) -> Unit): Reorder {
    val along = if (sideways()) Orientation.Horizontal else Orientation.Vertical
    val gapPx = with(LocalDensity.current) { gap.toPx() }
    val scope = rememberCoroutineScope()
    val at by rememberUpdatedState(index)
    val last by rememberUpdatedState(count - 1)
    var size by remember { mutableStateOf(IntSize(1, 1)) }
    var lifted by remember { mutableStateOf(false) }
    var moved by remember { mutableFloatStateOf(0f) }
    return Reorder(
        item = Modifier
            .zIndex(if (lifted) 1f else 0f)
            .onSizeChanged { size = it }
            .graphicsLayer { if (along == Orientation.Horizontal) translationX = moved else translationY = moved },
        handle = Modifier.draggable(
            state = rememberDraggableState { delta ->
                moved += delta
                val step = gapPx + if (along == Orientation.Horizontal) size.width else size.height
                if (moved > step / 2 && at < last) {
                    moved -= step
                    onMove(at, at + 1)
                } else if (moved < -step / 2 && at > 0) {
                    moved += step
                    onMove(at, at - 1)
                }
            },
            orientation = along,
            startDragImmediately = true,
            onDragStarted = { lifted = true },
            onDragStopped = {
                scope.launch {
                    animate(moved, 0f) { value, _ -> moved = value }
                    lifted = false
                }
            },
        ),
    )
}

/** The handle to drag an item by. */
@Composable
internal fun Grip(reorder: Reorder) {
    Box(reorder.handle.size(48.dp), contentAlignment = Alignment.Center) {
        Icon(DragHandleIcon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
