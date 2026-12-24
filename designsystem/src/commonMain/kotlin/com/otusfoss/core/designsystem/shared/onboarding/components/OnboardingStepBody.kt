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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.elements.fadeEdges
import com.otusfoss.core.designsystem.shared.onboarding.elements.OnboardingTitle
import com.otusfoss.core.designsystem.shared.pages.components.pageSideInset
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.onboarding.OnboardingTokens

/**
 * One step inside an [OnboardingFrame]: a large [title], the scrolling [content], and the [footer]
 * with the step's button, which stays at the bottom while the content fades out above it. In a
 * window too short for both, such as a phone on its side with the keyboard up, the footer follows
 * the content and scrolls with it.
 */
@Composable
public fun ColumnScope.OnboardingStepBody(
    title: String,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(Modifier.weight(1f)) {
        val pinned = maxHeight >= OnboardingTokens.pinnedFooterFrom
        val scroll = rememberScrollState()
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .weight(1f)
                    .fadeEdges(scroll)
                    .verticalScroll(scroll)
                    .padding(top = OnboardingTokens.titleTop, bottom = PageTokens.rowGap)
                    .pageSideInset(),
                verticalArrangement = Arrangement.spacedBy(PageTokens.rowGap),
            ) {
                OnboardingTitle(title, Modifier.padding(horizontal = PageTokens.textInset))
                content()
                if (!pinned) StepFooter(PageTokens.floatInset - PageTokens.pageInset, footer)
            }
            if (pinned) StepFooter(PageTokens.floatInset, footer)
        }
    }
}

@Composable
private fun StepFooter(
    sideInset: Dp,
    footer: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = sideInset)
            .padding(top = PageTokens.rowGap, bottom = PageTokens.floatInset),
        verticalArrangement = Arrangement.spacedBy(PageTokens.rowGap),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = footer,
    )
}
