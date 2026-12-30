package com.otusfoss.core.dateformat

import android.text.format.DateFormat
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toKotlinDayOfWeek
import java.text.SimpleDateFormat
import java.time.temporal.WeekFields
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

public actual fun currentDateLocaleIdentifier(): String = Locale.getDefault().toLanguageTag()

public actual fun firstDayOfWeek(localeIdentifier: String): DayOfWeek =
    WeekFields.of(locale(localeIdentifier)).firstDayOfWeek.toKotlinDayOfWeek()

internal actual fun createLocalizedDateFormatter(
    localeIdentifier: String,
    template: String,
): LocalizedDateFormatter {
    val locale = locale(localeIdentifier)
    val utc = TimeZone.getTimeZone("UTC")
    val formatter =
        SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, template), locale).apply {
            calendar = GregorianCalendar(utc, locale).apply { gregorianChange = Date(Long.MIN_VALUE) }
            timeZone = utc
        }
    return LocalizedDateFormatter { date: LocalDate ->
        // Date-only values are anchored in UTC, never in the device's time zone.
        synchronized(formatter) { formatter.format(Date(date.toEpochDays() * MILLIS_PER_DAY)) }
    }
}

private fun locale(identifier: String): Locale = Locale.forLanguageTag(identifier.replace('_', '-'))

private const val MILLIS_PER_DAY = 86_400_000L
