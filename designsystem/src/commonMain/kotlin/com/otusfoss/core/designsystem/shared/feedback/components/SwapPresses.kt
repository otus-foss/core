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
 * with no press before it, such as a screen reader's, goes to the action shown then, also while a
 * key is down. The key's own click, once it comes up, still means what it went down on.
 */
internal class SwapPresses(
    first: String?,
) {
    private var shown = first

    /** The label whose action takes presses, or null while a new one settles. */
    private var settled = first

    /** The press of each key that is down, which no click of a finger or a screen reader ends. */
    private val keys = mutableMapOf<Key, Press>()

    /** The press of the key that came up, whose click follows. */
    private var released: Press? = null
    private var touch: Press? = null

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
    }

    fun begin(label: String?) {
        touch = press(label)
    }

    fun end() {
        touch = null
    }

    /** A held key repeats its press, which still means what it meant first. */
    fun hold(
        key: Key,
        label: String?,
    ) {
        keys.getOrPut(key) { press(label) }
    }

    fun release(key: Key) {
        released = keys.remove(key)
    }

    /** A key's release goes where the focus does. A finger stays on the button whatever happens to it. */
    fun endKeys() {
        keys.clear()
        released = null
    }

    /** Whether a click runs the action labeled [label], which ends the press that made it. */
    fun runs(label: String): Boolean {
        val press = released?.also { released = null } ?: touch?.also { touch = null }
        return (if (press == null) settled else press.label) == label
    }

    private fun press(label: String?) = Press(label.takeIf { it == settled })

    private class Press(
        val label: String?,
    )
}

/**
 * Tells [presses] where each touch or key press of the button begins and ends, with the [label] it
 * shows then. It takes no events, so the button answers them as usual.
 */
internal fun Modifier.guardsSwaps(
    presses: SwapPresses,
    label: () -> String?,
): Modifier =
    onFocusChanged { if (!it.hasFocus) presses.endKeys() }
        .onPreviewKeyEvent {
            if (it.key in CLICK_KEYS) {
                when (it.type) {
                    KeyEventType.KeyDown -> presses.hold(it.key, label())
                    KeyEventType.KeyUp -> presses.release(it.key)
                }
            }
            false
        }.pointerInput(presses) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                presses.begin(label())
                try {
                    // The button clicks in the main pass, so the final pass comes after its click.
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Final)
                    } while (event.changes.any { it.pressed })
                } finally {
                    // A change of the window restarts this block, so the finger is gone without lifting.
                    presses.end()
                }
            }
        }

private val CLICK_KEYS = setOf(Key.Enter, Key.NumPadEnter, Key.DirectionCenter, Key.Spacebar)
