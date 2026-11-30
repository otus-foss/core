package com.otusfoss.core.designsystem.mail.inbox.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_content_copy
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class MailboxQuickUseScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun enabledAndDisabled() =
        compose.screenshot("mailbox_quick_use") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MailboxQuickUse(UiAction("482 913", Res.drawable.symbol_content_copy) {})
                MailboxQuickUse(UiAction("Expired", Res.drawable.symbol_content_copy, enabled = false) {})
            }
        }
}
