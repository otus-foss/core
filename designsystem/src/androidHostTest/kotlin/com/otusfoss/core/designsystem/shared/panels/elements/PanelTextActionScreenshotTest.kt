package com.otusfoss.core.designsystem.shared.panels.elements

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.panels.components.ChipPlacement
import com.otusfoss.core.designsystem.shared.panels.components.ContextPanel
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PanelTextActionScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // Its label ends at the page's side inset, in the header row of a panel without a rail.
    @Test
    fun inPanelHeader() =
        compose.screenshot("panel_text_action") {
            ContextPanel(
                placement = ChipPlacement.None,
                navigation = { PanelNavigation("Stop selecting", {}, icon = PanelNavigationIcon.Close) },
                trailingAction = { PanelTextAction("Select all", {}) },
            ) { PanelTitle("3 selected", Modifier.padding(start = PanelTokens.titleStart)) }
        }
}
