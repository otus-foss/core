package com.otusfoss.core.designsystem.calendar.month.elements

/** Where an event stands under a week's numbers at rest, in the [row]th row of lines and dots. */
internal sealed interface RestPlace {
    val row: Int

    data class Line(
        override val row: Int,
    ) : RestPlace

    /** The dot at [index] of [count] in [column]. */
    data class Dot(
        override val row: Int,
        val column: Int,
        val index: Int,
        val count: Int,
    ) : RestPlace
}

/**
 * One shape of a week: at [rest] a line or a dot of [event], and in the open month a bar in [row] over
 * its [columns]. A declined event does not show at rest, but comes from there too.
 */
internal data class EventPlace(
    val event: DateEvent,
    val columns: IntRange,
    val rest: RestPlace,
    val row: Int,
    /** Whether it shows at rest. Another event behind the same dot waits there until the month opens. */
    val leads: Boolean = true,
    /** Whether its bar stays in the open month. One that does not is gone by then. */
    val stays: Boolean = true,
    /** Whether the event goes on in the week before, and in the one after. */
    val startsBefore: Boolean = false,
    val endsAfter: Boolean = false,
)

/** The shapes of one week, those in front last, and by column its events in their order. */
internal class WeekPlaces(
    val places: List<EventPlace>,
    val events: List<List<DateEvent>>,
)
