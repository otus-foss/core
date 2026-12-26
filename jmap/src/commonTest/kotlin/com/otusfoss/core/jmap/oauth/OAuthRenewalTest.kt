package com.otusfoss.core.jmap.oauth

import com.otusfoss.core.jmap.JmapConnections
import com.otusfoss.core.jmap.JmapErrorCategory
import com.otusfoss.core.jmap.JmapException
import com.otusfoss.core.jmap.category
import com.otusfoss.core.jmap.login.AuthMethod
import com.otusfoss.core.jmap.login.InMemoryLoginStore
import com.otusfoss.core.jmap.login.JmapLogin
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class OAuthRenewalTest {
    private val fake = FakeOAuthServer()
    private val store = InMemoryLoginStore()
    private val login =
        JmapLogin("a", SESSION_URL, "ada@example.org", "Ada", method = AuthMethod.OAuth)
    private var now = Instant.parse("2026-12-22T00:00:00Z")
    private val clock =
        object : Clock {
            override fun now(): Instant = now
        }

    /** A new process each time: nothing but the store carries over. */
    private fun TestScope.connections() = JmapConnections(fake.client, store, backgroundScope.coroutineContext, clock)

    private fun save(lifetime: kotlin.time.Duration = 60.minutes) =
        store.save(login, fake.grant((now + lifetime).toEpochMilliseconds()))

    @Test
    fun aTokenThatIsStillGoodIsNotRenewed() =
        runTest {
            save()
            connections().connection(login).session()
            assertEquals(0, fake.refreshes)
        }

    @Test
    fun aTokenIsRenewedBeforeItEnds() =
        runTest {
            save()
            val connection = connections().connection(login)
            connection.session()
            now += 59.minutes + 30.seconds
            connection.send { }
            assertEquals(1, fake.refreshes)
            assertEquals("refresh-1", store.grant("a")?.refreshToken)
        }

    @Test
    fun aRejectedTokenIsRenewedAndTheRequestRunsOnceMore() =
        runTest {
            save()
            fake.accessToken = "ended early"
            connections().connection(login).session()
            assertEquals(1, fake.refreshes)
            assertEquals("access-1", store.grant("a")?.accessToken)
        }

    @Test
    fun requestsAtOnceShareOneRenewal() =
        runTest {
            save()
            val connections = connections()
            connections.connection(login).session()
            fake.accessToken = "ended early"
            List(8) { async { connections.connection(login).send { } } }.awaitAll()
            assertEquals(1, fake.refreshes)
        }

    @Test
    fun aConnectionOpenedAgainStillSharesTheRenewal() =
        runTest {
            save(lifetime = 10.seconds)
            val connections = connections()
            val first = connections.connection(login)
            connections.forget("a")
            val second = connections.connection(login)
            listOf(first, second).map { async { it.session() } }.awaitAll()
            assertEquals(1, fake.refreshes)
        }

    @Test
    fun theNewTokensAreSavedBeforeTheyAreUsed() =
        runTest {
            save(lifetime = 10.seconds)
            val connection = connections().connection(login)
            fake.paths.clear()
            connection.session()
            assertEquals(listOf("/auth/token", "/jmap/session"), fake.paths)
            assertEquals(fake.refreshToken, store.grant("a")?.refreshToken)
        }

    @Test
    fun aProcessKilledBeforeTheSaveTriesTheSavedTokenAgain() =
        runTest {
            save(lifetime = 10.seconds)
            fake.beforeAnswer = { throw ProcessKilled() }
            assertFailsWith<ProcessKilled> { connections().connection(login).session() }
            assertEquals("refresh-0", store.grant("a")?.refreshToken)
            fake.beforeAnswer = {}
            connections().connection(login).session()
            assertEquals("refresh-1", store.grant("a")?.refreshToken)
        }

    @Test
    fun aStrictServerThatAlreadyReplacedTheTokenAsksForANewSignIn() =
        runTest {
            save(lifetime = 10.seconds)
            fake.refreshToken = "given to a process that was killed"
            val error = assertFailsWith<JmapException> { connections().connection(login).session() }
            assertEquals(JmapErrorCategory.Auth, error.category)
            assertEquals(listOf(login), store.logins())
        }

    @Test
    fun aRefusedRefreshTokenIsNotSentAgain() =
        runTest {
            save(lifetime = 10.seconds)
            fake.refusal = "invalid_grant"
            val connection = connections().connection(login)
            repeat(3) { assertFailsWith<JmapException.Unauthorized> { connection.session() } }
            assertEquals(1, fake.refreshes)
        }

    @Test
    fun aTemporaryRefusalKeepsTheSignIn() =
        runTest {
            save(lifetime = 10.seconds)
            fake.refusal = "invalid_grant\",\"temporary\":true,\"hint\":\""
            val connection = connections().connection(login)
            val error = assertFailsWith<JmapException> { connection.session() }
            assertEquals(JmapErrorCategory.Offline, error.category)
            fake.refusal = null
            connection.session()
            assertEquals(2, fake.refreshes)
        }

    @Test
    fun aServerThatIsDownKeepsTheSignIn() =
        runTest {
            save(lifetime = 10.seconds)
            fake.isDown = true
            val error = assertFailsWith<JmapException> { connections().connection(login).session() }
            assertEquals(JmapErrorCategory.Offline, error.category)
            assertEquals("refresh-0", store.grant("a")?.refreshToken)
        }

    @Test
    fun aServerThatKeepsTheRefreshTokenMayLeaveItOut() =
        runTest {
            save(lifetime = 10.seconds)
            fake.rotates = false
            connections().connection(login).session()
            assertEquals("refresh-0", store.grant("a")?.refreshToken)
        }

    @Test
    fun aLoginRemovedDuringARenewalStaysRemovedAndItsTokensAreRevoked() =
        runTest {
            save(lifetime = 10.seconds)
            fake.beforeAnswer = { store.remove("a") }
            assertFailsWith<JmapException.CredentialsUnavailable> { connections().connection(login).session() }
            assertNull(store.grant("a"))
            assertEquals(listOf<String?>("refresh-1"), fake.revoked)
        }

    @Test
    fun aNewSignInDuringARenewalIsNotOverwritten() =
        runTest {
            save(lifetime = 10.seconds)
            val signedInAgain = OAuthGrant("access-1", "refresh-new", null, "otus", TOKEN_URL, null, null)
            fake.beforeAnswer = { store.save(login, signedInAgain) }
            connections().connection(login).session()
            assertEquals("refresh-new", store.grant("a")?.refreshToken)
        }
}

private class ProcessKilled : Error()
