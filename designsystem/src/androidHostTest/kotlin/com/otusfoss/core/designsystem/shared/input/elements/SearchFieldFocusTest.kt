package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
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
}
