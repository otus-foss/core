package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

/** The double tap zoom, one frame at a time. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-mdpi")
class ZoomMotionTest {
    @get:Rule
    val compose = createComposeRule()

    private val tap = Offset(90f, 230f)
    private val frames = mutableListOf<Rect>()

    @Test
    fun theZoomGrowsEvenlyFromTheFitToItsEnd() {
        show()
        doubleTap()
        sample(20)
        assertNear(360f, frames.first().width, tolerance = 40f)
        assertTrue(frames[frames.size / 3].width in 380f..890f, "no middle: ${widths()}")
        assertNear(900f, frames.last().width)
        assertTrue(frames.zipWithNext().all { (a, b) -> b.width >= a.width - 0.5f }, "turns back: ${widths()}")
        assertTrue(frames.zipWithNext().all { (a, b) -> b.left <= a.left + 0.5f }, "swerves: $frames")
        assertSmooth()
    }

    @Test
    fun aSecondDoubleTapMidWayTurnsItRoundWithoutAJump() {
        show()
        doubleTap()
        sample(6)
        doubleTap()
        sample(20)
        assertNear(360f, frames.last().width)
        assertNear(200f, frames.last().top)
        assertSmooth()
    }

    @Test
    fun quickRepeatsNeverJump() {
        show()
        repeat(5) {
            doubleTap()
            sample(3)
        }
        sample(20)
        assertNear(900f, frames.last().width)
        assertSmooth()
    }

    private fun show() {
        compose.showPages(FakeDocument(listOf(1.5f)))
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        frames += compose.page(1)
    }

    /** A double tap with a frame sampled between its taps, since a gesture alone moves the clock too. */
    private fun doubleTap() {
        tapOnce()
        sample(3)
        tapOnce()
    }

    private fun tapOnce() =
        compose.touch {
            down(tap)
            up()
        }

    private fun sample(count: Int) =
        repeat(count) {
            compose.mainClock.advanceTimeByFrame()
            frames += compose.page(1)
        }

    /** No frame covers more than a quarter of the whole way from the fit to the zoom. */
    private fun assertSmooth() =
        frames.zipWithNext().forEach { (a, b) ->
            assertTrue(abs(a.width - b.width) < 135f && abs(a.top - b.top) < 45f, "jump from $a to $b")
        }

    private fun widths() = frames.map { it.width.toInt() }
}
