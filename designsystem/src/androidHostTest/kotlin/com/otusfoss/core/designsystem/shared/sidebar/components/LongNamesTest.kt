package com.otusfoss.core.designsystem.shared.sidebar.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.panels.elements.PanelTitle
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.rows.elements.SectionCaption
import com.otusfoss.core.designsystem.shared.selection.components.ScopeOption
import com.otusfoss.core.designsystem.shared.selection.components.ScopeRow
import com.otusfoss.core.designsystem.shared.settings.elements.ValueButton
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

private const val NAME = "Gallery openings, fairs, and everything the studio lends out"

/** Names the user or a server chose, which can be longer than any row. */
@RunWith(RobolectricTestRunner::class)
class LongNamesTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun longNamesFadeOutAtTheirEnd() =
        compose.screenshot("long_names") {
            Column(Modifier.width(320.dp)) {
                Header(onPick = {})
                Header(onPick = null)
                SectionCaption(NAME)
                PanelTitle(NAME)
                ValueButton(NAME)
                ScopeRow(ScopeOption(NAME, listOf(ChipAvatar("GO", colorIndex = 0)), NAME), chosen = false, {})
            }
        }

    @Test
    fun aHeaderWithSomethingToPickOffersIt() {
        compose.setContent { OtusTheme { Header(onPick = {}) } }

        compose.onNodeWithContentDescription("Show calendars from").assertHasClickAction()
        compose.onNodeWithText(NAME).assertHasClickAction()
    }

    @Test
    fun aHeaderWithNothingToPickHasNoSwitcher() {
        compose.setContent { OtusTheme { Header(onPick = null) } }

        compose.onNodeWithContentDescription("Show calendars from").assertDoesNotExist()
        compose.onNodeWithText(NAME).assertHasNoClickAction()
        compose.onNodeWithContentDescription("Settings").assertHasClickAction()
    }

    @Composable
    private fun Header(onPick: (() -> Unit)?) =
        SidebarHeader(
            NAME,
            listOf(ChipAvatar("GO", colorIndex = 0)),
            pickLabel = "Show calendars from",
            onPick = onPick,
            onSettings = {},
        )
}
