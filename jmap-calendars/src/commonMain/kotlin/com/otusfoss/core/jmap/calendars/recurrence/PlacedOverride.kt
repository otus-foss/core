package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.LocalDateTime

/** The [override] of the occurrence at [id], which is the one at [moved] after a change of the series. */
internal data class PlacedOverride(
    val id: LocalDateTime,
    val moved: LocalDateTime,
    val override: Override,
)
