package com.otusfoss.core.designsystem.theme.tokens.calendar

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A calendar's dot in a chip or a row, and the weekday circles of a weekly repeat. */
internal object CalendarControlTokens {
    public val dotSize: Dp = 12.dp

    /** Added to a chip's own item gap, so the dot stands as far from the name as in a list. */
    public val dotGap: Dp = 4.dp

    /** The least space between two weekday circles. */
    public val weekdayGap: Dp = 4.dp

    /** The widest a weekday circle gets; on a narrow screen the seven share the width. */
    public val weekdaySize: Dp = 48.dp
}
