package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.PARTICIPATION_STATUS
import com.otusfoss.core.jmap.calendars.flag
import com.otusfoss.core.jmap.calendars.text
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

internal const val RULE = "recurrenceRule"
internal const val OVERRIDES = "recurrenceOverrides"
internal const val START = "start"

/** One entry of `recurrenceOverrides`, under the [key] the event writes it with. */
internal class Override(
    val key: String,
    val patch: JsonObject,
) {
    val excluded: Boolean = (patch[EXCLUDED] as? JsonPrimitive)?.booleanOrNull == true

    /** Whether it can put the occurrence at another time than its id says. */
    val moves: Boolean = patch.keys.any { it in TIMING }
}

/** A series as its event says: when it starts, how it repeats, and what its overrides change. */
internal class Series(
    val event: CalendarEvent,
    val start: LocalDateTime,
) {
    val ruleJson: JsonObject? = event.json[RULE] as? JsonObject
    val rule: RecurrenceRule? = ruleJson?.let { RecurrenceRule.fromJson(it) }
    val expansion = RuleExpansion(rule, start)
    val overrides: Map<LocalDateTime, Override> =
        (event.json[OVERRIDES] as? JsonObject)
            .orEmpty()
            .mapNotNull { (key, value) ->
                val id = key.toLocalDateTimeOrNull() ?: return@mapNotNull null
                (value as? JsonObject)?.let { id to Override(key, it) }
            }.toMap()

    // Every occurrence starts from this one copy of the event.
    private val single = event.json - RULE - OVERRIDES

    /** Whether [id] names an occurrence of this series, shown or excluded. */
    fun has(id: LocalDateTime): Boolean = id in overrides || expansion.includes(id)

    /** Whether only its override makes [id] an occurrence. A rule that does not expand may give it on the server. */
    fun isAdded(id: LocalDateTime): Boolean = !expansion.includes(id) && (ruleJson == null || expansion.expands)

    /** The occurrence at [id] before its override: the series without its recurrence, starting then. */
    fun instance(id: LocalDateTime): JsonObject {
        val time = JsonPrimitive(id.toJsonText())
        val json = LinkedHashMap(single)
        json[START] = time
        json[RECURRENCE_ID] = time
        return JsonObject(json)
    }

    /** The occurrence at [id] with its override. One that does not fit is left out whole. */
    fun occurrence(id: LocalDateTime): JsonObject {
        val instance = instance(id)
        val patch = overrides[id]?.patch.orEmpty().filterKeys { it != EXCLUDED && !isFixed(it) }
        return instance.patched(patch) ?: instance
    }

    /** When the occurrence at [id] starts, after its override. */
    fun startOf(id: LocalDateTime): LocalDateTime = occurrence(id).text(START)?.toLocalDateTimeOrNull() ?: id

    /**
     * What [override] says of the occurrence at [id] that the series does not say by itself, since a
     * server keeps no more. While the series uses the default alerts, its `alerts` are the calendar's,
     * so an occurrence that leaves the defaults says its own, also when they read the same. An answer
     * stays too: Stalwart tells the organizer about a date only while the date itself says the answer.
     */
    fun ownOf(
        id: LocalDateTime,
        override: Map<String, JsonElement>,
    ): JsonObject {
        val instance = instance(id)
        val leaves = override["useDefaultAlerts"] == JsonPrimitive(false) && instance.flag("useDefaultAlerts") == true
        return JsonObject(
            override.filter { (key, value) ->
                (leaves && key == "alerts") || isAnswer(key) || !instance.holds(key, value)
            },
        )
    }

    /** The `/set` patch that gives each date in [changes] this override, or none when null. */
    fun patchFor(changes: Map<LocalDateTime, JsonObject?>): JsonObject {
        val stored = event.json[OVERRIDES] as? JsonObject
        val written = changes.mapKeys { (id, _) -> keyOf(id) }
        val new = (stored.orEmpty() + written).mapNotNull { (key, override) -> override?.let { key to it } }
        return JsonObject(overrideEntries(stored, JsonObject(new.toMap())).toMap())
    }

    fun keyOf(id: LocalDateTime): String = overrides[id]?.key ?: id.toJsonText()

    companion object {
        /** Null when the start does not read, since nothing could be placed. */
        fun of(event: CalendarEvent): Series? =
            event.json
                .text(START)
                ?.toLocalDateTimeOrNull()
                ?.let { Series(event, it) }
    }
}

/** Whether [path] leads to what one participant answers. */
private fun isAnswer(path: String): Boolean =
    tokensOf(path).let { it.firstOrNull() == PARTICIPANTS && it.drop(2) == listOf(PARTICIPATION_STATUS) }

// Whether the object already is as the patch entry would leave it.
private fun JsonObject.holds(
    key: String,
    value: JsonElement,
): Boolean = valueAt(tokensOf(key)) == value.takeUnless { it is JsonNull }

internal fun CalendarEvent.series(): Series {
    require(isRecurring) { "not a recurring event" }
    return requireNotNull(Series.of(this)) { "the series has no readable start" }
}

/**
 * Whether the patch path [key] names a property that one occurrence cannot have of its own: those
 * JSCalendar says to ignore in an override, and those JMAP keeps on the stored event alone.
 */
internal fun isFixed(key: String): Boolean {
    val path = tokensOf(key)
    val address = path.size == ADDRESS_DEPTH && path[0] == "participants" && path[2] == "calendarAddress"
    return path.firstOrNull() in FIXED || address
}

internal const val EXCLUDED = "excluded"
internal const val RECURRENCE_ID = "recurrenceId"
private const val ADDRESS_DEPTH = 3
internal val TIMING = setOf(START, "duration", "timeZone", "showWithoutTime")
private val FIXED =
    setOf(
        "@type",
        "baseEventId",
        "calendarIds",
        "hideAttendees",
        "id",
        "isDraft",
        "isOrigin",
        "mayInviteOthers",
        "mayInviteSelf",
        "method",
        "organizerCalendarAddress",
        "privacy",
        "prodId",
        RECURRENCE_ID,
        "recurrenceIdTimeZone",
        OVERRIDES,
        RULE,
        "relatedTo",
        "uid",
        "utcEnd",
        "utcStart",
    )
