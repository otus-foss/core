package com.otusfoss.core.designsystem.shared.day.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.breaksAWord
import com.otusfoss.core.designsystem.shared.day.elements.mutedBy
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.wholeLineStyle

/** The title and the detail of [face], as much as fits into a block [height] tall. */
@Composable
internal fun BlockText(
    face: BlockFace,
    height: Dp,
    look: DayBlockLook,
    declined: Float,
) {
    BoxWithConstraints {
        val narrow = maxWidth < DayTokens.narrowBlock
        val pastBar = look.barStart + DayTokens.barWidth
        val start = if (narrow) pastBar + DayTokens.narrowTextGap else look.textStart
        val end = if (narrow) DayTokens.narrowTextEnd else DayTokens.blockTextEnd
        val width = (maxWidth - start - end).coerceAtLeast(0.dp)
        val density = LocalDensity.current
        val fit =
            when (look) {
                DayBlockLook.Flat -> density.flatFit(height, face.detail != null)
                DayBlockLook.Raised -> density.raisedFit(height, linesOf(face.title, width), face.detail != null)
            }
        Column(Modifier.padding(start = start, top = fit.top, end = end)) {
            FadingText(
                face.title,
                Modifier,
                OtusColors.text1.mutedBy(declined),
                fontWeight = FontWeight.SemiBold,
                maxLines = fit.titleLines,
                wholeWords = look == DayBlockLook.Raised,
                style = wholeLineStyle(TypeScale.label, fit.titleLine),
            )
            if (fit.detailLine != null) {
                FadingText(
                    face.detail.orEmpty(),
                    Modifier,
                    OtusColors.text2.mutedBy(declined),
                    style = wholeLineStyle(TypeScale.detail, fit.detailLine),
                )
            }
        }
    }
}

/** What fits into a block: its title's lines and their height, and the detail's, or none without room for it. */
private class BlockFit(
    val top: Dp,
    val titleLines: Int,
    val titleLine: TextUnit,
    val detailLine: TextUnit?,
)

/** A card in Mail has more room. Its detail goes before the title's second and last line. */
private fun Density.flatFit(
    height: Dp,
    hasDetail: Boolean,
): BlockFit {
    val titleLine = DayTokens.blockTitleLine
    val title = drawn(titleLine, TypeScale.label)
    val detail = drawn(DayTokens.flatDetailLine, TypeScale.detail)
    val room = height - DayTokens.flatInset * 2
    val detailed = hasDetail && room >= title + detail
    val lines = linesIn(if (detailed) room - detail else room, title).coerceAtMost(2)
    return BlockFit(DayTokens.flatInset, lines, titleLine, DayTokens.flatDetailLine.takeIf { detailed })
}

/**
 * On a page of narrow columns the title comes first, with all the [titleLines] it needs as far as they
 * fit, closer together where that shows one more. The detail takes what is left.
 */
private fun Density.raisedFit(
    height: Dp,
    titleLines: Int,
    hasDetail: Boolean,
): BlockFit {
    val line = drawn(DayTokens.blockTitleLine, TypeScale.label)
    val tightLine = drawn(DayTokens.blockTightLine, TypeScale.label)
    val most = linesIn(height - DayTokens.blockTextTop, line)
    val mostTight = linesIn(height - DayTokens.blockTightTop * 2, tightLine)
    if (titleLines > most && mostTight > most) {
        val shown = titleLines.coerceAtMost(mostTight)
        return BlockFit(DayTokens.blockTightTop, shown, DayTokens.blockTightLine, detailLine = null)
    }
    val shown = titleLines.coerceAtMost(most)
    val left = height - DayTokens.blockTextTop - line * shown
    val detailed = hasDetail && left >= drawn(DayTokens.blockDetailLine, TypeScale.detail)
    return BlockFit(
        DayTokens.blockTextTop,
        shown,
        DayTokens.blockTitleLine,
        DayTokens.blockDetailLine.takeIf { detailed },
    )
}

private fun linesIn(
    room: Dp,
    line: Dp,
): Int = (room / line).toInt().coerceAtLeast(1)

/** How tall a [line] of [size] text is drawn: at a large text size Android scales it as it does the [size]. */
private fun Density.drawn(
    line: TextUnit,
    size: TextUnit,
): Dp = size.toDp() * (line.value / size.value)

/** How many lines [title] takes in [width]: one that would break inside a word stays on one. */
@Composable
private fun linesOf(
    title: String,
    width: Dp,
): Int {
    val style = wholeLineStyle(TypeScale.label, DayTokens.blockTitleLine).copy(fontWeight = FontWeight.SemiBold)
    val room = with(LocalDensity.current) { Constraints(maxWidth = width.roundToPx()) }
    val layout = rememberTextMeasurer().measure(title, style, constraints = room)
    return if (layout.breaksAWord()) 1 else layout.lineCount
}
