package com.otusfoss.core.designsystem.mail.read.elements

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue

/**
 * Where an [HtmlView]'s page is scrolled to. Parts drawn over the page follow its text with
 * [offset], and a drag on them scrolls the page when they pass this to
 * [scrollable][androidx.compose.foundation.gestures.scrollable].
 */
@Stable
public class HtmlScroll private constructor(
    private val port: HtmlPort,
) : ScrollableState by ScrollableState({ delta -> port.view?.scrollBy(delta) ?: 0f }) {
    public constructor() : this(HtmlPort())

    /** How many pixels the start of the text sits above its resting place; 0 with the page at its top. */
    public var offset: Float by mutableFloatStateOf(0f)
        private set

    /** How far the view zoomed its page out to fit a layout wider than the screen; 1 when it did not. */
    internal var fit: Float by mutableFloatStateOf(1f)
        private set

    private var spacer = 0f
    private var y = 0f
    private var zoom = 1f

    /** Follows a new [view], whose page starts with [spacer] pixels of room at its natural size. */
    internal fun follow(
        view: HtmlScroller,
        spacer: Float,
    ) {
        port.view = view
        this.spacer = spacer
        zoom = 1f
        fit = 1f
    }

    /** Forgets [view], unless a newer one took its place. */
    internal fun leave(view: HtmlScroller) {
        if (port.view == view) port.view = null
    }

    /** Takes the current zoom as the one that fits the page into the view. */
    internal fun fitted() {
        fit = zoom
        update()
    }

    internal fun zoomedTo(zoom: Float) {
        this.zoom = zoom
        update()
    }

    internal fun scrolledTo(y: Float) {
        this.y = y
        update()
    }

    /** The view already sits where its fitted room ends, so only zooming past that moves the text. */
    private fun update() {
        offset = y - spacer * (zoom - fit)
    }
}

/** The web view an [HtmlScroll] moves; [scrollBy] takes pixels, down when positive, and returns how far it went. */
internal fun interface HtmlScroller {
    fun scrollBy(delta: Float): Float
}

internal class HtmlPort {
    var view: HtmlScroller? = null
}
