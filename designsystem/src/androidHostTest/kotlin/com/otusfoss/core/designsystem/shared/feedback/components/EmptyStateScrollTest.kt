package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_inbox
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class EmptyStateScrollTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun itShowsInsideAPageThatScrolls() {
        compose.setContent {
            OtusTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    EmptyState("No calendars yet", "Calendars on your server show up here.", Res.drawable.symbol_inbox)
                }
            }
        }

        compose.onNodeWithText("No calendars yet").assertIsDisplayed()
    }
}
