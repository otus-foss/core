package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A text that does not fit follows its cursor, which stays on screen in its own full color. */
@RunWith(RobolectricTestRunner::class)
class InputBoxCursorTest {
    @get:Rule
    val compose = createComposeRule()

    private var value by mutableStateOf(LONG)
    private var width by mutableStateOf(240.dp)

    @Test
    fun endAndHomeBringTheCursorIntoView() {
        field()
        press(Key.MoveEnd)
        assertCursor(RIGHT_HALF)
        press(Key.MoveHome)
        assertCursor(LEFT_HALF)
    }

    @Test
    fun everyArrowPressKeepsTheCursorInView() {
        field()
        press(Key.MoveEnd)
        repeat(LONG.length) {
            press(Key.DirectionLeft)
            assertCursor()
        }
        repeat(LONG.length) {
            press(Key.DirectionRight)
            assertCursor()
        }
    }

    @Test
    fun aSelectionSetByCodeIsFollowed() {
        field()
        for (at in listOf(LONG.length, 0, 30, 8, LONG.length - 3)) {
            node().performTextInputSelection(TextRange(at))
            assertCursor()
        }
    }

    @Test
    fun typingInTheMiddleKeepsTheCursorInViewAndReportsTheText() {
        field()
        node().performTextInputSelection(TextRange(12))
        repeat(20) {
            node().performTextInput("abc")
            assertCursor()
        }
        compose.runOnIdle { assertEquals(LONG.take(12) + "abc".repeat(20) + LONG.drop(12), value) }
    }

    @Test
    fun aPasswordFollowsItsCursorToo() {
        field(kind = InputKind.Password)
        press(Key.MoveEnd)
        assertCursor(RIGHT_HALF)
        press(Key.MoveHome)
        assertCursor(LEFT_HALF)
        node().performTextInputSelection(TextRange(25))
        node().performTextInput("x")
        assertCursor()
    }

    @Test
    fun latinTextInARightToLeftLayoutIsFollowed() {
        field(direction = LayoutDirection.Rtl)
        for (at in listOf(LONG.length, 0, 30, LONG.length)) {
            node().performTextInputSelection(TextRange(at))
            assertCursor()
        }
    }

    @Test
    fun rightToLeftTextIsFollowed() {
        value = HEBREW
        field(direction = LayoutDirection.Rtl)
        for (at in listOf(HEBREW.length, 0, 30, HEBREW.length)) {
            node().performTextInputSelection(TextRange(at))
            assertCursor()
        }
    }

    @Test
    fun theCursorStaysInViewAsTheFieldGrowsAndShrinks() {
        field()
        press(Key.MoveEnd)
        compose.runOnIdle { width = 320.dp }
        assertCursor(RIGHT_HALF)
        compose.runOnIdle { width = 180.dp }
        assertCursor(RIGHT_HALF)
    }

    @Test
    fun largeTextFollowsTheCursor() {
        field(fontScale = 2f)
        press(Key.MoveEnd)
        assertCursor(RIGHT_HALF)
        press(Key.MoveHome)
        assertCursor(LEFT_HALF)
        node().performTextInputSelection(TextRange(30))
        assertCursor()
    }

    @Test
    fun whatIsTypedIsReportedBeforeAnythingElseRuns() {
        value = ""
        field()
        compose.mainClock.autoAdvance = false
        var seen: String? = null
        node().performSemanticsAction(SemanticsActions.InsertTextAtCursor) { insert ->
            insert(AnnotatedString("ada"))
            seen = value
        }
        assertEquals("ada", seen)
    }

    @Test
    fun aValueTheCallerKeepsShorterWins() {
        value = "1234"
        compose.setContent {
            OtusTheme { InputBox(value, { value = it.take(4) }, "Field", InputLook(), Modifier.width(width)) }
        }
        node().performSemanticsAction(SemanticsActions.RequestFocus)
        node().performTextInput("5")
        node().performTextInput("6")
        compose.runOnIdle { assertEquals("1234", value) }
        node().assertTextEquals("1234", includeEditableText = true)
    }

    @Test
    fun aDragThatLeavesTheCursorByAnEdgeDoesNotFadeIt() {
        field()
        // From the start to far along, so that the cursor stands just inside the right side.
        node().performTextInputSelection(TextRange(0))
        node().performTextInputSelection(TextRange(45))
        val byTheEdge = 16.dp
        node().performTouchInput {
            down(center)
            moveBy(Offset(viewConfiguration.touchSlop + byTheEdge.toPx(), 0f))
            up()
        }
        assertCursor(0.75f..1f)
    }

    @Test
    fun aCursorMovedWhileAFingerDragsStillKeepsClearOfTheEdgeAfterwards() {
        field()
        select(0)
        select(45)
        val usual = cursorAt()
        node().performTouchInput {
            down(center)
            moveBy(Offset(viewConfiguration.touchSlop + 16.dp.toPx(), 0f))
        }
        // Out of view under the drag, whose scroll refuses the field's own.
        select(0)
        node().performTouchInput { up() }
        select(45)
        assertEquals(usual, cursorAt(), absoluteTolerance = 0.01f)
    }

    @Test
    fun tapsOnOneSpotNearAnEdgeLeaveTheTextUnderTheFinger() {
        field()
        press(Key.MoveHome)
        val placed =
            List(3) {
                node().performTouchInput { click(Offset(right - 24.dp.toPx(), centerY)) }
                compose.mainClock.advanceTimeBy(1_000)
                node().fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange]
            }
        assertEquals(1, placed.distinct().size, "one spot put the cursor at $placed")
    }

    private fun select(at: Int) = node().performTextInputSelection(TextRange(at))

    private fun field(
        kind: InputKind = InputKind.Text,
        direction: LayoutDirection = LayoutDirection.Ltr,
        fontScale: Float = 1f,
    ) {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalLayoutDirection provides direction,
                LocalDensity provides Density(density.density, fontScale),
            ) {
                OtusTheme { InputBox(value, { value = it }, "Field", InputLook(kind = kind), Modifier.width(width)) }
            }
        }
        node().performSemanticsAction(SemanticsActions.RequestFocus)
    }

    private fun node() = compose.onNodeWithContentDescription("Field")

    private fun press(key: Key) {
        node().performKeyInput { pressKey(key) }
    }

    /** The cursor is drawn in its own color, unfaded, [within] that share of the field's width. */
    private fun assertCursor(within: ClosedFloatingPointRange<Float> = 0f..1f) {
        val share = cursorAt()
        assertTrue(share in within, "cursor at $share of the width, not in $within")
    }

    /** Where the cursor is drawn in its own color, as a share of the field's width. */
    private fun cursorAt(): Float {
        val image = node().captureToImage().toPixelMap()
        val cursor = OtusPalette.Otus.accentLight
        val at =
            (0 until image.width).firstOrNull { x ->
                (0 until image.height).any { y ->
                    val pixel = image[x, y]
                    abs(pixel.red - cursor.red) < TOLERANCE &&
                        abs(pixel.green - cursor.green) < TOLERANCE &&
                        abs(pixel.blue - cursor.blue) < TOLERANCE
                }
            }
        assertTrue(at != null, "no cursor in view")
        return at.toFloat() / image.width
    }

    private companion object {
        const val LONG = "ada.lovelace@analytical-engine.example.com/notes/first-program"
        const val HEBREW = "שלום עולם זהו טקסט ארוך מאוד שלא נכנס בשדה אחד קטן בכלל"
        const val TOLERANCE = 0.02f
        val LEFT_HALF = 0f..0.5f
        val RIGHT_HALF = 0.5f..1f
    }
}
