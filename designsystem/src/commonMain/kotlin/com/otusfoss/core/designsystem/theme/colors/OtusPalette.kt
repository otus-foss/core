package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Every color [OtusColors] hands out. [ThemeChoice.palette] builds one from a theme and an accent;
 * [Otus] is the soft dark default.
 */
@Immutable
public data class OtusPalette(
    public val accentLight: Color,
    public val accentRegular: Color,
    public val accentDark: Color,
    public val bgLight: Color,
    public val bgRegular: Color,
    public val bgDark: Color,
    public val text1: Color,
    public val text2: Color,
    public val text3: Color,
    public val strokeBgDark: Color,
    public val isLight: Boolean = false,
) {
    /** Dims the page behind a sheet or the sidebar; callers apply their own alpha. */
    public val scrim: Color
        get() = Color.Black

    /** Text and symbols on [accentDark]: white, or black where the user picked a pale fill. */
    public val onAccent: Color
        get() = if (contrast(Color.White, accentDark) >= READABLE_TEXT) Color.White else Color.Black

    /**
     * The accent for a word on `bgDark` that must stay readable, or `text1` where the user picked a dimmer
     * one, or black or white where that is dim too.
     */
    public val readableAccent: Color
        get() = accentOn(bgDark)

    /** [readableAccent] for a word or number on [selectedFill], such as today's date while it is selected. */
    internal val accentOnSelected: Color
        get() = accentOn(selectedFill)

    private fun accentOn(surface: Color): Color =
        listOf(accentLight, text1).firstOrNull { contrast(it, surface) >= READABLE_TEXT }
            ?: listOf(Color.Black, Color.White).maxBy { contrast(it, surface) }

    /**
     * Fills a selected or current control that is not the screen's primary action, such as a
     * filter chip, a menu's current choice, or the sidebar's current folder, with `text1` on it.
     * The accent stays for primary actions, badges, the checks of selected rows, switches, and links.
     */
    public val selectedFill: Color
        get() = bgLight

    /**
     * The outline of the control panel and the action bar. They stand out from the page by their
     * color, so it is `bgDark` too, except in a theme whose surfaces look like its page, such as Black.
     */
    public val surfaceEdge: Color
        get() = if (contrast(bgDark, bgRegular) < VISIBLE_SURFACE) strokeBgDark else bgDark

    public companion object {
        /** The least contrast at which a surface stands out from the page without an outline. */
        private const val VISIBLE_SURFACE = 1.05f

        /** The least contrast for text, from WCAG AA. */
        private const val READABLE_TEXT = 4.5f

        public val Otus: OtusPalette = ThemeChoice().palette
    }
}
