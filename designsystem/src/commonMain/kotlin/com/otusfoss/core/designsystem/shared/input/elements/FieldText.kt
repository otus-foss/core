package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.TextRange

/** A text field's [state], and the [input] step through which what the user types is reported. */
internal class FieldText(
    val state: TextFieldState,
    val input: InputTransformation,
)

/**
 * The text of a field that shows [value] and reports what the user types to [onValueChange], as
 * part of the edit, so a tap or a recreation right after it finds the caller up to date. A caller
 * that keeps another value than the typed one, such as a shortened title, wins.
 */
@Composable
internal fun rememberFieldText(
    value: String,
    onValueChange: (String) -> Unit,
): FieldText {
    val state = remember { TextFieldState(value) }
    val report by rememberUpdatedState(onValueChange)
    var agreed by remember { mutableStateOf(value) }
    // Read here, so that typing composes again and a value the caller kept comes back.
    val last = agreed
    SideEffect {
        if (value != last) {
            state.show(value)
            agreed = value
        }
    }
    val tell =
        remember {
            { text: String ->
                if (text != agreed) {
                    agreed = text
                    report(text)
                }
            }
        }
    // An edit that skips the input step, such as an undo, is told after it.
    LaunchedEffect(state) { snapshotFlow { state.text.toString() }.collect { tell(it) } }
    return remember(state) { FieldText(state, InputTransformation { tell(asCharSequence().toString()) }) }
}

/**
 * Puts [value] in place of the text. A cursor that was after the text stays after it, such as when a picked
 * suggestion completes it, and any other stays where it was, as far as it still can.
 */
private fun TextFieldState.show(value: String) {
    if (text.toString() == value) return
    val before = selection
    val follows = text.isNotEmpty() && before.min == text.length
    edit {
        replace(0, length, value)
        selection =
            if (follows) {
                TextRange(length)
            } else {
                TextRange(before.start.coerceAtMost(length), before.end.coerceAtMost(length))
            }
    }
}
