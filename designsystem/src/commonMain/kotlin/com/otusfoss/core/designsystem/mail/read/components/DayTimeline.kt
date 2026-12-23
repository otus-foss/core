package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.InviteTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import kotlin.math.min

/**
 * [day] from midnight to midnight, as tall as there is room for up to
 * [dayMaxHeight][InviteTokens.dayMaxHeight], scrolling and opening with the invite in the middle.
 */
@Composable
internal fun DayTimeline(
    day: InviteDay,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxWidth().heightIn(max = InviteTokens.dayMaxHeight)) {
        val start = with(LocalDensity.current) { firstScroll(day.invite, maxHeight).roundToPx() }
        // An invite that moves to another time opens on it instead of where the old one was.
        val scroll = key(day.invite.start, day.invite.end) { rememberScrollState(start) }
        Box(Modifier.fillMaxWidth().fadeEdges(scroll).verticalScroll(scroll)) {
            val blockStart = InviteTokens.blockStart * LocalDensity.current.fontScale.coerceAtLeast(1f)
            Hours(day.hourLabel, blockStart)
            Blocks(day, Modifier.padding(start = blockStart, end = InviteTokens.blockEnd, top = EDGE))
        }
    }
}

/** The events of [day], side by side where they overlap. */
@Composable
private fun Blocks(
    day: InviteDay,
    modifier: Modifier,
) {
    BoxWithConstraints(modifier.fillMaxWidth().height(minutesHigh(DAY_MINUTES))) {
        val placed =
            remember(day) {
                val shortest = (InviteTokens.blockMinHeight / minutesHigh(1)).toInt()
                placeBlocks(day.others + day.invite, shortest)
            }
        placed.forEach { block ->
            val width = (maxWidth - InviteTokens.blockGap * (block.columns - 1)) / block.columns
            // A gap between back to back blocks, so each keeps its own corners.
            val tall = minutesHigh(block.block.end - block.block.start) - BLOCK_SEAM
            DayBlockCard(
                block.block,
                tall.coerceAtLeast(InviteTokens.blockMinHeight),
                Modifier
                    .offset((width + InviteTokens.blockGap) * block.column, minutesHigh(block.block.start))
                    .width(width),
            )
        }
    }
}

/** The hour labels and their lines. Screen readers skip them, since each block says its own time. */
@Composable
private fun Hours(
    label: (Int) -> String,
    blockStart: Dp,
) {
    val line = OtusColors.bgLight
    Box(Modifier.fillMaxWidth().height(minutesHigh(DAY_MINUTES) + EDGE * 2).clearAndSetSemantics {}) {
        repeat(HOURS) { hour ->
            Box(
                Modifier
                    .offset(y = minutesHigh(hour * HOUR_MINUTES))
                    .fillMaxWidth()
                    .height(EDGE * 2)
                    .drawBehind {
                        drawLine(
                            line,
                            Offset(blockStart.toPx(), center.y),
                            Offset(size.width - InviteTokens.blockEnd.toPx(), center.y),
                            Sizes.borderWidth.toPx(),
                        )
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    label(hour),
                    Modifier.padding(start = InviteTokens.hourLabelStart),
                    color = OtusColors.text2,
                    fontSize = TypeScale.detail,
                    style = panelTextStyle(),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

/** Fades the content at the top or bottom edge while [scroll] has more past it. */
internal fun Modifier.fadeEdges(scroll: ScrollState): Modifier =
    graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
        drawContent()
        val fade = Sizes.edgeFade.toPx()
        val top = min(scroll.value / fade, 1f)
        val bottom = min((scroll.maxValue - scroll.value) / fade, 1f)
        drawRect(
            Brush.verticalGradient(
                0f to Color.Black.copy(alpha = 1f - top),
                fade / size.height to Color.Black,
                1f - fade / size.height to Color.Black,
                1f to Color.Black.copy(alpha = 1f - bottom),
            ),
            blendMode = BlendMode.DstIn,
        )
    }

/** The scroll that centers [invite] in [height], or shows its start when it is taller than that. */
private fun firstScroll(
    invite: DayBlock,
    height: Dp,
): Dp {
    val room = (height - minutesHigh(invite.end - invite.start)) / 2
    return (EDGE + minutesHigh(invite.start) - room.coerceAtLeast(Sizes.edgeFade)).coerceAtLeast(0.dp)
}

private fun minutesHigh(minutes: Int): Dp = InviteTokens.hourHeight * minutes / HOUR_MINUTES

private const val HOURS = 24
private const val HOUR_MINUTES = 60
private const val DAY_MINUTES = HOURS * HOUR_MINUTES

/** Room above midnight and below the last hour, half as tall as an hour's label row. */
private val EDGE = 12.dp
private val BLOCK_SEAM = 1.dp
