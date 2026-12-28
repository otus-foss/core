package com.otusfoss.core.models

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ModelDownloadTest {
    private val url = "https://example.org/catalog"
    private val bytes = "test".encodeToByteArray()

    @Test
    fun boundsDownloadsWithOrWithoutADeclaredSize() =
        runTest {
            val progress = mutableListOf<Int>()
            HttpClient(MockEngine { respond(bytes) }).use { http ->
                assertContentEquals(bytes, http.downloadModelFile(url, 8))
                assertContentEquals(bytes, http.downloadModelFile(url, 4, 4) { progress += it })
                assertEquals(100, progress.last())
                assertFailsWith<IllegalStateException> { http.downloadModelFile(url, 3) }
                assertFailsWith<IllegalStateException> { http.downloadModelFile(url, 8, 3) }
                assertFailsWith<IOException> { http.downloadModelFile(url, 8, 5) }
            }
        }

    @Test
    fun rejectsWrongDeclaredLengthBeforeReportingProgress() =
        runTest {
            val headers = headersOf(HttpHeaders.ContentLength, "4")
            HttpClient(MockEngine { respond(bytes, headers = headers) }).use { http ->
                assertFailsWith<IllegalStateException> { http.downloadModelFile(url, 3) }
                assertFailsWith<IllegalStateException> { http.downloadModelFile(url, 5, 5) }
            }
        }

    @Test
    fun onlyRetriesBusyServers() =
        runTest {
            HttpClient(MockEngine { respond(bytes, HttpStatusCode.TooManyRequests) }).use { http ->
                assertFailsWith<IOException> { http.downloadModelFile(url, 8) }
            }
            HttpClient(MockEngine { respond(bytes, HttpStatusCode.NotFound) }).use { http ->
                assertFailsWith<IllegalStateException> { http.downloadModelFile(url, 8) }
            }
        }
}
