package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay

/**
 * Which action a press on a button means, when the button's action changes in place, such as Copy
 * turning into Delete. Actions are told apart by their labels. A press runs one only if it began on
 * it, and one that took another's place takes no press until [take] has waited its time. A click
 * with no press before it, such as a screen reader's, goes to the action shown then. So does a
 * click after a key's press whose release has not come by the time a new action settled.
 */
internal class SwapPresses(
    first: String?,
) {
    private var shown = first

    /** The label whose action takes presses, or null while a new one settles. */
    private var settled = first
    private var press: Press? = null

    suspend fun take(
        label: String?,
        millis: Long,
    ) {
        val replaced = shown
        shown = label
        // An action that comes into an empty slot took nobody's place.
        if (replaced != null && replaced != label) {
            settled = null
            delay(millis)
        }
        settled = label
        // A key's release can go missing, and its press must not take the next click with it.
        press?.takeIf { it.byKey && it.label != label }?.stale = true
    }

    fun begin(
        label: String?,
        byKey: Boolean = false,
    ) {
        press = Press(label.takeIf { it == settled }, byKey)
    }

    /** A held key repeats its press, which still means what it meant first. */
    fun hold(label: String?) {
        if (press == null) begin(label, byKey = true)
    }

    /** The key came up, so the click that follows is its press's own. */
    fun release() {
        press?.stale = false
    }

    fun end() {
        press = null
    }

    /** Ends a key's press only. A finger stays on the button whatever happens to the focus. */
    fun endKey() {
        if (press?.byKey == true) end()
    }

    /** Whether a click runs the action labeled [label], which ends the press that made it. */
    fun runs(label: String): Boolean {
        val meant = press.let { if (it == null || it.stale) settled else it.label }
        end()
        return meant == label
    }

    private class Press(
        val label: String?,
        val byKey: Boolean,
    ) {
        var stale = false
    }
}

/**
 * Tells [presses] where each touch or key press of the button begins and ends, with the [label] it
 * shows then. It takes no events, so the button answers them as usual.
 */
internal fun Modifier.guardsSwaps(
    presses: SwapPresses,
    label: () -> String?,
): Modifier =
    onFocusChanged { if (!it.hasFocus) presses.endKey() }
        .onPreviewKeyEvent {
            if (it.key in CLICK_KEYS) {
                when (it.type) {
                    KeyEventType.KeyDown -> presses.hold(label())
                    KeyEventType.KeyUp -> presses.release()
                }
            }
            false
        }.pointerInput(presses) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                presses.begin(label())
                // The button clicks in the main pass, so the final pass comes after its click.
                do {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                } while (event.changes.any { it.pressed })
                presses.end()
            }
        }

private val CLICK_KEYS = setOf(Key.Enter, Key.NumPadEnter, Key.DirectionCenter, Key.Spacebar)
