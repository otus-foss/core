package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.shared.controls.elements.crossfade
import com.otusfoss.core.designsystem.shared.controls.elements.textEnterSpec
import com.otusfoss.core.designsystem.shared.day.components.DayTimeline
import com.otusfoss.core.designsystem.shared.day.components.InviteDay
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens

/**
 * An invite as a mail's [MailItem], with the answers in a row under it, or its one step as the item's
 * button. While [open], what else the invite says and [day], the day it falls on with the invite in the
 * middle, show above it. The day scrolls where it does not fit. Tapping the item runs [onToggle].
 */
@Composable
public fun InviteItem(
    content: InviteContent,
    day: InviteDay?,
    open: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        DockCollapsible(open, Modifier.weight(1f, fill = false)) {
            Column {
                // With a day under them they line up with its hour labels, else with the title.
                InviteDetails(content, start = if (day != null) DayTokens.hourLabelStart else itemTextStart)
                if (day != null) DayTimeline(day, Modifier.weight(1f, fill = false))
            }
        }
        InviteTitle(content, open, onToggle)
        (content.footer as? InviteAnswers)?.let { AnswerRow(it.answers) }
    }
}

/** The item itself. A step's button takes the chevron's place, and the item still opens. */
@Composable
private fun InviteTitle(
    content: InviteContent,
    open: Boolean,
    onClick: () -> Unit,
) {
    val step = content.footer as? InviteStep
    MailItem(
        Res.drawable.symbol_event,
        step?.note ?: content.title,
        detail = { InviteDetail(content, open) },
        action = step?.action,
        open = open.takeIf { step == null },
        onClickLabel = if (open) "Hide the event" else "Show the event",
        onClick = onClick,
    )
}

/** The line under the title: how the invite fits into the day, or its calendar once there is nothing to say. */
@Composable
private fun InviteDetail(
    content: InviteContent,
    open: Boolean,
) {
    val motionScale = LocalMotionScale.current
    AnimatedContent(
        content,
        transitionSpec = {
            crossfade(motionScale) using SizeTransform(clip = false) { _, _ -> textEnterSpec(motionScale) }
        },
        contentAlignment = Alignment.CenterStart,
        label = "Invite detail",
        contentKey = { it.calendar?.asDetail == true },
    ) { shown ->
        shown.calendar?.takeIf { it.asDetail }?.let { CalendarLabel(it) } ?: InviteFit(shown, open)
    }
}

/** The short detail, which gives way to how the invite fits into the day while the item is [open]. */
@Composable
private fun InviteFit(
    content: InviteContent,
    open: Boolean,
) {
    val opened by animateFloatAsState(if (open) 1f else 0f, motionTween(), label = "Invite fit")
    // Without a detail to give way, how it fits takes no room before the item opens.
    val fit = content.fit?.takeIf { content.detail != null || open || opened > 0f }
    Box {
        content.detail?.let { FadingDetail(it, stays = fit == null || !open) { if (fit == null) 1f else 1f - opened } }
        fit?.let { FadingDetail(it, stays = open) { opened } }
    }
}

/** A detail at [alpha], which screen readers hear only while it [stays]. */
@Composable
private fun FadingDetail(
    text: String,
    stays: Boolean,
    alpha: () -> Float,
) = ItemText(
    text,
    (if (stays) Modifier else Modifier.clearAndSetSemantics {}).graphicsLayer { this.alpha = alpha() },
)
