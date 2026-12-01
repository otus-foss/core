package com.otusfoss.core.storage

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KeychainSealedBytesTest {
    private val cipher = cipherWith(1)
    private val bytes = ByteArray(300_000) { (it * 31).toByte() }

    @Test
    fun sealedBytesOpenAgainWithoutText() {
        val sealed = cipher.sealBytes(bytes, "remote-image:a/b")
        assertTrue(isSealedBytes(sealed))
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
        assertNull(cipher.openBytes(bytes, "remote-image:a/b"))
        assertNull(cipher.openBytes(cipher.seal("text", "x").encodeToByteArray(), "x"))
    }

    private fun cipherWith(seed: Int) =
        KeychainTextCipher {
            StorageKeys(ByteArray(64) { (it * seed).toByte() }, KeyLife.Kept)
        }
}
