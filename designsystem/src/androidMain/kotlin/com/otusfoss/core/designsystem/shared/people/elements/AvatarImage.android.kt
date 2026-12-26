package com.otusfoss.core.designsystem.shared.people.elements

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.FileInputStream

public actual fun decodeImage(
    bytes: ByteArray,
    maxSize: Int,
): ImageBitmap? = decodeSampled(maxSize) { BitmapFactory.decodeByteArray(bytes, 0, bytes.size, it) }

public actual fun decodeImageFile(
    path: String,
    maxSize: Int,
): ImageBitmap? = runCatching { FileInputStream(path).use { decodeOpenFile(it, maxSize) } }.getOrNull()

/**
 * Decodes from the descriptor, which stays readable after the file is deleted. A stream would copy
 * through Java buffers, which cost more than a small image does.
 */
internal fun decodeOpenFile(
    file: FileInputStream,
    maxSize: Int,
): ImageBitmap? = decodeSampled(maxSize) { BitmapFactory.decodeFileDescriptor(file.fd, null, it) }

/** Runs [decode] once for the size and once for the pixels, sampled so that no side exceeds [maxSize]. */
private fun decodeSampled(
    maxSize: Int,
    decode: (BitmapFactory.Options) -> Bitmap?,
): ImageBitmap? =
    runCatching {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        decode(options)
        if (!isDecodableSize(options.outWidth, options.outHeight)) return@runCatching null
        options.inJustDecodeBounds = false
        options.inSampleSize = 1
        // Sampling while decoding keeps memory to about maxSize squared, however large the image.
        while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize > maxSize) {
            options.inSampleSize *= SAMPLE_MULTIPLIER
        }
        decode(options)?.asImageBitmap()
    }.getOrNull()

private const val SAMPLE_MULTIPLIER = 2
