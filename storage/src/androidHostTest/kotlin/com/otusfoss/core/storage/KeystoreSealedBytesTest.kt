package com.otusfoss.core.storage

import javax.crypto.spec.SecretKeySpec
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KeystoreSealedBytesTest {
    private val cipher = cipherWith(1)
    private val bytes = ByteArray(300_000) { (it * 31).toByte() }
    private val context = "remote-image:a/b"

    @Test
    fun sealedBytesOpenAgainWithoutText() {
        val sealed = cipher.sealBytes(bytes, context)
        assertTrue(isSealedBytes(sealed))
        assertEquals(SEALED_BYTES_HEADER + NONCE + bytes.size + TAG, sealed.size)
        assertFalse(sealed.toList().windowed(64, 4096).any { it == bytes.copyOf(64).toList() })
        assertContentEquals(bytes, cipher.openBytes(sealed, context))
        assertContentEquals(ByteArray(0), cipher.openBytes(cipher.sealBytes(ByteArray(0))))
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
        val sealed = cipher.sealBytes(bytes.copyOf(64), context)
        assertNull(cipher.openBytes(sealed, "remote-image:a/c"))
        assertNull(cipherWith(2).openBytes(sealed, context))
        sealed.indices.forEach { at ->
            val changed = sealed.copyOf().also { it[at] = (it[at].toInt() xor 1).toByte() }
            assertNull(cipher.openBytes(changed, context), "byte $at")
        }
        assertNull(cipher.openBytes(bytes, context))
        assertNull(cipher.openBytes(MarkingTextCipher().sealBytes(bytes, context), context))
    }

    @Test
    fun refusesEveryCutShortLength() {
        val sealed = cipher.sealBytes(bytes.copyOf(64), context)
        val prefix = SEALED_BYTES_HEADER + NONCE
        listOf(
            0,
            3,
            SEALED_BYTES_HEADER,
            prefix - 1,
            prefix,
            prefix + 1,
            prefix + TAG - 1,
            prefix + TAG,
            sealed.size - 1,
        ).forEach { assertNull(cipher.openBytes(sealed.copyOf(it), context), "cut at $it") }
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
        KeystoreTextCipher { StorageKey(SecretKeySpec(ByteArray(32) { (it * seed).toByte() }, "AES"), KeyLife.Kept) }

    private companion object {
        const val NONCE = 12
        const val TAG = 16

        /** "known answer" sealed under "remote-image:kat" with key 0..31 and nonce 100..111, made outside Kotlin. */
        const val KNOWN_ANSWER =
            "4f5342016465666768696a6b6c6d6e6f2375b11117c937f04d153a9a4cd313" +
                "8507170f936d746ebd9d605efe"

        fun hex(text: String): ByteArray = text.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}
