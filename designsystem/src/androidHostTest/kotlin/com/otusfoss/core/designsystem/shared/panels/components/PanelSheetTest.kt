package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.ROBOLECTRIC_DEFAULT_DEVICE
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals

/** Closing a panel sheet with a swipe up: far enough closes it, else it springs back. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = ROBOLECTRIC_DEFAULT_DEVICE)
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class PanelSheetTest {
    @get:Rule
    val compose = createComposeRule()
    private var dismissed = 0

    private fun show() {
        compose.setContent {
            WithBackDispatcher {
                PanelSheet(
                    open = true,
                    collapsedHeight = 0.dp,
                    onDismiss = { dismissed++ },
                    header = { Text("Filters") },
                ) { Box(Modifier.fillMaxWidth().height(BODY).testTag(BODY_TAG)) }
            }
        }
        compose.waitForIdle()
    }

    private fun swipeUp(
        distance: Dp,
        millis: Long,
    ) {
        compose.onNodeWithTag(BODY_TAG).performTouchInput {
            val travel = distance.toPx() + viewConfiguration.touchSlop
            swipe(center, center - Offset(0f, travel), millis)
        }
        compose.waitForIdle()
    }

    private fun bodyTop() = compose.onNodeWithTag(BODY_TAG).getBoundsInRoot().top

    @Test
    fun aShortSlowSwipeSpringsBack() {
        show()
        val top = bodyTop()
        swipeUp(PanelTokens.sheetCloseSwipe / 2, SLOW_MILLIS)
        assertEquals(0, dismissed)
        assertEquals(top, bodyTop())
    }

    @Test
    fun aSwipePastTheCloseDistanceCloses() {
        show()
        swipeUp(PanelTokens.sheetCloseSwipe * 2, SLOW_MILLIS)
        assertEquals(1, dismissed)
    }

    @Test
    fun aClosingSheetTakesNoTap() {
        var taps = 0
        var open by mutableStateOf(true)
        lateinit var body: LayoutCoordinates
        compose.setContent {
            WithBackDispatcher {
                PanelSheet(open, 0.dp, onDismiss = { open = false }, header = { Text("Filters") }) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(BODY)
                            .testTag(BODY_TAG)
                            .onGloballyPositioned { body = it }
                            .clickable { taps++ },
                    )
                }
            }
        }
        compose.waitForIdle()
        val center = compose.runOnIdle { body.boundsInRoot().center }
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread {
            open = false
            Snapshot.sendApplyNotifications()
        }
        compose.mainClock.advanceTimeBy(CLOSING_MILLIS)
        compose.onNodeWithTag(BODY_TAG).assertDoesNotExist()
        compose.onRoot().performTouchInput { click(center) }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(0, taps)
    }

    @Test
    fun aSheetSwipedClosedGoesOnFromWhereItWasLetGo() {
        var open by mutableStateOf(true)
        lateinit var body: LayoutCoordinates
        compose.setContent {
            WithBackDispatcher {
                PanelSheet(open, 0.dp, onDismiss = { open = false }, header = { Text("Filters") }) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(BODY)
                            .testTag(BODY_TAG)
                            .onGloballyPositioned { body = it },
                    )
                }
            }
        }
        compose.waitForIdle()
        val rest = compose.runOnIdle { body.positionInRoot().y }
        val travel = with(compose.density) { (PanelTokens.sheetCloseSwipe * 2).toPx() }
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag(BODY_TAG).performTouchInput {
            swipe(center, center - Offset(0f, travel + viewConfiguration.touchSlop), SLOW_MILLIS)
        }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        val lifted = compose.runOnIdle { rest - body.positionInRoot().y }
        assertTrue("lifted by $lifted of $travel", !open && lifted > travel / 2)
    }

    private companion object {
        val BODY = 200.dp
        const val BODY_TAG = "body"
        const val SLOW_MILLIS = 1_500L
        const val CLOSING_MILLIS = 64L
    }
}
