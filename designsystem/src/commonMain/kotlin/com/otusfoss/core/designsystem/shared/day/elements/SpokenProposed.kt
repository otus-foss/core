package com.otusfoss.core.designsystem.shared.day.elements

/** These words for a screen reader, ending in "proposed" for an event that is not accepted yet. */
internal fun String.spokenProposed(proposed: Boolean): String = if (proposed) "$this, proposed" else this
