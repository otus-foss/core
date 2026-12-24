package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.dateformat.DateFormatPreference
import com.otusfoss.core.dateformat.DateFormatter
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.pages.components.PageText
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/**
 * Today is pinned, and every shot passes a start date, since the picker opens on its month.
 */
@RunWith(RobolectricTestRunner::class)
class CalendarScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun rangeStartOnly() = compose.screenScreenshot("date_range_picker_start") { Range("2024-03-12", end = null) }

    @Test
    fun rangeInOneMonth() = compose.screenScreenshot("date_range_picker_range") { Range("2024-03-04", "2024-03-15") }

    @Test
    fun rangeAcrossMonths() =
        compose.screenScreenshot("date_range_picker_across_months") { Range("2024-02-26", "2024-03-06") }

    @Test
    fun rangeFromToday() =
        compose.screenScreenshot("date_range_picker_from_today") {
            Range("2026-10-30", "2026-11-13", RangeDays.FromToday)
        }

    @Test
    fun rangeInLight() =
        compose.screenScreenshot("date_range_picker_light", palette = ThemeChoice(ThemeBase.Light).palette) {
            Range("2024-03-04", "2024-03-15")
        }

    @Test
    fun rangeRightToLeft() =
        compose.screenScreenshot("date_range_picker_rtl") {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Range("2024-03-04", "2024-03-15")
            }
        }

    @Composable
    private fun Range(
        start: String,
        end: String?,
        days: RangeDays = RangeDays.UntilToday,
    ) {
        Box(Modifier.fillMaxSize().padding(16.dp)) {
            PageText {
                val dates = DateFormatter(DateFormatPreference.YearMonthDayDashes)
                DateRangePicker(start, end, dates, days, LocalDate(2026, 10, 30)) { _, _ -> }
            }
        }
    }
}
