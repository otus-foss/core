package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.toRect
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.overlays.PreviewTokens
import kotlin.math.roundToInt

/**
 * Places a preview's [card] where its row is, as far as the screen has room, and the [menu] under
 * it at the card's start, or beside it on a wide and short screen. As [position] opens, the card
 * grows out of [origin], the row's bounds in the window, and the menu follows its bottom edge.
 */
@Composable
internal fun PreviewLayout(
    position: PreviewPosition,
    origin: () -> Rect?,
    modifier: Modifier,
    card: @Composable () -> Unit,
    menu: @Composable () -> Unit,
) {
    Layout(listOf(card, menu), modifier) { (cards, menus), constraints ->
        val room = PreviewRoom(this, constraints)
        val menuPlaceable = menus.single().measure(room.menu())
        val cardPlaceable = cards.single().measure(room.card(menuPlaceable))
        val group = room.group(cardPlaceable, menuPlaceable)
        position.height = group.height
        layout(constraints.maxWidth, constraints.maxHeight) {
            val corner = coordinates?.positionInWindow() ?: Offset.Zero
            val row = { origin()?.translate(-corner) }
            val anchor = position.anchor ?: origin().also { position.anchor = it }
            val spare = (constraints.maxHeight - group.height).coerceAtLeast(0)
            val top = anchor?.let { (it.top - corner.y).roundToInt() } ?: (spare / 2)
            val at = IntOffset((constraints.maxWidth - group.width) / 2, top.coerceIn(0, spare))
            val places = room.places(at, group, cardPlaceable, menuPlaceable, layoutDirection)
            cardPlaceable.placeWithLayer(places.card.topLeft) { reveal(position, row(), places.card.toRect()) }
            menuPlaceable.placeWithLayer(places.menu.topLeft) { follow(position, row(), places) }
        }
    }
}

/** How the screen's [constraints] split between a preview's card and its menu. */
private class PreviewRoom(
    density: Density,
    private val constraints: Constraints,
) {
    private val gap = with(density) { PreviewTokens.edge.roundToPx() }
    private val maxWidth = with(density) { PreviewTokens.maxWidth.roundToPx() }
    private val maxHeight = with(density) { PreviewTokens.maxHeight.roundToPx() }
    private val minHeight = with(density) { PreviewTokens.minHeight.roundToPx() }
    private val beside =
        constraints.maxWidth > constraints.maxHeight &&
            constraints.maxHeight < with(density) { PreviewTokens.besideHeight.roundToPx() }

    fun menu(): Constraints {
        val height = if (beside) constraints.maxHeight else constraints.maxHeight - gap - minHeight
        return Constraints(maxWidth = constraints.maxWidth, maxHeight = height.coerceAtLeast(0))
    }

    fun card(menu: Placeable): Constraints {
        val width = if (beside) constraints.maxWidth - gap - menu.width else constraints.maxWidth
        val height = if (beside) constraints.maxHeight else constraints.maxHeight - gap - menu.height
        val fitted = width.coerceIn(0, maxWidth)
        return Constraints(minWidth = fitted, maxWidth = fitted, maxHeight = height.coerceIn(0, maxHeight))
    }

    fun group(
        card: Placeable,
        menu: Placeable,
    ): IntSize =
        if (beside) {
            IntSize(card.width + gap + menu.width, maxOf(card.height, menu.height))
        } else {
            IntSize(card.width, card.height + gap + menu.height)
        }

    /** Where both go in a [group] at [at], from the left; the menu keeps to the card's start or end side. */
    fun places(
        at: IntOffset,
        group: IntSize,
        card: Placeable,
        menu: Placeable,
        direction: LayoutDirection,
    ): PreviewPlaces {
        val menuStart = if (beside) IntOffset(card.width + gap, 0) else IntOffset(0, card.height + gap)

        fun placed(
            start: IntOffset,
            size: IntSize,
        ): IntRect {
            val x = if (direction == LayoutDirection.Ltr) start.x else group.width - start.x - size.width
            return IntRect(at + IntOffset(x, start.y), size)
        }
        return PreviewPlaces(
            placed(IntOffset.Zero, IntSize(card.width, card.height)),
            placed(menuStart, IntSize(menu.width, menu.height)),
        )
    }
}

/** Where the card and the menu rest. */
private class PreviewPlaces(
    val card: IntRect,
    val menu: IntRect,
)

/** The part of the card at [rest] that shows, on its way between the [row] and there. */
private fun PreviewPosition.shown(
    row: Rect?,
    rest: Rect,
): Rect = if (row == null || fadesInPlace) rest else lerp(row, rest, open)

/** Shows the card resting at [rest] as far as [position] has opened it out of the [row]. */
private fun GraphicsLayerScope.reveal(
    position: PreviewPosition,
    row: Rect?,
    rest: Rect,
) {
    val part = position.shown(row, rest)
    val grows = part != rest
    translationX = part.left - rest.left
    translationY = part.top - rest.top + position.pull * position.open
    alpha = if (grows) (position.open / PreviewTokens.SOLID).coerceAtMost(1f) else position.open
    clip = grows
    if (grows) shape = PartShape(part.size)
}

/** Fades the menu in with [position], in step with the bottom edge of the card that grows out of the [row]. */
private fun GraphicsLayerScope.follow(
    position: PreviewPosition,
    row: Rect?,
    places: PreviewPlaces,
) {
    val rest = places.card.toRect()
    translationY = position.shown(row, rest).bottom - rest.bottom + position.pull * position.open
    alpha = position.open
}

/** The top left [part] of whatever it clips, with the card's corners. */
private class PartShape(
    private val part: Size,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline = SmoothCornerShape(PreviewTokens.radius).createOutline(part, layoutDirection, density)
}
