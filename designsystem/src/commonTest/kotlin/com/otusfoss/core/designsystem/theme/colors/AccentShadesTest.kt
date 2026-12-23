package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AccentShadesTest {
    @Test
    fun otusBlueTakesTheHandTunedShadesOnOtusAndLight() {
        assertEquals(Color(0xFF3A70B5), OtusPalette.Otus.accentDark)
        assertEquals(Color(0xFF6CA6F5), OtusPalette.Otus.accentRegular)
        assertEquals(Color(0xFF83B4F3), OtusPalette.Otus.accentLight)
        assertEquals(Color(0xFF2C68D0), ThemeChoice(ThemeBase.Light).palette.accentDark)
        assertEquals(Color(0xFF245CBE), ThemeChoice(ThemeBase.Light).palette.accentLight)
    }

    @Test
    fun inkAndBlackDeriveTheirOtusBlue() {
        listOf(ThemeBase.Ink, ThemeBase.Black).forEach {
            assertEquals(AccentPreset.OtusBlue.color, it.accentShades(AccentPreset.OtusBlue.color).regular, it.name)
        }
    }

    @Test
    fun aNewPageColorKeepsTheHandTunedFill() {
        val choice = ThemeChoice().withColor(ThemeColor.Page, Color(0xFF3A3A3E))
        assertEquals(OtusPalette.Otus.accentDark, choice.palette.accentDark)
        assertTrue(contrast(choice.palette.accentLight, choice.palette.bgRegular) >= READABLE)
    }

    @Test
    fun textOnTheAccentIsWhiteUntilTheFillIsPale() {
        assertEquals(Color.White, OtusPalette.Otus.onAccent)
        val pale = ThemeChoice().withColor(ThemeColor.AccentFill, Color(0xFFD8E2F0))
        assertEquals(Color.Black, pale.palette.onAccent)
    }

    @Test
    fun everyPresetStaysReadableInEveryTheme() {
        ThemeBase.entries.forEach { base ->
            AccentPreset.entries.forEach { preset ->
                val shades = base.accentShades(preset.color)
                val where = "${preset.name} on ${base.name}"
                assertTrue(contrast(Color.White, shades.fill) >= READABLE, "fill under white, $where")
                assertTrue(contrast(shades.text, base.page) >= READABLE, "text on the page, $where")
                assertTrue(contrast(shades.text, base.raised) >= READABLE, "text on raised surfaces, $where")
                if (preset != AccentPreset.OtusBlue) assertEquals(preset.color, shades.regular, "outline, $where")
            }
        }
    }

    @Test
    fun aLightThemeGetsAStrongFillAndADarkerText() {
        val orange = AccentPreset.Orange.color
        val shades = ThemeBase.Light.accentShades(orange)
        assertTrue(shades.fill.toHsl().lightness <= orange.toHsl().lightness)
        assertTrue(shades.text.toHsl().lightness < orange.toHsl().lightness)
    }

    @Test
    fun aDarkColorIsLightenedForTextOnBlack() {
        val navy = Color(0xFF1A2B6D)
        val shades = ThemeBase.Black.accentShades(navy)
        assertTrue(shades.text.toHsl().lightness > navy.toHsl().lightness)
    }

    @Test
    fun aReadableColorIsLeftAsPicked() {
        val sky = AccentPreset.Sky.color
        val shades = ThemeBase.Black.accentShades(sky)
        assertEquals(sky, shades.text)
    }

    @Test
    fun thePaletteTakesTheThemeSurfacesAndTheAccentShades() {
        val choice = ThemeChoice(ThemeBase.Ink).withAccent(AccentPreset.Green.color)
        val palette = choice.palette
        assertEquals(ThemeBase.Ink.page, palette.bgRegular)
        assertEquals(ThemeBase.Ink.raised, palette.bgDark)
        assertEquals(choice.shades.fill, palette.accentDark)
        assertEquals(choice.shades.text, palette.accentLight)
        assertFalse(palette.isLight)
        assertTrue(ThemeChoice(ThemeBase.Light).palette.isLight)
    }

    @Test
    fun hexCodesRoundTrip() {
        assertEquals("#C75E38", Color(0xFFC75E38).toHex())
        assertEquals(Color(0xFFC75E38), parseHexColor("#c75e38"))
        assertEquals(Color(0xFF000000), parseHexColor(" 000000 "))
        assertNull(parseHexColor("#C75E3"))
        assertNull(parseHexColor("#C75E3G"))
    }

    @Test
    fun hslRoundTripsThroughColors() {
        val hsl = Color(0xFFC75E38).toHsl()
        assertEquals(Color(0xFFC75E38), hslColor(hsl.hue, hsl.saturation, hsl.lightness))
    }

    private companion object {
        const val READABLE = 4.5f
    }
}
