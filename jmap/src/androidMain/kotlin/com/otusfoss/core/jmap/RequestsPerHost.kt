package com.otusfoss.core.jmap

import io.ktor.client.engine.okhttp.OkHttpConfig
import okhttp3.Dispatcher

/**
 * The requests that run at once on one host, shared by all logins there. With OkHttp's 5, logins
 * wait for each other. Over HTTP/1.1 each running request needs its own connection, and at 12 a
 * server that takes 10 connections per address refused some.
 */
internal const val MAX_REQUESTS_PER_HOST = 8

/** Ktor builds a client for each set of time limits, so each gets its own [Dispatcher]. */
internal fun OkHttpConfig.limitRequestsPerHost() {
    config { dispatcher(Dispatcher().apply { maxRequestsPerHost = MAX_REQUESTS_PER_HOST }) }
}
