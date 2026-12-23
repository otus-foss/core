package com.otusfoss.core.designsystem.shared.day.components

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
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.day.elements.ColorBar
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.toPath
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/** What a [DayBlockCard] shows of an event, and, as [spoken], what a screen reader says of it. */
internal class BlockFace(
    val title: String,
    val detail: String?,
    val color: FolderColor,
    val proposed: Boolean,
    val spoken: String,
)

/** How a card stands on what is beneath it. */
internal enum class DayBlockLook(
    val inset: Dp,
    val barStart: Dp,
    val textStart: Dp,
    val textEnd: Dp,
    val titleLine: TextUnit,
    val detailLine: TextUnit,
    val mostTitleLines: Int,
) {
    /** Tinted over the card it is part of, with a title of two lines at most that may break a word. */
    Flat(
        DayTokens.flatInset,
        DayTokens.flatBarStart,
        DayTokens.flatTextStart,
        DayTokens.flatInset,
        DayTokens.flatTitleLine,
        DayTokens.flatDetailLine,
        mostTitleLines = 2,
    ),

    /**
     * Tinted over the page, with an edge in the page's color that parts blocks lying on each other.
     * Its title takes as many lines as the card has room for.
     */
    Raised(
        DayTokens.blockInset,
        DayTokens.blockInset,
        DayTokens.blockTextStart,
        DayTokens.raisedTextEnd,
        DayTokens.blockTitleLine,
        DayTokens.blockDetailLine,
        mostTitleLines = Int.MAX_VALUE,
    ),
}

/** [face] as a card [height] tall. A proposed one is a dashed outline that fills in once accepted. */
@Composable
internal fun DayBlockCard(
    face: BlockFace,
    height: Dp,
    modifier: Modifier = Modifier,
    look: DayBlockLook = DayBlockLook.Flat,
) {
    val color = face.color.mark
    val proposed by animateFloatAsState(if (face.proposed) 1f else 0f, motionTween())
    val raised = look == DayBlockLook.Raised
    val ground = if (raised) OtusColors.bgRegular else OtusColors.bgDark
    Box(
        modifier
            .height(height)
            .clearAndSetSemantics { contentDescription = face.spoken }
            .blockFrame(color, ground, edged = raised) { proposed },
    ) {
        ColorBar(face.color, Modifier.padding(start = look.barStart).padding(vertical = look.inset).fillMaxHeight())
        val lines = with(LocalDensity.current) { blockLines(height, face.detail != null, look) }
        Column(Modifier.padding(start = look.textStart, end = look.textEnd, top = look.inset)) {
            FadingText(
                face.title,
                Modifier,
                OtusColors.text1,
                TypeScale.label,
                FontWeight.SemiBold,
                look.titleLine,
                lines.title,
                wholeWords = raised,
            )
            if (lines.detail) {
                FadingText(
                    face.detail.orEmpty(),
                    Modifier,
                    OtusColors.text2,
                    TypeScale.detail,
                    lineHeight = look.detailLine,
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
    look: DayBlockLook,
): BlockLines {
    val room = height - look.inset * 2
    val titleLine = look.titleLine.toDp()
    val detailLine = look.detailLine.toDp()
    val detail = hasDetail && room >= titleLine + detailLine
    val forTitle = if (detail) room - detailLine else room
    return BlockLines((forTitle / titleLine).toInt().coerceIn(1, look.mostTitleLines), detail)
}

/**
 * Tinted in [color] over [ground], or, by how much it is [proposed], a dashed outline on it. An
 * [edged] one has a line of [ground] just inside, which shows where it lies on another block.
 */
private fun Modifier.blockFrame(
    color: Color,
    ground: Color,
    edged: Boolean,
    proposed: () -> Float,
): Modifier =
    drawWithCache {
        val shape = SmoothCornerShape(DayTokens.blockRadius)

        fun inside(inset: Float) =
            shape.toPath(
                Rect(inset, inset, size.width - inset, size.height - inset),
                layoutDirection,
                this,
            )
        val stroke = DayTokens.proposedBorder.toPx()
        val edge = Sizes.borderWidth.toPx()
        val fill = inside(0f)
        val outline = inside(stroke / 2)
        val edgeLine = inside(edge / 2)
        val dashes =
            PathEffect.dashPathEffect(floatArrayOf(DayTokens.dash.toPx(), DayTokens.dashGap.toPx()))
        val tinted = color.copy(alpha = DayTokens.BLOCK_TINT).compositeOver(ground)
        onDrawBehind {
            drawPath(fill, ground)
            drawPath(fill, tinted, alpha = 1f - proposed())
            if (edged) drawPath(edgeLine, ground, style = Stroke(edge))
            if (proposed() > 0f) drawPath(outline, color, proposed(), Stroke(stroke, pathEffect = dashes))
        }
    }
