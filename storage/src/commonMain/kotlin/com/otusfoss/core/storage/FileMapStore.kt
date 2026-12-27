package com.otusfoss.core.storage

import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readString
import kotlinx.io.writeString
import kotlin.random.Random

/**
 * A [StringMapStore] kept as one file at [path], in a folder the platform has already prepared, such
 * as one left out of backups. A missing file reads as an empty map.
 */
public class FileMapStore(
    path: String,
) : StringMapStore {
    private val file = Path(path)

    /** The saved map; empty when the file no longer reads, so one bad write cannot stop the app. */
    override fun read(): Map<String, String> =
        if (SystemFileSystem.exists(file)) {
            decodeEntries(SystemFileSystem.source(file).buffered().use { it.readString() }).orEmpty()
        } else {
            emptyMap()
        }

    override fun write(values: Map<String, String>) {
        // A unique name per write, so two writes at once never share a half-written file.
        val partial = Path("$file.${Random.nextLong().toULong()}.partial")
        SystemFileSystem.sink(partial).buffered().use { it.writeString(encodeEntries(values)) }
        SystemFileSystem.atomicMove(partial, file)
    }
}
