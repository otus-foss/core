package com.otusfoss.core.designsystem.mail.read.elements

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Hands a downward drag that starts while [scroll] is at the top to the scrolling parent. A web
 * view keeps every drag to itself, so a card around it would never know it was pulled.
 */
@Composable
internal fun Modifier.pullsParentAtTop(scroll: HtmlScroll): Modifier {
    val dispatcher = remember { NestedScrollDispatcher() }
    val scope = rememberCoroutineScope()
    return nestedScroll(NoConnection, dispatcher).pointerInput(scroll) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (!scroll.atTop) return@awaitEachGesture
            val first = awaitPullDown(down) ?: return@awaitEachGesture
            val velocity = pullParent(down, first, dispatcher)
            scope.launch { dispatcher.dispatchPreFling(velocity) }
        }
    }
}

/**
 * The first move of the finger of [down] past the touch slop if it goes down, or null if it goes
 * elsewhere or lifts before; the web view gets any other drag.
 */
private suspend fun AwaitPointerEventScope.awaitPullDown(down: PointerInputChange): PointerInputChange? {
    while (true) {
        val change = nextChange(down) ?: return null
        val moved = change.position - down.position
        if (moved.getDistance() <= viewConfiguration.touchSlop) continue
        val pulls = moved.y > abs(moved.x)
        if (pulls) change.consume()
        return change.takeIf { pulls }
    }
}

/**
 * Scrolls the parent with the finger of [down], from its [first] move until it lifts, and returns
 * the velocity it lifts at.
 */
private suspend fun AwaitPointerEventScope.pullParent(
    down: PointerInputChange,
    first: PointerInputChange,
    dispatcher: NestedScrollDispatcher,
): Velocity {
    val tracker = VelocityTracker()
    // Summed up, since the card moves with the finger and the finger's place inside it stays the same.
    var pulled = Offset.Zero
    tracker.addPosition(down.uptimeMillis, pulled)

    fun pull(
        by: Float,
        uptimeMillis: Long,
    ) {
        val delta = Offset(0f, by)
        pulled += delta
        tracker.addPosition(uptimeMillis, pulled)
        val used = dispatcher.dispatchPreScroll(delta, NestedScrollSource.UserInput)
        dispatcher.dispatchPostScroll(used, delta - used, NestedScrollSource.UserInput)
    }
    // The first move pulls too, or a finger that moves far at once and lifts would pull nothing.
    pull((first.position.y - down.position.y - viewConfiguration.touchSlop).coerceAtLeast(0f), first.uptimeMillis)
    while (true) {
        val change = nextChange(down) ?: return tracker.calculateVelocity()
        change.consume()
        pull(change.positionChange().y, change.uptimeMillis)
    }
}

/** The next event of the finger of [down], before the web view gets it; null once it lifts. */
private suspend fun AwaitPointerEventScope.nextChange(down: PointerInputChange): PointerInputChange? =
    awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id && it.pressed }

private object NoConnection : NestedScrollConnection
