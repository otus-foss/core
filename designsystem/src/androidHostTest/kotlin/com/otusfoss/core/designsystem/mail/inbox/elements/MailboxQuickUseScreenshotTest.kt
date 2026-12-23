package com.otusfoss.core.designsystem.mail.inbox.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_content_copy
import com.otusfoss.core.designsystem.resources.symbol_local_shipping
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens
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

    @Test
    fun largeTextGrowsTheShortcut() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 2f)) {
                OtusTheme { MailboxQuickUse(UiAction("482 913", Res.drawable.symbol_content_copy) {}) }
            }
        }
        val height =
            compose
                .onNodeWithText("482 913")
                .fetchSemanticsNode()
                .size.height
        assertTrue(height > InboxTokens.quickUseHeight.value, "The shortcut was $height px tall")
    }

    private fun shortcutWidth(label: String) =
        compose
            .onNodeWithText(label)
            .fetchSemanticsNode()
            .size.width
}
