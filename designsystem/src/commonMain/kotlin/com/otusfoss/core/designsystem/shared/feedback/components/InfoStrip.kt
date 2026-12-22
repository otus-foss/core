package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.rows.components.StripCard
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import org.jetbrains.compose.resources.DrawableResource
import kotlin.math.max

/**
 * A strip that says what a message is and offers one step, such as a newsletter's name and
 * "Mailing list · about once a week" with Unsubscribe. The same strip confirms in place after the
 * step, with new text and the next [action]. A tap anywhere outside the button runs [open], whose
 * label screen readers announce and the strip never shows. A [quiet] strip is for something that is
 * over, such as an expired code: its symbol and title step back and its subtitle comes forward.
 * Without [framed], the card, symbol and text fade away and only the button stays, in the same
 * place, until the strip is gone, and the strip takes no taps.
 */
@Composable
public fun InfoStrip(
    icon: DrawableResource,
    title: String,
    subtitle: String?,
    action: UiAction?,
    modifier: Modifier = Modifier,
    framed: Boolean = true,
    open: UiAction? = null,
    quiet: Boolean = false,
) {
    val frame by animateFloatAsState(if (framed) 1f else 0f, motionTween())
    val calm by animateFloatAsState(if (quiet) 1f else 0f, motionTween())
    val iconColor = lerp(OtusColors.text2, OtusColors.text3, calm)
    StripCard(modifier, frame) {
        StripParts(
            symbol = {
                CompositionLocalProvider(LocalContentColor provides iconColor) {
                    Box(Modifier.alpha(frame)) { Symbol(icon, size = StripTokens.iconSize) }
                }
            },
            text = {
                // Faded text keeps its room, so the button stays where it is, but screen readers skip it.
                val spoken = if (frame > 0f) Modifier else Modifier.clearAndSetSemantics {}
                StripText(title, subtitle, calm, spoken.alpha(frame))
            },
            button = {
                if (action != null) {
                    StripButton(
                        action.label,
                        action.symbol,
                        StripTokens.buttonHeight,
                        action.onClick,
                        minWidth = StripTokens.buttonMinWidth,
                        maxLabelWidth = Dp.Unspecified,
                    )
                }
            },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = StripTokens.height)
                    .opens(open.takeIf { framed })
                    .padding(start = StripTokens.start + StripTokens.gap / 2, end = StripTokens.end),
        )
    }
}

/**
 * The [symbol] and [text] with the [button] at their end. Where they do not fit, the button gets as
 * narrow as its label before the text is cut. Where the text and button share less than
 * [StripTokens.besideWidth], measured at the user's text size, the button takes a line of its own
 * instead.
 */
@Composable
private fun StripParts(
    symbol: @Composable () -> Unit,
    text: @Composable () -> Unit,
    button: @Composable () -> Unit,
    modifier: Modifier,
) {
    Layout(contents = listOf(symbol, text, button), modifier = modifier) { (symbols, texts, buttons), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val gap = StripTokens.gap.roundToPx()
        val inset = Spacing.s.roundToPx()
        val mark = symbols.single().measure(loose)
        val start = mark.width + gap
        val width = (constraints.maxWidth - start).coerceAtLeast(0)
        val words = texts.single()
        val end = buttons.singleOrNull()
        val room = width - gap - words.maxIntrinsicWidth(Constraints.Infinity)
        val least = end?.minIntrinsicWidth(Constraints.Infinity)?.coerceAtMost(width) ?: 0
        val narrow = width.toDp() / fontScale.coerceAtLeast(1f) < StripTokens.besideWidth
        val stacked = end != null && room < least && narrow
        val pill = end?.measure(loose.copy(maxWidth = if (stacked) width else room.coerceIn(least, width)))
        val taken = if (stacked || pill == null) 0 else pill.width + gap
        val placed = words.measure(loose.copy(maxWidth = (width - taken).coerceAtLeast(0)))
        val lines = placed.height + inset * 2
        val content = if (stacked) lines + (pill?.height ?: 0) else max(lines, pill?.height ?: 0)
        val height = constraints.constrainHeight(content)
        val textHeight = if (stacked) lines else height
        layout(constraints.maxWidth, height) {
            mark.placeRelative(0, Alignment.CenterVertically.align(mark.height, textHeight))
            placed.placeRelative(start, Alignment.CenterVertically.align(placed.height, textHeight))
            pill?.placeRelative(
                constraints.maxWidth - pill.width,
                if (stacked) lines - inset else Alignment.CenterVertically.align(pill.height, height),
            )
        }
    }
}

private fun Modifier.opens(open: UiAction?): Modifier =
    if (open == null) {
        this
    } else {
        clickable(enabled = open.enabled, onClickLabel = open.label, role = Role.Button, onClick = open.onClick)
    }

/** The strip's two texts, on their way to a quiet strip's colors as [calm] goes from 0 to 1. */
@Composable
private fun StripText(
    title: String,
    subtitle: String?,
    calm: Float,
    modifier: Modifier,
) {
    val titleColor = lerp(OtusColors.text1, OtusColors.text3, calm)
    val subtitleColor = lerp(OtusColors.text3, OtusColors.text2, calm)
    // Someone who picked a larger text size gets a second line before anything fades out.
    val lines = if (LocalDensity.current.fontScale > 1f) 2 else 1
    Column(modifier) {
        FadingText(title, Modifier, titleColor, StripTokens.titleSize, FontWeight.SemiBold, maxLines = lines)
        if (subtitle != null) {
            val lineHeight = StripTokens.detailLineHeight
            FadingText(subtitle, Modifier, subtitleColor, TypeScale.detail, lineHeight = lineHeight, maxLines = lines)
        }
    }
}
