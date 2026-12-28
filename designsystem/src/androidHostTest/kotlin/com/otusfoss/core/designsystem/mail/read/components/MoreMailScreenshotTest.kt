package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class MoreMailScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun open() =
        compose.screenshot("more_mail_open") {
            MoreMail("More from Grace Hopper", LINES, open = true, {}, {}, Modifier.width(344.dp))
        }

    @Test
    fun folded() =
        compose.screenshot("more_mail_folded") {
            MoreMail("More from Grace Hopper", LINES, open = false, {}, {}, Modifier.width(344.dp))
        }

    @Test
    fun anUnreadLineSaysSo() {
        compose.setContent {
            OtusTheme { MoreMail("More from Grace Hopper", LINES, open = true, {}, {}) }
        }
        compose
            .onNodeWithText("Budget sign-off")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Unread"))
        compose
            .onNodeWithText("Offsite agenda")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription))
    }

    private companion object {
        val LINES =
            listOf(
                MailLine("Budget sign-off", "The numbers are final, please confirm by Friday.", "9 Oct", unread = true),
                MailLine("Offsite agenda", "Here is the draft for the two days in November.", "2 Oct"),
                MailLine(
                    "Re: Compiler meeting notes and the follow-up actions for the whole team",
                    "Thanks, I added my notes at the end.",
                    "28 Sep",
                ),
            )
    }
}
