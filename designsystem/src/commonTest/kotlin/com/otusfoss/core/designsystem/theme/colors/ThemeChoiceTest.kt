package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ThemeChoiceTest {
    @Test
    fun theAccentStaysReadableOnTheSelectedFill() {
        val palette = ThemeChoice(ThemeBase.Black).withAccent(Color(0xFF8263C7)).palette
        assertTrue(contrast(palette.accentOnSelected, palette.selectedFill) >= 4.5f)
        assertEquals(OtusPalette.Otus.accentLight, OtusPalette.Otus.accentOnSelected)
    }

    @Test
    fun changingAColorMakesACustomThemeAndLeavesTheBuiltInOneAlone() {
        val page = Color(0xFF101828)
        val choice = ThemeChoice(ThemeBase.Light).withColor(ThemeColor.Page, page)
        assertEquals(listOf(CustomTheme(1, ThemeBase.Light, mapOf(ThemeColor.Page to page))), choice.customThemes)
        assertEquals(1, choice.customId)
        assertEquals(page, choice.palette.bgRegular)
        assertEquals(ThemeBase.Light.raised, choice.palette.bgDark)
        assertEquals(ThemeBase.Light.page, choice.withBase(ThemeBase.Light).palette.bgRegular)
    }

    @Test
    fun aSelectedCustomThemeIsChangedInPlace() {
        val choice =
            ThemeChoice(ThemeBase.Ink)
                .withColor(ThemeColor.Page, Color(0xFF101828))
                .withColor(ThemeColor.Text, Color.White)
        assertEquals(1, choice.customThemes.size)
        assertEquals(2, choice.customColors.size)
    }

    @Test
    fun aChangeOnABuiltInThemeAddsAnotherCustomTheme() {
        val first = ThemeChoice().withColor(ThemeColor.Page, Color(0xFF101828))
        val second = first.withBase(ThemeBase.Black).withColor(ThemeColor.Text, Color.White)
        assertEquals(listOf(1, 2), second.customThemes.map { it.id })
        assertEquals(ThemeBase.Black, second.origin)
        assertEquals(Color(0xFF101828), second.withCustomTheme(1).palette.bgRegular)
    }

    @Test
    fun aCustomThemeStaysUntilItIsDeleted() {
        val custom = ThemeChoice(ThemeBase.Ink).withColor(ThemeColor.Borders, Color(0xFF333333))
        val reset = custom.withColor(ThemeColor.Borders, null)
        assertEquals(listOf(CustomTheme(1, ThemeBase.Ink)), reset.customThemes)
        assertEquals(1, reset.customId)
        val deleted = reset.withoutCustomTheme(1)
        assertEquals(ThemeChoice(ThemeBase.Ink), deleted)
    }

    @Test
    fun deletingAnotherCustomThemeKeepsTheSelection() {
        val two =
            ThemeChoice()
                .withColor(ThemeColor.Page, Color.Black)
                .withBase(ThemeBase.Ink)
                .withColor(ThemeColor.Text, Color.White)
        val kept = two.withoutCustomTheme(1)
        assertEquals(2, kept.customId)
        assertEquals(listOf(2), kept.customThemes.map { it.id })
    }

    @Test
    fun aCustomThemeCanBeRenamedAndANameCanBeCleared() {
        val custom = ThemeChoice().withColor(ThemeColor.Page, Color.Black)
        assertEquals("Night", custom.withName(1, "  Night ").customTheme?.name)
        assertEquals(
            null,
            custom
                .withName(id = 1, name = "Night")
                .withName(id = 1, name = " ")
                .customTheme
                ?.name,
        )
    }

    @Test
    fun duplicatingCopiesTheSelectedThemeIntoANewCustomTheme() {
        val builtIn = ThemeChoice(ThemeBase.Black).withCopy("Black copy")
        assertEquals(CustomTheme(1, ThemeBase.Black, name = "Black copy"), builtIn.customTheme)
        val custom = builtIn.withColor(ThemeColor.Text, Color.White).withCopy("Second")
        assertEquals(
            CustomTheme(2, ThemeBase.Black, mapOf(ThemeColor.Text to Color.White), "Second"),
            custom.customTheme,
        )
        assertEquals(2, custom.customThemes.size)
    }

    @Test
    fun theAccentShadesFollowChangedSurfaces() {
        val choice = ThemeChoice(ThemeBase.Otus).withAccent(AccentPreset.Violet.color)
        val brighter = choice.withColor(ThemeColor.Page, Color(0xFF6A6A6A))
        assertNotEquals(choice.shades.text, brighter.shades.text)
        assertTrue(contrast(brighter.shades.text, brighter.palette.bgRegular) >= READABLE)
    }

    @Test
    fun aNewAccentOnABuiltInThemeMakesACustomTheme() {
        val brown = Color(0xFF8B5A2B)
        val custom = ThemeChoice(ThemeBase.Light).withAccent(brown)
        assertEquals(listOf(CustomTheme(1, ThemeBase.Light, accent = brown)), custom.customThemes)
        assertEquals(1, custom.customId)
        assertEquals(ThemeChoice(), ThemeChoice().withAccent(AccentPreset.OtusBlue.color))
    }

    @Test
    fun builtInThemesKeepTheirOwnAccentBesideACustomOne() {
        val custom = ThemeChoice().withAccent(Color(0xFF8B5A2B))
        ThemeBase.entries.forEach { base ->
            assertEquals(ThemeChoice(base).palette, custom.withBase(base).palette, base.name)
        }
        assertEquals(Color(0xFF8B5A2B), custom.withBase(ThemeBase.Ink).withCustomTheme(1).accent)
    }

    @Test
    fun eachCustomThemeKeepsItsOwnAccent() {
        val two =
            ThemeChoice()
                .withAccent(Color(0xFF8B5A2B))
                .withBase(ThemeBase.Light)
                .withAccent(Color(0xFF3F8F6B))
        assertEquals(Color(0xFF8B5A2B), two.withCustomTheme(1).accent)
        assertEquals(Color(0xFF3F8F6B), two.withCustomTheme(2).accent)
        assertEquals(Color(0xFF3F8F6B), two.withCopy("Green copy").accent)
    }

    @Test
    fun aBrightPageMakesTheThemeLight() {
        assertTrue(ThemeChoice().withColor(ThemeColor.Page, Color(0xFFFAFAFA)).palette.isLight)
    }

    @Test
    fun anAccentShadeCanBeChangedUntilANewAccentIsPicked() {
        val fill = Color(0xFF203040)
        val choice = ThemeChoice().withColor(ThemeColor.AccentFill, fill).withColor(ThemeColor.Text, Color.White)
        assertEquals(fill, choice.palette.accentDark)
        val picked = choice.withAccent(AccentPreset.Green.color)
        assertNotEquals(fill, picked.palette.accentDark)
        assertEquals(Color.White, picked.palette.text1)
    }

    @Test
    fun theChangedColorsCountAnOwnAccentsShadesOnce() {
        val copy = ThemeChoice().withCopy("Harbor")
        assertEquals(0, copy.changedColors)
        val accent = copy.withAccent(Color(0xFF2A2F3A))
        assertEquals(3, accent.changedColors)
        assertEquals(3, accent.withColor(ThemeColor.AccentText, Color.Red).changedColors)
        assertEquals(4, accent.withColor(ThemeColor.Page, Color.Black).changedColors)
    }

    @Test
    fun aWordInTheAccentStaysReadableOnAnAccentTextPickedTooDark() {
        assertEquals(OtusPalette.Otus.accentLight, OtusPalette.Otus.readableAccent)
        val dim = ThemeChoice().withColor(ThemeColor.AccentText, Color(0xFF2A2F3A)).palette
        assertEquals(dim.text1, dim.readableAccent)
    }

    @Test
    fun pickingAColorTheThemeAlreadyHasChangesNothing() {
        val changed = ThemeChoice(ThemeBase.Ink).withColor(ThemeColor.Borders, Color(0xFF333333))
        assertTrue(changed.withColor(ThemeColor.Borders, ThemeBase.Ink.stroke).customColors.isEmpty())
        assertEquals(ThemeChoice(), ThemeChoice().withColor(ThemeColor.AccentText, OtusPalette.Otus.accentLight))
        assertEquals(ThemeChoice(), ThemeChoice().withColor(ThemeColor.Page, null))
    }

    @Test
    fun inkIsDarkerThanOtusWithCloserSurfaces() {
        val ink = ThemeBase.Ink
        val otus = ThemeBase.Otus
        assertTrue(ink.page.toHsl().lightness < otus.page.toHsl().lightness)
        assertTrue(contrast(ink.raised, ink.page) < contrast(otus.raised, otus.page))
        assertTrue(contrast(ink.light, ink.page) < contrast(otus.light, otus.page))
        assertTrue(contrast(ink.text3, ink.page) >= READABLE)
    }

    private companion object {
        const val READABLE = 4.5f
    }

    @Test
    fun theAccentWordStaysReadableWhereTheThemesTextIsDim() {
        val dim = Color(0xFF1A1A1D)
        val palette =
            ThemeChoice()
                .withColor(ThemeColor.Text, dim)
                .withColor(ThemeColor.AccentText, dim)
                .palette
        assertTrue(contrast(palette.readableAccent, palette.bgDark) >= 4.5f)
    }

    @Test
    fun aNewThemeSkipsANumberSomeThemeIsNamedAfter() {
        val page = Color(0xFF101828)
        val choice =
            ThemeChoice()
                .withColor(ThemeColor.Page, page)
                .withName(1, "Custom 2")
                .withBase(ThemeBase.Light)
                .withColor(ThemeColor.Page, page)
        assertEquals(3, choice.customId)
    }
}
