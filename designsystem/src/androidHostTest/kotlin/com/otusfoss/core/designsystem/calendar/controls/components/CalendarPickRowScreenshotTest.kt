package com.otusfoss.core.designsystem.calendar.controls.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.rows.components.RowGroup
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class CalendarPickRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun calendarsInACard() = compose.screenshot("calendar_pick_rows") { Calendars() }

    @Test
    fun calendarsInACardLight() =
        compose.screenshot("calendar_pick_rows_light", palette = ThemeChoice(ThemeBase.Light).palette) { Calendars() }

    @Test
    fun calendarsInACardOnBlack() =
        compose.screenshot("calendar_pick_rows_black", palette = ThemeChoice(ThemeBase.Black).palette) { Calendars() }

    @Test
    fun rowsGrowWithLargeText() = compose.screenshot("calendar_pick_rows_large_text") { Calendars(textScale = 2f) }

    @Test
    fun onlyTheChosenCalendarIsSelected() {
        compose.setContent { OtusTheme { Calendars() } }
        compose.onNodeWithText("Work").assertIsSelected()
        compose.onNodeWithText("Gallery").assertIsNotSelected()
    }

    @Composable
    private fun Calendars(textScale: Float = 1f) =
        OnPage(textScale = textScale, surface = OtusColors.bgDark) {
            RowGroup(
                listOf(
                    { CalendarPickRow("Work", FolderColor.Blue, selected = true, {}) },
                    { CalendarPickRow("Gallery", FolderColor.Teal, selected = false, {}) },
                    { CalendarPickRow(LONG_NAME, FolderColor.Orange, selected = false, {}) },
                ),
                Modifier.padding(horizontal = 8.dp),
            )
        }
}

private const val LONG_NAME = "Exhibitions and fairs we share with the printers"
