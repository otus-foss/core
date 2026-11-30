package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_block
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.RuleChipTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/** One part of a rule's conditions: a single test, or a [Group] of tests that needs any or all of them. */
public sealed interface RuleTerm {
    public data class Test(
        val line: RuleChipLine,
    ) : RuleTerm

    public data class Group(
        val lines: List<RuleChipLine>,
        val any: Boolean,
    ) : RuleTerm
}

/**
 * A saved rule explained at a glance: "If" and its [conditions] as chips joined by "and", or "or"
 * when [any], then "Then" and its [actions]. The chips look like the condition sheet's: the
 * condition's icon, a person's avatar, and the value, or the label when there is none. A group
 * sits in its own outline with its own "and" or "or". [note] says more, such as where the rule
 * runs. With [onClick], the whole summary is one button that opens the rule.
 */
@Composable
public fun RuleSummary(
    conditions: List<RuleTerm>,
    any: Boolean,
    actions: List<RuleChipLine>,
    modifier: Modifier = Modifier,
    note: String? = null,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier
            .summaryTarget(onClick)
            .padding(horizontal = SettingTokens.rowPadding, vertical = RuleChipTokens.summaryPadding),
        verticalArrangement = Arrangement.spacedBy(RuleChipTokens.summaryGap),
    ) {
        SummaryLine("If") { Joined(conditions, any) { term -> Term(term) } }
        SummaryLine("Then") { Joined(actions, any = false) { RuleToken(it) } }
        note?.let { Text(it, color = OtusColors.text3, fontSize = RuleChipTokens.labelSize) }
    }
}

/** [word] in the label column, then [content] wrapping beside it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SummaryLine(
    word: String,
    content: @Composable () -> Unit,
) {
    Row {
        Text(
            word,
            Modifier
                .width(RuleChipTokens.summaryWordWidth)
                .padding(top = RuleChipTokens.summaryWordTop),
            color = OtusColors.text2,
            fontSize = RuleChipTokens.labelSize,
            lineHeight = RuleChipTokens.labelLineHeight,
            fontWeight = FontWeight.SemiBold,
        )
        FlowRow(
            Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(Spacing.iconGap),
            verticalArrangement = Arrangement.spacedBy(Spacing.iconGap),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) { content() }
    }
}

/** Each of [items], with a dim "and" or "or" between them. */
@Composable
private fun <T> Joined(
    items: List<T>,
    any: Boolean,
    item: @Composable (T) -> Unit,
) {
    items.forEachIndexed { index, it ->
        if (index > 0) Text(if (any) "or" else "and", color = OtusColors.text3, style = panelTextStyle())
        item(it)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Term(term: RuleTerm) {
    when (term) {
        is RuleTerm.Test -> {
            RuleToken(term.line)
        }

        is RuleTerm.Group -> {
            FlowRow(
                Modifier
                    .border(
                        Sizes.borderWidth,
                        OtusColors.bgLight,
                        RoundedCornerShape(RuleChipTokens.summaryGroupRadius),
                    ).padding(RuleChipTokens.summaryGroupInset),
                horizontalArrangement = Arrangement.spacedBy(Spacing.iconGap),
                verticalArrangement = Arrangement.spacedBy(Spacing.iconGap),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) { Joined(term.lines, term.any) { RuleToken(it) } }
        }
    }
}

/** One condition or action as a pill that only shows, styled like a [Chip][com.otusfoss.core.designsystem.shared.controls.elements.Chip]. */
@Composable
private fun RuleToken(line: RuleChipLine) {
    Row(
        Modifier
            .heightIn(min = Sizes.chipHeight)
            .clip(CircleShape)
            .background(OtusColors.bgDark)
            .border(Sizes.borderWidth, OtusColors.strokeBgDark, CircleShape)
            .padding(horizontal = ControlTokens.chipPadding),
        horizontalArrangement = Arrangement.spacedBy(Spacing.iconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
            line.icon?.let { TokenIcon(it, line.label) }
            if (line.negated) TokenIcon(Res.drawable.symbol_block, NOT)
        }
        line.avatar?.let { PersonAvatar(it, ControlTokens.chipAvatarSize) }
        Text(
            (
                line.value.takeIf { it.segments.isNotEmpty() } ?: RuleChipValue(
                    listOf(RuleSegment(line.label)),
                )
            ).annotated(),
            Modifier.widthIn(max = ControlTokens.chipNameMaxWidth),
            style = panelTextStyle(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** A chip's grey [icon], read out as [spoken]. */
@Composable
private fun TokenIcon(
    icon: DrawableResource,
    spoken: String,
) {
    Box(Modifier.semantics { contentDescription = spoken }) { Symbol(icon, size = ControlTokens.chipIconSize) }
}

/** The whole summary as one button with the rows' press feedback, or one element screen readers read whole. */
@Composable
private fun Modifier.summaryTarget(onClick: (() -> Unit)?): Modifier {
    if (onClick == null) return semantics(mergeDescendants = true) {}
    val interactions = remember { MutableInteractionSource() }
    return clickable(interactions, indication = null, role = Role.Button, onClick = onClick)
        .controlPressFeedback(interactions, SmoothCornerShape(SheetTokens.rowRadius))
}
