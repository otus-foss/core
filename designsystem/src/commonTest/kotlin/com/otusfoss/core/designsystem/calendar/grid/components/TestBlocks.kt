package com.otusfoss.core.designsystem.calendar.grid.components

import com.otusfoss.core.designsystem.theme.colors.FolderColor
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime

/** Wednesday, 14 October 2026. */
internal val WEDNESDAY = LocalDate(2026, 10, 14)

internal val THREE_DAYS = listOf(WEDNESDAY, LocalDate(2026, 10, 15), LocalDate(2026, 10, 16))

/** A block from [start] to [end] on [day], given as minutes after midnight, up to 24 * 60. */
internal fun timed(
    start: Int,
    end: Int,
    day: LocalDate = WEDNESDAY,
    title: String = "$start to $end",
) = block(at(day, start), at(day, end), title)

internal fun block(
    start: LocalDateTime,
    end: LocalDateTime,
    title: String = "Event",
    wholeDay: Boolean = false,
) = GridBlock(title, title, null, FolderColor.Blue, start, end, title, wholeDay)

private fun at(
    day: LocalDate,
    minute: Int,
): LocalDateTime =
    if (minute == DAY_MINUTES) {
        LocalDate.fromEpochDays(day.toEpochDays() + 1).atTime(LocalTime(0, 0))
    } else {
        day.atTime(LocalTime(minute / 60, minute % 60))
    }
