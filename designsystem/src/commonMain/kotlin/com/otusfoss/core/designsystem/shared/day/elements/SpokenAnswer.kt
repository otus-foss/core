package com.otusfoss.core.designsystem.shared.day.elements

/** These words for a screen reader, ending in what a [proposed] or a [declined] event shows by its look alone. */
internal fun String.spokenAnswer(
    proposed: Boolean,
    declined: Boolean,
): String =
    when {
        proposed -> "$this, proposed"
        declined -> "$this, declined"
        else -> this
    }
