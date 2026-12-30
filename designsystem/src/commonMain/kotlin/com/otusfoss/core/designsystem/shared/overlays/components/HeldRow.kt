package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.tokens.overlays.PreviewTokens

/**
 * A flat [row] that lifts off its page while it is held, with [actions] in a menu under it. The rest
 * of the app dims, bars included. The row shows [item], such as an event's key, and lies down
 * once another one is in its place. [row] gives the `onHold` it gets to its own long press; it is null
 * without [actions], and for the lifted row itself. Screen readers hear [title] as the row lifts. A
 * tap on the lifted row runs [onOpen], as one on the row does.
 *
 * An element that is not a full row, such as a block of a grid, takes a [HoldMenu] instead.
 */
@Composable
public fun HeldRow(
    item: Any,
    title: String,
    actions: List<UiAction>,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    row: @Composable (onHold: (() -> Unit)?) -> Unit,
) {
    key(item) {
        var held by remember { mutableStateOf(false) }
        val place = remember { RowPlace() }
        val overhang = with(LocalDensity.current) { PreviewTokens.rowOverhang.toPx() }
        Box(modifier.onGloballyPositioned { place.coordinates = it }) {
            row({ held = true }.takeIf { actions.isNotEmpty() })
            PreviewOverlay(
                item = Unit.takeIf { held },
                origin = { place.bounds()?.let { Rect(it.left + overhang, it.top, it.right - overhang, it.bottom) } },
                card = PreviewCard(title, header = { row(null) }, lifts = true),
                actions = { actions },
                onOpen = {
                    held = false
                    onOpen()
                },
                onDismiss = { held = false },
            )
        }
    }
}

/** Where a row is in the window, read only when it lifts, so scrolling does not recompose it. */
private class RowPlace {
    var coordinates: LayoutCoordinates? = null

    fun bounds(): Rect? = coordinates?.takeIf { it.isAttached }?.boundsInWindow()
}
