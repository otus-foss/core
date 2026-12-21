package com.otusfoss.core.json.types

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PatchPathsTest {
    @Test
    fun escapedTokensAreDecoded() {
        assertEquals(listOf("a/b", "m~n"), patchTokens("a~1b/m~0n"))
        // RFC 6901, section 4: "~01" is "~1", because "~1" decodes before "~0".
        assertEquals(listOf("a/b", "~1"), patchTokens("a~1b/~01"))
    }

    @Test
    fun tokensAreTheReverseOfAPath() {
        val segments = listOf("keywords", "a/b~c", "~1")
        assertEquals(segments, patchTokens(patchPath(*segments.toTypedArray())))
    }

    @Test
    fun aTildeMustStartAnEscape() {
        for (key in listOf("a~2", "a~", "~", "a~~0")) {
            assertFailsWith<IllegalArgumentException>(key) { patchTokens(key) }
        }
    }
}
