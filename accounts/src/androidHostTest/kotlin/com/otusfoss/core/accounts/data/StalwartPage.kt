package com.otusfoss.core.accounts.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URI
import kotlin.test.assertEquals

/** What Stalwart's sign-in page does when a person types their password and answers its question. */
internal class StalwartPage(
    private val host: String,
    private val user: String,
    private val password: String,
) {
    /**
     * The redirect Stalwart answers the page at [url] with. It skips the question while an earlier
     * grant for the same app is alive, so a refusal needs a user without one.
     */
    fun answer(
        url: String,
        consent: Boolean,
    ): String {
        val query = url.substringAfter('?')
        val signedIn =
            post("authCode", query) {
                put("accountName", JsonPrimitive(user))
                put("accountSecret", JsonPrimitive(password))
            }
        val redirect = signedIn["location"]
        if (consent && redirect != null) return redirect.jsonPrimitive.content
        assertEquals("consentRequired", signedIn["type"]?.jsonPrimitive?.content)
        val answered =
            post("authConsent", query) {
                put("token", signedIn.getValue("token"))
                put("consent", JsonPrimitive(consent))
            }
        return answered.getValue("location").jsonPrimitive.content
    }

    private fun post(
        type: String,
        query: String,
        fields: JsonObjectBuilder.() -> Unit,
    ): JsonObject {
        val body =
            buildJsonObject {
                put("type", JsonPrimitive(type))
                put("query", JsonPrimitive(query))
                fields()
            }
        val connection = URI("https://$host/api/auth").toURL().openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        connection.outputStream.use { it.write(body.toString().encodeToByteArray()) }
        return Json.parseToJsonElement(connection.inputStream.use { it.readBytes().decodeToString() }).jsonObject
    }
}
