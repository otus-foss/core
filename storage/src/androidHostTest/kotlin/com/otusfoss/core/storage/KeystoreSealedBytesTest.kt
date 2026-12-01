package com.otusfoss.core.storage

import javax.crypto.spec.SecretKeySpec
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KeystoreSealedBytesTest {
    private val cipher = cipherWith(1)
    private val bytes = ByteArray(300_000) { (it * 31).toByte() }

    @Test
    fun sealedBytesOpenAgainWithoutText() {
        val sealed = cipher.sealBytes(bytes, "remote-image:a/b")
        assertTrue(isSealedBytes(sealed))
        assertEquals(SEALED_BYTES_HEADER + 12 + bytes.size + 16, sealed.size)
        assertFalse(sealed.copyOfRange(16, 1_016).contentEquals(bytes.copyOf(1_000)))
        assertContentEquals(bytes, cipher.openBytes(sealed, "remote-image:a/b"))
        assertContentEquals(ByteArray(0), cipher.openBytes(cipher.sealBytes(ByteArray(0))))
        assertFalse(cipher.sealBytes(bytes).contentEquals(cipher.sealBytes(bytes)))
    }

    @Test
    fun anotherContextKeyOrAnyChangedByteDoesNotOpen() {
        val sealed = cipher.sealBytes(bytes.copyOf(64), "remote-image:a/b")
        assertNull(cipher.openBytes(sealed, "remote-image:a/c"))
        assertNull(cipherWith(2).openBytes(sealed, "remote-image:a/b"))
        sealed.indices.forEach { at ->
            val changed = sealed.copyOf().also { it[at] = (it[at].toInt() xor 1).toByte() }
            assertNull(cipher.openBytes(changed, "remote-image:a/b"), "byte $at")
        }
        assertNull(cipher.openBytes(sealed.copyOf(sealed.size - 1), "remote-image:a/b"))
        assertNull(cipher.openBytes(sealed.copyOf(SEALED_BYTES_HEADER + 4), "remote-image:a/b"))
        assertNull(cipher.openBytes(bytes, "remote-image:a/b"))
        assertNull(cipher.openBytes(MarkingTextCipher().sealBytes(bytes, "x"), "x"))
    }

    private fun cipherWith(seed: Int) =
        KeystoreTextCipher { StorageKey(SecretKeySpec(ByteArray(32) { (it * seed).toByte() }, "AES"), KeyLife.Kept) }
}
