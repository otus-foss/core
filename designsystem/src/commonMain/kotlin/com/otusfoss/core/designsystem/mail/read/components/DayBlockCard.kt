package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.toPath
import com.otusfoss.core.designsystem.theme.tokens.content.InviteTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/** [block] as a card [height] tall. A proposed one is a dashed outline that fills in once accepted. */
@Composable
internal fun DayBlockCard(
    block: DayBlock,
    height: Dp,
    modifier: Modifier,
) {
    val color = block.color.solid
    val proposed by animateFloatAsState(if (block.proposed) 1f else 0f, motionTween())
    val spoken = listOfNotNull(block.title, block.time, block.detail).joinToString()
    Box(
        modifier
            .height(height)
            .clearAndSetSemantics { contentDescription = spoken }
            .blockFrame(color, OtusColors.bgDark) { proposed },
    ) {
        ColorBar(block.color, Modifier.padding(InviteTokens.blockInset).fillMaxHeight())
        val lines = with(LocalDensity.current) { blockLines(height, block.detail != null) }
        Column(
            Modifier.padding(
                start = InviteTokens.blockTextStart,
                end = InviteTokens.blockInset,
                top = InviteTokens.blockInset,
            ),
        ) {
            FadingText(
                block.title,
                Modifier,
                OtusColors.text1,
                TypeScale.label,
                FontWeight.SemiBold,
                InviteTokens.blockTitleLine,
                lines.title,
            )
            if (lines.detail) {
                FadingText(
                    block.detail.orEmpty(),
                    Modifier,
                    OtusColors.text2,
                    TypeScale.detail,
                    lineHeight = InviteTokens.blockDetailLine,
                )
            }
        }
    }
}

/** What fits into a block: how many lines of its title, and whether its detail does too. */
private class BlockLines(
    val title: Int,
    val detail: Boolean,
)

/** The detail goes before a second line of the title, since the place says more than a title's end. */
private fun Density.blockLines(
    height: Dp,
    hasDetail: Boolean,
): BlockLines {
    val room = height - InviteTokens.blockInset * 2
    val titleLine = InviteTokens.blockTitleLine.toDp()
    val detailLine = InviteTokens.blockDetailLine.toDp()
    val detail = hasDetail && room >= titleLine + detailLine
    val forTitle = if (detail) room - detailLine else room
    return BlockLines((forTitle / titleLine).toInt().coerceIn(1, MAX_TITLE_LINES), detail)
}

/** Tinted in [color] over [ground], or, by how much it is [proposed], a dashed outline on it. */
private fun Modifier.blockFrame(
    color: Color,
    ground: Color,
    proposed: () -> Float,
): Modifier =
    drawWithCache {
        val shape = SmoothCornerShape(InviteTokens.blockRadius)
        val stroke = InviteTokens.proposedBorder.toPx()
        val fill = shape.toPath(Rect(0f, 0f, size.width, size.height), layoutDirection, this)
        val inside = Rect(stroke / 2, stroke / 2, size.width - stroke / 2, size.height - stroke / 2)
        val outline = shape.toPath(inside, layoutDirection, this)
        val dashes =
            PathEffect.dashPathEffect(floatArrayOf(InviteTokens.dash.toPx(), InviteTokens.dashGap.toPx()))
        val tinted = color.copy(alpha = InviteTokens.BLOCK_TINT).compositeOver(ground)
        onDrawBehind {
            drawPath(fill, ground)
            drawPath(fill, tinted, alpha = 1f - proposed())
            if (proposed() > 0f) drawPath(outline, color, proposed(), Stroke(stroke, pathEffect = dashes))
        }
    }

private const val MAX_TITLE_LINES = 2
