package com.otusfoss.core.designsystem.mail.read.elements

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RefusedRemoteTest {
    private val refuses = { url: String -> "192.168." in url }

    @Test
    fun onlyAWebRequestTheAppRefusesIsAnswered() {
        assertEquals(403, refusedRemote("https://192.168.1.1/x.png", true, refuses)?.statusCode)
        assertNull(refusedRemote("https://shop.com/logo.png", true, refuses))
        assertNull(refusedRemote("data:image/png;base64,192.168.", true, refuses))
    }

    @Test
    fun aPageThatLoadsNothingRemoteLooksUpNoName() {
        val looksUp = { url: String -> error("looked up $url") }

        assertNull(refusedRemote("https://tracker.shop.com/open.gif", false, looksUp))
    }
}
