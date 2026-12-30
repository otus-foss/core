package com.otusfoss.core.designsystem.mail.compose.components

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.mail.compose.elements.RichText
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class RichTextFieldScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun formatted() =
        compose.screenshot("rich_text_field") {
            RichTextField(
                "Text",
                RichText("<p>We're open <b>Monday to Friday</b>, 9:00 to 17:00.</p>"),
                Modifier.width(320.dp),
            )
        }
}
