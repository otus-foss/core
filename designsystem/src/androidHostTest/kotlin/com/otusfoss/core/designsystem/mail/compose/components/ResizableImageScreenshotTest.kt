package com.otusfoss.core.designsystem.mail.compose.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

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
        val PRESETS = listOf(ImagePreset("Small", 88.dp), ImagePreset("Medium", 132.dp), ImagePreset("Large", 200.dp))
    }
}
