package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class PreviewOverlayTest {
    @get:Rule
    val compose = createComposeRule()

    private var item by mutableStateOf<String?>("Lunch")
    private val calls = mutableListOf<String>()
    private var lines by mutableStateOf(30)
    private var motionScale by mutableStateOf(1f)

    @Test
    fun aTapOnTheCardOpensTheItemEvenOnALinkInside() {
        show()
        compose.onNodeWithText("Link").performClick()
        compose.onNodeWithText("Header").performClick()
        assertEquals(listOf("open Lunch", "open Lunch"), calls)
    }

    @Test
    fun aHoldOnTheCardDoesNothing() {
        show()
        compose.onNodeWithText("Link").performTouchInput { longClick() }
        assertEquals(emptyList(), calls)
    }

    @Test
    fun aTapOutsideDismisses() {
        show()
        compose.onNodeWithContentDescription("Dismiss Preview").performTouchInput {
            down(Offset(5f, 5f))
            up()
        }
        assertEquals(listOf("dismiss"), calls)
    }

    @Test
    fun backDismisses() {
        show()
        Espresso.pressBack()
        assertEquals(listOf("dismiss"), calls)
    }

    @Test
    fun aMenuActionDismissesThenRuns() {
        show()
        compose.onNodeWithText("Archive").performClick()
        assertEquals(listOf("dismiss", "archive"), calls)
    }

    @Test
    fun theMenuTakesNoTapWhileAGrowingCardMovesIt() {
        lines = 1
        show()
        val archive = compose.onNodeWithText("Archive")
        val before = archive.getUnclippedBoundsInRoot().top
        compose.mainClock.autoAdvance = false
        lines = 30
        repeat(6) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        assertTrue(archive.getUnclippedBoundsInRoot().top > before, "The menu moves")
        archive.performTouchInput { click() }
        compose.mainClock.advanceTimeByFrame()
        assertEquals(emptyList(), calls)
        compose.mainClock.autoAdvance = true
        compose.mainClock.advanceTimeBy(1000)
        archive.performClick()
        assertEquals(listOf("dismiss", "archive"), calls)
    }

    @Test
    fun aDragDownDismissesFromTheBodyOnlyAtItsTop() {
        show()
        compose.onNodeWithText("Link").performTouchInput { swipeUp(startY = 0f, endY = -200f) }
        compose.onNodeWithText("Line 7").performTouchInput { swipeDown(startY = 0f, endY = 60f) }
        assertEquals(emptyList(), calls, "The first drag down scrolls the body back")
        compose.onNodeWithText("Header").performTouchInput { swipeDown(startY = 0f, endY = 500f) }
        assertEquals(listOf("dismiss"), calls)
    }

    @Test
    fun anItemThatGoesAwayTakesItsPreviewAlong() {
        show()
        compose.onNodeWithText("Header").assertIsDisplayed()
        item = null
        compose.waitForIdle()
        compose.onNode(isDialog()).assertDoesNotExist()
    }

    @Test
    fun aClosingCardTakesNoTap() {
        show()
        compose.mainClock.autoAdvance = false
        item = null
        repeat(4) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        compose.onNodeWithText("Link").performTouchInput { click() }
        compose.onNodeWithText("Header").performTouchInput { click() }
        compose.mainClock.advanceTimeByFrame()
        assertEquals(emptyList(), calls)
    }

    @Test
    fun aSpeedChosenWhileThePreviewIsClosedAppliesToTheNextOne() {
        item = null
        show()
        motionScale = 100f
        compose.waitForIdle()
        item = "Lunch"
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        item = null
        repeat(8) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        compose.onNode(isDialog()).assertDoesNotExist()
    }

    private fun show() {
        compose.setContent {
            Box(Modifier.fillMaxSize())
            CompositionLocalProvider(LocalMotionScale provides motionScale) {
                PreviewOverlay(
                    item,
                    origin = { Rect(20f, 300f, 700f, 420f) },
                    PreviewCard("Preview", { Text("Header", Modifier.padding(16.dp)) }) { Body() },
                    actions = { listOf(UiAction("Archive") { calls += "archive" }) },
                    onOpen = { calls += "open $it" },
                    onDismiss = { calls += "dismiss" },
                )
            }
        }
        compose.waitForIdle()
    }

    @Composable
    private fun Body() {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            Text("Link", Modifier.clickable { calls += "link" }.padding(16.dp))
            repeat(lines) { Text("Line $it", Modifier.height(48.dp)) }
        }
    }
}
