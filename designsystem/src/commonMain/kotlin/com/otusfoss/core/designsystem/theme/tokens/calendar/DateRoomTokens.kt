package com.otusfoss.core.designsystem.theme.tokens.calendar

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens

/** The week strip, the month grid, the year grid, and the pill that names them. */
public object DateRoomTokens {
    /** From a screen edge to the week strip and the month grid. */
    public val sideInset: Dp = 24.dp

    /** How far a day's fill stands in from its column, and its most width in a wide window. */
    public val fillInset: Dp = 4.dp
    public val fillMaxWidth: Dp = 44.dp
    public val fillRadius: Dp = CornerTokens.chip

    /** A day's dots: at most [MAX_DOTS], one per calendar. */
    public val dotSize: Dp = 5.dp
    public val dotGap: Dp = 3.dp
    public const val MAX_DOTS: Int = 3

    /** The weekday letter over a day. */
    public val letterLineHeight: TextUnit = 14.sp

    /** A mini month's title line in the year. */
    public val miniTitleLineHeight: TextUnit = 16.sp

    /**
     * The week strip, from the header row down: space above its fill, then the fill around the
     * letter, the number, and the dots, then space down to the panel's edge.
     */
    public val stripTop: Dp = 10.dp
    public val stripFillTop: Dp = 6.dp
    public val stripLetterGap: Dp = 2.dp
    public val stripDotGap: Dp = 4.dp
    public val stripFillBottom: Dp = 7.dp
    public val stripBottom: Dp = 12.dp

    /** The month grid: the row of weekday letters, then a row a week. */
    public val monthTop: Dp = 8.dp
    public val weekdaysHeight: Dp = 20.dp
    public val weekdaysGap: Dp = 2.dp
    public val rowHeight: Dp = 50.dp
    public val rowGap: Dp = 2.dp
    public val rowNumberTop: Dp = 11.dp
    public val rowDotGap: Dp = 3.dp
    public val rowNumberBottom: Dp = 19.dp

    /** The year grid: three months across and four down, each a title over its days. */
    public const val YEAR_COLUMNS: Int = 3
    public const val YEAR_ROWS: Int = 4

    /** The most of a day's width a number in the year takes. */
    public const val MINI_SHARE: Float = 0.8f
    public const val MONTH_ROWS: Int = 6
    public val yearSideInset: Dp = 8.dp
    public val yearColumnGap: Dp = 6.dp
    public val yearTop: Dp = 12.dp
    public val miniInset: Dp = 8.dp
    public val miniTitleInset: Dp = 10.dp
    public val miniTitleTop: Dp = 9.dp
    public val miniTitleGap: Dp = 9.dp
    public val miniDayHeight: Dp = 18.dp

    /** The least legible day of the year. A window too short for that scrolls. */
    public val miniDayMinHeight: Dp = 12.dp

    /** How far under the year's stop a month that does not fit rests, so a drag still tells them apart. */
    public val shortStopStep: Dp = 32.dp
    public val miniBottom: Dp = 9.dp
    public val miniFillRadius: Dp = CornerTokens.tiny

    /** The card around a month on a page. */
    public val cardInset: Dp = PanelTokens.panelInset
    public val cardSide: Dp = 16.dp
    public val cardTop: Dp = 12.dp
    public val cardBottom: Dp = 8.dp
    public val cardRadius: Dp = CornerTokens.row

    /** The pill in the header that names the shown month. */
    public val pillHeight: Dp = PanelTokens.searchPillHeight
    public val pillStart: Dp = 16.dp
    public val pillEnd: Dp = 4.dp
    public val pillGap: Dp = 6.dp

    /** How much of a swipe across the week or the grid turns it, and the flick that does. */
    public const val PAGE_FRACTION: Float = 0.35f
    public val pageFling: Dp = 400.dp
    public const val HALF_TURN: Float = 180f
    public val todayWidth: Dp = 72.dp
    public val sheetHeadingEnd: Dp = Spacing.xl
    public val sheetHeadingGap: Dp = Spacing.l
    public val sheetBottom: Dp = 24.dp
}
