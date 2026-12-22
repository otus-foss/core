package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

/**
 * A sheet that picks one day from a month grid, starting on the first selected day of [dates].
 * A tap only marks the day: Done gives it to [onConfirm], and closing the sheet any other way
 * gives [onDismiss].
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
    val day = LocalDate.fromEpochDays(picked)
    val month = YearMonth(months.floorDiv(MONTHS_IN_YEAR), months.mod(MONTHS_IN_YEAR) + 1)
    val show = { shown: YearMonth -> months = shown.monthNumber }
    SheetFrame(title, onDismiss, done = UiAction("Done") { onConfirm(day) }, doneIcon = null) {
        MonthHeading(month, show)
        MonthGrid(
            month,
            dates.copy(selected = day..day, dots = emptyMap(), showsSelection = true),
            onSelect = { picked = it.toEpochDays() },
            onShow = show,
            Modifier.daySides(DateRoomTokens.sideInset).padding(bottom = DateRoomTokens.sheetBottom),
        )
    }
}

/** The month's name with the arrows that turn it. */
@Composable
private fun MonthHeading(
    month: YearMonth,
    onShow: (YearMonth) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = DateRoomTokens.sideInset, end = DateRoomTokens.sheetHeadingEnd)
            .padding(bottom = DateRoomTokens.sheetHeadingGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("${month.month.fullName} ${month.year}", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
        IconButton("Previous month", { onShow(month.plus(-1, DateTimeUnit.MONTH)) }, look = IconButtonLook.Bare) {
            Symbol(Res.drawable.symbol_chevron_left, mirrorInRtl = true)
        }
        IconButton("Next month", { onShow(month.plus(1, DateTimeUnit.MONTH)) }, look = IconButtonLook.Bare) {
            Symbol(Res.drawable.symbol_chevron_right, mirrorInRtl = true)
        }
    }
}
