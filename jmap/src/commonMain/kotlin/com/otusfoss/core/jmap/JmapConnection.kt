package com.otusfoss.core.jmap

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * One signed-in server. Caches the session, refetches it when a response reports a new session
 * state (RFC 8620, section 3.4), and drops it after a failure so the next request starts fresh.
 * A missing blob or an unapproved origin keeps the session, because a new one would not help.
 */
public class JmapConnection internal constructor(
    internal val client: JmapClient,
    public val sessionUrl: String,
    private val credentials: JmapCredentials,
    private val trustedOrigins: Set<String>,
) {
    public constructor(
        client: JmapClient,
        sessionUrl: String,
        auth: JmapAuth,
        trustedOrigins: Set<String> = emptySet(),
    ) : this(client, sessionUrl, FixedCredentials(auth), trustedOrigins)

    private val cache = SessionCache()

    public suspend fun session(): JmapSession = credentials.authorized(::session)

    private suspend fun session(auth: JmapAuth): JmapSession =
        cache.get { client.session(sessionUrl, auth, trustedOrigins) }

    /** One request; returns the result of the call [build] returns. */
    public suspend fun <T> request(build: JmapRequestBuilder.() -> JmapCall<T>): T {
        val builder = JmapRequestBuilder()
        val result = builder.build()
        return exchange(builder.calls)[result]
    }

    /** One request with a single call. */
    public suspend fun <T> call(method: JmapMethod<T>): T = request { call(method) }

    /** Downloads through [JmapClient.download]; [name] is the file name the server gives the blob. */
    public suspend fun download(
        accountId: String,
        blobId: String,
        mediaType: String,
        maxBytes: Long,
        name: String = DEFAULT_DOWNLOAD_NAME,
    ): JmapBlob =
        withSession { session, auth ->
            client.download(session, auth, accountId, blobId, mediaType, maxBytes, name)
        }

    public suspend fun upload(
        accountId: String,
        bytes: ByteArray,
        mediaType: String,
    ): JmapUpload = withSession { session, auth -> client.upload(session, auth, accountId, bytes, mediaType) }

    /** One request; read any call's result from the response. */
    public suspend fun send(build: JmapRequestBuilder.() -> Unit): JmapResponse =
        exchange(JmapRequestBuilder().apply(build).calls)

    private suspend fun exchange(calls: List<JmapCall<*>>): JmapResponse =
        withSession { session, auth ->
            val response = client.send(session, auth, calls)
            if (response.isOutdated(session)) cache.drop(session)
            response
        }

    internal suspend fun <T> withSession(block: suspend (JmapSession, JmapAuth) -> T): T =
        credentials.authorized { auth ->
            val session = session(auth)
            try {
                block(session, auth)
            } catch (error: JmapException) {
                // Never replay a failed mutation; refresh discovery on the caller's next attempt.
                if (error.mayMeanStaleSession()) cache.drop(session)
                throw error
            }
        }

    public suspend fun invalidate(): Unit = cache.clear()
}

/** The last session a server gave, fetched once however many requests wait for it. */
private class SessionCache {
    private val lock = Mutex()
    private var cached: JmapSession? = null

    suspend fun get(fetch: suspend () -> JmapSession): JmapSession =
        lock.withLock { cached ?: fetch().also { cached = it } }

    /** Forgets [session], but not a newer one that took its place. */
    suspend fun drop(session: JmapSession) {
        lock.withLock { if (cached === session) cached = null }
    }

    suspend fun clear() {
        lock.withLock { cached = null }
    }
}

/**
 * Whether a fresh session could change this outcome. A missing blob does not, and an origin the user
 * has not approved stays unapproved, so neither costs another session request.
 */
private fun JmapException.mayMeanStaleSession(): Boolean =
    this !is JmapException.BlobNotFound && this !is JmapException.RedirectedElsewhere
