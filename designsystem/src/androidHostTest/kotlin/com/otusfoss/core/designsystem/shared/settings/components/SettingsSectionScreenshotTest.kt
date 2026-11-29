package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.feedback.components.InfoText
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.shared.settings.elements.ValueButton
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SettingsSectionScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun withAvatar() =
        compose.screenshot("settings_section_avatar") {
            Column {
                SettingsSection("Work", avatar = DemoPeople.mira.avatar) {
                    SettingRow("Drafts", {}) { ValueButton("Drafts") }
                    SettingRow("Sent", {}) { ValueButton("Sent Items") }
                }
                SettingsSection("Personal") {
                    SettingToggleRow("Mark read on open", checked = true, {})
                }
            }
        }

    @Test
    fun withInfo() =
        compose.screenshot("settings_section_info") {
            Column {
                SettingsSection("New mail", info = InfoText("New mail", "Who sees what when mail arrives.")) {
                    SettingToggleRow("Notify", checked = true, {})
                }
                SettingsSection("Personal") {
                    SettingToggleRow("Mark read on open", checked = true, {})
                }
            }
        }
}
