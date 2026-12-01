package com.otusfoss.core.storage

import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KeychainSealedBytesTest {
    private val cipher = cipherWith(1)
    private val context = "remote-image:a/b"

    @Test
    fun sealedBytesOfEverySizeOpenAgain() {
        listOf(0, 1, 15, 16, 17, 31, 32, 300_000).forEach { size ->
            val bytes = ByteArray(size) { (it * 31 + 7).toByte() }
            val sealed = cipher.sealBytes(bytes, context)
            assertTrue(isSealedBytes(sealed))
            assertEquals(SEALED_BYTES_HEADER + BLOCK + (size / BLOCK + 1) * BLOCK + MAC, sealed.size, "size $size")
            assertContentEquals(bytes, cipher.openBytes(sealed, context), "size $size")
            if (size >= 32) assertFalse(sealed.toList().windowed(32).any { it == bytes.copyOf(32).toList() })
        }
        val bytes = ByteArray(100) { it.toByte() }
        assertFalse(cipher.sealBytes(bytes).contentEquals(cipher.sealBytes(bytes)))
    }

    @Test
    fun opensAKnownAnswerSoTheFormatStaysPut() {
        val sealed = hex(KNOWN_ANSWER)
        assertContentEquals("known answer".encodeToByteArray(), cipher.openBytes(sealed, "remote-image:kat"))
        assertNull(cipher.openBytes(sealed, "remote-image:ka"))
    }

    @Test
    fun anotherContextKeyOrAnyChangedByteDoesNotOpen() {
        val sealed = cipher.sealBytes(ByteArray(40) { it.toByte() }, context)
        assertNull(cipher.openBytes(sealed, "remote-image:a/c"))
        assertNull(cipherWith(2).openBytes(sealed, context))
        sealed.indices.forEach { at ->
            val changed = sealed.copyOf().also { it[at] = (it[at].toInt() xor 1).toByte() }
            assertNull(cipher.openBytes(changed, context), "byte $at")
        }
    }

    @Test
    fun refusesEveryCutShortLength() {
        val sealed = cipher.sealBytes(ByteArray(40) { it.toByte() }, context)
        val prefix = SEALED_BYTES_HEADER + BLOCK
        listOf(
            0,
            SEALED_BYTES_HEADER,
            prefix,
            prefix + BLOCK,
            prefix + BLOCK + MAC - 1,
            prefix + 2 * BLOCK + MAC - 1,
            sealed.size - 1,
        ).forEach { assertNull(cipher.openBytes(sealed.copyOf(it), context), "cut at $it") }
        val unaligned = sealed.copyOfRange(0, prefix + BLOCK + 1) + sealed.copyOfRange(sealed.size - MAC, sealed.size)
        assertNull(cipher.openBytes(unaligned, context))
    }

    @Test
    fun sealedBytesAndSealedTextNeverStandInForEachOther() {
        val sealedBytes = cipher.sealBytes("same words".encodeToByteArray(), context)
        val asText = SEALED_PREFIX + Base64.encode(sealedBytes.copyOfRange(SEALED_BYTES_HEADER, sealedBytes.size))
        assertNull(cipher.open(asText, context))
        val sealedText = cipher.seal("same words", context)
        assertNull(cipher.openBytes(sealedText.encodeToByteArray(), context))
        val textBody = Base64.decode(sealedText.removePrefix(SEALED_PREFIX))
        assertNull(cipher.openBytes(sealedBytesHeader(BINARY_FORMAT) + textBody, context))
    }

    private fun cipherWith(seed: Int) =
        KeychainTextCipher {
            StorageKeys(ByteArray(64) { (it * seed).toByte() }, KeyLife.Kept)
        }

    private companion object {
        const val BLOCK = 16
        const val MAC = 32

        /** "known answer" sealed under "remote-image:kat" with keys 0..63 and IV 0..15, made outside Kotlin. */
        const val KNOWN_ANSWER =
            "4f534201000102030405060708090a0b0c0d0e0fb8055e9186ba8b2642273411a47ad87a" +
                "aee0cf1ad3f38168dc6081a1e9de5b0e0c616ef4baae6eba9363252c9bdfac7f"

        fun hex(text: String): ByteArray = text.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}
