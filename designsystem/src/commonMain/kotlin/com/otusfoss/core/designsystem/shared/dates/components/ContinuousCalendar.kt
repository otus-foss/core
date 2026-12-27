package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.wholeLineStyle
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

/** Fixed navigation and weekdays above continuous week rows. */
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
    val targets = remember(weeks) { CalendarDragTargets(weeks) }
    val month by remember(state, weeks) { derivedStateOf { weeks.visibleMonth(state.firstVisibleItemIndex) } }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(SheetTokens.gap)) {
        CalendarHeading(month, weeks.selectable, onMonth, onDate)
        CalendarWeekdays(weeks.weekStart)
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
                // Allow navigation to the final weeks without adding dates beyond the last one.
                val space = if (index == weeks.count - 1) Modifier.fillParentMaxHeight() else Modifier
                Box(space) {
                    CalendarWeek(firstDay, month.yearMonth, start, end, onDate, targets)
                }
            }
        }
    }
}

/** From Monday on. */
private val WEEKDAY_LETTERS = listOf("M", "T", "W", "T", "F", "S", "S")

@Composable
private fun CalendarWeekdays(weekStart: DayOfWeek) {
    Row(Modifier.fillMaxWidth().semantics { contentDescription = "Calendar weekdays" }) {
        val days = WEEKDAY_LETTERS.drop(weekStart.ordinal) + WEEKDAY_LETTERS.take(weekStart.ordinal)
        days.forEach { day ->
            Box(Modifier.weight(1f).padding(vertical = Spacing.xs), contentAlignment = Alignment.Center) {
                Text(
                    day,
                    color = OtusColors.text2,
                    style = wholeLineStyle(TypeScale.detail, CalendarTokens.weekdayLine),
                )
            }
        }
    }
}

@Composable
internal fun CalendarHeading(
    month: LocalDate,
    dates: ClosedRange<LocalDate>,
    onMonth: (LocalDate) -> Unit,
    onDate: (LocalDate, Boolean) -> Unit,
) {
    var choosingMonth by rememberSaveable { mutableStateOf(false) }
    if (choosingMonth) {
        MonthYearPicker(
            month.yearMonth,
            dates,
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
        previousEnabled = month > dates.start.yearMonth.firstDay,
        nextEnabled = month < dates.endInclusive.yearMonth.firstDay,
    )
}
