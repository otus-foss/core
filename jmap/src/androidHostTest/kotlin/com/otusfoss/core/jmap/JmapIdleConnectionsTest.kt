package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import java.io.BufferedInputStream
import java.io.Closeable
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** What [JmapClient.closeIdleConnections] does to connections of the default OkHttp engine, by the server's count. */
class JmapIdleConnectionsTest {
    @Test
    fun requestsShareOneConnectionUntilIdleOnesClose() =
        withClient { server, client ->
            val session = client.session(server.sessionUrl, ADA)
            repeat(3) { client.mailboxes(session) }
            assertEquals(1, server.connections.get())

            repeat(3) { client.closeIdleConnections() }
            assertEquals(1, server.connections.get(), "Closing alone opens nothing")
            repeat(3) { client.mailboxes(session) }
            assertEquals(2, server.connections.get(), "One new connection serves the later requests")
        }

    @Test
    fun aMinuteWithoutARequestClosesIdleConnections() =
        withClient { server, client ->
            val session = client.session(server.sessionUrl, ADA)

            suspend fun requestAfter(millis: Long): Int {
                client.idle.lastRequest = client.idle.lastRequest!! - millis
                client.mailboxes(session)
                return server.connections.get()
            }
            assertEquals(1, requestAfter(50_000), "Under a minute keeps the connection")
            server.silenceOpenConnections()
            assertEquals(2, requestAfter(61_000))
            assertEquals(3, requestAfter(-61_000), "A clock set back hides how long it was")
        }

    @Test
    fun aChangeAfterTheConnectionWentSilentReachesTheServerOnce() =
        withClient { server, client ->
            val session = client.session(server.sessionUrl, ADA)
            server.silenceOpenConnections()
            client.closeIdleConnections()
            client.request(
                session,
                ADA,
            ) { call(SetMethod(MAILBOX, "d1", create = mapOf("n" to JsonObject(emptyMap())))) }
            assertEquals(1, server.changes.get())
        }

    @Test
    fun aRunningRequestKeepsItsConnection() = keepsRunning { client, session -> client.mailboxes(session) }

    @Test
    fun aRunningUploadKeepsItsConnection() =
        keepsRunning { client, session ->
            assertEquals("b1", client.upload(session, ADA, "d1", ByteArray(UPLOAD_BYTES), "image/png").blobId)
        }

    @Test
    fun aRunningDownloadKeepsItsConnection() =
        keepsRunning { client, session ->
            assertContentEquals("{}".toByteArray(), client.download(session, ADA, "d1", "b1", "image/png", 10).bytes)
        }

    @Test
    fun requestsStartedTogetherAllUseNewConnections() =
        withClient { server, client ->
            val session = client.session(server.sessionUrl, ADA)
            server.silenceOpenConnections()
            client.closeIdleConnections()
            withContext(Dispatchers.IO) { List(4) { async { client.mailboxes(session) } }.forEach { it.await() } }
        }

    @Test
    fun idleConnectionsOfOtherKtorClientsCloseToo() =
        withClient { server, client ->
            val session = client.session(server.sessionUrl, ADA)
            HttpClient(OkHttp).use { avatars ->
                KeepAliveServer().use { site ->
                    suspend fun picture() = avatars.get(site.url).bodyAsText()
                    repeat(2) { picture() }
                    assertEquals(1, site.connections.get())
                    client.closeIdleConnections()
                    client.mailboxes(session)
                    picture()
                    assertEquals(2, site.connections.get())
                }
            }
        }

    /** Closes the idle connections while the server holds [work]'s answer back, and lets others pass. */
    private fun keepsRunning(work: suspend (JmapClient, JmapSession) -> Unit): Unit =
        withClient { server, client ->
            val session = client.session(server.sessionUrl, ADA)
            server.holdNext()
            withContext(Dispatchers.IO) {
                val running = async { work(client, session) }
                assertTrue(server.held.await(WAIT_SECONDS, TimeUnit.SECONDS), "The server has the request")
                client.closeIdleConnections()
                client.mailboxes(session)
                server.release.countDown()
                running.await()
            }
            assertEquals(2, server.connections.get())
        }

    private fun withClient(test: suspend (KeepAliveServer, JmapClient) -> Unit): Unit =
        runBlocking {
            KeepAliveServer().use { server ->
                val policy = JmapPolicy(allowInsecureHttp = true, requestTimeoutMillis = 5_000)
                JmapClient(policy = policy).use { client -> test(server, client) }
            }
        }

    private suspend fun JmapClient.mailboxes(session: JmapSession) {
        assertEquals(listOf(Mailbox("inbox")), request(session, ADA) { call(GetMethod(MAILBOX, "d1")) }.list)
    }
}

/** Answers on kept-alive connections and counts them. Every answer is JSON, a blob's bytes too. */
private class KeepAliveServer : Closeable {
    private val listener = ServerSocket(0, BACKLOG, InetAddress.getLoopbackAddress())
    val url = "http://127.0.0.1:${listener.localPort}/"
    val sessionUrl = "${url}jmap/session"
    val connections = AtomicInteger()
    val changes = AtomicInteger()
    val held = CountDownLatch(1)
    val release = CountDownLatch(1)

    @Volatile private var holding = false

    @Volatile private var silentUpTo = 0

    init {
        thread(isDaemon = true) {
            generateSequence { runCatching { listener.accept() }.getOrNull() }
                .forEach { socket ->
                    val number = connections.incrementAndGet()
                    thread(isDaemon = true) { runCatching { socket.use { serve(it, number) } } }
                }
        }
    }

    /** The connections open now read requests and never answer, like ones lost with their network. */
    fun silenceOpenConnections() {
        silentUpTo = connections.get()
    }

    /** The next request gets no answer before [release]. */
    fun holdNext() {
        holding = true
    }

    private fun serve(
        socket: Socket,
        number: Int,
    ) {
        val input = BufferedInputStream(socket.getInputStream())
        while (true) {
            val request = input.readRequest() ?: return
            if (number <= silentUpTo) continue
            if (holding) {
                holding = false
                held.countDown()
                release.await()
            }
            socket.getOutputStream().write(okResponse(answer(request)).toByteArray())
        }
    }

    private fun answer(request: RawRequest): String =
        when {
            request.path == "/jmap/session" -> session().dropLast(1) + BLOB_URLS
            request.path == "/upload" -> """{"blobId": "b1"}"""
            "Mailbox/get" in request.body -> methodResponse("get", """"list": [{"id": "inbox"}], "state": "s1"""")
            "Mailbox/set" in request.body -> changed()
            else -> "{}"
        }

    private fun changed(): String {
        changes.incrementAndGet()
        return methodResponse("set", """"created": {"n": {"id": "m1"}}, "newState": "s2"""")
    }

    private fun methodResponse(
        method: String,
        result: String,
    ) = """{"methodResponses": [["Mailbox/$method", {"accountId": "d1", $result}, "c0"]], "sessionState": "s1"}"""

    override fun close() {
        release.countDown()
        listener.close()
    }
}

private const val BLOB_URLS = """, "uploadUrl": "/upload", "downloadUrl": "/download/{blobId}"}"""
private const val UPLOAD_BYTES = 100_000
private const val WAIT_SECONDS = 5L
private const val BACKLOG = 8
