package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.testing.FakeBrowser
import com.otusfoss.core.accounts.testing.MailService
import com.otusfoss.core.accounts.testing.SignInServer
import com.otusfoss.core.jmap.JmapConnections
import com.otusfoss.core.jmap.login.InMemoryLoginStore
import com.otusfoss.core.jmap.oauth.OAuthClient
import com.otusfoss.core.storage.InMemoryStringMapStore
import com.otusfoss.core.storage.StringMapStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlin.time.Clock
import kotlin.time.Instant

/** An app with sign-in in the browser, over fakes that outlive its process. */
class SignInSetup(
    val server: SignInServer = SignInServer(),
    private val declared: List<ProviderDeclaration> = emptyList(),
) {
    val browser = FakeBrowser()
    val logins = InMemoryLoginStore()
    val store = InMemoryStringMapStore()
    var now = Instant.parse("2026-12-22T00:00:00Z")
    private val clock =
        object : Clock {
            override fun now(): Instant = now
        }
    private val background = Job()

    /** Reads inline, so a step that has nothing to wait for is done when the test resumes. */
    val connections = JmapConnections(server.client, logins, Dispatchers.Unconfined)
    val accounts =
        JmapAccountRepository(
            server.client,
            connections,
            logins,
            MailService,
            io = Dispatchers.Unconfined,
            background = CoroutineScope(Dispatchers.Unconfined + background),
        )
    val signIns = newProcess()

    /** The tokens the server was asked to revoke, once every such request is done. */
    suspend fun revoked(): List<String?> {
        background.children.forEach { it.join() }
        return server.revoked
    }

    fun newProcess(store: StringMapStore = this.store) =
        OAuthSignIns(
            SignInClient("Example", "com.example.app", declared),
            OAuthClient(server.client, clock),
            accounts,
            logins,
            store,
            browser,
            clock,
        )
}
