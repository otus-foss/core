package com.otusfoss.core.designsystem.mail.attachments.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntSize

/** A page's width in the units it is drawn in. */
private const val UNITS = 1000f

private fun Paint.colored(value: Int) = apply { color = value }

private fun paint() = Paint(Paint.ANTI_ALIAS_FLAG)

private fun text(
    size: Float,
    color: Int = Color.rgb(36, 36, 40),
    bold: Boolean = false,
) = paint().colored(color).apply {
    textSize = size
    typeface = Typeface.create(Typeface.SANS_SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
}

/** A made-up workshop sheet, so a screenshot shows a document rather than blank paper. */
private fun Canvas.sheet(page: Int) {
    drawColor(Color.WHITE)
    drawRect(0f, 0f, UNITS, 24f, paint().colored(Color.rgb(222, 108, 62)))
    drawText("Colour workshop", 80f, 150f, text(68f, bold = true))
    drawText("Saturday 16 January, 10:00, Studio 4", 80f, 210f, text(32f, Color.rgb(110, 110, 118)))
    listOf(Color.rgb(222, 108, 62), Color.rgb(238, 184, 72), Color.rgb(83, 144, 112), Color.rgb(66, 103, 178))
        .forEachIndexed { index, color ->
            drawRect(80f + index * 215f, 280f, 275f + index * 215f, 480f, paint().colored(color))
        }
    drawText("Page ${page + 1}: what to bring", 80f, 580f, text(40f, bold = true))
    val lines =
        listOf(
            "A sketchbook with heavy paper, at least A4.",
            "Two round brushes and one flat brush.",
            "Gouache in warm and cool red, yellow and blue.",
            "An old shirt. Paint finds its way to sleeves.",
            "Something small from home with a colour you like.",
        )
    repeat(3) { block ->
        lines.forEachIndexed { index, line ->
            drawText(line, 80f, 660f + block * 250f + index * 44f, text(28f))
        }
    }
}

/** A made-up landscape photo. */
private fun Canvas.photo() {
    drawColor(Color.rgb(150, 190, 226))
    drawCircle(760f, 170f, 70f, paint().colored(Color.rgb(250, 214, 130)))
    mountain(left = -200f, peak = 320f, height = 190f, color = Color.rgb(94, 124, 138))
    mountain(left = 260f, peak = 690f, height = 260f, color = Color.rgb(66, 98, 108))
    drawRect(0f, 520f, UNITS, 700f, paint().colored(Color.rgb(72, 110, 84)))
}

private fun Canvas.mountain(
    left: Float,
    peak: Float,
    height: Float,
    color: Int,
) {
    val path =
        Path().apply {
            moveTo(left, 520f)
            lineTo(peak, height)
            lineTo(peak * 2 - left, 520f)
            close()
        }
    drawPath(path, paint().colored(color))
}

private fun drawn(
    size: IntSize,
    part: Rect?,
    ratio: Float,
    content: Canvas.() -> Unit,
): ImageBitmap {
    val shown = part ?: Rect(0f, 0f, 1f, 1f)
    val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
    Canvas(bitmap).apply {
        scale(size.width / (shown.width * UNITS), size.height / (shown.height * UNITS / ratio))
        translate(-shown.left * UNITS, -shown.top * UNITS / ratio)
        content()
    }
    return bitmap.asImageBitmap()
}

private const val SHEET_RATIO = 0.707f
private const val PHOTO_RATIO = UNITS / 700f

internal fun drawnSheets(count: Int = 3) =
    ZoomPages(List(count) { SHEET_RATIO }, describe = { "Page ${it + 1}" }) { index, size, part ->
        drawn(size, part, SHEET_RATIO) { sheet(index) }
    }

internal fun drawnPhoto() =
    ZoomPages(listOf(PHOTO_RATIO), describe = { "Photo" }) { _, size, part ->
        drawn(size, part, PHOTO_RATIO) { photo() }
    }
