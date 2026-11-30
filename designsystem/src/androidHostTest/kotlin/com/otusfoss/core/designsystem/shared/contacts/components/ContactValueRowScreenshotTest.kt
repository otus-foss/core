package com.otusfoss.core.designsystem.shared.contacts.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_call
import com.otusfoss.core.designsystem.resources.symbol_mail
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ContactValueRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun values() = compose.screenshot("contact_value_rows") { Values() }

    @Test
    fun valuesLight() =
        compose.screenshot("contact_value_rows_light", palette = ThemeChoice(ThemeBase.Light).palette) { Values() }

    /** The primary address highlighted, a second one, a phone number, and a value without icon or label. */
    @Composable
    private fun Values() =
        Column(Modifier.width(320.dp)) {
            ContactValueRow(
                "grace@example.org",
                "Primary",
                icon = Res.drawable.symbol_mail,
                label = "Work",
                highlighted = true,
                onClick = {},
            )
            ContactValueRow(
                "grace.hopper@navy.example",
                null,
                icon = Res.drawable.symbol_mail,
                label = "Home",
                onClick = {},
            )
            ContactValueRow("+1 555 0100", "Mobile", icon = Res.drawable.symbol_call, label = "Mobile")
            ContactValueRow("Arlington, Virginia", null)
        }
}
