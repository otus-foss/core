package com.otusfoss.core.text

/** Kotlin/Native matches on the text itself and copies nothing, so its own walk already takes linear time. */
public actual fun Regex.findAllWithOneMatcher(
    input: String,
    startIndex: Int,
): Sequence<MatchResult> = findAll(input, startIndex)
