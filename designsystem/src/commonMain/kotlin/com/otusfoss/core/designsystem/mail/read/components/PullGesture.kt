package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import kotlin.math.abs

/**
 * Lets an upward drag that starts here pull [part] of the [MailDock] around open, as a tap would, with
 * the finger. A drag that heads sideways or down stays the page's, and a press under one that pulls runs
 * nothing. Null pulls nothing, and so does a place outside a dock.
 */
@Composable
public fun Modifier.pullsOpen(part: Any?): Modifier {
    val pull = LocalDockPull.current
    if (pull == null || part == null) return this
    return pointerInput(pull, part) { awaitEachGesture { pullUp(pull, part) } }
}

private suspend fun AwaitPointerEventScope.pullUp(
    pull: DockPull,
    part: Any,
) {
    val down = awaitFirstDown(requireUnconsumed = false)
    val (first, travel) = awaitSlop(down) ?: return
    // Anything flatter than upward is left for the pages to turn or scroll.
    if (-travel.y <= abs(travel.x)) return
    pull.start(part)
    val tracker = VelocityTracker()
    // The finger's way up, summed from its moves, since this place can move while the card grows.
    var up = -travel.y - viewConfiguration.touchSlop

    fun follow(change: PointerInputChange) {
        tracker.addPosition(change.uptimeMillis, Offset(0f, -up))
        pull.drag(up)
        change.consume()
    }
    follow(first)
    var lifted = false
    try {
        lifted =
            drag(down.id) {
                up -= it.positionChange().y
                follow(it)
            }
    } finally {
        if (lifted) pull.release(-tracker.calculateVelocity().y) else pull.cancel()
    }
}

/** The move that took [down] past the touch slop, with its whole travel; null once it lifts or is taken. */
private suspend fun AwaitPointerEventScope.awaitSlop(down: PointerInputChange): Pair<PointerInputChange, Offset>? {
    var travel = Offset.Zero
    while (true) {
        val change =
            awaitPointerEvent().changes.firstOrNull { it.id == down.id && it.pressed && !it.isConsumed }
                ?: return null
        travel += change.positionChange()
        if (travel.getDistance() >= viewConfiguration.touchSlop) return change to travel
    }
}
