package com.otusfoss.core.jmap.push

import com.otusfoss.core.jmap.login.InMemoryLoginStore
import com.otusfoss.core.jmap.login.JmapLogin
import com.otusfoss.core.jmap.login.LoginSecret
import com.otusfoss.core.jmap.login.LoginStore
import com.otusfoss.core.jmap.login.LoginStoreException
import com.otusfoss.core.storage.InMemoryStringMapStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PushSubscriptionFailuresTest {
    @Test
    fun anEndpointWithoutKeysIsRefusedWithoutAskingTheServer() =
        runTest {
            val store = InMemoryStringMapStore()
            val server = Server { created() }
            subscriptions(server, store).run {
                setEndpoint("ada", endpoint.copy(keys = null))
                sync()
                assertEquals(mapOf("ada" to PushStatus.Refused), status())
            }
            assertTrue(server.sent.isEmpty(), server.sent.toString())
        }

    @Test
    fun unreadableLoginsLeaveTheRecordsAsTheyAre() =
        runTest {
            val store = InMemoryStringMapStore()
            subscribed(store)
            val before = store.saved
            val server = Server { created() }
            subscriptions(server, store, logins = Broken(listsLogins = false)).sync()
            assertEquals(before, store.saved)
            assertTrue(server.sent.isEmpty(), server.sent.toString())
        }

    @Test
    fun anUnreadableSecretKeepsTheRecordForTheNextSync() =
        runTest {
            val store = InMemoryStringMapStore()
            subscriptions(Server { created() }, store, logins = Broken(listsLogins = true)).run {
                setEndpoint("ada", endpoint)
                sync()
                assertEquals(mapOf("ada" to PushStatus.Waiting), status())
            }
        }

    @Test
    fun forgettingWithUnreadableLoginsStillDropsTheRecord() =
        runTest {
            val store = InMemoryStringMapStore()
            subscribed(store)
            subscriptions(Server { created() }, store, logins = Broken(listsLogins = false)).run {
                forget("ada")
                assertEquals(emptyMap(), status())
            }
        }

    /** Lists [login] when [listsLogins], but cannot read its secret; otherwise cannot list either. */
    private class Broken(
        private val listsLogins: Boolean,
    ) : LoginStore by InMemoryLoginStore() {
        override fun logins(): List<JmapLogin> = if (listsLogins) listOf(login) else throw LoginStoreException("locked")

        override fun secret(id: String): LoginSecret = throw LoginStoreException("locked")
    }
}
