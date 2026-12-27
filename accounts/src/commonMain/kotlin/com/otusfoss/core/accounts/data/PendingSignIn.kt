package com.otusfoss.core.accounts.data

import com.otusfoss.core.accounts.domain.ConnectFailure
import com.otusfoss.core.accounts.domain.SignInProvider
import com.otusfoss.core.jmap.oauth.OAuthServer
import com.otusfoss.core.storage.storedName
import io.ktor.http.Parameters
import io.ktor.http.URLBuilder
import io.ktor.http.URLDecodeException
import io.ktor.http.URLParserException
import io.ktor.http.Url
import io.ktor.http.takeFrom
import kotlinx.serialization.Serializable
import kotlin.io.encoding.Base64
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** A sign-in that waits for the browser, with all it takes to check and finish it (RFC 8252). */
@Serializable
internal class PendingSignIn(
    val provider: SignInProvider,
    val server: OAuthServer,
    val clientId: String,
    val redirectUri: String,
    val trustedOrigins: Set<String>,
    val startedAtMillis: Long,
    val state: String = secret(),
    /** Proves to the token endpoint that this app started the sign-in (RFC 7636). */
    val verifier: String = secret() + secret(),
) {
    fun pageUrl(): String =
        URLBuilder()
            .takeFrom(server.authorizationEndpoint)
            .apply {
                parameters["response_type"] = "code"
                parameters["client_id"] = clientId
                parameters["redirect_uri"] = redirectUri
                parameters["state"] = state
                parameters["code_challenge"] = challengeOf(verifier)
                parameters["code_challenge_method"] = "S256"
                if (server.scopes.isNotEmpty()) parameters["scope"] = server.scopes.joinToString(" ")
                server.resource?.let { parameters["resource"] = it }
            }.buildString()

    /** The same sign-in, whose tokens may also go to [origin]. */
    fun trusting(origin: String): PendingSignIn =
        PendingSignIn(
            provider,
            server,
            clientId,
            redirectUri,
            trustedOrigins + origin,
            startedAtMillis,
            state,
            verifier,
        )

    /** Reads [redirect] as the answer to this sign-in at [now]. */
    fun answer(
        redirect: String,
        now: Instant,
    ): SignInAnswer {
        val isOurs = redirect.substringBefore('?').substringBefore('#') == redirectUri
        val query = (if (isOurs) queryOf(redirect) else null) ?: return SignInAnswer.Foreign
        val issuers = query.getAll("iss").orEmpty()
        return when {
            query.getAll("state") != listOf(state) -> SignInAnswer.Foreign
            issuers != listOf(server.issuer) && (issuers.isNotEmpty() || server.sendsIssuer) -> SignInAnswer.Foreign
            isExpired(now) -> SignInAnswer.Refused(ConnectFailure.SignInExpired)
            else -> query["error"]?.let(::refusal) ?: query["code"]?.let { SignInAnswer.Code(it) } ?: NO_ANSWER
        }
    }

    /** A clock set back also ends the wait, since the real age is unknown then. */
    fun isExpired(now: Instant): Boolean = now - Instant.fromEpochMilliseconds(startedAtMillis) !in 0.minutes..LIFETIME
}

/** What [redirect] says after its `?`; null when that is malformed, since any app can send one. */
private fun queryOf(redirect: String): Parameters? =
    try {
        Url("https://redirect.invalid/?" + redirect.substringAfter('?', "").substringBefore('#')).parameters
    } catch (expected: URLParserException) {
        null
    } catch (expected: URLDecodeException) {
        null
    } catch (expected: IllegalArgumentException) {
        null
    }

private val LIFETIME = 10.minutes
private val NO_ANSWER = SignInAnswer.Refused(ConnectFailure.ServerError)

internal sealed interface SignInAnswer {
    class Code(
        val value: String,
    ) : SignInAnswer

    class Refused(
        val reason: ConnectFailure,
    ) : SignInAnswer

    /** Made for another sign-in, or made up. The one that waits is still good. */
    data object Foreign : SignInAnswer
}

/** RFC 6749, section 4.1.2.1. */
private fun refusal(error: String): SignInAnswer.Refused =
    SignInAnswer.Refused(
        when (error) {
            "access_denied" -> ConnectFailure.SignInDenied
            "server_error", "temporarily_unavailable" -> ConnectFailure.ServerError
            else -> ConnectFailure.ClientRefused
        },
    )

/** The `S256` challenge: the digest of [verifier], as unpadded base64url. */
internal fun challengeOf(verifier: String): String =
    Base64.UrlSafe
        .withPadding(Base64.PaddingOption.ABSENT)
        .encode(storedName(verifier).hexToByteArray())

/** 122 random bits from the platform's secure source, in characters any URL allows. */
@OptIn(ExperimentalUuidApi::class)
private fun secret(): String = Uuid.random().toHexString()
