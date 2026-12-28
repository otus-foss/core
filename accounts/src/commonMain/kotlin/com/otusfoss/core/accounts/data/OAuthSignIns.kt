package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.domain.BrowserReturn
import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.accounts.domain.FinishedSignIn
import com.otusfoss.core.accounts.domain.ProviderSignIns
import com.otusfoss.core.accounts.domain.SignInBrowser
import com.otusfoss.core.accounts.domain.SignInProvider
import com.otusfoss.core.jmap.JmapException
import com.otusfoss.core.jmap.login.LoginStore
import com.otusfoss.core.jmap.oauth.OAuthClient
import com.otusfoss.core.jmap.oauth.OAuthGrant
import com.otusfoss.core.jmap.oauth.OAuthServer
import com.otusfoss.core.jmap.oauth.save
import com.otusfoss.core.storage.StringMapStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

/** How the app introduces itself to a provider. */
public class SignInClient(
    internal val appName: String,
    /** The scheme only this app opens, such as `com.example.app`. */
    internal val redirectScheme: String,
    internal val declared: List<ProviderDeclaration> = emptyList(),
)

/**
 * Sign-in in the [browser] with a code and PKCE (RFC 8252). A finished sign-in is checked and saved
 * by [accounts], like one with a password. [store] must be protected: it holds the waiting sign-in.
 */
public class OAuthSignIns(
    private val app: SignInClient,
    private val oauth: OAuthClient,
    private val accounts: JmapAccountRepository,
    private val logins: LoginStore,
    store: StringMapStore,
    private val browser: SignInBrowser,
    private val clock: Clock = Clock.System,
) : ProviderSignIns {
    private val lock = Mutex()
    private val waiting = PendingSignInStore(store)

    /** Tokens for a sign-in that waits for the user to trust another host. */
    private var untrusted: Pair<PendingSignIn, OAuthGrant>? = null

    override val providers: List<SignInProvider> = app.declared.map { it.provider }
    override val returns: Flow<BrowserReturn> get() = browser.returns

    override suspend fun offeredBy(sessionUrl: String): SignInProvider? {
        val host = sessionUrl.substringAfter("://").substringBefore('/')
        return try {
            oauth.serverOf(sessionUrl)?.let { SignInProvider(id = host, name = host, sessionUrl) }
        } catch (expected: JmapException) {
            // The password fields stay, and the server's own check says what is wrong.
            null
        }
    }

    override suspend fun start(provider: SignInProvider): ConnectFailure? =
        try {
            val pending = prepare(provider)
            if (pending == null) ConnectFailure.ClientRefused else open(pending)
        } catch (error: JmapException) {
            error.toSignInFailure()
        }

    /** The page opens only once the sign-in is saved, since Android may end the app behind it. */
    private suspend fun open(pending: PendingSignIn): ConnectFailure? {
        cancel()
        return when {
            !lock.withLock { waiting.save(pending) } -> ConnectFailure.StorageFailed
            !browser.open(pending.pageUrl()) -> ConnectFailure.SignInUnfinished
            else -> null
        }
    }

    private suspend fun prepare(provider: SignInProvider): PendingSignIn? {
        val redirectUri = "${app.redirectScheme}:/oauth/${provider.id}"
        val declared = app.declared.firstOrNull { it.provider == provider }
        val server = declared?.server ?: oauth.serverOf(provider.sessionUrl) ?: return null
        return PendingSignIn(
            provider,
            server,
            clientId = declared?.clientId ?: oauth.register(server, app.appName, redirectUri, server.scopes),
            redirectUri,
            declared?.trustedOrigins.orEmpty(),
            clock.now().toEpochMilliseconds(),
        )
    }

    override suspend fun finish(redirect: String): FinishedSignIn? {
        val (pending, answer) = claim(redirect) ?: return null
        val outcome =
            when (answer) {
                is SignInAnswer.Code -> connect(pending, answer.value)
                is SignInAnswer.Refused -> ConnectOutcome.Failed(answer.reason)
                SignInAnswer.Foreign -> ConnectOutcome.Failed(ConnectFailure.SignInExpired)
            }
        return FinishedSignIn(pending.provider, outcome)
    }

    /** The waiting sign-in with what [redirect] answers. A real answer is taken once; a foreign one is not. */
    private suspend fun claim(redirect: String): Pair<PendingSignIn, SignInAnswer>? =
        lock.withLock {
            val pending = waiting.read() ?: return@withLock null
            val answer = pending.answer(redirect, clock.now())
            if (answer != SignInAnswer.Foreign) waiting.clear()
            pending to answer
        }

    private suspend fun connect(
        pending: PendingSignIn,
        code: String,
    ): ConnectOutcome =
        try {
            val redirectUri = pending.redirectUri
            connect(pending, oauth.exchange(pending.server, pending.clientId, redirectUri, code, pending.verifier))
        } catch (error: JmapException) {
            ConnectOutcome.Failed(error.toSignInFailure())
        }

    /** Tokens that end up in no login are revoked, also when the user cancels on the way. */
    private suspend fun connect(
        pending: PendingSignIn,
        grant: OAuthGrant,
    ): ConnectOutcome {
        var isKept = false
        try {
            val outcome =
                accounts.connector.connect(
                    pending.provider.sessionUrl,
                    username = null,
                    grant.auth(),
                    pending.trustedOrigins,
                ) { login ->
                    logins.save(login, grant)
                    isKept = true
                }
            if (outcome is ConnectOutcome.ConfirmHost) {
                lock.withLock { untrusted = pending to grant }
                isKept = true
            }
            return outcome.withoutPasswordAdvice()
        } finally {
            if (!isKept) accounts.revocations.revoke(grant)
        }
    }

    override suspend fun trust(origin: String): FinishedSignIn? {
        val (pending, grant) = lock.withLock { untrusted.also { untrusted = null } } ?: return null
        return FinishedSignIn(pending.provider, connect(pending.trusting(origin), grant))
    }

    override suspend fun cancel() {
        val unused =
            lock.withLock {
                if (waiting.read() != null) waiting.clear()
                untrusted.also { untrusted = null }
            }
        unused?.let { (_, grant) -> accounts.revocations.revoke(grant) }
    }
}

/** Fastmail wants an agreed client id, so it is only offered by its own declaration. */
private suspend fun OAuthClient.serverOf(sessionUrl: String): OAuthServer? =
    discover(sessionUrl)?.takeUnless { it.issuer == FASTMAIL.issuer }?.let { server ->
        server.copy(scopes = server.scopes intersect SERVER_SCOPES)
    }

/** What a self-hosted server is asked for, as far as it knows these scopes. */
private val SERVER_SCOPES =
    setOf(
        "urn:ietf:params:oauth:scope:mail",
        "urn:ietf:params:oauth:scope:contacts",
        "urn:ietf:params:oauth:scope:calendars",
        "offline_access",
    )

/** A server that rejects its own new tokens refuses the app; no password was typed that could be wrong. */
private fun ConnectOutcome.withoutPasswordAdvice(): ConnectOutcome =
    if (this == ConnectOutcome.Failed(ConnectFailure.WrongCredentials)) {
        ConnectOutcome.Failed(ConnectFailure.ClientRefused)
    } else {
        this
    }

private fun JmapException.toSignInFailure(): ConnectFailure =
    when ((this as? JmapException.OAuthRefused)?.error) {
        null -> toFailure()
        "invalid_grant" -> ConnectFailure.SignInExpired
        "server_error", "temporarily_unavailable" -> ConnectFailure.ServerError
        else -> ConnectFailure.ClientRefused
    }
