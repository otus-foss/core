package com.otusfoss.core.avatar

import com.otusfoss.core.storage.KeyLife
import com.otusfoss.core.storage.TextCipher
import com.otusfoss.core.storage.storedName
import kotlinx.io.buffered
import kotlinx.io.files.FileSystem
import kotlinx.io.files.Path
import kotlinx.io.readByteArray
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** The record files of a [FileAvatarStore]. Without [secret], a name does not tell whose avatar it holds. */
internal class AvatarFileNames(
    private val secret: String,
) {
    /** The record file of [key]. It starts with the login's [partition], or marks a public icon. */
    fun of(key: AvatarCacheKey): String = "${key.account?.let(::partition) ?: "public"}-${keyed(key.value)}.avatar"

    fun partition(account: String): String = keyed(account)

    private fun keyed(value: String) = storedName("$secret\n$value")
}

/** Keeps the [AvatarFileNames] of [directory], with their secret sealed by [cipher] beside the records. */
@OptIn(ExperimentalUuidApi::class)
internal class KeptAvatarFileNames(
    private val directory: Path,
    private val cipher: TextCipher,
    private val files: FileSystem,
    private val discardRecords: () -> Unit,
) {
    private val file = Path(directory, "names.key")
    private var names: AvatarFileNames? = null

    /**
     * The names to use, or null while the device gives no lasting key, when nothing is kept and what an
     * earlier process sealed waits. Records without a secret, such as an older version's, are deleted.
     */
    fun current(): AvatarFileNames? {
        if (cipher.keyLife == KeyLife.ProcessOnly) {
            if (!files.exists(file)) discardRecords()
            return null
        }
        // The system may empty a cache folder while the app runs.
        val current = names?.takeIf { files.exists(file) } ?: saved() ?: renewed()
        names = current
        return current
    }

    private fun saved(): AvatarFileNames? {
        if (!files.exists(file)) return null
        val sealed = files.source(file).buffered().use { it.readByteArray() }
        return cipher.openBytes(sealed, CONTEXT)?.let { AvatarFileNames(it.decodeToString()) }
    }

    private fun renewed(): AvatarFileNames {
        discardRecords()
        val secret = Uuid.random().toHexString()
        files.createDirectories(directory)
        val temporary = Path(directory, "${file.name}.part")
        files.sink(temporary).buffered().use { it.write(cipher.sealBytes(secret.encodeToByteArray(), CONTEXT)) }
        files.atomicMove(temporary, file)
        return AvatarFileNames(secret)
    }

    private companion object {
        const val CONTEXT = "avatar-file-names"
    }
}
