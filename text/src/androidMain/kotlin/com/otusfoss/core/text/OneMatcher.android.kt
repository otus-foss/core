package com.otusfoss.core.text

import java.util.regex.Matcher

public actual fun Regex.findAllWithOneMatcher(
    input: String,
    startIndex: Int,
): Sequence<MatchResult> {
    if (startIndex !in 0..input.length) {
        throw IndexOutOfBoundsException("Start index $startIndex is outside a text of ${input.length} characters")
    }
    return Sequence {
        val matcher = toPattern().matcher(input)
        val first = if (matcher.find(startIndex)) Match(this, input, matcher.bounds()) else null
        generateSequence(first) { last ->
            if (matcher.findsAfter(last)) Match(this, input, matcher.bounds()) else null
        }.iterator()
    }
}

/**
 * Moves on to the next match after [last]. Behind an empty match Android goes on one code point further and
 * Kotlin one character, so there the search starts again where Kotlin's does, which copies the text.
 */
private fun Matcher.findsAfter(last: Match): Boolean =
    if (last.range.isEmpty()) last.nextStart <= last.input.length && find(last.nextStart) else find()

/** Where each group starts and ends, or -1 twice for a group that took no part. */
private fun Matcher.bounds(): IntArray =
    IntArray((groupCount() + 1) * 2) { if (it % 2 == 0) start(it / 2) else end(it / 2) }

/** One match, with the [bounds] its matcher had, since the matcher moves on. */
private class Match(
    private val regex: Regex,
    val input: String,
    private val bounds: IntArray,
) : MatchResult {
    override val range: IntRange get() = rangeOf(0)

    override val value: String get() = input.substring(range)

    override val groupValues: List<String> =
        object : AbstractList<String>() {
            override val size: Int get() = bounds.size / 2

            override fun get(index: Int): String = groups[index]?.value.orEmpty()
        }

    override val groups: MatchGroupCollection =
        object : MatchGroupCollection, AbstractCollection<MatchGroup?>() {
            override val size: Int get() = bounds.size / 2

            override fun get(index: Int): MatchGroup? =
                rangeOf(index).takeIf { it.first >= 0 }?.let { MatchGroup(input.substring(it), it) }

            override fun iterator(): Iterator<MatchGroup?> = indices.asSequence().map(::get).iterator()
        }

    /** Where Kotlin looks for the next match: at the end of this one, or a character on when it is empty. */
    val nextStart: Int get() = if (range.isEmpty()) range.first + 1 else range.last + 1

    override fun next(): MatchResult? = if (nextStart <= input.length) regex.find(input, nextStart) else null

    private fun rangeOf(group: Int): IntRange = bounds[group * 2] until bounds[group * 2 + 1]
}
