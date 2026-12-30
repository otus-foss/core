package com.otusfoss.core.jmap

import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.utils.io.readAvailable
import kotlinx.io.EOFException

/**
 * A blob of [size] bytes whose first [from] bytes the caller already has. Only the rest is asked
 * for (RFC 9110, section 14). [restart] runs when the caller must drop what it has, because the
 * server sends the whole blob or sent bytes a later try cannot continue.
 */
public class JmapResume(
    public val from: Long,
    public val size: Long,
    public val restart: suspend () -> Unit,
)

/** Asks for the rest without compression, which would give the byte positions another meaning. */
internal fun HttpRequestBuilder.rest(resume: JmapResume) {
    header(HttpHeaders.Range, "bytes=${resume.from}-")
    header(HttpHeaders.AcceptEncoding, IDENTITY)
}

/**
 * Sends the bytes of this answer to a [rest] request to [receive]. False when it is neither exactly
 * the rest nor the whole blob, such as a 416, so the blob has to be asked for again.
 */
internal suspend fun HttpResponse.sendRest(
    resume: JmapResume,
    receive: suspend (ByteArray) -> Unit,
): Boolean {
    when {
        isRestOf(resume) -> sendExactly(resume.size - resume.from, receive)
        status.isSuccess() && status != HttpStatusCode.PartialContent -> sendWhole(resume, receive)
        else -> return false
    }
    return true
}

/**
 * Sends the whole blob to [receive], after dropping what the caller had. Bytes that are still
 * encoded are dropped again when the transfer breaks, since a range counts the plain ones.
 */
internal suspend fun HttpResponse.sendWhole(
    resume: JmapResume?,
    receive: suspend (ByteArray) -> Unit,
) {
    resume?.restart()
    var whole = false
    try {
        sendPieces(receive)
        whole = true
    } finally {
        if (!whole && isEncoded()) resume?.restart()
    }
}

private fun HttpResponse.isRestOf(resume: JmapResume): Boolean =
    status == HttpStatusCode.PartialContent &&
        !isEncoded() &&
        headers[HttpHeaders.ContentRange]?.trim() == "bytes ${resume.from}-${resume.size - 1}/${resume.size}"

private fun HttpResponse.isEncoded(): Boolean = (headers[HttpHeaders.ContentEncoding] ?: IDENTITY) != IDENTITY

/** Sends the body, which breaks off when it ends before [bytes], as a closed connection can end it. */
private suspend fun HttpResponse.sendExactly(
    bytes: Long,
    receive: suspend (ByteArray) -> Unit,
) {
    var sent = 0L
    sendPieces { piece ->
        receive(piece)
        sent += piece.size
    }
    if (sent < bytes) throw EOFException("The rest of the blob ended after $sent of $bytes bytes")
}

private suspend fun HttpResponse.sendPieces(receive: suspend (ByteArray) -> Unit) {
    val body = bodyAsChannel()
    val buffer = ByteArray(STREAM_CHUNK_BYTES)
    while (true) {
        val read = body.readAvailable(buffer)
        if (read < 0) break
        if (read > 0) receive(buffer.copyOf(read))
    }
    // Ktor can report a connection that broke as the end of the body, and keeps the reason here.
    body.closedCause?.let { throw it }
}

private const val IDENTITY = "identity"

/** The most bytes one streamed piece holds. */
private const val STREAM_CHUNK_BYTES = 64 * 1024
