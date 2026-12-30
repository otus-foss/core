package com.otusfoss.core.scheduling

/** How soon CPU work has to run, the most urgent first. The last three are background work. */
public enum class WorkPriority {
    /** The mail or event the user just opened. It never waits for a place. */
    Immediate,

    /** The rest of what is on screen, such as the rows of a list. */
    High,

    /** Work a sync does with new data: parsing, sorting, and grouping it. */
    Normal,

    /** What the user may want later: recognizing dates, indexing, and fetching ahead. */
    Low,

    /** Upkeep nobody waits for. */
    Idle,
}
