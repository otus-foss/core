package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The three roles one accent color plays in a theme: [fill] behind selected items, [regular] for
 * outlines, and [text] for accent text and rings.
 */
@Immutable
public data class AccentShades(
    public val fill: Color,
    public val regular: Color,
    public val text: Color,
)

/**
 * Derives [AccentShades] from [accent] so text stays readable on this theme: white, or [ThemeBase.text1]
 * on a dark theme, on [AccentShades.fill], and [AccentShades.text] on the page and raised surfaces, at
 * 4.5:1 or more. Otus blue takes the theme's hand-tuned [ThemeBase.otusBlue] where it has them.
 */
internal fun ThemeBase.accentShades(accent: Color): AccentShades = accentShades(accent, page, raised, text1)

/** [ThemeBase.accentShades] on surfaces the user may have changed. */
internal fun ThemeBase.accentShades(
    accent: Color,
    page: Color,
    raised: Color,
    text1: Color,
): AccentShades {
    val readable = { shade: Color -> contrast(shade, raised) >= MIN_CONTRAST && contrast(shade, page) >= MIN_CONTRAST }
    val tuned = otusBlue?.takeIf { accent == AccentPreset.OtusBlue.color && page.isLightPage == isLight }
    if (tuned != null) return tuned.copy(text = tuned.text.readableWhere(readable, page))
    val (hue, saturation, lightness) = accent.toHsl()
    val start = if (page.isLightPage) lightness else lightness * DARK_FILL_FACTOR
    val onFill = if (page.isLightPage) Color.White else text1
    val fill =
        firstFitting(start, -STEP, FILL_STEPS) { contrast(onFill, hslColor(hue, saturation, it)) >= MIN_CONTRAST }
    return AccentShades(
        fill = hslColor(hue, saturation, fill),
        regular = accent,
        text = accent.readableWhere(readable, page),
    )
}

/** This color, moved away from [page] until [readable] says it reads there. */
private fun Color.readableWhere(
    readable: (Color) -> Boolean,
    page: Color,
): Color {
    if (readable(this)) return this
    val (hue, saturation, lightness) = toHsl()
    val step = if (page.isLightPage) -STEP else STEP
    val found = firstFitting(lightness, step, TEXT_STEPS) { readable(hslColor(hue, saturation, it)) }
    return hslColor(hue, saturation, found)
}

/** The first of [count] lightness values from [start], [step] apart, that [fits]; else the next one. */
private fun firstFitting(
    start: Float,
    step: Float,
    count: Int,
    fits: (Float) -> Boolean,
): Float = (0 until count).asSequence().map { start + step * it }.firstOrNull(fits) ?: (start + step * count)

private const val MIN_CONTRAST = 4.5f
private const val STEP = 0.01f
private const val TEXT_STEPS = 60
private const val DARK_FILL_FACTOR = 0.78f
private const val FILL_STEPS = 60
