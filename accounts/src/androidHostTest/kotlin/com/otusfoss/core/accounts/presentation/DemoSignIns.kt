package com.otusfoss.core.accounts.presentation

import com.otusfoss.core.accounts.domain.BrowserReturn
import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.FinishedSignIn
import com.otusfoss.core.accounts.domain.ProviderSignIns
import com.otusfoss.core.accounts.domain.SignInProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** Fastmail, and mail.example.org as a server that offers sign-in in the browser. */
internal class DemoSignIns(
    private val failure: ConnectFailure? = null,
) : ProviderSignIns {
    override val providers = listOf(fastmail)
    override val returns: Flow<BrowserReturn> = emptyFlow()

    override suspend fun offeredBy(sessionUrl: String) = server.takeIf { it.sessionUrl == sessionUrl }

    override suspend fun start(provider: SignInProvider): ConnectFailure? = failure

    override suspend fun finish(redirect: String): FinishedSignIn? = null

    override suspend fun trust(origin: String): FinishedSignIn? = null

    override suspend fun cancel() = Unit

    companion object {
        val fastmail = SignInProvider("fastmail", "Fastmail", "https://api.fastmail.com/jmap/session")
        val server =
            SignInProvider("mail.example.org", "mail.example.org", "https://mail.example.org/.well-known/jmap")
    }
}
