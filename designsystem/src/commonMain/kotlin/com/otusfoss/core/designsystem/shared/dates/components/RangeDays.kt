package com.otusfoss.core.designsystem.shared.dates.components

/** Which days a [DateRangePicker] offers. */
public enum class RangeDays {
    /** Every day up to today, with shortcuts such as Last 7 days. */
    UntilToday,

    /** Today and the year after it. The days of this month that have passed show dimmed. */
    FromToday,
}
