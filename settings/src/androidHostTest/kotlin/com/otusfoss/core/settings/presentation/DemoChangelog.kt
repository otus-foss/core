package com.otusfoss.core.settings.presentation

/** A made-up changelog file for the pictures, so they stay the same when the apps' own files grow. */
internal object DemoChangelog {
    private val days =
        listOf(
            "2026-12-22" to
                listOf(
                    "feat(rules): add undo, domain suggestions, and kept drafts",
                    "feat(compose): add missing attachment warning",
                ),
            "2026-12-21" to listOf("feat(jmap): add sieve rules", "feat(read): add the invite card"),
            "2026-12-14" to listOf("fix(read): show a parcel's earlier mails on its tracking card"),
            "2026-12-13" to
                listOf(
                    "feat(read): show relay images on Show, without a warning dialog",
                    "fix(tracking): pass the shipment status to the card",
                    "feat(tracking): show package tracking and group delivery updates",
                    "perf: open the inbox sooner",
                ),
            "2026-11-30" to listOf("feat(design-system): redraw every symbol in a rounded style"),
        )

    /** Enough older days that the page scrolls far. */
    private val older =
        (30 downTo 1).map { day ->
            "2026-10-${day.toString().padStart(2, '0')}" to listOf("fix(inbox): keep row $day still")
        }

    val file: String =
        (days + older)
            .flatMap { (date, titles) -> titles.map { "$date $it" } }
            .joinToString("\n", postfix = "\n")
}
