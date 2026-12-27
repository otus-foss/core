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
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

/** One row of days. The ones outside the shown [month] are quieter. */
@Composable
internal fun CalendarWeek(
    firstDay: LocalDate,
    month: YearMonth,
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
    Row(Modifier.fillMaxWidth().onGloballyPositioned { targets.rows[firstDay] = it }) {
        dates.forEach { date ->
            if (date in shown) {
                CalendarDateCell(date, month, start, end, targets.weeks, onDate, Modifier.weight(1f))
            } else {
                Box(Modifier.weight(1f).heightIn(min = Sizes.touchTarget))
            }
        }
    }
}

@Composable
private fun CalendarDateCell(
    date: LocalDate,
    month: YearMonth,
    start: String?,
    end: String?,
    weeks: CalendarWeeks,
    onDate: (LocalDate, Boolean) -> Unit,
    modifier: Modifier,
) {
    val value = remember(date) { date.toString() }
    val label = remember(date) { date.day.toString() }
    val name = remember(date, weeks) { weeks.dayName(date) }
    val monthLabel = remember(date) { monthLabel(date) }
    val last = end ?: start
    val column = (date.dayOfWeek.ordinal - weeks.weekStart.ordinal).mod(CalendarTokens.DAYS_PER_WEEK)
    val enabled = date in weeks.selectable
    // Picking up to today needs today itself, which a past cutoff leaves out.
    val reachesToday = enabled && weeks.today in weeks.selectable
    val active = start != null && value >= start && value <= last.orEmpty()
    CalendarDay(
        label,
        name,
        selection =
            CalendarDaySelection(
                inRange = active,
                endpoint = value == start || value == end,
                connectsPrevious = active && value != start && column > 0,
                connectsNext = active && value != last && column < CalendarTokens.DAYS_PER_WEEK - 1,
            ),
        enabled = enabled,
        quiet = date.yearMonth != month,
        monthLabel = monthLabel,
        onClick = { onDate(date, false) },
        onDoubleClick = if (reachesToday) ({ onDate(date, true) }) else null,
        modifier =
            modifier.semantics {
                if (!reachesToday) return@semantics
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
