package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction

/**
 * Opens [actions] in a [ContextMenu] where the finger is when [content] is held. They belong to
 * [item], such as an event's key, and the menu closes once another one is in its place. [content] gives
 * the `onHold` it gets to its own long press, or to a button that does the same; it is null without
 * [actions], so an element with nothing to offer does not answer to a hold. The app dims behind the
 * menu unless [dimsApp] is false, for a page whose own colors the user is judging.
 */
@Composable
public fun HoldMenu(
    item: Any,
    actions: List<UiAction>,
    modifier: Modifier = Modifier,
    dimsApp: Boolean = true,
    content: @Composable (onHold: (() -> Unit)?) -> Unit,
) {
    key(item) {
        var press by remember { mutableStateOf(Offset.Zero) }
        var menuAt by remember { mutableStateOf<Offset?>(null) }
        // The menu opens in this box, which has no padding, so a press point maps onto it directly.
        Box(modifier.onPressDown { press = it }) {
            content({ menuAt = press }.takeIf { actions.isNotEmpty() })
            menuAt?.let { at -> ContextMenu(actions, at, dimsApp, MenuLook.Held) { menuAt = null } }
        }
    }
}
