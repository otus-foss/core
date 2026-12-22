package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.accounts.testing.FakeBrowser
import com.otusfoss.core.accounts.testing.MailService
import com.otusfoss.core.jmap.JmapCapability
import com.otusfoss.core.jmap.JmapClient
import com.otusfoss.core.jmap.JmapConnections
import com.otusfoss.core.jmap.JmapException
import com.otusfoss.core.jmap.login.InMemoryLoginStore
import com.otusfoss.core.jmap.login.LoginStore
import com.otusfoss.core.jmap.login.LoginStoreException
import com.otusfoss.core.jmap.oauth.OAuthClient
import com.otusfoss.core.jmap.oauth.grant
import com.otusfoss.core.storage.InMemoryStringMapStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeNotNull
import org.junit.Before
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * Signs in to a real Stalwart, only when configured: `OTUS_OAUTH_TEST_HOST` such as
 * `localhost:8443`, `OTUS_OAUTH_TEST_USER`, `OTUS_OAUTH_TEST_PASSWORD`, and
 * `OTUS_OAUTH_TEST_TRUST_STORE`, a PKCS12 file that holds the server's own CA. Without them JUnit
 * reports the tests as skipped. [StalwartPage] stands in for the person at the browser.
 */
class StalwartSignInTest {
    private val host = System.getenv("OTUS_OAUTH_TEST_HOST")
    private val page by lazy {
        StalwartPage(
            assertNotNull(host),
            System.getenv("OTUS_OAUTH_TEST_USER").orEmpty(),
            System.getenv("OTUS_OAUTH_TEST_PASSWORD").orEmpty(),
        )
    }
    private val logins = UnreliableStore()
    private val browser = FakeBrowser()
    private val revocations = Job()
    private var ahead = Duration.ZERO
    private val clock =
        object : Clock {
            override fun now(): Instant = Clock.System.now() + ahead
        }
    private val client by lazy { JmapClient() }
    private val connections by lazy { JmapConnections(client, logins, clock = clock) }
    private val accounts by lazy {
        val background = CoroutineScope(Dispatchers.IO + revocations)
        JmapAccountRepository(client, connections, logins, MailService, background = background)
    }
    private val signIns by lazy {
        val app = SignInClient("Otus Mail", "com.otusfoss.mail")
        OAuthSignIns(app, OAuthClient(client), accounts, logins, InMemoryStringMapStore(), browser)
    }

    @Before
    fun trustTheServer() {
        assumeNotNull(host)
        System.setProperty("javax.net.ssl.trustStore", System.getenv("OTUS_OAUTH_TEST_TRUST_STORE"))
        System.setProperty("javax.net.ssl.trustStorePassword", "changeit")
    }

    /** Lets the next test see the page's question again. */
    @After
    fun endGrants() =
        runBlocking {
            logins.logins().mapNotNull { logins.grant(it.id) }.forEach { OAuthClient(client).revoke(it) }
        }

    private suspend fun openPage(): String {
        val provider = assertNotNull(signIns.offeredBy("https://$host/.well-known/jmap"))
        assertEquals(host, provider.name)
        assertNull(signIns.start(provider))
        return browser.pages.last().toString()
    }

    private suspend fun signIn() {
        assertIs<ConnectOutcome.Connected>(signIns.finish(page.answer(openPage(), consent = true))?.outcome)
    }

    private suspend fun readMailboxes() {
        val login = logins.logins().single()
        assertNotNull(connections.account(login, JmapCapability.MAIL))
        connections.connection(login).invalidate()
        connections.connection(login).session()
    }

    @Test
    fun signsInAndRenewsOnceForEveryoneAtOnce() =
        runBlocking {
            signIn()
            readMailboxes()
            ahead = 2.hours
            List(8) { async(Dispatchers.IO) { readMailboxes() } }.awaitAll()
            assertEquals(1, logins.replacements)
        }

    @Test
    fun aRenewalThatWasNeverSavedCanBeRepeated() =
        runBlocking {
            signIn()
            ahead = 2.hours
            logins.failsNext = true
            assertFailsWith<JmapException.Unreachable> { readMailboxes() }
            readMailboxes()
            assertEquals(1, logins.replacements)
        }

    @Test
    fun aNoOnThePageIsDenied() =
        runBlocking {
            val outcome = signIns.finish(page.answer(openPage(), consent = false))?.outcome
            assertEquals(ConnectOutcome.Failed(ConnectFailure.SignInDenied), outcome)
        }

    @Test
    fun removingTheAccountEndsItsTokens() =
        runBlocking {
            signIn()
            val login = logins.logins().single()
            val grant = assertNotNull(logins.grant(login.id))
            client.session(login.sessionUrl, grant.auth())
            accounts.remove(login.id)
            revocations.children.forEach { it.join() }
            assertFailsWith<JmapException.Unauthorized> { client.session(login.sessionUrl, grant.auth()) }
            assertEquals(emptyList(), logins.logins())
        }

    @Test
    fun aRevokedGrantAsksForANewSignIn() =
        runBlocking {
            signIn()
            val login = logins.logins().single()
            OAuthClient(client).revoke(assertNotNull(logins.grant(login.id)))
            assertFailsWith<JmapException.Unauthorized> { readMailboxes() }
            assertEquals(listOf(login), logins.logins())
            signIn()
            readMailboxes()
        }
}

/** Counts the renewed secrets it saves, and fails to save one when told to. */
private class UnreliableStore(
    private val store: InMemoryLoginStore = InMemoryLoginStore(),
) : LoginStore by store {
    @Volatile var failsNext = false

    @Volatile var replacements = 0

    override fun replaceSecret(
        id: String,
        expected: String,
        secret: String,
    ): Boolean {
        if (failsNext) {
            failsNext = false
            throw LoginStoreException("full")
        }
        replacements += 1
        return store.replaceSecret(id, expected, secret)
    }
}
