package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_person
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.settings.elements.ValueButton
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class DependentSettingsScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // The rows under an off switch stay in place, dimmed.
    @Test
    fun waiting() = compose.screenshot("dependent_settings_off") { WaitingRows() }

    // A page sets a text style with a color of its own, which the dimmed rows have to beat.
    @Test
    fun waitingOnAPage() =
        compose.screenshot("dependent_settings_on_page") { ProvideTextStyle(panelTextStyle()) { WaitingRows() } }

    @Composable
    private fun WaitingRows() =
        Column(Modifier.width(340.dp)) {
            SettingToggleRow("Show sender", checked = false, {})
            DependentSettings(enabled = false) {
                SettingRow("Sender order", {}, description = "Needs Show sender") { ValueButton("First name") }
                SettingToggleRow("Bold unread senders", checked = true, {}, description = "Needs Show sender")
                SettingPageRow(
                    "Sender avatars",
                    {},
                    description = "Needs Show sender",
                    icon = Res.drawable.symbol_person,
                )
            }
        }
}
