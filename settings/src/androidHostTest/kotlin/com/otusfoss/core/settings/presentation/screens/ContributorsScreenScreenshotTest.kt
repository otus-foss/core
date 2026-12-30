package com.otusfoss.core.settings.presentation.screens

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.settings.domain.ContributorSource
import com.otusfoss.core.settings.presentation.DemoContributors
import com.otusfoss.core.settings.presentation.DemoSource
import com.otusfoss.core.settings.presentation.WaitingSource
import com.otusfoss.core.settings.presentation.contributorsState
import com.otusfoss.core.settings.screenshot.screenScreenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/** The Contributors page with a few and with many made-up people, in every state, and a person's sheet. */
@RunWith(RobolectricTestRunner::class)
class ContributorsScreenScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun two() = shot("contributors_two")

    @Test
    fun twoLight() = shot("contributors_two_light", palette = light)

    @Test
    fun twoBlack() = shot("contributors_two_black", palette = black)

    @Test
    fun twoRightToLeft() = shot("contributors_two_rtl", direction = LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun twoLandscape() = shot("contributors_two_landscape")

    @Test
    fun thirty() = shot("contributors_thirty", some)

    @Test
    fun thirtyLight() = shot("contributors_thirty_light", some, light)

    @Test
    fun thirtyBlack() = shot("contributors_thirty_black", some, black)

    @Test
    fun thirtyLargeText() = shot("contributors_thirty_large_text", some, textScale = 2f)

    @Test
    fun thirtyRightToLeft() = shot("contributors_thirty_rtl", some, direction = LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun thirtyLandscape() = shot("contributors_thirty_landscape", some)

    @Test
    fun hundred() = shot("contributors_hundred", DemoSource(DemoContributors.hundred))

    @Test
    fun loading() = shot("contributors_loading", WaitingSource)

    @Test
    fun loadingLight() = shot("contributors_loading_light", WaitingSource, light)

    @Test
    fun failed() = shot("contributors_failed", DemoSource(people = null))

    @Test
    fun failedLargeText() = shot("contributors_failed_large_text", DemoSource(people = null), textScale = 2f)

    @Test
    fun sheet() = shot("contributors_sheet") { open() }

    @Test
    fun sheetLight() = shot("contributors_sheet_light", palette = light) { open() }

    @Test
    fun sheetLargeText() = shot("contributors_sheet_large_text", textScale = 2f) { open() }

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun sheetLandscape() = shot("contributors_sheet_landscape") { open() }

    /** Two in five without a picture, as when some could not be loaded. */
    private val some = DemoSource(DemoContributors.thirty) { it.login.length % 5 == 1 }

    private fun ComposeContentTestRule.open() =
        onNodeWithContentDescription("mira-solberg, 740 contributions").performClick()

    private fun shot(
        name: String,
        source: ContributorSource = DemoSource(DemoContributors.two),
        palette: OtusPalette = OtusPalette.Otus,
        textScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
        act: ComposeContentTestRule.() -> Unit = {},
    ) {
        val state = contributorsState(source)
        compose.screenScreenshot(name, act, palette) {
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, textScale),
                LocalLayoutDirection provides direction,
            ) { ContributorsScreen(state, onBack = {}) }
        }
    }

    private companion object {
        val light = ThemeChoice(ThemeBase.Light).palette
        val black = ThemeChoice(ThemeBase.Black).palette
        const val LANDSCAPE = "w780dp-h360dp-land-xhdpi"
    }
}
