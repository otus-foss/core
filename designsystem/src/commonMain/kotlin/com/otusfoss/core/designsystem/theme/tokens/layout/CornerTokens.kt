package com.otusfoss.core.designsystem.theme.tokens.layout

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.overlays.MenuTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens

/**
 * The corner radii every part rounds to. Feature tokens such as
 * [SheetTokens][com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens] and
 * [MenuTokens][com.otusfoss.core.designsystem.theme.tokens.overlays.MenuTokens] name their corner by one of
 * these steps, so the scale changes here. A part inside another,
 * such as a menu row, takes the outer radius minus its inset instead of a step. Pills, avatars,
 * and circles, such as the action bar and the formatting row, round to about half their height
 * and take no step.
 */
internal object CornerTokens {
    /** How far each corner eases into its edges, as in Figma's corner smoothing; 0.6 matches iOS. */
    const val SMOOTHING: Float = 0.6f

    /** Where selected entries of a list meet. */
    val tiny: Dp = 4.dp

    /** Compact rule chips and the bars of a theme sketch. */
    val small: Dp = 8.dp

    /**
     * Chips, value buttons, and tokens, such as recipients, quotes, and dates, and the ends of a
     * date range in the calendar.
     */
    val chip: Dp = 10.dp

    /** Search fields and theme cards. */
    val button: Dp = 15.dp

    /** The control panel at the top of a page, and the filter panel that grows out of it. */
    val panel: Dp = 16.dp

    /** The lower corners of the control panel, which runs across the whole page. */
    val page: Dp = 26.dp

    /** Rows and cards inside pages, menus, and sheets, and sidebar entries. */
    val row: Dp = 18.dp

    /** Nudge cards. */
    val large: Dp = 20.dp

    /** Menus, dropdowns, and the top corners of sheets and dialogs. */
    val surface: Dp = 22.dp
}
