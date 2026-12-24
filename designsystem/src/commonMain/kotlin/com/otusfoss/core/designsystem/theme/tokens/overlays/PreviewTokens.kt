package com.otusfoss.core.designsystem.theme.tokens.overlays

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens

/** The card a held row opens over its list, and the menu that belongs to it; see PreviewOverlay. */
internal object PreviewTokens {
    val radius: Dp = CornerTokens.surface
    val maxWidth: Dp = SheetTokens.maxWidth

    /** The space the card and its menu keep from the screen edges, and from each other. */
    val edge: Dp = PageTokens.floatInset
    val gap: Dp = 8.dp
    val menuWidth: Dp = 236.dp

    /** How much wider than the lifted card its row is on each side, which the card cuts off. */
    val rowOverhang: Dp = edge - PageTokens.pageInset

    /** The tallest the card grows, on a screen with room for it, before its content scrolls. */
    val maxHeight: Dp = 480.dp

    /** The room the menu leaves the card on a short screen, where the menu's rows scroll instead. */
    val minHeight: Dp = 160.dp

    /** On a wide screen shorter than this, such as a phone on its side, the menu sits beside the card. */
    val besideHeight: Dp = 480.dp

    /** The fade over the card's bottom edge, where its content is cut. */
    val fade: Dp = Sizes.edgeFade

    /** The fade under the card's header, no taller than the space a body leaves above its first line. */
    val topFade: Dp = PageTokens.pageInset

    /** How far the card has opened, from 0 to 1, when it is solid; before that it fades in over its row. */
    const val SOLID: Float = 0.3f

    /**
     * How long the menu takes no taps after it moved, so a tap aimed before that hits nothing. It is
     * shorter than the opening, so a menu that stays put is ready once it has opened.
     */
    const val MENU_SETTLE_MILLIS: Long = 200
}
