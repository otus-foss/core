package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.resources.symbol_calendar_month
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.resources.symbol_folder
import com.otusfoss.core.designsystem.resources.symbol_schedule
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SheetRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun rows() = compose.screenshot("sheet_rows") { Rows() }

    @Test
    fun light() = compose.screenshot("sheet_rows_light", palette = ThemeChoice(ThemeBase.Light).palette) { Rows() }

    /** Rows without icons, the one in use checked. */
    @Test
    fun choices() =
        compose.screenshot("sheet_rows_choices") {
            Column(Modifier.width(412.dp)) {
                SheetRow(null, "In 3 days", {}, value = "Mon, 8:00")
                SheetRow(null, "In a week", {}, value = "Fri Nov 6, 8:00", checked = true)
                SheetRow(null, "Pick date and time", {}, opens = true)
            }
        }

    /** A row whose second line explains it, between two without one. */
    @Test
    fun details() =
        compose.screenshot("sheet_rows_details") {
            Column(Modifier.width(412.dp)) {
                SheetRow(Res.drawable.symbol_schedule, "Snooze", {}, checked = true)
                SheetRow(Res.drawable.symbol_folder, "Move", {}, detail = "Swaps with Button 2")
                SheetRow(Res.drawable.symbol_folder, "Move to folder…", {}, opens = true)
            }
        }

    @Test
    fun tintedValues() = compose.screenshot("sheet_rows_tinted") { Tinted() }

    @Test
    fun tintedValuesLight() =
        compose.screenshot("sheet_rows_tinted_light", palette = ThemeChoice(ThemeBase.Light).palette) { Tinted() }

    @Test
    fun largeText() =
        compose.screenshot("sheet_rows_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                Tinted()
            }
        }

    /** A short calendar name, one too long for the row, and the event sheet's date row. */
    @Composable
    private fun Tinted() {
        val tint = FolderColor.Blue.tint
        val icon = Res.drawable.symbol_calendar_month
        Column(Modifier.width(412.dp)) {
            SheetRow(icon, "Calendar", {}, value = "Personal", opens = true, valueTint = tint)
            SheetRow(icon, "Calendar", {}, value = LONG_NAME, opens = true, valueTint = tint)
            SheetRow(Res.drawable.symbol_event, "Date and time", {}, value = "Fri 12 Mar, 20:00", opens = true)
        }
    }

    /** A preview longer than its row fades at the end. */
    @Composable
    private fun Rows() =
        Column(Modifier.width(412.dp)) {
            SheetRow(Res.drawable.symbol_schedule, "Snooze until", {}, value = "Mon 8:00")
            SheetRow(Res.drawable.symbol_folder, "Move to", {}, opens = true)
            PreviewRow("Opening hours", "We're open Monday to Friday, 9:00 to 17:00, and on Saturday until noon.", {})
            PreviewRow("Refund", "Your refund is on its way.", {})
            SheetRow(Res.drawable.symbol_add, "Save this text as a template", {}, adds = true)
        }

    private companion object {
        const val LONG_NAME = "Birkental community theatre rehearsals and concerts"
    }
}
