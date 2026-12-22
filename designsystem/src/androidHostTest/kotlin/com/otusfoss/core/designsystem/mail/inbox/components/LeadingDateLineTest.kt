package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Where a date that leads its row stands, and that none of it is ever cut. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h800dp-mdpi")
class LeadingDateLineTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun atNormalTextALongDateStandsBesideTheTitle() {
        show(328.dp)

        assertEquals(bounds(TITLE).center.y, bounds(DATE).center.y, absoluteTolerance = 1f)
    }

    @Test
    fun atLargeTextALongDateTakesALineAtTheEnd() {
        show(328.dp, fontScale = 2f)

        assertTrue(bounds(DATE).top >= bounds(TITLE).bottom, "${bounds(DATE)} under ${bounds(TITLE)}")
        assertEquals(bounds(TITLE).right, bounds(DATE).right, absoluteTolerance = 1f)
        assertFalse(layout(DATE).hasVisualOverflow)
    }

    @Test
    fun aDateWiderThanItsOwnLineWrapsInsteadOfBeingCut() {
        show(248.dp, fontScale = 2f)

        assertTrue(layout(DATE).lineCount > 1)
        assertFalse(layout(DATE).hasVisualOverflow)
    }

    @Test
    fun aWrappedDateEndsWhereTheOthersDo() {
        show(248.dp, fontScale = 2f)

        val wrapped = layout(DATE)
        repeat(wrapped.lineCount) {
            assertEquals(wrapped.size.width.toFloat(), wrapped.getLineRight(it), absoluteTolerance = 1f)
        }
    }

    @Test
    fun aWrappedDateEndsAtTheLeftInARightToLeftLayout() {
        show(248.dp, fontScale = 2f, direction = LayoutDirection.Rtl)

        val wrapped = layout(DATE)
        assertTrue(wrapped.lineCount > 1)
        repeat(wrapped.lineCount) { assertEquals(0f, wrapped.getLineLeft(it), absoluteTolerance = 1f) }
    }

    private fun show(
        width: Dp,
        fontScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
    ) = compose.setContent {
        val row =
            CompactRowText(
                first = RowLine(listOf(RowTextPart(TITLE))),
                second = RowLine(listOf(RowTextPart("Skizze"))),
                trailing = DATE,
                trailingLeads = true,
            )
        OtusTheme {
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, fontScale),
                LocalLayoutDirection provides direction,
            ) {
                Box {
                    CompactContentRow(row, read = false, onClick = {}, modifier = Modifier.width(width)) {
                        Box(Modifier.width(40.dp))
                    }
                }
            }
        }
    }

    private fun node(text: String): SemanticsNode =
        compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()

    private fun bounds(text: String): Rect = node(text).boundsInRoot

    private fun layout(text: String): TextLayoutResult =
        buildList { node(text).config[SemanticsActions.GetTextLayoutResult].action?.invoke(this) }.single()

    private companion object {
        const val TITLE = "Your trial of the studio plan ends soon"
        const val DATE = "Trial ends 1 Feb 2028"
    }
}
