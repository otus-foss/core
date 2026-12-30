package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.unit.IntSize
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-mdpi")
class ZoomRenderTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun onlyThePagesNearTheViewAreComposedAndDrawn() {
        val document = FakeDocument(List(2_000) { 0.75f })
        compose.showPages(document)
        compose.waitForIdle()
        assertEquals(listOf(0, 1, 2), document.calls.map { it.index })
        assertEquals(IntSize(360, 480), document.calls.first().size)
        assertEquals(3, compose.onAllNodesWithContentDescription("Page", substring = true).fetchSemanticsNodes().size)
    }

    @Test
    fun aPageThatCannotBeDrawnIsAskedForOnce() {
        val document = FakeDocument(List(2) { 0.75f }, drawable = false)
        compose.showPages(document)
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        assertEquals(listOf(0, 1), document.calls.map { it.index })
    }

    @Test
    fun theSharpPartIsAskedForOnlyOnceTheViewHoldsStill() {
        val document = FakeDocument(listOf(1.5f))
        compose.showPages(document)
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.touch {
            down(0, Offset(140f, 320f))
            down(1, Offset(220f, 320f))
        }
        repeat(6) { step ->
            compose.touch {
                updatePointerTo(0, Offset(130f - step * 10f, 320f))
                updatePointerTo(1, Offset(230f + step * 10f, 320f))
                move()
            }
            compose.waitForIdle()
            compose.mainClock.advanceTimeBy(48)
        }
        assertTrue(document.calls.all { it.part == null }, document.calls.toString())
        compose.mainClock.advanceTimeBy(300)
        val parts = document.calls.filter { it.part != null }
        assertEquals(1, parts.size, parts.toString())
        val part = parts.single()
        assertTrue(part.size.width <= 360 && part.size.height <= 640, part.size.toString())
        assertTrue(part.part!!.width < 0.5f, part.part.toString())
        compose.touch {
            up(0)
            up(1)
        }
    }

    @Test
    fun aZoomedPageAsksForNoMoreThanTheScreenShows() {
        val document = FakeDocument(List(3) { 0.75f })
        compose.showPages(document)
        compose.touch { doubleClick(Offset(180f, 480f)) }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        val parts = document.calls.filter { it.part != null }
        assertTrue(parts.isNotEmpty())
        assertTrue(parts.all { it.size.width <= 360 && it.size.height <= 640 }, parts.toString())
    }
}
