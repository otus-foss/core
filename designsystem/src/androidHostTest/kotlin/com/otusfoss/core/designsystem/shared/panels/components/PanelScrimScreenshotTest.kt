package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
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
class PanelScrimScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // The page under a grown panel dims; the panel stays bright above it.
    @Test
    fun overPage() =
        compose.screenshot("panel_scrim") {
            val expansion = rememberPanelExpansion(listOf(grownStopHeight(96.dp)))
            LaunchedEffect(expansion) { expansion.expandTo(1) }
            Box(Modifier.fillMaxSize().background(OtusColors.bgRegular)) {
                Column(Modifier.padding(top = 200.dp, start = 24.dp)) {
                    listOf(
                        "Mira Chen",
                        "Tomas Berg",
                        "Lena Park",
                    ).forEach { Text(it, Modifier.padding(vertical = 12.dp)) }
                }
                PanelScrim(expansion)
                ContextPanel(
                    navigation = { PanelNavigation("Open navigation", {}) },
                    placement = ChipPlacement.None,
                    motion = PanelMotion(expansion = expansion) { Text("Quick view", Modifier.padding(16.dp)) },
                ) { PanelTitle("Inbox", Modifier.padding(start = PanelTokens.titleStart)) }
            }
        }
}
