package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntSize

/**
 * What [ZoomablePages] shows. [ratios] are each page's width by height, in order, and [describe] names
 * a page to screen readers.
 *
 * [render] draws page `index`, opaque, filling `size` pixels. With a `part`, in fractions of the page
 * from 0 to 1, only that part fills them. It answers null when it cannot draw, or when a part would be
 * no sharper than the page it already gave, and it never throws. It is called on the main thread, one
 * call at a time, so it moves its drawing to another thread and stops when cancelled.
 *
 * Keep one instance for one document: a new instance drops every bitmap drawn so far.
 */
@Stable
public class ZoomPages(
    public val ratios: List<Float>,
    public val describe: (index: Int) -> String,
    public val render: suspend (index: Int, size: IntSize, part: Rect?) -> ImageBitmap?,
)
