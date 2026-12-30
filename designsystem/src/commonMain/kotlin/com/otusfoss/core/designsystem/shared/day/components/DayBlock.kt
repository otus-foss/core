package com.otusfoss.core.designsystem.shared.day.components

import androidx.compose.runtime.Immutable
import com.otusfoss.core.designsystem.theme.colors.FolderColor

/**
 * An event in a day, from [start] to [end] in minutes after midnight. [time] says the same in
 * words, for screen readers. A [proposed] one is not in the calendar yet, so only its outline shows.
 */
@Immutable
public class DayBlock(
    public val title: String,
    public val detail: String?,
    public val time: String,
    public val start: Int,
    public val end: Int,
    public val color: FolderColor,
    public val proposed: Boolean = false,
)

/**
 * The day around an [invite], which the view centers on, with the [others] in it, and
 * how an hour from 0 to 23 is written, as [hourLabel].
 */
@Immutable
public class InviteDay(
    public val invite: DayBlock,
    public val others: List<DayBlock>,
    public val hourLabel: (Int) -> String,
)
