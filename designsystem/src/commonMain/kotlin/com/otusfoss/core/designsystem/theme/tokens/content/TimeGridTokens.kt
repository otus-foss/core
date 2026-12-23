package com.otusfoss.core.designsystem.theme.tokens.content

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/** The hours of one or a few days side by side, and the events on them. */
internal object TimeGridTokens {
    val hourHeight: Dp = 96.dp

    /** Room above midnight's line and below the last one, where the first hour's label stands. */
    val edge: Dp = 8.dp

    /** Where an hour's label starts, how many of its text sizes it is wide, and the gap after it. */
    val labelStart: Dp = PageTokens.pageInset + PageTokens.textInset
    const val LABEL_EMS: Float = 2.5f

    /** Half of a label's line, in its text sizes. */
    const val LABEL_HALF_EMS: Float = 0.65f
    val labelGap: Dp = 14.dp

    /** How far the hours fade where they scroll under what is above them. */
    val fade: Dp = Spacing.s

    /** The room between the last column and the screen's edge. */
    val end: Dp = 12.dp

    /** A block's inset from its column's sides, twice that on a day alone, and from the lines above and below it. */
    val blockSide: Dp = 2.dp
    val blockSeam: Dp = 1.dp

    /** The least time a block takes, which keeps it readable and 48 dp to touch. */
    const val LEAST_MINUTES: Int = 30

    /** How far each overlap in several days moves in, as a share of its column, and how often at most. */
    const val INSET: Float = 0.12f
    const val MOST_INSETS: Int = 4

    /**
     * Blocks that start closer than this stand side by side, since one on the other would hide a
     * title. Larger text takes more.
     */
    const val SHARED_START_MINUTES: Int = 15

    /** A column's name above the grid, the room around a day's name, and the room below a person's. */
    val columnLabelStart: Dp = 6.dp
    val columnLabelLine: TextUnit = 20.sp
    val dayLabelTop: Dp = 20.dp
    val dayLabelBottom: Dp = Spacing.xs
    val personLabelGap: Dp = Spacing.l

    /**
     * The row of whole-day blocks: one block, the gap between rows, the room around them, and how many
     * rows show at once.
     */
    val wholeDayHeight: Dp = 30.dp
    val wholeDayGap: Dp = Spacing.xs
    val wholeDayTop: Dp = 4.dp
    val wholeDayBottom: Dp = 10.dp
    const val WHOLE_DAY_ROWS: Float = 3.5f

    /** The steps a held time rounds down to, and the hour an event in free time starts at. */
    const val HOLD_MINUTES: Int = 15
    const val MORNING_MINUTES: Int = 9 * 60

    /** The line around a proposed time. */
    val outline: Dp = 2.dp

    /** The narrowest a person's column gets at normal text size, and how many show at once at most. */
    val personMinWidth: Dp = 72.dp
    const val PEOPLE_SHOWN: Int = 3

    /** How much of the next person's column shows, and fades, while there are more to scroll to. */
    const val NEXT_PERSON_PEEK: Float = 0.3f
    val sideFade: Dp = Spacing.l

    /** How far two fingers move apart or together before it counts as a step. */
    val pinchStep: Dp = 48.dp
}
