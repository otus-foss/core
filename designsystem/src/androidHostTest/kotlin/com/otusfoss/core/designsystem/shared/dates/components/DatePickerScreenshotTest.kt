package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class DatePickerScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val allowed = LocalDate(1970, 1, 1)..LocalDate(2026, 3, 15)

    @Test
    fun monthYearAnyDay() =
        compose.screenScreenshot("month_year_picker_any_day") {
            WithBackDispatcher { MonthYearPicker(YearMonth(2026, 3), allowed, {}, { _, _ -> }) }
        }

    @Test
    fun birthday() =
        compose.screenScreenshot("birthday_picker") {
            WithBackDispatcher { BirthdayPicker(YearlyDate(9, 14, null), {}, {}, onRemove = {}) }
        }
}
