package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.ConnectOutcome
import com.otusfoss.core.accounts.domain.SignInProvider
import com.otusfoss.core.accounts.testing.SIGN_IN_SESSION_URL
import com.otusfoss.core.jmap.login.AuthMethod
import com.otusfoss.core.jmap.oauth.grant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes

class OAuthSignInsTest {
    private val setup = SignInSetup()
    private val server = setup.server
    private val browser = setup.browser

    private suspend fun offered(): SignInProvider = assertNotNull(setup.signIns.offeredBy(SIGN_IN_SESSION_URL))

    private suspend fun startAtServer() = assertNull(setup.signIns.start(offered()))

    private suspend fun finish(redirect: String) = setup.signIns.finish(redirect)?.outcome

    private fun failed(reason: ConnectFailure) = ConnectOutcome.Failed(reason)

    @Test
    fun aServerWithSignInInTheBrowserIsOfferedByItsHost() =
        runTest {
            assertEquals("mail.example.org", offered().name)
            server.offersSignIn = false
            assertNull(setup.signIns.offeredBy(SIGN_IN_SESSION_URL))
            server.isOffline = true
            assertNull(setup.signIns.offeredBy(SIGN_IN_SESSION_URL))
        }

    @Test
    fun fastmailIsOfferedOnlyByABuildWithAClientId() =
        runTest {
            assertEquals(emptyList(), setup.signIns.providers)
            assertNull(setup.signIns.offeredBy("https://api.fastmail.com/jmap/session"))
            assertNull(fastmail(""))
        }

    @Test
    fun thePageGetsAProofAndAStateButNoSecret() =
        runTest {
            startAtServer()
            val page = browser.pages.single()
            assertEquals("https://mail.example.org/login", page.toString().substringBefore('?'))
            assertEquals("com.example.app:/oauth/mail.example.org", page.parameters["redirect_uri"])
            assertEquals("S256", page.parameters["code_challenge_method"])
            assertEquals("offline_access urn:ietf:params:oauth:scope:mail", page.parameters["scope"])
            val verifier = assertNotNull(PendingSignInStore(setup.store).read()).verifier
            assertTrue(verifier.length in 43..128)
            assertFalse(verifier in page.toString())
        }

    /** The example of RFC 7636, appendix B. */
    @Test
    fun theProofIsTheDigestOfTheVerifier() {
        assertEquals(
            "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM",
            challengeOf("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"),
        )
    }

    @Test
    fun aFinishedSignInConnectsTheAccount() =
        runTest {
            startAtServer()
            val outcome = finish(browser.redirect("code=${server.code}"))
            assertEquals("ada@example.org", assertIs<ConnectOutcome.Connected>(outcome).account.username)
            val login = setup.logins.logins().single()
            assertEquals(AuthMethod.OAuth, login.method)
            assertNotNull(setup.logins.grant(login.id))
            assertEquals(emptyMap(), setup.store.read())
        }

    @Test
    fun aSignInGoesOnAfterTheAppWasEnded() =
        runTest {
            startAtServer()
            val outcome = setup.newProcess().finish(browser.redirect("code=${server.code}"))?.outcome
            assertIs<ConnectOutcome.Connected>(outcome)
        }

    @Test
    fun aNoOnThePageIsDenied() =
        runTest {
            startAtServer()
            assertEquals(failed(ConnectFailure.SignInDenied), finish(browser.redirect("error=access_denied")))
        }

    @Test
    fun aRedirectWithAnotherStateOrIssuerIsRefusedAndTheRealOneStillWorks() =
        runTest {
            startAtServer()
            val code = "code=${server.code}"
            val expired = failed(ConnectFailure.SignInExpired)
            assertEquals(expired, finish(browser.redirect(code, state = "guess")))
            assertEquals(expired, finish(browser.redirect(code, issuer = "https://evil.example.org")))
            assertEquals(expired, finish(browser.redirect(code, issuer = null)))
            assertEquals(expired, finish(browser.redirect(code).replace("/mail.example.org?", "/other.example.org?")))
            assertEquals(expired, finish(browser.redirect(code) + "&state=second"))
            assertEquals(expired, finish(browser.redirect(code) + "&iss=https://evil.example.org"))
            assertEquals(0, server.exchanges.size)
            assertIs<ConnectOutcome.Connected>(finish(browser.redirect(code)))
        }

    @Test
    fun aMalformedRedirectIsRefusedAndTheRealOneStillWorks() =
        runTest {
            startAtServer()
            val expired = failed(ConnectFailure.SignInExpired)
            listOf("code=%ZZ", "code=%", "code=%E0%A4%A", "%ZZ=x").forEach {
                assertEquals(expired, finish(browser.redirect(it)), it)
            }
            assertIs<ConnectOutcome.Connected>(finish(browser.redirect("code=${server.code}")))
        }

    @Test
    fun aRedirectNoSignInWaitsForDoesNothing() =
        runTest {
            assertNull(finish("com.example.app:/oauth/mail.example.org?code=x&state=y"))
            startAtServer()
            val redirect = browser.redirect("code=${server.code}")
            assertIs<ConnectOutcome.Connected>(finish(redirect))
            assertNull(finish(redirect))
            startAtServer()
            setup.signIns.cancel()
            assertNull(finish(browser.redirect("code=${server.code}")))
        }

