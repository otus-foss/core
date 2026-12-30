package com.otusfoss.core.jmap.calendars

import kotlinx.serialization.Serializable

/**
 * What an account allows with calendars (JMAP Calendars, section 1.5.1): its object for
 * `JmapCapability.CALENDARS`, which `JmapSession.accountCapability` reads.
 */
@Serializable
public data class CalendarsCapability(
    /** Whether the user may create a calendar in the account. No calendar's rights say so. */
    val mayCreateCalendar: Boolean = false,
)
