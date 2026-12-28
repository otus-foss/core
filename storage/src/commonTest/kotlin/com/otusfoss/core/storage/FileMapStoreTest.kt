package com.otusfoss.core.storage

import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.files.SystemTemporaryDirectory
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FileMapStoreTest {
    private val folder =
        Path(SystemTemporaryDirectory, "file-map-store-${Random.nextLong().toULong()}")
            .also { SystemFileSystem.createDirectories(it) }
    private val file = Path(folder, "outbox")

    @AfterTest
    fun removeFolder() {
        SystemFileSystem.list(folder).forEach { SystemFileSystem.delete(it) }
        SystemFileSystem.delete(folder)
    }

    @Test
    fun aWriteReplacesTheFileForEveryStoreOnIt() {
        val store = FileMapStore(file.toString())
        assertEquals(emptyMap(), store.read())

        store.write(mapOf("draft" to "New", "other" to "Two"))
        store.write(mapOf("other" to "Two:\n2"))

        assertEquals(mapOf("other" to "Two:\n2"), FileMapStore(file.toString()).read())
        assertEquals(listOf(file), SystemFileSystem.list(folder).toList(), "No partial file remains")
    }

    @Test
    fun anUnreadableFileReadsAsEmpty() {
        SystemFileSystem.sink(file).close()
        assertEquals(emptyMap(), FileMapStore(file.toString()).read())
    }

    @Test
    fun keyValuesKeptInAFileReadBackByType() {
        MapKeyValueStore(FileMapStore(file.toString())).edit {
            put("sender", "ada@example.org")
            put("toasts", false)
        }
        MapKeyValueStore(FileMapStore(file.toString())).edit { put("seconds", 10) }

        val saved = MapKeyValueStore(FileMapStore(file.toString()))
        assertEquals("ada@example.org", saved.string("sender"))
        assertEquals(false, saved.flag("toasts"))
        assertEquals(10, saved.int("seconds"))
        assertNull(saved.flag("missing"))
        assertNull(saved.int("sender"))
    }
}
