package com.otusfoss.core.jmap.login

import android.content.Context
import android.content.SharedPreferences
import java.security.GeneralSecurityException

/**
 * Logins in app-private preferences; secrets sealed by [KeystoreCipher]. Keep app backup disabled
 * so neither leaves the device. Each change is one synchronous commit.
 */
public class AndroidLoginStore internal constructor(
    private val preferences: SharedPreferences,
    private val cipher: LoginCipher,
) : LoginStore {
    public constructor(
        context: Context,
        preferencesName: String = "otus_logins",
        keyAlias: String = "otus.login.secrets",
    ) : this(
        context.applicationContext.getSharedPreferences(preferencesName, Context.MODE_PRIVATE),
        KeystoreCipher(keyAlias),
    )

    private val lock = Any()

    override fun logins(): List<JmapLogin> = synchronized(lock) { readLogins() }

    override fun secret(id: String): LoginSecret = synchronized(lock) { readSecret(id) }

    override fun save(
        login: JmapLogin,
        secret: String,
    ): Unit =
        synchronized(lock) {
            val sealed = cipher.sealFor(login, secret)
            preferences.commitOrRestore {
                putString(LOGINS_KEY, LoginCodec.encode(readLogins().filterNot { it.id == login.id } + login))
                    .putString(secretKey(login.id), sealed)
            }
        }

    override fun replaceSecret(
        id: String,
        expected: String,
        secret: String,
    ): Boolean =
        synchronized(lock) {
            val isExpected = readSecret(id).isStill(expected)
            if (isExpected) {
                val sealed = cipher.sealFor(readLogins().first { it.id == id }, secret)
                preferences.commitOrRestore { putString(secretKey(id), sealed) }
            }
            isExpected
        }

    override fun remove(id: String): Unit =
        synchronized(lock) {
            preferences.commitOrRestore {
                putString(LOGINS_KEY, LoginCodec.encode(readLogins().filterNot { it.id == id }))
                    .remove(secretKey(id))
            }
        }

    private fun readSecret(id: String): LoginSecret {
        val sealed = preferences.getString(secretKey(id), null)
        val login = readLogins().firstOrNull { it.id == id }
        if (sealed == null || login == null) return LoginSecret.Missing
        val opened = cipher.open(sealed, login.secretOwner)
        return opened.takeIf { it is LoginSecret.Found } ?: adopt(login, sealed) ?: opened
    }

    /** Takes in a secret sealed without an owner, once: from then on it opens for this login alone. */
    private fun adopt(
        login: JmapLogin,
        sealed: String,
    ): LoginSecret.Found? {
        val found = cipher.open(sealed, owner = null) as? LoginSecret.Found ?: return null
        try {
            val bound = cipher.sealFor(login, found.value)
            preferences.commitOrRestore { putString(secretKey(login.id), bound) }
        } catch (expected: LoginStoreException) {
            // It was read, so a later read can bind it.
        }
        return found
    }

    private fun readLogins(): List<JmapLogin> {
        val raw = preferences.getString(LOGINS_KEY, null)
        return when (val decoded = LoginCodec.decode(raw)) {
            is LoginCodec.Decoded.Logins -> decoded.logins
            is LoginCodec.Decoded.Unreadable -> setAsideUnreadable(raw)
        }
    }

    /** Copies an unreadable list aside once, so a later save cannot destroy it, and reads it as empty. */
    private fun setAsideUnreadable(raw: String?): List<JmapLogin> {
        val backup = LOGINS_KEY + LoginCodec.UNREADABLE_SUFFIX
        if (!preferences.contains(backup)) preferences.commitOrRestore { putString(backup, raw) }
        return emptyList()
    }

    private companion object {
        const val LOGINS_KEY = "accounts"
    }
}

private fun secretKey(id: String) = "secret:$id"

/** A secret opens only for the login and server it was saved for, so a changed address gets none. */
private val JmapLogin.secretOwner: String get() = "$id\n$sessionUrl"

private fun LoginCipher.sealFor(
    login: JmapLogin,
    secret: String,
): String =
    try {
        seal(secret, login.secretOwner)
    } catch (error: GeneralSecurityException) {
        throw LoginStoreException("The secret could not be encrypted.", error)
    }

/** A failed commit has still changed what this process reads, so the old values go back first. */
private fun SharedPreferences.commitOrRestore(change: SharedPreferences.Editor.() -> SharedPreferences.Editor) {
    val before = all
    if (edit().change().commit()) return
    val restored = edit().clear()
    before.forEach { (key, value) -> restored.putString(key, value as? String) }
    restored.commit()
    throw LoginStoreException("Login storage could not be written.")
}
