package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.JmapCapability
import com.otusfoss.core.jmap.JmapJson
import com.otusfoss.core.jmap.JmapMethod
import com.otusfoss.core.json.types.UtcDateSerializer
import com.otusfoss.core.json.types.toUtcDateSeconds
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.time.Instant

/**
 * `Principal/getAvailability` (JMAP Calendars, section 2.2): when the principal [principalId] is
 * busy between [from] and [until], without saying with what. [accountId] is the user's own account
 * for [JmapCapability.PRINCIPALS_AVAILABILITY]. A server answers `notFound` or `forbidden` for a
 * principal the user may not ask about, and `tooLarge` for a longer time than the account's
 * `maxAvailabilityDuration`.
 */
public class GetAvailabilityMethod(
    accountId: String,
    private val principalId: String,
    private val from: Instant,
    private val until: Instant,
) : JmapMethod<List<BusyPeriod>>("Principal/getAvailability", JmapCapability.PRINCIPALS_AVAILABILITY, accountId) {
    override fun arguments(): JsonObject =
        buildJsonObject {
            put("accountId", accountId)
            put("id", principalId)
            put("utcStart", from.toUtcDateSeconds())
            put("utcEnd", until.toUtcDateSeconds())
            put("showDetails", false)
        }

    override fun decode(arguments: JsonObject): List<BusyPeriod> =
        JmapJson.decodeFromJsonElement(AvailabilityDto.serializer(), arguments).list
}

/** A time someone is busy, from [start] until [end]. A server merges those that overlap or meet. */
@Serializable
public data class BusyPeriod(
    @SerialName("utcStart")
    @Serializable(with = UtcDateSerializer::class)
    val start: Instant,
    @SerialName("utcEnd")
    @Serializable(with = UtcDateSerializer::class)
    val end: Instant,
    /** `confirmed`, `tentative`, or `unavailable`. */
    val busyStatus: String = "unavailable",
)

@Serializable
private class AvailabilityDto(
    val list: List<BusyPeriod>,
)
