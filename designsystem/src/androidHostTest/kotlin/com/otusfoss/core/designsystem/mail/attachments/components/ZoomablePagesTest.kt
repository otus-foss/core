package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** One dp is one pixel here, so a 360 by 640 screen. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-mdpi")
class ZoomablePagesTest {
    @get:Rule
    val compose = createComposeRule()

    /** A 360 by 240 picture, 200 from the top. */
    private val picture = FakeDocument(listOf(1.5f))
    private val sheets = FakeDocument(List(4) { 0.75f })

    @Test
    fun aPictureRestsWholeInTheMiddle() {
        compose.showPages(picture)
        assertNear(0f, compose.page(1).left)
        assertNear(200f, compose.page(1).top)
        assertNear(240f, compose.page(1).height)
    }

    @Test
    fun aDocumentStartsBelowTheTopPadding() {
        compose.showPages(sheets, PaddingValues(top = 100.dp))
        assertNear(100f, compose.page(1).top)
    }

    @Test
    fun aDoubleTapZoomsToTheTappedPointAndBack() {
        compose.showPages(picture)
        compose.touch { doubleClick(Offset(90f, 230f)) }
        compose.waitForIdle()
        assertNear(900f, compose.page(1).width)
        assertNear(-135f, compose.page(1).left)
        assertNear(20f, compose.page(1).top)
        compose.touch { doubleClick(Offset(90f, 230f)) }
        compose.waitForIdle()
        assertNear(360f, compose.page(1).width)
        assertNear(200f, compose.page(1).top)
    }

    @Test
    fun aPinchKeepsThePointUnderTheFingers() {
        compose.showPages(sheets)
        compose.pinchAt(Offset(180f, 320f), from = 40f, to = 80f)
        compose.waitForIdle()
        assertNear(720f, compose.page(1).width, tolerance = 4f)
        assertNear(-180f, compose.page(1).left, tolerance = 4f)
        assertNear(-320f, compose.page(1).top, tolerance = 4f)
    }

    @Test
    fun theZoomStopsAtFiveTimesAndSettlesBackToTheFit() {
        compose.showPages(picture)
        compose.pinchAt(Offset(180f, 320f), from = 10f, to = 170f)
        compose.waitForIdle()
        assertNear(1_800f, compose.page(1).width)
        compose.pinchAt(Offset(180f, 320f), from = 170f, to = 5f)
        compose.waitForIdle()
        assertNear(360f, compose.page(1).width)
        assertNear(200f, compose.page(1).top)
    }

    @Test
    fun aDragCannotTakeTheContentOutOfView() {
        compose.showPages(picture)
        compose.touch { doubleClick(center) }
        compose.waitForIdle()
        compose.dragAndHold(Offset(20f, 300f), Offset(330f, 300f))
        compose.waitForIdle()
        assertNear(0f, compose.page(1).left)
        // Zoomed to 600 of 640, so it stays centered up and down.
        assertNear(20f, compose.page(1).top)
        repeat(3) { compose.dragAndHold(Offset(340f, 300f), Offset(-330f, -200f)) }
        compose.waitForIdle()
        assertNear(360f, compose.page(1).right)
        assertNear(620f, compose.page(1).bottom)
    }

    @Test
    fun liftingOneOfTwoFingersDoesNotJump() {
        compose.showPages(sheets)
        compose.touch {
            down(0, Offset(100f, 300f))
            down(1, Offset(260f, 300f))
            updatePointerTo(0, Offset(60f, 300f))
            updatePointerTo(1, Offset(300f, 300f))
            move()
        }
        compose.waitForIdle()
        val pinched = compose.page(1)
        compose.touch { up(1) }
        compose.waitForIdle()
        assertEquals(pinched, compose.page(1))
        compose.touch { moveBy(0, Offset(0f, -30f)) }
        compose.waitForIdle()
        assertNear(pinched.top - 30f, compose.page(1).top)
        assertNear(pinched.left, compose.page(1).left)
        compose.touch { up(0) }
    }

    @Test
    fun aSwipeScrollsThroughThePagesAndRunsOn() {
        compose.showPages(sheets)
        compose.touch { swipeUp(startY = 500f, endY = 300f, durationMillis = 100) }
        compose.waitForIdle()
        assertTrue(compose.page(1).top < -260f, "no fling: ${compose.page(1).top}")
        repeat(6) { compose.touch { swipeUp(durationMillis = 100) } }
        compose.waitForIdle()
        assertNear(640f, compose.page(4).bottom)
    }

