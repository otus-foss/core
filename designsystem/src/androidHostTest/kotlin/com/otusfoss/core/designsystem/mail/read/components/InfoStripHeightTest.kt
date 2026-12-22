package com.otusfoss.core.designsystem.mail.read.components

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_content_copy
import com.otusfoss.core.designsystem.resources.symbol_key
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.feedback.components.InfoStrip
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * How a strip at the bottom of a screen changes height, frame by frame, such as when an expired code
 * loses its button or a line of its text.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class InfoStripHeightTest {
    @get:Rule
    val compose = createComposeRule()

    private var expired by mutableStateOf(false)

    @Test
    fun aButtonLeavingItsOwnLineClosesItsSpaceGradually() {
        for (width in listOf(320.dp, 412.dp)) {
            val frames = frames(width, fontScale = 2f, next = null)
            assertGradual(frames) { it.card.top }
            assertGradual(frames) { it.title.top }
            assertGradual(frames) { it.symbol }
            assertStill(frames) { it.card.bottom }
            assertStill(frames) { it.foot }
            assertTrue(frames.first().card.height > frames.last().card.height, "The strip kept its height")
        }
    }

    @Test
    fun aLineOfTextLessClosesGraduallyUnderAButtonThatStays() {
        val frames = frames(360.dp, fontScale = 2f, next = "Delete")

        assertTrue(frames.first().card.height > frames.last().card.height, "The text kept its lines")
        assertGradual(frames) { it.card.top }
        assertGradual(frames) { it.title.top }
        assertGradual(frames) { it.symbol }
        assertStill(frames) { it.card.bottom }
        assertStill(frames) { it.foot }
        assertStill(frames) { it.button?.top }
    }

    @Test
    fun atNormalTextSizeNothingMoves() {
        for (next in listOf("Delete", null)) {
            val frames = frames(360.dp, fontScale = 1f, next = next)
            assertStill(frames) { it.card.top }
            assertStill(frames) { it.card.bottom }
            assertStill(frames) { it.title.top }
            assertStill(frames) { it.symbol }
        }
    }

    private class Frame(
        val card: Rect,
        val title: Rect,
        val button: Rect?,
        /** Where the symbol's first pixel stands on the screen. */
        val symbol: Float,
        /** The color just inside the strip's bottom edge, where its card is drawn or not. */
        val foot: Int,
    )

    private var shown = false
    private var stripWidth by mutableStateOf(360.dp)
    private var scale by mutableStateOf(1f)
    private var nextLabel by mutableStateOf<String?>(null)

    /** The strip before the code ends and on each frame after, until well past the animation. */
    private fun frames(
        width: Dp,
        fontScale: Float,
        next: String?,
    ): List<Frame> {
        stripWidth = width
        scale = fontScale
        nextLabel = next
        expired = false
        if (!shown) show()
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        val before = frame()
        expired = true
        return listOf(before) +
            List(FRAMES) {
                compose.mainClock.advanceTimeByFrame()
                frame()
            }
    }

    private fun show() {
        shown = true
        compose.setContent {
            OtusTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, scale)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                        val label = if (expired) nextLabel else "Copy"
                        InfoStrip(
                            Res.drawable.symbol_key,
                            TITLE,
                            if (expired) "Expired Sun 24 Jan, 14:32" else "Valid until Mon 25 Jan, 14:32",
                            label?.let { UiAction(it, Res.drawable.symbol_content_copy) {} },
                            Modifier.width(stripWidth).testTag(STRIP),
                            quiet = expired,
                        )
                    }
                }
            }
        }
    }

    private fun frame(): Frame {
        val strip = compose.onNodeWithTag(STRIP)
        val card = strip.fetchSemanticsNode().boundsInRoot
        val drawn = strip.captureToImage().asAndroidBitmap()
        return Frame(
            card,
            compose.onNodeWithText(TITLE, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot,
            // The strip has no tap of its own, so the one thing to click is its button.
            compose
                .onAllNodes(hasClickAction())
                .fetchSemanticsNodes()
                .singleOrNull()
                ?.boundsInRoot,
            card.top + drawn.symbolTop(),
            drawn.getPixel(drawn.width / 2, drawn.height - FOOT),
        )
    }

    /** The first row that draws something in the symbol's column, inside the card's rounded ends. */
    private fun Bitmap.symbolTop(): Int {
        val card = getPixel(FOOT, height / 2)
        return (CORNER until height - CORNER).first { y -> (SYMBOL_COLUMN).any { getPixel(it, y) != card } }
    }

    /** No frame moves [edge] further than the steepest frame of the layout-change motion would. */
    private fun assertGradual(
        frames: List<Frame>,
        edge: (Frame) -> Float,
    ) {
        val places = frames.map(edge)
        val largest = abs(places.last() - places.first()) * STEEPEST + ROUNDING
        places.zipWithNext().forEach { (from, to) ->
            assertTrue(abs(to - from) <= largest, "A step of ${to - from}, more than $largest, in $places")
        }
    }

    private fun <T> assertStill(
        frames: List<Frame>,
        edge: (Frame) -> T,
    ) = frames.map(edge).let { places -> assertEquals(List(places.size) { places.first() }, places) }

    private companion object {
        const val STRIP = "strip"
        const val TITLE = "482 913"
        const val FRAMES = 30
        const val FRAME_MILLIS = 16
        const val ROUNDING = 1.5f
        const val FOOT = 4
        const val CORNER = 12
        val SYMBOL_COLUMN = 36..84

        /** The most one frame covers of the whole change. */
        val STEEPEST: Float =
            Motion.tween<Float>(curve = MotionCurve.Standard).let { tween ->
                val at = { millis: Int ->
                    tween.easing.transform((millis.toFloat() / tween.durationMillis).coerceAtMost(1f))
                }
                (0 until tween.durationMillis).maxOf { at(it + FRAME_MILLIS) - at(it) }
            }
    }
}
