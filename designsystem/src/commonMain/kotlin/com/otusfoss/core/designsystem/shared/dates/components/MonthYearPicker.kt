package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.shared.selection.elements.WheelHold
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.number

/**
 * A sheet with wheels for a month within [allowedDates], with an optional day. Go gives the choice
 * to [onConfirm], with a null date when the day is left as Any.
 */
@Composable
public fun MonthYearPicker(
    initialMonth: YearMonth,
    allowedDates: ClosedRange<LocalDate>,
    onDismiss: () -> Unit,
    onConfirm: (YearMonth, LocalDate?) -> Unit,
    initialDay: Int? = null,
) {
    val minDate = allowedDates.start
    val maxDate = allowedDates.endInclusive
    val bounds = remember(minDate, maxDate) { DatePickerBounds(minDate, maxDate) }
    var year by rememberSaveable { mutableIntStateOf(initialMonth.year.coerceIn(minDate.year, maxDate.year)) }
    var month by rememberSaveable { mutableIntStateOf(initialMonth.month.number) }
    var day by rememberSaveable { mutableStateOf(initialDay) }
    val chosen = bounds.month(year, month)
    val selectedYear = chosen.year
    val months = bounds.months(selectedYear)
    val selectedMonth = chosen.month.number
    val allowedDays = bounds.days(selectedYear, selectedMonth)
    val days = remember(allowedDays) { listOf(ANY_DAY) + allowedDays.map(Int::toString) }
    val selectedDay = day?.coerceIn(allowedDays)
    val years = remember(minDate, maxDate) { (maxDate.year downTo minDate.year).map(Int::toString) }
    // Read from the state: a wheel that Go just stopped has not recomposed the sheet yet.
    val go = UiAction("Go") { bounds.month(year, month).let { onConfirm(it, bounds.date(it, day)) } }
    val wheels = remember { WheelHold() }
    SheetFrame("Choose date", onDismiss, done = go, beforeDone = wheels::settle) {
        Text(
            "Leave day as Any to choose a month.",
            Modifier.sheetInset().padding(bottom = SheetTokens.gap),
            color = OtusColors.text2,
            fontSize = SheetTokens.detailSize,
        )
        DateWheels(wheels) {
            DatePickerColumn(
                "Day",
                days,
                selectedDay?.let { it - allowedDays.first + 1 } ?: 0,
                { day = if (it == 0) null else allowedDays.first + it - 1 },
                Modifier.weight(1f),
            )
            DatePickerColumn(
                "Month",
                MONTH_NAMES.slice((months.first - 1) until months.last),
                selectedMonth - months.first,
                {
                    month = months.first + it
                    day = day?.coerceIn(bounds.days(selectedYear, month))
                },
                Modifier.weight(CalendarTokens.MONTH_COLUMN_WEIGHT),
            )
            DatePickerColumn(
                "Year",
                years,
                maxDate.year - selectedYear,
                {
                    year = maxDate.year - it
                    month = selectedMonth.coerceIn(bounds.months(year))
                    day = day?.coerceIn(bounds.days(year, month))
                },
                Modifier.weight(CalendarTokens.YEAR_COLUMN_WEIGHT),
            )
        }
    }
}

private const val ANY_DAY = "Any"
