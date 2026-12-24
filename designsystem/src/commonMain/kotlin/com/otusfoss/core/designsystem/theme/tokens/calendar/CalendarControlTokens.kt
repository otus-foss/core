package com.otusfoss.core.designsystem.theme.tokens.calendar

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The calendar chip, and the weekday circles of a weekly repeat. */
internal object CalendarControlTokens {
    /** Added to a chip's own item gap, so the calendar's dot stands as far from the name as in a list. */
    public val dotGap: Dp = 4.dp

    /** The least space between two weekday circles. */
    public val weekdayGap: Dp = 6.dp

    /** The widest a weekday circle gets; on a narrow screen the seven share the width. */
    public val weekdaySize: Dp = 48.dp
}
