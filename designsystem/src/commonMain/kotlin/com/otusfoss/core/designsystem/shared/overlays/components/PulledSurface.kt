package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import com.otusfoss.core.designsystem.theme.tokens.overlays.ChoiceSheetTokens

/** A surface over a page that a downward swipe closes, such as a sheet or a preview; see [swipeToDismiss]. */
internal interface PulledSurface {
    val closing: Boolean

    /** Whether it sits below its resting place, where a swipe back up returns it before its content scrolls. */
    val pulled: Boolean

    /** Moves the surface [delta] pixels down, or up when negative, and returns how far it moved. */
    fun dragBy(delta: Float): Float

    /** After a drag let go at [velocity]: a fling faster than [flingVelocity] or a long pull runs [close]. */
    suspend fun release(
        velocity: Float,
        flingVelocity: Float,
        close: () -> Unit,
    )
}

/**
 * Lets a downward swipe anywhere on [surface] close it. Scrolling content hands the swipe to the
 * surface once it is at its top, and a swipe back up returns the surface before the content scrolls
 * again. A swipe that starts anywhere else, such as on the header, a text field, or empty space,
 * drags the surface directly.
 */
@Composable
internal fun Modifier.swipeToDismiss(
    surface: PulledSurface,
    close: () -> Unit,
): Modifier {
    val flingVelocity = with(LocalDensity.current) { ChoiceSheetTokens.dismissVelocity.toPx() }
    val onClose by rememberUpdatedState(close)
    val connection = remember(surface, flingVelocity) { PullConnection(surface, flingVelocity) { onClose() } }
    return nestedScroll(connection).draggable(
        rememberDraggableState { delta -> surface.dragBy(delta) },
        Orientation.Vertical,
        enabled = !surface.closing,
        onDragStopped = { velocity -> surface.release(velocity, flingVelocity, onClose) },
    )
}

private class PullConnection(
    private val surface: PulledSurface,
    private val flingVelocity: Float,
    private val close: () -> Unit,
) : NestedScrollConnection {
    override fun onPreScroll(
        available: Offset,
        source: NestedScrollSource,
    ): Offset =
        if (source == NestedScrollSource.UserInput && available.y < 0f && surface.pulled) {
            Offset(0f, surface.dragBy(available.y))
        } else {
            Offset.Zero
        }

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset =
        if (source == NestedScrollSource.UserInput && available.y > 0f) {
            Offset(0f, surface.dragBy(available.y))
        } else {
            Offset.Zero
        }

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (!surface.pulled) return Velocity.Zero
        surface.release(available.y, flingVelocity, close)
        return available
    }
}

/**
 * Keeps touches from everything inside while [ignored], so a surface that is on its way out after
 * one action, such as Save, cannot take a second one, such as Delete.
 */
internal fun Modifier.ignoreTouches(ignored: Boolean): Modifier =
    if (!ignored) {
        this
    } else {
        pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
            }
        }
    }
