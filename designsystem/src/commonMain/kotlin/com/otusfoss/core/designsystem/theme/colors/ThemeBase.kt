package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * The page, surface, and text colors of a theme, before an accent is added. [page] becomes
 * `bgRegular`, [raised] `bgDark`, [light] `bgLight`, and [stroke] `strokeBgDark`.
 */
public enum class ThemeBase(
    public val page: Color,
    public val raised: Color,
    public val light: Color,
    public val stroke: Color,
    public val text1: Color,
    public val text2: Color,
    public val text3: Color,
    /** The hand-tuned shades of Otus blue. */
    internal val otusBlue: AccentShades,
) {
    /** Soft dark, the default. */
    Otus(
        page = Color(0xFF0E0E10),
        raised = Color(0xFF1A1A1D),
        light = Color(0xFF29292E),
        stroke = Color(0xFF26262A),
        text1 = Color(0xFFF4F4F5),
        text2 = Color(0xFFA6A6AE),
        text3 = Color(0xFF85858E),
        otusBlue = darkOtusBlue,
    ),

    /** Darker than [Otus], with surfaces closer together so the page reads as one calm plane. */
    Ink(
        page = Color(0xFF09090A),
        raised = Color(0xFF121214),
        light = Color(0xFF202023),
        stroke = Color(0xFF1B1B1E),
        text1 = Color(0xFFE3E4E5),
        text2 = Color(0xFFB9BABB),
        text3 = Color(0xFF86878A),
        otusBlue = darkOtusBlue,
    ),

    /** White pages with light gray surfaces. */
    Light(
        page = Color(0xFFFFFFFF),
        raised = Color(0xFFF4F4F6),
        light = Color(0xFFE8E8EB),
        stroke = Color(0xFFE9E9EC),
        text1 = Color(0xFF17171A),
        text2 = Color(0xFF5C5C65),
        text3 = Color(0xFF6E6E78),
        otusBlue =
            AccentShades(
                fill = Color(0xFF2C68D0),
                regular = Color(0xFF2C68D0),
                text = Color(0xFF245CBE),
            ),
    ),

    /** True black for OLED screens, after the X mobile app. */
    Black(
        page = Color(0xFF000000),
        raised = Color(0xFF000000),
        light = Color(0xFF2F3336),
        stroke = Color(0xFF2F3336),
        text1 = Color(0xFFE7E9EA),
        text2 = Color(0xFFA1A6AB),
        text3 = Color(0xFF7B8086),
        otusBlue = darkOtusBlue,
    ),
    ;

    /** This theme's own [color], before the user changes it; null for the accent's derived shades. */
    public fun color(color: ThemeColor): Color? =
        when (color) {
            ThemeColor.Page -> page
            ThemeColor.Raised -> raised
            ThemeColor.Controls -> light
            ThemeColor.Borders -> stroke
            ThemeColor.Text -> text1
            ThemeColor.SecondaryText -> text2
            ThemeColor.MutedText -> text3
            ThemeColor.AccentFill, ThemeColor.AccentOutline, ThemeColor.AccentText -> null
        }

    /** A light theme has dark text on bright pages. */
    public val isLight: Boolean
        get() = page.isLightPage
}

/** Otus blue in every dark theme, so the main button looks the same in all of them. */
private val darkOtusBlue =
    AccentShades(
        fill = Color(0xFF3A70B5),
        regular = Color(0xFF6CA6F5),
        text = Color(0xFF83B4F3),
    )

/** Whether a page of this color is bright enough to need dark text. */
internal val Color.isLightPage: Boolean
    get() = luminance() > HALF_LUMINANCE

private const val HALF_LUMINANCE = 0.5f
