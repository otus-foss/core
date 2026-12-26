package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.domain.ConnectOutcome
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FastmailSignInTest {
    private val clientId = "https://app.example.org/client.json"
    private val setup = SignInSetup(declared = listOfNotNull(fastmail(clientId)))

    @Test
    fun aBuildWithAClientIdSignsInAtTheFixedEndpoints() =
        runTest {
            val provider = setup.signIns.providers.single()
            assertEquals("Fastmail", provider.name)
            assertNull(setup.signIns.start(provider))
            val page =
                setup.browser.pages
                    .single()
            assertEquals("https://api.fastmail.com/oauth/authorize", page.toString().substringBefore('?'))
            assertEquals(clientId, page.parameters["client_id"])
            assertEquals("com.example.app:/oauth/fastmail", page.parameters["redirect_uri"])
            assertEquals(emptyList(), setup.server.requests)
        }

    @Test
    fun itsTokensGoToItsOwnHostsOnly() =
        runTest {
            setup.server.session =
                setup.server.session.replace(
                    "\"apiUrl\"",
                    "\"downloadUrl\": \"https://www.fastmailusercontent.com/jmap/download/{blobId}\", \"apiUrl\"",
                )
            setup.signIns.start(setup.signIns.providers.single())
            val redirect =
                setup.browser.redirect("code=${setup.server.code}", issuer = "https://api.fastmail.com")
            assertIs<ConnectOutcome.Connected>(setup.signIns.finish(redirect)?.outcome)
            assertTrue(setup.server.requests.all { it.host == "api.fastmail.com" })
        }
}
