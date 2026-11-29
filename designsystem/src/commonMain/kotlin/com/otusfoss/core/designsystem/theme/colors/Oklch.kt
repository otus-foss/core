package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

/**
 * A color in OKLCH, Björn Ottosson's perceptual space: [lightness] from 0 to 1, [chroma] from 0
 * (grey) up, and [hue] in degrees. Equal steps in it look about equally far apart, which HSL does
 * not promise, so a shade halfway between two others also looks halfway.
 */
public data class Oklch(
    public val lightness: Float,
    public val chroma: Float,
    public val hue: Float,
)

/** This opaque color in OKLCH. */
public fun Color.toOklch(): Oklch {
    val r = red.toLinear()
    val g = green.toLinear()
    val b = blue.toLinear()
    val l = cbrt(LMS_R[0] * r + LMS_R[1] * g + LMS_R[2] * b)
    val m = cbrt(LMS_G[0] * r + LMS_G[1] * g + LMS_G[2] * b)
    val s = cbrt(LMS_B[0] * r + LMS_B[1] * g + LMS_B[2] * b)
    val lightness = LAB_L[0] * l + LAB_L[1] * m + LAB_L[2] * s
    val a = LAB_A[0] * l + LAB_A[1] * m + LAB_A[2] * s
    val bb = LAB_B[0] * l + LAB_B[1] * m + LAB_B[2] * s
    val hue = degrees(atan2(bb, a)).mod(HUE_TURN)
    return Oklch(lightness.toFloat(), hypot(a, bb).toFloat(), hue.toFloat())
}

/**
 * The opaque color for [color], rounded to 8 bits per channel. A color outside what a screen can
 * show keeps its lightness and hue and loses chroma until it fits.
 */
public fun oklchColor(color: Oklch): Color {
    val lightness = color.lightness.coerceIn(0f, 1f).toDouble()
    val hue = radians(color.hue.toDouble())
    val fits = { chroma: Double -> linearRgb(lightness, chroma, hue).all { it in -GAMUT_SLACK..1 + GAMUT_SLACK } }
    val chroma =
        if (fits(color.chroma.toDouble())) {
            color.chroma.toDouble()
        } else {
            // Halve the gap between a chroma that fits and one that does not.
            (1..GAMUT_STEPS)
                .fold(0.0 to color.chroma.toDouble()) { (low, high), _ ->
                    val middle = (low + high) / 2
                    if (fits(middle)) middle to high else low to middle
                }.first
        }
    val (r, g, b) = linearRgb(lightness, chroma, hue).map { it.coerceIn(0.0, 1.0).toSrgb() }
    return Color(Color(r, g, b).toArgb())
}

private fun linearRgb(
    lightness: Double,
    chroma: Double,
    hue: Double,
): List<Double> {
    val a = chroma * cos(hue)
    val b = chroma * sin(hue)
    val l = (lightness + LMS_L[0] * a + LMS_L[1] * b).pow(3)
    val m = (lightness + LMS_M[0] * a + LMS_M[1] * b).pow(3)
    val s = (lightness + LMS_S[0] * a + LMS_S[1] * b).pow(3)
    return listOf(RGB_R, RGB_G, RGB_B).map { row -> row[0] * l + row[1] * m + row[2] * s }
}

private fun Float.toLinear(): Double =
    toDouble().let {
        if (it <=
            SRGB_KNEE
        ) {
            it / SRGB_SLOPE
        } else {
            ((it + SRGB_OFFSET) / (1 + SRGB_OFFSET)).pow(SRGB_GAMMA)
        }
    }

private fun Double.toSrgb(): Float =
    (if (this <= LINEAR_KNEE) this * SRGB_SLOPE else (1 + SRGB_OFFSET) * pow(1 / SRGB_GAMMA) - SRGB_OFFSET).toFloat()

private fun degrees(radians: Double): Double = radians * HALF_TURN / PI

private fun radians(degrees: Double): Double = degrees * PI / HALF_TURN

// Ottosson's matrices, from https://bottosson.github.io/posts/oklab/.
private val LMS_R = doubleArrayOf(0.4122214708, 0.5363325363, 0.0514459929)
private val LMS_G = doubleArrayOf(0.2119034982, 0.6806995451, 0.1073969566)
private val LMS_B = doubleArrayOf(0.0883024619, 0.2817188376, 0.6299787005)
private val LAB_L = doubleArrayOf(0.2104542553, 0.7936177850, -0.0040720468)
private val LAB_A = doubleArrayOf(1.9779984951, -2.4285922050, 0.4505937099)
private val LAB_B = doubleArrayOf(0.0259040371, 0.7827717662, -0.8086757660)
private val LMS_L = doubleArrayOf(0.3963377774, 0.2158037573)
private val LMS_M = doubleArrayOf(-0.1055613458, -0.0638541728)
private val LMS_S = doubleArrayOf(-0.0894841775, -1.2914855480)
private val RGB_R = doubleArrayOf(4.0767416621, -3.3077115913, 0.2309699292)
private val RGB_G = doubleArrayOf(-1.2684380046, 2.6097574011, -0.3413193965)
private val RGB_B = doubleArrayOf(-0.0041960863, -0.7034186147, 1.7076147010)

private const val SRGB_KNEE = 0.04045
private const val LINEAR_KNEE = 0.0031308
private const val SRGB_SLOPE = 12.92
private const val SRGB_OFFSET = 0.055
private const val SRGB_GAMMA = 2.4
private const val HUE_TURN = 360.0
private const val HALF_TURN = 180.0
private const val GAMUT_SLACK = 0.0001
private const val GAMUT_STEPS = 16
