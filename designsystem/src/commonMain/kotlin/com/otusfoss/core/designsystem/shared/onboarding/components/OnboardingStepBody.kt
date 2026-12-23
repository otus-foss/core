package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.onboarding.OnboardingTokens

/**
 * One step inside an [OnboardingFrame]: a large [title], the scrolling [content], and the [footer]
 * with the step's button, which stays at the bottom. In a window too short for both, such as a phone
 * on its side with the keyboard up, the footer follows the content and scrolls with it.
 */
@Composable
public fun ColumnScope.OnboardingStepBody(
    title: String,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(Modifier.weight(1f)) {
        val pinned = maxHeight >= OnboardingTokens.pinnedFooterFrom
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = PageTokens.rowGap),
                verticalArrangement = Arrangement.spacedBy(PageTokens.rowGap),
            ) {
                StepTitle(title)
                content()
                if (!pinned) StepFooter(footer)
            }
            if (pinned) StepFooter(footer)
        }
    }
}

@Composable
private fun StepFooter(footer: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = PageTokens.rowGap),
        verticalArrangement = Arrangement.spacedBy(PageTokens.rowGap),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = footer,
    )
}

/** The step's title, inset like free-standing page text. */
@Composable
private fun StepTitle(title: String) {
    Text(
        title,
        Modifier
            .padding(horizontal = PageTokens.textInset)
            .padding(bottom = PageTokens.rowGap)
            .semantics { heading() },
        fontSize = OnboardingTokens.stepTitleSize,
        lineHeight = OnboardingTokens.stepTitleLineHeight,
        fontWeight = FontWeight.SemiBold,
    )
}
