package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.dates.elements.CalendarDay
import com.otusfoss.core.designsystem.shared.dates.elements.CalendarDaySelection
import com.otusfoss.core.designsystem.shared.dates.elements.calendarMonthBackground
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

@Composable
internal fun CalendarWeek(
    firstDay: LocalDate,
    start: String?,
    end: String?,
    onDate: (LocalDate, Boolean) -> Unit,
    targets: CalendarDragTargets,
) {
    val dates = remember(firstDay) { List(CalendarTokens.DAYS_PER_WEEK) { firstDay.plus(it, DateTimeUnit.DAY) } }
    val shown = targets.weeks.first..targets.weeks.last
    DisposableEffect(firstDay, targets) {
        onDispose { targets.rows.remove(firstDay) }
    }
    val background =
        remember(firstDay, targets) { Modifier.monthBackgrounds(firstDay, dates.filter { it in shown }) }
    Row(background.fillMaxWidth().onGloballyPositioned { targets.rows[firstDay] = it }) {
        dates.forEach { date ->
            if (date in shown) {
                CalendarDateCell(date, start, end, targets.weeks, onDate, Modifier.weight(1f))
            } else {
                Box(Modifier.weight(1f).heightIn(min = Sizes.touchTarget))
            }
        }
    }
}

private fun Modifier.monthBackgrounds(
    monday: LocalDate,
    dates: List<LocalDate>,
): Modifier =
    dates.distinctBy { it.month }.fold(this) { modifier, date ->
        val month = date.yearMonth
        val first = month.firstDay
        val week = (first.daysUntil(monday) + first.dayOfWeek.ordinal) / CalendarTokens.DAYS_PER_WEEK
        val color =
            if (date.month.ordinal % 2 == 0) CalendarTokens.monthBackground else CalendarTokens.alternateMonthBackground
        modifier.calendarMonthBackground(first.dayOfWeek.ordinal, month.numberOfDays, week, color)
    }

@Composable
private fun CalendarDateCell(
    date: LocalDate,
    start: String?,
    end: String?,
    weeks: CalendarWeeks,
    onDate: (LocalDate, Boolean) -> Unit,
    modifier: Modifier,
) {
    val value = remember(date) { date.toString() }
    val label = remember(date) { date.day.toString() }
    val monthLabel = remember(date) { monthLabel(date) }
    val last = end ?: start
    val weekday = date.dayOfWeek.ordinal
    val enabled = date in weeks.selectable
    val active = start != null && value >= start && value <= last.orEmpty()
    CalendarDay(
        label,
        value,
        selection =
            CalendarDaySelection(
                inRange = active,
                endpoint = value == start || value == end,
                connectsPrevious = active && value != start && weekday > 0,
                connectsNext = active && value != last && weekday < CalendarTokens.DAYS_PER_WEEK - 1,
            ),
        enabled = enabled,
        monthLabel = monthLabel,
        onClick = { onDate(date, false) },
        onDoubleClick = { onDate(date, true) },
        modifier =
            modifier.semantics {
                if (!enabled) return@semantics
                val label = if (date > weeks.today) "Select from today" else "Select through today"
                customActions =
                    listOf(
                        CustomAccessibilityAction(label) {
                            onDate(date, true)
                            true
                        },
                    )
            },
    )
}

private fun monthLabel(date: LocalDate): String? =
    if (date.day == 1) MONTH_NAMES[date.month.ordinal].take(CalendarTokens.MONTH_LABEL_LENGTH) else null
