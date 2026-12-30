package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import kotlinx.coroutines.awaitCancellation
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ZoomablePagesScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val light = ThemeChoice(ThemeBase.Light).palette
    private val black = ThemeChoice(ThemeBase.Black).palette

    @Test
    fun loading() = shoot("zoom_pages_loading", loadingSheets())

    @Test
    fun loadingLight() = shoot("zoom_pages_loading_light", loadingSheets(), light)

    @Test
    fun loadingBlack() = shoot("zoom_pages_loading_black", loadingSheets(), black)

    @Test
    fun fit() = shoot("zoom_pages_fit", drawnSheets())

    @Test
    fun fitLight() = shoot("zoom_pages_fit_light", drawnSheets(), light)

    @Test
    fun fitBlack() = shoot("zoom_pages_fit_black", drawnSheets(), black)

    @Test
    fun zoomed() = shoot("zoom_pages_zoomed", drawnSheets(), act = { zoomIn() })

    @Test
    fun zoomedLight() = shoot("zoom_pages_zoomed_light", drawnSheets(), light) { zoomIn() }

    @Test
    fun zoomedBlack() = shoot("zoom_pages_zoomed_black", drawnSheets(), black) { zoomIn() }

    @Test
    fun picture() = shoot("zoom_pages_picture", drawnPhoto())

    @Test
    fun pictureLight() = shoot("zoom_pages_picture_light", drawnPhoto(), light)

    @Test
    fun pictureBlack() = shoot("zoom_pages_picture_black", drawnPhoto(), black)

    private fun loadingSheets() =
        ZoomPages(listOf(0.707f, 0.707f), describe = { "Page ${it + 1}" }) { _, _, _ -> awaitCancellation() }

    private fun ComposeContentTestRule.zoomIn() {
        waitForIdle()
        // The corner where the first page ends, so the gap and the next page are in the picture.
        touch { doubleClick(Offset(width * 0.05f, height * 0.76f)) }
        waitForIdle()
        mainClock.advanceTimeBy(500)
    }

    private fun shoot(
        name: String,
        pages: ZoomPages,
        palette: OtusPalette = OtusPalette.Otus,
        act: ComposeContentTestRule.() -> Unit = {},
    ) = compose.screenScreenshot(name, act, palette) {
        ZoomablePages(
            pages,
            Modifier.fillMaxSize().background(OtusColors.bgRegular).testTag(PAGES_TAG),
            PaddingValues(8.dp),
        )
    }
}
