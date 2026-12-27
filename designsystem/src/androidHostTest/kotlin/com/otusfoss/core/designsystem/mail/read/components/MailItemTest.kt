package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_error
import com.otusfoss.core.designsystem.resources.symbol_key
import com.otusfoss.core.designsystem.resources.symbol_notifications
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class MailItemTest {
    @get:Rule
    val compose = createComposeRule()

    private val taps = mutableListOf<String>()

    @Test
    fun items() = compose.screenshot("mail_items") { Items() }

    @Test
    fun itemsLight() =
        compose.screenshot("mail_items_light", palette = ThemeChoice(ThemeBase.Light).palette) { Items() }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun largeText() =
        compose.screenshot("mail_items_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                Items()
            }
        }

    @Test
    fun anItemAndItsButtonAreSeparateTouchTargets() {
        compose.screenshot("mail_items_taps") { Items() }
        compose.onNodeWithText("Not delivered to Anna Berg", substring = true).performClick()
        compose.onNodeWithText("Copy").assertHeightIsAtLeast(Sizes.touchTarget).performClick()
        assertEquals(listOf("reply", "copy"), taps)
    }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun openingAnItemKeepsItsFirstRowInPlace() {
        val title = "Not delivered to Anna Berg and 2 others"
        var open by mutableStateOf(false)
        compose.setContent { OtusTheme { MailCard { MailItem(Res.drawable.symbol_error, title, open = open) } } }
        val words = { compose.onNodeWithText(title, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot }
        val folded = words()

        open = true
        compose.waitForIdle()

        assertEquals(folded.top, words().top)
        assertTrue(words().height > folded.height, "The title should wrap")
    }

    @Test
    fun history() {
        compose.screenshot("thread_card") {
            ThreadCard(
                "5 messages",
                DemoRead.thread,
                current = 3,
                progress = { 1f },
                onSelect = { taps += "message $it" },
                onFold = { taps += "fold" },
            )
        }
        compose.onNodeWithText("5 messages").performClick()
        compose.onNodeWithText(DemoRead.thread[1].preview).performClick()
        assertEquals(listOf("fold", "message 1"), taps)
    }

    @Composable
    private fun Items() =
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.l)) {
            MailCard {
                MailItem(Res.drawable.symbol_error, "Not delivered to Anna Berg and 2 others", open = true) {
                    taps += "reply"
                }
                MailItemText("550 5.1.1 The email account that you tried to reach does not exist.")
            }
            MailCard {
                val copy = UiAction("Copy") { taps += "copy" }
                MailItem(Res.drawable.symbol_key, "418 205", detail = "One-time code", action = copy)
            }
            MailCard { MailItem(Res.drawable.symbol_notifications, "No reply yet", detail = "Sent a week ago") }
        }
}
