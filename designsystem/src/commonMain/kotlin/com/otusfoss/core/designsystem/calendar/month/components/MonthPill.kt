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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.otusfoss.core.dateformat.fullName
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_chevron_left
import com.otusfoss.core.designsystem.resources.symbol_chevron_right
import com.otusfoss.core.designsystem.resources.symbol_expand_more
import com.otusfoss.core.designsystem.shared.controls.elements.AnimatedText
import com.otusfoss.core.designsystem.shared.controls.elements.ButtonPill
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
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
    val name = if (yearly) "${month.year}" else "${month.month.fullName} ${month.year}"
    val tap =
        when (room.stop) {
            DateStop.Week -> "Show month"
            DateStop.Month -> "Show year"
            DateStop.Year -> "Show week"
        }
    val turn by animateFloatAsState(if (yearly) DateRoomTokens.HALF_TURN else 0f, motionTween(), label = "Chevron")
    PillSurface(modifier) {
        val interactions = remember { MutableInteractionSource() }
        Row(
            Modifier
                .weight(1f)
                .heightIn(min = DateRoomTokens.pillHeight)
                .semantics(mergeDescendants = true) { contentDescription = name }
                .clickable(interactions, null, onClickLabel = tap, role = Role.Button, onClick = room::next)
                .controlPressFeedback(interactions),
            horizontalArrangement = Arrangement.spacedBy(DateRoomTokens.pillGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PillLabel(name, month, Modifier.weight(1f, fill = false).padding(start = DateRoomTokens.pillStart))
            Box(Modifier.rotate(turn)) { Symbol(Res.drawable.symbol_expand_more) }
        }
        TodayButton(onToday)
    }
}

/**
 * The header's pill over a month on the page: the shown [month] with arrows that turn it, and
 * with [onToday], Today between them.
 */
@Composable
public fun MonthPill(
    month: YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    onToday: (() -> Unit)? = null,
) {
    PillSurface(modifier) {
        val name = "${month.month.fullName} ${month.year}"
        PillLabel(name, month, Modifier.weight(1f).padding(start = DateRoomTokens.pillStart))
        IconButton("Previous month", onPrevious, look = IconButtonLook.Bare) {
            Symbol(Res.drawable.symbol_chevron_left, mirrorInRtl = true)
        }
        TodayButton(onToday)
        IconButton("Next month", onNext, look = IconButtonLook.Bare) {
            Symbol(Res.drawable.symbol_chevron_right, mirrorInRtl = true)
        }
    }
}

/** The pill's surface, in a full touch target, clear of what follows it in the header. */
@Composable
private fun PillSurface(
    modifier: Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Box(
        modifier.fillMaxWidth().heightIn(min = Sizes.touchTarget).padding(end = Spacing.iconGap),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = DateRoomTokens.pillHeight)
                .background(OtusColors.strokeBgDark, CircleShape)
                .padding(end = DateRoomTokens.pillEnd),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/** The month's name, which rolls up for a later one and wraps rather than cut off. */
@Composable
private fun PillLabel(
    name: String,
    month: YearMonth,
    modifier: Modifier,
) {
    // The box keeps the name at the start: the rolling text centers itself in the room it is given.
    Box(modifier.padding(vertical = Spacing.xs)) {
        val order = month.year * MONTHS + month.month.ordinal
        AnimatedText(name, order, style = panelTextStyle(), textAlign = TextAlign.Start)
    }
}

@Composable
private fun RowScope.TodayButton(onToday: (() -> Unit)?) {
    AnimatedVisibility(
        onToday != null,
        enter = fadeIn(motionTween()) + expandHorizontally(motionTween()),
        exit = fadeOut(motionTween()) + shrinkHorizontally(motionTween()),
    ) {
        // A tap while it fades out finds no action left, which is right.
        ButtonPill(
            "Today",
            { onToday?.invoke() },
            Modifier.widthIn(min = DateRoomTokens.todayWidth),
            description = "Show today",
            fill = OtusColors.bgDark,
        )
    }
}

private const val MONTHS = 12
