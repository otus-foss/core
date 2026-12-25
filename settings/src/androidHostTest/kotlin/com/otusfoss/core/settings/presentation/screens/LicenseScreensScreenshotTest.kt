package com.otusfoss.core.settings.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.settings.data.otusLicense
import com.otusfoss.core.settings.presentation.DemoSoftware
import com.otusfoss.core.settings.screenshot.screenScreenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/** The license page and the two under it, in the themes and layouts they have to fit. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class LicenseScreensScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val light = ThemeChoice(ThemeBase.Light).palette
    private val black = ThemeChoice(ThemeBase.Black).palette

    @Test
    fun license() = license("license")

    @Test
    fun licenseLight() = license("license_light", light)

    @Test
    fun licenseBlack() = license("license_black", black)

    @Test
    fun licenseLargeText() = license("license_large_text", textScale = LARGE_TEXT)

    @Test
    fun licenseRightToLeft() = license("license_rtl", direction = LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun licenseLandscape() = license("license_landscape")

    @Test
    fun licensePoints() = license("license_points") { scrollTo("a) The work must carry") }

    @Test
    fun licensePermission() = license("license_permission") { scrollTo("2. You do not use the service") }

    @Test
    fun software() = software("other_software")

    @Test
    fun softwareLight() = software("other_software_light", light)

    @Test
    fun softwareBlack() = software("other_software_black", black)

    @Test
    fun softwareLargeText() = software("other_software_large_text", textScale = LARGE_TEXT)

    @Test
    fun softwareRightToLeft() = software("other_software_rtl", direction = LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun softwareLandscape() = software("other_software_landscape")

    @Test
    fun softwareLicense() = softwareLicense("software_license")

    @Test
    fun softwareLicenseLight() = softwareLicense("software_license_light", light)

    @Test
    fun softwareLicenseBlack() = softwareLicense("software_license_black", black)

    @Test
    fun softwareLicenseLargeText() = softwareLicense("software_license_large_text", textScale = LARGE_TEXT)

    @Test
    fun softwareLicenseRightToLeft() = softwareLicense("software_license_rtl", direction = LayoutDirection.Rtl)

    @Test
    @Config(qualifiers = LANDSCAPE)
    fun softwareLicenseLandscape() = softwareLicense("software_license_landscape")

    private fun license(
        name: String,
        palette: OtusPalette = OtusPalette.Otus,
        textScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
        act: ComposeContentTestRule.() -> Unit = {},
    ) = shot(name, "GNU GENERAL PUBLIC LICENSE", palette, textScale, direction, act) {
        LicenseScreen(::otusLicense, "https://example.org", onOtherSoftware = {}, onBack = {})
    }

    private fun software(
        name: String,
        palette: OtusPalette = OtusPalette.Otus,
        textScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
    ) = shot(name, "AndroidX", palette, textScale, direction) {
        OtherSoftwareScreen({ DemoSoftware.list }, onOpen = {}, onBack = {})
    }

    private fun softwareLicense(
        name: String,
        palette: OtusPalette = OtusPalette.Otus,
        textScale: Float = 1f,
        direction: LayoutDirection = LayoutDirection.Ltr,
    ) = shot(name, "Square, Inc.", palette, textScale, direction) {
        SoftwareLicenseScreen("OkHttp", { DemoSoftware.list }, onBack = {})
    }

    private fun shot(
        name: String,
        waitsFor: String,
        palette: OtusPalette,
        textScale: Float,
        direction: LayoutDirection,
        act: ComposeContentTestRule.() -> Unit = {},
        page: @Composable () -> Unit,
    ) = compose.screenScreenshot(
        name,
        act = {
            waitUntilAtLeastOneExists(hasText(waitsFor, substring = true), WAIT_MILLIS)
            act()
        },
        palette,
    ) {
        CompositionLocalProvider(
            LocalDensity provides Density(LocalDensity.current.density, textScale),
            LocalLayoutDirection provides direction,
            content = page,
        )
    }

    private fun ComposeContentTestRule.scrollTo(text: String) {
        onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text, substring = true))
    }

    private companion object {
        // The text comes from a background thread, which a busy machine can keep waiting for seconds.
        const val WAIT_MILLIS = 20_000L

        const val LARGE_TEXT = 2f
        const val LANDSCAPE = "w640dp-h360dp-land-xhdpi"
    }
}
