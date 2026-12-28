package com.otusfoss.core.jmap

import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals

/** Counts the requests of several logins that one server sees at once, through the default OkHttp engine. */
class JmapRequestsPerHostTest {
    @Test
    fun loginsOnOneServerShareTheLimit() =
        runBlocking {
            val full = CountDownLatch(MAX_REQUESTS_PER_HOST)
            val running = AtomicInteger()
            val most = AtomicInteger()
            val threads = Executors.newCachedThreadPool()
            val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
            server.executor = threads
            server.createContext("/jmap/session") { exchange ->
                val now = running.incrementAndGet()
                most.updateAndGet { maxOf(it, now) }
                full.countDown()
                full.await(WAIT_SECONDS, TimeUnit.SECONDS)
                running.decrementAndGet()
                val answer = session().toByteArray()
                exchange.sendResponseHeaders(200, answer.size.toLong())
                exchange.responseBody.use { it.write(answer) }
            }
            server.start()
            try {
                val url = "http://127.0.0.1:${server.address.port}/jmap/session"
                JmapClient(policy = JmapPolicy(allowInsecureHttp = true)).use { client ->
                    val logins = List(MAX_REQUESTS_PER_HOST + 1) { JmapAuth.Basic("login$it", "secret") }
                    logins
                        .map { JmapConnection(client, url, it) }
                        .map { launch(Dispatchers.IO) { it.session() } }
                        .joinAll()
                }
                assertEquals(MAX_REQUESTS_PER_HOST, most.get())
            } finally {
                server.stop(0)
                threads.shutdown()
            }
        }
}

private const val WAIT_SECONDS = 5L
