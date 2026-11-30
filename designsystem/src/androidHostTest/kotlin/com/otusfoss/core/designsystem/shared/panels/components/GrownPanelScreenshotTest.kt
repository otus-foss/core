package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.panels.elements.PanelNavigation
import com.otusfoss.core.designsystem.shared.panels.elements.PanelTitle
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class GrownPanelScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun quickView() = compose.screenshot("grown_panel_quick") { Grown(GROWN_EXPANDED_STOP) }

    @Test
    fun lastStop() = compose.screenshot("grown_panel_last_stop") { Grown(GROWN_LAST_STOP) }

    @Composable
    private fun Grown(stop: Int) {
        val expansion = rememberPanelExpansion(listOf(grownStopHeight(120.dp), grownStopHeight(320.dp)))
        LaunchedEffect(expansion) { expansion.expandTo(stop) }
        Box(Modifier.fillMaxSize().background(OtusColors.bgRegular)) {
            PanelScrim(expansion)
            ContextPanel(
                navigation = { PanelNavigation("Open navigation", {}) },
                placement = ChipPlacement.None,
                motion =
                    PanelMotion(expansion = expansion) {
                        GrownPanelLayers(
                            expansion,
                            lastStopOpen = stop == GROWN_LAST_STOP,
                            quick = { Line("Quick view: Unread, Today") },
                            lastStop = { Line("Every filter: people, dates, folders") },
                            shared = { Line("Shared: 12 messages match") },
                        )
                    },
            ) { PanelTitle("Inbox", Modifier.padding(start = PanelTokens.titleStart)) }
        }
    }

    @Composable
    private fun Line(text: String) = Text(text, Modifier.padding(16.dp), color = OtusColors.text2)
}
