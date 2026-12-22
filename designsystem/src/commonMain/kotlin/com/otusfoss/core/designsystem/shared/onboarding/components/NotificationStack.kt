package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.onboarding.OnboardingTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import org.jetbrains.compose.resources.DrawableResource

/** How many empty notifications lie under the front one. */
private const val CARDS_BEHIND = 2

/**
 * A picture of the app's notifications for a first run: one with [icon], [title], and [text], on a
 * stack of empty ones. It is only an example, so screen readers skip it.
 */
@Composable
public fun NotificationStack(
    icon: DrawableResource,
    title: String,
    text: String,
    modifier: Modifier = Modifier,
) {
    val shape = SmoothCornerShape(SheetTokens.radius)
    Box(
        modifier
            .fillMaxWidth()
            .clearAndSetSemantics {}
            .background(OtusColors.bgDark, shape)
            .strokeBorder(Sizes.borderWidth, OtusColors.strokeBgDark, shape)
            .padding(horizontal = OnboardingTokens.stackPadding, vertical = OnboardingTokens.stackRoom)
            // The cards behind hang out below the front one, and the stack is centered as a whole.
            .padding(bottom = OnboardingTokens.stackStep * CARDS_BEHIND),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier
                .widthIn(max = OnboardingTokens.stackMaxWidth)
                .fillMaxWidth()
                .cardsBehind(shape)
                .background(OtusColors.bgLight, shape)
                .padding(OnboardingTokens.cardPadding),
            horizontalArrangement = Arrangement.spacedBy(Spacing.l),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NotificationIcon(icon)
            Column {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(text, color = OtusColors.text2, fontSize = TypeScale.label)
            }
        }
    }
}

/** The app's [icon] in a circle of the accent, as Android shows it. */
@Composable
private fun NotificationIcon(icon: DrawableResource) {
    Box(
        Modifier.size(OnboardingTokens.stackIcon).background(OtusColors.accentDark, CircleShape),
        contentAlignment = Alignment.Center,
    ) { Symbol(icon) }
}

/** Draws the empty cards from the back to the front, each narrower, lower, and fainter than the one before it. */
private fun Modifier.cardsBehind(shape: Shape): Modifier =
    drawBehind {
        for (depth in CARDS_BEHIND downTo 1) {
            val inset = OnboardingTokens.stackInset.toPx() * depth
            val card = shape.createOutline(Size(size.width - 2 * inset, size.height), layoutDirection, this)
            val fill = lerp(OtusColors.bgLight, OtusColors.bgDark, OnboardingTokens.STACK_FADE * depth / CARDS_BEHIND)
            translate(inset, OnboardingTokens.stackStep.toPx() * depth) {
                drawOutline(card, fill)
                drawOutline(card, OtusColors.bgDark, style = Stroke(Sizes.borderWidth.toPx()))
            }
        }
    }
