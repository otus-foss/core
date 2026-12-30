package com.otusfoss.core.jmap.oauth

import com.otusfoss.core.jmap.JmapClient
import com.otusfoss.core.jmap.JmapException
import com.otusfoss.core.jmap.JmapJson
import com.otusfoss.core.jmap.jmapSending
import com.otusfoss.core.jmap.limitedText
import io.ktor.client.request.accept
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.prepareRequest
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.Parameters
import io.ktor.http.content.OutgoingContent
import io.ktor.http.content.TextContent
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull

/**
 * Requests to an authorization server. A body may hold a token, so no failure here quotes one, and
 * no request is repeated: a code or a refresh token may work only once.
 */
internal class OAuthHttp(
    private val client: JmapClient,
) {
    /** The JSON object at [url], or null when the server has none there. */
    suspend fun getJson(url: String): JsonObject? {
        val answer = send(HttpMethod.Get, url, body = null)
        return answer.json.takeIf { answer.status in SUCCESS }
    }

    suspend fun postJson(
        url: String,
        body: JsonObject,
    ): JsonObject = post(url, TextContent(body.toString(), ContentType.Application.Json))

    /** An empty object when the server accepts [form] without an answer, as it does for a revocation. */
    suspend fun postForm(
        url: String,
        form: Parameters,
    ): JsonObject = post(url, FormDataContent(form))

    private suspend fun post(
        url: String,
        body: OutgoingContent,
    ): JsonObject {
        val answer = send(HttpMethod.Post, url, body)
        if (answer.status in SUCCESS) return answer.json ?: JsonObject(emptyMap())
        val isTemporary = (answer.json?.get("temporary") as? JsonPrimitive)?.booleanOrNull == true
        throw JmapException.OAuthRefused(answer.json?.text("error"), isTemporary)
    }

    private suspend fun send(
        method: HttpMethod,
        url: String,
        body: OutgoingContent?,
    ): Answer =
        jmapSending {
            client.http
                .prepareRequest {
                    this.method = method
                    url(client.urls.parse(url))
                    accept(ContentType.Application.Json)
                    if (body != null) setBody(body)
                }.execute { Answer(it.status.value, it.limitedText(MAX_ANSWER_BYTES).jsonOrNull()) }
        }

    private class Answer(
        val status: Int,
        val json: JsonObject?,
    )

    private companion object {
        val SUCCESS = 200..299
        const val MAX_ANSWER_BYTES = 256L * 1024
    }
}

/** This text as a JSON object. The parser's own error would quote the text, so it is dropped. */
private fun String.jsonOrNull(): JsonObject? =
    try {
        JmapJson.parseToJsonElement(this) as? JsonObject
    } catch (expected: IllegalArgumentException) {
        null
    }

/** The text under [name], or null when it is missing, blank, or not text. */
internal fun JsonObject.text(name: String): String? =
    (get(name) as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull?.takeIf { it.isNotBlank() }
