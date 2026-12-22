package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_content_copy
import com.otusfoss.core.designsystem.resources.symbol_key
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.feedback.components.InfoStrip
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** A strip whose button's action changes in place, such as Copy turning into Delete. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class InfoStripSwapTest {
    @get:Rule
    val compose = createComposeRule()

    private val ran = mutableListOf<String>()
    private var label by mutableStateOf<String?>("Copy")
    private var zoom by mutableStateOf(1f)
    private lateinit var input: InputModeManager
    private val elsewhere = FocusRequester()

    @Test
    fun aPressThatBeganOnTheOldActionRunsNothing() {
        show()
        button("Copy").performTouchInput { down(center) }
        swapTo("Delete")
        compose.mainClock.advanceTimeBy(PAST_A_DOUBLE_TAP)
        button("Delete").performTouchInput { up() }
        compose.waitForIdle()

        assertEquals(emptyList(), ran)
    }

    @Test
    fun aQuickSecondTapDoesNotRunTheActionThatTookItsPlace() {
        show { if (it == "Copy") label = "Delete" }
        button("Copy").performClick()
        compose.mainClock.advanceTimeBy(100)
        button("Delete").assertIsEnabled().performClick()
        compose.waitForIdle()
        assertEquals(listOf("Copy"), ran)

        compose.mainClock.advanceTimeBy(PAST_A_DOUBLE_TAP)
        button("Delete").performClick()
        compose.waitForIdle()
        assertEquals(listOf("Copy", "Delete"), ran)
    }

    @Test
    fun aScreenReaderRunsTheNewActionOnceItHasSettled() {
        show()
        swapTo("Delete")
        button("Delete").performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(emptyList(), ran)

        compose.mainClock.advanceTimeBy(PAST_A_DOUBLE_TAP)
        button("Delete").performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(listOf("Delete"), ran)
    }

    @Test
    fun theKeyboardStaysOnTheButtonAndRunsOnlyWhatItPressed() {
        show()
        focusByKeyboard("Copy")
        button("Copy").performKeyInput { keyDown(Key.Enter) }
        swapTo("Delete")
        button("Delete").performKeyInput { keyUp(Key.Enter) }
        compose.waitForIdle()
        assertEquals(emptyList(), ran)

        compose.mainClock.advanceTimeBy(PAST_A_DOUBLE_TAP)
        button("Delete").assertIsFocused().performKeyInput {
            keyDown(Key.Enter)
            keyUp(Key.Enter)
        }
        compose.waitForIdle()
        assertEquals(listOf("Delete"), ran)
    }

    @Test
    fun aKeyHeldUntilTheNewActionSettledRunsNothing() {
        show()
        focusByKeyboard("Copy")
        button("Copy").performKeyInput { keyDown(Key.Enter) }
        swapTo("Delete")
        compose.mainClock.advanceTimeBy(PAST_A_DOUBLE_TAP)
        // Time passing under a held key repeats it.
        button("Delete").performKeyInput {
            advanceEventTime(PAST_A_KEY_REPEAT)
            keyUp(Key.Enter)
        }
        compose.waitForIdle()

        assertEquals(emptyList(), ran)
    }

    @Test
    fun aKeyWhoseReleaseWentMissingDoesNotCostAScreenReaderItsClick() {
        show()
        focusByKeyboard("Copy")
        button("Copy").performKeyInput { keyDown(Key.Enter) }
        swapTo("Delete")
        compose.mainClock.advanceTimeBy(PAST_A_DOUBLE_TAP)

        button("Delete").performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(listOf("Delete"), ran)
    }

    /** Only a key press ends with the focus, so a finger that stays down still means what it began on. */
    @Test
    fun aTouchPressOutlastsTheFocusItsButtonLoses() {
        show()
        focusByKeyboard("Copy")
        button("Copy").performTouchInput { down(center) }
        compose.runOnIdle { elsewhere.requestFocus() }
        button("Copy").assertIsNotFocused()
        swapTo("Delete")
        compose.mainClock.advanceTimeBy(PAST_A_DOUBLE_TAP)
        button("Delete").performTouchInput { up() }
        compose.waitForIdle()

        assertEquals(emptyList(), ran)
    }

    @Test
    fun aKeyStillDownAfterATapDoesNotRunTheActionThatTookItsPlace() {
        show { if (it == "Copy") label = "Delete" }
        focusByKeyboard("Copy")
        button("Copy").performKeyInput { keyDown(Key.Enter) }
        button("Copy").performClick()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(PAST_A_DOUBLE_TAP)

        button("Delete").performKeyInput { keyUp(Key.Enter) }
        compose.waitForIdle()

        assertEquals(listOf("Copy"), ran)
    }

    @Test
    fun aKeyStillDownAfterAScreenReadersClickDoesNotRunTheNewActionByRepeating() {
        show { if (it == "Copy") label = "Delete" }
        focusByKeyboard("Copy")
        button("Copy").performKeyInput { keyDown(Key.Enter) }
        button("Copy").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(PAST_A_DOUBLE_TAP)

        button("Delete").performKeyInput {
            advanceEventTime(PAST_A_KEY_REPEAT)
            keyUp(Key.Enter)
        }
        compose.waitForIdle()

        assertEquals(listOf("Copy"), ran)
    }

    /** A change of the window, such as of its density, restarts how the button hears touches. */
    @Test
    fun aFingerLostToAWindowChangeDoesNotCostAScreenReaderItsClick() {
        show()
        button("Copy").performTouchInput { down(center) }
        zoom = 1.5f
        swapTo("Delete")
        compose.mainClock.advanceTimeBy(PAST_A_DOUBLE_TAP)

        button("Delete").performSemanticsAction(SemanticsActions.OnClick)

        assertEquals(listOf("Delete"), ran)
    }

    @Test
    fun anActionInAnEmptySlotTakesATapAtOnce() {
        label = null
        show()
        label = "Delete"
        compose.waitForIdle()
        button("Delete").performClick()
        compose.waitForIdle()

        assertEquals(listOf("Delete"), ran)
    }

    @Test
    fun aLeavingButtonTakesNoTapAndIsNotRead() {
        show()
        val at = button("Copy").fetchSemanticsNode().boundsInRoot.center
        compose.mainClock.autoAdvance = false
        label = null
        compose.mainClock.advanceTimeByFrame()
        compose.onRoot().performTouchInput { click(at) }
        compose.mainClock.advanceTimeByFrame()
        compose.onNode(hasClickAction()).assertDoesNotExist()
        compose.onNodeWithText("Copy").assertDoesNotExist()
        compose.mainClock.autoAdvance = true

        assertEquals(emptyList(), ran)
    }

    private fun show(then: (String) -> Unit = {}) =
        compose.setContent {
            input = LocalInputModeManager.current
            val action =
                label?.let { name ->
                    UiAction(name, Res.drawable.symbol_content_copy) {
                        ran += name
                        then(name)
                    }
                }
            val window = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(window.density * zoom, window.fontScale)) {
                OtusTheme {
                    Box {
                        InfoStrip(Res.drawable.symbol_key, "482 913", "Valid until 14:32", action)
                        Box(Modifier.size(1.dp).focusRequester(elsewhere).focusable())
                    }
                }
            }
        }

    private fun focusByKeyboard(label: String) {
        compose.runOnIdle { input.requestInputMode(InputMode.Keyboard) }
        button(label).performSemanticsAction(SemanticsActions.RequestFocus)
    }

    private fun swapTo(next: String) {
        label = next
        compose.waitForIdle()
    }

    private fun button(label: String) = compose.onNodeWithText(label)

    private companion object {
        const val PAST_A_DOUBLE_TAP = 500L
        const val PAST_A_KEY_REPEAT = 1_000L
    }
}
