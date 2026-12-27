package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.atTime
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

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

/** What each date's override says by its new key: see [SeriesMove.overrides]. */
internal fun List<PlacedOverride>.written(
    after: Series,
    timing: Map<String, JsonElement>,
    changed: Map<String, JsonElement>,
): Map<String, JsonObject> =
    associate { (id, moved, override) ->
        val key = if (moved == id) override.key else moved.toJsonText()
        val own = if (START in override.patch) timing + override.patch else override.patch
        key to after.ownOf(moved, own.overlaid(changed) - changed.keys)
    }

internal fun PlacedOverride.isOn(rule: RuleExpansion?): Boolean = rule?.includes(moved) == true

/**
 * The moved dates that come before [newStart], each as an added date. `skip` put them out of step with
 * the interval, so the rule that starts there cannot give them.
 */
internal fun Series.datesBefore(
    newStart: LocalDateTime,
    moving: ShiftedRule,
): List<PlacedOverride> =
    expansion
        .from(start)
        .mapNotNull { id -> moving.dateOf(id.date)?.let { id to it.atTime(newStart.time) } }
        .takeWhile { (_, moved) -> moved < newStart }
        .map { (id, moved) -> PlacedOverride(id, moved, Override(moved.toJsonText(), JsonObject(emptyMap()))) }
        .toList()

/** These overrides, where the one under [key] shows its occurrence at [start]. */
internal fun Map<String, JsonObject>.startingAt(
    key: String,
    start: LocalDateTime,
): Map<String, JsonObject> =
    this + (key to JsonObject(get(key).orEmpty() + (START to JsonPrimitive(start.toJsonText()))))
