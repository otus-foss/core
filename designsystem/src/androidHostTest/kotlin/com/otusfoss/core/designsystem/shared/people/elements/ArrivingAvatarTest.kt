package com.otusfoss.core.designsystem.shared.people.elements

import android.graphics.Bitmap
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.windowBitmap
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-mdpi")
class ArrivingAvatarTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val red = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888).apply { eraseColor(RED) }.asImageBitmap()

    @Test
    fun aPictureFadesInOverTheInitials() {
        var image by mutableStateOf<ImageBitmap?>(null)
        show { ArrivingAvatar("R", image, 48.dp) }
        assertEquals(0, redBesideTheInitials())

        whilePaused { image = red }
        compose.mainClock.advanceTimeBy(HALF_WAY_MILLIS)
        val halfWay = redBesideTheInitials()
        assertTrue(halfWay in 1 until 255, "$halfWay")
        compose.onNodeWithText("R").assertExists()

        compose.mainClock.advanceTimeBy(FADE_MILLIS)
        assertEquals(255, redBesideTheInitials())
        compose.onNodeWithText("R").assertDoesNotExist()
    }

    @Test
    fun aPictureThatIsHereShowsAtOnce() {
        var shown by mutableStateOf(false)
        show { if (shown) ArrivingAvatar("R", red, 48.dp) }

        whilePaused { shown = true }
        assertEquals(255, redBesideTheInitials())
        compose.onNodeWithText("R").assertDoesNotExist()
    }

    /** GitHub serves an animated picture as a GIF. */
    @Test
    fun aGifDecodesToItsFirstPicture() {
        val image = assertNotNull(decodeImage(Base64.decode(GIF, Base64.DEFAULT), maxSize = 64))
        assertEquals(1 to 1, image.width to image.height)
    }

    /** Shows [avatar] at its own size, which the theme would stretch without the box. */
    private fun show(avatar: @Composable () -> Unit) = compose.setContent { OtusTheme { Box { avatar() } } }

    /** Makes [change] and composes the first frame of it, with the clock paused from then on. */
    private fun whilePaused(change: () -> Unit) {
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread(change)
        compose.waitForIdle()
        compose.mainClock.advanceTimeByFrame()
    }

    /** How red the upper middle of the avatar is, clear of the initials. The gray around them has none. */
    private fun redBesideTheInitials(): Int {
        val pixel = Color(compose.windowBitmap().getPixel(24, 8))
        return ((pixel.red - pixel.green) * 255).roundToInt()
    }

    private companion object {
        const val RED = 0xFFFF0000.toInt()
        const val HALF_WAY_MILLIS = 100L
        const val FADE_MILLIS = 1_000L
        const val GIF = "R0lGODlhAQABAIAAAP8AAP///yH5BAAAAAAALAAAAAABAAEAAAICRAEAOw=="
    }
}
