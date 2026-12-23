package com.otusfoss.core.designsystem.mail.read.components

import com.otusfoss.core.designsystem.shared.day.components.DayBlock
import com.otusfoss.core.designsystem.shared.day.components.InviteDay
import com.otusfoss.core.designsystem.theme.colors.FolderColor

/** A made-up invite to a design review on a day with a few other events. */
internal object DemoInvite {
    val lunch = block("Lunch with Nina", "Bar Centrale", start = 750, end = 810, FolderColor.Orange)

    val others =
        listOf(
            block("Exhibition walkthrough", "West Gallery, Room 2", start = 660, end = 720, FolderColor.Teal),
            block("Client call", null, start = 675, end = 715, FolderColor.Blue),
            lunch,
            block("Call with the print shop", null, start = 960, end = 1005, FolderColor.Blue),
        )

    fun block(
        title: String,
        detail: String?,
        start: Int,
        end: Int,
        color: FolderColor,
        proposed: Boolean = false,
    ) = DayBlock(title, detail, "${clock(start)} to ${clock(end)}", start, end, color, proposed)

    fun day(
        proposed: Boolean = true,
        start: Int = 840,
    ) = InviteDay(
        block("Poster design review", "Studio 3", start, start + 90, FolderColor.Blue, proposed),
        others,
    ) { clock(it * 60) }

    fun content(
        chosen: String? = null,
        lines: List<String> = listOf("Studio 3"),
        fit: InviteFit? = InviteFit("Free, 30 min after Lunch with Nina", FolderColor.Orange),
        onPick: () -> Unit = {},
        onAnswer: (String) -> Unit = {},
    ) = InviteContent(
        "Wed 14 Oct, 14:00 to 15:30",
        detail = if (fit == null) "Work" else "Free",
        lines.map { InviteLine(it) },
        InviteCalendarLabel("Work", FolderColor.Blue, onPick),
        fit,
        InviteAnswers(
            listOf("Accept" to "Accepted", "Maybe" to "Maybe", "Decline" to "Declined").map { (offer, done) ->
                InviteAnswerOption(if (chosen == offer) done else offer, chosen == offer) { onAnswer(offer) }
            },
        ),
    )

    private fun clock(minutes: Int) = "${minutes / 60}:${(minutes % 60).toString().padStart(2, '0')}"
}
