package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.controls.components.ButtonPair
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.overlays.DialogTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.wholeLineStyle

/**
 * Asks before a destructive change, such as removing an account or deleting a folder. [message]
 * says what will happen and what is kept; leave it out when the title says it all. Cancel, or
 * [dismissLabel], Back, and the scrim change nothing; [confirmLabel] closes the popup and then
 * runs [onConfirm]. An [alternative], such as Send anyway, takes Cancel's place and also closes the
 * popup first; Back and the scrim are then the ways to change nothing. [onCancel] runs after
 * [onDismiss] when the user picks a way that changes nothing.
 */
@Composable
public fun ConfirmDialog(
    title: String,
    message: String?,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "Cancel",
    alternative: UiAction? = null,
    onCancel: () -> Unit = {},
) {
    val closeThen = { action: () -> Unit ->
        onDismiss()
        action()
    }
    val buttons = @Composable {
        ButtonPair(
            UiAction(alternative?.label ?: dismissLabel) { closeThen(alternative?.onClick ?: onCancel) },
            UiAction(confirmLabel) { closeThen(onConfirm) },
            Modifier.padding(top = DialogTokens.buttonsGap),
        )
    }
    DialogFrame(title, { closeThen(onCancel) }, buttons) {
        if (message != null) {
            Text(message, color = OtusColors.text2, style = wholeLineStyle(TypeScale.label, DialogTokens.messageLine))
        }
    }
}
