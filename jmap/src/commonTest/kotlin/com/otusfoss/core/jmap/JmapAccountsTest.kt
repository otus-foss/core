package com.otusfoss.core.jmap

import com.otusfoss.core.jmap.login.InMemoryLoginStore
import com.otusfoss.core.jmap.login.JmapLogin
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class JmapAccountsTest {
    /**
     * As Stalwart 1.2.2 answers eli5 once eli6 shares a calendar with them, plus an account without
     * calendars. The shared account comes first here, so only the primary one can lead.
     */
    private val shared =
        """
        {"capabilities": {"urn:ietf:params:jmap:core": {}, "urn:ietf:params:jmap:calendars": {}},
         "accounts": {
           "0": {"name": "eli6@cal.test", "isPersonal": false, "isReadOnly": true,
                 "accountCapabilities": {"urn:ietf:params:jmap:calendars": {"mayCreateCalendar": false}}},
           "m": {"name": "mail", "accountCapabilities": {"urn:ietf:params:jmap:mail": {}}},
           "z": {"name": "eli5@cal.test", "isPersonal": true, "isReadOnly": false,
                 "accountCapabilities": {"urn:ietf:params:jmap:calendars": {"mayCreateCalendar": true}}}},
         "primaryAccounts": {"urn:ietf:params:jmap:calendars": "z"},
         "username": "eli5@cal.test", "apiUrl": "/jmap/", "state": "s1"}
        """.trimIndent()

    private val login = JmapLogin("eli", "https://mail.example.org/jmap/session", "eli5@cal.test", "Eli")

    private fun connections(): JmapConnections {
        val (engine, _) = fixtureServer(shared) { error("unexpected API call") }
        val store = InMemoryLoginStore().apply { save(login, "secret") }
        return JmapConnections(JmapClient(engine), store)
    }

    @Test
    fun listsEveryAccountWithTheCapabilityThePrimaryOneFirst() =
        runTest {
            val accounts = connections().accounts("eli", JmapCapability.CALENDARS)
            assertEquals(listOf("z", "0"), accounts.map { it.id })
            assertEquals(listOf("eli5@cal.test", "eli6@cal.test"), accounts.map { it.details.name })
            assertEquals(listOf(true, false), accounts.map { it.details.isPersonal })
            assertEquals(listOf(false, true), accounts.map { it.details.isReadOnly })
        }

    @Test
    fun aMissingCapabilityOrLoginGivesNoAccounts() =
        runTest {
            assertEquals(emptyList(), connections().accounts("eli", JmapCapability.CONTACTS))
            assertEquals(emptyList(), connections().accounts("gone", JmapCapability.CALENDARS))
        }
}
