package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDirection.Companion.ContentOrLtr
import com.otusfoss.core.dateformat.fullName
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Month

/**
 * Every text the week, month, and year draw, measured once, so a drag only places and scales it.
 * Colors are given when drawing.
 */
internal class DateGlyphs(
    private val measurer: TextMeasurer,
    base: TextStyle,
    val ink: EventInk,
) {
    private val todayStyle = base.copy(fontWeight = FontWeight.SemiBold)
    private val letterStyle = base.copy(fontSize = TypeScale.detail, lineHeight = DateRoomTokens.letterLineHeight)
    private val miniStyle = base.copy(fontSize = TypeScale.badge, lineHeight = TypeScale.badge)
    private val titleStyle =
        base.copy(
            fontSize = TypeScale.label,
            lineHeight = DateRoomTokens.miniTitleLineHeight,
            fontWeight = FontWeight.SemiBold,
        )

    private val numbers = List(MONTH_DAYS) { measurer.measure("${it + 1}", base, maxLines = 1) }
    private val todays = List(MONTH_DAYS) { measurer.measure("${it + 1}", todayStyle, maxLines = 1) }
    private val minis = List(MONTH_DAYS) { measurer.measure("${it + 1}", miniStyle, maxLines = 1) }
    private val letters = DayOfWeek.entries.map { measurer.measure(it.fullName.take(1), letterStyle, maxLines = 1) }
    private val titles = Month.entries.map { measurer.measure(it.fullName, titleStyle, maxLines = 1) }

    /** The widest mini number and month name, which the year view fits into their places. */
    val widestMini: Int = minis.maxOf { it.size.width }
    val widestTitle: Int = titles.maxOf { it.size.width }

    private val nameStyle =
        base.copy(fontSize = TypeScale.badge, lineHeight = DateRoomTokens.barLineHeight, textDirection = ContentOrLtr)

    /** The [title] of an event on one line, however long. */
    fun measureName(title: String): TextLayoutResult =
        measurer.measure(title.lineSequence().joinToString(" "), nameStyle, softWrap = false, maxLines = 1)

    fun number(day: Int): TextLayoutResult = numbers[day - 1]

    fun today(day: Int): TextLayoutResult = todays[day - 1]

    fun mini(day: Int): TextLayoutResult = minis[day - 1]

    fun letter(day: DayOfWeek): TextLayoutResult = letters[day.ordinal]

    fun title(month: Int): TextLayoutResult = titles[month]

    private companion object {
        const val MONTH_DAYS = 31
    }
}

/**
 * The event names of one page, each measured the first time it is asked for. They go with the page,
 * so browsing months keeps only the names of those on screen.
 */
internal class DateNames(
    val glyphs: DateGlyphs,
) {
    private val measured = mutableMapOf<String, TextLayoutResult>()

    operator fun get(title: String): TextLayoutResult = measured.getOrPut(title) { glyphs.measureName(title) }
}

@Composable
internal fun rememberDateGlyphs(): DateGlyphs {
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val style = panelTextStyle()
    val density = LocalDensity.current
    return remember(measurer, style, density) { DateGlyphs(measurer, style, EventInk(density)) }
}

/** Draws [text] with its middle on [center], at [scale] of its size. */
internal fun DrawScope.drawGlyph(
    text: TextLayoutResult,
    center: Offset,
    color: Color,
    alpha: Float = 1f,
    scale: Float = 1f,
) {
    if (alpha <= 0f) return
    withTransform({
        translate(center.x, center.y)
        scale(scale, scale, Offset.Zero)
    }) {
        drawText(text, color, Offset(-text.size.width / 2f, -text.size.height / 2f), alpha.coerceAtMost(1f))
    }
}
