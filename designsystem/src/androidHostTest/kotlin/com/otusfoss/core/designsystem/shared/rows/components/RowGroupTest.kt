package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A [GroupRow]'s value must leave the label and the chevron their place. */
@RunWith(RobolectricTestRunner::class)
class RowGroupTest {
    @get:Rule
    val compose = createComposeRule()

    private val longValue = "Birkental community theatre rehearsals and concerts"
    private val longLabel = "Date and time of the appointment at the practice"
    private val date = "Fri 12 Mar, 20:00"

    @Test
    fun aLongValueKeepsTheLabelOnOneLineAndTheChevronInTheRow() {
        show("Calendar", longValue)
        val label = bounds("Calendar")
        val value = bounds(longValue)
        assertEquals(value.height, label.height)
        assertTrue(label.right < value.left)
        assertEquals(chevronStart() - gap(), value.right, absoluteTolerance = 1f)
    }

    @Test
    fun aDateStaysWholeBesideALongLabel() {
        show(longLabel, date)
        val value = bounds(date)
        assertFalse(layout(date).hasVisualOverflow)
        // The label wraps beside it.
        assertTrue(bounds(longLabel).height > value.height)
        assertEquals(chevronStart() - gap(), value.right, absoluteTolerance = 1f)
    }

    private fun show(
        label: String,
        value: String,
    ) = compose.setContent {
        OtusTheme {
            // The theme's surface stretches its child, so the row sits in a box that does not.
            Box {
                GroupRow(
                    Res.drawable.symbol_event,
                    label,
                    onClick = {},
                    Modifier.width(WIDTH.dp),
                    value = value,
                    opens = true,
                    valueTint = FolderColor.Blue.tint,
                )
            }
        }
    }

    private fun bounds(text: String) =
        compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun layout(text: String): TextLayoutResult =
        buildList<TextLayoutResult> {
            compose
                .onNodeWithText(text, useUnmergedTree = true)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(this) }
        }.single()

    private fun gap() = with(compose.density) { SheetTokens.inset.toPx() }

    private fun chevronStart() = with(compose.density) { (WIDTH.dp - SheetTokens.inset - Sizes.iconSize).toPx() }

    private companion object {
        const val WIDTH = 320
    }
}
