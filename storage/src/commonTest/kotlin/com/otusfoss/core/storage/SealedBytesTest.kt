package com.otusfoss.core.storage

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SealedBytesTest {
    private val bytes = ByteArray(1_000) { (it * 7).toByte() }

    @Test
    fun theMarkingCipherTiesBytesToTheirContext() {
        val cipher = MarkingTextCipher()
        val sealed = cipher.sealBytes(bytes, "image:a")
        assertTrue(isSealedBytes(sealed))
        assertContentEquals(bytes, cipher.openBytes(sealed, "image:a"))
        assertNull(cipher.openBytes(sealed, "image:b"))
        assertNull(cipher.openBytes(sealed, "image:"))
        assertNull(cipher.openBytes(bytes, "image:a"))
        assertContentEquals(ByteArray(0), cipher.openBytes(cipher.sealBytes(ByteArray(0))))
    }

    @Test
    fun theMarkingFormatStaysPut() {
        val expected = byteArrayOf(0x4F, 0x53, 0x42, 3) + "3:ctxabc".encodeToByteArray()
        assertContentEquals(expected, MarkingTextCipher().sealBytes("abc".encodeToByteArray(), "ctx"))
    }

    @Test
    fun aCipherWithoutABinaryFormSealsBytesThroughItsText() {
        val cipher = TextOnlyCipher()
        val sealed = cipher.sealBytes(bytes, "image:a")
        assertTrue(isSealedBytes(sealed))
        assertContentEquals(bytes, cipher.openBytes(sealed, "image:a"))
        assertNull(cipher.openBytes(sealed, "image:b"))
        assertNull(MarkingTextCipher().openBytes(sealed, "image:a"))
        assertNull(cipher.openBytes(MarkingTextCipher().sealBytes(bytes, "image:a"), "image:a"))
        assertContentEquals(ByteArray(0), cipher.openBytes(cipher.sealBytes(ByteArray(0))))
        val body = sealed.copyOfRange(SEALED_BYTES_HEADER, sealed.size).decodeToString()
        assertNull(cipher.open(body, "image:a"))
        assertNull(cipher.openBytes(cipher.seal("text", "image:a").encodeToByteArray(), "image:a"))
    }

    @Test
    fun onlySealedBytesCarryTheHeader() {
        assertFalse(isSealedBytes(ByteArray(0)))
        assertFalse(isSealedBytes("OSB".encodeToByteArray()))
        assertFalse(isSealedBytes(byteArrayOf(0x89.toByte(), 'P'.code.toByte(), 'N'.code.toByte(), 'G'.code.toByte())))
    }

    /** Seals only text, as a cipher written before sealed bytes existed. */
    private class TextOnlyCipher : TextCipher {
        private val marking = MarkingTextCipher()
        override val keyLife: KeyLife = KeyLife.Kept

        override fun seal(
            text: String,
            context: String,
        ): String = marking.seal(text, context)

        override fun open(
            sealed: String,
            context: String,
        ): String? = marking.open(sealed, context)
    }
}
