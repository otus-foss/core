package com.otusfoss.core.designsystem.mail.brand.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.brand.AppIconStyle
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class MailAppIconScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun everyStyle() =
        compose.screenshot("mail_app_icon_styles") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AppIconStyle.entries.chunked(PER_ROW).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { row.forEach { MailAppIcon(it) } }
                }
            }
        }

    private companion object {
        const val PER_ROW = 4
    }
}
