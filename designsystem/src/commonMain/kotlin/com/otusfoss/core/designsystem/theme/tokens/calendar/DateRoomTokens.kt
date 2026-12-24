package com.otusfoss.core.designsystem.theme.tokens.calendar

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens

/** The week strip, the month grid, the year grid, and the pill that names them. */
public object DateRoomTokens {
    /** From a screen edge to the week strip and the month grid. */
    public val sideInset: Dp = Spacing.gutter

    /** How far a day's fill stands in from its column, and its most width in a wide window. */
    public val fillInset: Dp = 4.dp
    public val fillMaxWidth: Dp = 46.dp
    public val fillRadius: Dp = CornerTokens.button

    /** A day's dots: at most [MAX_DOTS], one per calendar. */
    public val dotSize: Dp = 5.dp
    public val dotGap: Dp = 3.dp
    public const val MAX_DOTS: Int = 3

    /** The weekday letter over a day. */
    public val letterLineHeight: TextUnit = 16.sp

    /** A mini month's title line in the year. */
    public val miniTitleLineHeight: TextUnit = 20.sp

    /**
     * The week strip, from the header row down: space above its fill, then the fill around the
     * letter, the number, and the dots, then space down to the panel's grab handle.
     */
    public val stripTop: Dp = 6.dp
    public val stripFillTop: Dp = 6.dp
    public val stripLetterGap: Dp = 4.dp
    public val stripDotGap: Dp = 4.dp
    public val stripFillBottom: Dp = 7.dp
    public val stripBottom: Dp = 2.dp

    /** The month grid: the row of weekday letters, then a row a week. */
    public val monthTop: Dp = 6.dp
    public val weekdaysGap: Dp = 4.dp
    public val rowHeight: Dp = 46.dp
    public val rowGap: Dp = 4.dp
    public val rowNumberTop: Dp = 8.dp
    public val rowDotGap: Dp = 5.dp
    public val rowNumberBottom: Dp = 18.dp

    /** The year grid: three months across and four down, each a title over its days. */
    public const val YEAR_COLUMNS: Int = 3
    public const val YEAR_ROWS: Int = 4

    /** The most of a day's width a number in the year takes. */
    public const val MINI_SHARE: Float = 0.8f
    public const val MONTH_ROWS: Int = 6
    public val yearSideInset: Dp = 20.dp
    public val yearColumnGap: Dp = 18.dp
    public val yearRowGap: Dp = 8.dp
    public val yearTop: Dp = 10.dp
    public val miniTitleGap: Dp = 4.dp
    public val miniDayHeight: Dp = 17.dp

    /** The least legible day of the year. A window too short for that scrolls. */
    public val miniDayMinHeight: Dp = 12.dp

    /** How far under the year's stop a month that does not fit rests, so a drag still tells them apart. */
    public val shortStopStep: Dp = 32.dp
    public val miniBottom: Dp = 6.dp
    public val miniFillRadius: Dp = CornerTokens.tiny

    /** The card around a month on a page. */
    public val cardInset: Dp = PanelTokens.panelInset
    public val cardSide: Dp = 16.dp
    public val cardTop: Dp = 12.dp
    public val cardBottom: Dp = 8.dp
    public val cardRadius: Dp = CornerTokens.row

    /** The pill in the header that names the shown month. */
    public val pillHeight: Dp = PanelTokens.searchPillHeight
    public val pillStart: Dp = 18.dp
    public val pillEnd: Dp = 4.dp
    public val pillGap: Dp = 8.dp
    public val pillChevron: Dp = 14.dp
    public val pillArrow: Dp = 16.dp

    /** How far the touch targets in the pill reach past it, above and below. */
    public val pillOverhang: Dp = (Sizes.touchTarget - pillHeight) / 2

    /** How much of a swipe across the week or the grid turns it, and the flick that does. */
    public const val PAGE_FRACTION: Float = 0.35f
    public val pageFling: Dp = 400.dp
    public const val HALF_TURN: Float = 180f
    public val todayWidth: Dp = 72.dp

    /** The month's name and its arrows over the grid of a sheet. */
    public val sheetHeading: Dp = 56.dp
    public val sheetHeadingEnd: Dp = Spacing.l
}
