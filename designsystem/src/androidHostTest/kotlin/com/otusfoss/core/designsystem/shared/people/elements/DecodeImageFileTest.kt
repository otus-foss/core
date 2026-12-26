package com.otusfoss.core.designsystem.shared.people.elements

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import com.otusfoss.core.designsystem.screenshot.gradientPng
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream
import java.io.File
import java.lang.management.ManagementFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** [decodeImageFile] gives the picture [decodeImage] gives for the same bytes. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DecodeImageFileTest {
    @get:Rule
    val temporary = TemporaryFolder()

    private val photo = gradientPng(width = 1200, height = 500)

    @Test
    fun everyFormatDecodesAsItsBytesDo() {
        val formats =
            mapOf(
                "PNG" to photo,
                "JPEG" to photo.encodedAs(Bitmap.CompressFormat.JPEG),
                "WebP" to photo.encodedAs(Bitmap.CompressFormat.WEBP_LOSSY),
                "GIF" to Base64.decode(GIF, Base64.DEFAULT),
                "rotated JPEG" to photo.encodedAs(Bitmap.CompressFormat.JPEG).withQuarterTurn(),
                "JPEG cut short" to photo.encodedAs(Bitmap.CompressFormat.JPEG).let { it.copyOf(it.size / 2) },
            )
        formats.forEach { (name, bytes) ->
            assertEquals(decodeImage(bytes, SIDE)?.pixels(), decodeImageFile(stored(bytes).path, SIDE)?.pixels(), name)
        }
    }

    @Test
    fun aFileThatIsNoImageOrIsMissingHasNoPicture() {
        assertNull(decodeImageFile(stored(ByteArray(0)).path, SIDE))
        assertNull(decodeImageFile(stored(ByteArray(5_000) { it.toByte() }).path, SIDE))
        assertNull(decodeImageFile(File(temporary.root, "missing.jpg").path, SIDE))
        assertNull(decodeImageFile(temporary.root.path, SIDE))
    }

    @Test
    fun aFileDeletedWhileItDecodesStillGivesItsPicture() {
        val file = stored(photo)
        file.inputStream().use {
            assertTrue(file.delete())
            assertEquals(decodeImage(photo, SIDE)?.pixels(), decodeOpenFile(it, SIDE)?.pixels())
        }
    }

    @Test
    fun aLargeFileIsNotReadIntoTheHeap() {
        val file = stored(photo + ByteArray(TRAILING_BYTES))
        assertNotNull(decodeImageFile(file.path, SIDE))

        val threads = ManagementFactory.getThreadMXBean() as com.sun.management.ThreadMXBean
        val before = threads.currentThreadAllocatedBytes
        assertNotNull(decodeImageFile(file.path, SIDE))
        val allocated = threads.currentThreadAllocatedBytes - before

        assertTrue(allocated < TRAILING_BYTES / 10, "$allocated bytes")
    }

    private fun stored(bytes: ByteArray): File = temporary.newFile().apply { writeBytes(bytes) }

    private fun ByteArray.encodedAs(format: Bitmap.CompressFormat): ByteArray =
        ByteArrayOutputStream()
            .also { BitmapFactory.decodeByteArray(this, 0, size).compress(format, 90, it) }
            .toByteArray()

    /** This JPEG with an Exif segment that asks for a quarter turn. */
    private fun ByteArray.withQuarterTurn(): ByteArray =
        copyOfRange(0, 2) + Base64.decode(QUARTER_TURN, Base64.DEFAULT) + copyOfRange(2, size)

    private fun ImageBitmap.pixels(): List<Int> =
        IntArray(width * height).also { asAndroidBitmap().getPixels(it, 0, width, 0, 0, width, height) }.asList() +
            width

    private companion object {
        const val SIDE = 160
        const val TRAILING_BYTES = 1_000_000
        const val GIF = "R0lGODlhAQABAIAAAP8AAP///yH5BAAAAAAALAAAAAABAAEAAAICRAEAOw=="
        const val QUARTER_TURN = "/+EAIkV4aWYAAE1NACoAAAAIAAEBEgADAAAAAQAGAAAAAAAA"
    }
}
