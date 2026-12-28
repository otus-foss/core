package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url

public class JmapBlob(
    public val bytes: ByteArray,
    public val mediaType: String,
)

internal class JmapDownloads(
    private val http: HttpClient,
    private val urls: JmapUrls,
    private val policy: JmapPolicy,
) {
    suspend fun download(
        session: JmapSession,
        auth: JmapAuth,
        accountId: String,
        blobId: String,
        mediaType: String,
        maxBytes: Long,
        name: String,
    ): JmapBlob {
        require(maxBytes > 0 && maxBytes <= policy.maxResponseBytes)
        return fetch(session, auth, accountId, blobId, mediaType, name) { response ->
            JmapBlob(response.limitedBytes(maxBytes), response.mediaType(mediaType))
        }
    }

    suspend fun stream(
        session: JmapSession,
        auth: JmapAuth,
        accountId: String,
        blobId: String,
        mediaType: String,
        name: String,
        resume: JmapResume? = null,
        receive: suspend (ByteArray) -> Unit,
    ): String {
        val rest = resume?.takeIf { it.from > 0 }
        val restType =
            rest?.let {
                fetch(session, auth, accountId, blobId, mediaType, name, rest) { response ->
                    if (response.sendRest(rest, receive)) response.mediaType(mediaType) else null
                }
            }
        return restType ?: fetch(session, auth, accountId, blobId, mediaType, name) { response ->
            response.sendWhole(resume, receive)
            response.mediaType(mediaType)
        }
    }

    /**
     * Gives [read] the blob's answer. With [rest], it asks for that part, and [read] also gets the
     * failures that asking for the whole blob may avoid.
     */
    private suspend fun <T> fetch(
        session: JmapSession,
        auth: JmapAuth,
        accountId: String,
        blobId: String,
        mediaType: String,
        name: String,
        rest: JmapResume? = null,
        read: suspend (HttpResponse) -> T,
    ): T {
        require(accountId in session.accounts)
        val target = downloadTarget(session, accountId, blobId, mediaType, name)
        return jmapSending {
            http
                .prepareGet(target) {
                    header(HttpHeaders.Authorization, auth.header())
                    header(HttpHeaders.Accept, acceptValue(mediaType))
                    blobTransfer()
                    if (rest != null) rest(rest)
                }.execute { response ->
                    if (response.status == HttpStatusCode.NotFound) throw JmapException.BlobNotFound(blobId)
                    if (rest == null || response.status in ACCESS_REFUSED) {
                        RawResponse(response.status.value, location = null, text = "").requireSuccess()
                    }
                    read(response)
                }
        }
    }

    private fun downloadTarget(
        session: JmapSession,
        accountId: String,
        blobId: String,
        mediaType: String,
        name: String,
    ): Url {
        val template = session.downloadUrl ?: throw JmapException.NotJmap("no blob download endpoint")
        // A file name comes from the message's sender, so "." or ".." falls back to the default.
        val fileName = name.takeUnless(String::isDotSegment) ?: DEFAULT_DOWNLOAD_NAME
        val values = mapOf("accountId" to accountId, "blobId" to blobId, "type" to mediaType, "name" to fileName)
        return urls.trustedTarget(session, expandUriTemplate(template, values))
    }
}

/**
 * [mediaType] without parameters when it is a plain `type/subtype` (RFC 7230 tokens), else
 * `application/octet-stream`. The type comes from the message's sender, and an HTTP engine refuses
 * a header value with control or non-ASCII characters.
 */
private fun acceptValue(mediaType: String): String =
    mediaType
        .substringBefore(';')
        .trim()
        .takeIf(MEDIA_TYPE::matches)
        ?: ContentType.Application.OctetStream.toString()

private const val TOKEN = "[A-Za-z0-9!#\$%&'*+.^_`|~-]+"

private val MEDIA_TYPE = Regex("$TOKEN/$TOKEN")

/** The media type the server sent, without parameters; [requested] when it sent none. */
private fun HttpResponse.mediaType(requested: String): String =
    headers[HttpHeaders.ContentType]?.substringBefore(';') ?: requested

/** The `{name}` for a download whose caller has no file name (RFC 8620, section 6.2). */
internal const val DEFAULT_DOWNLOAD_NAME = "download"

/** Failures that asking for a whole blob instead of its rest cannot avoid. */
private val ACCESS_REFUSED = setOf(HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden)
