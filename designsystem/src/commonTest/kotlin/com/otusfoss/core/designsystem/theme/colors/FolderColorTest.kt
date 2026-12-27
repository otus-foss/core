package com.otusfoss.core.designsystem.theme.colors

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FolderColorTest {
    @Test
    fun everyColorStandsOutOnEveryThemeAndAccent() {
        ThemeBase.entries
            .flatMap { base ->
                AccentPreset.entries.map { accent ->
                    "${base.name} with ${accent.name}" to ThemeChoice(base).withAccent(accent.color).palette
                }
            }.flatMap { (theme, palette) -> contrastCases(theme, palette) }
            .forEach { (case, ratio) -> assertTrue(ratio >= MIN_CONTRAST, "$case: $ratio") }
    }

    @Test
    fun lettersOnAPickedColorReadAsText() {
        val before = OtusColors.palette
        ThemeBase.entries.forEach { base ->
            OtusColors.palette = ThemeChoice(base).palette
            FolderColor.entries.mapNotNull { it.tintIn(OtusColors.palette) }.forEach { fill ->
                val ratio = contrast(readableOn(fill), fill)
                assertTrue(ratio >= 4.5f, "${base.name} on $fill: $ratio")
            }
        }
        OtusColors.palette = before
    }

    @Test
    fun defaultKeepsTheIconColor() {
        ThemeBase.entries.forEach { assertNull(FolderColor.Default.tintIn(ThemeChoice(it).palette)) }
    }

    @Test
    fun aMissingOrUnknownNameReadsAsDefault() {
        assertEquals(FolderColor.Default, FolderColor.named(null))
        assertEquals(FolderColor.Default, FolderColor.named("Mauve"))
        assertEquals(FolderColor.Default, FolderColor.named("red"))
    }

    @Test
    fun aCustomThemeUsesTheShadesOfItsKind() {
        val custom = ThemeChoice(ThemeBase.Light).withColor(ThemeColor.Page, ThemeBase.Light.page.copy(red = 0.9f))
        assertEquals(
            FolderColor.Red.tintIn(ThemeChoice(ThemeBase.Light).palette),
            FolderColor.Red.tintIn(custom.palette),
        )
    }

    @Test
    fun aStepReadsBackAsItself() {
        val step = FolderColor.Red.steps[1]
        assertEquals("Red.2", step.name)
        assertEquals("Red 3", step.label)
        assertEquals(step, FolderColor.named(step.name))
        assertEquals(FolderColor.Red, step.root)
        listOf(
            "Red.",
            "Red.0",
            "Red.4",
            "Red.x",
        ).forEach { assertEquals(FolderColor.Default, FolderColor.named(it), it) }
    }

    @Test
    fun aSubfolderTakesTheNextStepUntilTheLast() {
        assertEquals(FolderColor.Blue.steps.first(), FolderColor.Blue.next)
        assertNull(
            FolderColor.Blue.steps
                .last()
                .next,
        )
        assertNull(FolderColor.Default.next)
        assertEquals(FolderColor.MAX_STEP, FolderColor.Blue.steps.size)
    }

    @Test
    fun stepsLookDifferentFromTheBaseAndFromEachOther() {
        ThemeBase.entries.forEach { base ->
            val palette = ThemeChoice(base).palette
            (FolderColor.entries - FolderColor.Default).forEach { color ->
                val tints = (listOf(color) + color.steps).map { it.tintIn(palette) }
                assertEquals(tints.size, tints.toSet().size, "${color.name} on ${base.name}: $tints")
            }
        }
    }

    @Test
    fun aServersColorBecomesTheClosestOne() {
        val nearest =
            mapOf(
                "#3d6fe3" to FolderColor.Blue,
                "#FF9500" to FolderColor.Orange,
                "#e6194b" to FolderColor.Red,
                "teal" to FolderColor.Teal,
                "#808080" to FolderColor.Default,
                "papayawhip" to FolderColor.Default,
                null to FolderColor.Default,
            )
        assertEquals(nearest, nearest.mapValues { (css, _) -> FolderColor.nearest(css) })
    }

    private companion object {
        const val MIN_CONTRAST = 3f
    }
}

private fun contrastCases(
    theme: String,
    palette: OtusPalette,
): List<Pair<String, Float>> =
    (FolderColor.entries - FolderColor.Default).flatMap { listOf(it) + it.steps }.flatMap { color ->
        val tint = assertNotNull(color.tintIn(palette), "${color.name} has a tint")
        listOf(
            "bgDark" to palette.bgDark,
            "bgRegular" to palette.bgRegular,
            "selectedFill" to palette.selectedFill,
        ).map { (surface, background) ->
            "${color.name} on $surface of $theme" to contrast(tint, background)
        }
    }
