package com.otusfoss.core.designsystem.mail.compose.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextRange
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.otusfoss.core.designsystem.mail.compose.components.CompactSendButton
import com.otusfoss.core.designsystem.mail.compose.components.FormatButton
import com.otusfoss.core.designsystem.mail.compose.components.FormattingBar
import com.otusfoss.core.designsystem.mail.compose.components.RichTextBody
import com.otusfoss.core.designsystem.mail.compose.elements.RichText
import com.otusfoss.core.designsystem.mail.compose.elements.TextFormat
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_attach_file
import com.otusfoss.core.designsystem.screenshot.shotPath
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The formatting row the compose page shows above the keyboard, rendered on its own because a
 * Robolectric window has no keyboard to raise.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h400dp-xxhdpi")
@OptIn(ExperimentalRoborazziApi::class)
class FormattingRowTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun boldTurnsOnForWhatIsTypedNextAndShowsFilled() {
        showBar()
        val body = compose.onNodeWithContentDescription("Write your message")
        body.performTextInput(" ")
        compose.onNodeWithContentDescription("Bold").performClick()
        body.performTextInput("updated numbers")
        compose.onNodeWithContentDescription("Bold").assertIsSelected()
        captureScreenRoboImage(shotPath("compose_formatting_row"))
    }

    @Test
    fun aHardwareKeyboardTurnsBoldOnAndAsksForALinksAddress() {
        var links = 0
        val text = RichText("<p>Thursday</p>")
        compose.setContent {
            OtusTheme { RichTextBody(text, "Write your message", Modifier.formattingKeys(text) { links++ }) }
        }
        val body = compose.onNodeWithContentDescription("Write your message")
        body.requestFocus()
        body.performKeyInput {
            withKeyDown(Key.CtrlLeft) {
                pressKey(Key.B)
                pressKey(Key.K)
            }
        }
        compose.runOnIdle {
            assertTrue(text.isActive(TextFormat.Bold))
            assertEquals(1, links)
        }
    }

    @Test
    fun aSelectionShowsOnlyTheFormatsThatChangeIt() {
        showBar()
        compose.onNodeWithContentDescription("Write your message").performTextInputSelection(TextRange(0, 8))
        listOf("Attach", "Bulleted list", "Numbered list").forEach {
            compose.onNodeWithContentDescription(it).assertDoesNotExist()
        }
        listOf("Bold", "Italic", "Link", "Clear formatting").forEach {
            compose.onNodeWithContentDescription(it).assertIsDisplayed()
        }
    }

    private fun showBar() {
        compose.setContent {
            OtusTheme {
                val text =
                    remember { RichText("<p>Thursday works for me. I'll bring the</p>") }
                Surface(Modifier.fillMaxSize(), color = OtusColors.bgRegular) {
                    Box {
                        RichTextBody(text, "Write your message")
                        FormattingBar(
                            text,
                            onLink = {},
                            Modifier.align(Alignment.BottomCenter).padding(ActionBarTokens.barInset),
                            leading = {
                                FormatButton(
                                    "Attach",
                                    Res.drawable.symbol_attach_file,
                                    false,
                                    {},
                                    enabled = false,
                                )
                            },
                            trailing = { CompactSendButton("Send to Grace", {}, enabled = true) },
                        )
                    }
                }
            }
        }
    }
}
