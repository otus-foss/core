package com.otusfoss.core.jmap

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import java.io.BufferedInputStream
import java.io.Closeable
import java.io.InputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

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
}

/** Serves the session and keeps connections alive; drops the first POST unanswered and answers the rest. */
private class DroppingServer : Closeable {
    private val listener = ServerSocket(0, BACKLOG, InetAddress.getLoopbackAddress())
    val sessionUrl = "http://127.0.0.1:${listener.localPort}/jmap/session"
    val posts = AtomicInteger()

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
        if (posts.incrementAndGet() == 1) return null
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
