package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** How an item shares its width between its words and its button. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MailItemRoomTest {
    @get:Rule
    val compose = createComposeRule()

    private var title by mutableStateOf("Due Fri 29 Jan")
    private var detail by mutableStateOf("In 5 days")
    private var whole by mutableStateOf(true)
    private var fontScale by mutableStateOf(1f)
    private var width by mutableStateOf(PHONE)

    @Test
    fun wordsThatFitStandBesideTheButton() {
        show()
        assertTrue(detail().top >= title().bottom)
        assertTrue(title().right <= button().left)
        assertTrue(title().width >= natural(title))
        assertTrue(detail().width >= natural(detail))
    }

    @Test
    fun aTitleTooLongForItMovesTheButtonRatherThanFade() {
        title = "Trial ends Mon 1 Feb 2028"
        width = NARROW
        show()
        assertTrue(button().top >= detail().bottom, "${button()} beside ${title()} in ${item()}")
        assertTrue(title().width >= natural(title))
    }

    @Test
    fun aDetailTooLongForItMovesTheButtonRatherThanFade() {
        detail = "Reminds you Thu 28 Jan 2028, 18:00"
        show()
        assertTrue(button().top >= detail().bottom)
        assertTrue(detail().width >= natural(detail))
    }

    @Test
    fun aDetailWiderThanTheItemTakesASecondRow() {
        detail = "Reminds you Wed 26 Jan 2028, 23:55, two days before it is due"
        width = NARROW
        show()
        assertTrue(detail().height > title().height * 3 / 2, "One row of ${detail().height}")
        assertTrue(button().top >= detail().bottom)
    }

    @Test
    fun anyOtherItemKeepsItsButtonBesideTheWords() {
        whole = false
        title = "A newsletter with a name that never seems to come to its end"
        show()
        assertTrue(title().width < natural(title))
        assertTrue(title().right <= button().left)
        assertTrue(button().width >= natural(LABEL))
    }

    @Test
    fun atLargeTextTheButtonTakesARowOfItsOwn() {
        title = "Trial ends Mon 1 Feb"
        fontScale = 2f
        show()
        assertTrue(button().top >= title().bottom)
        assertTrue(title().width >= natural(title))
    }

    @Test
    fun atLargeTextALongDetailTakesASecondRow() {
        detail = LONG_DETAIL
        show()
        val row = detail().height
        fontScale = 2f
        width = NARROW
        compose.waitForIdle()
        assertTrue(detail().height > row * 3, "One row of ${detail().height}, $row at normal size")
        assertTrue(button().width >= natural(LABEL))
    }

    @Test
    fun aButtonThatGoesUnderTheWordsOpensItsRowGradually() {
        show()
        val before = item().height
        compose.mainClock.autoAdvance = false
        detail = "Reminds you Thu 28 Jan 2028, 18:00"
        val heights = List(FRAMES) { compose.mainClock.advanceTimeByFrame().let { item().height } }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        val after = item().height
        assertTrue(after > before)
        assertTrue(heights.any { it > before && it < after }, "$before to $after at once: $heights")
        assertEquals(heights.sorted(), heights)
    }

    private fun show() =
        compose.setContent {
            OtusTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                    // The theme's surface stretches its child, so the item's box sits in one that does not.
                    Box {
                        Box(Modifier.width(width)) {
                            MailItem(
                                Res.drawable.symbol_event,
                                title,
                                Modifier.testTag(ITEM),
                                detail = detail,
                                action = UiAction(LABEL) {},
                                whole = whole,
                            )
                        }
                    }
                }
            }
        }

    /** The text's box ends with its characters, so a cut one is narrower than its natural width. */
    private fun natural(text: String): Float {
        val layouts = mutableListOf<TextLayoutResult>()
        compose
            .onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        return layouts.single().multiParagraph.maxIntrinsicWidth
    }

    private fun title(): Rect = bounds(title)

    private fun detail(): Rect = bounds(detail)

    private fun button(): Rect = bounds(LABEL)

    private fun item(): Rect = compose.onNodeWithTag(ITEM).fetchSemanticsNode().boundsInRoot

    private fun bounds(text: String): Rect =
        compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private companion object {
        const val ITEM = "item"
        const val FRAMES = 30
        const val LABEL = "Remind me"
        const val LONG_DETAIL = "Reminds you today, 18:00"

        /** Items on a 360 dp and on a 320 dp phone. */
        val PHONE = 328.dp
        val NARROW = 288.dp
    }
}
