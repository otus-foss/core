package com.otusfoss.core.designsystem.shared.forms.elements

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

    private companion object {
        val WIDTH = Modifier.width(320.dp)
    }
}
