package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

/** Fixed navigation and weekdays above continuous, Monday-based week rows. */
@Composable
internal fun ContinuousCalendar(
    state: LazyListState,
    weeks: CalendarWeeks,
    start: String?,
    end: String?,
    onMonth: (LocalDate) -> Unit,
    onDate: (LocalDate, Boolean) -> Unit,
    onRange: (String?, String?) -> Unit,
) {
    val targets = remember(weeks) { CalendarDragTargets(weeks.first..weeks.last) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(SheetTokens.gap)) {
        VisibleMonthHeading(state, weeks, onMonth, onDate)
        CalendarWeekdays()
        LazyColumn(
            Modifier
                .weight(1f)
                .onGloballyPositioned { targets.viewport = it }
                .calendarRangeGesture(state, targets, start, end, onRange)
                .semantics { contentDescription = "Calendar months" },
            state = state,
        ) {
            // Indices identify fixed weeks from January 1970, without formatting dates during key lookup.
            items(count = weeks.count, key = { it }) { index ->
                val firstDay = remember(weeks, index) { weeks.startOfWeek(index) }
                // Allow navigation to the final weeks without adding dates beyond the current year.
                val space = if (index == weeks.count - 1) Modifier.fillParentMaxHeight() else Modifier
                Box(space) {
                    CalendarWeek(firstDay, start, end, onDate, targets)
                }
            }
        }
    }
}

@Composable
private fun VisibleMonthHeading(
    state: LazyListState,
    weeks: CalendarWeeks,
    onMonth: (LocalDate) -> Unit,
    onDate: (LocalDate, Boolean) -> Unit,
) {
    val visibleMonth by remember(state, weeks) { derivedStateOf { weeks.visibleMonth(state.firstVisibleItemIndex) } }
    CalendarHeading(visibleMonth, weeks.last, onMonth, onDate = onDate)
}

@Composable
private fun CalendarWeekdays() {
    Row(Modifier.fillMaxWidth().semantics { contentDescription = "Calendar weekdays" }) {
        listOf("M", "T", "W", "T", "F", "S", "S").forEach { day ->
            Box(Modifier.weight(1f).heightIn(min = Sizes.touchTarget), contentAlignment = Alignment.Center) {
                Text(day, color = OtusColors.text2)
            }
        }
    }
}

@Composable
internal fun CalendarHeading(
    month: LocalDate,
    maxDate: LocalDate,
    onMonth: (LocalDate) -> Unit,
    onDate: (LocalDate, Boolean) -> Unit,
) {
    var choosingMonth by rememberSaveable { mutableStateOf(false) }
    if (choosingMonth) {
        MonthYearPicker(
            month.yearMonth,
            LocalDate(CalendarTokens.MIN_YEAR, 1, 1)..maxDate,
            onDismiss = { choosingMonth = false },
            onConfirm = { chosen, date ->
                onMonth(date ?: chosen.firstDay)
                if (date != null) onDate(date, false)
                choosingMonth = false
            },
        )
    }
    MonthNavigation(
        label =
            MonthNavigationLabel(
                MONTH_NAMES[month.month.ordinal],
                month.year.toString(),
                month.year * Month.entries.size + month.month.ordinal,
            ),
        onPrevious = { onMonth(month.minus(1, DateTimeUnit.MONTH)) },
        onChooseMonth = { choosingMonth = true },
        onNext = { onMonth(month.plus(1, DateTimeUnit.MONTH)) },
        previousEnabled = month.year > CalendarTokens.MIN_YEAR || month.month != Month.JANUARY,
        nextEnabled = month < maxDate.yearMonth.firstDay,
    )
}
