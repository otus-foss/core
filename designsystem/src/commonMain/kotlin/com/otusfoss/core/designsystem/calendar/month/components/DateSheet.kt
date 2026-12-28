package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.dateformat.fullName
import com.otusfoss.core.designsystem.calendar.month.elements.CalendarDates
import com.otusfoss.core.designsystem.calendar.month.elements.MONTHS_IN_YEAR
import com.otusfoss.core.designsystem.calendar.month.elements.allows
import com.otusfoss.core.designsystem.calendar.month.elements.daySides
import com.otusfoss.core.designsystem.calendar.month.elements.monthNumber
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_chevron_left
import com.otusfoss.core.designsystem.resources.symbol_chevron_right
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth
import org.jetbrains.compose.resources.DrawableResource

/**
 * A sheet that picks one day from a month grid, starting on the first selected day of [dates].
 * A tap only marks the day: Done gives it to [onConfirm], and closing the sheet any other way
 * gives [onDismiss]. Only the days in [CalendarDates.allowed] can be picked.
 */
@Composable
public fun DateSheet(
    dates: CalendarDates,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
    title: String = "Date",
) {
    var picked by rememberSaveable { mutableLongStateOf(dates.selected.start.toEpochDays()) }
    var months by rememberSaveable { mutableIntStateOf(dates.selected.start.yearMonth.monthNumber) }
    // The allowed days may move while the sheet is open, such as past today, and the pick moves with them.
    val day =
        LocalDate.fromEpochDays(picked).let { marked ->
            dates.allowed?.let { marked.coerceIn(it.start, it.endInclusive) } ?: marked
        }
    val turned = YearMonth(months.floorDiv(MONTHS_IN_YEAR), months.mod(MONTHS_IN_YEAR) + 1)
    val month = if (dates.allows(turned)) turned else day.yearMonth
    val show = { shown: YearMonth -> months = shown.monthNumber }
    SheetFrame(title, onDismiss, done = UiAction("Done") { onConfirm(day) }) {
        // A window too short for the month scrolls it, so Done stays in place.
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            MonthHeading(month, dates, show)
            MonthGrid(
                month,
                dates.copy(selected = day..day, events = emptyList(), showsSelection = true),
                onSelect = { picked = it.toEpochDays() },
                onShow = show,
                Modifier.daySides(DateRoomTokens.sideInset).padding(bottom = SheetTokens.inset),
                dotted = false,
            )
        }
    }
}

/** The month's name with the arrows that turn it, as far as [dates] allows. */
@Composable
private fun MonthHeading(
    month: YearMonth,
    dates: CalendarDates,
    onShow: (YearMonth) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = DateRoomTokens.sheetHeading)
            .padding(start = SheetTokens.inset, end = DateRoomTokens.sheetHeadingEnd),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("${month.month.fullName} ${month.year}", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
        MonthArrow(
            "Previous month",
            Res.drawable.symbol_chevron_left,
            month.plus(-1, DateTimeUnit.MONTH),
            dates,
            onShow,
        )
        MonthArrow("Next month", Res.drawable.symbol_chevron_right, month.plus(1, DateTimeUnit.MONTH), dates, onShow)
    }
}

@Composable
private fun MonthArrow(
    label: String,
    icon: DrawableResource,
    to: YearMonth,
    dates: CalendarDates,
    onShow: (YearMonth) -> Unit,
) {
    IconButton(label, { onShow(to) }, enabled = dates.allows(to), look = IconButtonLook.Bare) {
        Symbol(icon, mirrorInRtl = true)
    }
}
