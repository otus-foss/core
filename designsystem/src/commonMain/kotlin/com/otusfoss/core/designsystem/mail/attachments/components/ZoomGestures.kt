package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.unit.Velocity
import com.otusfoss.core.designsystem.theme.tokens.content.ZoomTokens
import kotlin.math.pow

/**
 * Pinch, double tap, and drag with a fling on both axes. A drag is consumed even where the pages cannot
 * move that way, so a sidebar or pager around them stays put.
 */
internal fun Modifier.zoomGestures(actions: ZoomActions): Modifier =
    pointerInput(actions) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val caught = actions.catchFling()
            if (follow(actions, down) || caught) return@awaitEachGesture
            val again =
                withTimeoutOrNull(viewConfiguration.doubleTapTimeoutMillis) {
                    awaitFirstDown(requireUnconsumed = false)
                } ?: return@awaitEachGesture
            val reach = viewConfiguration.minimumTouchTargetSize.width.toPx()
            val near = (again.position - down.position).getDistance() <= reach
            if (!follow(actions, again) && near) actions.toggleZoom(again.position)
        }
    }

/** Follows the fingers until the last one lifts, and reports whether the gesture was more than a tap. */
private suspend fun AwaitPointerEventScope.follow(
    actions: ZoomActions,
    down: PointerInputChange,
): Boolean {
    val drag = Drag(actions, viewConfiguration.touchSlop)
    do {
        val event = awaitPointerEvent()
        drag.follow(event)
    } while (event.changes.any { it.pressed })
    if (drag.moving) {
        actions.release(drag.velocity(viewConfiguration.maximumFlingVelocity))
        return true
    }
    return currentEvent.changes.first().uptimeMillis - down.uptimeMillis >= viewConfiguration.longPressTimeoutMillis
}

/**
 * One gesture's drag or pinch, which starts past [slop] or with a second finger. Each event moves by
 * what the fingers down before and after it did, so adding or lifting one does not jump.
 */
private class Drag(
    private val actions: ZoomActions,
    private val slop: Float,
) {
    private val tracker = VelocityTracker()
    private var travel = Offset.Zero
    private var fingers = 1
    private var pinch = 1f

    var moving = false
        private set

    fun follow(event: PointerEvent) {
        val pressed = event.changes.count { it.pressed }
        if (pressed != fingers && (pressed > 0 || fingers > 1)) {
            tracker.resetTracking()
            fingers = pressed
        }
        travel += event.calculatePan()
        // Also for the lift, which this does not count as one more, motionless, sample.
        tracker.addPointerInputChange(event.changes.firstOrNull { it.pressed } ?: event.changes.first())
        if (pressed == 0) return
        if (!moving && (pressed > 1 || travel.getDistance() >= slop)) start()
        if (moving) move(event)
    }

    fun velocity(most: Float): Velocity = tracker.calculateVelocity(Velocity(most, most))

    private fun start() {
        moving = true
        actions.state.stop()
        pinch = pinchedZoom(actions.state.camera.scale)
    }

    private fun move(event: PointerEvent) {
        val focus = event.calculateCentroid(useCurrent = false)
        pinch = (pinch * event.calculateZoom()).coerceIn(ZoomTokens.LOWEST_PINCH, ZoomTokens.MAX_ZOOM)
        if (focus.isSpecified) actions.transform(focus, event.calculatePan(), pinch)
        event.changes.filter { it.positionChanged() }.forEach { it.consume() }
    }
}

/** A mouse wheel scrolls, and with Ctrl it zooms around the pointer. */
internal fun Modifier.zoomWheel(actions: ZoomActions): Modifier =
    pointerInput(actions) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                if (event.type != PointerEventType.Scroll) continue
                val change = event.changes.first()
                val delta = change.scrollDelta
                if (event.keyboardModifiers.isCtrlPressed) {
                    actions.zoomBy(ZoomTokens.WHEEL_ZOOM.pow(-delta.y), change.position)
                } else {
                    actions.scrollBy(delta * -ZoomTokens.scrollStep.toPx())
                }
                change.consume()
            }
        }
    }
