package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** The sheets of a held link and of one whose text names another site. */
@RunWith(RobolectricTestRunner::class)
class LinkSheetsScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun link() =
        compose.screenScreenshot("link_sheet") {
            LinkSheet(address("https://docs.companya.example/brief/q4", "companya.example"), {}, {}, {})
        }

    // More address than the sheet has room for: the end fades and the buttons stay.
    @Test
    fun fullSheet() =
        compose.screenScreenshot("link_sheet_full") {
            val token = "9f2c71e0b84d4a63a1c5e7d20f6b8e39".repeat(40)
            LinkSheet(address("https://docs.companya.example/brief/q4?token=$token", "companya.example"), {}, {}, {})
        }

    @Test
    fun warning() =
        compose.screenScreenshot("link_warning_sheet") {
            LinkWarningSheet(
                address("companya.example/login", "companya.example"),
                address("https://companya.example.signin24.example/login?user=alex", "signin24.example"),
                {},
                {},
            )
        }

    private fun address(
        text: String,
        site: String,
    ) = text.indexOf(site).let { LinkAddress(text, it..<it + site.length) }
}
