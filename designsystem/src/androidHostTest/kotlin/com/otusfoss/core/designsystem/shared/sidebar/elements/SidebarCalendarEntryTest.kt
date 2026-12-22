package com.otusfoss.core.designsystem.shared.sidebar.elements

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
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
class SidebarCalendarEntryTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun shownAndHidden() = compose.screenshot("sidebar_calendar_entry") { Calendars() }

    @Test
    fun shownAndHiddenLight() =
        compose.screenshot("sidebar_calendar_entry_light", palette = ThemeChoice(ThemeBase.Light).palette) {
            Calendars()
        }

    @Test
    fun shownAndHiddenOnBlack() =
        compose.screenshot("sidebar_calendar_entry_black", palette = ThemeChoice(ThemeBase.Black).palette) {
            Calendars()
        }

    @Test
    fun rowsGrowWithLargeText() = compose.screenshot("sidebar_calendar_entry_large_text") { Calendars(textScale = 2f) }

    @Test
    fun aTapShowsOrHidesTheCalendar() {
        compose.setContent {
            var shown by remember { mutableStateOf(true) }
            OtusTheme { SidebarCalendarEntry("Work", FolderColor.Blue, shown, { shown = it }) }
        }
        compose.onNodeWithText("Work").assertIsOn().performClick()
        compose.onNodeWithText("Work").assertIsOff()
    }

    @Composable
    private fun Calendars(textScale: Float = 1f) =
        OnPage(width = 320.dp, textScale = textScale, surface = OtusColors.bgDark) {
            val inset = Modifier.padding(horizontal = 8.dp)
            SidebarCalendarEntry("Work", FolderColor.Blue, shown = true, {}, inset)
            SidebarCalendarEntry("Gallery", FolderColor.Teal, shown = true, {}, inset)
            SidebarCalendarEntry("Personal", FolderColor.Orange, shown = false, {}, inset)
            SidebarCalendarEntry("Imported from the old office server", FolderColor.Default, shown = true, {}, inset)
            SidebarCalendarEntry("Holidays", FolderColor.Default, shown = false, {}, inset)
        }
}