    /** Another app may get the redirect. Without the verifier, which never left this one, it gets nothing. */
    @Test
    fun aStolenRedirectIsUselessWithoutTheVerifier() =
        runTest {
            startAtServer()
            val stolen = browser.redirect("code=${server.code}")
            val thief = SignInSetup(server = server)
            assertNull(thief.signIns.finish(stolen))
            thief.signIns.start(offered())
            assertEquals(failed(ConnectFailure.SignInExpired), thief.signIns.finish(stolen)?.outcome)
            assertEquals(0, server.exchanges.size)
            finish(stolen)
            assertEquals(
                browser.pages
                    .first()
                    .parameters["code_challenge"],
                challengeOf(assertNotNull(server.exchanges.single()["code_verifier"])),
            )
        }

    @Test
    fun aLateRedirectHasExpired() =
        runTest {
            startAtServer()
            setup.now += 11.minutes
            val redirect = browser.redirect("code=${server.code}")
            assertEquals(failed(ConnectFailure.SignInExpired), finish(redirect))
            assertNull(finish(redirect))
        }

    @Test
    fun aServerThatRefusesTheAppSaysSo() =
        runTest {
            val provider = offered()
            server.registrationError = "invalid_client_metadata"
            assertEquals(ConnectFailure.ClientRefused, setup.signIns.start(provider))
            server.registrationError = null
            startAtServer()
            assertEquals(
                failed(ConnectFailure.ClientRefused),
                finish(browser.redirect("error=unauthorized_client")),
            )
            startAtServer()
            server.tokenError = "invalid_client"
            assertEquals(failed(ConnectFailure.ClientRefused), finish(browser.redirect("code=${server.code}")))
        }

    @Test
    fun noConnectionAndNoBrowserAreReported() =
        runTest {
            val provider = offered()
            server.isOffline = true
            assertEquals(ConnectFailure.Unreachable, setup.signIns.start(provider))
            server.isOffline = false
            startAtServer()
            server.isOffline = true
            assertEquals(failed(ConnectFailure.Unreachable), finish(browser.redirect("code=${server.code}")))
            server.isOffline = false
            browser.works = false
            assertEquals(ConnectFailure.SignInUnfinished, setup.signIns.start(provider))
        }

    @Test
    fun tokensThatConnectNoAccountAreRevoked() =
        runTest {
            startAtServer()
            server.acceptsItsTokens = false
            assertEquals(failed(ConnectFailure.ClientRefused), finish(browser.redirect("code=${server.code}")))
            assertEquals(listOf<String?>("refresh-secret"), setup.revoked())
            assertEquals(emptyList(), setup.logins.logins())
        }

    @Test
    fun aSignInCancelledWhileItIsCheckedRevokesItsTokens() =
        runTest {
            startAtServer()
            val reached = CompletableDeferred<Unit>()
            server.onApi = {
                reached.complete(Unit)
                CompletableDeferred<Unit>().await()
            }
            val finishing = launch { finish(browser.redirect("code=${server.code}")) }
            reached.await()
            finishing.cancel()
            finishing.join()
            assertEquals(listOf<String?>("refresh-secret"), setup.revoked())
        }

    @Test
    fun anotherHostNeedsTheUsersTrustFirst() =
        runTest {
            server.session = server.session.replace("\"/jmap/\"", "\"https://api.example.net/jmap/\"")
            startAtServer()
            val asked = assertIs<ConnectOutcome.ConfirmHost>(finish(browser.redirect("code=${server.code}")))
            assertEquals("api.example.net", asked.host)
            assertFalse(server.requests.any { it.host == "api.example.net" })
            assertIs<ConnectOutcome.Connected>(setup.signIns.trust(asked.origin)?.outcome)
            assertEquals(1, server.exchanges.size)
        }

    @Test
    fun removingTheAccountRevokesItsTokensEvenWhenTheServerIsGone() =
        runTest {
            startAtServer()
            finish(browser.redirect("code=${server.code}"))
            val id =
                setup.logins
                    .logins()
                    .single()
                    .id
            setup.accounts.remove(id)
            assertEquals(listOf<String?>("refresh-secret"), setup.revoked())
            startAtServer()
            finish(browser.redirect("code=${server.code}"))
            server.isOffline = true
            setup.accounts.remove(id)
            assertEquals(emptyList(), setup.logins.logins())
        }

    /** RFC 8620, section 2, lets a server give no username, and people name their accounts alike. */
    @Test
    fun twoPeopleWithoutAUsernameKeepBothTheirAccounts() =
        runTest {
            val unnamed =
                server.session
                    .replace(
                        "ada@example.org",
                        "Personal",
                    ).replace("\"username\": \"Personal\", ", "")
            listOf(unnamed, unnamed.replace("d333333", "d444444"), unnamed).forEachIndexed { index, session ->
                server.session = session
                server.refreshToken = "refresh-$index"
                startAtServer()
                assertIs<ConnectOutcome.Connected>(finish(browser.redirect("code=${server.code}")))
            }
            // The first person signed in twice, which replaces their own login only.
            assertEquals(2, setup.logins.logins().size)
            assertEquals(listOf<String?>("refresh-0"), setup.revoked())
        }

    @Test
    fun signingInAgainReplacesTheLoginAndRevokesTheOldTokens() =
        runTest {
            listOf("refresh-old", "refresh-new").forEach {
                server.refreshToken = it
                startAtServer()
                assertIs<ConnectOutcome.Connected>(finish(browser.redirect("code=${server.code}")))
            }
            assertEquals(1, setup.logins.logins().size)
            assertEquals(listOf<String?>("refresh-old"), setup.revoked())
        }
}
