package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import kotlinx.coroutines.flow.first

/**
 * A page whose [content] a hardware keyboard can open what [expansion] grows from, at its first
 * stop, as a drag does for touch, while something in the page has focus. Alt and the down arrow
 * opens it and moves the focus to its first control. Alt and the up arrow or Escape closes it. Once
 * a panel opened this way is closed, by any way, the focus goes back to where it was; content inside
 * a scrolling list marks itself with [expansionReturnPoint] for that. The keys do nothing while not
 * [enabled].
 */
@Composable
public fun ExpansionKeys(
    expansion: PanelExpansion,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val page = remember { FocusRequester() }
    val marks = remember { ReturnMarks() }
    var opened by remember(expansion) { mutableStateOf(false) }
    var mark by remember { mutableStateOf<FocusRequester?>(null) }
    LaunchedEffect(expansion, opened) {
        if (!opened) return@LaunchedEffect
        // The room is composed once it has grown, and placed by the frame after.
        repeat(2) { withFrameNanos {} }
        expansion.room.requestFocus()
        snapshotFlow { expansion.stop }.first { it == 0 }
        // A marked row that has left the page takes no focus, so its list does.
        if (mark?.requestFocus() != true) page.restoreFocusedChild()
        opened = false
    }
    Box(
        modifier
            .focusRequester(page)
            .onKeyEvent { event ->
                if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val alt = event.isAltPressed
                when {
                    alt && event.key == Key.DirectionDown && !expansion.expanded -> {
                        mark = marks.focused
                        page.saveFocusedChild()
                        expansion.expandTo(1)
                        opened = true
                        true
                    }

                    expansion.expanded && (event.key == Key.Escape || (alt && event.key == Key.DirectionUp)) -> {
                        expansion.collapse()
                        true
                    }

                    else -> {
                        false
                    }
                }
            }.focusGroup(),
        propagateMinConstraints = true,
    ) {
        CompositionLocalProvider(LocalReturnMarks provides marks, content = content)
    }
}

/**
 * Marks a row of a scrolling list in an [ExpansionKeys] page, so that the focus returns to this row
 * rather than to the list's first.
 */
@Composable
public fun Modifier.expansionReturnPoint(): Modifier {
    val marks = LocalReturnMarks.current ?: return this
    val row = remember { FocusRequester() }
    return focusRequester(row)
        .onFocusChanged {
            if (it.hasFocus) {
                marks.focused = row
            } else if (marks.focused == row) {
                marks.focused = null
            }
        }.focusGroup()
}

/** The marked row that has the focus now. */
private class ReturnMarks {
    var focused: FocusRequester? = null
}

private val LocalReturnMarks = staticCompositionLocalOf<ReturnMarks?> { null }
