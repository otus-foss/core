package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_filter_list
import com.otusfoss.core.designsystem.shared.controls.elements.Cut
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.controls.elements.cut
import com.otusfoss.core.designsystem.shared.controls.elements.fadeCut
import com.otusfoss.core.designsystem.shared.rows.components.topHairline
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.RuleChipTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import org.jetbrains.compose.resources.DrawableResource

/**
 * A saved rule as one card, so a list of rules reads as separate things: an "If" part with its
 * [conditions], a hairline, and a "Then" part with its [actions]. Each condition is a line that
 * reads as a sentence, such as "From [ada@example.org] or [grace@example.org]", the joining words
 * dim and each value in a small tag that fades out when it is too long. The conditions need all of
 * them, or any one when [any]. [note] goes under the actions, such as where the rule runs. With
 * [onClick], the whole card is one button that opens the rule.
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
    val shape = SmoothCornerShape(CornerTokens.surface)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(OtusColors.bgDark)
            .summaryTarget(onClick, shape)
            .strokeBorder(Sizes.borderWidth, OtusColors.strokeBgDark, shape),
    ) {
        SummaryPart(Res.drawable.symbol_filter_list, "If", if (any && conditions.size > 1) "any of these" else null) {
            conditions.forEachIndexed { index, term ->
                val join =
                    if (index == 0) {
                        null
                    } else if (any) {
                        "or"
                    } else {
                        "and"
                    }
                when (term) {
                    is RuleTerm.Test -> SummaryLine(listOf(term.line), join, any = false)
                    is RuleTerm.Group -> SummaryLine(term.lines, join, term.any)
                }
            }
        }
        SummaryPart(
            actions.firstOrNull()?.icon,
            "Then",
            null,
            Modifier.topHairline(OtusColors.bgLight, RuleChipTokens.summaryInset),
        ) {
            SummaryLine(actions, join = null, any = false)
            note?.let {
                Text(
                    it,
                    color = OtusColors.text3,
                    fontSize = TypeScale.detail,
                    lineHeight = RuleChipTokens.labelLineHeight,
                )
            }
        }
    }
}

/** One part of the card: its grey [icon], the bold [title] with a dim [aside], and [content] under them. */
@Composable
private fun SummaryPart(
    icon: DrawableResource?,
    title: String,
    aside: String?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = RuleChipTokens.summaryInset, vertical = RuleChipTokens.summaryPadding),
        horizontalArrangement = Arrangement.spacedBy(RuleChipTokens.summaryIconGap),
    ) {
        Box(Modifier.padding(top = RuleChipTokens.summaryIconTop).size(RuleChipTokens.slot)) {
            icon?.let {
                CompositionLocalProvider(
                    LocalContentColor provides OtusColors.text2,
                ) { Symbol(it, size = RuleChipTokens.slot) }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(RuleChipTokens.summaryLineGap)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RuleChipTokens.summaryWordGap),
            ) {
                Text(
                    title,
                    color = OtusColors.text1,
                    fontSize = RuleChipTokens.summaryTitleSize,
                    fontWeight = FontWeight.SemiBold,
                )
                aside?.let { Word(it, dim = true) }
            }
            content()
        }
    }
}

/**
 * [lines] as one sentence, after a dim [join] such as "and": each line's label, then its value
 * with dim words as text and the rest in a tag, joined by "or" when [any], else "and". A label
 * repeats only when it changes, lower case after the first, so "From [a] or [b]" and "Move to
 * [Receipts] and mark read" read naturally.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SummaryLine(
    lines: List<RuleChipLine>,
    join: String?,
    any: Boolean,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(RuleChipTokens.summaryWordGap),
        verticalArrangement = Arrangement.spacedBy(RuleChipTokens.summaryWordGap),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        join?.let { Word(it, dim = true) }
        lines.forEachIndexed { index, line ->
            if (index > 0) Word(if (any) "or" else "and", dim = true)
            val label = line.label.takeUnless { index > 0 && lines[index - 1].label == it }
            val lower = join != null || index > 0
            LineWords(if (lower) label?.replaceFirstChar(Char::lowercaseChar) else label, line.value)
        }
    }
}

/** One line's [label], unless it is null, then [value] with its dim words as text and the rest in tags. */
@Composable
internal fun LineWords(
    label: String?,
    value: RuleChipValue,
) {
    label?.let { Word(it, dim = false) }
    value.segments
        .fold(emptyList<List<RuleSegment>>()) { runs, segment ->
            val last = runs.lastOrNull()
            if (last != null &&
                (last.first().style == RuleSegmentStyle.Dim) == (segment.style == RuleSegmentStyle.Dim)
            ) {
                runs.dropLast(1) + listOf(last + segment)
            } else {
                runs + listOf(listOf(segment))
            }
        }.forEach { run ->
            if (run.first().style == RuleSegmentStyle.Dim) {
                Word(run.joinToString("") { it.text }.trim(), dim = true)
            } else {
                ValueTag(RuleChipValue(run))
            }
        }
}

@Composable
private fun Word(
    text: String,
    dim: Boolean,
) {
    Text(
        text,
        color = if (dim) OtusColors.text3 else OtusColors.text1,
        fontSize = TypeScale.label,
        lineHeight = RuleChipTokens.summaryLineHeight,
    )
}

/** A value in a small grey tag, fading at its right edge instead of ending in "…" when it is too long. */
@Composable
private fun ValueTag(value: RuleChipValue) {
    var cut by remember(value) { mutableStateOf<Cut?>(null) }
    Text(
        value.annotated(),
        Modifier
            .clip(SmoothCornerShape(CornerTokens.small))
            .background(OtusColors.bgLight)
            .padding(horizontal = RuleChipTokens.summaryTagPadding, vertical = RuleChipTokens.summaryTagPaddingVertical)
            .fadeCut(cut),
        color = OtusColors.text1,
        fontSize = TypeScale.label,
        lineHeight = RuleChipTokens.summaryTagLineHeight,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        onTextLayout = { cut = it.cut() },
    )
}

/** The whole card as one button with the rows' press feedback, or one element screen readers read whole. */
@Composable
private fun Modifier.summaryTarget(
    onClick: (() -> Unit)?,
    shape: SmoothCornerShape,
): Modifier {
    if (onClick == null) return semantics(mergeDescendants = true) {}
    val interactions = remember { MutableInteractionSource() }
    return clickable(interactions, indication = null, role = Role.Button, onClick = onClick)
        .controlPressFeedback(interactions, shape)
}
