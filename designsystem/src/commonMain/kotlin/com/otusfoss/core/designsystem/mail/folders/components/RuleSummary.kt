package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.rows.components.topHairline
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.RuleChipTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/**
 * A saved rule explained at a glance: its [conditions] as non-interactive pills, those that all
 * have to match sharing one pill and the rest joined by "or", then its [actions] in one pill
 * under them, their own icons saying what happens. A group sits beside a thin vertical
 * guide so its scope stays clear without nested outlines. [note] appears only when set, such as
 * when a rule runs on the phone. A hairline separates stacked rules, and with [onClick] the whole
 * summary is one button that opens the rule.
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
    var first by remember { mutableStateOf(false) }
    Column(
        modifier
            .summaryTarget(onClick)
            .fillMaxWidth()
            .onPlaced { first = it.positionInParent().y < 1f }
            .topHairline(OtusColors.bgLight, PageTokens.textInset) { !first }
            .padding(horizontal = PageTokens.textInset, vertical = RuleChipTokens.summaryPadding),
        verticalArrangement = Arrangement.spacedBy(RuleChipTokens.summarySectionGap),
    ) {
        ConditionsBlock(conditions, any)
        Column(verticalArrangement = Arrangement.spacedBy(RuleChipTokens.summaryLineGap)) {
            RuleToken(actions)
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

/**
 * Conditions that all have to match share one pill, so only "or" stands between pills. An "any"
 * group stacks under the rest beside a thin guide, so the outer "and" never floats beside it.
 */
@Composable
private fun ConditionsBlock(
    conditions: List<RuleTerm>,
    any: Boolean,
) {
    val pills = conditions.map { it.pill() }.let { if (any) it else it.joinedAll() }
    if (pills.none { it.any }) {
        JoinedFlow(pills.map { it.lines }, any)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(RuleChipTokens.summaryLineGap)) {
        pills.forEachIndexed { index, pill ->
            if (pill.any) {
                if (index > 0) JoinWord(any)
                JoinedFlow(
                    pill.lines.map(::listOf),
                    any = true,
                    Modifier.groupRail().padding(start = RuleChipTokens.summaryGroupInset),
                )
            } else {
                JoinedFlow(listOf(pill.lines), any, joinFirst = index > 0)
            }
        }
    }
}

/** What one term shows as: a pill of tests that all apply, or an "any" group whose tests each get a pill. */
private class Pill(
    val lines: List<RuleChipLine>,
    val any: Boolean,
)

private fun RuleTerm.pill(): Pill =
    when (this) {
        is RuleTerm.Test -> Pill(listOf(line), any = false)
        is RuleTerm.Group -> Pill(lines, any)
    }

/** Merges each run of pills that all apply into one, keeping "any" groups where they are. */
private fun List<Pill>.joinedAll(): List<Pill> =
    fold(emptyList()) { merged, pill ->
        val last = merged.lastOrNull()
        if (last != null && !last.any &&
            !pill.any
        ) {
            merged.dropLast(1) + Pill(last.lines + pill.lines, any = false)
        } else {
            merged + pill
        }
    }

/**
 * Emits [pills] in a wrapping row with "and" or "or" paired before each pill after the first, so a
 * connector never strands at the end of a wrapped line and keeps equal room on both sides inline.
 * With [joinFirst], the first pill gets one too, for a pill that follows a group.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JoinedFlow(
    pills: List<List<RuleChipLine>>,
    any: Boolean,
    modifier: Modifier = Modifier,
    joinFirst: Boolean = false,
) {
    FlowRow(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(RuleChipTokens.summaryJoinGap),
        verticalArrangement = Arrangement.spacedBy(RuleChipTokens.summaryLineGap),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        pills.forEachIndexed { index, lines -> JoinedToken(lines, any, showJoin = joinFirst || index > 0) }
    }
}

@Composable
private fun JoinedToken(
    lines: List<RuleChipLine>,
    any: Boolean,
    showJoin: Boolean,
) {
    if (!showJoin) {
        RuleToken(lines)
        return
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(RuleChipTokens.summaryJoinGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        JoinWord(any)
        RuleToken(lines, Modifier.weight(1f, fill = false))
    }
}

@Composable
private fun JoinWord(any: Boolean) {
    Text(
        if (any) "or" else "and",
        color = OtusColors.text3,
        fontSize = TypeScale.label,
        lineHeight = RuleChipTokens.compactValueLineHeight,
    )
}

/** A thin rounded bar along the leading edge of a grouped set of conditions. */
@Composable
private fun Modifier.groupRail(): Modifier {
    val color = OtusColors.text3.copy(alpha = RuleChipTokens.SUMMARY_GROUP_RAIL_ALPHA)
    return drawBehind {
        val width = RuleChipTokens.summaryGroupRail.toPx()
        val x = if (layoutDirection == LayoutDirection.Rtl) size.width - width / 2 else width / 2
        val inset = RuleChipTokens.summaryGroupRailInset.toPx()
        drawLine(color, Offset(x, inset), Offset(x, size.height - inset), strokeWidth = width, cap = StrokeCap.Round)
    }
}

/** The whole summary as one button with the rows' press feedback, or one element screen readers read whole. */
@Composable
private fun Modifier.summaryTarget(onClick: (() -> Unit)?): Modifier {
    if (onClick == null) return semantics(mergeDescendants = true) {}
    val interactions = remember { MutableInteractionSource() }
    return clickable(interactions, indication = null, role = Role.Button, onClick = onClick)
        .controlPressFeedback(interactions, SmoothCornerShape(SheetTokens.rowRadius))
}
