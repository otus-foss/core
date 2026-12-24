package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.onboarding.OnboardingTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/**
 * A preset's [marks] side by side. A narrow card or large text gives them more than one row, so
 * that the words of two neighbors never touch.
 */
@Composable
internal fun PresetMarks(
    marks: List<PresetMark>,
    modifier: Modifier = Modifier,
) {
    val words = marks.map { wordsWidth(it) }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val perRow = marksPerRow(words, maxWidth)
        Column(verticalArrangement = Arrangement.spacedBy(OnboardingTokens.presetGap)) {
            marks.chunked(perRow).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { Mark(it, Modifier.weight(1f)) }
                    repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** The most marks to a row of [width] whose [words] stay apart: all of them, or half as many until they do. */
internal fun marksPerRow(
    words: List<Dp>,
    width: Dp,
): Int =
    generateSequence(words.size) { (it + 1) / 2 }.first { perRow ->
        val slot = width / perRow
        perRow == 1 ||
            words.chunked(perRow).all { row -> row.zipWithNext().all { (a, b) -> (a + b) / 2 + Spacing.xs <= slot } }
    }

/** How wide the longer of the [mark]'s two words is. */
@Composable
private fun wordsWidth(mark: PresetMark): Dp {
    val measurer = rememberTextMeasurer()
    val font = LocalTextStyle.current
    return with(LocalDensity.current) {
        listOf(mark.label to TypeScale.label, mark.value to TypeScale.detail)
            .maxOf { (text, size) -> measurer.measure(text, font.copy(fontSize = size), softWrap = false).size.width }
            .toDp()
    }
}

/**
 * The mark's icon in a circle, struck through from corner to corner while off,
 * over its label and the value the preset gives it.
 */
@Composable
private fun Mark(
    mark: PresetMark,
    modifier: Modifier,
) {
    Column(
        modifier.clearAndSetSemantics { contentDescription = "${mark.label}: ${mark.value}" },
        verticalArrangement = Arrangement.spacedBy(OnboardingTokens.markGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MarkIcon(mark)
        Column(
            // A long value, such as a search engine's name, reaches a little into the room beside it.
            Modifier.wrapContentWidth(unbounded = true),
            verticalArrangement = Arrangement.spacedBy(OnboardingTokens.markLineGap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MarkText(mark.label, OtusColors.text1, TypeScale.label)
            MarkText(mark.value, OtusColors.text2, TypeScale.detail)
        }
    }
}

@Composable
private fun MarkText(
    text: String,
    color: Color,
    size: TextUnit,
) {
    Text(
        text,
        color = color,
        fontSize = size,
        lineHeight = SettingTokens.descriptionLineHeight,
        softWrap = false,
        maxLines = 1,
    )
}

@Composable
private fun MarkIcon(mark: PresetMark) {
    val ink = OtusColors.text1
    val faint = ink.copy(alpha = OnboardingTokens.MARK_OFF_ALPHA)
    Box(
        Modifier
            .size(OnboardingTokens.markSize)
            .background(OtusColors.bgLight, CircleShape)
            .drawWithContent {
                drawContent()
                if (!mark.on) {
                    val inset = OnboardingTokens.markStrikeInset.toPx()
                    drawLine(
                        ink,
                        Offset(inset, inset),
                        Offset(size.width - inset, size.height - inset),
                        OnboardingTokens.markStrike.toPx(),
                        StrokeCap.Round,
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides if (mark.on) ink else faint) {
            Symbol(mark.icon, size = OnboardingTokens.markIcon)
        }
    }
}
