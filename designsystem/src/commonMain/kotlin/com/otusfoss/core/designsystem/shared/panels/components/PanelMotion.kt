package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * How a [ContextPanel] moves: [collapse] reads a [PanelCollapse.progress] as a list scrolls it
 * away, and an [expansion] lets the user drag it taller, showing [expanded] in the room it grows
 * below its header row. Without an expansion the panel keeps its height. With [keepsAction], the
 * trailing action moves into the header row as the pills collapse, instead of leaving with them.
 */
public class PanelMotion private constructor(
    public val collapse: () -> Float,
    public val expansion: PanelExpansion?,
    public val keepsAction: Boolean,
    public val expanded: @Composable () -> Unit,
    public val restingHeight: Dp,
) {
    public constructor(
        collapse: () -> Float = { 0f },
        expansion: PanelExpansion? = null,
        keepsAction: Boolean = false,
        expanded: @Composable () -> Unit = {},
    ) : this(collapse, expansion, keepsAction, expanded, 0.dp)

    /**
     * This motion with the room below the header row always there, [height] tall, with [expanded]
     * in it, such as a week of days, and with the grab handle at its bottom while it has an expansion,
     * whose stops add to it.
     */
    public fun resting(height: Dp): PanelMotion = PanelMotion(collapse, expansion, keepsAction, expanded, height)
}
