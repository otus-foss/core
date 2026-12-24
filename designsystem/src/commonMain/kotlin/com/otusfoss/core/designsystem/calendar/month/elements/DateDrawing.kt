package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.LocalDate
import kotlinx.datetime.yearMonth

/** The strip, the month, or the year, wherever [pose] is between them. */
internal fun DrawScope.drawDates(
    scene: DateScene,
    pose: DatePose,
) {
    if (pose.shrunk > 0f) drawYear(scene, pose)
    drawSelection(scene, pose)
    drawWeekdays(scene, pose)
    scene.weeks.forEachIndexed { row, days -> drawWeek(scene, pose, row, days) }
}

private fun DrawScope.drawWeekdays(
    scene: DateScene,
    pose: DatePose,
) {
    val alpha = 1f - pose.shrunk * 2
    val y = pose.grid.letterCenter(pose.open)
    scene.weeks[scene.focusRow].forEachIndexed { column, day ->
        val center = Offset(pose.grid.x(column.toFloat()), y)
        // The strip's fill is lighter than the panel, so its letter needs the stronger color.
        val onFill = scene.dates.showsSelection && day in scene.page.selected
        val color = if (onFill) lerp(OtusColors.text2, OtusColors.text3, pose.open) else OtusColors.text3
        drawGlyph(scene.glyphs.letter(day.dayOfWeek), center, color, alpha)
    }
}

/** The fill behind the selected days, joined where they follow each other in a week. */
private fun DrawScope.drawSelection(
    scene: DateScene,
    pose: DatePose,
) {
    if (!scene.dates.showsSelection) return
    val selected = scene.page.selected
    val length = (selected.endInclusive.toEpochDays() - selected.start.toEpochDays()).toFloat()
    scene.weeks.forEachIndexed { row, days ->
        val weekStart = days.first().toEpochDays().toFloat()
        val first = pose.selectionStart - weekStart
        val last = first + length
        val end = (CalendarTokens.DAYS_PER_WEEK - 1).toFloat()
        val reveal = pose.grid.revealed(row, pose.open, size.height)
        if (last < 0f || first > end || reveal == 0f) return@forEachIndexed
        val inMonth = days.any { it in selected && it.yearMonth == scene.page.month }
        val alpha = if (inMonth) reveal else reveal * (1f - pose.shrunk)
        val rect = pose.fillRect(row, first.coerceAtLeast(0f), last.coerceAtMost(end))
        val radius = fillRadius(pose.shrunk)
        drawFill(rect, radius, squaredStart = first < 0f, squaredEnd = last > end, alpha = alpha)
    }
}

/** The fill from column [first] to [last] of [row], shrinking with the month into the year. */
private fun DatePose.fillRect(
    row: Int,
    first: Float,
    last: Float,
): Rect {
    val month = grid.mirror(grid.fill(row, first, last, open))
    if (shrunk == 0f) return month
    val start = year.day(year.current, first, row)
    val end = year.day(year.current, last, row)
    val half = Offset(year.cellWidth / 2, year.dayHeight / 2)
    return lerp(month, grid.mirror(Rect(start - half, end + half)), shrunk)
}

internal fun DrawScope.fillRadius(shrunk: Float): Float =
    lerp(DateRoomTokens.fillRadius.toPx(), DateRoomTokens.miniFillRadius.toPx(), shrunk)

/** A selected fill, square at an end where the selection goes on into another week. */
internal fun DrawScope.drawFill(
    rect: Rect,
    radius: Float,
    squaredStart: Boolean = false,
    squaredEnd: Boolean = false,
    alpha: Float = 1f,
) {
    val rtl = layoutDirection == LayoutDirection.Rtl
    val left = CornerRadius(if (if (rtl) squaredEnd else squaredStart) 0f else radius)
    val right = CornerRadius(if (if (rtl) squaredStart else squaredEnd) 0f else radius)
    val path = Path().apply { addRoundRect(RoundRect(rect, left, right, right, left)) }
    drawPath(path, OtusColors.selectedFill, alpha.coerceIn(0f, 1f))
}

private fun DrawScope.drawWeek(
    scene: DateScene,
    pose: DatePose,
    row: Int,
    days: List<LocalDate>,
) {
    val reveal = pose.grid.revealed(row, pose.open, size.height)
    if (reveal == 0f) return
    days.forEachIndexed { column, day ->
        val inMonth = day.yearMonth == scene.page.month
        val alpha = if (inMonth) reveal else reveal * (1f - pose.shrunk)
        val center = pose.cell(row, column)
        drawNumber(scene, pose, day, center, alpha)
        drawDots(scene, pose, day, center, alpha)
    }
}

/** A day's number, today's heavier. On its way into the year it shrinks to the year's own. */
private fun DrawScope.drawNumber(
    scene: DateScene,
    pose: DatePose,
    day: LocalDate,
    center: Offset,
    alpha: Float,
) {
    val glyphs = scene.glyphs
    val outside = day.yearMonth != scene.page.month
    val color =
        when {
            !scene.dates.allows(day) -> OtusColors.text3
            day == scene.dates.today -> OtusColors.accentLight
            outside -> lerp(OtusColors.text1, OtusColors.text3, pose.open)
            else -> lerp(OtusColors.text1, OtusColors.text2, pose.shrunk)
        }
    val large = if (day == scene.dates.today) glyphs.today(day.day) else glyphs.number(day.day)
    val small = glyphs.mini(day.day)
    val height = lerp(large.size.height.toFloat(), small.size.height * pose.year.miniScale(glyphs), pose.shrunk)
    drawGlyph(large, center, color, alpha * (1f - pose.shrunk), height / large.size.height)
    drawGlyph(small, center, color, alpha * pose.shrunk, height / small.size.height)
}

/** How much the year's numbers shrink below their size, so large text still leaves room between them. */
internal fun YearGeometry.miniScale(glyphs: DateGlyphs): Float =
    minOf(1f, cellWidth * DateRoomTokens.MINI_SHARE / glyphs.widestMini)

/** Up to [DateRoomTokens.MAX_DOTS] dots under a day, gone by halfway into the year. */
private fun DrawScope.drawDots(
    scene: DateScene,
    pose: DatePose,
    day: LocalDate,
    number: Offset,
    alpha: Float,
) {
    val colors =
        scene.dates.dots[day]
            .orEmpty()
            .take(DateRoomTokens.MAX_DOTS)
    val shown = alpha * (1f - pose.shrunk * 2)
    if (colors.isEmpty() || shown <= 0f) return
    val dot: Float = DateRoomTokens.dotSize.toPx()
    val gap: Float = DateRoomTokens.dotGap.toPx()
    val y = number.y + lerp(pose.grid.dotDrop(pose.open), pose.year.dayHeight / 2, pose.shrunk)
    val start = number.x - (colors.size * dot + (colors.size - 1) * gap) / 2 + dot / 2
    colors.forEachIndexed { index, color ->
        val tint = color.tintIn(OtusColors.palette) ?: OtusColors.text2
        // Dots run from the line's start, as the calendars are ordered.
        val at = if (layoutDirection == LayoutDirection.Rtl) colors.lastIndex - index else index
        drawCircle(tint, dot / 2, Offset(start + at * (dot + gap), y), shown)
    }
}
