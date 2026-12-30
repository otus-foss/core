package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull

/** Who a change of one occurrence took off, added, and altered, going by person. */
internal class PeopleChange(
    before: List<Seat>,
    after: List<Seat>,
) {
    private val removed = before.filterNot { old -> after.any(old::isSame) }

    val added: List<Seat> = after.filterNot { new -> before.any(new::isSame) }

    private val altered: List<Pair<Seat, Map<String, JsonElement>>> =
        after
            .mapNotNull { new -> before.matching(new)?.let { old -> new to changed(old, new) } }
            .filter { it.second.isNotEmpty() }

    val isEmpty: Boolean get() = removed.isEmpty() && added.isEmpty() && altered.isEmpty()

    fun removes(seat: Seat): Boolean = removed.any(seat::isSame)

    /** What changed about the person in [seat], by property; a null one is gone. */
    fun of(seat: Seat): Map<String, JsonElement> =
        altered
            .filter { seat.isSame(it.first) }
            .fold(emptyMap()) { all, (_, changes) -> all + changes }

    // Their own key first, since one person can sit under two.
    private fun List<Seat>.matching(seat: Seat): Seat? =
        firstOrNull { it.key == seat.key && it.isSame(seat) } ?: firstOrNull(seat::isSame)

    private fun changed(
        old: Seat,
        new: Seat,
    ): Map<String, JsonElement> =
        (old.json.keys + new.json.keys)
            .filter { old.json[it] != new.json[it] }
            .associateWith { new.json[it] ?: JsonNull }
}
