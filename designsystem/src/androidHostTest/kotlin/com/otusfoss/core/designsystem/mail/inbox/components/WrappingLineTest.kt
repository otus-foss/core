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
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.rows.components.EntryTaps
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Where a leading date and a quick use stand, and that neither is cut nor leaves its line too little. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h800dp-mdpi")
class WrappingLineTest {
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
        assertUncut(DATE)
    }

    @Test
    fun aDateWiderThanItsOwnLineWrapsInsteadOfBeingCut() {
        show(248.dp, fontScale = 2f)

        assertTrue(layout(DATE).lineCount > 1)
        assertUncut(DATE)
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

    @Test
    fun aQuickUseStandsBesideTheSender() {
        show(328.dp)

        assertEquals(bounds(SENDER).center.y, quickUse().center.y, absoluteTolerance = 1f)
    }

    @Test
    fun atLargeTextALongQuickUseTakesALineAtTheEnd() {
        show(328.dp, fontScale = 2f)

        assertTrue(quickUse().top >= bounds(SENDER).bottom, "${quickUse()} under ${bounds(SENDER)}")
        assertUncut(SENDER)
    }

    private fun show(
        width: Dp,
        fontScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
    ) = compose.setContent {
        val row =
            CompactRowText(
                first = RowLine(TITLE),
                second = RowLine(SENDER),
                trailing = DATE,
                end = RowEnd.QuickUse(UiAction(USE) {}),
                trailingLeads = true,
            )
        OtusTheme {
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, fontScale),
                LocalLayoutDirection provides direction,
            ) {
                Box {
                    CompactContentRow(row, read = false, EntryTaps({}), Modifier.width(width)) {
                        Box(Modifier.width(40.dp))
                    }
                }
            }
        }
    }

    private fun node(text: String): SemanticsNode =
        compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()

    private fun bounds(text: String): Rect = node(text).boundsInRoot

    /** The pill keeps its label's text inside for its crossfade, so the outer node counts. */
    private fun quickUse(): Rect =
        compose
            .onAllNodesWithText(USE, useUnmergedTree = true)
            .onFirst()
            .fetchSemanticsNode()
            .boundsInRoot

    /**
     * The semantics lay the text out again at the most width it could have, and then report a
     * narrower text as overflowing, so this measures its lines.
     */
    private fun assertUncut(text: String) =
        with(layout(text)) {
            repeat(
                lineCount,
            ) { assertTrue(getLineRight(it) - getLineLeft(it) <= size.width, "$text is cut in line $it") }
            assertTrue(getLineBottom(lineCount - 1) <= size.height, "$text is cut at its foot")
        }

    private fun layout(text: String): TextLayoutResult =
        buildList { node(text).config[SemanticsActions.GetTextLayoutResult].action?.invoke(this) }.single()

    private companion object {
        const val TITLE = "Your trial of the studio plan ends soon"
        const val DATE = "Trial ends 1 Feb 2028"
        const val SENDER = "Skizze Studio"
        const val USE = "Trial ends tomorrow"
    }
}
