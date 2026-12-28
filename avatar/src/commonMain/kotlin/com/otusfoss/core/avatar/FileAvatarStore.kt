package com.otusfoss.core.avatar

import com.otusfoss.core.storage.TextCipher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readByteArray

/**
 * App-private, bounded encoded-image cache. Records are sealed by [cipher], named with a secret that
 * [cipher] seals, and replaced atomically; while [cipher] has no lasting key, nothing is read or kept. The
 * store reads every record's size once and keeps it in memory, and its age once the limits are
 * exceeded, so use one store per directory.
 */
public class FileAvatarStore(
    directory: String,
    private val cipher: TextCipher,
    private val maxBytes: Long = DEFAULT_MAX_BYTES,
    private val maxEntries: Int = 2048,
) : AvatarStore {
    private val directory = Path(directory)
    private val lock = Mutex()
    private val files = SystemFileSystem
    private var index: AvatarDiskIndex? = null
    private val names =
        KeptAvatarFileNames(this.directory, cipher, files) {
            records().forEach { files.delete(it) }
            index?.clear()
        }

    init {
        require(maxBytes >= HEADER_BYTES && maxEntries > 0)
    }

    override suspend fun read(key: AvatarCacheKey): StoredAvatar? =
        access {
            val name = names.current()?.of(key) ?: return@access null
            val path = Path(directory, name)
            val size = files.metadataOrNull(path)?.size ?: return@access null
            if (size !in HEADER_BYTES..MAX_AVATAR_BYTES + HEADER_BYTES + SEALING_BYTES) {
                files.delete(path)
                index?.remove(path.name)
                return@access null
            }
            files.source(path).buffered().use { source ->
                val created = source.readLong()
                val record = cipher.openBytes(source.readByteArray(), name)
                record?.let { storedAvatar(it, created) }.takeIf { created >= 0 }
            }
        }

    override suspend fun write(
        key: AvatarCacheKey,
        entry: StoredAvatar,
    ) {
        access {
            val record = entry.toRecord() ?: return@access
            val name = names.current()?.of(key) ?: return@access
            val sealed = cipher.sealBytes(record, name)
            val disk = index()
            files.createDirectories(directory)
            val target = Path(directory, name)
            val temporary = Path(directory, "${target.name}.part")
            try {
                files.sink(temporary).buffered().use { sink ->
                    sink.writeLong(entry.created)
                    sink.write(sealed)
                }
                files.atomicMove(temporary, target)
                disk.put(name, CREATED_BYTES + sealed.size, lazyOf(entry.created))
                disk.prune().forEach { files.delete(Path(directory, it), mustExist = false) }
            } finally {
                files.delete(temporary, mustExist = false)
            }
        }
    }

    override suspend fun clear() {
        access {
            records().forEach { files.delete(it) }
            index?.clear()
        }
    }

    override suspend fun removeAccount(account: String) {
        access {
            // Without the names, no record tells its account, so all go.
            val prefix = names.current()?.let { "${it.partition(account)}-" }.orEmpty()
            records().filter { it.name.startsWith(prefix) }.forEach { record ->
                files.delete(record)
                index?.remove(record.name)
            }
        }
    }

    private fun records(): List<Path> =
        if (files.exists(directory)) {
            files.list(directory).filter { it.name.endsWith(".avatar") || it.name.endsWith(".avatar.part") }
        } else {
            emptyList()
        }

    /** The index of the records on disk, read the first time a write needs it. */
    private fun index(): AvatarDiskIndex {
        val current = index
        if (current != null) return current
        // A process killed during a write can leave a temporary record behind.
        records().filter { it.name.endsWith(".part") }.forEach { files.delete(it) }
        val loaded = AvatarDiskIndex(maxBytes, maxEntries)
        records().forEach { path ->
            // Opening thousands of records takes long, and only a prune needs their age.
            loaded.put(path.name, files.metadataOrNull(path)?.size ?: 0, lazy { created(path) })
        }
        index = loaded
        return loaded
    }

    /** The record's creation time, or 0 so that an unreadable record is pruned first. */
    private fun created(path: Path): Long =
        runCatching { files.source(path).buffered().use { it.readLong() } }.getOrDefault(0)

    private suspend fun <T> access(block: () -> T): T? =
        withContext(Dispatchers.IO) {
            lock.withLock { nullOnFailure { block() } }
        }

    private companion object {
        const val CREATED_BYTES = 8L

        /** The creation time and the byte for the record's kind. */
        const val HEADER_BYTES = CREATED_BYTES + 1

        /** More than a cipher adds to what it seals. */
        const val SEALING_BYTES = 1024
        const val DEFAULT_MAX_BYTES = 32L * 1024 * 1024
    }
}
