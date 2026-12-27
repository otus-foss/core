package com.otusfoss.core.jmap

import kotlin.concurrent.Volatile

/**
 * Closes the connections kept from earlier requests before the next request, which then opens a new
 * one. Call it when they may be dead without a sign of it, as after the device changed network: a
 * request on one waits out its whole time limit. Requests, uploads, and downloads that are running
 * keep their connections. It returns at once, on any thread.
 *
 * On Android this covers every Ktor client on OkHttp in the process that has no pool of its own, such
 * as the avatar loader. On iOS, and with an injected engine, it does nothing.
 */
public fun JmapClient.closeIdleConnections() {
    idle.outdated = true
}

/** Whether the connections kept from earlier requests must close before the next one. */
internal class IdleConnections {
    @Volatile
    var outdated = false
}
