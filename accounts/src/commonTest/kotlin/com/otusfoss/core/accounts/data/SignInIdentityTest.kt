package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.accounts.domain.JmapAccountDraft
import com.otusfoss.core.accounts.testing.SIGN_IN_SESSION_URL
import com.otusfoss.core.storage.StringMapStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull

/** Which saved login a sign-in replaces, and which tokens it ends on the way. */
class SignInIdentityTest {
    private val setup = SignInSetup()
    private val server = setup.server.apply { acceptsPasswords = true }

    /** A session without a username, so the account's name is shown and its id tells logins apart. */
    private val unnamed =
        server.session
            .replace("ada@example.org", "Personal")
            .replace("\"username\": \"Personal\", ", "")

    private suspend fun signInInBrowser() {
        setup.signIns.start(assertNotNull(setup.signIns.offeredBy(SIGN_IN_SESSION_URL)))
        val redirect = setup.browser.redirect("code=${server.code}")
        assertIs<ConnectOutcome.Connected>(setup.signIns.finish(redirect)?.outcome)
    }

    private suspend fun signInWithPassword(username: String) =
        assertIs<ConnectOutcome.Connected>(
            setup.accounts.connect(JmapAccountDraft(SIGN_IN_SESSION_URL, username, "password")),
        )

    private fun savedIds() = setup.logins.logins().map { it.id }

    @Test
    fun aRenamedAccountWithoutAUsernameKeepsItsLogin() =
        runTest {
            server.session = unnamed
            signInInBrowser()
            val first = savedIds()
            server.session = unnamed.replace("\"Personal\"", "\"Home\"")
            signInInBrowser()
            assertEquals(first, savedIds())
            assertEquals(
                "Home",
                setup.logins
                    .logins()
                    .single()
                    .username,
            )
        }

    @Test
    fun aBrowserSignInReplacesThePasswordLoginThatSpelledTheUserDifferently() =
        runTest {
            signInWithPassword("ada")
            val first = savedIds()
            signInInBrowser()
            assertEquals(first, savedIds())
            signInWithPassword("ada")
            assertEquals(first, savedIds())
        }

    @Test
    fun aTypedUsernameCannotSpellTheIdOfAnAccountWithoutOne() =
        runTest {
            server.session = unnamed
            signInWithPassword("Personal d333333")
            signInInBrowser()
            assertEquals(2, savedIds().size)
        }

    @Test
    fun aRemovalWaitsForARenewalAndEndsTheTokensItSaved() =
        runTest {
            signInInBrowser()
            val login = setup.logins.logins().single()
            val reached = CompletableDeferred<Unit>()
            val answer = CompletableDeferred<Unit>()
            server.onRefresh = {
                reached.complete(Unit)
                answer.await()
            }
            val renewing = launch { setup.connections.connection(login).session() }
            reached.await()
            val removing = launch { setup.accounts.remove(login.id) }
            yield()
            assertEquals(listOf(login.id), savedIds())
            answer.complete(Unit)
            joinAll(renewing, removing)
            assertEquals(emptyList(), savedIds())
            assertEquals(listOf<String?>("renewed-secret"), setup.revoked())
        }

    @Test
    fun noPageOpensWhileTheSignInCannotBeSaved() =
        runTest {
            val full =
                object : StringMapStore by setup.store {
                    override fun commit(values: Map<String, String>) = false
                }
            val signIns = setup.newProcess(full)
            val provider = assertNotNull(signIns.offeredBy(SIGN_IN_SESSION_URL))
            assertEquals(ConnectFailure.StorageFailed, signIns.start(provider))
            assertEquals(emptyList(), setup.browser.pages)
        }

    @Test
    fun aRefreshTokenTheServerGivesTwiceIsNotRevoked() =
        runTest {
            signInInBrowser()
            signInInBrowser()
            assertEquals(emptyList(), setup.revoked())
        }
}
