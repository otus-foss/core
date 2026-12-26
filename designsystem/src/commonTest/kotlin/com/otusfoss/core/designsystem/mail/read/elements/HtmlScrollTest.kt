package com.otusfoss.core.designsystem.mail.read.elements

import kotlin.test.Test
import kotlin.test.assertEquals

class HtmlScrollTest {
    private val scroll = HtmlScroll().apply { follow({ 0f }, spacer = 100f) }

    @Test
    fun aPageZoomedOutToFitStartsAtItsRestingPlace() {
        scroll.zoomedTo(0.5f)
        scroll.fitted()

        assertEquals(0f, scroll.offset)
    }

    @Test
    fun zoomingInOnAFittedPageMovesItsTextDownWithTheRoomAboveIt() {
        scroll.zoomedTo(0.5f)
        scroll.fitted()
        scroll.zoomedTo(1f)

        assertEquals(-100f, scroll.offset)
    }

    @Test
    fun scrollingMovesTheTextUp() {
        scroll.scrolledTo(40f, atEnd = false)

        assertEquals(40f, scroll.offset)
    }
}
