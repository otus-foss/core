package com.otusfoss.core.jmap.login

import com.otusfoss.core.jmap.JmapAuth
import com.otusfoss.core.jmap.JmapException
import com.otusfoss.core.jmap.oauth.OAuthGrant
import kotlinx.serialization.Serializable

/**
 * A saved sign-in to one JMAP server. It identifies the server and user, not a JMAP account:
 * each app resolves its own account per capability, so one login serves mail and calendars.
 * It holds no secret; see [LoginStore.secret].
 */
@Serializable
public data class JmapLogin(
    val id: String,
    val sessionUrl: String,
    val username: String,
    val name: String,
    /** Other origins the user approved to receive these credentials. */
    val trustedOrigins: Set<String> = emptySet(),
    val method: AuthMethod = AuthMethod.Basic,
    /**
     * The JMAP account that tells this login from others where the server gives no username, so
     * [username] is only the account's display name, which two people can share. Null otherwise.
     */
    val accountId: String? = null,
    /** The username the server gave at sign-in, which [username] may spell differently. Null when none. */
    val sessionUsername: String? = null,
) {
    public fun auth(secret: String): JmapAuth =
        when (method) {
            AuthMethod.Basic -> JmapAuth.Basic(username, secret)
            AuthMethod.Bearer -> JmapAuth.Bearer(secret)
            AuthMethod.OAuth -> OAuthGrant.decode(secret)?.auth() ?: throw JmapException.CredentialsUnavailable(id)
        }
}

public enum class AuthMethod {
    Basic,
    Bearer,

    /** Tokens from a sign-in with a provider, saved together as one [OAuthGrant]. */
    OAuth,
}

public sealed class LoginSecret {
    public class Found(
        internal val value: String,
    ) : LoginSecret() {
        override fun toString(): String = "LoginSecret.Found(***)"
    }

    public data object Missing : LoginSecret()

    /** Present but undecryptable, for example after the platform key was invalidated. */
    public class Unreadable(
        public val cause: Throwable? = null,
    ) : LoginSecret()
}

/** Whether this secret is [expected]. One that cannot be read says nothing about that, so it throws. */
internal fun LoginSecret.isStill(expected: String): Boolean =
    when (this) {
        is LoginSecret.Found -> value == expected
        LoginSecret.Missing -> false
        is LoginSecret.Unreadable -> throw LoginStoreException("The saved secret could not be read.", cause)
    }

/** Storage could not complete an operation. Callers should report the failure and allow retry. */
public class LoginStoreException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

/**
 * Saved logins. Platform implementations keep secrets in protected storage, apart from the list.
 * Calls block on storage, so run them off the main thread.
 */
public interface LoginStore {
    public fun logins(): List<JmapLogin>

    public fun secret(id: String): LoginSecret

    /** Saves or replaces [login] and its secret together. Throws [LoginStoreException]. */
    public fun save(
        login: JmapLogin,
        secret: String,
    )

    /**
     * Replaces the secret of the login [id] in one step, but only while it is still [expected]. False
     * when the login was removed or its secret changed meanwhile. Throws [LoginStoreException], also
     * when the saved secret cannot be read to compare it.
     */
    public fun replaceSecret(
        id: String,
        expected: String,
        secret: String,
    ): Boolean

    public fun remove(id: String)
}

/** For tests and previews. Nothing survives the process. */
public class InMemoryLoginStore : LoginStore {
    private val entries = linkedMapOf<String, Pair<JmapLogin, String>>()

    override fun logins(): List<JmapLogin> = entries.values.map { it.first }

    override fun secret(id: String): LoginSecret =
        entries[id]?.let { LoginSecret.Found(it.second) } ?: LoginSecret.Missing

    override fun save(
        login: JmapLogin,
        secret: String,
    ) {
        entries[login.id] = login to secret
    }

    override fun replaceSecret(
        id: String,
        expected: String,
        secret: String,
    ): Boolean {
        val login = entries[id]?.takeIf { it.second == expected }?.first
        if (login != null) save(login, secret)
        return login != null
    }

    override fun remove(id: String) {
        entries.remove(id)
    }
}
