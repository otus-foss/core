package com.otusfoss.core.jmap

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import java.io.BufferedInputStream
import java.io.Closeable
import java.io.InputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * The server reads a POST on a kept-alive connection and drops the connection without answering, as
 * after a crash or a network loss once the server has acted. The default OkHttp engine must not
 * send that POST again by itself; only a read-only request goes out once more.
 */
class JmapReplayTest {
    @Test
    fun aDroppedSetReachesTheServerOnce() =
        runBlocking {
            DroppingServer().use { server ->
                JmapClient(policy = JmapPolicy(allowInsecureHttp = true)).use { client ->
                    val session = client.session(server.sessionUrl, ADA)
                    val create = SetMethod(MAILBOX, "d1", create = mapOf("n" to JsonObject(emptyMap())))
                    assertFailsWith<JmapException.Unreachable> { client.request(session, ADA) { call(create) } }
                }
                assertEquals(1, server.posts.get())
            }
        }

    @Test
    fun aDroppedGetIsSentOnceMore() =
        runBlocking {
            DroppingServer().use { server ->
                JmapClient(policy = JmapPolicy(allowInsecureHttp = true)).use { client ->
                    val session = client.session(server.sessionUrl, ADA)
                    val mailboxes = client.request(session, ADA) { call(GetMethod(MAILBOX, "d1")) }
                    assertEquals(listOf(Mailbox("inbox")), mailboxes.list)
                }
                assertEquals(2, server.posts.get())
            }
        }

    /** Only what is known to read may go out twice, so an unknown method counts as a change. */
    @Test
    fun aDroppedRequestThatMayChangeStateReachesTheServerOnce() =
        runBlocking {
            listOf(
                listOf("EmailSubmission/set"),
                listOf("Email/import"),
                listOf("Email/copy"),
                listOf("Email/unknown"),
                listOf("Email/GET"),
                listOf("Mailbox/get", "Email/set"),
                listOf("Email/set", "Mailbox/get"),
            ).forEach { names ->
                DroppingServer().use { server ->
                    JmapClient(policy = JmapPolicy(allowInsecureHttp = true)).use { client ->
                        val session = client.session(server.sessionUrl, ADA)
                        assertFailsWith<JmapException.Unreachable>("$names") {
                            client.send(session, ADA) { names.forEach { call(NamedMethod(it)) } }
                        }
                    }
                    assertEquals(1, server.posts.get(), "$names")
                }
            }
        }

    @Test
    fun aCancelledGetIsNotSentAgain() =
        runBlocking {
            DroppingServer(firstPostWaits = true).use { server ->
                JmapClient(policy = JmapPolicy(allowInsecureHttp = true)).use { client ->
                    val session = client.session(server.sessionUrl, ADA)
                    val get = launch(Dispatchers.IO) { client.send(session, ADA) { call(GetMethod(MAILBOX, "d1")) } }
                    assertTrue(server.waiting.await(WAIT_SECONDS, TimeUnit.SECONDS), "The server has the request")
                    get.cancelAndJoin()
                    client.request(session, ADA) { call(GetMethod(MAILBOX, "d1")) }
                }
                assertEquals(2, server.posts.get(), "The cancelled one and the one after it")
            }
        }
}

private class NamedMethod(
    name: String,
) : JmapMethod<Unit>(name, JmapCapability.MAIL, "d1") {
    override fun arguments() = JsonObject(emptyMap())

    override fun decode(arguments: JsonObject) = Unit
}

/**
 * Serves the session and keeps connections alive; drops the first POST unanswered, or keeps it waiting
 * until it closes with [firstPostWaits], and answers the rest.
 */
private class DroppingServer(
    private val firstPostWaits: Boolean = false,
) : Closeable {
    private val listener = ServerSocket(0, BACKLOG, InetAddress.getLoopbackAddress())
    val sessionUrl = "http://127.0.0.1:${listener.localPort}/jmap/session"
    val posts = AtomicInteger()
    val waiting = CountDownLatch(1)
    private val closed = CountDownLatch(1)

    init {
        thread(isDaemon = true) {
            generateSequence { runCatching { listener.accept() }.getOrNull() }
                .forEach { socket -> thread(isDaemon = true) { socket.use(::serve) } }
        }
    }

    private fun serve(socket: Socket) {
        val input = BufferedInputStream(socket.getInputStream())
        while (true) {
            val body = input.readRequest() ?: return
            val answer = if (body.isEmpty()) ok(session(apiUrl = "/jmap/")) else apiAnswer(body)
            if (answer == null) return
            socket.getOutputStream().write(answer.toByteArray())
        }
    }

    /** Null for the first POST, so the connection closes without an answer. */
    private fun apiAnswer(body: String): String? {
        if (posts.incrementAndGet() == 1) {
            waiting.countDown()
            if (firstPostWaits) closed.await()
            return null
        }
        val method =
            if ("Mailbox/get" in body) {
                """["Mailbox/get", {"accountId": "d1", "state": "s1", "list": [{"id": "inbox"}], "notFound": []}, "c0"]"""
            } else {
                """["Mailbox/set", {"accountId": "d1", "newState": "s2", "created": {"n": {"id": "m1"}}}, "c0"]"""
            }
        return ok("""{"methodResponses": [$method], "sessionState": "s1"}""")
    }

    private fun ok(json: String): String {
        val bytes = json.toByteArray()
        return "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${bytes.size}\r\n\r\n$json"
    }

    override fun close() {
        closed.countDown()
        listener.close()
    }
}

/** The body of the next request on this connection, empty for none, or null once the client closed it. */
private fun InputStream.readRequest(): String? {
    val head = StringBuilder()
    while (!head.endsWith("\r\n\r\n")) {
        val byte = read()
        if (byte < 0) return null
        head.append(byte.toChar())
    }
    val length =
        head
            .lines()
            .firstOrNull { it.startsWith("Content-Length:", ignoreCase = true) }
            ?.substringAfter(':')
            ?.trim()
            ?.toInt() ?: 0
    return readNBytes(length).takeIf { it.size == length }?.decodeToString()
}

private const val BACKLOG = 4
private const val WAIT_SECONDS = 5L
