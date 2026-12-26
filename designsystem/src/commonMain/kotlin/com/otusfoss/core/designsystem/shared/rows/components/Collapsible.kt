package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.theme.motion.motionTween

/**
 * [content] that unfolds and fades in while [expanded], and folds back when it is not, at the speed of
 * the [com.otusfoss.core.designsystem.shared.sidebar.elements.SidebarExpandButton] chevron. Use it for the
 * rows nested under a collapsible row, or a part that comes and goes, such as the panel's chip rail. It
 * unfolds [from] its top edge downward, or from its bottom edge upward where the row it belongs to is
 * under it.
 */
@Composable
public fun Collapsible(
    expanded: Boolean,
    modifier: Modifier = Modifier,
    from: Alignment.Vertical = Alignment.Top,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        expanded,
        modifier,
        enter = expandVertically(motionTween(), expandFrom = from) + fadeIn(motionTween()),
        exit = shrinkVertically(motionTween(), shrinkTowards = from) + fadeOut(motionTween()),
        label = "Collapsible rows",
    ) { content() }
}

/**
 * [Collapsible] with the [content] for a [value], such as a notice that comes and goes. Once the value
 * is null, its last one folds away.
 */
@Composable
public fun <T : Any> CollapsibleValue(
    value: T?,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    var last by remember { mutableStateOf(value) }
    if (value != null) last = value
    Collapsible(expanded = value != null, modifier) { last?.let { content(it) } }
}
