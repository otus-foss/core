package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.okhttp.OkHttp
import okhttp3.ConnectionPool

/**
 * OkHttp, which by default sends a request again after its connection fails, even a POST the
 * server may already have acted on. Only [JmapClient] repeats a request, and only a read-only one.
 */
internal actual fun platformHttpClient(
    idle: IdleConnections,
    configure: HttpClientConfig<*>.() -> Unit,
): HttpClient =
    HttpClient(OkHttp) {
        engine {
            config {
                retryOnConnectionFailure(false)
                // Ktor gives every OkHttp client of the process one pool.
                addInterceptor { chain ->
                    idle.closeOutdated(chain.connectionPool)
                    chain.proceed(chain.request())
                }
            }
        }
        configure()
        engine { limitRequestsPerHost() }
    }

/**
 * Empties [pool] of idle connections once they may be dead: after [closeIdleConnections], and after
 * more than a minute without a request, when a router or server may have forgotten them without a
 * sign. It runs on the request's thread, as closing TLS writes to the network, which Android refuses
 * on the main thread. Requests that start meanwhile wait, so none takes a closing connection.
 */
private fun IdleConnections.closeOutdated(pool: ConnectionPool) =
    synchronized(this) {
        val now = System.currentTimeMillis()
        // A clock set back hides how long it was, so that counts as long.
        if (outdated || now - (lastRequest ?: now) !in 0..UNUSED_MILLIS) {
            outdated = false
            pool.evictAll()
        }
        lastRequest = now
    }

private const val UNUSED_MILLIS = 60_000
