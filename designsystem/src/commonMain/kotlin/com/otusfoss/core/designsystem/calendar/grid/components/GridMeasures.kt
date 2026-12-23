package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import kotlinx.datetime.LocalTime
import kotlin.math.ceil

/**
 * A scroll state for a [TimeGrid] or an [AvailabilityGrid] that opens with [opensAt]'s line at the
 * top. Grids in a pager share it, so paging keeps the position.
 */
@Composable
public fun rememberTimeGridScroll(opensAt: LocalTime): ScrollState {
    val line = minutesHigh(opensAt.hour * MINUTES_PER_HOUR + opensAt.minute)
    val offset =
        with(LocalDensity.current) {
            // Large text makes the label taller than the room above its line.
            val cut = TypeScale.detail.toDp() * TimeGridTokens.LABEL_HALF_EMS - TimeGridTokens.edge
            (line - cut.coerceAtLeast(0.dp)).roundToPx().coerceAtLeast(0)
        }
    return rememberScrollState(offset)
}

/** How tall [minutes] are on the grid. */
internal fun minutesHigh(minutes: Int): Dp = TimeGridTokens.hourHeight * minutes / MINUTES_PER_HOUR

/**
 * How close two blocks may start, in minutes, before the later one would cut through the earlier
 * title at the user's text size.
 */
@Composable
internal fun sharedStartMinutes(): Int {
    val title = with(LocalDensity.current) { DayTokens.blockTitleLine.toDp() }
    return ceil((DayTokens.blockTextTop + title) / minutesHigh(1))
        .toInt()
        .coerceAtLeast(TimeGridTokens.SHARED_START_MINUTES)
}

/** The whole day with the room above and below it. */
internal val dayHeight: Dp
    get() = minutesHigh(DAY_MINUTES) + TimeGridTokens.edge * 2

/** The room the hour labels take, which grows with the user's text size. */
@Composable
internal fun gutterWidth(): Dp {
    // From the label's own size, since large text grows small sizes more than big ones.
    val label = with(LocalDensity.current) { TypeScale.detail.toDp() } * TimeGridTokens.LABEL_EMS
    return TimeGridTokens.labelStart + label + TimeGridTokens.labelGap
}

/** The room beside the blocks of a day alone, which has no neighbor to share it with. */
internal fun Modifier.loneDayInset(columns: Int): Modifier =
    if (columns == 1) padding(horizontal = TimeGridTokens.blockSide) else this

internal const val MINUTES_PER_HOUR = 60
