package com.otusfoss.core.designsystem.mail.read.elements

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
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

    /** Whether the end of the page is on screen, as of its last move. */
    public var atEnd: Boolean by mutableStateOf(false)
        private set

    /** How far the view zoomed its page out to fit a layout wider than the screen; 1 when it did not. */
    private var fit = 1f
    private var spacer = 0f
    private var y = 0f
    private var zoom = 1f

    /** Whether the page itself, with its room above the text, is at its top. */
    internal val atTop: Boolean get() = y <= 0f

    /** Follows a new [view], whose page starts with [spacer] pixels of room once it fits. */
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

    internal fun scrolledTo(
        y: Float,
        atEnd: Boolean,
    ) {
        this.y = y
        this.atEnd = atEnd
        update()
    }

    /** The room grows with the zoom, and only zooming past the one that fits moves the text. */
    private fun update() {
        offset = y - spacer * (zoom / fit - 1f)
    }
}

/** The web view an [HtmlScroll] moves; [scrollBy] takes pixels, down when positive, and returns how far it went. */
internal fun interface HtmlScroller {
    fun scrollBy(delta: Float): Float
}

internal class HtmlPort {
    var view: HtmlScroller? = null
}
