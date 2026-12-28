package com.otusfoss.core.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val MAX_CATALOG_BYTES = 65_536
private const val KEY_BYTES = 65
private const val UNCOMPRESSED: Byte = 4
private const val MIN_SIGNATURE_BYTES = 8
private const val MAX_SIGNATURE_BYTES = 72
private val MODEL_ID = Regex("[a-z][a-z0-9-]{0,63}")
private val DIGEST = Regex("[0-9a-f]{64}")

/** The app checks the file against [bytes] and [sha256] before installing or reading it. */
public class ModelRelease internal constructor(
    public val version: Int,
    public val bytes: Int,
    public val sha256: String,
    public val url: String,
)

/**
 * [publicKey] is the app's pinned uncompressed P-256 point. The detached signature covers the
 * exact bytes sent by the publisher. No field in a catalog can choose a key or a download host.
 */
public class ModelCatalog(
    publicKey: ByteArray,
    private val id: String,
    private val runtimeVersion: Int,
    private val appVersion: Int,
    private val maxBytes: Int,
) {
    private val key = publicKey.copyOf()

    /** Only offer a newer release. The caller persists the highest accepted version across restarts. */
    public fun update(
        catalog: ByteArray,
        signature: ByteArray,
        installedVersion: Int,
        nowSeconds: Long,
    ): ModelRelease? =
        verified(catalog, signature)
            ?.takeIf { nowSeconds in 1L until it.expires }
            ?.release()
            ?.takeIf { installedVersion >= 0 && it.version > installedVersion }

    /** Expiry stops downloads. An installed file may still run offline at exactly its saved version. */
    public fun installed(
        catalog: ByteArray,
        signature: ByteArray,
        installedVersion: Int,
    ): ModelRelease? = verified(catalog, signature)?.release()?.takeIf { it.version == installedVersion }

    private fun Catalog.release(): ModelRelease? {
        val model = models.singleOrNull { it.id == id } ?: return null
        val compatible =
            model.runtimeVersion == runtimeVersion &&
                model.minimumAppVersion <= appVersion &&
                model.bytes <= maxBytes
        val tag = "$id-${model.version}"
        val url = "https://github.com/otus-foss/ml/releases/download/$tag/$tag.bin"
        return if (compatible) ModelRelease(model.version, model.bytes, model.sha256, url) else null
    }

    private fun verified(
        catalog: ByteArray,
        signature: ByteArray,
    ): Catalog? {
        val validKey = key.size == KEY_BYTES && key.first() == UNCOMPRESSED
        val validSize =
            catalog.size in 1..MAX_CATALOG_BYTES && signature.size in MIN_SIGNATURE_BYTES..MAX_SIGNATURE_BYTES
        if (!validKey || !validSize) return null
        val signed = catalog.copyOf()
        return if (verifiesCatalog(key, signed, signature)) decodeCatalog(signed) else null
    }
}

internal expect fun verifiesCatalog(
    key: ByteArray,
    catalog: ByteArray,
    signature: ByteArray,
): Boolean

// Re-encoding in sorted key order rejects duplicate keys, coerced numbers and ambiguous encodings.
private fun decodeCatalog(bytes: ByteArray): Catalog? =
    try {
        val text = bytes.decodeToString(throwOnInvalidSequence = true)
        Json.decodeFromString<Catalog>(text).takeIf { it.valid() && Json.encodeToString(it) + "\n" == text }
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: CharacterCodingException) {
        null
    }

@Serializable
private class Catalog(
    val expires: Long,
    val models: List<Entry>,
    val schema: Int,
) {
    fun valid(): Boolean =
        schema == 1 &&
            expires > 0 &&
            models.all { it.valid() } &&
            models.distinctBy { it.id }.size == models.size
}

@Serializable
private class Entry(
    val bytes: Int,
    val id: String,
    val minimumAppVersion: Int,
    val runtimeVersion: Int,
    val sha256: String,
    val version: Int,
) {
    fun valid(): Boolean =
        bytes > 0 && MODEL_ID.matches(id) && minimumAppVersion > 0 &&
            runtimeVersion > 0 && DIGEST.matches(sha256) && version > 0
}
