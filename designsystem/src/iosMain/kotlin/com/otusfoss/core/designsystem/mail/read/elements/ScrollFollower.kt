package com.otusfoss.core.designsystem.mail.read.elements

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGPointMake
import platform.UIKit.UIScreen
import platform.UIKit.UIScrollView
import platform.UIKit.UIScrollViewDelegateProtocol
import platform.UIKit.UIView
import platform.darwin.NSObject

/**
 * Tells [scroll] where a web view's own scroll [view] is, and scrolls it when a drag starts outside
 * it. UIKit counts in points and Compose in pixels.
 */
@OptIn(ExperimentalForeignApi::class)
internal class ScrollFollower(
    private val scroll: HtmlScroll,
) : NSObject(),
    UIScrollViewDelegateProtocol {
    var view: UIScrollView? = null

    /** Kept apart, since one class cannot extend both Kotlin and Objective-C types. */
    val scroller = HtmlScroller(::scrollBy)

    private val density = UIScreen.mainScreen.scale.toFloat()

    // WebKit fits a wide page by itself, before the user can zoom it.
    private var zoomedByUser = false

    override fun scrollViewDidScroll(scrollView: UIScrollView) {
        val y = scrollView.contentOffset.useContents { y }
        scroll.scrolledTo(y.toFloat() * density, atEnd = y >= scrollView.end - 1)
    }

    override fun scrollViewWillBeginZooming(
        scrollView: UIScrollView,
        withView: UIView?,
    ) {
        zoomedByUser = true
    }

    override fun scrollViewDidZoom(scrollView: UIScrollView) {
        scroll.zoomedTo(scrollView.zoomScale.toFloat())
        if (!zoomedByUser) scroll.fitted()
    }

    private fun scrollBy(delta: Float): Float {
        val view = view ?: return 0f
        val (x, y) = view.contentOffset.useContents { x to y }
        val target = (y + delta / density).coerceIn(0.0, view.end.coerceAtLeast(0.0))
        view.setContentOffset(CGPointMake(x, target), animated = false)
        return ((target - y) * density).toFloat()
    }
}

/** How far down this view scrolls. It keeps the room under the page as an inset, outside its content. */
@OptIn(ExperimentalForeignApi::class)
private val UIScrollView.end: Double
    get() {
        val content = contentSize.useContents { height } + contentInset.useContents { bottom }
        return content - bounds.useContents { size.height }
    }
