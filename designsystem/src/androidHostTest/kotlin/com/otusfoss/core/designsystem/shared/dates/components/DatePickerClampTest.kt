package com.otusfoss.core.designsystem.shared.dates.components

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.otusfoss.core.dateformat.DateFormatPreference
import com.otusfoss.core.dateformat.DateFormatter
import com.otusfoss.core.designsystem.theme.OtusTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class DatePickerClampTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val today = LocalDate(2026, 10, 4)
    private var confirmed: LocalDate? = null

    @Test
    fun futureInitialDateIsClampedAndFutureOptionsAreAbsent() {
        showPicker(2026, 12, 31)
        choice("Month", "October").assertIsSelected()
        choice("Day", "4").assertIsSelected()
        compose.onNodeWithText("November").assertDoesNotExist()
        compose.onNodeWithText("2027").assertDoesNotExist()
        compose.onNodeWithText("5").assertDoesNotExist()
        compose.onNodeWithText("Go").performClick()
        compose.runOnIdle { assertEquals(today, confirmed) }
    }

    @Test
    fun switchingFromOlderYearClampsFutureMonthAndDayToToday() {
        showPicker(2025, 12, 31)
        choice("Month", "December").assertIsSelected()
        choice("Day", "31").assertIsSelected()
        choose("Year", "2026")
        choice("Month", "October").assertIsSelected()
        choice("Day", "4").assertIsSelected()
        compose.onNodeWithText("Go").performClick()
        compose.runOnIdle { assertEquals(today, confirmed) }
    }

    @Test
    fun earlierMonthsRetainAllDaysAndCanStillBeSelected() {
        showPicker(2026, 10, 4)
        choose("Month", "September")
        choose("Day", "30")
        compose.onNodeWithText("Go").performClick()
        compose.runOnIdle { assertEquals(LocalDate(2026, 9, 30), confirmed) }
    }

    @Test
    fun aRangeFromTodayOffersNoPastDayOfThisMonth() {
        val dates = DateFormatter(DateFormatPreference.YearMonthDayDashes)
        compose.setContent {
            OtusTheme { DateRangePicker(null, null, dates, RangeDays.FromToday, LocalDate(2026, 10, 30)) { _, _ -> } }
        }
        compose.onNodeWithText("November 2026").performClick()
        choose("Month", "October")
        choice("Day", "30").assertExists()
        choice("Day", "1").assertDoesNotExist()
        choice("Day", "29").assertDoesNotExist()
    }

    private fun showPicker(
        year: Int,
        month: Int,
        day: Int,
    ) {
        compose.setContent {
            OtusTheme {
                MonthYearPicker(
                    YearMonth(year, month),
                    LocalDate(1970, 1, 1)..today,
                    {},
                    { _, date -> confirmed = date },
                    initialDay = day,
                )
            }
        }
    }

    private fun choose(
        column: String,
        value: String,
    ) {
        compose.onNodeWithContentDescription("$column choices").performScrollToNode(hasText(value))
        choice(column, value).performClick()
    }

    private fun choice(
        column: String,
        value: String,
    ) = compose.onNode(hasText(value) and hasAnyAncestor(hasContentDescription("$column choices")))
}
