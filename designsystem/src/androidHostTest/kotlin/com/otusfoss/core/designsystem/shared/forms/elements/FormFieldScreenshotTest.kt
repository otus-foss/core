package com.otusfoss.core.designsystem.shared.forms.elements

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class FormFieldScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun empty() = compose.screenshot("form_field_empty") { FormField("To", "", {}, WIDTH) }

    @Test
    fun placeholder() =
        compose.screenshot("form_field_placeholder") {
            FormField("Subject", "", {}, WIDTH, placeholder = "Subject")
        }

    @Test
    fun filled() =
        compose.screenshot("form_field_filled") {
            FormField("Subject", "Receipts for October", {}, WIDTH)
        }

    @Test
    fun long() = compose.screenshot("form_field_long") { FormField("Title", LONG, {}, WIDTH) }

    @Test
    fun typingPastTheEndScrollsToTheCursor() {
        var value by mutableStateOf("")
        compose.setContent { OtusTheme { FormField("Title", value, { value = it }, WIDTH) } }
        compose.onNodeWithContentDescription("Title").performTextInput(LONG)
        compose.waitForIdle()
        val field = compose.onNodeWithContentDescription("Title").fetchSemanticsNode()
        assertTrue(field.config[SemanticsProperties.HorizontalScrollAxisRange].value() > 0f)
    }

    private companion object {
        const val LONG = "Walkthrough of the autumn exhibition with Nina Rossi and Eli Baum"
        val WIDTH = Modifier.width(320.dp)
    }
}
