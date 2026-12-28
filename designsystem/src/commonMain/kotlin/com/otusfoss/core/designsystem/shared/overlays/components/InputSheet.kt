package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.input.elements.InputField
import com.otusfoss.core.designsystem.shared.input.elements.InputNote
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetFieldInset
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens

/**
 * A [SheetFrame] with one text field, such as a new name, focused when it opens. Its header button
 * reads [confirmLabel], passes the text to [onConfirm], and closes; [problem] explains why the text
 * cannot be used and disables that button; an untouched field shows no error yet. [beforeConfirm] is
 * asked on a tap, before the sheet slides away: a message from it, such as why the text could not be
 * saved, keeps the sheet open and shows under the field until the text changes.
 */
@Composable
public fun InputSheet(
    title: String,
    label: String,
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    initial: String = "",
    problem: (String) -> String? = { null },
    beforeConfirm: (String) -> String? = { null },
) {
    var value by rememberSaveable { mutableStateOf(initial) }
    var refusal by remember { mutableStateOf<String?>(null) }
    // The field still takes typing while the sheet slides away, so the text checked on the tap is the one saved.
    var accepted by remember { mutableStateOf(initial) }
    val error = problem(value).takeIf { value != initial } ?: refusal
    SheetFrame(
        title,
        onDismiss,
        done =
            UiAction(confirmLabel, enabled = problem(value) == null, onClick = {
                onConfirm(accepted)
                onDismiss()
            }),
        beforeDone = {
            accepted = value
            refusal = beforeConfirm(accepted)
            refusal == null
        },
    ) {
        InputField(
            label,
            value,
            {
                value = it
                refusal = null
            },
            Modifier.padding(bottom = SheetTokens.inset).sheetFieldInset(),
            note = error?.let { InputNote(it, announced = true) },
            startsFocused = true,
        )
    }
}
