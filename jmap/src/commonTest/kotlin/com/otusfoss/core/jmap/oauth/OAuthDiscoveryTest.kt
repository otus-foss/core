package com.otusfoss.core.jmap.oauth

import com.otusfoss.core.jmap.JmapException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OAuthDiscoveryTest {
    private val fake = FakeOAuthServer()
    private val oauth = OAuthClient(fake.client)

    @Test
    fun followsTheTypedAddressToTheServersMetadata() =
        runTest {
            val server = assertNotNull(oauth.discover("https://mail.example.org/.well-known/jmap"))
            assertEquals("https://mail.example.org/login", server.authorizationEndpoint)
            assertEquals(TOKEN_URL, server.tokenEndpoint)
            assertEquals(SESSION_URL, server.resource)
            assertEquals(setOf("urn:ietf:params:oauth:scope:mail"), server.scopes)
            assertTrue(server.sendsIssuer)
        }

    @Test
    fun withoutResourceMetadataTheServerIsItsOwnIssuer() =
        runTest {
            fake.resource = ""
            val server = assertNotNull(oauth.discover(SESSION_URL))
            assertEquals("https://mail.example.org", server.issuer)
            assertNull(server.resource)
        }

    @Test
    fun resourceMetadataForAnotherServerIsIgnored() =
        runTest {
            fake.resource =
                """{"resource":"https://other.example.org/","authorization_servers":["https://evil.example.org"]}"""
            assertEquals("https://mail.example.org", oauth.discover(SESSION_URL)?.issuer)
        }

    @Test
    fun aServerWithoutMetadataOffersNoSignIn() =
        runTest {
            fake.resource = ""
            fake.metadata = ""
            assertNull(oauth.discover(SESSION_URL))
        }

    @Test
    fun metadataThatNamesAnotherIssuerIsRefused() =
        runTest {
            fake.metadata = FakeOAuthServer.metadata(issuer = "https://evil.example.org")
            assertNull(oauth.discover(SESSION_URL))
        }

    @Test
    fun aServerWithoutAWayForPublicClientsOffersNoSignIn() =
        runTest {
            fake.metadata = FakeOAuthServer.metadata(challenge = "plain")
            assertNull(oauth.discover(SESSION_URL))
            fake.metadata = FakeOAuthServer.metadata(clientAuth = "client_secret_basic")
            assertNull(oauth.discover(SESSION_URL))
        }

    @Test
    fun anEndpointThatIsNotHttpsIsRefused() =
        runTest {
            fake.metadata = FakeOAuthServer.metadata(tokenEndpoint = "http://mail.example.org/auth/token")
            assertNull(oauth.discover(SESSION_URL))
        }

    @Test
    fun registersAsAPublicClient() =
        runTest {
            val server = assertNotNull(oauth.discover(SESSION_URL))
            assertEquals("otus", oauth.register(server, "Otus Mail", "com.otusfoss.mail:/oauth/x", setOf("a", "b")))
            assertTrue("\"token_endpoint_auth_method\":\"none\"" in fake.registration)
            assertTrue("\"scope\":\"a b\"" in fake.registration)
        }

    @Test
    fun theCodeIsSentWithItsVerifierAndTheTokensStayOutOfText() =
        runTest {
            val server = assertNotNull(oauth.discover(SESSION_URL))
            val grant = oauth.exchange(server, "otus", "app:/oauth/x", "the-code", "the-verifier")
            val form = fake.forms.single().second
            assertEquals("the-verifier", form["code_verifier"])
            assertEquals("app:/oauth/x", form["redirect_uri"])
            assertEquals("access-1", grant.accessToken)
            assertFalse("access-1" in grant.toString())
        }

    @Test
    fun aRefusalNamesItsReasonAndNothingThatWasSent() =
        runTest {
            val server = assertNotNull(oauth.discover(SESSION_URL))
            fake.refusal = "invalid_client"
            val error =
                assertFailsWith<JmapException.OAuthRefused> {
                    oauth.exchange(server, "otus", "app:/oauth/x", "the-code", "the-verifier")
                }
            assertEquals("invalid_client", error.error)
            assertFalse("the-code" in error.stackTraceToString())
        }
}
