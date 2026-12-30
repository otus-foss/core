package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.calendar.month.elements.CalendarDates
import com.otusfoss.core.designsystem.calendar.month.elements.daySides
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth

/** A [MonthGrid] in a card on a page, inset from the screen's sides. */
@Composable
public fun MonthCard(
    month: YearMonth,
    dates: CalendarDates,
    onSelect: (LocalDate) -> Unit,
    onShow: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = DateRoomTokens.cardInset)
            .background(OtusColors.bgDark, SmoothCornerShape(DateRoomTokens.cardRadius))
            .daySides(DateRoomTokens.cardSide)
            .padding(top = DateRoomTokens.cardTop, bottom = DateRoomTokens.cardBottom),
    ) { MonthGrid(month, dates, onSelect, onShow) }
}
