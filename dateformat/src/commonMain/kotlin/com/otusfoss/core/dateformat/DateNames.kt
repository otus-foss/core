package com.otusfoss.core.dateformat

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month
import kotlinx.datetime.minus

/**
 * Dates with English day and month names, for labels that read better than numbers. The order of
 * day and month follows [DateFormatter.preference]: a day-first format, or a device locale that
 * writes the day first, gives "8 Oct"; the others give "Oct 8".
 */
public fun DateFormatter.formatNamedDay(
    date: LocalDate,
    withYear: Boolean = false,
): String {
    val month = date.month.shortName
    return when {
        dayFirst && withYear -> "${date.day} $month ${date.year}"
        dayFirst -> "${date.day} $month"
        withYear -> "$month ${date.day}, ${date.year}"
        else -> "$month ${date.day}"
    }
}

/**
 * A day with its weekday and month written out, for headings, such as "Wednesday, 14 October" or
 * "Wednesday, October 14, 2026", or "14 October 2026" without the weekday. The order follows
 * [DateFormatter.preference] as in [formatNamedDay].
 */
public fun DateFormatter.formatLongDay(
    date: LocalDate,
    withYear: Boolean = false,
    withWeekday: Boolean = true,
): String {
    val month = date.month.fullName
    val day = if (dayFirst) "${date.day} $month" else "$month ${date.day}"
    val year = if (dayFirst) " ${date.year}" else ", ${date.year}"
    val weekday = if (withWeekday) "${date.dayOfWeek.fullName}, " else ""
    return "$weekday$day${if (withYear) year else ""}"
}

/**
 * The days from [first] to [last], naming their month once when they share it, such as
 * "14 to 16 October", "October 14 to 16", or "30 October to 1 November".
 */
public fun DateFormatter.formatDays(
    first: LocalDate,
    last: LocalDate,
): String {
    val from = first.month.fullName
    val to = last.month.fullName
    return when {
        first == last && dayFirst -> "${first.day} $from"
        first == last -> "$from ${first.day}"
        from != to && dayFirst -> "${first.day} $from to ${last.day} $to"
        from != to -> "$from ${first.day} to $to ${last.day}"
        dayFirst -> "${first.day} to ${last.day} $to"
        else -> "$from ${first.day} to ${last.day}"
    }
}

/** The weekday's short English name, such as "Mon". */
public fun shortWeekday(day: DayOfWeek): String = day.fullName.take(SHORT_NAME)

/** A time of day on the 24-hour clock, with the hour unpadded, such as "8:05" or "17:50". */
public fun clockTime(time: LocalTime): String = "${time.hour}:${time.paddedMinute}"

/** [clockTime] with the hour padded, such as "08:05", for times that stand in a column or a range. */
public fun paddedClockTime(time: LocalTime): String = "${time.hour.toString().padStart(2, '0')}:${time.paddedMinute}"

/**
 * A recent day as mail lists name it: "Yesterday", the weekday for the five days before it, or null
 * for [today] and every other date.
 */
public fun DateFormatter.formatRecentDay(
    date: LocalDate,
    today: LocalDate,
): String? =
    when {
        date == today.minus(1, DateTimeUnit.DAY) -> YESTERDAY
        date > today.minus(DAYS_IN_WEEK, DateTimeUnit.DAY) && date < today -> shortWeekday(date.dayOfWeek)
        else -> null
    }

/** Whether [DateFormatter.formatNamedDay] puts the day before the month. */
private val DateFormatter.dayFirst: Boolean
    get() =
        when (preference) {
            DateFormatPreference.DayMonthYearDots, DateFormatPreference.DayMonthYearSlashes -> {
                true
            }

            // Reads the first digit's value, so locales that write native digits, such as ar-EG, count too.
            DateFormatPreference.DeviceLocale -> {
                formatDayMonth(DAY_FIRST_PROBE).firstOrNull(Char::isDigit)?.digitToIntOrNull() == PROBE_DAY_TENS
            }

            else -> {
                false
            }
        }

/** This month's English name, such as "January". */
public val Month.fullName: String
    get() = name.lowercase().replaceFirstChar(Char::uppercase)

/** This month's short English name, such as "Jan". */
public val Month.shortName: String
    get() = fullName.take(SHORT_NAME)

/** This weekday's English name, such as "Monday". */
public val DayOfWeek.fullName: String
    get() = name.lowercase().replaceFirstChar(Char::uppercase)

private val LocalTime.paddedMinute: String
    get() = minute.toString().padStart(2, '0')

internal const val TODAY = "Today"
internal const val YESTERDAY = "Yesterday"
private const val SHORT_NAME = 3
private const val DAYS_IN_WEEK = 7

/** A day whose number no month has, so a day-month text shows which comes first. */
private const val PROBE_DAY = 31

/** The first digit of [PROBE_DAY], which a day-first date starts with. */
private const val PROBE_DAY_TENS = 3
private const val PROBE_YEAR = 2000
private val DAY_FIRST_PROBE = LocalDate(PROBE_YEAR, Month.DECEMBER, PROBE_DAY)
