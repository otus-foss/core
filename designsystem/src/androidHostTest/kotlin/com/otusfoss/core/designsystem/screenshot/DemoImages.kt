package com.otusfoss.core.designsystem.screenshot

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import com.otusfoss.core.designsystem.shared.people.elements.rememberAvatarImage
import java.io.ByteArrayOutputStream

/** A PNG of an orange-to-blue diagonal gradient, made-up image bytes for avatar photos. */
internal fun gradientPng(
    width: Int = 96,
    height: Int = width,
): ByteArray {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val paint =
        Paint().apply {
            shader =
                LinearGradient(
                    0f,
                    0f,
                    width.toFloat(),
                    height.toFloat(),
                    Color.rgb(242, 153, 74),
                    Color.rgb(86, 204, 242),
                    Shader.TileMode.CLAMP,
                )
        }
    Canvas(bitmap).drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    return ByteArrayOutputStream()
        .apply { bitmap.compress(Bitmap.CompressFormat.PNG, 100, this) }
        .toByteArray()
}

/**
 * Made-up photo [bytes] for avatars, which decode them off the main thread, so a test waits for
 * them with [awaitDecoded] before it captures.
 */
internal class DemoPhoto {
    val bytes: ByteArray = gradientPng()

    @Volatile
    private var decoded = false

    /** Decodes [bytes] through the cache the avatars share; call it in the content beside them. */
    @Composable
    fun Track() {
        decoded = rememberAvatarImage(bytes) != null
    }

    /** Waits until [Track] has the decoded photo, and the avatars sharing that decode have drawn it. */
    fun awaitDecoded(rule: ComposeContentTestRule) {
        rule.waitUntil(DECODE_TIMEOUT_MILLIS) { decoded }
        rule.waitForIdle()
    }

    private companion object {
        const val DECODE_TIMEOUT_MILLIS = 5_000L
    }
}
