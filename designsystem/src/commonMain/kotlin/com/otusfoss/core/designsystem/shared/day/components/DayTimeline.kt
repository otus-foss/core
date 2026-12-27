package com.otusfoss.core.designsystem.shared.day.components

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.fadeEdges
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * [day] from midnight to midnight, as tall as there is room for up to
 * [dayMaxHeight][DayTokens.dayMaxHeight], scrolling and opening with the invite in the middle.
 */
@Composable
internal fun DayTimeline(
    day: InviteDay,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxWidth().heightIn(max = DayTokens.dayMaxHeight)) {
        val start = with(LocalDensity.current) { firstScroll(day.invite, maxHeight).roundToPx() }
        // An invite that moves to another time opens on it instead of where the old one was.
        val scroll = key(day.invite.start, day.invite.end) { rememberScrollState(start) }
        Box(Modifier.fillMaxWidth().fadeEdges(scroll).verticalScroll(scroll)) {
            val blockStart = DayTokens.blockStart * LocalDensity.current.fontScale.coerceAtLeast(1f)
            Hours(day.hourLabel, blockStart)
            Blocks(day, Modifier.padding(start = blockStart, end = DayTokens.blockEnd, top = EDGE, bottom = EDGE))
        }
    }
}

/** The events of [day], side by side where they overlap. */
@Composable
private fun Blocks(
    day: InviteDay,
    modifier: Modifier,
) {
    val placed =
        remember(day) {
            val shortest = (DayTokens.blockMinHeight / minutesHigh(1)).toInt()
            placeBlocks(day.others + day.invite, shortest) { DayMinutes(it.start, it.end) }
        }
    // A card never shorter than its title can reach past midnight, and the day scrolls to its end.
    val bottom =
        placed.maxOfOrNull { minutesHigh(it.block.start) + BLOCK_SEAM + cardHeight(it.block) } ?: 0.dp
    BoxWithConstraints(modifier.fillMaxWidth().height(maxOf(minutesHigh(DAY_MINUTES), bottom))) {
        placed.forEach { block ->
            val width = (maxWidth - DayTokens.blockGap * (block.columns - 1)) / block.columns
            DayBlockCard(
                block.block.face,
                cardHeight(block.block),
                Modifier
                    .offset((width + DayTokens.blockGap) * block.column, minutesHigh(block.block.start) + BLOCK_SEAM)
                    .width(width),
            )
        }
    }
}

/** As long as the event, less a seam that keeps the hours' lines in view and neighbors' corners apart. */
private fun cardHeight(block: DayBlock): Dp =
    (minutesHigh(block.end - block.start) - BLOCK_SEAM * 2).coerceAtLeast(DayTokens.blockMinHeight)

private val DayBlock.face: BlockFace
    get() = BlockFace(title, detail, color, proposed, listOfNotNull(title, time, detail).joinToString())

/** The hour labels and their lines. Screen readers skip them, since each block says its own time. */
@Composable
private fun Hours(
    label: (Int) -> String,
    blockStart: Dp,
) {
    val line = OtusColors.strokeBgDark
    Box(Modifier.fillMaxWidth().height(minutesHigh(DAY_MINUTES) + EDGE * 2).clearAndSetSemantics {}) {
        repeat(HOURS) { hour ->
            Box(
                Modifier
                    .offset(y = minutesHigh(hour * HOUR_MINUTES))
                    .fillMaxWidth()
                    .height(EDGE * 2)
                    .drawBehind {
                        val rtl = layoutDirection == LayoutDirection.Rtl
                        val left = if (rtl) DayTokens.blockEnd else blockStart
                        val right = if (rtl) blockStart else DayTokens.blockEnd
                        drawLine(
                            line,
                            Offset(left.toPx(), center.y),
                            Offset(size.width - right.toPx(), center.y),
                            Sizes.borderWidth.toPx(),
                        )
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    label(hour),
                    Modifier.padding(start = DayTokens.hourLabelStart),
                    color = OtusColors.text3,
                    fontSize = TypeScale.detail,
                    style = panelTextStyle(),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

/** The scroll that centers [invite] in [height], or shows its start when it is taller than that. */
private fun firstScroll(
    invite: DayBlock,
    height: Dp,
): Dp {
    val room = (height - minutesHigh(invite.end - invite.start)) / 2
    return (EDGE + minutesHigh(invite.start) - room.coerceAtLeast(Sizes.edgeFade)).coerceAtLeast(0.dp)
}

private fun minutesHigh(minutes: Int): Dp = DayTokens.hourHeight * minutes / HOUR_MINUTES

private const val HOURS = 24
private const val HOUR_MINUTES = 60
private const val DAY_MINUTES = HOURS * HOUR_MINUTES

/** Room above midnight and below the last hour, half as tall as an hour's label row. */
private val EDGE = 12.dp
private val BLOCK_SEAM = 1.dp
