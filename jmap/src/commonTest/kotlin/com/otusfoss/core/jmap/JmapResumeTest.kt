package com.otusfoss.core.jmap

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class JmapResumeTest {
    private val blob = ByteArray(SIZE) { it.toByte() }
    private val ranges = mutableListOf<String?>()
    private var held = blob.copyOf(FROM)
    private var restarts = 0
    private var breaking = false

    @Test
    fun onlyTheRestIsAskedForAndUncompressed() =
        runTest {
            resume { request ->
                assertEquals("identity", request.headers[HttpHeaders.AcceptEncoding])
                rest()
            }
            assertEquals<List<String?>>(listOf("bytes=6-"), ranges)
            assertEquals(0, restarts)
            assertContentEquals(blob, held)
        }

    @Test
    fun aDownloadFromTheStartAsksForNoRange() =
        runTest {
            held = ByteArray(0)
            resume { respond(blob) }
            assertNull(ranges.single())
            assertContentEquals(blob, held)
        }

    @Test
    fun aServerThatSendsTheWholeBlobStartsItOver() =
        runTest {
            resume { respond(blob) }
            assertEquals(1, ranges.size)
            assertEquals(1, restarts)
            assertContentEquals(blob, held)
        }

    @Test
    fun anAnswerThatIsNotTheRestStartsOver() =
        runTest {
            val unusable =
                listOf<MockRequestHandleScope.() -> HttpResponseData>(
                    { respond("", HttpStatusCode.RequestedRangeNotSatisfiable, contentRange("bytes */5")) },
                    { respond("", HttpStatusCode.NotImplemented) },
                    { rest(contentRange("bytes 5-9/10")) },
                    { rest(contentRange("bytes 6-9/11")) },
                    { rest(contentRange("bytes 6-8/10")) },
                    { rest(contentRange("bytes 6-9/*")) },
                    { rest(Headers.Empty) },
                    { rest(headersOf(RANGE_OF_REST, HttpHeaders.ContentEncoding to listOf("gzip"))) },
                )
            unusable.forEach { answer ->
                ranges.clear()
                held = blob.copyOf(FROM)
                resume { if (HttpHeaders.Range in it.headers) answer() else respond(blob) }
                assertEquals<List<String?>>(listOf("bytes=6-", null), ranges)
                assertContentEquals(blob, held)
            }
        }

    @Test
    fun aRefusalOrAServerThatIsDownKeepsWhatIsThere() =
        runTest {
            assertFailsWith<JmapException.Unauthorized> { resume { respond("", HttpStatusCode.Unauthorized) } }
            assertFailsWith<JmapException.BlobNotFound> { resume { respond("", HttpStatusCode.NotFound) } }
            assertEquals(2, ranges.size)
            assertFailsWith<JmapException.RequestFailed> { resume { respond("", HttpStatusCode.ServiceUnavailable) } }
            assertEquals(0, restarts)
            assertContentEquals(blob.copyOf(FROM), held)
        }

    @Test
    fun aRestThatEndsEarlyFailsAndKeepsWhatArrived() =
        runTest {
            assertFailsWith<JmapException.Unreachable> {
                resume { respond(blob.copyOfRange(FROM, 8), HttpStatusCode.PartialContent, headersOf(RANGE_OF_REST)) }
            }
            assertContentEquals(blob.copyOf(8), held)
        }

    @Test
    fun encodedBytesAreDroppedWhenTheTransferBreaks() =
        runTest {
            held = ByteArray(0)
            breaking = true
            assertFailsWith<JmapException.Unreachable> {
                resume { respond(blob, headers = headersOf(HttpHeaders.ContentEncoding, "br")) }
            }
            assertEquals(0, held.size)
        }

    private suspend fun resume(answer: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) {
        val client =
            JmapClient(
                MockEngine { request ->
                    ranges += request.headers[HttpHeaders.Range]
                    answer(request)
                },
            )
        val session = testSession(accounts = mapOf("mail" to adaAccount()), downloadUrl = "/download/{blobId}")
        val resume = JmapResume(held.size.toLong(), SIZE.toLong()) { drop() }
        client.downloadStream(session, ADA, "mail", "b1", "image/png", resume = resume) {
            held += it
            if (breaking) throw IOException("connection reset")
        }
    }

    private fun drop() {
        if (held.isNotEmpty()) restarts++
        held = ByteArray(0)
    }

    private fun MockRequestHandleScope.rest(headers: Headers = headersOf(RANGE_OF_REST)) =
        respond(blob.copyOfRange(FROM, SIZE), HttpStatusCode.PartialContent, headers)

    private fun contentRange(value: String) = headersOf(HttpHeaders.ContentRange, value)

    private companion object {
        const val SIZE = 10
        const val FROM = 6
        val RANGE_OF_REST = HttpHeaders.ContentRange to listOf("bytes 6-9/10")
    }
}
