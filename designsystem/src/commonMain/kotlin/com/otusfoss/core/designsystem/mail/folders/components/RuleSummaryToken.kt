package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import com.otusfoss.core.designsystem.shared.controls.elements.ChipDivider
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.fadeRight
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * Conditions or actions that all apply, as one pill that only shows, styled like a
 * [Chip][com.otusfoss.core.designsystem.shared.controls.elements.Chip]: each [lines] entry is its
 * icon, a person's avatar, and its value. Entries that fit side by side sit on one line with thin
 * dividers; when they do not, they stack with hairlines between them and the pill rounds like a
 * card. A single value too long for the whole width fades at its right edge rather than ending in "…".
 */
@Composable
internal fun RuleToken(
    lines: List<RuleChipLine>,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(Sizes.chipHeight / 2)
    val avatarFirst = lines.first().let { it.icon == null && it.avatar != null }
    val between = lines.size - 1
    Layout(
        content = {
            lines.forEach { TokenPart(it) }
            repeat(between) { ChipDivider(selected = false) }
            repeat(between) { Box(Modifier.fillMaxWidth().height(Sizes.borderWidth).background(OtusColors.bgLight)) }
        },
        modifier =
            modifier
                .clip(shape)
                .background(OtusColors.bgDark)
                .border(Sizes.borderWidth, OtusColors.strokeBgDark, shape)
                .padding(
                    start = if (avatarFirst) Spacing.iconGap else ControlTokens.chipPadding,
                    end = ControlTokens.chipPadding,
                ),
    ) { measurables, constraints ->
        val parts = measurables.take(lines.size)
        val dividers = measurables.drop(lines.size).take(between).map { it.measure(Constraints()) }
        // Matches the pill row's spacing around a divider, on top of the divider's own padding.
        val gap = Spacing.iconGap.roundToPx()
        val wide = parts.map { it.maxIntrinsicWidth(constraints.maxHeight) }
        val inline = wide.sum() + dividers.sumOf { it.width + 2 * gap } <= constraints.maxWidth
        if (inline) {
            val placed = parts.mapIndexed { index, part -> part.measure(Constraints(maxWidth = wide[index])) }
            val height = placed.maxOf { it.height }
            layout(placed.sumOf { it.width } + dividers.sumOf { it.width + 2 * gap }, height) {
                placed.foldIndexed(0) { index, x, part ->
                    part.placeRelative(x, (height - part.height) / 2)
                    val divider = dividers.getOrNull(index) ?: return@foldIndexed x + part.width
                    divider.placeRelative(x + part.width + gap, (height - divider.height) / 2)
                    x + part.width + divider.width + 2 * gap
                }
            }
        } else {
            val width = constraints.maxWidth
            val placed = parts.map { it.measure(Constraints(maxWidth = width)) }
            val rules =
                measurables.drop(lines.size + between).map {
                    it.measure(Constraints.fixed(width, Sizes.borderWidth.roundToPx()))
                }
            layout(width, placed.sumOf { it.height } + rules.sumOf { it.height }) {
                placed.foldIndexed(0) { index, y, part ->
                    part.placeRelative(0, y)
                    val rule = rules.getOrNull(index) ?: return@foldIndexed y + part.height
                    rule.placeRelative(0, y + part.height)
                    y + part.height + rule.height
                }
            }
        }
    }
}

/** One entry of a [RuleToken]: the grey icon, read out as the line's label, the avatar, and the value. */
@Composable
private fun TokenPart(line: RuleChipLine) {
    Row(
        Modifier.heightIn(min = Sizes.chipHeight),
        horizontalArrangement = Arrangement.spacedBy(Spacing.iconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        line.icon?.let { icon ->
            Box(Modifier.semantics { contentDescription = line.label }) {
                CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
                    Symbol(icon, size = ControlTokens.chipIconSize)
                }
            }
        }
        line.avatar?.let { PersonAvatar(it, ControlTokens.chipAvatarSize) }
        val value = line.value.takeIf { it.segments.isNotEmpty() } ?: RuleChipValue(listOf(RuleSegment(line.label)))
        var clipped by remember(value) { mutableStateOf(false) }
        Text(
            value.annotated(),
            Modifier.weight(1f, fill = false).fadeRight(clipped),
            style = panelTextStyle(),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            onTextLayout = { clipped = it.hasVisualOverflow },
        )
    }
}
