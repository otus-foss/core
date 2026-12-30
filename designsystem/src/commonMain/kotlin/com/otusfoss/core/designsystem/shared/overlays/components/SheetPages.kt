package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.shared.pages.components.ignoreTouches
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import kotlin.math.abs
import kotlin.math.roundToInt

/** A sheet's content, as [SheetSurface] gets it: `close`, `done`, and whether it is closing. */
internal typealias SheetContent = @Composable ColumnScope.(
    close: () -> Unit,
    done: () -> Unit,
    closing: Boolean,
) -> Unit

/**
 * The pages of one open sheet. A sheet opened from inside an open sheet's content does not open a
 * second sheet: it becomes a page of this one, shown in its place until it closes.
 */
internal class SheetPages {
    val open = mutableStateListOf<SheetPage>()

    /** The page on show; null while the sheet's own content shows. A closing page is no longer on show. */
    val top: SheetPage? get() = open.lastOrNull { !it.closing }

    /** The top page's close, as Back runs it, or null when no page is open. */
    val closeTop: (() -> Unit)? get() = top?.let { page -> { page.leave { page.close() } } }
}

/**
 * One page: its [content] and what its own close and done run. They follow the sheet that opened it,
 * so read them when they run: a new one alone does not recompose the page. Like a sheet, which slides
 * away before it runs either, a page fades out first, so its content is whole while it goes.
 */
internal class SheetPage {
    var content: SheetContent by mutableStateOf({ _, _, _ -> })
    var close: () -> Unit = {}
    var done: () -> Unit = {}

    /** What the page runs once it has faded out; null until it starts to close. */
    var leaving: (() -> Unit)? by mutableStateOf(null)
        private set

    val closing: Boolean get() = leaving != null

    /** Fades the page out, then runs [then]. The first action wins. */
    fun leave(then: () -> Unit) {
        if (!closing) leaving = then
    }
}

/** The pages of the sheet whose content is composing; null outside sheets. */
internal val LocalSheetPages = staticCompositionLocalOf<SheetPages?> { null }

/** Makes [content] a page of [pages] for as long as this stays composed. */
@Composable
internal fun SheetPageOf(
    pages: SheetPages,
    onDismiss: () -> Unit,
    onDone: () -> Unit,
    content: SheetContent,
) {
    val page = remember { SheetPage() }
    page.content = content
    page.close = onDismiss
    page.done = onDone
    DisposableEffect(page) {
        pages.open += page
        onDispose { pages.open -= page }
    }
}

/**
 * Shows the top page of [pages], or [root] while none is open. A page change cross-fades the two
 * with a blur and moves the sheet's height to the new page's, at the Animations speed. Pages under
 * the top stay composed, so their state survives, but take no space or touches. [held] stops
 * holding the sheet's height while it moves, so a shorter page can shrink the sheet.
 */
@Composable
internal fun SheetPagesHost(
    pages: SheetPages,
    held: HeldHeight,
    root: @Composable ColumnScope.() -> Unit,
) {
    val top = pages.top
    val height = remember { Animatable(0f) }
    var target by remember { mutableIntStateOf(0) }
    var moving by remember { mutableStateOf(false) }
    // The height the sheet moves from, set as the page changes so no frame shows the new height early.
    var from by remember { mutableStateOf<Int?>(null) }
    var shownTop by remember { mutableStateOf(top) }
    val laidOut = remember { IntArray(1) }
    if (top != shownTop) {
        shownTop = top
        from = laidOut[0]
    }
    val spec = motionTween<Float>(MotionSpeed.Normal)
    LaunchedEffect(top) {
        val start = from ?: return@LaunchedEffect
        held.release()
        height.snapTo(start.toFloat())
        moving = true
        do {
            val end = target
            height.animateTo(end.toFloat(), spec)
        } while (target != end)
        moving = false
        from = null
        held.hold()
    }
    Layout(
        content = {
            Page(
                shown = top == null,
                page = null,
            ) { CompositionLocalProvider(LocalSheetPages provides pages) { root() } }
            pages.open.forEach { page ->
                key(page) {
                    Page(shown = page == top, page = page) {
                        CompositionLocalProvider(LocalSheetPages provides pages) {
                            // Not marked closing, which would grey the header's Done as the page fades.
                            page.content(this, { page.leave { page.close() } }, { page.leave { page.done() } }, false)
                        }
                    }
                }
            }
        },
        modifier = Modifier.clipToBounds(),
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints) }
        // The root comes first, and a closing page can still follow the one on show.
        val shown = placeables[pages.open.indexOf(top) + 1]
        target = shown.height
        // Content that grows by itself sets the height at once, so its own animation is not slowed.
        val sheetHeight = if (moving) height.value.roundToInt() else from ?: shown.height
        laidOut[0] = sheetHeight
        layout(shown.width, sheetHeight) { placeables.forEach { it.place(0, 0) } }
    }
}

/**
 * One page: fades and sharpens in when [shown], fades and blurs out when not, and is not placed
 * once hidden, so it takes no touches. A [page] that is closing takes none while it fades either.
 */
@Composable
private fun Page(
    shown: Boolean,
    page: SheetPage?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val visible = remember { Animatable(if (page == null) 1f else 0f) }
    val spec = motionTween<Float>(MotionSpeed.Normal)
    val leaving = page?.leaving
    LaunchedEffect(shown, leaving) {
        visible.animateTo(if (shown) 1f else 0f, spec)
        leaving?.invoke()
    }
    Column(
        Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height) {
                    if (shown || visible.value > 0f) placeable.place(0, 0)
                }
            }.graphicsLayer {
                alpha = visible.value
                renderEffect = blur(visible.value)
            }.ignoreTouches(leaving != null),
        content = content,
    )
}

/** The page change's blur at [shown]: none when whole or gone, the most halfway. */
private fun Density.blur(shown: Float): BlurEffect? {
    val radius = SheetTokens.pageBlur.toPx() * (1f - abs(shown * 2f - 1f))
    return if (radius > 0f) BlurEffect(radius, radius, TileMode.Clamp) else null
}
