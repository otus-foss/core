package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.okhttp.OkHttp
import okhttp3.ConnectionPool
import okhttp3.Interceptor
import okhttp3.Response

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
                // Ktor gives every OkHttp client of the process one pool, which only a built client tells.
                val pool = lazy { build().connectionPool }
                addInterceptor(OutdatedConnections(idle, pool))
            }
        }
        configure()
        engine { limitRequestsPerHost() }
    }

/**
 * Empties [pool] of idle connections before a request once [idle] is outdated. It runs on the
 * request's own thread, since closing a TLS connection writes to the network, which Android refuses
 * on the main thread. Requests that start meanwhile wait, so none takes a connection about to close.
 */
private class OutdatedConnections(
    private val idle: IdleConnections,
    pool: Lazy<ConnectionPool>,
) : Interceptor {
    private val pool by pool

    override fun intercept(chain: Interceptor.Chain): Response {
        synchronized(idle) {
            if (idle.outdated) {
                idle.outdated = false
                pool.evictAll()
            }
        }
        return chain.proceed(chain.request())
    }
}
