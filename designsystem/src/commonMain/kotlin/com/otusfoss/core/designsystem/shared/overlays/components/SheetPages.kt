package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.focusGroup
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalGraphicsContext
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.unit.Density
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

    /** Pages that just closed, fading out from their last frame. */
    val leaving = mutableStateListOf<LeavingPage>()

    /** The page on show; null while the sheet's own content shows. */
    val top: SheetPage? get() = open.lastOrNull()

    /** The top page's close, as Back runs it, or null when no page is open. */
    val closeTop: (() -> Unit)? get() = top?.let { page -> { page.close() } }
}

/**
 * One page: its [content] and what its own close and done run. They follow the sheet that opened it,
 * so read them when they run: a new one alone does not recompose the page.
 */
internal class SheetPage {
    var title by mutableStateOf("")
    var content: SheetContent by mutableStateOf({ _, _, _ -> })
    var close: () -> Unit = {}
    var done: () -> Unit = {}

    /** The page's last frame, kept so it can fade out after it leaves. */
    var layer: GraphicsLayer? = null
}

internal class LeavingPage(
    val layer: GraphicsLayer,
    val shown: Animatable<Float, *>,
)

/** The pages of the sheet whose content is composing; null outside sheets. */
internal val LocalSheetPages = staticCompositionLocalOf<SheetPages?> { null }

/** Makes [content] a page of [pages] for as long as this stays composed. */
@Composable
internal fun SheetPageOf(
    pages: SheetPages,
    title: String,
    onDismiss: () -> Unit,
    onDone: () -> Unit,
    content: SheetContent,
) {
    val page = remember { SheetPage() }
    page.title = title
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
    LeavingPages(pages)
    Layout(
        content = {
            Page(pages, shown = top == null, page = null) {
                CompositionLocalProvider(LocalSheetPages provides pages) { root() }
            }
            pages.open.forEach { page ->
                key(page) {
                    Page(pages, shown = page == top, page = page) {
                        CompositionLocalProvider(
                            LocalSheetPages provides pages,
                        ) { page.content(this, { page.close() }, { page.done() }, false) }
                    }
                }
            }
        },
        modifier =
            Modifier
                .clipToBounds()
                .drawWithContent {
                    pages.leaving.forEach { it.layer.drawFaded(this, it.shown.value) }
                    drawContent()
                },
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints) }
        val shown = placeables[if (top == null) 0 else placeables.lastIndex]
        target = shown.height
        // Content that grows by itself sets the height at once, so its own animation is not slowed.
        val sheetHeight = if (moving) height.value.roundToInt() else from ?: shown.height
        laidOut[0] = sheetHeight
        layout(shown.width, sheetHeight) { placeables.forEach { it.place(0, 0) } }
    }
}

/** Fades out each page that just left, then lets go of its frame. */
@Composable
private fun LeavingPages(pages: SheetPages) {
    val graphics = LocalGraphicsContext.current
    val spec = motionTween<Float>(MotionSpeed.Normal)
    // A sheet that closes in the middle of a fade still lets go of its frames.
    DisposableEffect(pages) {
        onDispose {
            pages.leaving.forEach { graphics.releaseGraphicsLayer(it.layer) }
            pages.leaving.clear()
        }
    }
    pages.leaving.forEach { leaving ->
        key(leaving) {
            LaunchedEffect(leaving) {
                leaving.shown.animateTo(0f, spec)
                pages.leaving -= leaving
                graphics.releaseGraphicsLayer(leaving.layer)
            }
        }
    }
}

/**
 * One page: fades and sharpens in when [shown], fades and blurs out when not, and is not placed
 * once hidden, so it takes no touches. A [page] records its frames, so it can fade out after it closes.
 */
@Composable
private fun Page(
    pages: SheetPages,
    shown: Boolean,
    page: SheetPage?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val graphics = LocalGraphicsContext.current
    val visible = remember { Animatable(if (page == null) 1f else 0f) }
    val spec = motionTween<Float>(MotionSpeed.Normal)
    LaunchedEffect(shown) { visible.animateTo(if (shown) 1f else 0f, spec) }
    val layer = remember(page) { page?.let { graphics.createGraphicsLayer().also { layer -> it.layer = layer } } }
    DisposableEffect(page) {
        onDispose {
            if (layer != null) pages.leaving += LeavingPage(layer, Animatable(visible.value))
        }
    }
    val drawn =
        if (layer == null) {
            Modifier.graphicsLayer {
                alpha = visible.value
                renderEffect = blur(visible.value)
            }
        } else {
            Modifier.drawWithContent {
                layer.record { this@drawWithContent.drawContent() }
                layer.drawFaded(this, visible.value)
            }
        }
    Column(
        Modifier
            .keyboardFocusFollows(shown, startsCovered = page != null)
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height) {
                    if (shown || visible.value > 0f) placeable.place(0, 0)
                }
            }.then(drawn),
        content = content,
    )
}

/**
 * Takes a keyboard's focus into a page as it comes on show, so it never stays on a covered one: into
 * a page just opened, and back to what opened it once that one closes. Touch leaves focus alone.
 */
@Composable
private fun Modifier.keyboardFocusFollows(
    shown: Boolean,
    startsCovered: Boolean,
): Modifier {
    val input = LocalInputModeManager.current
    val requester = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    var covered by remember { mutableStateOf(startsCovered) }
    LaunchedEffect(shown) {
        if (shown && covered && input.inputMode == InputMode.Keyboard) {
            // The page is placed again by the next frame, and a field that starts focused has it.
            withFrameNanos {}
            if (!focused) requester.requestFocus()
        }
        covered = !shown
    }
    return focusRequester(requester).onFocusChanged { focused = it.hasFocus }.focusRestorer().focusGroup()
}

/** Draws this page's frame at [shown]: 1 whole, 0 gone, blurred in between. */
private fun GraphicsLayer.drawFaded(
    scope: DrawScope,
    shown: Float,
) {
    alpha = shown
    renderEffect = scope.blur(shown)
    scope.drawLayer(this)
}

/** The page change's blur at [shown]: none when whole or gone, the most halfway. */
private fun Density.blur(shown: Float): BlurEffect? {
    val radius = SheetTokens.pageBlur.toPx() * (1f - abs(shown * 2f - 1f))
    return if (radius > 0f) BlurEffect(radius, radius, TileMode.Clamp) else null
}
