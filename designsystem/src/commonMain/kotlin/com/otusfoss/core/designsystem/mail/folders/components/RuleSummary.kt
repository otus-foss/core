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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.raisedSurface
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.RuleChipTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A saved rule as one card, so a list of rules reads as separate things: "If" beside its
 * [conditions], then "Then" beside its [actions]. Each condition is a line that reads as a sentence,
 * such as "From [ada@example.org] or [grace@example.org]", with each value in a box that fades out when
 * it is too long. The conditions need all of them, or any one when [any]. [note] goes under the
 * actions, such as where the rule runs. With [onClick], the whole card is one button that opens the rule.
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
            .cardTarget(onClick, shape)
            .raisedSurface(shape)
            .padding(horizontal = RuleChipTokens.cardPadding, vertical = RuleChipTokens.cardPaddingVertical),
        verticalArrangement = Arrangement.spacedBy(RuleChipTokens.lineGap),
    ) {
        CardPart("If") {
            conditions.forEachIndexed { index, term ->
                val join = (if (any) "or" else "and").takeIf { index > 0 }
                when (term) {
                    is RuleTerm.Test -> SentenceLine(listOf(term.line), join, any = false)
                    is RuleTerm.Group -> SentenceLine(term.lines, join, term.any)
                }
            }
        }
        CardPart("Then") {
            SentenceLine(actions, join = null, any = false)
            note?.let { SmallText(it) }
        }
    }
}

/** One part of the card: its dim [title] in a column of its own, and [content] beside it. */
@Composable
private fun CardPart(
    title: String,
    content: @Composable () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(RuleChipTokens.wordGap)) {
        Box(
            Modifier.widthIn(min = RuleChipTokens.cardColumn).heightIn(min = RuleChipTokens.lineHeight),
            contentAlignment = Alignment.CenterStart,
        ) { SmallText(title) }
        Column(verticalArrangement = Arrangement.spacedBy(RuleChipTokens.lineGap)) { content() }
    }
}

@Composable
private fun SmallText(text: String) =
    Text(
        text,
        color = OtusColors.text2,
        fontSize = SettingTokens.descriptionSize,
        lineHeight = SettingTokens.descriptionLineHeight,
    )

/**
 * [lines] as one sentence, after a [join] such as "and": each line's words, then its value in a box,
 * joined by "or" when [any], else "and". A label repeats only when it changes, lower case after the
 * first, so "From [a] or [b]" and "Move to [Receipts] and mark read" read naturally.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceLine(
    lines: List<RuleChipLine>,
    join: String?,
    any: Boolean,
) {
    val parts =
        lines.flatMapIndexed { index, line ->
            val word =
                if (index == 0) {
                    join
                } else if (any) {
                    "or"
                } else {
                    "and"
                }
            val label = line.label.takeUnless { index > 0 && lines[index - 1].label == it }
            line.parts(listOfNotNull(word, if (word == null) label else label?.replaceFirstChar(Char::lowercaseChar)))
        }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(RuleChipTokens.wordGap),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) { parts.forEach { if (it.boxed) ValueBox(it) else Words(it) } }
}

/** Words of a rule's sentence that stand together, or a value [boxed] in a fill of its own. */
private class SentencePart(
    val value: RuleChipValue,
    val boxed: Boolean,
)

/** [words] and this line's value, with every run of dim words joined to the words before it. */
private fun RuleChipLine.parts(words: List<String>): List<SentencePart> {
    val start = RuleSegment(words.joinToString(" "), RuleSegmentStyle.Dim)
    return (listOf(start) + value.segments)
        .fold(emptyList<List<RuleSegment>>()) { runs, segment ->
            val last = runs.lastOrNull()
            if (last != null && last.first().isWord == segment.isWord) {
                runs.dropLast(1) + listOf(last + segment)
            } else {
                runs + listOf(listOf(segment))
            }
        }.map { run -> SentencePart(RuleChipValue(run), boxed = !run.first().isWord) }
        .filter { it.value.text.isNotBlank() }
}

private val RuleSegment.isWord: Boolean get() = style == RuleSegmentStyle.Dim

@Composable
private fun Words(part: SentencePart) {
    val words =
        part.value.segments
            .map { it.text.trim() }
            .filter { it.isNotEmpty() }
    Box(Modifier.heightIn(min = RuleChipTokens.lineHeight), contentAlignment = Alignment.CenterStart) {
        Text(words.joinToString(" "), style = panelTextStyle())
    }
}

@Composable
private fun ValueBox(part: SentencePart) {
    Box(Modifier.heightIn(min = RuleChipTokens.lineHeight), contentAlignment = Alignment.CenterStart) {
        Box(
            Modifier
                .background(OtusColors.bgLight, SmoothCornerShape(CornerTokens.chip))
                .heightIn(min = RuleChipTokens.valueHeight)
                .padding(horizontal = RuleChipTokens.valuePadding),
            contentAlignment = Alignment.CenterStart,
        ) { FadingText(part.value.annotated(), Modifier, panelTextStyle()) }
    }
}

/** The whole card as one button with the rows' press feedback, or one element screen readers read whole. */
@Composable
private fun Modifier.cardTarget(
    onClick: (() -> Unit)?,
    shape: SmoothCornerShape,
): Modifier {
    if (onClick == null) return semantics(mergeDescendants = true) {}
    val interactions = remember { MutableInteractionSource() }
    return clickable(interactions, indication = null, role = Role.Button, onClick = onClick)
        .controlPressFeedback(interactions, shape)
}
