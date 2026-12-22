package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.input.elements.InputField
import com.otusfoss.core.designsystem.shared.input.elements.InputNote
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * A [SheetFrame] with one text field, such as a new name, focused when it opens. Its header button
 * reads [confirmLabel], passes the text to [onConfirm], and closes; [problem] explains why the text
 * cannot be used and disables that button; an untouched field shows no error yet. The button is
 * [confirmIcon], or without one its label. [beforeConfirm] is asked on a tap, before the sheet slides
 * away: a message from it, such as why the text could not be saved, keeps the sheet open and shows
 * under the field until the text changes.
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
    confirmIcon: DrawableResource? = Res.drawable.symbol_check,
    beforeConfirm: (String) -> String? = { null },
) {
    var value by rememberSaveable { mutableStateOf(initial) }
    val focus = remember { FocusRequester() }
    var refusal by remember { mutableStateOf<String?>(null) }
    val error = problem(value).takeIf { value != initial } ?: refusal
    SheetFrame(
        title,
        onDismiss,
        done =
            UiAction(confirmLabel, enabled = problem(value) == null, onClick = {
                onConfirm(value)
                onDismiss()
            }),
        doneIcon = confirmIcon,
        beforeDone = {
            refusal = beforeConfirm(value)
            refusal == null
        },
    ) {
        // Asked from inside the sheet: as a page of another sheet, its field composes later than this.
        LaunchedEffect(focus) { focus.requestFocus() }
        InputField(
            label,
            value,
            {
                value = it
                refusal = null
            },
            Modifier
                .sheetInset()
                .padding(bottom = SheetTokens.inset)
                .focusRequester(focus),
            note = error?.let { InputNote(it, announced = true) },
        )
    }
}
