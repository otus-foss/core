package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.runtime.Immutable
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import kotlinx.datetime.LocalDateTime

/**
 * One event in a [TimeGrid] or an [AvailabilityGrid], from [start] until [end] in local time. A
 * [wholeDay] one runs to the midnight after its last day. [description] is all a screen reader says
 * of it, such as "Client call, 11:15 to 11:55, Work". A [proposed] one is not accepted yet, so only
 * its outline shows, and a screen reader hears "proposed" after the description. A [declined] one is
 * dim, on slanted lines, and a screen reader hears "declined". The time of one that is not [busy], such
 * as an unanswered invitation, still counts as free for a screen reader.
 */
@Immutable
public data class GridBlock(
    public val id: String,
    public val title: String,
    public val place: String?,
    public val color: FolderColor,
    public val start: LocalDateTime,
    public val end: LocalDateTime,
    public val description: String,
    public val wholeDay: Boolean = false,
    public val proposed: Boolean = false,
    public val declined: Boolean = false,
    public val busy: Boolean = true,
)

/** How events that overlap share a day's column. */
internal enum class Overlap {
    /** Side by side, each as wide as the others. */
    Beside,

    /**
     * Each on top of the earlier one, moved in from it. Those that start together, or so close that
     * one would cut through the other's title, stand side by side.
     */
    Inset,
}

/** One person's day in an [AvailabilityGrid]: [name] above their column, and their [blocks]. */
@Immutable
public data class AvailabilityColumn(
    public val name: String,
    public val blocks: List<GridBlock>,
)
