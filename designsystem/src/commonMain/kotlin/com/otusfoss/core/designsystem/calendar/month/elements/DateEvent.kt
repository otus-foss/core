package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.runtime.Immutable
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import kotlinx.datetime.LocalDate

/**
 * One event as the week and the month draw it, on each of its [days]. A [joined] one is a single line
 * under all of them. Any other is a dot on each, which it shares with the other events of its
 * [calendar]. In the open month both grow into a bar with the [title], which looks [proposed] or
 * [declined] as a block in the hours does. A declined one shows only there.
 */
@Immutable
public data class DateEvent(
    public val id: String,
    public val title: String,
    public val calendar: String,
    public val color: FolderColor,
    public val days: ClosedRange<LocalDate>,
    public val joined: Boolean = false,
    public val proposed: Boolean = false,
    public val declined: Boolean = false,
)
