package com.otusfoss.core.designsystem.shared.onboarding.elements

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.theme.tokens.onboarding.OnboardingTokens

/** The large title of a first-run step, a heading for screen readers. */
@Composable
internal fun OnboardingTitle(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        title,
        modifier.semantics { heading() },
        fontSize = OnboardingTokens.titleSize,
        lineHeight = OnboardingTokens.titleLineHeight,
        fontWeight = FontWeight.SemiBold,
    )
}
