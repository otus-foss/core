package com.otusfoss.core.jmap

import java.io.InputStream

/** A request as the server read it; [body] is empty for none. */
internal class RawRequest(
    val path: String,
    val body: String,
)

/** The next request on this connection, or null once the client closed it. */
internal fun InputStream.readRequest(): RawRequest? {
    val head = StringBuilder()
    while (!head.endsWith("\r\n\r\n")) {
        val byte = read()
        if (byte < 0) return null
        head.append(byte.toChar())
    }
    val length =
        head
            .lines()
            .firstOrNull { it.startsWith("Content-Length:", ignoreCase = true) }
            ?.substringAfter(':')
            ?.trim()
            ?.toInt() ?: 0
    val body = readNBytes(length).takeIf { it.size == length } ?: return null
    return RawRequest(path = head.split(' ')[1], body = body.decodeToString())
}

/** A `200 OK` with [json] that keeps the connection open. */
internal fun okResponse(json: String): String {
    val bytes = json.toByteArray()
    return "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${bytes.size}\r\n\r\n$json"
}
