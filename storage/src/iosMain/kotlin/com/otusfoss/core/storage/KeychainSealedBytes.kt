package com.otusfoss.core.storage

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.Pinned
import kotlinx.cinterop.ULongVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.CoreCrypto.CCCrypt
import platform.CoreCrypto.CCHmacContext
import platform.CoreCrypto.CCHmacFinal
import platform.CoreCrypto.CCHmacInit
import platform.CoreCrypto.CCHmacUpdate
import platform.CoreCrypto.CC_SHA256_DIGEST_LENGTH
import platform.CoreCrypto.kCCAlgorithmAES
import platform.CoreCrypto.kCCBlockSizeAES128
import platform.CoreCrypto.kCCDecrypt
import platform.CoreCrypto.kCCEncrypt
import platform.CoreCrypto.kCCHmacAlgSHA256
import platform.CoreCrypto.kCCOptionPKCS7Padding
import platform.CoreCrypto.kCCSuccess

/**
 * [bytes] sealed with AES-256-CBC under [cipherKey]: the [isSealedBytes] header, a fresh 16-byte
 * IV, the padded ciphertext, then an HMAC-SHA-256 under [macKey] over `bytes:`, the context's length
 * and bytes, and everything before the MAC. The label keeps the MAC input apart from sealed text's.
 * The result is allocated once and filled in place.
 */
@OptIn(ExperimentalForeignApi::class)
internal fun sealBytesWith(
    cipherKey: ByteArray,
    macKey: ByteArray,
    bytes: ByteArray,
    context: String,
): ByteArray {
    val encrypted = (bytes.size / BLOCK + 1) * BLOCK
    val sealed = ByteArray(PREFIX + encrypted + MAC_BYTES)
    sealedBytesHeader(BINARY_FORMAT).copyInto(sealed)
    randomBytes(BLOCK).copyInto(sealed, SEALED_BYTES_HEADER)
    val iv = Slice(sealed, SEALED_BYTES_HEADER, BLOCK)
    val written = crypt(kCCEncrypt, cipherKey, iv, Slice(bytes, 0, bytes.size), Slice(sealed, PREFIX, encrypted))
    check(written == encrypted) { "CCCrypt wrote $written of $encrypted bytes." }
    bytesMac(macKey, context, Slice(sealed, 0, PREFIX + encrypted)).copyInto(sealed, PREFIX + encrypted)
    return sealed
}

/**
 * The bytes [sealBytesWith] sealed into [sealed] under [context]; null when the header, the
 * lengths, or the MAC is wrong. The MAC is checked in place before anything is decrypted, and the
 * ciphertext is decrypted from where it lies.
 */
@OptIn(ExperimentalForeignApi::class)
internal fun openBytesWith(
    cipherKey: ByteArray,
    macKey: ByteArray,
    sealed: ByteArray,
    context: String,
): ByteArray? {
    val encrypted = sealed.size - PREFIX - MAC_BYTES
    val shaped = hasSealedBytesHeader(sealed, BINARY_FORMAT) && encrypted >= BLOCK && encrypted % BLOCK == 0
    val authentic =
        shaped &&
            sameBytesAt(bytesMac(macKey, context, Slice(sealed, 0, PREFIX + encrypted)), sealed, PREFIX + encrypted)
    return if (authentic) {
        try {
            // CommonCrypto may ask for a block more than the ciphertext before it removes the padding.
            val opened = ByteArray(encrypted + BLOCK)
            val iv = Slice(sealed, SEALED_BYTES_HEADER, BLOCK)
            val written =
                crypt(kCCDecrypt, cipherKey, iv, Slice(sealed, PREFIX, encrypted), Slice(opened, 0, opened.size))
            opened.copyOf(written)
        } catch (_: IllegalStateException) {
            null
        }
    } else {
        null
    }
}

/** A part of an array, so the crypto calls read and write in place. */
private class Slice(
    val bytes: ByteArray,
    val at: Int,
    val size: Int,
)

/** [input] encrypted or decrypted into [output] as [operation] says, with PKCS#7 padding; the bytes written. */
@OptIn(ExperimentalForeignApi::class)
private fun crypt(
    operation: UInt,
    key: ByteArray,
    iv: Slice,
    input: Slice,
    output: Slice,
): Int =
    memScoped {
        val moved = alloc<ULongVar>()
        val status =
            pinned(key, iv.bytes, input.bytes, output.bytes) { keyPin, ivPin, inputPin, outputPin ->
                CCCrypt(
                    operation,
                    kCCAlgorithmAES,
                    kCCOptionPKCS7Padding,
                    keyPin.addressOf(0),
                    KEY_BYTES.toULong(),
                    ivPin.addressOf(iv.at),
                    // addressOf needs an element to point at, so an empty input borrows the output's.
                    if (input.size == 0) outputPin.addressOf(output.at) else inputPin.addressOf(input.at),
                    input.size.toULong(),
                    outputPin.addressOf(output.at),
                    output.size.toULong(),
                    moved.ptr,
                )
            }
        check(status == kCCSuccess) { "CCCrypt failed ($status)." }
        moved.value.toInt()
    }

/** The MAC of [body] under [context], streamed through the HMAC, so no MAC input is put together. */
@OptIn(ExperimentalForeignApi::class)
private fun bytesMac(
    macKey: ByteArray,
    context: String,
    body: Slice,
): ByteArray =
    memScoped {
        val hmac = alloc<CCHmacContext>()
        val named = context.encodeToByteArray()
        val label = "bytes:${named.size}:".encodeToByteArray() + named
        val mac = ByteArray(MAC_BYTES)
        pinned(macKey, label, body.bytes, mac) { keyPin, labelPin, bodyPin, macPin ->
            CCHmacInit(hmac.ptr, kCCHmacAlgSHA256, keyPin.addressOf(0), KEY_BYTES.toULong())
            CCHmacUpdate(hmac.ptr, labelPin.addressOf(0), label.size.toULong())
            CCHmacUpdate(hmac.ptr, bodyPin.addressOf(body.at), body.size.toULong())
            CCHmacFinal(hmac.ptr, macPin.addressOf(0))
        }
        mac
    }

/** Runs [block] with four arrays pinned. */
@OptIn(ExperimentalForeignApi::class)
private inline fun <T> pinned(
    first: ByteArray,
    second: ByteArray,
    third: ByteArray,
    fourth: ByteArray,
    block: (Pinned<ByteArray>, Pinned<ByteArray>, Pinned<ByteArray>, Pinned<ByteArray>) -> T,
): T =
    first.usePinned { a ->
        second.usePinned { b -> third.usePinned { c -> fourth.usePinned { d -> block(a, b, c, d) } } }
    }

/** Whether [mac] equals the bytes of [sealed] from [at], comparing every byte whatever the first difference. */
private fun sameBytesAt(
    mac: ByteArray,
    sealed: ByteArray,
    at: Int,
): Boolean =
    sealed.size - at == mac.size &&
        mac.indices.fold(
            0,
        ) { difference, index -> difference or (mac[index].toInt() xor sealed[at + index].toInt()) } ==
        0

private val BLOCK = kCCBlockSizeAES128.toInt()
private val PREFIX = SEALED_BYTES_HEADER + BLOCK
private const val MAC_BYTES = CC_SHA256_DIGEST_LENGTH
