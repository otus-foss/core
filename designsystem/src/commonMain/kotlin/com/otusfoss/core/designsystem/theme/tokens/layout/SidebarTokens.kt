package com.otusfoss.core.designsystem.theme.tokens.layout

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.typography.TypeScale

internal object SidebarTokens {
    /** The page stays visible beyond it. */
    val width = 340.dp

    /** On a narrow screen the sidebar shrinks so at least this much of the page stays visible. */
    val pageVisible = 56.dp
    val inset = 8.dp
    val entryPadding = 12.dp
    val entryRadius = CornerTokens.row

    /** Every row, so each is a full touch target. */
    val entryHeight = Sizes.touchTarget
    val iconSize = 22.dp
    val iconGap = 14.dp

    /** The expand button at the end of a folder row with subfolders. */
    val expandButton = 32.dp

    /** Captions, counts, and the subtitle under the title. */
    val detailSize = TypeScale.label
    val detailLineHeight = 20.sp

    /** Above and below a [SidebarCaption][com.otusfoss.core.designsystem.shared.sidebar.elements.SidebarCaption]. */
    val captionTop = 18.dp
    val captionBottom = 4.dp

    /** Each nesting level moves an entry's icon and name one icon toward the trailing edge. */
    val nestIndent = iconSize
    const val SCRIM_ALPHA = 0.65f

    /** Between the header's avatars and its title. */
    val headerGap = 10.dp

    /** The tick inside a shown calendar's disc, and the ring of a hidden one. */
    val calendarTick = 14.dp
    val calendarRing = 2.5.dp

    /** One mailbox in the grid: its icon over a short label. */
    val tileHeight = 68.dp
    const val TILE_COLUMNS = 3
    val tileLabelGap = 4.dp

    /**
     * A count on a tile's icon, ringed in the surface color so it stands clear.
     * The ring sits outside a fill the size of the filter button's count, so both counts read alike.
     */
    val badgeRing = 2.dp
    val badgeHeight = 16.dp + badgeRing * 2
    val badgePadding = 4.dp + badgeRing
    val badgeSize = 10.sp

    /** The gap between mailbox tiles. */
    val tileGap = 8.dp

    /** A tile in the tile editor: its icon over its name, at its start. */
    val editorTileHeight = 92.dp
    val editorTileRadius = 22.dp
    val editorTilePadding = 20.dp

    /** The minus that removes a pinned mailbox, its icon, and how far it sticks out above a tile. */
    val removeBadge = 26.dp
    val removeIcon = 16.dp
    val removeRise = 8.dp

    /** In the tile editor, the arc on a tile's bottom-end corner that resizes it. */
    val resizeArc = 12.dp
    val resizeStroke = 3.dp
    val resizeInset = 4.dp

    /** In the tile editor, a lifted tile grows by this factor and tilts by these degrees. */
    const val LIFTED_SCALE = 1.04f
    const val LIFTED_TILT = 3f

    /** The owl in the footer, at the sidebar's bottom edge. */
    val owlHeight = 40.dp

    /**
     * Space before and under the footer owl. The art leaves room around the owl's body, more below it
     * than beside it, so with these the body starts where the rows' icons do and sits as far from the
     * bottom as from the leading edge.
     */
    val owlStartGap = 10.dp
    val owlBottomGap = 14.dp

    /**
     * The circled arrow before the version in the footer when a newer build is out. While the
     * update downloads, a ring of [updateRing] fills around the circle.
     */
    val updateBadge = 24.dp
    val updateIcon = 16.dp
    val updateRing = 2.dp

    /** A swipe released faster than this, per second, opens or closes the sidebar regardless of position. */
    val flingVelocity = 400.dp
}
