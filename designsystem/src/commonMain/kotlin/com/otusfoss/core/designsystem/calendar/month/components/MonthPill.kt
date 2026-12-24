package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.dateformat.fullName
import com.otusfoss.core.dateformat.shortName
import com.otusfoss.core.designsystem.calendar.month.elements.monthNumber
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_chevron_left
import com.otusfoss.core.designsystem.resources.symbol_chevron_right
import com.otusfoss.core.designsystem.resources.symbol_expand_more
import com.otusfoss.core.designsystem.shared.controls.elements.AnimatedText
import com.otusfoss.core.designsystem.shared.controls.elements.ChipFrame
import com.otusfoss.core.designsystem.shared.controls.elements.FittingText
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import kotlinx.datetime.YearMonth

/**
 * The header's pill over a [DateRoom]: the shown [month], or only its year while the year shows,
 * with a chevron. A tap goes on to the room's next stop. With [onToday], Today stands at the end
 * and fades in and out as it comes and goes.
 */
@Composable
public fun MonthPill(
    month: YearMonth,
    room: DateRoomState,
    modifier: Modifier = Modifier,
    onToday: (() -> Unit)? = null,
) {
    val yearly = room.stop == DateStop.Year
    val name = if (yearly) "${month.year}" else month.fullName
    val turn by animateFloatAsState(if (yearly) DateRoomTokens.HALF_TURN else 0f, motionTween(), label = "Chevron")
    PillSurface(modifier, onToday) { space ->
        val interactions = remember { MutableInteractionSource() }
        val label = if (yearly) name else month.nameWithin(space - DateRoomTokens.pillGap - DateRoomTokens.pillChevron)
        Row(
            Modifier
                .weight(1f)
                .heightIn(min = Sizes.touchTarget)
                .semantics(mergeDescendants = true) { contentDescription = name }
                .clickable(
                    interactions,
                    null,
                    onClickLabel = room.following.showLabel,
                    role = Role.Button,
                    onClick = room::next,
                ).controlPressFeedback(interactions),
            horizontalArrangement = Arrangement.spacedBy(DateRoomTokens.pillGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PillLabel(label, month, Modifier.weight(1f, fill = false))
            CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
                Box(
                    Modifier.rotate(turn),
                ) { Symbol(Res.drawable.symbol_expand_more, size = DateRoomTokens.pillChevron) }
            }
        }
        TodayButton(onToday)
    }
}

/** What a screen reader hears that the pill does. */
private val DateStop.showLabel: String get() = "Show ${name.lowercase()}"

/**
 * The header's pill over a page that always shows its [month]: its name with arrows that turn it, and
 * with [onToday], Today between them. A screen reader opens and closes the month's [room] on the name.
 */
@Composable
public fun MonthPill(
    month: YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    onToday: (() -> Unit)? = null,
    room: DateRoomState? = null,
) {
    PillSurface(modifier, onToday) { space ->
        val described =
            Modifier.semantics(mergeDescendants = true) {
                contentDescription = month.fullName
                if (room != null) opensOn(room)
            }
        PillLabel(month.nameWithin(space - Sizes.touchTarget * 2), month, described.weight(1f))
        IconButton("Previous month", onPrevious, look = IconButtonLook.Bare) {
            Symbol(Res.drawable.symbol_chevron_left, mirrorInRtl = true, size = DateRoomTokens.pillArrow)
        }
        TodayButton(onToday)
        IconButton("Next month", onNext, look = IconButtonLook.Bare) {
            Symbol(Res.drawable.symbol_chevron_right, mirrorInRtl = true, size = DateRoomTokens.pillArrow)
        }
    }
}

/** The actions that stand in for a drag on the panel of [room], as far as it opens. */
private fun SemanticsPropertyReceiver.opensOn(room: DateRoomState) {
    if (!room.opens) return
    val toggle = {
        room.next()
        true
    }
    val label = room.following.showLabel
    if (room.stop == DateStop.Events) collapse(label, toggle) else expand(label, toggle)
}

/**
 * The pill's surface, clear of what follows it in the header. The tap targets in it reach a little
 * past it, so they are a full touch target high and don't stretch it. [content] gets the width it
 * has beside Today, which counts in full as soon as it starts to fade in, so the month's
 * name changes only once.
 */
@Composable
private fun PillSurface(
    modifier: Modifier,
    onToday: (() -> Unit)?,
    content: @Composable RowScope.(space: Dp) -> Unit,
) {
    BoxWithConstraints(
        modifier.fillMaxWidth().heightIn(min = Sizes.touchTarget).padding(end = Spacing.iconGap),
        contentAlignment = Alignment.CenterStart,
    ) {
        val today = if (onToday == null) 0.dp else DateRoomTokens.todayWidth
        val space = maxWidth - DateRoomTokens.pillStart - DateRoomTokens.pillEnd - today
        Box(
            Modifier
                .matchParentSize()
                .padding(vertical = DateRoomTokens.pillOverhang)
                .background(OtusColors.bgLight, CircleShape),
        )
        Row(
            Modifier.fillMaxWidth().padding(end = DateRoomTokens.pillEnd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalOnSelectedFill provides true) { content(space) }
        }
    }
}

private val YearMonth.fullName: String get() = "${month.fullName} $year"

/** The month's full name, or a short one such as "Oct 2026" where the full one is wider than [space]. */
@Composable
private fun YearMonth.nameWithin(space: Dp): String {
    val text = rememberTextMeasurer().measure(fullName, pillLabelStyle(), softWrap = false, maxLines = 1)
    val fits = text.size.width <= with(LocalDensity.current) { space.roundToPx() }
    return if (fits) fullName else "${month.shortName} $year"
}

/** The month's name, which rolls up for a later one. */
@Composable
private fun PillLabel(
    name: String,
    month: YearMonth,
    modifier: Modifier,
) {
    Box(modifier.padding(start = DateRoomTokens.pillStart)) {
        AnimatedText(name, month.monthNumber, style = pillLabelStyle(), textAlign = TextAlign.Start)
    }
}

@Composable
private fun pillLabelStyle() = panelTextStyle().copy(fontWeight = FontWeight.SemiBold)

/** Today at its drawn width, so it leaves the month's name its room at large text too. */
@Composable
private fun RowScope.TodayButton(onToday: (() -> Unit)?) {
    AnimatedVisibility(
        onToday != null,
        enter = fadeIn(motionTween()) + expandHorizontally(motionTween()),
        exit = fadeOut(motionTween()) + shrinkHorizontally(motionTween()),
    ) {
        ChipFrame(
            // A tap while it fades out finds no action left, which is right.
            onClick = { onToday?.invoke() },
            modifier = Modifier.width(DateRoomTokens.todayWidth).semantics { contentDescription = "Show today" },
            selected = null,
            enabled = true,
        ) { FittingText("Today", panelTextStyle()) }
    }
}
