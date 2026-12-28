package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.sidebar.components.SidebarState
import com.otusfoss.core.designsystem.shared.sidebar.components.SidebarSwipeArea
import com.otusfoss.core.designsystem.shared.sidebar.components.sidebarOpenZone
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

/** What a search field tells the page it stands on. */
@RunWith(RobolectricTestRunner::class)
class SearchFieldFocusTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theCallersModifierSeesTheFieldsOwnFocus() {
        var focused = false
        compose.setContent {
            OtusTheme { SearchField("", {}, "Search Inbox", Modifier.onFocusChanged { focused = it.isFocused }) }
        }
        compose.onNodeWithContentDescription("Search Inbox").performClick()
        compose.runOnIdle { assertTrue(focused) }
    }

    @Test
    fun aSwipeOverAnEmptyFieldOpensTheSidebar() {
        val state = SidebarState()
        state.widthPx = 900f
        compose.setContent {
            OtusTheme {
                SidebarSwipeArea(state) {
                    Box(Modifier.fillMaxWidth().height(80.dp).sidebarOpenZone()) {
                        SearchField("", {}, "Search contacts")
                    }
                }
            }
        }
        compose.mainClock.autoAdvance = false
        compose.onNodeWithContentDescription("Search contacts").performTouchInput { swipeRight(durationMillis = 300) }
        compose.mainClock.advanceTimeByFrame()
        compose.runOnIdle { assertTrue(state.progress > 0f) }
    }
}
