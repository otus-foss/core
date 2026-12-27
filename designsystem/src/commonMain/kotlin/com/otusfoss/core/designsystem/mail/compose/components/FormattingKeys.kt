package com.otusfoss.core.designsystem.mail.compose.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import com.otusfoss.core.designsystem.mail.compose.elements.RichText
import com.otusfoss.core.designsystem.mail.compose.elements.TextFormat

/**
 * The formats of a [FormattingBar] from a hardware keyboard, which brings up no bar: Ctrl or ⌘ with
 * B, I, or K for a link, with Shift and 7 or 8 for the numbered and bulleted list, and with \ to
 * clear. Put it on the editor of [text], or on what holds it; [onLink] asks for a link's address.
 */
public fun Modifier.formattingKeys(
    text: RichText,
    onLink: () -> Unit,
): Modifier =
    onPreviewKeyEvent { event ->
        val format = event.format() ?: return@onPreviewKeyEvent false
        if (event.type == KeyEventType.KeyDown) text.applyFormat(format, onLink)
        true
    }

/** The format this key asks for; null for one that is no shortcut. Alt is AltGr's, which types. */
private fun KeyEvent.format(): TextFormat? =
    when {
        !(isCtrlPressed || isMetaPressed) || isAltPressed -> null
        isShiftPressed && key == Key.Seven -> TextFormat.Numbers
        isShiftPressed && key == Key.Eight -> TextFormat.Bullets
        isShiftPressed -> null
        key == Key.B -> TextFormat.Bold
        key == Key.I -> TextFormat.Italic
        key == Key.K -> TextFormat.Link
        key == Key.Backslash -> TextFormat.Clear
        else -> null
    }
