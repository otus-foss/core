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

/** Where a preview's web view is scrolled to, in pixels from its top; the platform's view sets [offset]. */
internal class HtmlScroll {
    var offset: () -> Float = { 0f }

    val atTop: Boolean get() = offset() <= 0f
}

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
            if (!scroll.atTop || !awaitPullDown(down)) return@awaitEachGesture
            val velocity = pullParent(down, dispatcher)
            scope.launch { dispatcher.dispatchPreFling(velocity) }
        }
    }
}

/** Whether the finger of [down] first moves down, before it lifts; the web view gets any other drag. */
private suspend fun AwaitPointerEventScope.awaitPullDown(down: PointerInputChange): Boolean {
    while (true) {
        val change = nextChange(down) ?: return false
        val moved = change.position - down.position
        if (moved.getDistance() <= viewConfiguration.touchSlop) continue
        val pulls = moved.y > abs(moved.x)
        if (pulls) change.consume()
        return pulls
    }
}

/** Scrolls the parent with the finger of [down] until it lifts, and returns the velocity it lifts at. */
private suspend fun AwaitPointerEventScope.pullParent(
    down: PointerInputChange,
    dispatcher: NestedScrollDispatcher,
): Velocity {
    val tracker = VelocityTracker()
    // Summed up, since the card moves with the finger and the finger's place inside it stays the same.
    var pulled = Offset.Zero
    while (true) {
        val change = nextChange(down) ?: return tracker.calculateVelocity()
        val delta = Offset(0f, change.positionChange().y)
        pulled += delta
        tracker.addPosition(change.uptimeMillis, pulled)
        change.consume()
        val used = dispatcher.dispatchPreScroll(delta, NestedScrollSource.UserInput)
        dispatcher.dispatchPostScroll(used, delta - used, NestedScrollSource.UserInput)
    }
}

/** The next event of the finger of [down], before the web view gets it; null once it lifts. */
private suspend fun AwaitPointerEventScope.nextChange(down: PointerInputChange): PointerInputChange? =
    awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id && it.pressed }

private object NoConnection : NestedScrollConnection
