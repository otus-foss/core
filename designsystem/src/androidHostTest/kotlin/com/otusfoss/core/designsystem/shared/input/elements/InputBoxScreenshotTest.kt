package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_alternate_email
import com.otusfoss.core.designsystem.resources.symbol_notes
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class InputBoxScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun iconAndPlaceholder() =
        compose.screenshot("input_box_icon_placeholder") {
            InputBox("", {}, "Note", InputLook("Add a note", icon = Res.drawable.symbol_notes), WIDTH)
        }

    @Test
    fun removable() =
        compose.screenshot("input_box_removable") {
            InputBox(
                "ada@example.com",
                {},
                "Email",
                InputLook(kind = InputKind.Email, icon = Res.drawable.symbol_alternate_email, valid = true),
                WIDTH,
                onRemove = {},
            )
        }

    @Test
    fun longValueRemovable() =
        compose.screenshot("input_box_long_value_removable") {
            InputBox(
                "ada.lovelace@analytical-engine.example.com",
                {},
                "Email",
                InputLook(kind = InputKind.Email, valid = false),
                WIDTH,
                onRemove = {},
            )
        }

    /** Only a few pixels are hidden, which already cuts the last letter. */
    @Test
    fun valueLongByLessThanALetter() =
        compose.screenshot("input_box_barely_long_value") {
            InputBox(
                "Rear Admiral",
                {},
                "Title",
                InputLook(icon = Res.drawable.symbol_notes),
                Modifier.width(176.dp),
                onRemove = {},
            )
        }

    private companion object {
        val WIDTH = Modifier.width(320.dp)
    }
}
