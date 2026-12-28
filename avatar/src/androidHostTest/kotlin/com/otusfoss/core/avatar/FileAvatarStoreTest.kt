package com.otusfoss.core.avatar

import com.otusfoss.core.storage.KeyLife
import com.otusfoss.core.storage.MarkingTextCipher
import com.otusfoss.core.storage.TextCipher
import com.otusfoss.core.storage.isSealedBytes
import com.otusfoss.core.storage.storedName
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FileAvatarStoreTest {
    private val contact = AvatarCacheKey("private-login", "alice@company.example")
    private val domain = AvatarCacheKey(null, "company.example")

    private fun store(
        directory: File,
        maxBytes: Long = 1024 * 1024,
        maxEntries: Int = 256,
        cipher: TextCipher = MarkingTextCipher(),
    ) = FileAvatarStore(directory.path, cipher, maxBytes, maxEntries)

    private fun records(directory: File) = directory.listFiles().orEmpty().filter { it.name.endsWith(".avatar") }

    @Test
    fun noFileTellsWhichSenderItBelongsTo() =
        runTest {
            val directory = Files.createTempDirectory("otus-avatars").toFile()
            try {
                // As an older version left them: named by the plain hash of the sender's domain, unsealed.
                val older = File(directory, "public-${storedName(domain.value)}.avatar")
                older.writeBytes(ByteArray(12))
                val store = store(directory)
                val entry = StoredAvatar(AvatarImage(byteArrayOf(1, 2, 3)), 1)
                store.write(domain, entry)
                store.write(contact, entry)
                assertFalse(older.exists())
                val written = records(directory)
                assertEquals(2, written.size)
                val hashes = listOf(domain.value, contact.value, "private-login").map(::storedName)
                assertFalse(written.any { file -> hashes.any { it in file.name } })
                assertTrue(written.all { isSealedBytes(it.readBytes().copyOfRange(8, it.length().toInt())) })
            } finally {
                directory.deleteRecursively()
            }
        }

    @Test
    fun withoutALastingKeyNothingIsAddedAndSealedRecordsWaitUnlessAnAccountGoes() =
        runTest {
            val directory = Files.createTempDirectory("otus-avatars").toFile()
            try {
                val older = File(directory, "public-${storedName(domain.value)}.avatar")
                older.writeBytes(ByteArray(12))
                val passing = store(directory, cipher = MarkingTextCipher(KeyLife.ProcessOnly))
                assertNull(passing.read(domain))
                assertFalse(older.exists())
                val entry = StoredAvatar(AvatarImage(byteArrayOf(1, 2, 3)), 1)
                store(directory).write(domain, entry)
                assertNull(passing.read(domain))
                passing.write(contact, entry)
                assertEquals(1, records(directory).size)
                assertEquals(1L, store(directory).read(domain)?.created)
                passing.removeAccount("private-login")
                assertEquals(0, records(directory).size)
            } finally {
                directory.deleteRecursively()
            }
        }

    @Test
    fun removingALoginAlsoDropsThePublicIcons() =
        runTest {
            val directory = Files.createTempDirectory("otus-avatars").toFile()
            try {
                val store = store(directory)
                val entry = StoredAvatar(AvatarImage(byteArrayOf(1, 2, 3)), 1)
                store.write(domain, entry)
                store.write(contact, entry)
                AvatarService(cacheConfig = AvatarCacheConfig(store = store)).removed("private-login")
                assertEquals(0, records(directory).size)
            } finally {
                directory.deleteRecursively()
            }
        }

    @Test
    fun recreatedStoreRestoresImagesAndMissesAndPurgesOnlyPrivateAccountRecords() =
        runTest {
            val directory = Files.createTempDirectory("otus-avatars").toFile()
            try {
                val store = store(directory)
                val bytes = byteArrayOf(1, 2, 3)
                store.write(contact, StoredAvatar(AvatarImage(bytes), 42))
                store.write(domain, StoredAvatar(AvatarImage(bytes), 43))
                val missing = contact.copy(value = "missing")
                store.write(missing, StoredAvatar(null, 44))
                val restored = store(directory)
                assertContentEquals(bytes, restored.read(contact)?.image?.bytes)
                assertEquals(44, restored.read(missing)?.created)
                assertFalse(directory.listFiles().orEmpty().any { "alice" in it.name || "private-login" in it.name })
                restored.removeAccount("private-login")
                assertNull(restored.read(contact))
                assertNull(restored.read(missing))
                assertContentEquals(bytes, restored.read(domain)?.image?.bytes)
                restored.clear()
                assertEquals(0, records(directory).size)
            } finally {
                directory.deleteRecursively()
            }
        }

    @Test
    fun boundsDiskUsageAndRejectsCorruptAndOversizedRecords() =
        runTest {
            val directory = Files.createTempDirectory("otus-avatars").toFile()
            try {
                File(directory, "orphan.avatar.part").writeBytes(ByteArray(30))
                val store = store(directory, maxBytes = 300, maxEntries = 2)
                store.write(contact, StoredAvatar(AvatarImage(byteArrayOf(1, 2, 3)), 1))
                store.write(domain, StoredAvatar(AvatarImage(byteArrayOf(4, 5, 6)), 2))
                assertFalse(File(directory, "orphan.avatar.part").exists())
                store.write(contact.copy(value = "new"), StoredAvatar(AvatarImage(byteArrayOf(7, 8, 9)), 3))
                assertNull(store.read(contact))
                assertEquals(2, records(directory).size)
                val public = records(directory).first { it.name.startsWith("public-") }
                public.writeBytes(byteArrayOf(1))
                assertNull(store.read(domain))
                store.write(domain, StoredAvatar(AvatarImage(ByteArray(MAX_AVATAR_BYTES.toInt() + 1)), 4))
            } finally {
                directory.deleteRecursively()
            }
        }

    @Test
    fun aRecreatedStorePrunesTheRecordsOfAnEarlierProcessByAge() =
        runTest {
            val directory = Files.createTempDirectory("otus-avatars").toFile()
            try {
                val image = AvatarImage(byteArrayOf(1, 2, 3))
                val earlier = store(directory, maxEntries = 2)
                earlier.write(domain, StoredAvatar(image, 2))
                earlier.write(contact, StoredAvatar(image, 1))
                val store = store(directory, maxEntries = 2)
                store.write(contact.copy(value = "new"), StoredAvatar(image, 3))
                assertNull(store.read(contact))
                assertEquals(2L, store.read(domain)?.created)
                assertEquals(2, records(directory).size)
            } finally {
                directory.deleteRecursively()
            }
        }

    @Test
    fun theSendersOfALongListSurviveARestartAndAccountRemovalDeletesThemAll() =
        runTest {
            val directory = Files.createTempDirectory("otus-avatars").toFile()
            try {
                val senders = List(1_000) { contact.copy(value = "sender$it") }
                val earlier = store(directory, maxEntries = 2048)
                senders.forEach { earlier.write(it, StoredAvatar(null, 1)) }
                earlier.write(domain, StoredAvatar(null, 1))
                val store = store(directory, maxEntries = 2048)
                store.write(contact, StoredAvatar(null, 2))
                assertEquals(0, senders.count { store.read(it) == null })
                store.removeAccount("private-login")
                assertEquals(1, records(directory).size)
                assertEquals(1L, store.read(domain)?.created)
            } finally {
                directory.deleteRecursively()
            }
        }
}
