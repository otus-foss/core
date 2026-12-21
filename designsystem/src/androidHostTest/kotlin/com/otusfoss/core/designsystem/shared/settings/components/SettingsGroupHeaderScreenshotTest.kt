package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_palette
import com.otusfoss.core.designsystem.resources.symbol_swipe_left
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SettingsGroupHeaderScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // The first group has no hairline above it; the next is divided from it.
    @Test
    fun groups() =
        compose.screenshot("settings_group_header") {
            Column(Modifier.width(340.dp)) {
                SettingsGroupHeader("Appearance › Theme", Res.drawable.symbol_palette, {}, divided = false)
                SettingToggleRow("Match the system", checked = true, {})
                SettingsGroupHeader("Inbox › Swipe actions", Res.drawable.symbol_swipe_left, {}, divided = true)
                SettingToggleRow("Swipe to archive", checked = false, {})
                SettingsGroupHeader("Accounts › Work › Signatures and identities", null, {}, divided = true)
            }
        }
}
