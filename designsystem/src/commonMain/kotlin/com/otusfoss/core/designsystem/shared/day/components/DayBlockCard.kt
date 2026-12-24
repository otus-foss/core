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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.day.elements.ColorBar
import com.otusfoss.core.designsystem.shared.day.elements.declinedShare
import com.otusfoss.core.designsystem.shared.day.elements.drawSlantedLines
import com.otusfoss.core.designsystem.shared.day.elements.slantedLines
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.toPath
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.wholeLineStyle

/** What a [DayBlockCard] shows of an event, and, as [spoken], what a screen reader says of it. */
internal class BlockFace(
    val title: String,
    val detail: String?,
    val color: FolderColor,
    val proposed: Boolean,
    val spoken: String,
    val declined: Boolean = false,
)

/** How a card stands on what is beneath it. */
internal enum class DayBlockLook(
    val inset: Dp,
    val barStart: Dp,
    val textStart: Dp,
) {
    /** Tinted over the card it is part of. */
    Flat(
        inset = DayTokens.flatInset,
        barStart = DayTokens.flatBarStart,
        textStart = DayTokens.flatTextStart,
    ),

    /** Tinted over the page, with an edge in the page's color that parts blocks lying on each other. */
    Raised(
        inset = DayTokens.blockInset,
        barStart = DayTokens.blockInset,
        textStart = DayTokens.blockTextStart,
    ),
}

/**
 * [face] as a card [height] tall. A proposed one is a dashed outline that fills in once accepted. A
 * declined one is dim, on slanted lines.
 */
@Composable
internal fun DayBlockCard(
    face: BlockFace,
    height: Dp,
    modifier: Modifier = Modifier,
    look: DayBlockLook = DayBlockLook.Flat,
) {
    val color = face.color.mark
    val proposed by animateFloatAsState(if (face.proposed) 1f else 0f, motionTween())
    val declined by declinedShare(face.declined)
    val raised = look == DayBlockLook.Raised
    val ground = if (raised) OtusColors.bgRegular else OtusColors.bgDark
    Box(
        modifier
            .height(height)
            .clearAndSetSemantics { contentDescription = face.spoken }
            .blockFrame(color, ground, edged = raised, proposed = { proposed }, declined = { declined }),
    ) {
        ColorBar(
            face.color,
            Modifier.padding(start = look.barStart).padding(vertical = look.inset).fillMaxHeight(),
            declined = declined,
        )
        BlockText(face, height, look, declined)
    }
}

/**
 * Tinted in [color] over [ground], or, by how much it is [proposed], a dashed outline on it. By how
 * much it is [declined], slanted lines take the place of most of its tint. An [edged] one keeps a
 * line of [ground] around its tint, which shows where it lies on another block.
 */
private fun Modifier.blockFrame(
    color: Color,
    ground: Color,
    edged: Boolean,
    proposed: () -> Float,
    declined: () -> Float,
): Modifier {
    val tint = if (OtusColors.palette.isLight) DayTokens.BLOCK_TINT_LIGHT else DayTokens.BLOCK_TINT
    return drawWithCache {
        val shape = SmoothCornerShape(DayTokens.blockRadius)

        fun inside(inset: Float) =
            shape.toPath(
                Rect(inset, inset, size.width - inset, size.height - inset),
                layoutDirection,
                this,
            )
        val stroke = DayTokens.proposedBorder.toPx()
        val edge = Sizes.borderWidth.toPx()
        val card = inside(0f)
        // Stops short of the edge: a line drawn over the tint leaves its soft pixels showing outside.
        val fill = if (edged) inside(edge) else card
        val outline = inside(stroke / 2)
        val dashes =
            PathEffect.dashPathEffect(floatArrayOf(DayTokens.dash.toPx(), DayTokens.dashGap.toPx()))
        val lines = slantedLines()
        onDrawBehind {
            val tinted = color.copy(alpha = lerp(tint, DayTokens.DECLINED_TINT, declined())).compositeOver(ground)
            drawPath(card, ground)
            drawPath(fill, tinted, alpha = 1f - proposed())
            clipPath(fill) { drawSlantedLines(lines, color, declined()) }
            if (proposed() > 0f) drawPath(outline, color, proposed(), Stroke(stroke, pathEffect = dashes))
        }
    }
}
