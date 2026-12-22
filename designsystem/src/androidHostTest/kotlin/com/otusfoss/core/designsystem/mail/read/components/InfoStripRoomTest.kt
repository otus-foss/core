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
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.feedback.components.InfoStrip
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** How a strip shares its width between its text and its button. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class InfoStripRoomTest {
    @get:Rule
    val compose = createComposeRule()

    private var title by mutableStateOf("Today")
    private var framed by mutableStateOf(true)
    private var fontScale by mutableStateOf(1f)

    @Test
    fun aShortTextLeavesTheButtonItsUsualWidth() {
        show()
        val before = button()
        title = "Tomorrow"
        compose.waitForIdle()
        assertEquals(before, button())
    }

    @Test
    fun theButtonGetsNarrowerBeforeTheTextIsCut() {
        title = "Trial ends Mon 1 Feb"
        show()
        val wide = natural(title)
        assertTrue(text().width >= wide, "The title is cut: ${text().width} of $wide")
        assertTrue(text().right <= button().left)
    }

    @Test
    fun anEndlessTextLeavesTheButtonItsWholeLabel() {
        title = "A newsletter with a name that never seems to come to its end"
        show()
        assertTrue(button().width >= natural(LABEL))
        assertTrue(text().right <= button().left)
    }

    @Test
    fun atLargeTextTheButtonTakesALineOfItsOwn() {
        title = "Trial ends Mon 1 Feb"
        fontScale = 2f
        show()
        assertTrue(button().top >= text().bottom)
        assertTrue(text().width >= natural(title))
    }

    @Test
    fun atLargeTextALongTitleTakesASecondLine() {
        title = "Reminds you Thu 28 Jan, 8:00"
        show()
        val line = text().height
        fontScale = 2f
        compose.waitForIdle()
        assertTrue(text().height > line * 3, "One line of ${text().height}, $line at normal size")
        assertTrue(button().width >= natural(LABEL))
    }

    @Test
    fun atLargeTextAShortTextStaysBesideTheButton() {
        fontScale = 1.3f
        show()
        assertTrue(button().left >= text().right)
    }

    @Test
    fun theButtonStaysInPlaceWhileTheStripLosesItsFrame() {
        title = "Trial ends Mon 1 Feb"
        show()
        val before = button()
        framed = false
        compose.waitForIdle()
        assertEquals(before, button())
        compose.onNodeWithText(title).assertDoesNotExist()
    }

    private fun show() =
        compose.setContent {
            OtusTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                    Box(Modifier.width(STRIP_WIDTH)) {
                        InfoStrip(
                            Res.drawable.symbol_event,
                            title,
                            "In 8 days",
                            UiAction(LABEL, Res.drawable.symbol_event) {},
                            framed = framed,
                        )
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

    private fun text(): Rect = bounds(title)

    private fun button(): Rect = bounds(LABEL)

    private fun bounds(text: String): Rect =
        compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private companion object {
        const val LABEL = "Remind me"

        /** A strip on a 360 dp phone. */
        val STRIP_WIDTH = 344.dp
    }
}
