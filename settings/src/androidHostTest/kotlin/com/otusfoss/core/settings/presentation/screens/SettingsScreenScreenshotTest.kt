package com.otusfoss.core.settings.presentation.screens

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.otusfoss.core.settings.presentation.DemoSettings
import com.otusfoss.core.settings.screenshot.screenScreenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** The settings home, and its search finding settings across pages or nothing. */
@RunWith(RobolectricTestRunner::class)
class SettingsScreenScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun home() = shot("settings_home")

    @Test
    fun searchResults() = shot("settings_search_results") { search("mail") }

    @Test
    fun noResults() = shot("settings_search_empty") { search("bluetooth") }

    private fun shot(
        name: String,
        act: ComposeContentTestRule.() -> Unit = {},
    ) = compose.screenScreenshot(name, act) { SettingsScreen(DemoSettings.index, onOpenNavigation = {}) }

    private fun ComposeContentTestRule.search(query: String) {
        onNodeWithContentDescription("Search settings").performClick()
        onNode(hasSetTextAction()).performTextInput(query)
    }
}
