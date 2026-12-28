package com.otusfoss.core.designsystem.calendar.events.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.day.elements.ColorBar
import com.otusfoss.core.designsystem.shared.day.elements.declinedShare
import com.otusfoss.core.designsystem.shared.day.elements.drawSlantedLines
import com.otusfoss.core.designsystem.shared.day.elements.mutedBy
import com.otusfoss.core.designsystem.shared.day.elements.slantedLines
import com.otusfoss.core.designsystem.shared.day.elements.spokenAnswer
import com.otusfoss.core.designsystem.shared.rows.components.rowActions
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.toPath
import com.otusfoss.core.designsystem.theme.tokens.calendar.EventRowTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.PreviewTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.wholeLineStyle

/**
 * One event of a list, flat on its page: the [start] time over the [end] time, a bar in the
 * [color] of its [calendar], then the [title] over the [place]. A whole-day event passes the
 * words for that, such as "All day", as [start] with no [end]. A [proposed] event has a hollow
 * bar, and a [declined] one is dim, on slanted lines. Pass a `HeldRow`'s `onHold` as [onLongClick]
 * to offer actions on a held row.
 *
 * Screen readers hear the [calendar] where the bar is, and "proposed" or "declined", so none is
 * told by color or shape alone. Rows stand under each other without a gap, inside the page's side
 * inset, which lines their text up with the page's.
 */
@Composable
public fun EventRow(
    title: String,
    start: String,
    calendar: String,
    color: FolderColor,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    end: String? = null,
    place: String? = null,
    proposed: Boolean = false,
    declined: Boolean = false,
    onLongClick: (() -> Unit)? = null,
) {
    val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val spoken = "$calendar calendar".spokenAnswer(proposed, declined)
    val dimmed by declinedShare(declined)
    Row(
        modifier
            .fillMaxWidth()
            .declinedLines(color.mark) { dimmed }
            .clip(SmoothCornerShape(EventRowTokens.radius))
            .rowActions()
            .combinedClickable(role = Role.Button, onLongClick = onLongClick, onClick = onClick)
            .heightIn(min = EventRowTokens.height)
            .padding(EventRowTokens.paddingHorizontal, EventRowTokens.paddingVertical),
        horizontalArrangement = Arrangement.spacedBy(EventRowTokens.contentGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EventTimes(start, end, dimmed, Modifier.widthIn(min = EventRowTokens.timeWidth * scale))
        ColorBar(
            color,
            Modifier.height(EventRowTokens.barHeight * scale).semantics { contentDescription = spoken },
            hollow = proposed,
            declined = dimmed,
        )
        Column(Modifier.weight(1f)) {
            FadingText(
                title,
                Modifier.fillMaxWidth(),
                OtusColors.text1.mutedBy(dimmed),
                fontWeight = FontWeight.SemiBold,
                style = wholeLineStyle(TypeScale.body, EventRowTokens.titleLine),
            )
            if (place != null) {
                FadingText(
                    place,
                    Modifier.fillMaxWidth(),
                    OtusColors.text2.mutedBy(dimmed),
                    style = wholeLineStyle(TypeScale.label, EventRowTokens.detailLine),
                )
            }
        }
    }
}

/** The slanted lines behind a row that is declined by [share], within the card a held row lifts to. */
private fun Modifier.declinedLines(
    color: Color,
    share: () -> Float,
): Modifier =
    drawWithCache {
        val side = PreviewTokens.rowOverhang.toPx()
        val inset = EventRowTokens.declinedInset.toPx()
        val area =
            SmoothCornerShape(EventRowTokens.radius)
                .toPath(Rect(side, inset, size.width - side, size.height - inset), layoutDirection, this)
        val lines = slantedLines(size)
        onDrawBehind { clipPath(area) { drawSlantedLines(lines, color, share()) } }
    }

/** The [start] time over the [end]; alone, [start] is a few words that may take two lines. */
@Composable
private fun EventTimes(
    start: String,
    end: String?,
    declined: Float,
    modifier: Modifier,
) {
    Column(modifier) {
        val style = wholeLineStyle(TypeScale.label, EventRowTokens.detailLine)
        Text(start, color = OtusColors.text1.mutedBy(declined), style = style)
        if (end != null) Text(end, color = OtusColors.text3, style = style)
    }
}
