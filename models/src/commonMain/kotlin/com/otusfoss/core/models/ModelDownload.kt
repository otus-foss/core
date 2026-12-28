package com.otusfoss.core.models

import io.ktor.client.HttpClient
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentLength
import io.ktor.utils.io.readAvailable
import kotlinx.io.IOException

private const val SERVER_ERROR = 500
private const val PERCENT = 100

/**
 * Bounds catalogs and signatures even without a Content-Length. For a model, pass the exact
 * [expectedBytes] in the signed release. Short reads and busy servers are retryable.
 */
public suspend fun HttpClient.downloadModelFile(
    url: String,
    maxBytes: Int,
    expectedBytes: Int? = null,
    onPercent: suspend (Int) -> Unit = {},
): ByteArray {
    require(maxBytes > 0 && (expectedBytes == null || expectedBytes in 1..maxBytes))
    return prepareGet(url).execute { it.download(maxBytes, expectedBytes, onPercent) }
}

private suspend fun HttpResponse.download(
    maxBytes: Int,
    expectedBytes: Int?,
    onPercent: suspend (Int) -> Unit,
): ByteArray {
    val target = checkedSize(maxBytes, expectedBytes)
    val channel = bodyAsChannel()
    val file = ByteArray(target ?: maxBytes)
    var size = 0
    var told = 0
    while (size < file.size) {
        val read = channel.readAvailable(file, size, file.size - size)
        if (read < 0) break
        size += read
        val percent = (size.toLong() * PERCENT / file.size).toInt()
        if (percent > told && target != null) onPercent(percent)
        told = percent
    }
    if (size == 0 || (target != null && size < target)) throw IOException("Download ended after $size bytes")
    check(channel.readAvailable(ByteArray(1)) < 0) { "Download exceeds size limit" }
    return if (size == file.size) file else file.copyOf(size)
}

private fun HttpResponse.checkedSize(
    maxBytes: Int,
    expectedBytes: Int?,
): Int? {
    if (status.value >= SERVER_ERROR || status == HttpStatusCode.TooManyRequests) {
        throw IOException("Model server answered $status")
    }
    check(status == HttpStatusCode.OK) { "Model download answered $status" }
    val announced = contentLength()
    check(announced == null || announced in 0L..maxBytes.toLong()) { "Invalid model size" }
    check(expectedBytes == null || announced == null || announced == expectedBytes.toLong()) { "Wrong model size" }
    return expectedBytes ?: announced?.toInt()
}
