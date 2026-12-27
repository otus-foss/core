package com.otusfoss.core.designsystem.mail.compose.elements

import androidx.compose.ui.text.TextRange
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi

/** Any one character; the editor records typing for undo, but not [insert]'s HTML. */
private const val TYPED = "x"

private const val BLANK_LINE = "<br><br>"

/**
 * Puts [html] at the cursor, or after the selection, and leaves the cursor after it and the editor
 * focused. Nothing written is replaced. At the end of a line with text, [html] starts its own
 * paragraph after a blank line. Anywhere else, such as on an empty line or mid-sentence, it goes in
 * where the cursor is. Text that never had focus takes it at its end. One undo takes it out again.
 */
@OptIn(ExperimentalRichTextApi::class)
public fun RichText.insert(html: String) {
    val focused = active?.takeIf { it in blocks }
    val block = focused ?: blocks.last() as RichBlock.Text
    val state = block.state
    // [before] with a line break between paragraphs, where the editor's own text has a space.
    val before = state.toText()
    val at = focused?.let { state.selection.max } ?: before.length
    val endsLine = at > 0 && before[at - 1] != '\n' && before.getOrElse(at) { '\n' } == '\n'
    // Typing and deleting a character around the insert gives undo a step that spans all three.
    state.history.group {
        state.addTextAtIndex(at, TYPED)
        // In empty text the HTML goes in before the typed character: after it, a list's first item joins its line.
        val into = if (before.isEmpty()) at else at + TYPED.length
        state.insertHtml(if (endsLine) BLANK_LINE + html else html, into)
        val typed = if (before.isEmpty()) state.annotatedString.text.length - TYPED.length else at
        state.removeTextRange(TextRange(typed, typed + TYPED.length))
    }
    state.selection = TextRange(at + state.annotatedString.text.length - before.length)
    active = block
    focusNext = block
}
