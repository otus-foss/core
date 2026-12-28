package com.otusfoss.core.text

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class OneMatcherTest {
    @Test
    fun findsWhatFindAllFinds() {
        val random = Random(SEED)
        PATTERNS.forEach { regex ->
            repeat(TEXTS) {
                val text = random.text()
                val start = random.nextInt(text.length + 1)
                assertContentEquals(
                    regex.findAll(text, start).map(::described).toList(),
                    regex.findAllWithOneMatcher(text, start).map(::described).toList(),
                    "$regex from $start in <$text>",
                )
            }
        }
    }

    @Test
    fun replacesWhatReplaceReplaces() {
        val random = Random(SEED)
        PATTERNS.forEach { regex ->
            repeat(TEXTS) {
                val text = random.text()
                val transform = { match: MatchResult -> "[${match.range}:${match.value}]" }
                assertEquals(
                    regex.replace(text, transform),
                    regex.replaceWithOneMatcher(text, transform),
                    "$regex in <$text>",
                )
            }
        }
    }

    @Test
    fun aMatchKeepsItsValuesOnceTheWalkHasMovedOn() {
        val matches = Regex("""(\w)(\d)?""").findAllWithOneMatcher("a1b").toList()

        assertEquals(listOf("a1", "b"), matches.map { it.value })
        assertEquals(listOf("b", "b", ""), matches.last().groupValues)
        assertNull(matches.last().groups[2])
        assertEquals("b", matches.first().next()?.value)
        assertNull(matches.last().next())
    }

    @Test
    fun walksAgainFromTheStart() {
        val matches = Regex("a").findAllWithOneMatcher("aaa")

        assertEquals(1, matches.take(1).count())
        assertEquals(3, matches.count())
        assertEquals(3, matches.count())
    }

    @Test
    fun refusesAStartOutsideTheText() {
        assertFailsWith<IndexOutOfBoundsException> { Regex("a").findAllWithOneMatcher("a", -1) }
        assertFailsWith<IndexOutOfBoundsException> { Regex("a").findAllWithOneMatcher("a", 2) }
    }
}

private fun described(match: MatchResult): String =
    "${match.range} ${match.value} ${match.groupValues} ${match.groups.map { it?.range to it?.value }}"

private fun Random.text(): String = List(nextInt(MAX_PIECES)) { PIECES.random(this) }.joinToString("")

private const val SEED = 27
private const val TEXTS = 300
private const val MAX_PIECES = 14
private val PIECES =
    listOf("a", "b", "aa", "1", " ", "\n", "\r\n", "<", ">", "-", "é", "\uD83D\uDE00", "\uD83D", "\uDE00")

/** Empty matches, groups that take no part, looks across the last match, and anchors where the walk goes on. */
private val PATTERNS =
    listOf(
        "a",
        "a+",
        "a*",
        "",
        "x*?",
        "(a)|(b)",
        "(a)?b",
        "(?:(a)|(1))+",
        "(?<=a)a",
        "(?<!a)a",
        "a(?=a)",
        "a(?!a)",
        "(?=a)",
        """\b""",
        """\ba""",
        """a\b""",
        "^",
        "^a",
        "a?$",
        "$",
        "(?m)^",
        "(?m)^a*",
        "(?m)$",
        "(?m)a?$",
        ".",
        "(?s).",
        ".*",
        "[^a]",
        "[^a]*",
        "\uD83D\uDE00",
        "\uD83D\uDE00*",
        """(a)\1""",
        "<[^>]*>",
        """(\s*)(-|$)""",
        "(?i)É",
    ).map(::Regex)
