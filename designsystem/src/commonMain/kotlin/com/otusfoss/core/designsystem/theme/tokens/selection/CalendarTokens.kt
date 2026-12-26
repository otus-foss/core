package com.otusfoss.core.designsystem.theme.tokens.selection

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens

internal object CalendarTokens {
    public const val MONTH_COLUMN_WEIGHT: Float = 2f
    public const val YEAR_COLUMN_WEIGHT: Float = 1.25f
    public const val CONTROLS_HEIGHT_FRACTION: Float = 0.35f
    public const val MIN_YEAR: Int = 1970

    /** The chevron between the two days of a picked range, and the room on each side of it. */
    public val summaryChevron: Dp = 12.dp
    public val summaryGap: Dp = 8.dp

    /** Pills lower than the 48 dp they take touches in: a shortcut, and the month and year. */
    public val shortcutHeight: Dp = 40.dp
    public val shortcutGap: Dp = 8.dp
    public val monthHeight: Dp = 44.dp
    public val pillInset: Dp = Spacing.xl

    public val weekdayLine: TextUnit = 16.sp

    public val dragScrollEdge: Dp = 40.dp
    public val dragScrollSpeed: Dp = 360.dp
    public const val NANOS_PER_SECOND: Float = 1_000_000_000f
    public const val MONTH_LABEL_LENGTH: Int = 3
    public val monthLabelSize: TextUnit = 12.sp
    public val monthLabelLineHeight: TextUnit = 12.sp
    public val markerEdgeInset: Dp = 2.dp
    public val endpointRadius: Dp = CornerTokens.chip
    public val rangeInset: Dp = 4.dp
    public const val DAYS_PER_WEEK: Int = 7
    public const val HALF_TURN: Float = 180f
}
