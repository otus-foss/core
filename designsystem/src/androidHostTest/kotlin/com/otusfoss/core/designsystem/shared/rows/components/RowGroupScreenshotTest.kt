package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_calendar_month
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.resources.symbol_folder
import com.otusfoss.core.designsystem.resources.symbol_schedule
import com.otusfoss.core.designsystem.resources.symbol_settings
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class RowGroupScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun onSheet() = compose.screenshot("row_group") { Group(raised = false) }

    @Test
    fun raised() = compose.screenshot("row_group_raised") { Group(raised = true) }

    // A preview longer than its row fades at the end.
    @Test
    fun previews() =
        compose.screenshot("row_group_preview") {
            RowGroup(
                listOf(
                    { PreviewRow("Opening hours", "We're open Monday to Friday, 9:00 to 17:00, and on Saturday.", {}) },
                    { PreviewRow("Refund", "Your refund is on its way.", {}) },
                ),
                Modifier.width(320.dp),
            )
        }

    /** Rows without icons, the one in use checked. */
    @Test
    fun choices() =
        compose.screenshot("row_group_choices") {
            RowGroup(
                listOf(
                    { GroupRow(null, "In 3 days", {}, value = "Mon, 8:00") },
                    { GroupRow(null, "In a week", {}, value = "Fri Nov 6, 8:00", checked = true) },
                    { GroupRow(null, "Pick date and time", {}, opens = true) },
                ),
                Modifier.width(320.dp),
            )
        }

    @Test
    fun tintedValues() = compose.screenshot("row_group_tinted") { TintedGroup() }

    @Test
    fun tintedValuesLight() =
        compose.screenshot("row_group_tinted_light", palette = ThemeChoice(ThemeBase.Light).palette) { TintedGroup() }

    @Test
    fun tintedValuesBlack() =
        compose.screenshot("row_group_tinted_black", palette = ThemeChoice(ThemeBase.Black).palette) { TintedGroup() }

    @Test
    fun largeText() =
        compose.screenshot("row_group_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                TintedGroup()
            }
        }

    /** A short calendar name, one too long for the row, and the event sheet's date row. */
    @Composable
    private fun TintedGroup() {
        val tint = FolderColor.Blue.tint
        val icon = Res.drawable.symbol_calendar_month
        RowGroup(
            listOf(
                { GroupRow(icon, "Calendar", {}, value = "Personal", opens = true, valueTint = tint) },
                { GroupRow(icon, "Calendar", {}, value = LONG_NAME, opens = true, valueTint = tint) },
                { GroupRow(Res.drawable.symbol_event, "Date and time", {}, value = "Fri 12 Mar, 20:00", opens = true) },
            ),
            Modifier.width(320.dp),
        )
    }

    @Composable
    private fun Group(raised: Boolean) =
        RowGroup(
            listOf(
                { GroupRow(Res.drawable.symbol_schedule, "Snooze until", {}, value = "Mon 8:00") },
                { GroupRow(Res.drawable.symbol_folder, "Move to", {}, opens = true) },
                { GroupRow(Res.drawable.symbol_settings, "Rules", {}) },
            ),
            Modifier.width(320.dp),
            raised = raised,
        )

    private companion object {
        const val LONG_NAME = "Birkental community theatre rehearsals"
    }
}
