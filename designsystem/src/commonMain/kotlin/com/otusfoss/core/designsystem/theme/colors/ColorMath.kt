package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import kotlin.math.max
import kotlin.math.min

/** An opaque color from HSL, rounded to 8 bits per channel; out-of-range values are clamped. */
public fun hslColor(
    hue: Float,
    saturation: Float,
    lightness: Float,
): Color {
    val exact = Color.hsl(hue.mod(HUE_TURN), saturation.coerceIn(0f, 1f), lightness.coerceIn(0f, 1f))
    // ARGB holds 8 bits per channel, so the round trip does the rounding.
    return Color(exact.toArgb())
}

public fun Color.toHsl(): Hsl {
    val high = max(red, max(green, blue))
    val low = min(red, min(green, blue))
    val lightness = (high + low) / 2
    val spread = high - low
    if (spread == 0f) return Hsl(hue = 0f, saturation = 0f, lightness)
    val saturation = if (lightness > HALF) spread / (2 - high - low) else spread / (high + low)
    val sector =
        when (high) {
            red -> (green - blue) / spread + if (green < blue) SECTORS else 0f
            green -> (blue - red) / spread + 2
            else -> (red - green) / spread + 4
        }
    return Hsl(sector * HUE_TURN / SECTORS, saturation, lightness)
}

/** The WCAG contrast ratio between two opaque colors, from 1 to 21. */
public fun contrast(
    first: Color,
    second: Color,
): Float {
    val firstLuminance = first.luminance()
    val secondLuminance = second.luminance()
    val lighter = max(firstLuminance, secondLuminance)
    val darker = min(firstLuminance, secondLuminance)
    return (lighter + CONTRAST_OFFSET) / (darker + CONTRAST_OFFSET)
}

/**
 * `text1` or `bgDark`, whichever contrasts more with [fill], for letters and symbols drawn on it.
 * Where neither reads as text on it, black or white does.
 */
internal fun readableOn(fill: Color): Color {
    val contrasting = { color: Color -> contrast(color, fill) }
    val own = listOf(OtusColors.text1, OtusColors.bgDark).maxBy(contrasting)
    return if (contrasting(own) >= TEXT_CONTRAST) own else listOf(Color.Black, Color.White).maxBy(contrasting)
}

/** The color as `#RRGGBB`, upper case. */
public fun Color.toHex(): String = "#" + (toArgb() and RGB_MASK).toString(HEX).padStart(HEX_DIGITS, '0').uppercase()

/** Reads `#RRGGBB` or `RRGGBB`; null for anything else. */
public fun parseHexColor(text: String): Color? =
    text
        .trim()
        .removePrefix("#")
        .takeIf { it.length == HEX_DIGITS && it.all { char -> char.isDigit() || char.lowercaseChar() in 'a'..'f' } }
        ?.toLong(HEX)
        ?.let { Color(OPAQUE or it) }

private const val HUE_TURN = 360f
private const val SECTORS = 6f
private const val HALF = 0.5f
private const val CONTRAST_OFFSET = 0.05f
private const val TEXT_CONTRAST = 4.5f
private const val RGB_MASK = 0xFFFFFF
private const val HEX = 16
private const val HEX_DIGITS = 6
private const val OPAQUE = 0xFF000000L
