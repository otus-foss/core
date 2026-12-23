package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.JmapCapability
import com.otusfoss.core.jmap.JmapFilter
import com.otusfoss.core.jmap.JmapType
import com.otusfoss.core.jmap.filterCondition
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

/** Someone or something a server knows (RFC 9670, section 2), with the properties the apps read. */
@Serializable
public data class Principal(
    val id: String,
    /** `individual`, `group`, `resource`, `location`, or `other`. */
    val type: String = "other",
    val name: String = "",
    /** A longer name; Stalwart keeps the person's name here and their address in [name]. */
    val description: String? = null,
    val email: String? = null,
    val capabilities: PrincipalCapabilities = PrincipalCapabilities(),
) {
    /** Whether [address], with or without `mailto:`, is its email or calendar address. */
    public fun hasAddress(address: String): Boolean =
        listOfNotNull(email, capabilities.calendars?.calendarAddress).any { it.isSameAddress(address) }
}

/** What a [Principal] offers, of which the apps read calendars. */
@Serializable
public data class PrincipalCapabilities(
    /** Null when it takes no part in calendars. */
    @SerialName(JmapCapability.CALENDARS) val calendars: PrincipalCalendars? = null,
)

/** A principal's calendars (JMAP Calendars, section 2.1). */
@Serializable
public data class PrincipalCalendars(
    /** Whether `Principal/getAvailability` may be asked about it. */
    val mayGetAvailability: Boolean = false,
    /** The address that invites it; null when it cannot take part in events. */
    val calendarAddress: String? = null,
)

/**
 * The `Principal` data type for `/get` and `/query`, in the account for
 * [JmapCapability.PRINCIPALS]. `/get` with `JmapIds.All` lists who the user may see, which on
 * Stalwart includes everyone who shares something with them.
 */
public val PrincipalType: JmapType<Principal> =
    JmapType("Principal", JmapCapability.PRINCIPALS, Principal.serializer())

/**
 * The `Principal/query` filter for [email]. A server may match part of an address, so check
 * [Principal.hasAddress] on what comes back. Stalwart takes whole addresses only, and answers
 * `forbidden` while its administrator keeps directory queries off, which is its default.
 */
public fun principalEmailFilter(email: String): JmapFilter =
    filterCondition("email", JsonPrimitive(email.bareAddress()))
