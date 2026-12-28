package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.preparePost
import io.ktor.client.request.setBody
import io.ktor.http.BadContentTypeFormatException
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.content.ByteArrayContent
import kotlinx.serialization.Serializable

/** A blob the server stored (RFC 8620, section 6.1). Reference it by [blobId] in later calls. */
public data class JmapUpload(
    val blobId: String,
    val type: String,
    val size: Long,
)

internal class JmapUploads(
    private val http: HttpClient,
    private val urls: JmapUrls,
    private val policy: JmapPolicy,
) {
    suspend fun upload(
        session: JmapSession,
        auth: JmapAuth,
        accountId: String,
        bytes: ByteArray,
        mediaType: String,
    ): JmapUpload {
        require(accountId in session.accounts)
        checkUploadSize(session, bytes.size)
        val target = uploadTarget(session, accountId)
        val response =
            jmapSending {
                http
                    .preparePost(target) {
                        header(HttpHeaders.Authorization, auth.header())
                        header(HttpHeaders.Accept, ContentType.Application.Json.toString())
                        setBody(ByteArrayContent(bytes, uploadType(mediaType)))
                        blobTransfer()
                    }.execute { RawResponse(it.status.value, location = null, it.limitedText(policy.maxResponseBytes)) }
            }
        // Redirects are not followed, so a moved endpoint fails here without resending the blob.
        response.requireSuccess()
        val dto = jmapDecoding { JmapJson.decodeFromString(UploadDto.serializer(), response.text) }
        return JmapUpload(dto.blobId, dto.type, dto.size)
    }

    private fun uploadTarget(
        session: JmapSession,
        accountId: String,
    ): Url {
        val template = session.uploadUrl ?: throw JmapException.NotJmap("no blob upload endpoint")
        return urls.trustedTarget(session, expandUriTemplate(template, mapOf("accountId" to accountId)))
    }
}

// The type of a mail's file is whatever its sender wrote, such as "pdf" without a slash.
private fun uploadType(mediaType: String): ContentType =
    try {
        ContentType.parse(mediaType)
    } catch (expected: BadContentTypeFormatException) {
        ContentType.Application.OctetStream
    }

/** Refuses before sending anything the server would reject for size. */
private fun checkUploadSize(
    session: JmapSession,
    size: Int,
) {
    val limit = session.maxSizeUpload ?: return
    if (size > limit) throw JmapException.UploadTooLarge(limit)
}

@Serializable
private class UploadDto(
    val blobId: String,
    val type: String = "",
    val size: Long = 0,
)
