package com.otusfoss.core.dateformat

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSTimeZone
import platform.Foundation.currentLocale
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.localeIdentifier
import platform.Foundation.timeZoneForSecondsFromGMT

public actual fun currentDateLocaleIdentifier(): String = NSLocale.currentLocale.localeIdentifier

// Foundation counts weekdays from 1 for Sunday, and ISO from 1 for Monday.
public actual fun firstDayOfWeek(localeIdentifier: String): DayOfWeek {
    val calendar =
        NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian).apply {
            locale = NSLocale(localeIdentifier = localeIdentifier)
        }
    return DayOfWeek.entries[(calendar.firstWeekday.toInt() + SUNDAY_TO_ISO) % DayOfWeek.entries.size]
}

internal actual fun createLocalizedDateFormatter(
    localeIdentifier: String,
    template: String,
): LocalizedDateFormatter {
    val formatter =
        NSDateFormatter().apply {
            locale = NSLocale(localeIdentifier = localeIdentifier)
            calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
            timeZone = NSTimeZone.timeZoneForSecondsFromGMT(0)
            setLocalizedDateFormatFromTemplate(template)
        }
    return LocalizedDateFormatter { date: LocalDate ->
        formatter.stringFromDate(NSDate.dateWithTimeIntervalSince1970(date.toEpochDays() * SECONDS_PER_DAY))
    }
}

private const val SUNDAY_TO_ISO = 5
private const val SECONDS_PER_DAY = 86_400.0
