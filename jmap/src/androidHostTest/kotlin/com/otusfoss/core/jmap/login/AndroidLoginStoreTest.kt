package com.otusfoss.core.jmap.login

import android.content.Context
import android.content.SharedPreferences
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.security.GeneralSecurityException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], manifest = Config.NONE)
class AndroidLoginStoreTest {
    private val preferences: SharedPreferences
        get() = RuntimeEnvironment.getApplication().getSharedPreferences("login-test", Context.MODE_PRIVATE)
    private val cipher = TestLoginCipher()
    private val login = JmapLogin("a", "https://example.org/session", "ada", "Ada")
    private val store get() = AndroidLoginStore(preferences, cipher)

    @Before
    fun clear() {
        preferences.edit().clear().commit()
    }

    @Test
    fun saveReplaceAndRemoveSurviveReopeningTheStore() {
        store.save(login, "old")
        store.save(login.copy(name = "Updated"), "new")
        assertEquals("Updated", store.logins().single().name)
        assertEquals("new", assertIs<LoginSecret.Found>(store.secret("a")).value)
        store.remove("a")
        assertEquals(emptyList(), store.logins())
        assertIs<LoginSecret.Missing>(store.secret("a"))
    }

    @Test
    fun aSecretIsReplacedOnlyWhileItIsTheExpectedOne() {
        store.save(login, "old")
        assertFalse(store.replaceSecret("a", expected = "older", secret = "new"))
        assertTrue(store.replaceSecret("a", expected = "old", secret = "new"))
        assertEquals("new", assertIs<LoginSecret.Found>(store.secret("a")).value)
        assertEquals(listOf(login), store.logins())
        store.remove("a")
        assertFalse(store.replaceSecret("a", expected = "new", secret = "newer"))
        assertIs<LoginSecret.Missing>(store.secret("a"))
    }

    @Test
    fun encryptionFailurePreservesPreviousCredentials() {
        store.save(login, "old")
        cipher.fail = true
        assertFailsWith<LoginStoreException> { store.save(login.copy(name = "Updated"), "new") }
        assertEquals(listOf(login), store.logins())
        assertEquals("old", assertIs<LoginSecret.Found>(store.secret("a")).value)
    }

    @Test
    fun failedCommitsAreReportedForSaveAndRemoval() {
        val failing = UncommittedPreferences(preferences)
        val unavailable = AndroidLoginStore(failing, cipher)
        assertFailsWith<LoginStoreException> { unavailable.save(login, "secret") }
        assertFailsWith<LoginStoreException> { unavailable.remove("a") }
    }

    @Test
    fun aFailedCommitLeavesTheLoginsAsTheyWere() {
        store.save(login, "old")
        val full = AndroidLoginStore(FullDiskPreferences(preferences), cipher)
        assertFailsWith<LoginStoreException> { full.save(login.copy(name = "Updated"), "new") }
        assertFailsWith<LoginStoreException> { full.save(login.copy(id = "b"), "second") }
        assertFailsWith<LoginStoreException> { full.replaceSecret("a", expected = "old", secret = "renewed") }
        assertFailsWith<LoginStoreException> { full.remove("a") }
        assertEquals(listOf(login), full.logins())
        assertEquals("old", assertIs<LoginSecret.Found>(full.secret("a")).value)
        assertIs<LoginSecret.Missing>(full.secret("b"))
    }

    @Test
    fun aSecretThatCannotBeReadIsNotTakenForAChangedOne() {
        store.save(login, "old")
        cipher.unreadable = true
        assertFailsWith<LoginStoreException> { store.replaceSecret("a", expected = "old", secret = "new") }
    }

    @Test
    fun aChangedServerAddressDoesNotOpenTheSavedSecret() {
        store.save(login, "secret")
        val moved = login.copy(sessionUrl = "https://elsewhere.example/session")
        preferences.edit().putString("accounts", LoginCodec.encode(listOf(moved))).commit()
        assertIs<LoginSecret.Unreadable>(store.secret("a"))
    }

    @Test
    fun aSecretSealedWithoutAnOwnerIsReadAndBound() {
        preferences
            .edit()
            .putString("accounts", LoginCodec.encode(listOf(login)))
            .putString("secret:a", "sealed::secret")
            .commit()
        assertEquals("secret", assertIs<LoginSecret.Found>(store.secret("a")).value)
        assertEquals("sealed:a\n${login.sessionUrl}:secret", preferences.getString("secret:a", null))
    }

    @Test
    fun corruptListIsBackedUpBeforeAReplacementIsSaved() {
        preferences.edit().putString("accounts", "broken").commit()
        assertEquals(emptyList(), store.logins())
        store.save(login, "secret")
        assertEquals("broken", preferences.getString("accounts.unreadable", null))
        assertEquals(listOf(login), store.logins())
        assertNotNull(preferences.getString("secret:a", null))
    }
}

/** Seals as `sealed:<owner>:<value>`, with an empty owner for what was sealed without one. */
private class TestLoginCipher : LoginCipher {
    var fail = false
    var unreadable = false

    override fun seal(
        value: String,
        owner: String,
    ): String {
        if (fail) throw GeneralSecurityException("encryption failed")
        return "sealed:$owner:$value"
    }

    override fun open(
        value: String,
        owner: String?,
    ): LoginSecret {
        val prefix = "sealed:${owner.orEmpty()}:"
        if (unreadable || !value.startsWith(prefix)) return LoginSecret.Unreadable()
        return LoginSecret.Found(value.removePrefix(prefix))
    }
}

/** A full disk: a commit changes what this process reads and then reports that it did not reach the disk. */
private class FullDiskPreferences(
    private val preferences: SharedPreferences,
) : SharedPreferences by preferences {
    override fun edit(): SharedPreferences.Editor = FullDiskEditor(preferences.edit())
}

private class FullDiskEditor(
    private val editor: SharedPreferences.Editor,
) : SharedPreferences.Editor by editor {
    override fun putString(
        key: String?,
        value: String?,
    ): SharedPreferences.Editor = apply { editor.putString(key, value) }

    override fun remove(key: String?): SharedPreferences.Editor = apply { editor.remove(key) }

    override fun clear(): SharedPreferences.Editor = apply { editor.clear() }

    override fun commit(): Boolean {
        editor.commit()
        return false
    }
}

private class UncommittedPreferences(
    private val preferences: SharedPreferences,
) : SharedPreferences by preferences {
    override fun edit(): SharedPreferences.Editor =
        object : SharedPreferences.Editor by preferences.edit() {
            override fun putString(
                key: String?,
                value: String?,
            ): SharedPreferences.Editor = this

            override fun remove(key: String?): SharedPreferences.Editor = this

            override fun commit() = false
        }
}
