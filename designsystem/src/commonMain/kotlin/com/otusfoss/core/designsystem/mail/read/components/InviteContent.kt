package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Immutable
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.FolderColor

/**
 * What an invite card says: its [title], such as "Wed 14 Oct, 14:00 to 15:30", the [lines] under
 * it, the [calendar] it belongs to, how it [fit]s into the day, and what the user can do in the
 * [footer].
 */
@Immutable
public class InviteContent(
    public val title: String,
    public val lines: List<InviteLine>,
    public val calendar: InviteCalendarLabel?,
    public val fit: InviteFit?,
    public val footer: InviteFooter?,
)

/** A `text2` line of an invite card, such as the place. [struck] crosses out a time that is off. */
@Immutable
public class InviteLine(
    public val text: String,
    public val struck: Boolean = false,
)

/** The calendar an invite goes to, by [name] and [color]. [onPick] offers others, when there are any. */
@Immutable
public class InviteCalendarLabel(
    public val name: String,
    public val color: FolderColor,
    public val onPick: (() -> Unit)?,
)

/** How an invite fits into the day, such as "Free, 30 min after Lunch", in the [color] of the event it names. */
@Immutable
public class InviteFit(
    public val text: String,
    public val color: FolderColor,
)

/** The bottom row of an invite card. */
public sealed interface InviteFooter

/** The [answers] to an invite, side by side. */
@Immutable
public class InviteAnswers(
    public val answers: List<InviteAnswerOption>,
) : InviteFooter

/** One answer, with a [label] that says whether it is [chosen], such as "Accept" and "Accepted". */
@Immutable
public class InviteAnswerOption(
    public val label: String,
    public val chosen: Boolean,
    public val onClick: () -> Unit,
)

/** One [action], such as "Remove from calendar", after an optional [note] that says why it is there. */
@Immutable
public class InviteStep(
    public val action: UiAction,
    public val note: String? = null,
) : InviteFooter
