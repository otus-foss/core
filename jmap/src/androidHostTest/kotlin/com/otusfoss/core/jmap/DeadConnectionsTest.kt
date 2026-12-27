package com.otusfoss.core.jmap

import okhttp3.Call
import okhttp3.Connection
import okhttp3.ConnectionPool
import okhttp3.Handshake
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Route
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals

/** When [DeadConnections] has the kernel watch a connection, and what a failed read does to the idle ones. */
class DeadConnectionsTest {
    private val pool = ConnectionPool()
    private val watched = mutableListOf<Boolean>()
    private val reads = listener(onlyReads = true)
    private val others = listener(onlyReads = false)
    private val connection = OpenConnection()
    private val call = OkHttpClient().newCall(Request.Builder().url("https://example.org/").build())

    @Test
    fun aConnectionIsWatchedOnlyWhileAReadRuns() {
        reads.connectionAcquired(call, connection)
        assertEquals(listOf(true), watched)
        reads.connectionReleased(call, connection)
        assertEquals(listOf(true, false), watched)
    }

    @Test
    fun aConnectionWithoutReadsIsNeverWatched() {
        others.connectionAcquired(call, connection)
        others.connectionReleased(call, connection)
        assertEquals(emptyList(), watched)
    }

    @Test
    fun aChangeOnTheSameConnectionEndsTheWatchUntilItIsDone() {
        reads.connectionAcquired(call, connection)
        others.connectionAcquired(call, connection)
        assertEquals(listOf(true, false), watched)
        reads.connectionAcquired(call, connection)
        reads.connectionReleased(call, connection)
        assertEquals(listOf(true, false), watched)
        others.connectionReleased(call, connection)
        assertEquals(listOf(true, false, true), watched)
        reads.connectionReleased(call, connection)
        assertEquals(listOf(true, false, true, false), watched)
    }

    @Test
    fun aReadThatStartsDuringAChangeIsNotWatched() {
        others.connectionAcquired(call, connection)
        reads.connectionAcquired(call, connection)
        reads.connectionReleased(call, connection)
        others.connectionReleased(call, connection)
        assertEquals(emptyList(), watched)
    }

    @Test
    fun aFailedReadClosesTheIdleConnections() = keepsIdleConnections(0) { reads.responseFailed(it, IOException()) }

    @Test
    fun aCancelledReadKeepsTheIdleConnections() =
        keepsIdleConnections(1) {
            it.cancel()
            reads.responseFailed(it, IOException("Canceled"))
        }

    @Test
    fun aFailedChangeKeepsTheIdleConnections() = keepsIdleConnections(1) { others.responseFailed(it, IOException()) }

    /** One idle connection is open while [fail] reports a failure of another request. */
    private fun keepsIdleConnections(
        expected: Int,
        fail: (Call) -> Unit,
    ) = ServerSocket(0, 1, InetAddress.getLoopbackAddress()).use { server ->
        thread(isDaemon = true) {
            server.accept().getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 0\r\n\r\n".toByteArray())
        }
        OkHttpClient
            .Builder()
            .connectionPool(pool)
            .build()
            .newCall(Request.Builder().url("http://127.0.0.1:${server.localPort}/").build())
            .execute()
            .close()
        assertEquals(1, pool.idleConnectionCount())
        fail(call)
        assertEquals(expected, pool.idleConnectionCount())
    }

    private fun listener(onlyReads: Boolean) = DeadConnections(onlyReads, lazyOf(pool)) { _, on -> watched += on }
}

private class OpenConnection : Connection {
    private val socket = Socket()

    override fun route(): Route = error("unused")

    override fun socket(): Socket = socket

    override fun handshake(): Handshake? = null

    override fun protocol(): Protocol = Protocol.HTTP_2
}
