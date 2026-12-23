package com.otusfoss.core.avatar

private const val MISS_RECORD: Byte = 0
private const val IMAGE_RECORD: Byte = 1
private const val STYLE_RECORD: Byte = 2

/**
 * This lookup result as one byte for its kind and then its image or style; null when the image is empty or
 * over [MAX_AVATAR_BYTES]. Files on the device and other installed Otus apps hold it, so keep the format.
 */
internal fun StoredAvatar.toRecord(): ByteArray? {
    val image = image
    val style = style
    return when {
        image != null -> image.bytes.takeIf { it.isStorable() }?.let { byteArrayOf(IMAGE_RECORD) + it }
        style != null -> byteArrayOf(STYLE_RECORD) + style.encoded().encodeToByteArray()
        else -> byteArrayOf(MISS_RECORD)
    }
}

/** The lookup result [record] holds, made at [created], or null when it can't be read. */
internal fun storedAvatar(
    record: ByteArray,
    created: Long,
): StoredAvatar? {
    if (record.isEmpty()) return null
    val bytes = record.copyOfRange(1, record.size)
    return when (record.first()) {
        MISS_RECORD -> StoredAvatar(null, created).takeIf { bytes.isEmpty() }
        IMAGE_RECORD -> StoredAvatar(AvatarImage(bytes), created).takeIf { bytes.isStorable() }
        STYLE_RECORD -> decodedAvatarStyle(bytes.decodeToString())?.let { StoredAvatar(null, created, it) }
        else -> null
    }
}

private fun ByteArray.isStorable() = isNotEmpty() && size <= MAX_AVATAR_BYTES

/** This avatar for the other Otus app, which reads it with [sharedAvatar]; null for a generated one. */
public fun ResolvedAvatar.toShared(): ByteArray? =
    StoredAvatar(image, created = 0, style).takeIf { image != null || style != null }?.toRecord()

/** The avatar the other Otus app shared as [picture] for [email], or null when it can't be read. */
public fun sharedAvatar(
    picture: ByteArray,
    name: String,
    email: String,
): ResolvedAvatar? =
    storedAvatar(picture, created = 0)?.let {
        ResolvedAvatar(generatedAvatar(name, email), it.image, AvatarOrigin.Contact, it.style)
    }
