package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.AccessibilityManager
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import com.otusfoss.core.designsystem.screenshot.ROBOLECTRIC_DEFAULT_DEVICE
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = ROBOLECTRIC_DEFAULT_DEVICE)
class ToastHostTest {
    @get:Rule
    val compose = createComposeRule()

    private val state = ToastState()

    // Timers run every frame, so a clock that advances on its own would let toasts expire before a check.
    // The test activity provides no back dispatcher, which ToastHost needs to stack the group on back.
    private fun showHost() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            WithBackDispatcher {
                ToastHost(state)
            }
        }
        settle()
    }

    /** Lets running animations finish, well within any toast's time. */
    private fun settle() = compose.mainClock.advanceTimeBy(1_000)

    @Test
    fun tappingTheActionRunsItAndClosesTheToast() {
        var undone = 0
        state.show(ToastMessage("Email deleted", UiAction("Undo") { undone++ }))
        showHost()
        compose.onNodeWithText("Undo").performClick()
        assertEquals(1, undone)
        // It sinks away before it is gone.
        assertTrue(state.messages.isEmpty())
        settle()
        assertTrue(state.entries.isEmpty())
    }

    @Test
    fun swipingPastAThirdDismissesInEitherDirection() {
        state.show(ToastMessage("Draft saved"))
        state.show(ToastMessage("Link copied"))
        showHost()
        compose.onNodeWithText("Link copied").performTouchInput { swipeLeft(right, left) }
        settle()
        assertEquals(listOf("Draft saved"), state.entries.map { it.message.text })
        compose.onNodeWithText("Draft saved").performTouchInput { swipeRight(left, right) }
        settle()
        assertTrue(state.entries.isEmpty())
    }

    @Test
    fun aShortSwipeSpringsBack() {
        var undone = false
        state.show(ToastMessage("Email deleted", UiAction("Undo") { undone = true }))
        showHost()
        compose.onNodeWithText("Email deleted").performTouchInput { swipeRight(centerX, centerX + width / 6f) }
        settle()
        assertEquals(1, state.entries.size)
        assertFalse(state.entries.single().held)
        assertFalse(undone)
    }

    @Test
    fun tappingTheStackFansItOutAndTappingAgainStacksIt() {
        state.show(ToastMessage("Draft saved"))
        state.show(ToastMessage("Link copied"))
        showHost()
        compose.onNodeWithText("Link copied").performClick()
        settle()
        assertTrue(state.expanded)
        compose.onNodeWithText("Draft saved").performClick()
        assertFalse(state.expanded)
    }

    @Test
    fun screenReadersCanDismissWithoutTheSwipe() {
        state.show(ToastMessage("Draft saved"))
        showHost()
        val actions = compose.onNodeWithText("Draft saved").fetchSemanticsNode().config[SemanticsActions.CustomActions]
        compose.runOnIdle { actions.single { it.label == "Dismiss" }.action() }
        assertTrue(state.entries.isEmpty())
    }

    @Test
    fun screenReadersHearTheSwipeActionsLabelAndCanRunIt() {
        var sent = false
        state.show(ToastMessage("Sending…", UiAction("Undo") {}, swipeAction = UiAction("Send") { sent = true }))
        showHost()
        val actions = compose.onNodeWithText("Sending…").fetchSemanticsNode().config[SemanticsActions.CustomActions]
        compose.runOnIdle { actions.single { it.label == "Send" }.action() }
        assertTrue(sent)
        assertTrue(state.entries.isEmpty())
    }

    @Test
    fun aPlainToastFadesOutWhenItsTimeIsUp() {
        state.show(ToastMessage("Draft saved"))
        showHost()
        compose.mainClock.advanceTimeBy(4_000)
        assertTrue(state.entries.isEmpty())
    }

    @Test
    fun aStickyToastStaysWithoutAskingForFrames() {
        state.show(ToastMessage("Update available", UiAction("View") {}, sticky = true))
        showHost()
        // A timer loop for a toast that never times out would keep Compose busy, and this wait would fail.
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithText("Update available").assertExists()
    }

    @Test
    fun anActionTappedTwiceRunsOnce() {
        var undone = 0
        state.show(ToastMessage("Send canceled", UiAction("Undo") { undone++ }))
        showHost()
        compose.onNodeWithText("Undo").performClick()
        compose.mainClock.advanceTimeBy(48)
        compose.onNodeWithText("Undo").performClick()
        assertEquals(1, undone)
    }

    @Test
    fun aDisabledActionNeitherRunsNorClosesTheToast() {
        var calls = 0
        state.show(ToastMessage("Unavailable", UiAction("Retry", enabled = false) { calls++ }, sticky = true))
        showHost()
        compose.onNodeWithText("Retry").performClick()
        assertEquals(0, calls)
        assertEquals(1, state.messages.size)
    }

    @Test
    fun aToastAloneIsNotDisabledForScreenReaders() {
        state.show(ToastMessage("Sending…", UiAction("Undo") {}, swipeAction = UiAction("Send") {}))
        showHost()
        val config = compose.onNodeWithText("Sending…").fetchSemanticsNode().config
        assertFalse(config.contains(SemanticsProperties.Disabled))
        assertEquals(listOf("Send"), config[SemanticsActions.CustomActions].map { it.label })
    }

    @Test
    fun enterOnAStackDoesNotRunACoveredToastsAction() {
        val calls = mutableListOf<String>()
        state.show(ToastMessage("First", UiAction("Retry") { calls += "first" }, sticky = true))
        state.show(ToastMessage("Second", UiAction("Undo") { calls += "second" }, sticky = true))
        lateinit var focus: FocusManager
        lateinit var input: InputModeManager
        compose.setContent {
            focus = LocalFocusManager.current
            input = LocalInputModeManager.current
            WithBackDispatcher { ToastHost(state) }
        }
        compose.runOnIdle { assertTrue(input.requestInputMode(InputMode.Keyboard)) }
        compose.runOnIdle { assertTrue(focus.moveFocus(FocusDirection.Next)) }
        compose.onRoot().performKeyInput { pressKey(Key.Enter) }
        compose.runOnIdle {
            assertEquals(emptyList<String>(), calls)
            assertTrue(state.expanded)
        }
    }

    @Test
    fun aFixedDurationIsNotLengthenedByAScreenReaderOrAFannedOutStack() {
        val patient =
            object : AccessibilityManager {
                override fun calculateRecommendedTimeoutMillis(
                    originalTimeoutMillis: Long,
                    containsIcons: Boolean,
                    containsText: Boolean,
                    containsControls: Boolean,
                ) = 30_000L
            }
        state.show(ToastMessage("Draft saved", sticky = true))
        state.show(ToastMessage("Sending…", UiAction("Undo") {}, durationMillis = 5_000L, fixedDuration = true))
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalAccessibilityManager provides patient) {
                WithBackDispatcher { ToastHost(state) }
            }
        }
        settle()
        state.expanded = true
        compose.mainClock.advanceTimeBy(5_000)
        assertEquals(listOf("Draft saved"), state.entries.map { it.message.text })
    }
}
