package com.otusfoss.core.storage

import kotlin.io.encoding.Base64

/**
 * Seals text and bytes kept on the device, so that only this app on this device reads them again. A
 * platform's cipher keeps its key in the Android Keystore or the iOS Keychain.
 */
public interface TextCipher {
    /** How long this cipher's key lasts, which decides what a [SealedMapStore] may replace. */
    public val keyLife: KeyLife

    /**
     * [text] as sealed text. [context] names where it is kept, such as a store or a row; text opens
     * only with the context it was sealed with, so sealed values cannot be swapped.
     */
    public fun seal(
        text: String,
        context: String = "",
    ): String

    /** The text sealed into [sealed]; null when this cipher did not seal it under [context], or it changed. */
    public fun open(
        sealed: String,
        context: String = "",
    ): String?

    /**
     * [bytes] sealed under [context], with the same key as text: a versioned header (see
     * [isSealedBytes]) and the sealed bytes, which open only with that context and never as text.
     * The platform ciphers seal the bytes themselves, with no text in between. This default, for a
     * cipher without a binary form, seals them as Base64 text with [seal] under a context derived
     * from [context], so it takes at least a third more space.
     */
    public fun sealBytes(
        bytes: ByteArray,
        context: String = "",
    ): ByteArray =
        sealedBytesHeader(TEXT_FORMAT) + seal(Base64.encode(bytes), textContextOfBytes(context)).encodeToByteArray()

    /** The bytes sealed into [sealed]; null when this cipher did not seal them under [context], or they changed. */
    public fun openBytes(
        sealed: ByteArray,
        context: String = "",
    ): ByteArray? =
        sealedBytesBody(sealed, TEXT_FORMAT)
            ?.let { open(it.decodeToString(), textContextOfBytes(context)) }
            ?.let { text -> Base64.decodeOrNull(text) }
}

/** The text context the default byte sealing uses, so sealed bytes never open as the text of [context]. */
private fun textContextOfBytes(context: String): String = "bytes:${context.length}:$context"

/** How long a [TextCipher]'s key lasts. */
public enum class KeyLife {
    /**
     * The device's first key, made by this process. Only now may a store saved before sealing
     * began be taken in, since no later start can tell such a store from one planted in the files.
     */
    First,

    /** A key the device keeps, which later processes use again. */
    Kept,

    /**
     * A key for this process only, while the Keystore or Keychain does not answer. A sealed value
     * that does not open now may open again later, so it must not be replaced.
     */
    ProcessOnly,
}

/** Whether [text] has the form every [TextCipher] gives sealed text. Plain saved text never starts this way. */
public fun isSealedText(text: String): Boolean = text.startsWith(SEALED_PREFIX)

/** Starts every sealed text, with the format's version. */
public const val SEALED_PREFIX: String = "otus-sealed-1:"

/**
 * Whether [bytes] has the header every [TextCipher.sealBytes] gives: the bytes `OSB`, then one byte
 * naming the format, so later formats can be told apart. It checks only the magic bytes: a JPEG,
 * PNG, GIF, WebP, or AVIF never starts so, but other plain data could.
 */
public fun isSealedBytes(bytes: ByteArray): Boolean =
    bytes.size >= SEALED_BYTES_HEADER && SEALED_BYTES_MAGIC.indices.all { bytes[it] == SEALED_BYTES_MAGIC[it] }

/** The header of bytes sealed in [format]. */
internal fun sealedBytesHeader(format: Byte): ByteArray = SEALED_BYTES_MAGIC + format

/** Whether [sealed] starts with the header of [format]. */
internal fun hasSealedBytesHeader(
    sealed: ByteArray,
    format: Byte,
): Boolean = isSealedBytes(sealed) && sealed[SEALED_BYTES_MAGIC.size] == format

/** What follows the header of [format] in [sealed], or null when it has another header. */
internal fun sealedBytesBody(
    sealed: ByteArray,
    format: Byte,
): ByteArray? = if (hasSealedBytesHeader(sealed, format)) sealed.copyOfRange(SEALED_BYTES_HEADER, sealed.size) else null

private fun Base64.decodeOrNull(text: String): ByteArray? =
    try {
        decode(text)
    } catch (_: IllegalArgumentException) {
        null
    }

private val SEALED_BYTES_MAGIC = "OSB".encodeToByteArray()

/** The magic bytes and the format byte. */
internal const val SEALED_BYTES_HEADER: Int = 4

/** Bytes a platform cipher sealed itself: the first binary format. */
internal const val BINARY_FORMAT: Byte = 1

/** Bytes the default [TextCipher.sealBytes] sealed as text. */
internal const val TEXT_FORMAT: Byte = 2

/** Bytes [MarkingTextCipher] marked, which hides nothing. */
internal const val MARKED_FORMAT: Byte = 3

/**
 * A [TextCipher] for previews and tests. It hides nothing: it only marks the text or bytes and ties
 * them to their context, so tests can tell sealed values from plain and see a swapped value refused.
 */
public class MarkingTextCipher(
    override val keyLife: KeyLife = KeyLife.Kept,
) : TextCipher {
    override fun seal(
        text: String,
        context: String,
    ): String = "$SEALED_PREFIX${context.length}:$context$text"

    override fun open(
        sealed: String,
        context: String,
    ): String? = sealed.removePrefixOrNull("$SEALED_PREFIX${context.length}:$context")

    override fun sealBytes(
        bytes: ByteArray,
        context: String,
    ): ByteArray = sealedBytesHeader(MARKED_FORMAT) + markOf(context) + bytes

    override fun openBytes(
        sealed: ByteArray,
        context: String,
    ): ByteArray? {
        val mark = sealedBytesHeader(MARKED_FORMAT) + markOf(context)
        val marked = sealed.size >= mark.size && mark.indices.all { sealed[it] == mark[it] }
        return if (marked) sealed.copyOfRange(mark.size, sealed.size) else null
    }

    private fun markOf(context: String): ByteArray = "${context.length}:$context".encodeToByteArray()
}

private fun String.removePrefixOrNull(prefix: String): String? =
    if (startsWith(prefix)) substring(prefix.length) else null
