package com.otusfoss.core.designsystem.shared.dates.components

import kotlinx.datetime.LocalDate

/** A button above a [DateRangePicker]'s calendar that picks [first] through [last] at once. */
public data class DateShortcut(
    public val label: String,
    public val first: LocalDate,
    public val last: LocalDate,
)
