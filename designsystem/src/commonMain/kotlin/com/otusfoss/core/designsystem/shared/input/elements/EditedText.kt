package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * Keeps the cursor of a field whose owner keeps only the text. It starts after the text, where typing
 * goes on, and stays there until the user moves it.
 */
internal class EditedText(
    text: String,
) {
    private var value by mutableStateOf(TextFieldValue(text, text.end))

    /** The owner's [text] with the cursor in it. The owner can change it as well, such as to clear it. */
    @Composable
    fun shown(text: String): TextFieldValue {
        val cursor = if (value.selection == value.text.end) text.end else value.selection
        val shown = value.copy(text, cursor)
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

private val String.end get() = TextRange(length)
