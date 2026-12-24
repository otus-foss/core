package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.Dialog
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.elements.Scrim
import com.otusfoss.core.designsystem.shared.pages.components.LastItem
import com.otusfoss.core.designsystem.shared.pages.components.ignoreTouches
import com.otusfoss.core.designsystem.shared.selection.components.DropdownPanel
import com.otusfoss.core.designsystem.shared.selection.components.dropdownHeight
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.tokens.overlays.MenuTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.PreviewTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/**
 * A look at a held list row over its dimmed list while [item] is set: a [card] that grows out of
 * [origin], the row's bounds in the window, and a menu of [actions] under it. The card is as tall as
 * its content, up to the room there is, and then its body scrolls. A tap on the card runs [onOpen].
 * A tap outside, Back, or a downward drag runs [onDismiss], and so does a menu action before its
 * own click. Each of them should clear [item]; the preview then keeps its last item while it
 * shrinks back onto the row, or fades where it is once the item opens as a page.
 */
@Composable
public fun <T : Any> PreviewOverlay(
    item: T?,
    origin: () -> Rect?,
    card: PreviewCard<T>,
    actions: (T) -> List<UiAction>,
    onOpen: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    val position = remember { PreviewPosition() }
    // The overlay stays on its page while closed, so the user may change the speed meanwhile.
    position.motionScale = LocalMotionScale.current
    val last = remember { LastItem<T>() }
    if (item != null) last.value = item
    LaunchedEffect(item != null) { if (item != null) position.show() else position.hide() }
    val shown = last.value ?: return
    if (item == null && !position.visible) return
    val menuRests = rememberMenuRests(position)
    val density = LocalDensity.current
    // The dialog's own window can be a pixel taller than the page, which would move a preview at its bottom.
    val pageHeight =
        with(density) {
            LocalWindowInfo.current.containerSize.height
                .toDp()
        }
    Dialog(onDismiss, properties = sheetDialogProperties()) {
        CompositionLocalProvider(LocalDensity provides density) {
            Scrim("Dismiss ${card.title}", position.dim, onDismiss)
            PreviewLayout(
                position,
                origin,
                Modifier
                    .heightIn(max = pageHeight)
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(PreviewTokens.edge)
                    .semantics { paneTitle = card.title },
                card = {
                    val open = {
                        position.fadesInPlace = true
                        onOpen(shown)
                    }
                    PreviewCardSurface(shown, card, open, Modifier.pulledAway(position, onDismiss))
                },
                menu = {
                    DropdownPanel(
                        if (card.lifts) MenuLook.Held else MenuLook.Raised,
                        Modifier
                            .pulledAway(position, onDismiss)
                            .ignoreTouches(!menuRests)
                            .width(MenuTokens.optionsMenuWidth)
                            .dropdownHeight(),
                    ) {
                        OptionsList(actions(shown).map { OptionsItem.Action(it) }, onDismiss)
                    }
                },
            )
        }
    }
}

/**
 * Whether the menu has stayed in place for a moment. A card that grows as its body loads moves it,
 * and a tap already on its way to one action would hit another, such as Delete.
 */
@Composable
private fun rememberMenuRests(position: PreviewPosition): Boolean {
    val rests by produceState(false, position) {
        snapshotFlow { position.height }.collectLatest {
            value = false
            delay(PreviewTokens.MENU_SETTLE_MILLIS)
            value = true
        }
    }
    return rests
}

/** Closes [position]'s preview by a downward drag, and takes no touches once it is closing. */
@Composable
private fun Modifier.pulledAway(
    position: PreviewPosition,
    onDismiss: () -> Unit,
): Modifier = ignoreTouches(position.closing).swipeToDismiss(position, onDismiss)
