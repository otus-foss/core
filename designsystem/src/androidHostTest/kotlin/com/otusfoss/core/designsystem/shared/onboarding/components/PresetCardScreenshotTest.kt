package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.settings.components.SettingToggleRow
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PresetCardScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun unselected() =
        compose.screenshot("preset_card_unselected") {
            PresetCard(DemoPresets.private, selected = false, expanded = false, {}, {}, WIDTH) {}
        }

    @Test
    fun selectedWithNote() =
        compose.screenshot("preset_card_selected") {
            PresetCard(DemoPresets.relaxed, selected = true, expanded = false, {}, {}, WIDTH) {}
        }

    @Test
    fun selectedExpanded() = compose.screenshot("preset_card_expanded") { Expanded() }

    @Test
    fun selectedExpandedLight() =
        compose.screenshot("preset_card_expanded_light", palette = ThemeChoice(ThemeBase.Light).palette) { Expanded() }

    @Composable
    private fun Expanded() =
        PresetCard(DemoPresets.relaxed, selected = true, expanded = true, {}, {}, WIDTH) {
            SettingToggleRow("Load images", checked = true, {})
            SettingToggleRow("New mail alerts", checked = false, {})
        }

    private companion object {
        val WIDTH = Modifier.width(328.dp)
    }
}
