package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import com.otusfoss.core.designsystem.shared.controls.components.StripChevron
import com.otusfoss.core.designsystem.shared.pages.elements.PageDots
import com.otusfoss.core.designsystem.shared.pages.elements.TurnProgress
import com.otusfoss.core.designsystem.shared.people.components.NamedAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.shared.rows.components.StripCard
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * The thread strip above the read view's action bar: the [heading], the avatar of the page's
 * sender with a title such as "Latest" or the sender's name, and under it [PageDots] for the page
 * at [current] of [count] with the [detail], such as "5/6 · 10 Oct". [trailing] holds short folder
 * hints before the chevron. The dots and [detail] always show in full; [trailing] gets the width
 * they leave, and the title gives way to both. A `FirstFit` lets it shorten itself. The whole strip
 * is one button that runs [onClick], usually to grow it into a [ThreadList]; screen readers hear
 * "<title>, message x of n, <detail>".
 */
@Composable
internal fun PositionStrip(
    heading: NamedAvatar,
    count: Int,
    current: Int,
    detail: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val position = StripPosition(count, current, detail)
    PositionCard(position.spoken(heading), onClick, modifier) {
        PositionInfo(heading, position, Modifier.weight(1f), trailing)
    }
}

/**
 * The same strip, which screen readers hear as [description] when it is not null. The caller
 * then names what [trailing] shows too, such as the sender, the date, and the folders.
 */
@Composable
internal fun PositionStrip(
    heading: NamedAvatar,
    count: Int,
    current: Int,
    detail: String,
    onClick: () -> Unit,
    description: String?,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val position = StripPosition(count, current, detail)
    PositionCard(description ?: position.spoken(heading), onClick, Modifier) {
        PositionInfo(heading, position, Modifier.weight(1f), trailing)
    }
}

/** Where the page sits, as a [PositionStrip] shows it. */
internal class StripPosition(
    val count: Int,
    val current: Int,
    val detail: String,
    val turn: TurnProgress? = null,
) {
    /** What screen readers hear without a description of the caller's: "<title>, message x of n, <detail>". */
    fun spoken(heading: NamedAvatar): String = "${heading.name}, message ${current + 1} of $count, $detail"
}

/** The strip's card: one button that runs [onClick], heard as [spoken], with [content] before the chevron. */
@Composable
internal fun PositionCard(
    spoken: String,
    onClick: () -> Unit,
    modifier: Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    StripCard(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = StripTokens.height)
                .clickable(role = Role.Button, onClick = onClick)
                .clearAndSetSemantics {
                    contentDescription = spoken
                    role = Role.Button
                    onClick {
                        onClick()
                        true
                    }
                }.padding(start = StripTokens.start, end = StripTokens.chevronEnd),
            horizontalArrangement = Arrangement.spacedBy(StripTokens.gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            content()
            StripChevron(up = true)
        }
    }
}

/** The sender's avatar, then the title over the dots and detail, beside [trailing]. */
@Composable
internal fun PositionInfo(
    heading: NamedAvatar,
    position: StripPosition,
    modifier: Modifier,
    trailing: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(StripTokens.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PersonAvatar(heading.avatar, ReadTokens.stripAvatarSize)
        PositionText(heading.name, position, Modifier.weight(1f), trailing)
    }
}

/**
 * The strip's title over its dots and detail, beside the [trailing] slot. The dots line takes
 * its full width first, the slot gets what is left, and the title shares the line's width.
 */
@Composable
private fun PositionText(
    title: String,
    position: StripPosition,
    modifier: Modifier,
    trailing: @Composable RowScope.() -> Unit,
) {
    Layout(
        listOf(
            { StripTitle(title) },
            { DotsLine(position) },
            {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(StripTokens.glyphGap),
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailing,
                )
            },
        ),
        modifier,
    ) { (titles, lines, slots), constraints ->
        val width = constraints.maxWidth
        val gap = StripTokens.gap.roundToPx()
        val line = lines.single().measure(Constraints(maxWidth = width))
        val slot = slots.single().measure(Constraints(maxWidth = (width - line.width - gap).coerceAtLeast(0)))
        val textWidth = if (slot.width == 0) width else width - slot.width - gap
        val heading = titles.single().measure(Constraints(maxWidth = textWidth.coerceAtLeast(0)))
        val height = maxOf(heading.height + line.height, slot.height, constraints.minHeight)
        layout(width, height) {
            val top = (height - heading.height - line.height) / 2
            heading.placeRelative(0, top)
            line.placeRelative(0, top + heading.height)
            slot.placeRelative(width - slot.width, (height - slot.height) / 2)
        }
    }
}

@Composable
private fun StripTitle(title: String) {
    Text(
        title,
        style = panelTextStyle(),
        fontSize = StripTokens.titleSize,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** [PageDots] for the page, then its detail, which never wraps. */
@Composable
private fun DotsLine(position: StripPosition) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(ReadTokens.dotsGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PageDots(position.count, position.current, turn = position.turn)
        Text(
            position.detail,
            style = panelTextStyle(),
            color = OtusColors.text3,
            fontSize = ReadTokens.detailSize,
            maxLines = 1,
            softWrap = false,
        )
    }
}
