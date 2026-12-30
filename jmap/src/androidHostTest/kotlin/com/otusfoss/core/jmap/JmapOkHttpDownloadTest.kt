package com.otusfoss.core.jmap

import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.test.runTest
import java.io.ByteArrayOutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.CountDownLatch
import java.util.zip.GZIPOutputStream
import kotlin.concurrent.thread
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Downloads through the real OkHttp engine, which checks header values more strictly than the mock engine. */
class JmapOkHttpDownloadTest {
    @Test
    fun aNonAsciiMediaTypeDownloadsAsOctetStream() =
        runTest {
            ServerSocket(0, 1, InetAddress.getLoopbackAddress()).use { listener ->
                var request = ""
                val answering =
                    thread(isDaemon = true) {
                        listener.accept().use { socket ->
                            val buffer = ByteArray(REQUEST_BYTES)
                            request = String(buffer, 0, socket.getInputStream().read(buffer))
                            socket.getOutputStream().write(RESPONSE.toByteArray())
                        }
                    }
                val origin = "http://127.0.0.1:${listener.localPort}"
                val client = JmapClient(OkHttp.create(), JmapPolicy(allowInsecureHttp = true))
                val blob = client.download(session(origin), ADA, "contacts", "b1", "image/pñg", 10)
                answering.join()
                assertContentEquals("x".toByteArray(), blob.bytes)
                assertTrue("Accept: application/octet-stream" in request, request)
            }
        }

    @Test
    fun aCompressedDownloadThatBrokeContinuesWithThePlainBytes() =
        runTest {
            val blob = Random(1).nextBytes(BLOB_BYTES)
            val zipped =
                ByteArrayOutputStream()
                    .also {
                        GZIPOutputStream(it).use { zip ->
                            zip.write(blob)
                        }
                    }.toByteArray()
            ServerSocket(0, 1, InetAddress.getLoopbackAddress()).use { listener ->
                var held = ByteArray(0)
                val received = CountDownLatch(1)
                val requests = mutableListOf<String>()
                val answering =
                    thread(isDaemon = true) {
                        // Closing sooner can drop bytes the client has not read, and then nothing is left to continue.
                        listener.answer(requests, beforeClosing = received::await) {
                            head("200 OK", zipped.size, "Content-Encoding: gzip") + zipped.copyOf(zipped.size / 2)
                        }
                        listener.answer(requests) {
                            val range = "Content-Range: bytes ${held.size}-${blob.size - 1}/${blob.size}"
                            head("206 Partial Content", blob.size - held.size, range) +
                                blob.copyOfRange(held.size, blob.size)
                        }
                    }
                val origin = "http://127.0.0.1:${listener.localPort}"
                val client = JmapClient(OkHttp.create(), JmapPolicy(allowInsecureHttp = true))
                val download =
                    suspend {
                        val resume = JmapResume(held.size.toLong(), blob.size.toLong()) { held = ByteArray(0) }
                        client.downloadStream(session(origin), ADA, "contacts", "b1", "text/plain", resume = resume) {
                            held += it
                            received.countDown()
                        }
                    }
                assertFailsWith<JmapException.Unreachable> { download() }
                val broken = held.size
                download()
                answering.join()

                assertTrue("Accept-Encoding: gzip" in requests[0], requests[0])
                assertTrue(broken > 0)
                assertTrue("Range: bytes=$broken-" in requests[1], requests[1])
                assertTrue("Accept-Encoding: identity" in requests[1], requests[1])
                assertContentEquals(blob, held)
            }
        }

    private fun ServerSocket.answer(
        requests: MutableList<String>,
        beforeClosing: () -> Unit = {},
        answer: () -> ByteArray,
    ) = accept().use { socket ->
        val buffer = ByteArray(REQUEST_BYTES)
        requests += String(buffer, 0, socket.getInputStream().read(buffer))
        socket.getOutputStream().write(answer())
        beforeClosing()
    }

    private fun head(
        status: String,
        length: Int,
        header: String,
    ) = "HTTP/1.1 $status\r\n$header\r\nContent-Length: $length\r\nConnection: close\r\n\r\n".toByteArray()

    private fun session(origin: String): JmapSession =
        JmapSession(
            "$origin/jmap/session",
            "$origin/jmap/",
            "Ada",
            setOf(JmapCapability.CORE),
            mapOf("contacts" to JmapAccount("Ada", isPersonal = true, isReadOnly = false, emptySet())),
            emptyMap(),
            "s",
            setOf(origin),
            "/download/{accountId}/{blobId}/{name}?type={type}",
        )
}

private const val BLOB_BYTES = 1_000_000

private const val REQUEST_BYTES = 4096

private const val RESPONSE =
    "HTTP/1.1 200 OK\r\nContent-Type: image/png\r\nContent-Length: 1\r\nConnection: close\r\n\r\nx"
