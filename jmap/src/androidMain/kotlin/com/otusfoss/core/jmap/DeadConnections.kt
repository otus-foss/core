package com.otusfoss.core.jmap

import android.os.Build
import android.os.ParcelFileDescriptor
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import okhttp3.Call
import okhttp3.Connection
import okhttp3.ConnectionPool
import okhttp3.EventListener
import java.io.IOException
import java.net.Socket

/**
 * Ends a read early when the other side stopped acknowledging, as after a router forgot the
 * connection. Android's TCP stack decides that: a slow server still acknowledges, so its answer is
 * waited for as before. When a read fails, the idle connections close too, since they probably died
 * with it and the repeated read would try them one after another.
 *
 * A connection is watched only while reads alone use it. A change must not fail earlier than it
 * would otherwise, because nobody could tell whether the server acted on it.
 */
internal class DeadConnections(
    private val onlyReads: Boolean,
    pool: Lazy<ConnectionPool>,
    private val watch: (Socket, Boolean) -> Unit = ::watchAcknowledgements,
) : EventListener() {
    private val pool by pool

    override fun connectionAcquired(
        call: Call,
        connection: Connection,
    ) = count(connection, 1)

    override fun connectionReleased(
        call: Call,
        connection: Connection,
    ) = count(connection, -1)

    override fun requestFailed(
        call: Call,
        ioe: IOException,
    ) = closeIdleConnections(call)

    override fun responseFailed(
        call: Call,
        ioe: IOException,
    ) = closeIdleConnections(call)

    private fun closeIdleConnections(call: Call) {
        if (onlyReads && !call.isCanceled()) pool.evictAll()
    }

    /** Over HTTP/2 reads and changes can share a connection at the same time. */
    private fun count(
        connection: Connection,
        change: Int,
    ) = synchronized(USES) {
        val before = USES[connection] ?: Uses()
        val after = if (onlyReads) before.plus(reads = change) else before.plus(others = change)
        if (after == Uses()) USES.remove(connection) else USES[connection] = after
        if (before.watched != after.watched) watch(connection.socket(), after.watched)
    }

    private data class Uses(
        val reads: Int = 0,
        val others: Int = 0,
    ) {
        val watched get() = reads > 0 && others == 0

        fun plus(
            reads: Int = 0,
            others: Int = 0,
        ) = Uses(this.reads + reads, this.others + others)
    }

    private companion object {
        /** The requests on each connection, whichever client sent them, since the clients share one pool. */
        val USES = mutableMapOf<Connection, Uses>()
    }
}

/**
 * Has the kernel end [socket] once nothing it sent was acknowledged for [GIVE_UP_MILLIS], or stop
 * doing so. While an answer is awaited nothing is sent, so keep-alive probes ask instead. Before
 * Android 10 a [ParcelFileDescriptor] would close the socket itself, so nothing changes there.
 */
private fun watchAcknowledgements(
    socket: Socket,
    on: Boolean,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || socket.isClosed) return
    try {
        ParcelFileDescriptor.fromSocket(socket)?.use { descriptor ->
            val file = descriptor.fileDescriptor
            Os.setsockoptInt(file, OsConstants.IPPROTO_TCP, TCP_KEEPIDLE, PROBE_SECONDS)
            Os.setsockoptInt(file, OsConstants.IPPROTO_TCP, TCP_KEEPINTVL, PROBE_SECONDS)
            Os.setsockoptInt(file, OsConstants.IPPROTO_TCP, OsConstants.TCP_USER_TIMEOUT, if (on) GIVE_UP_MILLIS else 0)
            Os.setsockoptInt(file, OsConstants.SOL_SOCKET, OsConstants.SO_KEEPALIVE, if (on) 1 else 0)
        }
    } catch (expected: ErrnoException) {
        // The socket closed meanwhile. A request on it fails by itself.
    }
}

private const val GIVE_UP_MILLIS = 6_000
private const val PROBE_SECONDS = 2

/** Linux's numbers, which [OsConstants] does not name. */
private const val TCP_KEEPIDLE = 4
private const val TCP_KEEPINTVL = 5
