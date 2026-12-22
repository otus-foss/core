package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.pages.components.PageText
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
internal class ExpandingSearchFieldTest {
    @get:Rule val compose = createComposeRule()
    private var open by mutableStateOf(false)
    private var query by mutableStateOf("")

    @Test
    fun theButtonGrowsIntoAFieldOverWhatTheHeaderHolds() {
        show()
        compose.onNodeWithText("October").assertExists()
        compose.onNodeWithContentDescription("Search events").performClick()
        compose.waitForIdle()
        compose.onNode(hasSetTextAction() and hasContentDescription("Search events")).performTextInput("print")
        compose.onNodeWithText("October").assertDoesNotExist()
        assertEquals("print", query)
    }

    @Test
    fun theCrossShowsOnlyWhileThereIsSomethingToClear() {
        show()
        open = true
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Clear search").assertDoesNotExist()
        query = "print"
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Clear search").performClick()
        assertEquals("", query)
    }

    private fun show() {
        compose.setContent {
            PageText {
                ExpandingSearchField(
                    PillSearch(query, { query = it }),
                    "Search events",
                    open,
                    onOpen = { open = true },
                    clear = UiAction("Clear search") { query = "" }.takeIf { query.isNotEmpty() },
                ) { Text("October") }
            }
        }
    }
}
