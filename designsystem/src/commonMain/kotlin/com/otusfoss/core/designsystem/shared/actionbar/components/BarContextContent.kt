package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.textEnterSpec
import com.otusfoss.core.designsystem.shared.controls.elements.textExitSpec
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * What a shell shows beside its action: the [context]'s token, then the action's [title] over the
 * context's subtitle. It is silent, because the shell speaks for it.
 */
@Composable
internal fun ContextContent(
    title: String,
    context: BarContext,
    subtitleColor: Color,
    modifier: Modifier,
) {
    Row(
        modifier.clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(ActionBarTokens.tokenGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val motionScale = LocalMotionScale.current
        AnimatedContent(
            context.token,
            contentKey = { it.key },
            transitionSpec = { crossfade(motionScale) },
            label = "Bar token",
        ) { BarTokenView(it) }
        BoxWithConstraints {
            val words = BarWords(title, context.subtitle)
            val shown = context.whenTight?.takeIf { titleWidth(title) > maxWidth } ?: words
            Column {
                SwappingText(shown.title, ActionBarTokens.titleSize, FontWeight.SemiBold, LocalContentColor.current)
                SwappingText(
                    shown.subtitle,
                    ActionBarTokens.subtitleSize,
                    FontWeight.Normal,
                    subtitleColor,
                    context.keepsEnd,
                )
            }
        }
    }
}

/** How wide [text] is as the bold line of a shell. */
@Composable
internal fun titleWidth(text: String): Dp {
    val style = panelTextStyle().copy(fontSize = ActionBarTokens.titleSize, fontWeight = FontWeight.SemiBold)
    val layout = rememberTextMeasurer().measure(text, style, softWrap = false, maxLines = 1)
    return with(LocalDensity.current) { layout.size.width.toDp() }
}

/** Crossfades between texts with the [com.otusfoss.core.designsystem.shared.controls.elements.AnimatedText] timings. */
@Composable
private fun SwappingText(
    text: String,
    size: TextUnit,
    weight: FontWeight,
    color: Color,
    keepsEnd: Boolean = false,
) {
    val motionScale = LocalMotionScale.current
    AnimatedContent(text, transitionSpec = { crossfade(motionScale) }, label = "Bar text") {
        FadingText(it, Modifier, color = color, fontSize = size, fontWeight = weight, keepsEnd = keepsEnd)
    }
}

private fun AnimatedContentTransitionScope<*>.crossfade(motionScale: Float) =
    fadeIn(textEnterSpec(motionScale)) togetherWith fadeOut(textExitSpec(motionScale)) using
        SizeTransform { _, _ -> textEnterSpec(motionScale) }
