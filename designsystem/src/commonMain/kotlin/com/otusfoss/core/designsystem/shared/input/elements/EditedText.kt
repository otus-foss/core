package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * Keeps the cursor of a field whose owner keeps only the text. The cursor starts after the text if
 * [atEnd], where typing goes on. Otherwise it starts before it: a field scrolls to its cursor, so a long
 * value shows its beginning.
 */
internal class EditedText(
    text: String,
    atEnd: Boolean,
) {
    private var value by mutableStateOf(TextFieldValue(text, TextRange(if (atEnd) text.length else 0)))

    /** The owner's [text] with the cursor in it. The owner can change it as well, such as to clear it. */
    @Composable
    fun shown(text: String): TextFieldValue {
        val shown = value.copy(text = text)
        SideEffect { value = shown }
        return shown
    }

    /** Takes [next], and passes its text to [onChange] when that is another. */
    fun type(
        next: TextFieldValue,
        onChange: (String) -> Unit,
    ) {
        val changed = next.text != value.text
        value = next
        if (changed) onChange(next.text)
    }
}
