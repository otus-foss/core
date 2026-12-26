package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class InputFieldScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun placeholder() =
        compose.screenshot("input_field_placeholder") {
            InputField("Server", "", {}, WIDTH, placeholder = "mail.example.com", kind = InputKind.Url)
        }

    @Test
    fun filled() = compose.screenshot("input_field_filled") { InputField("Name", "Ada Lovelace", {}, WIDTH) }

    @Test
    fun supportingText() =
        compose.screenshot("input_field_supporting_text") {
            InputField(
                "Email",
                "ada@example.com",
                {},
                WIDTH,
                note = InputNote("Replies go to this address"),
                kind = InputKind.Email,
            )
        }

    @Test
    fun password() =
        compose.screenshot("input_field_password") {
            InputField("App password", "correct-horse", {}, WIDTH, kind = InputKind.Password)
        }

    @Test
    fun longValue() =
        compose.screenshot("input_field_long_value") {
            InputField("Server", "https://jmap.mail.analytical-engine.example.com/.well-known/jmap", {}, WIDTH)
        }

    @Test
    fun valid() =
        compose.screenshot("input_field_valid") {
            InputField(
                "Server",
                "mail.example.org",
                {},
                WIDTH,
                note = InputNote("Connects to https://mail.example.org/.well-known/jmap", valid = true),
                kind = InputKind.Url,
            )
        }

    @Test
    fun invalid() =
        compose.screenshot("input_field_invalid") {
            InputField(
                "Server",
                "asdf",
                {},
                WIDTH,
                note = InputNote("This doesn't look like a server address.", valid = false),
                kind = InputKind.Url,
            )
        }

    @Test
    fun multilineEmpty() =
        compose.screenshot("multiline_field_empty") {
            MultilineField("Message", "", {}, WIDTH, placeholder = "Write your reply")
        }

    @Test
    fun multilineFilled() =
        compose.screenshot("multiline_field_filled") {
            val text = "Thanks for your mail. I'm away until November 13.\n\nIf it can't wait, call the office.\n\nAda"
            MultilineField("Message", text, {}, WIDTH)
        }

    private companion object {
        val WIDTH = Modifier.width(320.dp)
    }
}
