package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.JmapCapability
import com.otusfoss.core.jmap.JmapJson
import com.otusfoss.core.jmap.JmapMethod
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

/**
 * `CalendarEvent/parse` (JMAP Calendars, section 5.13): the events in one iCalendar file, which
 * must be a blob of the same account. Servers offer it with a capability of its own.
 */
public class ParseEventsMethod(
    accountId: String,
    private val blobId: String,
) : JmapMethod<List<CalendarEvent>>("CalendarEvent/parse", JmapCapability.CALENDARS_PARSE, accountId) {
    /** Stalwart refuses the method when only the parse capability is named. */
    override val using: Set<String> get() = setOf(JmapCapability.CALENDARS, JmapCapability.CALENDARS_PARSE)

    override fun arguments(): JsonObject =
        buildJsonObject {
            put("accountId", JsonPrimitive(accountId))
            put("blobIds", JsonArray(listOf(JsonPrimitive(blobId))))
        }

    /** Empty when the server could not find or read the file. */
    override fun decode(arguments: JsonObject): List<CalendarEvent> =
        JmapJson
            .decodeFromJsonElement(ParsedDto.serializer(), arguments)
            .parsed
            ?.get(blobId)
            .orEmpty()
}

@Serializable
private class ParsedDto(
    val parsed: Map<String, List<CalendarEvent>>? = null,
)
