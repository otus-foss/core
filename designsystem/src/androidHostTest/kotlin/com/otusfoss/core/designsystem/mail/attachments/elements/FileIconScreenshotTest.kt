package com.otusfoss.core.designsystem.mail.attachments.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_file_archive_detailed
import com.otusfoss.core.designsystem.resources.symbol_file_document_detailed
import com.otusfoss.core.designsystem.resources.symbol_file_image_detailed
import com.otusfoss.core.designsystem.resources.symbol_file_pdf_detailed
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class FileIconScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** Kind symbols with their type written on the page, a larger one, and a picture in place of a symbol. */
    @Test
    fun kindsAndPicture() =
        compose.screenshot("file_icon") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
                FileIcon(Res.drawable.symbol_file_pdf_detailed, "PDF", 40.dp)
                FileIcon(Res.drawable.symbol_file_document_detailed, "DOC", 40.dp)
                FileIcon(Res.drawable.symbol_file_archive_detailed, "ZIP", 40.dp)
                FileIcon(Res.drawable.symbol_file_pdf_detailed, "PDF", 64.dp)
                FileIcon(Res.drawable.symbol_file_image_detailed, "JPG", 40.dp, picture = picture())
            }
        }

    /** A two-tone stand-in for a decoded thumbnail. */
    private fun picture(): ImageBitmap {
        val image = ImageBitmap(PICTURE_SIZE, PICTURE_SIZE)
        val canvas = Canvas(image)
        canvas.drawRect(
            0f,
            0f,
            PICTURE_SIZE.toFloat(),
            PICTURE_SIZE.toFloat(),
            Paint().apply {
                color =
                    Color(0xFF3D6FE3)
            },
        )
        canvas.drawCircle(
            Offset(PICTURE_SIZE * 0.7f, PICTURE_SIZE * 0.3f),
            PICTURE_SIZE * 0.15f,
            Paint().apply {
                color =
                    Color(0xFFF2C200)
            },
        )
        return image
    }

    private companion object {
        const val PICTURE_SIZE = 80
    }
}
