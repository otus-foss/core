package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth
import kotlinx.datetime.plus

/**
 * The titles of all twelve months, the shown one's in the accent color, and the days of the eleven
 * around the shown one.
 */
internal fun DrawScope.drawYear(
    scene: DateScene,
    pose: DatePose,
) {
    Month.entries.forEachIndexed { index, month ->
        // The shown month's title arrives with its grid; the others come in faster behind it.
        val current = index == scene.monthIndex
        val alpha = if (current) pose.shrunk else pose.shrunk * pose.shrunk
        drawTitle(scene, pose, index, alpha)
        if (!current) drawMiniMonth(scene, pose, YearMonth(scene.page.month.year, month), index, alpha)
    }
}

private fun DrawScope.drawTitle(
    scene: DateScene,
    pose: DatePose,
    index: Int,
    alpha: Float,
) {
    val title = scene.glyphs.title(index)
    // One scale for all twelve, from the longest name.
    val fit = minOf(1f, pose.year.blockWidth / scene.glyphs.widestTitle)
    val center = pose.year.place(pose.year.title(index, title.size.width * fit), pose.shrunk)
    val color = if (index == scene.monthIndex) OtusColors.accentLight else OtusColors.text1
    drawGlyph(title, center, color, alpha, fit)
}

private fun DrawScope.drawMiniMonth(
    scene: DateScene,
    pose: DatePose,
    month: YearMonth,
    index: Int,
    alpha: Float,
) {
    val offset = (month.firstDay.dayOfWeek.ordinal - scene.dates.weekStart.ordinal).mod(CalendarTokens.DAYS_PER_WEEK)
    val year = pose.year
    val scale = year.miniScale(scene.glyphs)
    repeat(month.numberOfDays) { day ->
        val date = month.firstDay.plus(day, DateTimeUnit.DAY)
        val cell = offset + day
        val column = (cell % CalendarTokens.DAYS_PER_WEEK).toFloat()
        val center = year.place(year.day(index, column, cell / CalendarTokens.DAYS_PER_WEEK), pose.shrunk)
        if (scene.dates.showsSelection && date in scene.page.selected) drawMiniFill(pose, center, alpha)
        drawGlyph(scene.glyphs.mini(date.day), center, miniColor(scene, date), alpha, scale)
    }
}

private fun miniColor(
    scene: DateScene,
    date: LocalDate,
) = if (date == scene.dates.today) OtusColors.accentLight else OtusColors.text2

private fun DrawScope.drawMiniFill(
    pose: DatePose,
    center: Offset,
    alpha: Float,
) {
    val half = Offset(pose.year.cellWidth / 2, pose.year.dayHeight / 2)
    drawFill(Rect(center - half, center + half), fillRadius(1f), alpha = alpha)
}
