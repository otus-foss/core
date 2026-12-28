package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_expand_less
import com.otusfoss.core.designsystem.resources.symbol_expand_more
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * The quoted part of a reply, folded under its body. A `bgLight` line runs along its start; the
 * header shows the [quote]'s person and date; without a person, the date alone. Folded, the first
 * lines of its text fade out; "Show quoted text" runs [onToggle] to unfold it while [expanded] is
 * false. A quote short enough to show whole has no fade and no toggle. Once its text shows whole,
 * the [deeper] levels it quotes follow, each under its own header and inside the one before it, one
 * step further in for every level.
 */
@Composable
public fun QuoteFold(
    quote: QuotedLevel,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    deeper: List<QuotedLevel> = emptyList(),
) {
    val text = quote.text
    var overflows by remember(text) { mutableStateOf(false) }
    Column(
        modifier
            .fillMaxWidth()
            .startBorder()
            .padding(start = ReadTokens.quoteInset)
            .animateContentSize(motionTween(MotionSpeed.Normal)),
        verticalArrangement = Arrangement.spacedBy(ReadTokens.quoteHeaderGap),
    ) {
        QuoteHeader(quote.person, quote.date, quote.fullDate, quote.onPerson)
        Text(
            text,
            if (!expanded && overflows) Modifier.fadeOut() else Modifier,
            style = panelTextStyle(),
            color = OtusColors.text2,
            lineHeight = ReadTokens.textLineHeight,
            maxLines = if (expanded) Int.MAX_VALUE else ReadTokens.QUOTE_FOLDED_LINES,
            onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow },
        )
        if (expanded || !overflows) DeeperQuote(deeper)
        if (expanded || overflows) QuoteToggle(expanded, onToggle)
    }
}

@Composable
private fun QuoteToggle(
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        Modifier
            .heightIn(min = Sizes.touchTarget)
            .clickable(role = Role.Button, onClick = onToggle),
        horizontalArrangement = Arrangement.spacedBy(Spacing.inlineGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (expanded) "Hide quoted text" else "Show quoted text",
            style = panelTextStyle(),
            color = OtusColors.text2,
            fontSize = ReadTokens.quoteLabelSize,
            fontWeight = FontWeight.Medium,
        )
        CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
            Symbol(
                if (expanded) Res.drawable.symbol_expand_less else Res.drawable.symbol_expand_more,
                size = ReadTokens.quoteToggleIcon,
            )
        }
    }
}

/** The quote's `bgLight` line along its start edge. */
@Composable
internal fun Modifier.startBorder(): Modifier {
    val color = OtusColors.bgLight
    return drawBehind {
        val half = ReadTokens.quoteBorder.toPx() / 2
        val x = if (layoutDirection == LayoutDirection.Rtl) size.width - half else half
        drawLine(color, Offset(x, 0f), Offset(x, size.height), ReadTokens.quoteBorder.toPx())
    }
}

/** Fades the content out toward its bottom edge, by masking it with a gradient. */
@Composable
private fun Modifier.fadeOut(): Modifier {
    val opaque = OtusColors.text1
    return graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
        drawContent()
        drawRect(
            Brush.verticalGradient(ReadTokens.QUOTE_FADE_START to opaque, 1f to opaque.copy(alpha = 0f)),
            blendMode = BlendMode.DstIn,
        )
    }
}

/**
 * The first of [levels] quoted inside a [QuoteFold], shown whole under its header,
 * with the levels it quotes inside it, one step further in. They fold and unfold with the quote
 * around them, never on their own. Nothing shows for no levels.
 */
@Composable
internal fun DeeperQuote(levels: List<QuotedLevel>) {
    val level = levels.firstOrNull() ?: return
    Column(
        Modifier.fillMaxWidth().startBorder().padding(start = ReadTokens.deeperQuoteInset),
        verticalArrangement = Arrangement.spacedBy(ReadTokens.quoteHeaderGap),
    ) {
        QuoteHeader(level.person, level.date, level.fullDate, level.onPerson)
        if (level.text.isNotBlank()) {
            Text(
                level.text,
                style = panelTextStyle(),
                color = OtusColors.text2,
                lineHeight = ReadTokens.textLineHeight,
            )
        }
        DeeperQuote(levels.drop(1))
    }
}
