package com.otusfoss.core.designsystem.shared.people.elements

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.screenshot.ROBOLECTRIC_DEFAULT_DEVICE
import com.otusfoss.core.designsystem.screenshot.pngBytes
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonBadge
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.people.AvatarTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.nio.ByteBuffer
import java.nio.ByteOrder

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = ROBOLECTRIC_DEFAULT_DEVICE)
class AvatarTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun aBadgeShowsTheWholeOfACharacterThatTakesTwoHalves() {
        compose.setContent { OtusTheme { PersonBadge(ChipAvatar("\uD83C\uDF3B", colorIndex = 0)) } }
        compose.onNodeWithText("\uD83C\uDF3B", useUnmergedTree = true).assertExists()
    }

    @Test
    fun decodedPhotoReplacesInitialsAndIsDownsampled() {
        val bitmap = Bitmap.createBitmap(1024, 512, Bitmap.Config.ARGB_8888)
        val png = bitmap.pngBytes()
        bitmap.recycle()
        val image = decodeAvatarImage(png)
        assertNotNull(image)
        assertEquals(256, image?.width)
        assertEquals(128, image?.height)
        compose.setContent { OtusTheme { Avatar("AL", image = image) } }
        compose.onNodeWithText("AL").assertDoesNotExist()
    }

    @Test
    fun pngEncodedFaviconIsDecoded() {
        val bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.BLUE)
        val png = bitmap.pngBytes()
        bitmap.recycle()
        val ico = icoFile(side = 32, imageBytes = png.size).put(png).array()
        val image = decodeAvatarImage(ico)
        assertNotNull(image)
        assertEquals(32, image?.width)
        assertEquals(32, image?.height)
    }

    @Test
    fun bitmapEncodedFaviconIsDecoded() {
        val ico =
            icoFile(side = 2, imageBytes = 64)
                .putInt(40)
                .putInt(2)
                .putInt(4)
                .putShort(1)
                .putShort(32)
                .putInt(0)
                .putInt(16)
                .putInt(0)
                .putInt(0)
                .putInt(0)
                .putInt(0)
                .putInt(android.graphics.Color.BLUE)
                .putInt(android.graphics.Color.BLUE)
                .putInt(android.graphics.Color.BLUE)
                .putInt(android.graphics.Color.BLUE)
                .putLong(0)
                .array()
        val image = decodeAvatarImage(ico)
        assertNotNull(image)
        assertEquals(2, image?.width)
        assertEquals(2, image?.height)
    }

    @Test
    fun malformedPhotoRetainsVisibleInitials() {
        val image = decodeAvatarImage(byteArrayOf(1, 2, 3))
        assertNull(image)
        compose.setContent { OtusTheme { Avatar("AL", image = image) } }
        compose.onNodeWithText("AL").assertIsDisplayed()
    }

    @Test
    @Config(fontScale = 2f)
    fun initialsStayInsideTheirCircleAtLargeText() {
        compose.setContent { OtusTheme { Avatar("MW") } }
        val initials = textLayout("MW")

        assertEquals(1, initials.lineCount)
        // A line this wide still has the circle around its corners.
        val circle = with(compose.density) { AvatarTokens.size.toPx() }
        assertTrue(initials.getLineRight(0) - initials.getLineLeft(0) <= circle * 0.8f)
    }

    @Test
    @Config(fontScale = 2f)
    fun aSmallAvatarsInitialsGrowWithTheTextSize() {
        compose.setContent {
            OtusTheme {
                Column {
                    val density = LocalDensity.current.density
                    CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 1f)) {
                        Avatar("AL", size = AvatarTokens.menuSize)
                    }
                    Avatar("MH", size = AvatarTokens.menuSize)
                }
            }
        }

        assertTrue(textLayout("MH").size.height > textLayout("AL").size.height)
    }

    @Test
    @Config(fontScale = 2f)
    fun aBadgeShowsOneInitialThatStaysInsideItAtLargeText() {
        compose.setContent { OtusTheme { AvatarBadge("MH") } }

        val initial = textLayout("M")

        val inner = AvatarTokens.badgeSize - (AvatarTokens.badgeRing + Sizes.borderWidth) * 2
        assertTrue(initial.getLineRight(0) <= with(compose.density) { inner.toPx() })
    }

    private fun textLayout(text: String): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(text).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        return layouts.single()
    }

    /** An ICO file of one [side]-pixel square image of [imageBytes] bytes, filled up to where that image starts. */
    private fun icoFile(
        side: Int,
        imageBytes: Int,
    ): ByteBuffer =
        ByteBuffer
            .allocate(ICO_HEADER_BYTES + imageBytes)
            .order(ByteOrder.LITTLE_ENDIAN)
            .putShort(0)
            .putShort(1)
            .putShort(1)
            .put(side.toByte())
            .put(side.toByte())
            .put(0)
            .put(0)
            .putShort(1)
            .putShort(32)
            .putInt(imageBytes)
            .putInt(ICO_HEADER_BYTES)
}

/** The ICO file header and its one directory entry, after which the image starts. */
private const val ICO_HEADER_BYTES = 22
