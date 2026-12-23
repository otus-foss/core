package com.otusfoss.core.designsystem.shared.contacts.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_cake
import com.otusfoss.core.designsystem.resources.symbol_notes
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ContactInputFieldScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** A typed field, an empty one, and a picked one, each with its remove button. */
    @Test
    fun fields() =
        compose.screenshot("contact_input_fields") {
            Column(Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ContactInputField("Note", "Met at the compiler workshop", {}, Res.drawable.symbol_notes, {})
                ContactInputField("Nickname", "", {}, Res.drawable.symbol_notes, {})
                ContactPickerField("Birthday", "9 December 1906", Res.drawable.symbol_cake, {}, {})
            }
        }
}
