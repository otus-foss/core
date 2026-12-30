package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.min

/** The space in pixels that stays free on each side of the pages, at any zoom. */
internal data class PageInsets(
    val left: Float = 0f,
    val top: Float = 0f,
    val right: Float = 0f,
    val bottom: Float = 0f,
)

/**
 * Where the pages sit at fit, in a viewport of [viewport] pixels: one column [width] pixels wide, page
 * `i` from `tops[i]` down for `heights[i]`. Positions are computed from the ratios alone, so only the
 * pages near the viewport need composing.
 */
internal class PageLayout(
    val viewport: Size,
    val insets: PageInsets,
    val width: Float,
    val tops: DoubleArray,
    val heights: FloatArray,
) {
    val count: Int get() = heights.size

    val height: Double = if (heights.isEmpty()) 0.0 else tops.last() + heights.last()

    /** The center of the space between the insets, in viewport pixels. */
    val center: Offset
        get() =
            Offset(
                insets.left + (viewport.width - insets.left - insets.right) / 2,
                insets.top + (viewport.height - insets.top - insets.bottom) / 2,
            )

    /** The last page that starts at or above [y], or the first page. */
    fun pageAt(y: Double): Int {
        val found = tops.asList().binarySearch(y)
        return (if (found >= 0) found else -found - 2).coerceIn(0, maxOf(count - 1, 0))
    }

    /** The pages with any part between [from] and [to]. */
    fun pagesIn(
        from: Double,
        to: Double,
    ): IntRange {
        if (count == 0 || to <= 0.0 || from >= height) return IntRange.EMPTY
        val first = pageAt(from).let { if (tops[it] + heights[it] <= from) it + 1 else it }
        val last = pageAt(to).let { if (tops[it] >= to) it - 1 else it }
        return first..last
    }
}

/** A portrait sheet of paper, for a page that claims no usable shape. */
private const val PAPER_RATIO = 0.707f
private const val NARROWEST_RATIO = 0.01f
private const val WIDEST_RATIO = 100f

/** A layout cannot measure a box much taller than this. */
private const val TALLEST_PAGE = 100_000f

/** A file may claim any page size, so a ratio that no layout can take is replaced or capped. */
internal fun usableRatio(ratio: Float): Float =
    if (ratio.isFinite() && ratio > 0f) ratio.coerceIn(NARROWEST_RATIO, WIDEST_RATIO) else PAPER_RATIO

/**
 * Stacks pages of [ratios] with [gap] between them, as wide as the viewport and [maxWidth] allow. A
 * single page is instead shown whole, unless that would make it narrower than half that width, as a
 * long screenshot would be.
 */
internal fun pageLayout(
    ratios: List<Float>,
    viewport: Size,
    insets: PageInsets,
    gap: Float,
    maxWidth: Float,
): PageLayout {
    val fit = min(viewport.width - insets.left - insets.right, maxWidth).coerceAtLeast(1f)
    val room = viewport.height - insets.top - insets.bottom
    val whole = ratios.singleOrNull()?.let { min(fit, room * usableRatio(it)) }
    val width = if (whole != null && whole >= fit / 2) whole else fit
    val heights = FloatArray(ratios.size) { (width / usableRatio(ratios[it])).coerceIn(1f, TALLEST_PAGE) }
    val tops = DoubleArray(ratios.size)
    for (index in 1 until ratios.size) tops[index] = tops[index - 1] + heights[index - 1] + gap
    return PageLayout(viewport, insets, width, tops, heights)
}
