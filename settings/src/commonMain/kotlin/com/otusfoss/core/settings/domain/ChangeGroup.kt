package com.otusfoss.core.settings.domain

/** The user-facing changes to one [area] of the app, such as "Sidebar". */
public data class ChangeGroup(
    val area: String,
    val changes: List<String>,
)

/**
 * The feature, fix, and speed changes among commit [titles], grouped by commit scope in the order
 * the scopes first appear. Commits for CI, the build, docs, and tests are left out, since the user
 * sees none of them. Scopes spelled with and without hyphens, such as `design-system` and
 * `designsystem`, share one group, and a change listed twice in one group appears once. The tools that
 * write the titles drop the line Core repeats from an app, which may sit under another scope.
 */
public fun changeGroups(titles: List<String>): List<ChangeGroup> =
    titles
        .mapNotNull { COMMIT_TITLE.matchEntire(it) }
        .map { match -> Change(match.groupValues[1].ifEmpty { GENERAL }, match.groupValues[2].capitalized()) }
        .groupBy { it.scope.lowercase().replace("-", "") }
        .values
        .map { group ->
            // The hyphens mark the word breaks, so a hyphenated spelling names the group.
            val scope = group.map { it.scope }.firstOrNull { '-' in it } ?: group.first().scope
            ChangeGroup(scope.replace('-', ' ').capitalized(), group.map { it.subject }.distinct())
        }

private class Change(
    val scope: String,
    val subject: String,
)

private fun String.capitalized() = replaceFirstChar { it.uppercaseChar() }

private const val GENERAL = "general"

/** `feat(sidebar): show the owl (#52)` gives the scope and the subject without its pull request. */
private val COMMIT_TITLE = Regex("""(?:feat|fix|perf)(?:\(([^)]*)\))?!?: (.+?)(?: \(#\d+\))?""")
