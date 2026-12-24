package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.shared.day.elements.blockFill
import com.otusfoss.core.designsystem.shared.day.elements.drawSlantedLines
import com.otusfoss.core.designsystem.shared.day.elements.faintBy
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens

/**
 * The events of the month's [row] as lines and dots under its numbers, gone by halfway into the year.
 * As the month opens the other way, each grows into a bar with its name.
 */
internal fun DrawScope.drawEvents(
    scene: DateScene,
    pose: DatePose,
    row: Int,
    alpha: Float,
) {
    val shown = alpha * (1f - pose.shrunk * 2)
    if (shown <= 0f) return
    val named = pose.grid.named
    scene.places[row].places.forEach { place ->
        val arrival = if (place.leads) 1f else (named / place.arrival).coerceAtMost(1f)
        val stay = if (place.stays) 1f else (1f - named / LEFT_BY).coerceAtLeast(0f)
        if (arrival * stay > 0f) drawEvent(scene, pose, row, place, shown * arrival * stay)
    }
    scene.places[row].leftOut.forEach { (count, from) ->
        drawLeftOut(scene, pose.lastBarRect(from, row, scene.barRows), count, shown * named.spelled)
    }
}

/** "+2" in the last bar's place [rect] on a day with [count] events more than it has room for. */
private fun DrawScope.drawLeftOut(
    scene: DateScene,
    rect: Rect,
    count: Int,
    alpha: Float,
) {
    if (alpha > 0f) drawName(scene, "+$count", rect, OtusColors.text2.copy(alpha = alpha))
}

/** How much of the names shows in a month open by this share. */
private val Float.spelled: Float get() = ((this - NAMED_FROM) / (1f - NAMED_FROM)).coerceIn(0f, 1f)

/** How far the month opens until a shape that does not show at rest is all there. */
private val EventPlace.arrival: Float get() = if (event.declined) 1f else BEHIND_A_DOT

private fun DrawScope.drawEvent(
    scene: DateScene,
    pose: DatePose,
    row: Int,
    place: EventPlace,
    alpha: Float,
) {
    val named = pose.grid.named
    val rect = pose.eventRect(place, row, scene.barRows)
    val event = place.event
    val mark = event.color.mark
    val share = (named / FILLED_BY).coerceAtMost(1f)
    val fill = lerp(mark, blockFill(mark, OtusColors.bgDark, if (event.declined) 1f else 0f), share)
    val radius = lerp(rect.height / 2, DateRoomTokens.barRadius.toPx(), named)
    val shape = endsOf(rect, radius, place.startsBefore, place.endsAfter)
    val ink = scene.glyphs.ink
    ink.outline.rewind()
    ink.outline.addRoundRect(shape)
    drawPath(ink.outline, fill, if (event.proposed) alpha * (1f - share) else alpha)
    if (event.declined) {
        val slants = ink.slants(Size(size.width, scene.sizes.bar.toPx()))
        clipPath(ink.outline) {
            translate(rect.left, rect.top) { drawSlantedLines(slants, mark, alpha) }
        }
    }
    if (event.proposed && share > 0f) {
        ink.outline.rewind()
        ink.outline.addRoundRect(
            endsOf(rect.deflate(ink.dashes.width / 2), radius, place.startsBefore, place.endsAfter),
        )
        drawPath(ink.outline, mark, alpha * share, ink.dashes)
    }
    if (place.stays && share > 0f) drawStrip(scene, rect, mark.faintBy(if (event.declined) 1f else 0f), alpha * share)
    if (place.stays && named.spelled > 0f) {
        // `text3`, the color on a declined block, is too faint to read at this size on the slanted lines.
        val color = (if (event.declined) OtusColors.text2 else OtusColors.text1).copy(alpha = alpha * named.spelled)
        drawName(scene, event.title, rect, color)
    }
}

/** The size of what is in the bar [rect] against its size in an open one. */
private fun DrawScope.scaleOf(
    scene: DateScene,
    rect: Rect,
): Float = rect.height / scene.sizes.bar.toPx()

/** The strip in the calendar's color at the start of the bar [rect], as on a block. */
private fun DrawScope.drawStrip(
    scene: DateScene,
    rect: Rect,
    color: Color,
    alpha: Float,
) {
    val scale = scaleOf(scene, rect)
    val inset = DateRoomTokens.barStripInset.toPx() * scale
    val width = DateRoomTokens.barStripWidth.toPx() * scale
    val left = if (layoutDirection == LayoutDirection.Rtl) rect.right - inset - width else rect.left + inset
    val size = Size(width, (rect.height - inset * 2).coerceAtLeast(0f))
    drawRoundRect(color, Offset(left, rect.top + inset), size, CornerRadius(width / 2), alpha = alpha)
}

/**
 * The [text] at the start of the bar [rect], as large against its size as the bar is against an open
 * one. Where it is cut it fades out on the side it reads towards.
 */
private fun DrawScope.drawName(
    scene: DateScene,
    text: String,
    rect: Rect,
    color: Color,
) {
    val name = scene.glyphs.name(text)
    val scale = scaleOf(scene, rect)
    val start = DateRoomTokens.barTextStart.toPx()
    val end = DateRoomTokens.barTextEnd.toPx()
    val room = rect.width / scale - start - end
    if (room <= 0f) return
    val width = name.size.width
    val hidden = width > room
    val leftwards = name.getParagraphDirection(0) == ResolvedTextDirection.Rtl
    val rtl = layoutDirection == LayoutDirection.Rtl
    // A name that fits stands at the start of the layout, and a longer one shows its own start.
    val atRight = if (hidden) leftwards else rtl
    val left = (if (rtl) end else start) + if (atRight) room - width else 0f
    withTransform({
        translate(rect.left, rect.center.y)
        scale(scale, scale, Offset.Zero)
    }) {
        val at = Offset(left, -name.size.height / 2f)
        if (!hidden) return@withTransform drawText(name, color, at)
        val fade = DateRoomTokens.barTextFade.toPx().coerceAtMost(room)
        val (solid, clear) = if (leftwards) width - room + fade to width - room else room - fade to room
        drawText(name, Brush.horizontalGradient(listOf(color, color.copy(alpha = 0f)), solid, clear), at)
    }
}

/** What waits behind a dot is there this soon, while the dot still covers it. */
private const val BEHIND_A_DOT = 0.1f

/** By this share of the way a shape has its bar's fill, and from this one on its name shows. */
private const val FILLED_BY = 0.7f
private const val NAMED_FROM = 0.35f

/** By this share of the way an event the open month has no room for is gone, before any name shows. */
private const val LEFT_BY = NAMED_FROM
