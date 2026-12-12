package com.otusfoss.core.designsystem.mail.inbox.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_content_copy
import com.otusfoss.core.designsystem.resources.symbol_local_shipping
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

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

    @Test
    fun shortcutGrowsToFitTheDateAndExposesOnlyTheNewLabel() {
        val label = mutableStateOf("Track")
        val date = "Dec 12–15"
        compose.setContent {
            OtusTheme {
                Row(horizontalArrangement = Arrangement.End) {
                    MailboxQuickUse(UiAction(label.value, Res.drawable.symbol_local_shipping) {})
                }
            }
        }
        val before = shortcutWidth("Track")
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { label.value = date }
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(80)
        compose.onNodeWithText("Track").assertDoesNotExist()
        val during = shortcutWidth(date)
        compose.mainClock.autoAdvance = true
        val after = shortcutWidth(date)
        assertTrue(before < during && during < after, "Shortcut widths were $before, $during, $after")
    }

    private fun shortcutWidth(label: String) =
        compose
            .onNodeWithText(label)
            .fetchSemanticsNode()
            .size.width
}
