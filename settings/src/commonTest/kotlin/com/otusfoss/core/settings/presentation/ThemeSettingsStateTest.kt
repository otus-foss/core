package com.otusfoss.core.settings.presentation

import androidx.compose.ui.graphics.Color
import com.otusfoss.core.designsystem.theme.colors.AccentPreset
import com.otusfoss.core.designsystem.theme.colors.CustomTheme
import com.otusfoss.core.designsystem.theme.colors.SystemTheme
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.colors.ThemeColor
import com.otusfoss.core.storage.inMemoryChoice
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ThemeSettingsStateTest {
    @Test
    fun aChoiceIsAppliedAndRestoredForTheNextSession() {
        val store = inMemoryChoice()
        val state = ThemeSettingsState(store)
        val choice = ThemeChoice(ThemeBase.Black).withAccent(Color(0xFFC75E38))
        state.select(choice)
        assertEquals(choice, state.choice)
        assertEquals(choice.palette, state.palette)
        assertEquals(choice, ThemeSettingsState(store).choice)
    }

    @Test
    fun changedColorsOfEveryThemeAreRestored() {
        val store = inMemoryChoice()
        val choice =
            ThemeChoice(ThemeBase.Ink)
                .withColor(ThemeColor.Page, Color(0xFF101011))
                .withBase(ThemeBase.Light)
                .withColor(ThemeColor.AccentText, Color(0xFF123456))
                .withColor(ThemeColor.AccentText, null)
                .withName(2, "Night 100%20 ink")
        ThemeSettingsState(store).select(choice)
        assertEquals(choice, ThemeSettingsState(store).choice)
    }

    @Test
    fun theSystemThemeIsRestoredWithTheDevicesCurrentColors() {
        val store = inMemoryChoice()
        ThemeSettingsState(store, deviceColors).select(ThemeChoice(ThemeBase.Light, system = deviceColors).withSystem())
        val restored = ThemeSettingsState(store, deviceColors).choice
        assertEquals(deviceColors.page, restored.palette.bgRegular)
        // A device without its own colors falls back to the stored built-in theme.
        assertEquals(ThemeBase.Light.page, ThemeSettingsState(store).choice.palette.bgRegular)
    }

    @Test
    fun theThemeIsCalledSystemWhileItTakesTheDevicesColors() {
        val system = ThemeChoice(ThemeBase.Black, system = deviceColors).withSystem()
        assertEquals("System", system.themeTitle)
        assertEquals("Black", system.withBase(ThemeBase.Black).themeTitle)
        assertEquals("Black", system.copy(system = null).themeTitle)
    }

    @Test
    fun withoutASavedChoiceTheDefaultApplies() {
        assertEquals(ThemeChoice(), ThemeSettingsState(inMemoryChoice()).choice)
    }

    @Test
    fun anUnreadablePartFallsBackToItsDefault() {
        assertEquals(ThemeChoice(ThemeBase.Light), decodeThemeChoice("light purple"))
        assertEquals(ThemeChoice(), decodeThemeChoice("sepia #3F8F6B"))
        assertEquals(ThemeChoice(), decodeThemeChoice("graphite #3F8F6B"))
        assertEquals(ThemeChoice(), decodeThemeChoice(""))
        assertEquals(
            ThemeChoice(
                customThemes = listOf(CustomTheme(1, ThemeBase.Ink, mapOf(ThemeColor.Page to Color(0xFF101011)))),
            ),
            decodeThemeChoice(
                "otus #4D6F92 custom=2 1:ink 1:page=#101011 1:glow=#000000 1:text=blue 2:sepia 3:page=#000000",
            ),
        )
    }

    @Test
    fun textOfAnUnknownThemeDoesNotParseButKeepsItsStoredThemes() {
        val state = ThemeSettingsState(inMemoryChoice("graphite #3F8F6B 1:ink"))
        assertEquals(listOf(CustomTheme(1, ThemeBase.Ink, accent = Color(0xFF3F8F6B))), state.choice.customThemes)
        assertNull(state.parse(""))
        assertNull(state.parse("sepia #3F8F6B"))
        assertEquals(state.choice, state.parse(state.text))
    }

    @Test
    fun eachCustomThemesAccentIsRestored() {
        val store = inMemoryChoice()
        val choice =
            ThemeChoice()
                .withAccent(Color(0xFF8B5A2B))
                .withBase(ThemeBase.Light)
                .withAccent(Color(0xFF3F8F6B))
                .withBase(ThemeBase.Otus)
        ThemeSettingsState(store).select(choice)
        val restored = ThemeSettingsState(store).choice
        assertEquals(choice, restored)
        assertEquals(AccentPreset.OtusBlue.color, restored.accent)
    }

    @Test
    fun anOlderSharedAccentStaysOnlyWithCustomThemes() {
        val brown = Color(0xFF8B5A2B)
        assertEquals(
            ThemeChoice(customThemes = listOf(CustomTheme(1, ThemeBase.Otus, accent = brown))),
            decodeThemeChoice("otus #8B5A2B 1:otus"),
        )
    }

    private val deviceColors =
        SystemTheme(
            page = Color(0xFF1B1B1F),
            raised = Color(0xFF121216),
            controls = Color(0xFF303034),
            borders = Color(0xFF26262A),
            text = Color(0xFFE4E1E6),
            secondaryText = Color(0xFFC6C5D0),
            mutedText = Color(0xFF908F9A),
            accent = Color(0xFF6750A4),
        )

    @Test
    fun importedTextThatSelectsAThemeOfAnUnknownBaseIsRefused() {
        val state = ThemeSettingsState(inMemoryChoice())
        assertNull(state.parse("black #5B8CFF custom=1 1:sepia"))
        assertEquals(1, state.parse("black #5B8CFF custom=1 1:ink")?.customId)
    }

    @Test
    fun aCopyOfALongNameIsStillAName() {
        val choice = ThemeChoice().withCopy("Evening light in late August!!")
        val copy = choice.copyName(choice.options.single { it.selected })
        assertNull(choice.nameProblem(copy, renaming = null))
    }
}
