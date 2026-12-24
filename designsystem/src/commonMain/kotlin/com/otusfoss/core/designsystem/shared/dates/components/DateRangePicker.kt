package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.dateformat.DateFormatter
import com.otusfoss.core.dateformat.currentLocalDate
import com.otusfoss.core.dateformat.formatNamedDay
import com.otusfoss.core.dateformat.formatRelative
import com.otusfoss.core.dateformat.shortWeekday
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.animateScrollToItem
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.yearMonth

/**
 * Picks a range of the dates [days] offers: a summary of the range, shortcuts, and a calendar in the
 * rest of its room, where taps pick the start and then the end, and a hold and drag picks a range.
 * [start] and [end] are ISO dates; [onChange] gets the new pair, with a null end while only the start
 * is chosen. The dates end at [latest] when one is given, such as to search coming events. Past
 * dates have the [shortcuts] Today, Last 7 days, and Last 30 days unless others are given.
 */
@Composable
public fun DateRangePicker(
    start: String?,
    end: String?,
    dateFormatter: DateFormatter,
    days: RangeDays = RangeDays.UntilToday,
    today: LocalDate = currentLocalDate(),
    latest: LocalDate? = null,
    shortcuts: List<DateShortcut>? = null,
    onChange: (String?, String?) -> Unit,
) {
    val calendar = rememberRangeCalendar(start, today, days, latest)
    BoxWithConstraints(Modifier.fillMaxSize().sheetInset()) {
        val controlsHeight = maxHeight * CalendarTokens.CONTROLS_HEIGHT_FRACTION
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(SheetTokens.gap)) {
            Column(
                Modifier.heightIn(max = controlsHeight).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(SheetTokens.gap),
            ) {
                DateRangeSummary(start, end, dateFormatter, calendar.today, days)
                val offered = shortcuts ?: pastShortcuts(calendar.today).takeIf { days == RangeDays.UntilToday }
                if (offered != null) {
                    DateRangeShortcuts(offered, start, end) { chosen ->
                        calendar.goToMonth(chosen.last)
                        onChange(chosen.first.toString(), chosen.last.toString())
                    }
                }
            }
            RangeCalendarBody(calendar, start, end, onChange, Modifier.weight(1f))
        }
    }
}

/**
 * The weeks a range calendar shows and its scroll position, which opens on the start's month and
 * moves to another on [scroll].
 */
private class RangeCalendar(
    val weeks: CalendarWeeks,
    val listState: LazyListState,
    private val scope: CoroutineScope,
    private val scroll: AnimationSpec<Float>,
) {
    val today: LocalDate get() = weeks.today

    fun goToMonth(month: LocalDate) {
        scope.launch { listState.animateScrollToItem(weeks.indexOf(month.yearMonth.firstDay), scroll) }
    }
}

@Composable
private fun rememberRangeCalendar(
    start: String?,
    today: LocalDate,
    days: RangeDays,
    latest: LocalDate?,
): RangeCalendar {
    val weeks = remember(today, days, latest) { CalendarWeeks(today, days, latest) }
    val listState = rememberLazyListState(weeks.indexOf(opensOn(start?.let(LocalDate::parse) ?: today, days)))
    val scope = rememberCoroutineScope()
    val scroll = motionTween<Float>(MotionSpeed.Relaxed)
    return remember(weeks, listState, scope, scroll) { RangeCalendar(weeks, listState, scope, scroll) }
}

/** Past days show the month [date] is in; for later ones the days before it are of no use, so its week comes first. */
private fun opensOn(
    date: LocalDate,
    days: RangeDays,
): LocalDate =
    when (days) {
        RangeDays.UntilToday -> date.yearMonth.firstDay
        RangeDays.FromToday -> date
    }

@Composable
private fun RangeCalendarBody(
    calendar: RangeCalendar,
    start: String?,
    end: String?,
    onChange: (String?, String?) -> Unit,
    modifier: Modifier,
) {
    val today = calendar.today
    Box(modifier) {
        ContinuousCalendar(
            state = calendar.listState,
            start = start,
            end = end,
            weeks = calendar.weeks,
            onMonth = calendar::goToMonth,
            onRange = onChange,
            onDate = { chosen, throughToday ->
                val date = chosen.toString()
                when {
                    chosen !in calendar.weeks.selectable -> Unit
                    throughToday -> onChange(minOf(chosen, today).toString(), maxOf(chosen, today).toString())
                    start == null || end != null -> onChange(date, null)
                    date < start -> onChange(date, start)
                    else -> onChange(start, date)
                }
            },
        )
    }
}

private const val WEEK_LENGTH = 7
private const val THIRTY_DAYS = 30

@Composable
private fun DateRangeSummary(
    start: String?,
    end: String?,
    dateFormatter: DateFormatter,
    today: LocalDate,
    days: RangeDays,
) {
    fun named(date: String): String =
        LocalDate.parse(date).let {
            when (days) {
                RangeDays.UntilToday -> dateFormatter.formatRelative(it, today)
                RangeDays.FromToday -> "${shortWeekday(it.dayOfWeek)} ${dateFormatter.formatNamedDay(it)}"
            }
        }
    val separator = if (days == RangeDays.UntilToday) " → " else " to "
    Text(
        when {
            start == null -> "Tap dates or hold and drag to select."
            end == null -> "${named(start)} → Choose an end date"
            else -> named(start) + separator + named(end)
        },
        color = OtusColors.text2,
        maxLines = 2,
    )
}

@Composable
private fun DateRangeShortcuts(
    shortcuts: List<DateShortcut>,
    start: String?,
    end: String?,
    onChoose: (DateShortcut) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(SheetTokens.gap),
        verticalArrangement = Arrangement.spacedBy(SheetTokens.gap),
    ) {
        shortcuts.forEach { shortcut ->
            val active = start == shortcut.first.toString() && end == shortcut.last.toString()
            ActionButton(
                shortcut.label,
                { onChoose(shortcut) },
                modifier = Modifier.semantics { selected = active },
                primary = active,
            )
        }
    }
}

private fun pastShortcuts(today: LocalDate): List<DateShortcut> =
    listOf("Today" to 1, "Last 7 days" to WEEK_LENGTH, "Last 30 days" to THIRTY_DAYS).map { (label, days) ->
        DateShortcut(label, today.minus(days - 1, DateTimeUnit.DAY), today)
    }
