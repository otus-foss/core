package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens

/**
 * Runs [onSpread] when two fingers move apart and [onPinch] when they close, once per gesture, after
 * a clear distance. From the second finger on, the gesture belongs to this alone, so what is beneath
 * neither scrolls, taps, nor holds. One finger passes through untouched.
 */
@Composable
public fun Modifier.pinchSteps(
    onSpread: () -> Unit,
    onPinch: () -> Unit,
): Modifier {
    val spread by rememberUpdatedState(onSpread)
    val pinch by rememberUpdatedState(onPinch)
    // Keyed once: a step recomposes the page, and restarting then would let go of the fingers.
    return pointerInput(Unit) { detectPinchSteps({ spread() }, { pinch() }) }
}

private suspend fun PointerInputScope.detectPinchSteps(
    onSpread: () -> Unit,
    onPinch: () -> Unit,
) {
    val step = TimeGridTokens.pinchStep.toPx()
    awaitEachGesture {
        when (awaitPinchStep(step)) {
            PinchStep.Spread -> onSpread()
            PinchStep.Pinch -> onPinch()
            null -> return@awaitEachGesture
        }
        consumeUntilLifted()
    }
}

private enum class PinchStep { Spread, Pinch }

/** Follows the fingers until they make a step or all lift. It watches the initial pass. */
private suspend fun AwaitPointerEventScope.awaitPinchStep(step: Float): PinchStep? {
    val fingers = Fingers(step)
    var made: PinchStep?
    do {
        val event = awaitPointerEvent(PointerEventPass.Initial)
        made = fingers.follow(event.changes)
    } while (made == null && event.changes.any { it.pressed })
    return made
}

/** The fingers of one gesture, and how far apart they were when the last of them joined. */
private class Fingers(
    private val step: Float,
) {
    private var several = false
    private var count = 0
    private var apart = 0f

    /** Takes over [changes] once a second finger is down, and gives the step they complete. */
    fun follow(changes: List<PointerInputChange>): PinchStep? {
        val down = changes.filter { it.pressed }.map { it.position }
        several = several || down.size > 1
        if (several) changes.forEach { it.consume() }
        if (down.size < 2) count = 0
        return when {
            down.size < 2 -> null
            down.size != count -> join(down)
            else -> stepTo(down.spread())
        }
    }

    private fun join(down: List<Offset>): PinchStep? {
        count = down.size
        apart = down.spread()
        return null
    }

    private fun stepTo(now: Float): PinchStep? =
        when {
            now - apart > step -> PinchStep.Spread
            apart - now > step -> PinchStep.Pinch
            else -> null
        }
}

private suspend fun AwaitPointerEventScope.consumeUntilLifted() {
    do {
        val event = awaitPointerEvent(PointerEventPass.Initial)
        event.changes.forEach { it.consume() }
    } while (event.changes.any { it.pressed })
}

/** How far apart the fingers are: twice their mean distance from their center, so two give their gap. */
private fun List<Offset>.spread(): Float {
    val center = reduce(Offset::plus) / size.toFloat()
    return map { (it - center).getDistance() }.sum() / size * 2
}
