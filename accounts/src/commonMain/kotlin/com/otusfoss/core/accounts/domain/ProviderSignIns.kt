package com.otusfoss.core.accounts.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

/** Where the user can sign in on the provider's own page instead of typing a password into the app. */
@Serializable
public data class SignInProvider(
    /** Names the provider in the redirect address, so each has its own. */
    val id: String,
    /** The provider as the user knows it: its name, or the server's host. */
    val name: String,
    val sessionUrl: String,
)

/** What came back to the app from the browser. */
public sealed interface BrowserReturn {
    /** The browser opened [uri], which may hold a sign-in's answer. It is secret until it was used. */
    public class Redirected(
        public val uri: String,
    ) : BrowserReturn {
        override fun toString(): String = "Redirected(***)"
    }

    /** The user is in the app again, so the page was closed or left open. */
    public data object Resumed : BrowserReturn
}

/** The device's browser, which shows a provider's page. The app never sees what is typed there. */
public interface SignInBrowser {
    public val returns: Flow<BrowserReturn>

    /** Shows [url], or returns false when the device has no browser. */
    public fun open(url: String): Boolean
}

/** What became of the sign-in with [provider]. */
public data class FinishedSignIn(
    val provider: SignInProvider,
    val outcome: ConnectOutcome,
)

/** Sign-in with a provider. One sign-in runs at a time; a new one replaces it. */
public interface ProviderSignIns {
    /** The providers this build knows, offered before a server is typed. */
    public val providers: List<SignInProvider>

    public val returns: Flow<BrowserReturn>

    /** The server at [sessionUrl] as a provider, or null when it offers no sign-in the app can use. */
    public suspend fun offeredBy(sessionUrl: String): SignInProvider?

    /** Opens [provider]'s page in the browser. Returns why it could not, or null when it did. */
    public suspend fun start(provider: SignInProvider): ConnectFailure?

    /** Connects the account when [redirect] answers the sign-in that is waiting; null when none is. */
    public suspend fun finish(redirect: String): FinishedSignIn?

    /** Goes on with a sign-in that ended in [ConnectOutcome.ConfirmHost], trusting [origin]. */
    public suspend fun trust(origin: String): FinishedSignIn?

    /** Forgets the waiting sign-in, so a later redirect does nothing. */
    public suspend fun cancel()
}
