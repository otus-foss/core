package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_label
import com.otusfoss.core.designsystem.resources.symbol_more_horiz
import com.otusfoss.core.designsystem.resources.symbol_person
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.tokens.overlays.MenuTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The options menu, frame by frame: it grows out of its button's corner and shrinks back into it. */
@RunWith(RobolectricTestRunner::class)
class OptionsMenuMotionTest {
    @get:Rule
    val compose = createComposeRule()

    private var open by mutableStateOf(false)
    private var picks = 0

    @Test
    fun itGrowsFromItsButtonAndClosingRetracesIt() {
        val rest = show()
        val opening = play(true, rest)
        val closing = play(false, rest)

        // The first frames stand still, while the change composes and the animation starts.
        val steps = opening.distinct()
        assertEquals(START, steps.first(), TOLERANCE)
        assertEquals(1f, steps.last(), TOLERANCE)
        assertEquals(Motion.BASE_MILLIS / FRAME, steps.size - 1, "It takes the whole time: $opening")
        assertSmooth(opening)
        assertEquals(steps.size, closing.distinct().size, "It leaves as fast as it came: $closing")
        closing.distinct().zip(steps.reversed()).forEach { (left, entered) -> assertEquals(entered, left, TOLERANCE) }
        assertGone()
    }

    @Test
    fun aQuickSecondTapTurnsItAroundWhereItIs() {
        val rest = show()
        val opening = play(true, rest, frames = 8)
        val closing = play(false, rest, frames = 7)
        val reopening = play(true, rest)

        assertSmooth(opening + closing + reopening)
        assertTrue(closing.last() < closing.max(), "It turns back: $closing")
        assertTrue(closing.last() > START, "It has not closed yet: $closing")
        assertEquals(1f, reopening.last(), TOLERANCE)
    }

    @Test
    fun aDoubleTapOnARowActsOnce() {
        show()
        turn(true)
        frames(SETTLED)
        tapRow()
        frames(3)
        tapRow()
        frames(SETTLED)

        assertEquals(1, picks)
        assertGone()
    }

    /** The menu learns its room only after its first layout, and its window's height decides on which side it opens. */
    @Test
    @Config(qualifiers = "w360dp-h360dp-xhdpi")
    fun aMenuTallerThanTheWindowTakesItsFinalHeightAtOnce() {
        show(List(12) { OptionsItem.Action(UiAction(if (it == 0) "Label" else "Label $it") {}) })
        turn(true)
        val heights =
            List(SETTLED) {
                frames(1)
                if (rowShows()) {
                    compose
                        .onAllNodes(isRoot())
                        .onLast()
                        .fetchSemanticsNode()
                        .size.height
                } else {
                    null
                }
            }.filterNotNull()

        // Nothing is drawn yet in the first frame.
        assertEquals(listOf(heights.last()), heights.drop(1).distinct(), "Its height changes: $heights")
    }

    /** Shows the closed menu of [items], and returns where its row lies once it is open. */
    private fun show(items: List<OptionsItem> = this.items): Rect {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            OtusTheme(OtusPalette.Otus) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopEnd) {
                    Box {
                        IconButton("More", {}) { Symbol(Res.drawable.symbol_more_horiz) }
                        OptionsMenu(items, open) { open = false }
                    }
                }
            }
        }
        turn(true)
        frames(SETTLED)
        val rest = row()
        turn(false)
        frames(SETTLED)
        assertGone()
        return rest
    }

    /** Opens or closes the menu, and returns its scale in each of the next [frames]. */
    private fun play(
        opens: Boolean,
        rest: Rect,
        frames: Int = SETTLED,
    ): List<Float> {
        turn(opens)
        return List(frames) {
            frames(1)
            if (rowShows()) scale(rest) else START
        }
    }

    /** The menu lies in a window of its own, which attaches only when the test idles between two frames. */
    private fun frames(count: Int) =
        repeat(count) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }

    private fun turn(opens: Boolean) = compose.runOnIdle { open = opens }

    /** How large the menu is against [rest], which must be the same both ways from its top end corner. */
    private fun scale(rest: Rect): Float {
        val now = row()
        val end = with(compose.density) { MenuTokens.optionsMenuWidth.toPx() }
        val across = (end - now.left) / (end - rest.left)
        val down = now.bottom / rest.bottom
        assertEquals(across, down, TOLERANCE, "It leaves its corner: $now")
        return across
    }

    /** Checks that no frame moves the menu further than the 240 ms curve does at its fastest. */
    private fun assertSmooth(scales: List<Float>) =
        scales.zipWithNext { a, b -> assertTrue(abs(b - a) < largestStep, "A jump from $a to $b in $scales") }

    private fun assertGone() = assertTrue(!rowShows(), "The menu has gone")

    private fun rowShows() = compose.onAllNodesWithText("Label").fetchSemanticsNodes().isNotEmpty()

    private fun row(): Rect = compose.onNodeWithText("Label").fetchSemanticsNode().boundsInRoot

    private fun tapRow() =
        compose.onNodeWithText("Label").performTouchInput {
            down(center)
            up()
        }

    private val items =
        listOf(
            OptionsItem.Action(UiAction("Contact", Res.drawable.symbol_person) {}),
            OptionsItem.Action(UiAction("Label", Res.drawable.symbol_label) { picks++ }),
        )

    /** The most the menu grows between two frames, wherever in the curve they fall. */
    private val largestStep =
        (0..Motion.BASE_MILLIS - FRAME).maxOf { millis ->
            grown(millis + FRAME) - grown(millis)
        } + TOLERANCE

    private fun grown(millis: Int) =
        (1f - START) * MotionCurve.Standard.easing.transform(millis / Motion.BASE_MILLIS.toFloat())

    private companion object {
        const val FRAME = 16
        const val SETTLED = 25
        const val START = 0.85f
        const val TOLERANCE = 0.005f
    }
}
