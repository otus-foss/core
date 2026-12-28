package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.calendar.month.elements.CalendarDates
import com.otusfoss.core.designsystem.calendar.month.elements.DateGeometry
import com.otusfoss.core.designsystem.calendar.month.elements.DateGlyphs
import com.otusfoss.core.designsystem.calendar.month.elements.DateNames
import com.otusfoss.core.designsystem.calendar.month.elements.DatePage
import com.otusfoss.core.designsystem.calendar.month.elements.DatePose
import com.otusfoss.core.designsystem.calendar.month.elements.DateScene
import com.otusfoss.core.designsystem.calendar.month.elements.YearGeometry
import com.otusfoss.core.designsystem.calendar.month.elements.drawDates
import com.otusfoss.core.designsystem.calendar.month.elements.rememberDateSizes
import com.otusfoss.core.designsystem.shared.dates.elements.startOfWeek
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlin.math.roundToInt

/**
 * Where a page stands: [position] reads how far it is open, 0 for the week, 1 for the month, and 2
 * for the year, and [named] how far the month is open the other way, on its events. The insets say
 * where the grid sits. The year fills [yearHeight], or the page's own height without one, and a month
 * open on its events [namedHeight]. A grid that is not [dotted] keeps no room for dots. With
 * [namesSoon] the next drag may open the month, so its names are measured ahead of it.
 */
internal class DateStage(
    val position: () -> Float,
    val named: () -> Float = { 0f },
    val side: Dp = DateRoomTokens.sideInset,
    val top: Dp = DateRoomTokens.monthTop,
    val yearHeight: Dp? = null,
    val namedHeight: Dp? = null,
    val namesSoon: Boolean = false,
    val dotted: Boolean = true,
) {
    constructor(state: DateRoomState) : this(
        { state.position },
        { state.named },
        yearHeight = state.heights.yearContent,
        namedHeight = state.heights.eventsContent.takeIf { state.heights.fitNames },
        namesSoon = state.has(DateStop.Events),
    )
}

/** What a tap on a page does, and the screen reader [turns] that stand in for a swipe. */
internal class DateTaps(
    val onDay: (LocalDate) -> Unit = {},
    val onMonth: (YearMonth) -> Unit = {},
    val turns: List<CustomAccessibilityAction> = emptyList(),
)

/**
 * One drawn page of the week, month, or year, with its tappable days or months over it. The caller
 * measures the [glyphs] above its pages, which change their keys as the panel opens.
 */
@Composable
internal fun DatePageView(
    page: DatePage,
    dates: CalendarDates,
    stage: DateStage,
    glyphs: DateGlyphs,
    taps: DateTaps,
    modifier: Modifier = Modifier,
) {
    val sizes = rememberDateSizes(stage.dotted)
    val namedHeight = stage.namedHeight?.minus(stage.top)
    val names = remember(glyphs) { DateNames(glyphs) }
    val scene = remember(page, dates, sizes, glyphs, namedHeight) { DateScene(page, dates, sizes, names, namedHeight) }
    if (stage.namesSoon) MeasureNames(scene)
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val poses = DatePoses(density, rtl, scene, stage)
    val selection = rememberSelectionStart(page.selected.start, dates.weekStart)
    val yearly by remember(stage) { derivedStateOf { stage.position() >= MONTHS_FROM } }
    Box(modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize().clipToBounds()) {
            drawDates(scene, poses.at(size.width, size.height, selection()))
        }
        if (yearly) MonthTargets(scene, poses, taps) else DayTargets(scene, poses, stage, taps)
    }
}

/** Measures the names of [scene]'s events a few a frame, so the drag that shows them does not wait for it. */
@Composable
private fun MeasureNames(scene: DateScene) {
    LaunchedEffect(scene) {
        scene.places
            .flatMap { week -> week.places.filter { it.stays }.map { it.event.title } }
            .distinct()
            .chunked(NAMES_A_FRAME)
            .forEach { titles -> withFrameNanos { titles.forEach(scene.names::get) } }
    }
}

/** The geometry of a page at the position it is at; call [at] from layout or drawing. */
internal class DatePoses(
    private val density: Density,
    private val rtl: Boolean,
    private val scene: DateScene,
    private val stage: DateStage,
) {
    fun at(
        width: Float,
        height: Float,
        selectionStart: Float = 0f,
    ): DatePose {
        val position = stage.position()
        val grid = DateGeometry(density, scene, width, rtl, stage.side, stage.top, stage.named())
        // Never less than legible months take: what does not fit is scrolled to.
        val year = with(density) { maxOf(stage.yearHeight?.toPx() ?: height, scene.sizes.leastYear.toPx()) }
        return DatePose(
            grid,
            YearGeometry(density, grid, scene.monthIndex, year, scene.sizes.miniTitle),
            open = position.coerceIn(0f, 1f),
            shrunk = (position - 1f).coerceIn(0f, 1f),
            selectionStart = selectionStart,
        )
    }
}

/** The selected days' first as a number of days, which slides to a new day of the same week. */
@Composable
private fun rememberSelectionStart(
    day: LocalDate,
    weekStart: DayOfWeek,
): () -> Float {
    val target = day.toEpochDays().toFloat()
    val start = remember { Animatable(target) }
    val spec = motionTween<Float>()
    val sameWeek = { from: Float ->
        LocalDate.fromEpochDays(from.roundToInt()).startOfWeek(weekStart) == day.startOfWeek(weekStart)
    }
    LaunchedEffect(target) {
        if (sameWeek(start.value)) start.animateTo(target, spec) else start.snapTo(target)
    }
    return { if (sameWeek(start.value)) start.value else target }
}

/** How many names are measured in one frame, which takes a small part of it. */
private const val NAMES_A_FRAME = 4

/** Past this, the year's months take the taps in place of the days. */
private const val MONTHS_FROM = 1.5f
