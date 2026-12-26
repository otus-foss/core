package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.dateformat.DateFormatter
import com.otusfoss.core.dateformat.formatNamedDay
import com.otusfoss.core.dateformat.formatRelative
import com.otusfoss.core.dateformat.shortWeekday
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_chevron_right
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import kotlinx.datetime.LocalDate

/** The picked range in words above its calendar, or what to do while it lacks a day. */
@Composable
internal fun DateRangeSummary(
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
    if (start == null) {
        Text("Tap dates or hold and drag to select.", color = OtusColors.text2, style = panelTextStyle())
        return
    }
    val last = end?.let(::named) ?: "Choose an end date"
    val separator = if (end != null && days == RangeDays.FromToday) " to " else " → "
    FlowRow(
        Modifier.clearAndSetSemantics { text = AnnotatedString(named(start) + separator + last) },
        horizontalArrangement = Arrangement.spacedBy(CalendarTokens.summaryGap),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        SummaryDay(named(start))
        Symbol(Res.drawable.symbol_chevron_right, mirrorInRtl = true, size = CalendarTokens.summaryChevron)
        if (end == null) Text(last, color = OtusColors.text2, style = panelTextStyle()) else SummaryDay(last)
    }
}

@Composable
private fun SummaryDay(name: String) {
    Text(name, fontWeight = FontWeight.SemiBold, style = panelTextStyle())
}
