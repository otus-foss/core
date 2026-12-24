package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import org.junit.Rule
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A button's menu, frame by frame: it grows out of [corner], which touches its button, and shrinks back into it. */
abstract class MenuMotionTest(
    private val corner: TransformOrigin,
) {
    @get:Rule
    val compose: ComposeContentTestRule = createComposeRule()

    protected var picks: Int = 0

    /** The button with its menu, whose rows are "Contact" and "Label"; picking the last counts in [picks]. */
    @Composable
    protected abstract fun Menu()

    /** Opens or closes the menu. */
    protected abstract fun turn(opens: Boolean)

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
        val before = picks
        tapRow()
        frames(3)
        tapRow()
        frames(SETTLED)

        assertEquals(before + 1, picks)
        assertGone()
    }

    /** Shows the closed menu, and returns where its row lies once it is open. */
    protected fun show(): Rect {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            OtusTheme(OtusPalette.Otus) {
                Menu()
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
    protected fun frames(count: Int) =
        repeat(count) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }

    /** How large the menu is against [rest], which must be the same both ways from its [corner]. */
    private fun scale(rest: Rect): Float {
        val now = row()
        val menu =
            compose
                .onNodeWithText(
                    "Label",
                ).fetchSemanticsNode()
                .layoutInfo.coordinates
                .findRootCoordinates()
                .size
        val x = menu.width * corner.pivotFractionX
        val y = menu.height * corner.pivotFractionY
        val scale = now.width / rest.width
        assertEquals(x + (rest.center.x - x) * scale, now.center.x, 1f, "It leaves its corner: $now")
        assertEquals(y + (rest.center.y - y) * scale, now.center.y, 1f, "It leaves its corner: $now")
        // Positions carry rounding noise, which would make a frame that stands still look like a step.
        return (scale * STEPS_PER_UNIT).roundToInt() / STEPS_PER_UNIT
    }

    /** Checks that no frame moves the menu further than the 240 ms curve does at its fastest. */
    private fun assertSmooth(scales: List<Float>) =
        scales.zipWithNext { a, b -> assertTrue(abs(b - a) < largestStep, "A jump from $a to $b in $scales") }

    private fun assertGone() = assertTrue(!rowShows(), "The menu has gone")

    protected fun rowShows() = compose.onAllNodesWithText("Label").fetchSemanticsNodes().isNotEmpty()

    private fun row(): Rect = compose.onNodeWithText("Label").fetchSemanticsNode().boundsInRoot

    protected fun tapRow() =
        compose.onNodeWithText("Label").performTouchInput {
            down(center)
            up()
        }

    /** The most the menu grows between two frames, wherever in the curve they fall. */
    private val largestStep =
        (0..Motion.BASE_MILLIS - FRAME).maxOf { millis ->
            grown(millis + FRAME) - grown(millis)
        } + TOLERANCE

    private fun grown(millis: Int) =
        (1f - START) * MotionCurve.Standard.easing.transform(millis / Motion.BASE_MILLIS.toFloat())

    protected companion object {
        const val FRAME = 16
        const val SETTLED = 25
        const val START = 0.85f
        const val TOLERANCE = 0.005f
        const val STEPS_PER_UNIT = 10_000f
    }
}
