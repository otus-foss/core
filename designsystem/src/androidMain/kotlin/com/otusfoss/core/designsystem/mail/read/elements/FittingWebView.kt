package com.otusfoss.core.designsystem.mail.read.elements

import android.content.Context
import android.view.MotionEvent
import android.webkit.WebView
import kotlin.math.roundToInt

/**
 * A view that zooms a page wider than itself out until it fits. Mail laid out at a fixed width,
 * such as a 600 px newsletter, would otherwise need sideways scrolling, since the page's viewport
 * is the view's width.
 */
internal class FittingWebView(
    context: Context,
) : WebView(context),
    HtmlScroller {
    override fun scrollBy(delta: Float): Float {
        val end = (computeVerticalScrollRange() - height).coerceAtLeast(0)
        val step = delta.roundToInt().coerceIn(-scrollY, (end - scrollY).coerceAtLeast(0))
        scrollBy(0, step)
        // A step below one pixel counts as taken, so a slow drag does not end as if at an edge.
        return if (step == delta.roundToInt()) delta else step.toFloat()
    }

    /** Whether the user touched the page since it was ready, and so may have zoomed it. */
    var touched: Boolean = false

    /** How many times as wide as this view the page is without zoom, at [scale] or else the screen's density. */
    fun pageWidths(scale: Float?): Float {
        val zoom = (scale ?: resources.displayMetrics.density) / resources.displayMetrics.density
        return if (width > 0) computeHorizontalScrollRange() / (width * zoom) else 1f
    }

    fun fitWidth() {
        val content = computeHorizontalScrollRange()
        if (width > 0 && content > width) zoomBy((width.toFloat() / content).coerceAtLeast(MIN_FIT_ZOOM))
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        touched = true
        return super.dispatchTouchEvent(event)
    }
}

/** Runs [drawn] once the view can draw the page it was last told to load. */
internal fun WebView.onceDrawn(drawn: () -> Unit) =
    postVisualStateCallback(
        0,
        object : WebView.VisualStateCallback() {
            override fun onComplete(requestId: Long) = drawn()
        },
    )
