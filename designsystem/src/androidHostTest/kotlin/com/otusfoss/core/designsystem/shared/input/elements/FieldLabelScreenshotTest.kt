package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_info
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class FieldLabelScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun plain() = compose.screenshot("field_label") { FieldLabel("First name", Modifier.width(320.dp)) }

    // The action overhangs the line, so the field sits as close below as under a plain label.
    @Test
    fun withAction() =
        compose.screenshot("field_label_action") {
            Column(Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FieldLabel("App password") {
                    IconButton(
                        "About app passwords",
                        {},
                        look = IconButtonLook.Bare,
                    ) { Symbol(Res.drawable.symbol_info) }
                }
                InputBox("", {}, "App password", InputLook("16 characters", InputKind.Password))
            }
        }
}
