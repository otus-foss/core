package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.onboarding.OnboardingTokens

/** The [answers] a first run was given, one line each, in the last step's [OnboardingHeroBody]. */
@Composable
public fun OnboardingAnswers(answers: List<OnboardingAnswer>) {
    Column { answers.forEach { AnswerLine(it) } }
}

@Composable
private fun AnswerLine(answer: OnboardingAnswer) {
    val interactions = remember { MutableInteractionSource() }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(interactions, indication = null, role = Role.Button, onClick = answer.onOpen)
            .controlPressFeedback(interactions)
            .heightIn(min = OnboardingTokens.answerHeight)
            .padding(horizontal = OnboardingTokens.heroInset),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(answer.step, Modifier.padding(end = Spacing.l), color = OtusColors.text2)
        FadingText(answer.value, Modifier.weight(1f, fill = false), OtusColors.text1, fontWeight = FontWeight.SemiBold)
    }
}
