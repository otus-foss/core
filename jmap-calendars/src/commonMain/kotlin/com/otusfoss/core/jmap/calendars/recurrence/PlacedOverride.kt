package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.LocalDateTime

/** The [override] of the occurrence at [id], which is the one at [moved] after a change of the series. */
internal data class PlacedOverride(
    val id: LocalDateTime,
    val moved: LocalDateTime,
    val override: Override,
)

/**
 * These with one override for each date. A deleted date gives way to a meeting that comes to its
 * time. [meetsRule] says whether one lands on a date where the rule gives another meeting.
 *
 * Throws [IllegalArgumentException] when two meetings come to one date, since one of them would be lost.
 */
internal fun List<PlacedOverride>.withOwnDates(meetsRule: (PlacedOverride) -> Boolean): List<PlacedOverride> {
    val (deleted, meetings) = partition { it.override.excluded }
    val free = deleted.map { it.moved }.toSet()
    val taken = meetings.map { it.moved }.toSet()
    val shares = taken.size < meetings.size || meetings.any { it.moved !in free && meetsRule(it) }
    require(!shares) { "two meetings of the series would get one date" }
    return filter { !it.override.excluded || it.moved !in taken }
}
