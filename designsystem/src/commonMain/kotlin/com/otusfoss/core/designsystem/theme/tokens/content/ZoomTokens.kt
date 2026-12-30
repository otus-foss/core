package com.otusfoss.core.designsystem.theme.tokens.content

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing

/** The zoomable pages of an open file. */
internal object ZoomTokens {
    val pageGap: Dp = Spacing.s

    /** The widest a page is at fit, so a wide window does not blow a document up. */
    val pageMaxWidth: Dp = 840.dp

    /** The outline of a page in a light theme, where a white page would melt into a white screen. */
    val pageEdge: Dp = 1.dp

    /** How far one notch of a mouse wheel or one press of an arrow key scrolls. */
    val scrollStep: Dp = 64.dp

    /** The largest zoom, as a multiple of the fit, and the one a double tap goes to. */
    const val MAX_ZOOM: Float = 5f
    const val DOUBLE_TAP_ZOOM: Float = 2.5f

    /** The furthest below the fit a pinch counts. */
    const val LOWEST_PINCH: Float = 0.5f

    /** How much of a pinch below the fit the pages follow before they settle back. */
    const val UNDER_ZOOM_GIVE: Float = 0.3f

    /** The zoom of one notch of a mouse wheel with Ctrl held. */
    const val WHEEL_ZOOM: Float = 1.2f

    /** The share of the screen that Page Up and Page Down scroll. */
    const val PAGE_KEY_SHARE: Float = 0.9f
}
