package com.otusfoss.core.designsystem.shared.sidebar.components

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.shared.pages.components.Subpage
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@RunWith(RobolectricTestRunner::class)
class SidebarBackTest {
    @get:Rule
    val compose = createComposeRule()

    private val back = DirectNavigationEventInput()
    private val sidebar = SidebarState()

    // The app draws the sidebar from its start, so a page opened later has the newer back handler.
    private var pageShown by mutableStateOf(false)
    private var opened by mutableStateOf(false)
    private var left = 0

    @Test
    fun backClosesTheOpenSidebarAndThenLeavesThePage() {
        show()
        compose.runOnIdle { pageShown = true }
        compose.runOnIdle { opened = true }
        compose.runOnIdle { back.backCompleted() }
        compose.runOnIdle {
            assertFalse(sidebar.isOpen)
            assertEquals(0, left)
            back.backCompleted()
        }
        compose.runOnIdle { assertEquals(1, left) }
    }

    private fun show() =
        compose.setContent {
            OtusTheme {
                WithBackDispatcher {
                    LocalNavigationEventDispatcherOwner.current?.navigationEventDispatcher?.addInput(back)
                    LaunchedEffect(opened) { if (opened) sidebar.open() }
                    if (pageShown) Subpage("Settings", onBack = { left++ }) {}
                    Sidebar(sidebar, "Work", header = {}) {}
                }
            }
        }
}
