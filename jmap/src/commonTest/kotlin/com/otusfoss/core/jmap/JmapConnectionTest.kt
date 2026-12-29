package com.otusfoss.core.jmap

import com.otusfoss.core.jmap.login.InMemoryLoginStore
import com.otusfoss.core.jmap.login.JmapLogin
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class JmapConnectionTest {
    private var sessionFetches = 0
    private var serverState = "s1"
    private var serverHasMail = true
    private var rejectApi = false
    private var rejection = HttpStatusCode.Unauthorized

    private val engine =
        MockEngine { request ->
            if (request.url.encodedPath == "/jmap/session") {
                sessionFetches++
                json(session(state = serverState, mail = serverHasMail))
            } else if (rejectApi) {
                respond("", rejection)
            } else {
                json("""{"methodResponses": [], "sessionState": "$serverState"}""")
            }
        }
    private val connection = JmapConnection(JmapClient(engine), "https://mail.example.org/jmap/session", ADA)

    @Test
    fun theSessionIsCachedUntilTheServerReportsAChange() =
        runTest {
            connection.send {}
            connection.send {}
            assertEquals(1, sessionFetches)
            serverState = "s2"
            connection.send {}
            connection.send {}
            assertEquals(2, sessionFetches, "A new sessionState refetches the session once")
            assertEquals("s2", connection.session().state)
        }

    @Test
    fun requestsPastTheServersLimitWaitTheirTurn() =
        runTest {
            val limited = session().replace("jmap:core\": {}", "jmap:core\": {\"maxConcurrentRequests\": 2}")
            var running = 0
            var most = 0
            var answered = 0
            val engine =
                MockEngine { request ->
                    if (request.url.encodedPath == "/jmap/session") return@MockEngine json(limited)
                    most = maxOf(most, ++running)
                    delay(100)
                    running--
                    answered++
                    json("""{"methodResponses": [], "sessionState": "s1"}""")
                }
            engine.config.dispatcher = StandardTestDispatcher(testScheduler)
            val busy = JmapConnection(JmapClient(engine), "https://mail.example.org/jmap/session", ADA)
            List(5) { launch { busy.send {} } }.joinAll()
            assertEquals(2, most)
            assertEquals(5, answered)
        }

    @Test
    fun answersAreDecodedBeforeTheCallerReadsThem() =
        runTest {
            val busy = JmapConnection(JmapClient(server { ECHOES }.first), "https://mail.example.org/jmap/session", ADA)
            var decodes = 0
            val echo =
                object : JmapMethod<Int>("Core/echo", JmapCapability.CORE, null) {
                    override fun arguments() = JsonObject(emptyMap())

                    override fun decode(arguments: JsonObject) =
                        arguments
                            .getValue("n")
                            .jsonPrimitive.int
                            .also { decodes++ }
                }
            lateinit var good: JmapCall<Int>
            lateinit var bad: JmapCall<Int>
            val response =
                busy.send {
                    good = call(echo)
                    bad = call(echo)
                }
            assertEquals(1, decodes)
            assertEquals(7, response[good])
            assertEquals(7, response[good])
            assertEquals(1, decodes, "Reading a result again costs nothing")
            assertFailsWith<JmapException.NotJmap> { response[bad] }
        }

    @Test
    fun aFailedRequestDropsTheSession() =
        runTest {
            connection.send {}
            rejectApi = true
            assertFailsWith<JmapException.Unauthorized> { connection.send {} }
            rejectApi = false
            connection.send {}
            assertEquals(2, sessionFetches)
        }

    @Test
    fun aNewStateThatBringsNothingElseRefetchesAtMostOnceAMinute() =
        runTest {
            engine.config.dispatcher = StandardTestDispatcher(testScheduler)
            val time = TestTimeSource()
            val url = connection.sessionUrl
            val paced = JmapConnection(JmapClient(engine), url, FixedCredentials(ADA), emptySet(), time)
            paced.send {}
            serverState = "s2"
            repeat(2) { paced.send {} }
            assertEquals(2, sessionFetches, "The first new state is picked up at once")
            serverState = "s3"
            serverHasMail = false
            time += 59.seconds
            repeat(3) { paced.send {} }
            assertEquals(2, sessionFetches, "Within the minute the session stays")
            time += 1.seconds
            repeat(2) { paced.send {} }
            assertEquals(3, sessionFetches, "The next answer after the minute still reports the change")
            assertEquals("s3", paced.session().state)

            serverState = "s4"
            serverHasMail = true
            List(5) { launch { paced.send {} } }.joinAll()
            paced.send {}
            assertEquals(4, sessionFetches, "After a real change the next one is at once, one fetch for all answers")

            rejectApi = true
            assertFailsWith<JmapException.Unauthorized> { paced.send {} }
            rejectApi = false
            paced.send {}
            assertEquals(5, sessionFetches, "A failure does not wait for the minute")
        }

    @Test
    fun aRateLimitedRequestKeepsTheSession() =
        runTest {
            connection.send {}
            rejectApi = true
            rejection = HttpStatusCode.TooManyRequests
            repeat(2) { assertFailsWith<JmapException.RequestFailed> { connection.send {} } }
            rejectApi = false
            connection.send {}
            assertEquals(1, sessionFetches)
        }

    @Test
    fun connectionsAreSharedPerLoginAndNeedASecret() =
        runTest {
            val store = InMemoryLoginStore()
            val login = JmapLogin("ada", "https://mail.example.org/jmap/session", "ada@example.org", "Ada")
            val connections = JmapConnections(JmapClient(engine), store)
            assertFailsWith<JmapException.CredentialsUnavailable> { connections.connection(login) }
            store.save(login, "secret")
            val first = connections.connection(login)
            assertSame(first, connections.connection(login))
            connections.forget(login.id)
            assertEquals(false, first === connections.connection(login), "A replaced login gets a new connection")
        }

    private companion object {
        const val ECHOES =
            """{"methodResponses": [["Core/echo", {"n": 7}, "c0"], ["Core/echo", {}, "c1"]], "sessionState": "s1"}"""
    }
}
