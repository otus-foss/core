package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.JmapCapability
import com.otusfoss.core.jmap.JmapType
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull

/**
 * An event (JMAP Calendars, section 5): a JSCalendar Event with JMAP's own properties. It keeps the
 * whole [json], so properties this app does not know go back to the server unchanged, and reads the
 * ones the apps use. A property of an unexpected type reads as missing.
 */
@Serializable(with = CalendarEventSerializer::class)
public data class CalendarEvent(
    public val json: JsonObject,
) {
    public val id: String? get() = json.text("id")

    /** The id every copy of the event shares, whichever server it is on. */
    public val uid: String? get() = json.text("uid")

    /** Which occurrence of a recurring event this is, as its original local start. */
    public val recurrenceId: String? get() = json.text("recurrenceId")
    public val title: String get() = json.text("title").orEmpty()

    /** `confirmed`, `cancelled`, or `tentative`. */
    public val status: String get() = json.text("status") ?: "confirmed"

    /** `busy` or `free`. */
    public val freeBusyStatus: String get() = json.text("freeBusyStatus") ?: "busy"

    /** The iTIP method of a parsed file, such as `request` or `cancel`; a stored event has none. */
    public val method: String? get() = json.text("method")?.lowercase()

    /** Grows with each change its organizer sends. */
    public val sequence: Long get() = (json["sequence"] as? JsonPrimitive)?.longOrNull ?: 0

    /** When it last changed, as a UTC date-time, which sorts as text. */
    public val updated: String get() = json.text("updated").orEmpty()

    /** Whether it lasts whole days, so its start time means nothing. */
    public val allDay: Boolean get() = (json["showWithoutTime"] as? JsonPrimitive)?.booleanOrNull ?: false
    public val timeZone: String? get() = json.text("timeZone")

    public val calendarIds: Set<String> get() = json.child("calendarIds").keys

    /** The first location's name. */
    public val place: String?
        get() =
            json
                .child("locations")
                .values
                .firstNotNullOfOrNull { (it as? JsonObject)?.text("name")?.ifBlank { null } }

    /** How often it repeats, such as `weekly`; null for a single event or one occurrence. */
    public val frequency: String?
        get() = recurrenceRule?.text("frequency")

    /** Whether it repeats every day, week, month, or year, with none skipped. */
    public val everyTime: Boolean
        get() = ((recurrenceRule?.get("interval") as? JsonPrimitive)?.longOrNull ?: 1L) == 1L

    /** Everyone taking part, by the key that names them in a patch. */
    public val participants: Map<String, EventParticipant>
        get() =
            json
                .child("participants")
                .mapNotNull { (key, value) -> (value as? JsonObject)?.let { key to EventParticipant(it) } }
                .toMap()

    /** The address replies go to; null when nobody organizes the event. */
    public val organizer: String?
        get() =
            json.text("organizerCalendarAddress")
                ?: participants.values.firstOrNull { "owner" in it.roles }?.calendarAddress

    private val recurrenceRule: JsonObject? get() = json["recurrenceRule"] as? JsonObject
}

/** Someone taking part in a [CalendarEvent]. */
public data class EventParticipant(
    public val json: JsonObject,
) {
    public val name: String? get() = json.text("name")?.ifBlank { null }
    public val calendarAddress: String? get() = json.text("calendarAddress")
    public val roles: Set<String> get() = json.child("roles").keys

    /** `needs-action`, `accepted`, `declined`, `tentative`, or `delegated`. */
    public val participationStatus: String get() = json.text("participationStatus") ?: "needs-action"

    /** Whether this is [identity], by address, which compares without case as email addresses do. */
    public fun isSameAs(identity: ParticipantIdentity): Boolean =
        calendarAddress?.isNotEmpty() == true && calendarAddress.equals(identity.calendarAddress, ignoreCase = true)
}

/** The `CalendarEvent` data type for the generic `/get`, `/query`, and `/set` methods. */
public val CalendarEventType: JmapType<CalendarEvent> =
    JmapType("CalendarEvent", JmapCapability.CALENDARS, CalendarEvent.serializer())

internal object CalendarEventSerializer : KSerializer<CalendarEvent> {
    private val delegate = JsonObject.serializer()
    override val descriptor: SerialDescriptor = SerialDescriptor("CalendarEvent", delegate.descriptor)

    override fun deserialize(decoder: Decoder): CalendarEvent = CalendarEvent(delegate.deserialize(decoder))

    override fun serialize(
        encoder: Encoder,
        value: CalendarEvent,
    ) = delegate.serialize(encoder, value.json)
}

internal fun JsonObject.text(name: String): String? =
    (this[name] as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull

private fun JsonObject.child(name: String): Map<String, JsonElement> = (this[name] as? JsonObject).orEmpty()
