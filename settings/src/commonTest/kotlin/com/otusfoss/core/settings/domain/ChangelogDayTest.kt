package com.otusfoss.core.settings.domain

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ChangelogDayTest {
    @Test
    fun linesOfOneDateBecomeOneDayInTheOrderOfTheFile() {
        val file =
            """
            2026-12-24 feat(sidebar): show the owl
            2026-12-24 fix(inbox): keep the bar still
            2026-12-24 perf(sidebar): draw less
            2026-10-04 feat: add a dark theme

            """.trimIndent()
        assertEquals(
            listOf(
                ChangelogDay(
                    LocalDate(2026, 12, 24),
                    listOf(
                        ChangeGroup("Sidebar", listOf("Show the owl", "Draw less")),
                        ChangeGroup("Inbox", listOf("Keep the bar still")),
                    ),
                ),
                ChangelogDay(LocalDate(2026, 10, 4), listOf(ChangeGroup("General", listOf("Add a dark theme")))),
            ),
            changelogDays(file),
        )
    }

    @Test
    fun aLineWithoutADateOrAChangeLeavesNoEmptyDay() {
        assertEquals(emptyList(), changelogDays("feat: add one\n2026-12-24 docs: describe it\n2026-13-45 fix: two\n"))
        assertEquals(emptyList(), changelogDays(""))
    }
}
