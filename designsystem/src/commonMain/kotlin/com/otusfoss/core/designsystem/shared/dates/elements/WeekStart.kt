package com.otusfoss.core.designsystem.shared.dates.elements

import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

/** The first day of this date's week, for weeks that start on [first]. */
internal fun LocalDate.startOfWeek(first: DayOfWeek = DayOfWeek.MONDAY): LocalDate =
    minus((dayOfWeek.ordinal - first.ordinal).mod(CalendarTokens.DAYS_PER_WEEK), DateTimeUnit.DAY)
