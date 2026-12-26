package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.dateformat.fullName
import com.otusfoss.core.dateformat.shortName
import com.otusfoss.core.designsystem.shared.controls.elements.FittingText
import com.otusfoss.core.designsystem.shared.controls.elements.drawEdgeFade
import com.otusfoss.core.designsystem.shared.controls.elements.textEnterSpec
import com.otusfoss.core.designsystem.shared.controls.elements.textExitSpec
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import kotlinx.datetime.YearMonth
import kotlin.math.sign

internal val YearMonth.fullName: String get() = "${month.fullName} $year"

/**
 * The name of a [month] over pages that turn sideways, or only its year when [yearly], which turns with
 * them: a later month comes in from the end and an earlier one from the start. The year holds still while
 * the month turns beside it, and turns along when it changes too.
 *
 * Where the full name is wider than [space] it says "Oct 2026", and where that is too wide as well it
 * shrinks, down to the default text size.
 */
@Composable
internal fun MonthName(
    month: YearMonth,
    space: Dp,
    style: TextStyle,
    modifier: Modifier = Modifier,
    yearly: Boolean = false,
) {
    val words = if (yearly) MonthWords(month, "") else month.wordsWithin(space, style)
    val fitting = style.fitting(words.text, space)
    val later = if (LocalLayoutDirection.current == LayoutDirection.Rtl) SlideDirection.Right else SlideDirection.Left
    val spoken = Modifier.clearAndSetSemantics { text = AnnotatedString(words.text) }
    Turning(words, later, DateRoomTokens.nameFade, contentKey = { it.month.year }, modifier.then(spoken)) { shown ->
        // The words follow the text's own direction, as in one text.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row { MonthAndYear(shown, later, fitting) }
        }
    }
}

@Composable
private fun MonthAndYear(
    words: MonthWords,
    later: SlideDirection,
    style: TextStyle,
) {
    val space =
        with(LocalDensity.current) {
            rememberTextMeasurer()
                .measure(" ", style)
                .size.width
                .toDp()
        }
    val gap by animateDpAsState(
        if (words.name.isEmpty()) 0.dp else space,
        textEnterSpec(LocalMotionScale.current),
        label = "Gap before the year",
    )
    Turning(words, later, space, contentKey = { it.name }, Modifier.padding(end = gap)) { (_, name) ->
        if (name.isNotEmpty()) FittingText(name, style)
    }
    FittingText("${words.month.year}", style)
}

/** What a [MonthName] shows: the [name] of its [month], empty where only the year does, and the year. */
private data class MonthWords(
    val month: YearMonth,
    val name: String,
) {
    val text: String get() = "$name ${month.year}".trim()

    /** 1 to turn to a later month in [next], -1 to an earlier one, 0 where a name only comes, goes, or shortens. */
    fun turnTo(next: MonthWords): Int =
        if (name.isEmpty() != next.name.isEmpty()) 0 else next.month.compareTo(month).coerceIn(-1, 1)
}

@Composable
private fun YearMonth.wordsWithin(
    space: Dp,
    style: TextStyle,
): MonthWords = MonthWords(this, if (style.widthOf(fullName) <= space) month.fullName else month.shortName)

/** This style, as much smaller as [text] needs to fit [space], but not below the default text size. */
@Composable
private fun TextStyle.fitting(
    text: String,
    space: Dp,
): TextStyle {
    val width = widthOf(text)
    if (width <= space) return this
    return with(LocalDensity.current) {
        val least = minOf(fontSize.value.dp, fontSize.toDp())
        copy(fontSize = (fontSize.toDp() * (space / width)).coerceAtLeast(least).toSp())
    }
}

@Composable
private fun TextStyle.widthOf(text: String): Dp =
    with(LocalDensity.current) {
        rememberTextMeasurer()
            .measure(text, this@widthOf, softWrap = false, maxLines = 1)
            .size.width
            .toDp()
    }

/**
 * Swaps [words] for others with another [contentKey] the way their months follow each other. The old and
 * the new ones are [apart], and fade out over as much beside their place.
 */
@Composable
private fun Turning(
    words: MonthWords,
    later: SlideDirection,
    apart: Dp,
    contentKey: (MonthWords) -> Any,
    modifier: Modifier = Modifier,
    content: @Composable (MonthWords) -> Unit,
) {
    val motionScale = LocalMotionScale.current
    val between = with(LocalDensity.current) { apart.roundToPx() }
    AnimatedContent(
        words,
        modifier.fadeBeside(apart),
        transitionSpec = { turn(initialState.turnTo(targetState), later, between, motionScale) },
        contentAlignment = Alignment.CenterStart,
        contentKey = contentKey,
        label = "Month name",
    ) { content(it) }
}

/** The old words leave ahead of the new ones like two pages, [between] apart. Without a direction they only fade. */
private fun AnimatedContentTransitionScope<MonthWords>.turn(
    by: Int,
    later: SlideDirection,
    between: Int,
    motionScale: Float,
): ContentTransform {
    val enter = fadeIn(textEnterSpec(motionScale))
    val exit = fadeOut(textExitSpec(motionScale))
    val resize = SizeTransform(clip = false) { _, _ -> textEnterSpec(motionScale) }
    if (by == 0) return enter togetherWith exit using resize
    val earlier = if (later == SlideDirection.Left) SlideDirection.Right else SlideDirection.Left
    val towards = if (by > 0) later else earlier
    val past = { full: Int -> full + full.sign * between }
    return (enter + slideIntoContainer(towards, textEnterSpec(motionScale), past))
        .togetherWith(exit + slideOutOfContainer(towards, textEnterSpec(motionScale), past)) using resize
}

/** Shows what turns past the sides for another [room], over which it fades out. Nothing stands there at rest. */
private fun Modifier.fadeBeside(room: Dp): Modifier =
    drawWithContent {
        val reach = room.toPx()
        val area = Rect(-reach, 0f, size.width + reach, size.height)
        drawContext.canvas.saveLayer(area, Paint())
        clipRect(area.left, area.top, area.right, area.bottom) { this@drawWithContent.drawContent() }
        inset(-reach, 0f) {
            drawEdgeFade(1f, reach, atEnd = false)
            drawEdgeFade(1f, reach, atEnd = true)
        }
        drawContext.canvas.restore()
    }
