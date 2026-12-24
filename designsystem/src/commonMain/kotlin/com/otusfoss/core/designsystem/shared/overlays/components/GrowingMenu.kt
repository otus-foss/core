package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.otusfoss.core.designsystem.theme.DimsApp
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.motionTween

/**
 * The menu of a button, which grows out of it while [open] and shrinks back into it, with the app
 * dimmed in step. Call it whether the menu is open or not. [content] places [items] in a [MenuPopup]
 * by how far the menu has grown, from 0 to 1, and is gone once it has closed.
 */
@Composable
internal fun <T> GrowingMenu(
    items: List<T>,
    open: Boolean,
    content: @Composable (shown: List<T>, progress: () -> Float) -> Unit,
) {
    val curve = if (open) MotionCurve.Standard else MotionCurve.Reverse
    val progress = animateFloatAsState(if (open) 1f else 0f, motionTween(curve = curve), label = "Growing menu")
    val visible by remember { derivedStateOf { progress.value > 0f } }
    // A picked row can change the items, such as Flag to Unflag. The menu leaves with the ones it had.
    var shown by remember { mutableStateOf(items) }
    if (open) shown = items
    if (!open && !visible) return
    DimsApp { progress.value }
    content(shown) { progress.value }
}
