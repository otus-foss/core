package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import com.otusfoss.core.designsystem.shared.controls.components.ButtonPair
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/**
 * Asks before a destructive change, such as removing an account or deleting a folder. [message]
 * says what will happen and what is kept; leave it out when the title says it all. Cancel, or
 * [dismissLabel], Back, and the scrim change nothing; [confirmLabel] closes the popup and then
 * runs [onConfirm].
 */
@Composable
public fun ConfirmDialog(
    title: String,
    message: String?,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "Cancel",
) {
    DialogFrame(title, onDismiss) {
        if (message != null) Text(message, color = OtusColors.text2, fontSize = TypeScale.label)
        val confirm = {
            onDismiss()
            onConfirm()
        }
        ButtonPair(UiAction(dismissLabel, onClick = onDismiss), UiAction(confirmLabel, onClick = confirm))
    }
}
