package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.content.InviteTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/** The [answers] side by side, in the same place while the invite is a line and once it has grown. */
@Composable
internal fun AnswerRow(answers: List<InviteAnswerOption>) {
    BoxWithConstraints(
        Modifier.padding(
            start = InviteTokens.answerInset,
            end = InviteTokens.answerInset,
            bottom = InviteTokens.answerInset,
        ),
    ) {
        val width = maxWidth / LocalDensity.current.fontScale
        val textSize = if (width < InviteTokens.answerRegularWidth) TypeScale.detail else StripTokens.buttonTextSize
        val stacked = width < InviteTokens.answerRowWidth
        FlowRow(
            Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(InviteTokens.answerGap),
            verticalArrangement = Arrangement.spacedBy(InviteTokens.answerGap),
        ) {
            answers.forEach { AnswerPill(it, textSize, if (stacked) Modifier.fillMaxWidth() else Modifier.weight(1f)) }
        }
    }
}

/** An answer as a pill, checked and in the accent color once it is the chosen one. */
@Composable
private fun AnswerPill(
    answer: InviteAnswerOption,
    textSize: TextUnit,
    modifier: Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    val color by animateColorAsState(
        if (answer.chosen) OtusColors.accentLight else OtusColors.text1,
        motionTween(MotionSpeed.Fast),
    )
    Surface(
        modifier
            .selectable(answer.chosen, interactions, indication = null, role = Role.RadioButton) { answer.onClick() }
            .controlPressFeedback(interactions),
        shape = CircleShape,
        color = OtusColors.selectedFill,
        contentColor = color,
    ) {
        Row(
            Modifier.heightIn(min = StripTokens.buttonHeight).padding(horizontal = InviteTokens.answerPadding),
            horizontalArrangement = Arrangement.spacedBy(Spacing.inlineGap, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (answer.chosen) Symbol(Res.drawable.symbol_check, size = StripTokens.buttonIconSize)
            FadingText(answer.label, Modifier, color, textSize, FontWeight.SemiBold)
        }
    }
}
