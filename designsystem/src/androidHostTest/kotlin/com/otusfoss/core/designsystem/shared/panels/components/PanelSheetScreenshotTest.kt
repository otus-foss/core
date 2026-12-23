package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.shared.panels.elements.PanelNavigation
import com.otusfoss.core.designsystem.shared.panels.elements.PanelNavigationIcon
import com.otusfoss.core.designsystem.shared.panels.elements.PanelTextAction
import com.otusfoss.core.designsystem.shared.panels.elements.PanelTitle
import com.otusfoss.core.designsystem.shared.settings.components.SettingToggleRow
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PanelSheetScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun open() =
        compose.screenshot("panel_sheet") {
            WithBackDispatcher {
                PanelSheet(
                    open = true,
                    collapsedHeight = 64.dp,
                    onDismiss = {},
                    header = { Header() },
                ) {
                    SettingToggleRow("Unread only", checked = true, {})
                    SettingToggleRow("Has attachments", checked = false, {})
                    SettingToggleRow("Flagged", checked = false, {})
                }
            }
        }

    @Test
    fun header() = compose.screenshot("panel_sheet_header") { Header() }

    @Composable
    private fun Header() =
        PanelSheetHeader(
            navigation = { PanelNavigation("Close filters", {}, icon = PanelNavigationIcon.Close) },
            actions = { PanelTextAction("Reset", {}) },
        ) { PanelTitle("Filters") }
}
