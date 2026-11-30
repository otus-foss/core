package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_notifications
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SettingPageRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun rows() =
        compose.screenshot("setting_page_row") {
            Column(Modifier.width(340.dp)) {
                SettingPageRow(
                    "Notifications",
                    {},
                    description = "Inbox only",
                    icon = Res.drawable.symbol_notifications,
                )
                SettingPageRow("Swipe actions", {})
            }
        }
}
