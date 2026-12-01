package com.otusfoss.core.storage

import android.content.Context
import java.security.GeneralSecurityException
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import kotlin.io.encoding.Base64

/**
 * AES-256-GCM with the device's storage key. The key is random, and it is kept in app-private
 * preferences wrapped by a key that never leaves the Android Keystore, so each seal and open runs
 * in the process without a Keystore call. Each sealed text gets a fresh nonce.
 *
 * Bytes are sealed without any text in between: the [isSealedBytes] header, a fresh nonce, then the
 * ciphertext and its tag, with the header and context as associated data, so neither the format
 * byte nor the context can be changed or swapped.
 */
public class KeystoreTextCipher internal constructor(
    loadKey: () -> StorageKey,
) : TextCipher {
    public constructor(
        context: Context,
        preferencesName: String = "otus_storage_key",
        keyAlias: String = "otus.storage.key",
    ) : this({
        storageKey(
            context.applicationContext.getSharedPreferences(preferencesName, Context.MODE_PRIVATE),
            KeystoreKeyWrap(keyAlias),
        )
    })

    private val loaded by lazy(loadKey)
    private val key get() = loaded.key

    override val keyLife: KeyLife get() = loaded.life
    private val random = SecureRandom()

    override fun seal(
        text: String,
        context: String,
    ): String {
        val nonce = ByteArray(NONCE_BYTES).also(random::nextBytes)
        val sealed = cipher(Cipher.ENCRYPT_MODE, nonce, context.encodeToByteArray()).doFinal(text.encodeToByteArray())
        return SEALED_PREFIX + Base64.encode(nonce + sealed)
    }

    override fun open(
        sealed: String,
        context: String,
    ): String? =
        try {
            sealed
                .takeIf(::isSealedText)
                ?.let { Base64.decode(it.substring(SEALED_PREFIX.length)) }
                ?.takeIf { it.size >= NONCE_BYTES }
                ?.let { bytes ->
                    cipher(Cipher.DECRYPT_MODE, bytes.copyOf(NONCE_BYTES), context.encodeToByteArray())
                        .doFinal(bytes, NONCE_BYTES, bytes.size - NONCE_BYTES)
                        .decodeToString()
                }
        } catch (_: GeneralSecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }

    override fun sealBytes(
        bytes: ByteArray,
        context: String,
    ): ByteArray {
        val header = sealedBytesHeader(BINARY_FORMAT)
        val nonce = ByteArray(NONCE_BYTES).also(random::nextBytes)
        return header + nonce + cipher(Cipher.ENCRYPT_MODE, nonce, header + context.encodeToByteArray()).doFinal(bytes)
    }

    override fun openBytes(
        sealed: ByteArray,
        context: String,
    ): ByteArray? =
        try {
            sealed
                .takeIf { hasSealedBytesHeader(it, BINARY_FORMAT) && it.size >= SEALED_BYTES_HEADER + NONCE_BYTES }
                ?.let {
                    val header = it.copyOf(SEALED_BYTES_HEADER)
                    val nonce = it.copyOfRange(SEALED_BYTES_HEADER, SEALED_BYTES_HEADER + NONCE_BYTES)
                    val body = SEALED_BYTES_HEADER + NONCE_BYTES
                    cipher(Cipher.DECRYPT_MODE, nonce, header + context.encodeToByteArray()).doFinal(
                        it,
                        body,
                        it.size - body,
                    )
                }
        } catch (_: GeneralSecurityException) {
            null
        }

    private fun cipher(
        mode: Int,
        nonce: ByteArray,
        associated: ByteArray,
    ): Cipher =
        Cipher.getInstance(TRANSFORMATION).apply {
            init(mode, key, GCMParameterSpec(TAG_BITS, nonce))
            updateAAD(associated)
        }

    private companion object {
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val TAG_BITS = 128
        const val NONCE_BYTES = 12
    }
}
