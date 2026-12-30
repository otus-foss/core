package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.ui.geometry.Rect
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PreviewPositionTest {
    @Test
    fun itOpensOnceAndGoesAwayOnceClosed() =
        runTest {
            val position = PreviewPosition()
            launch(frameClock()) { position.show() }.join()
            assertEquals(1f, position.open)
            position.anchor = Rect(0f, 0f, 10f, 10f)
            launch(frameClock()) { position.hide() }.join()
            assertEquals(0f, position.open)
            assertFalse(position.visible)
            assertNull(position.anchor, "The next row places the preview anew")
        }

    @Test
    fun itOpensAndClosesAtTheMotionScale() =
        runTest {
            val position = PreviewPosition().apply { motionScale = 10f }
            launch(frameClock()) { position.show() }
            advanceTimeBy(80)
            assertEquals(1f, position.open)
            launch(frameClock()) { position.hide() }
            advanceTimeBy(80)
            assertFalse(position.visible)
        }

    @Test
    fun aPullOnlyGoesDownAndDimsThePageLess() =
        runTest {
            val position = opened()
            assertEquals(0f, position.dragBy(-50f))
            assertEquals(100f, position.dragBy(100f))
            assertTrue(position.pulled)
            assertEquals(0.75f, position.dim)
            assertEquals(-100f, position.dragBy(-300f))
        }

    @Test
    fun aShortPullReturnsWhileALongOneOrAFlingCloses() =
        runTest {
            val position = opened()
            var closes = 0
            position.dragBy(40f)
            launch(frameClock()) { position.release(0f, flingVelocity = 600f) { closes++ } }.join()
            assertEquals(0f, position.pull)
            assertEquals(0, closes)
            position.dragBy(40f)
            position.release(601f, flingVelocity = 600f) { closes++ }
            assertEquals(1, closes)
            position.dragBy(200f)
            position.release(0f, flingVelocity = 600f) { closes++ }
            assertEquals(2, closes)
        }

    @Test
    fun aFingerThatTakesHoldAgainStopsTheWayBack() =
        runTest {
            val position = opened()
            position.dragBy(80f)
            val back = launch(frameClock()) { position.release(0f, flingVelocity = 600f) {} }
            advanceTimeBy(40)
            position.dragBy(1f)
            back.join()
            assertTrue(back.isCancelled)
            assertTrue(position.pulled)
        }

    private suspend fun TestScope.opened(): PreviewPosition =
        PreviewPosition().apply {
            height = 400
            launch(frameClock()) { show() }.join()
        }
}
