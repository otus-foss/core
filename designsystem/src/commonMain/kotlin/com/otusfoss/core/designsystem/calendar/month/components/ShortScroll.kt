package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp

/**
 * Gives the content [short] more height than the room it is in, and scrolls it there with [scroll].
 * The room's height changes on every frame of a drag, so it is read in layout. Without [enabled]
 * the content takes no drags.
 */
internal fun Modifier.scrollWhenShort(
    scroll: ScrollState,
    enabled: Boolean,
    short: () -> Dp,
): Modifier {
    var room = 0
    return layout { measurable, constraints ->
        room = constraints.maxHeight
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }.verticalScroll(scroll, enabled)
        .layout { measurable, constraints ->
            val height = room + short().roundToPx()
            val placeable = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
            layout(placeable.width, height) { placeable.place(0, 0) }
        }
}
