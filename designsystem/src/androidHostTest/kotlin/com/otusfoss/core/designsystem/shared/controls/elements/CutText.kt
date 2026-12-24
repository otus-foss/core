package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextOverflow
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Asserts that [text] is longer than its room, and neither ends in "…" nor stops at a hard edge. */
internal fun SemanticsNodeInteractionsProvider.assertFades(text: String) {
    val layout = layoutOf(text)
    assertTrue(layout.hasVisualOverflow, "$text fits")
    // Asked of the input: the layout the semantics rebuild does not always show an ellipsis.
    assertEquals(TextOverflow.Visible, layout.layoutInput.overflow, text)
}

/** Asserts that [text] takes several lines and shows all of them. */
internal fun SemanticsNodeInteractionsProvider.assertWraps(text: String) {
    val layout = layoutOf(text)
    assertTrue(layout.lineCount > 1, "$text fits on one line")
    assertTrue(!layout.hasVisualOverflow, "$text is cut")
}

private fun SemanticsNodeInteractionsProvider.layoutOf(text: String): TextLayoutResult {
    val layouts = mutableListOf<TextLayoutResult>()
    onNodeWithText(text, useUnmergedTree = true)
        .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
    return layouts.single()
}
