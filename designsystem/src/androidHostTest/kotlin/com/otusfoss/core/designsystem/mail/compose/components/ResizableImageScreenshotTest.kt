package com.otusfoss.core.designsystem.mail.compose.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class ResizableImageScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun uploading() = compose.screenshot("resizable_image_uploading") { Image(selected = false, status = "Uploading…") }

    @Test
    fun failed() =
        compose.screenshot("resizable_image_failed") {
            Image(selected = true, status = "Couldn't upload", failed = true)
        }

    @Test
    fun selected() = compose.screenshot("resizable_image_selected") { Image(selected = true) }

    /** Mid-drag on the handle: the preset guides, and the pill naming the size under the handle. */
    @Test
    fun dragging() =
        compose.screenshot("resizable_image_dragging", act = {
            onNodeWithContentDescription("Resize image").performTouchInput {
                down(center)
                repeat(STEPS) { moveBy(Offset(DRAG / STEPS, 0f)) }
            }
        }) { Image(selected = true) }

    @Test
    fun aSelectedShortImageIsAsTallAsItsPicture() {
        compose.setContent {
            ResizableImage(
                EditableImage(BitmapPainter(picture()), "Company logo"),
                ImageSizing(40.dp, PRESETS, onWidthChange = {}),
                selected = true,
                onSelect = {},
                Modifier.testTag("image"),
            )
        }

        compose.onNodeWithTag("image").assertHeightIsEqualTo(20.dp)
    }

    @Test
    fun draggingOutwardWidensAnImageInARightToLeftLayout() {
        var width by mutableStateOf(132.dp)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.width(320.dp).padding(bottom = 120.dp)) {
                    ResizableImage(
                        EditableImage(BitmapPainter(picture()), "Company logo"),
                        ImageSizing(width, PRESETS, onWidthChange = { width = it }),
                        selected = true,
                        onSelect = {},
                    )
                }
            }
        }

        compose.onNodeWithContentDescription("Resize image").performTouchInput {
            down(center)
            repeat(STEPS) { moveBy(Offset(-FAR / STEPS, 0f)) }
            up()
        }

        compose.runOnIdle { assertTrue(width > 132.dp, "The image is $width wide") }
    }

    @Composable
    private fun Image(
        selected: Boolean,
        status: String? = null,
        failed: Boolean = false,
    ) {
        // Room around the image for the guides under it and the handle past its corner.
        Box(Modifier.padding(start = 8.dp, top = 8.dp, end = 96.dp, bottom = 120.dp)) {
            ResizableImage(
                EditableImage(BitmapPainter(picture()), "Company logo", status, failed),
                ImageSizing(132.dp, PRESETS, onWidthChange = {}),
                selected = selected,
                onSelect = {},
            )
        }
    }

    /** A stand-in for a signature logo: a blue card with a yellow dot. */
    private fun picture(): ImageBitmap {
        val image = ImageBitmap(WIDTH, HEIGHT)
        val canvas = Canvas(image)
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), Paint().apply { color = Color(0xFF3D6FE3) })
        canvas.drawCircle(
            Offset(WIDTH * 0.3f, HEIGHT * 0.5f),
            HEIGHT * 0.3f,
            Paint().apply { color = Color(0xFFF2C200) },
        )
        return image
    }

    private companion object {
        const val WIDTH = 240
        const val HEIGHT = 120
        const val STEPS = 10
        const val DRAG = 40f

        /** Past the snap back to the width the image starts at, on any screen density. */
        const val FAR = 160f
        val PRESETS = listOf(ImagePreset("Small", 88.dp), ImagePreset("Medium", 132.dp), ImagePreset("Large", 200.dp))
    }
}
