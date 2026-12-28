package com.otusfoss.core.jmap.calendars

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

/** A reminder of an event, or a calendar's default for one (JSCalendar Alert). */
public data class EventAlert(
    public val json: JsonObject,
) {
    /** `display`, or `email`, which the server sends and a device leaves alone. */
    public val action: String get() = json.text("action") ?: DISPLAY

    /**
     * How long before the event's start, or its end with [fromEnd], it goes off; negative for after.
     * Null for a trigger that is not an offset, such as a fixed time, which stays as it is.
     */
    public val before: Duration?
        get() = offset?.let(::signedDuration)?.unaryMinus()

    /** Whether the offset is written in days or weeks, which count on the calendar, unlike hours. */
    public val inDays: Boolean get() = offset?.any { it == 'D' || it == 'W' } == true

    /** When the user last dismissed it, on any device; null when they did not. */
    public val acknowledged: Instant? get() = json.text("acknowledged")?.let(Instant::parseOrNull)

    /** Whether [before] counts from the event's end rather than its start. */
    public val fromEnd: Boolean get() = trigger?.text("relativeTo") == "end"

    /**
     * Whether the apps show it as a reminder, and so may replace it: a display alert at or before the
     * start. Others, such as one that counts from the end, stay as they are.
     */
    public val isReminder: Boolean get() = action == DISPLAY && !fromEnd && before?.isNegative() == false

    private val trigger: JsonObject? get() = json["trigger"] as? JsonObject

    private val offset: String?
        get() = trigger?.takeIf { (it.text("@type") ?: OFFSET) == OFFSET }?.text("offset")
}

/**
 * The reminders that count: the event's own [CalendarEvent.alerts], or with
 * [CalendarEvent.useDefaultAlerts] the defaults of those [calendars], all of the event's account,
 * that hold it. Do not trust the `alerts` of a synced event that uses the defaults: Stalwart fills
 * them in when the event is read, and reports no change to it when a calendar's defaults change.
 */
public fun CalendarEvent.effectiveAlerts(calendars: List<Calendar>): List<EventAlert> {
    if (!useDefaultAlerts) return alerts.values.toList()
    return calendars.filter { it.id in calendarIds }.flatMap { it.defaultAlerts(allDay).values }
}

/** A display alert that goes off [before] the start. */
internal fun reminderAlert(before: Duration): JsonObject =
    buildJsonObject {
        put("@type", "Alert")
        putJsonObject("trigger") {
            put("@type", OFFSET)
            put("offset", offsetText(before))
        }
        put("action", DISPLAY)
    }

/** Reads a JSCalendar SignedDuration, such as `-PT15M`; null when it is not one. */
internal fun signedDuration(text: String): Duration? {
    val length = eventDuration(text.removePrefix("-").removePrefix("+")) ?: return null
    val duration = length.days.days + length.time
    return if (text.startsWith('-')) -duration else duration
}

/** The offset of an alert [before] the start. Whole days stay days, which follow a clock change. */
private fun offsetText(before: Duration): String {
    val length = before.absoluteValue
    val whole = length.inWholeDays
    val text = if (whole > 0 && length == whole.days) "P${whole}D" else length.toIsoString()
    return if (before.isPositive()) "-$text" else text
}

private const val OFFSET = "OffsetTrigger"
private const val DISPLAY = "display"
