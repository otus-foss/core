package com.otusfoss.core.settings.domain

import kotlinx.datetime.LocalDate

/** What changed in the app on one [date]. */
public data class ChangelogDay(
    val date: LocalDate,
    val changes: List<ChangeGroup>,
)

/**
 * The days of an app's changelog file, in the order the file has them. Core's
 * `tools/app_changelog.py` writes a line per change, a date and a commit title, such as
 * `2026-12-24 feat(schedule): show events as lines`. A line that is neither is left out.
 */
public fun changelogDays(file: String): List<ChangelogDay> =
    file
        .lineSequence()
        .groupBy({ it.substringBefore(' ') }, { it.substringAfter(' ') })
        .mapNotNull { (date, titles) -> changelogDay(date, titles) }

private fun changelogDay(
    date: String,
    titles: List<String>,
): ChangelogDay? {
    val day = LocalDate.Formats.ISO.parseOrNull(date) ?: return null
    return changeGroups(titles).takeIf { it.isNotEmpty() }?.let { ChangelogDay(day, it) }
}