    @Test
    fun aFingerThatLiftsAFrameAfterItsLastMoveRunsOnAsFar() {
        compose.showPages(FakeDocument(listOf(0.05f)))

        fun swipe(liftsAfter: Long): Float {
            val from = compose.page(1).top
            compose.touch {
                down(Offset(180f, 500f))
                repeat(6) { moveBy(Offset(0f, -30f)) }
                advanceEventTime(liftsAfter)
                up()
            }
            compose.waitForIdle()
            return from - compose.page(1).top
        }
        val atOnce = swipe(liftsAfter = 0)
        assertTrue(atOnce > 260f, "no fling: $atOnce")
        assertNear(atOnce, swipe(liftsAfter = 16), tolerance = 5f)
    }

    @Test
    fun aDragAtTheFitDoesNotMoveWhatHoldsThePages() {
        var carried = 0f
        compose.setContent {
            PagesUnderTest(
                sheets,
                Modifier.fillMaxSize().draggable(rememberDraggableState { carried += it }, Orientation.Horizontal),
            )
        }
        compose.dragAndHold(Offset(40f, 300f), Offset(280f, 0f))
        compose.waitForIdle()
        assertEquals(0f, carried)
        assertNear(0f, compose.page(1).left)
    }

    @Test
    fun thePlaceSurvivesARecreatedScreen() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent { PagesUnderTest(sheets) }
        compose.touch { doubleClick(Offset(100f, 500f)) }
        compose.waitForIdle()
        val before = compose.page(2)
        restoration.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        assertNear(before.left, compose.page(2).left)
        assertNear(before.top, compose.page(2).top)
        assertNear(before.width, compose.page(2).width)
    }

    @Test
    fun aRotationKeepsThePageThatWasAtTheTop() {
        var wide by mutableStateOf(false)
        compose.setContent {
            PagesUnderTest(sheets, if (wide) Modifier.size(640.dp, 360.dp) else Modifier.size(360.dp, 640.dp))
        }
        compose.dragAndHold(Offset(180f, 600f), Offset(0f, -(488f + 20f)))
        compose.waitForIdle()
        val into = -compose.page(2).top / compose.page(2).height
        wide = true
        compose.waitForIdle()
        assertNear(into, -compose.page(2).top / compose.page(2).height, tolerance = 0.01f)
    }

    @Test
    fun aRightToLeftScreenDoesNotMirrorThePages() {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { PagesUnderTest(picture) }
        }
        compose.touch { doubleClick(Offset(90f, 230f)) }
        compose.waitForIdle()
        assertNear(-135f, compose.page(1).left)
    }

    @Test
    fun aWheelScrollsAndWithControlItZooms() {
        compose.showPages(sheets)
        compose.onNodeWithTag(PAGES_TAG).performMouseInput { scroll(1f) }
        compose.waitForIdle()
        assertNear(-64f, compose.page(1).top)
        compose.onNodeWithTag(PAGES_TAG).performKeyInput {
            keyDown(Key.CtrlLeft)
        }
        compose.onNodeWithTag(PAGES_TAG).performMouseInput { scroll(-1f) }
        compose.waitForIdle()
        assertNear(432f, compose.page(1).width)
    }

    @Test
    fun theArrowAndPageKeysScroll() {
        compose.showPages(sheets)
        val pages = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.RequestFocus))
        pages.requestFocus()
        pages.performKeyInput { pressKey(Key.DirectionDown) }
        compose.waitForIdle()
        assertNear(-64f, compose.page(1).top)
        pages.performKeyInput { pressKey(Key.PageDown) }
        compose.waitForIdle()
        assertNear(-640f, compose.page(1).top)
    }

    @Test
    fun aScreenReaderCanZoomAndOnlyInTheWaysThatDoSomething() {
        compose.showPages(picture)
        assertEquals(listOf("Zoom in"), zoomActions().map { it.label })
        compose.runOnIdle { zoomActions().single().action() }
        compose.waitForIdle()
        assertTrue(abs(compose.page(1).width - 900f) < 2f)
        assertEquals(listOf("Zoom in", "Zoom out"), zoomActions().map { it.label })
    }

    private fun zoomActions() =
        compose
            .onNodeWithContentDescription("Page 1")
            .fetchSemanticsNode()
            .config[SemanticsActions.CustomActions]
}
