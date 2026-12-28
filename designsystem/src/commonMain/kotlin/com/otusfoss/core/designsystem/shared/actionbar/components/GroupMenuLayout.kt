package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.window.PopupPositionProvider
import com.otusfoss.core.designsystem.shared.overlays.elements.PopupAlign
import com.otusfoss.core.designsystem.shared.overlays.elements.popupStart

/**
 * Measures the rows as wide as they need, but at least as wide as the group, and wide enough past
 * it to fit the curve and corner between them when they reach past it at all. Records the size as
 * the menu's [GroupMenu.panel] and places the rows at the shape's top. They are at most
 * [GroupMenu.headroom] tall.
 */
internal fun Modifier.panelWidth(
    menu: GroupMenu,
    room: Int,
    limit: Int,
): Modifier =
    layout { measurable, constraints ->
        val group = menu.group.width
        val natural = measurable.maxIntrinsicWidth(Constraints.Infinity)
        val width =
            when {
                natural <= group -> group
                natural < group + room -> group + room
                else -> natural
            }.coerceAtMost(maxOf(limit, group))
        // Bounded, so rows that do not fit above the group scroll.
        val placeable =
            measurable.measure(Constraints(minWidth = width, maxWidth = width, maxHeight = menu.headroom))
        menu.panel = IntSize(placeable.width, placeable.height)
        layout(constraints.constrainWidth(placeable.width), constraints.constrainHeight(placeable.height)) {
            placeable.placeRelative(0, 0)
        }
    }

/** Puts the popup's bottom start corner on the group's, so the group it draws covers the real one. */
internal object AtGroupBottom : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset =
        IntOffset(
            anchorBounds.popupStart(PopupAlign.Start, popupContentSize.width, layoutDirection),
            anchorBounds.bottom - popupContentSize.height,
        )
}
