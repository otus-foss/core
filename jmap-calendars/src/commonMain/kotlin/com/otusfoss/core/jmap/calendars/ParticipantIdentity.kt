package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.JmapCapability
import com.otusfoss.core.jmap.JmapType
import kotlinx.serialization.Serializable

/** An address the user takes part in events as (section 3), such as `mailto:jane@example.com`. */
@Serializable
public data class ParticipantIdentity(
    val id: String,
    val name: String = "",
    val calendarAddress: String = "",
    val isDefault: Boolean = false,
)

public val ParticipantIdentityType: JmapType<ParticipantIdentity> =
    JmapType("ParticipantIdentity", JmapCapability.CALENDARS, ParticipantIdentity.serializer())
