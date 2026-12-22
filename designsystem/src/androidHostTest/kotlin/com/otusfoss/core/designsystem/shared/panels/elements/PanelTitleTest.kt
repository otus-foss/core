package com.otusfoss.core.designsystem.shared.panels.elements

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PanelTitleTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aTitleOnOneLineThatDoesNotFitIsClippedToFadeAndNeverEllipsized() {
        val title = "Exhibition walkthrough with the printers and the two lenders"
        compose.setContent { PanelTitle(title, Modifier.width(120.dp)) }
        val layouts = mutableListOf<TextLayoutResult>()

        compose.onNodeWithText(title).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }

        assertTrue(layouts.single().hasVisualOverflow)
        assertFalse(layouts.single().isLineEllipsized(0))
    }
}
