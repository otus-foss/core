package com.otusfoss.core.text

/**
 * The matches [Regex.findAll] finds in [input] from [startIndex], in the same order, for text as long as a
 * whole message. [Regex.findAll] makes a new platform matcher for each match, and on Android every matcher
 * copies the whole text, so its time grows with the square of the length. This walks the text with one.
 *
 * A match gives its groups by number, not by name.
 */
public expect fun Regex.findAllWithOneMatcher(
    input: String,
    startIndex: Int = 0,
): Sequence<MatchResult>

/**
 * [input] with each match replaced by what [transform] makes of it, as [Regex.replace] does, for text as long
 * as a whole message; see [findAllWithOneMatcher].
 */
public fun Regex.replaceWithOneMatcher(
    input: String,
    transform: (MatchResult) -> CharSequence,
): String =
    buildString(input.length) {
        // A plain loop: each piece between two matches starts where the last match ended.
        var copied = 0
        for (match in findAllWithOneMatcher(input)) {
            // Regex.replace leaves out an empty match behind one that reached the end.
            if (copied > 0 && copied == input.length) break
            append(input, copied, match.range.first)
            append(transform(match))
            copied = match.range.last + 1
        }
        append(input, copied, input.length)
    }
