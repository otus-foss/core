package com.otusfoss.core.jmap

import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeSource

/**
 * One signed-in server. Caches the session, refetches it when a response reports a new session
 * state (RFC 8620, section 3.4), at most once a minute while a new one brings nothing else, and drops it after a
 * failure so the next request starts fresh. A new one would not help a missing blob, unapproved origin or 429.
 * Requests past the session's [JmapSession.maxConcurrentRequests] wait their turn, since the server
 * refuses them (section 3.6.1).
 */
public class JmapConnection internal constructor(
    internal val client: JmapClient,
    public val sessionUrl: String,
    private val credentials: JmapCredentials,
    private val trustedOrigins: Set<String>,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) {
    public constructor(
        client: JmapClient,
        sessionUrl: String,
        auth: JmapAuth,
        trustedOrigins: Set<String> = emptySet(),
    ) : this(client, sessionUrl, FixedCredentials(auth), trustedOrigins)

    private val cache = SessionCache()
    private var turns = RequestTurns(limit = null)
    private var replaced: JmapSession? = null
    private var heldUntil = timeSource.markNow()

    public suspend fun session(): JmapSession = credentials.authorized(::session)

    private suspend fun session(auth: JmapAuth): JmapSession =
        cache.get {
            val fetched = client.session(sessionUrl, auth, trustedOrigins)
            // Requests under way keep their turns while the limit stays the same.
            if (turns.limit != fetched.maxConcurrentRequests) turns = RequestTurns(fetched.maxConcurrentRequests)
            fetched
        }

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
            val response = turns.take { client.send(session, auth, calls) }
            val broughtNothing = replaced?.copy(state = session.state) == session
            if (response.isOutdated(session) && (!broughtNothing || heldUntil.hasPassedNow())) {
                replaced = session
                heldUntil = timeSource.markNow() + 1.minutes
                cache.drop(session)
            }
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

    @kotlin.concurrent.Volatile
    private var timedOut: JmapException.Unreachable? = null

    suspend fun get(fetch: suspend () -> JmapSession): JmapSession {
        val before = timedOut
        return lock.withLock {
            cached ?: try {
                // A fetch that timed out while this request waited answers it too, so waits do not add up.
                if (timedOut !== before) throw checkNotNull(timedOut)
                fetch().also { cached = it }
            } catch (error: JmapException.Unreachable) {
                // Ktor throws what cancelled a fetch, such as another server's timeout: not this one's.
                val job = kotlinx.coroutines.currentCoroutineContext()[kotlinx.coroutines.Job]
                // Not shared: a connect timeout is often a network on its way back, so each waiting request tries.
                val connecting = error.cause is io.ktor.client.network.sockets.ConnectTimeoutException
                if (job?.isCancelled != true && error.isTimeout() && !connecting) timedOut = error
                throw error
            }
        }
    }

    /** Forgets [session], but not a newer one that took its place. */
    suspend fun drop(session: JmapSession) {
        lock.withLock { if (cached === session) cached = null }
    }

    suspend fun clear() {
        lock.withLock { cached = null }
    }
}

/** Lets [limit] requests run at once, or all of them without one; the others wait in order. */
private class RequestTurns(
    val limit: Long?,
) {
    private val permits = limit?.let { Semaphore(it.coerceIn(1L, Int.MAX_VALUE.toLong()).toInt()) }

    suspend fun <T> take(request: suspend () -> T): T =
        if (permits == null) request() else permits.withPermit { request() }
}

/**
 * Whether a fresh session could change this outcome. A missing blob does not, and an origin the user
 * has not approved stays unapproved, so neither costs another session request.
 */
private fun JmapException.mayMeanStaleSession(): Boolean =
    this !is JmapException.BlobNotFound && this !is JmapException.RedirectedElsewhere &&
        (this as? JmapException.RequestFailed)?.status != HttpStatusCode.TooManyRequests.value
