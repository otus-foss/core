package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.content.InviteTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/** The bottom row of an invite card, in the same place folded and open, or its bottom inset without one. */
@Composable
internal fun InviteFooterRow(footer: InviteFooter?) {
    when (footer) {
        null -> Spacer(Modifier.height(InviteTokens.textTop))
        is InviteAnswers -> AnswerRow(footer.answers)
        is InviteStep -> StepRow(footer)
    }
}

@Composable
private fun AnswerRow(answers: List<InviteAnswerOption>) {
    BoxWithConstraints(Modifier.padding(horizontal = InviteTokens.answerInset, vertical = Spacing.s)) {
        val width = maxWidth / LocalDensity.current.fontScale
        val textSize = if (width < InviteTokens.answerRegularWidth) TypeScale.detail else StripTokens.buttonTextSize
        val stacked = width < InviteTokens.answerRowWidth
        FlowRow(
            Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(InviteTokens.answerGap),
        ) {
            answers.forEach { AnswerPill(it, textSize, if (stacked) Modifier.fillMaxWidth() else Modifier.weight(1f)) }
        }
    }
}

/** An answer as an outlined pill, filled and checked once it is the chosen one. */
@Composable
private fun AnswerPill(
    answer: InviteAnswerOption,
    textSize: TextUnit,
    modifier: Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    val fill by animateColorAsState(
        if (answer.chosen) OtusColors.selectedFill else OtusColors.bgRegular,
        motionTween(MotionSpeed.Fast),
    )
    Box(
        modifier
            .heightIn(min = Sizes.touchTarget)
            .selectable(answer.chosen, interactions, indication = null, role = Role.RadioButton) { answer.onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            Modifier.fillMaxWidth().controlPressFeedback(interactions),
            shape = CircleShape,
            color = fill,
            contentColor = OtusColors.text1,
            border = BorderStroke(Sizes.borderWidth, OtusColors.bgLight),
        ) {
            Row(
                Modifier.heightIn(min = StripTokens.buttonHeight).padding(horizontal = InviteTokens.answerPadding),
                horizontalArrangement = Arrangement.spacedBy(Spacing.iconGap, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (answer.chosen) Symbol(Res.drawable.symbol_check, size = StripTokens.buttonIconSize)
                FadingText(answer.label, Modifier, OtusColors.text1, textSize, FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun StepRow(step: InviteStep) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(
                start = InviteTokens.textStart,
                end = InviteTokens.answerInset,
                top = Spacing.s,
                bottom = Spacing.s,
            ),
        horizontalArrangement = Arrangement.spacedBy(StripTokens.gap, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (step.note != null) {
            Text(
                step.note,
                Modifier.weight(1f),
                color = OtusColors.text2,
                fontSize = TypeScale.label,
                style = panelTextStyle(),
            )
        }
        StripButton(
            step.action.label,
            step.action.symbol,
            StripTokens.buttonHeight,
            step.action.onClick,
            maxLabelWidth = Dp.Unspecified,
        )
    }
}
