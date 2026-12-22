package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.max
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/**
 * The heights the week and the month come to at the user's text size, from the [letter] and the
 * [number] lines' heights.
 */
@Immutable
internal data class DateSizes(
    val letter: Dp,
    val number: Dp,
) {
    /** A week strip day's fill, around its letter, number, and dots. */
    val stripFill: Dp =
        DateRoomTokens.stripFillTop + letter + DateRoomTokens.stripLetterGap + number +
            DateRoomTokens.stripDotGap + DateRoomTokens.dotSize + DateRoomTokens.stripFillBottom

    /** The room a week strip takes below the header row. */
    val strip: Dp = DateRoomTokens.stripTop + stripFill + DateRoomTokens.stripBottom

    val weekdays: Dp = max(DateRoomTokens.weekdaysHeight, letter + DateRoomTokens.stripDotGap)
    val row: Dp = max(DateRoomTokens.rowHeight, DateRoomTokens.rowNumberTop + number + DateRoomTokens.rowNumberBottom)
    val pitch: Dp = row + DateRoomTokens.rowGap

    /** The weekday letters and [rows] weeks. */
    fun grid(rows: Int): Dp = weekdays + DateRoomTokens.weekdaysGap + pitch * rows - DateRoomTokens.rowGap
}

@Composable
internal fun rememberDateSizes(): DateSizes {
    val density = LocalDensity.current
    return remember(density) {
        with(density) { DateSizes(DateRoomTokens.letterLineHeight.toDp(), TypeScale.bodyLineHeight.toDp()) }
    }
}
