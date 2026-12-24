package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.PopupPositionProvider
import com.otusfoss.core.designsystem.shared.overlays.components.MenuLook
import com.otusfoss.core.designsystem.shared.overlays.components.MenuPopup
import com.otusfoss.core.designsystem.shared.overlays.components.menuSurface
import com.otusfoss.core.designsystem.shared.overlays.elements.PopupAlign
import com.otusfoss.core.designsystem.shared.overlays.elements.keptInside
import com.otusfoss.core.designsystem.shared.overlays.elements.popupStart
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.MenuTokens

/**
 * A list that opens under the element it is called from, such as the addresses under a Send-from
 * pill. It lines up with the element's start, or its end when [alignEnd], and opens above it when
 * there is no room below, and scrolls when it is taller than the room it has, such as above the
 * keyboard. [width] fixes its width; without it the list spans the window, inside
 * the menu edge. A tap outside or Back runs [onDismiss]. A dropdown that must leave the keyboard
 * to a field, such as suggestions while typing, is not [focusable]: it stays open while the user
 * types, and the field closes it. It unrolls as it opens, and its height animates as its rows
 * change. A [header], such as a search field, stays at the top while the rows under it scroll.
 */
@Composable
public fun Dropdown(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    alignEnd: Boolean = false,
    width: Dp? = null,
    focusable: Boolean = true,
    header: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val position = rememberBelowAnchor(alignEnd)
    val windowWidth = LocalWindowInfo.current.containerSize.width
    val window = with(LocalDensity.current) { windowWidth.toDp() }
    MenuPopup(position, onDismiss, focusable, origin = { position.origin }) {
        DropdownPanel(
            modifier
                .width(width ?: (window - MenuTokens.edge * 2))
                .heightIn(max = position.maxHeight()),
            header,
            content,
        )
    }
}

/**
 * The box a [Dropdown] shows its rows in: the menu surface, an optional [header] that stays put,
 * and rows that scroll, fading at the bottom while there are more, its height animating as they
 * change. A screen that places the list itself, such as suggestions pinned above a field in a
 * sheet, draws this without the popup.
 */
@Composable
public fun DropdownPanel(
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
): Unit = DropdownPanel(MenuLook.Outlined, modifier, header, content)

/** A [DropdownPanel] with the [look] of the menu it is part of. */
@Composable
internal fun DropdownPanel(
    look: MenuLook,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .heightIn(max = MenuTokens.dropdownMaxHeight)
            .animateContentSize(motionTween(MotionSpeed.Fast))
            .menuSurface(look),
    ) {
        header?.let {
            Box(Modifier.padding(start = MenuTokens.inset, top = MenuTokens.inset, end = MenuTokens.inset)) { it() }
        }
        // Rows sit inside the panel's inset, so their fills round to match its corners.
        CompositionLocalProvider(LocalPickRowShape provides SmoothCornerShape(MenuTokens.radius - MenuTokens.inset)) {
            val scroll = rememberScrollState()
            Column(
                Modifier
                    .weight(1f, fill = false)
                    .fadeMoreBelow(scroll)
                    .verticalScroll(scroll)
                    .selectableGroup()
                    .padding(MenuTokens.inset),
                content = content,
            )
        }
    }
}

/** Fades the last row in view while [scroll] has more below, since rows can end right at the edge. */
private fun Modifier.fadeMoreBelow(scroll: ScrollState): Modifier =
    graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val fade = Sizes.touchTarget.toPx().coerceIn(1f, size.height.coerceAtLeast(1f))
            val shown = ((scroll.maxValue - scroll.value) / fade).coerceIn(0f, 1f)
            val colors = listOf(Color.Black, Color.Black.copy(alpha = 1f - shown))
            val start = size.height - fade
            drawRect(
                Brush.verticalGradient(colors, startY = start, endY = size.height),
                topLeft = Offset(0f, start),
                blendMode = BlendMode.DstIn,
            )
        }

@Composable
internal fun rememberBelowAnchor(alignEnd: Boolean): BelowAnchor {
    val density = LocalDensity.current
    return remember(alignEnd, density) {
        with(density) {
            BelowAnchor(
                alignEnd,
                gap = PanelTokens.cutoutGap.roundToPx(),
                edge = MenuTokens.edge.roundToPx(),
                minRoom = MenuTokens.dropdownMinRoom.roundToPx(),
            )
        }
    }
}

/** The tallest a dropdown at this anchor gets before its rows scroll. */
@Composable
internal fun BelowAnchor.maxHeight(): Dp =
    minOf(MenuTokens.dropdownMaxHeight, with(LocalDensity.current) { room.toDp() })

/**
 * Puts the popup under the anchor, or above it when only that fits, [edge] pixels inside the window's
 * sides. [room] is the height the popup may take: the space below while it holds at least [minRoom],
 * else the larger side.
 */
internal class BelowAnchor(
    private val alignEnd: Boolean,
    private val gap: Int,
    private val edge: Int,
    private val minRoom: Int,
) : PopupPositionProvider {
    var room by mutableIntStateOf(Int.MAX_VALUE)
        private set

    /** The corner that touches the anchor, which the dropdown grows from. */
    var origin by mutableStateOf(TransformOrigin(if (alignEnd) 1f else 0f, 0f))
        private set

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val roomBelow = windowSize.height - edge - anchorBounds.bottom - gap
        val roomAbove = anchorBounds.top - gap - edge
        room = if (roomBelow >= minRoom) roomBelow else maxOf(roomBelow, roomAbove)
        val align = if (alignEnd) PopupAlign.End else PopupAlign.Start
        val x = anchorBounds.popupStart(align, popupContentSize.width, layoutDirection)
        val below = anchorBounds.bottom + gap
        val above = anchorBounds.top - gap - popupContentSize.height
        val fitsBelow = below + popupContentSize.height <= windowSize.height - edge
        // Never over the anchor: with room on neither side, such as while the keyboard is up, it
        // opens below and moves once the window grows again.
        val y = if (fitsBelow || above < edge) below else above
        origin = TransformOrigin(if (alignEnd) 1f else 0f, if (y == below) 0f else 1f)
        return IntOffset(x.keptInside(popupContentSize.width, windowSize.width, edge), y)
    }
}
