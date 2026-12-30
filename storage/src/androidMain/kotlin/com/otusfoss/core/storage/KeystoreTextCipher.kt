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
 * ciphertext and its 16-byte tag. The associated data is `FF`, the header, and the context, so
 * neither the format byte nor the context can be changed or swapped, and no sealed bytes ever
 * equal sealed text, whose associated data is only its UTF-8 context.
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

    /**
     * Each thread's cipher for text. A list opens hundreds of short texts, and finding the cipher by
     * name takes longer than opening one. Bytes get a cipher of their own, since one that opened a
     * large file may keep a buffer of its size.
     */
    private val textCiphers =
        object : ThreadLocal<Cipher>() {
            override fun initialValue(): Cipher = Cipher.getInstance(TRANSFORMATION)
        }
    private val textCipher get() = checkNotNull(textCiphers.get())

    override fun seal(
        text: String,
        context: String,
    ): String {
        val nonce = ByteArray(NONCE_BYTES).also(random::nextBytes)
        val parameters = GCMParameterSpec(TAG_BITS, nonce)
        val cipher = textCipher.started(Cipher.ENCRYPT_MODE, parameters, context.encodeToByteArray())
        val sealed = cipher.doFinal(text.encodeToByteArray())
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
                    textCipher
                        .started(
                            Cipher.DECRYPT_MODE,
                            GCMParameterSpec(TAG_BITS, bytes, 0, NONCE_BYTES),
                            context.encodeToByteArray(),
                        ).doFinal(bytes, NONCE_BYTES, bytes.size - NONCE_BYTES)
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
        val nonce = ByteArray(NONCE_BYTES).also(random::nextBytes)
        val parameters = GCMParameterSpec(TAG_BITS, nonce)
        val cipher =
            Cipher
                .getInstance(
                    TRANSFORMATION,
                ).started(Cipher.ENCRYPT_MODE, parameters, bytesAssociated(context))
        val sealed = ByteArray(BYTES_PREFIX + cipher.getOutputSize(bytes.size))
        sealedBytesHeader(BINARY_FORMAT).copyInto(sealed)
        nonce.copyInto(sealed, SEALED_BYTES_HEADER)
        val written = cipher.doFinal(bytes, 0, bytes.size, sealed, BYTES_PREFIX)
        return if (BYTES_PREFIX + written == sealed.size) sealed else sealed.copyOf(BYTES_PREFIX + written)
    }

    override fun openBytes(
        sealed: ByteArray,
        context: String,
    ): ByteArray? =
        try {
            if (hasSealedBytesHeader(sealed, BINARY_FORMAT) && sealed.size >= BYTES_PREFIX + TAG_BYTES) {
                val nonce = GCMParameterSpec(TAG_BITS, sealed, SEALED_BYTES_HEADER, NONCE_BYTES)
                Cipher
                    .getInstance(TRANSFORMATION)
                    .started(Cipher.DECRYPT_MODE, nonce, bytesAssociated(context))
                    .doFinal(sealed, BYTES_PREFIX, sealed.size - BYTES_PREFIX)
            } else {
                null
            }
        } catch (_: GeneralSecurityException) {
            null
        }

    private fun Cipher.started(
        mode: Int,
        nonce: GCMParameterSpec,
        associated: ByteArray,
    ): Cipher =
        apply {
            init(mode, key, nonce)
            updateAAD(associated)
        }

    /**
     * The associated data of sealed bytes: `FF`, a byte no UTF-8 text holds, so it never equals a
     * sealed text's context, then the header and the context.
     */
    private fun bytesAssociated(context: String): ByteArray =
        byteArrayOf(BYTES_DOMAIN) + sealedBytesHeader(BINARY_FORMAT) + context.encodeToByteArray()

    private companion object {
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val TAG_BITS = 128
        const val NONCE_BYTES = 12
        const val TAG_BYTES = TAG_BITS / 8
        const val BYTES_PREFIX = SEALED_BYTES_HEADER + NONCE_BYTES
        const val BYTES_DOMAIN: Byte = -1
    }
}
