package com.otusfoss.core.designsystem.shared.sidebar.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.Text
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.OtusTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class SidebarAccessTest {
    @get:Rule
    val compose = createComposeRule()

    private val sidebar = SidebarState()
    private lateinit var input: InputModeManager
    private lateinit var scope: CoroutineScope

    @Test
    fun aKeyboardGoesIntoTheOpenSidebarAndNotBackIntoThePage() {
        show()
        compose.runOnIdle {
            input.requestInputMode(InputMode.Keyboard)
            scope.launch { sidebar.open() }
        }

        compose.onNodeWithText(FOLDER).assertIsFocused()
        // Once around everything a keyboard can reach.
        repeat(STOPS) {
            compose.onNode(isFocused()).performKeyInput { pressKey(Key.Tab) }
            compose.onNodeWithText(PAGE).assertIsNotFocused()
        }
    }

    @Test
    fun aSlowFirstSwipePastHalfwayOpensTheSidebar() {
        show()

        compose.onNodeWithTag(HEADER).performTouchInput { swipeRight(durationMillis = 3_000) }
        compose.waitForIdle()

        assertTrue(sidebar.isOpen)
    }

    private fun show() =
        compose.setContent {
            input = LocalInputModeManager.current
            scope = rememberCoroutineScope()
            OtusTheme {
                WithBackDispatcher {
                    SidebarSwipeArea(sidebar) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .sidebarOpenZone()
                                .testTag(HEADER),
                        ) {
                            Text(PAGE, Modifier.clickable {})
                        }
                    }
                    Sidebar(sidebar, "Work", header = {}) { Text(FOLDER, Modifier.clickable {}) }
                }
            }
        }

    private companion object {
        const val HEADER = "header"
        const val FOLDER = "Inbox"
        const val PAGE = "Conversation"
        const val STOPS = 4
    }
}
