package com.otusfoss.core.jmap

/**
 * Streams a blob as [JmapClient.download] does, but without a size limit: each piece of up to
 * 64 KiB goes to [receive] as it arrives, so a caller can write a large file to disk without
 * holding it in memory. It makes the same https and trusted-origin checks and throws
 * [JmapException.BlobNotFound] for a 404. Returns the media type the server sent. An exception
 * from [receive], or cancelling the caller's coroutine, ends the transfer; the caller bounds what
 * it accepts. With [resume], an earlier transfer that broke off continues.
 */
internal suspend fun JmapClient.downloadStream(
    session: JmapSession,
    auth: JmapAuth,
    accountId: String,
    blobId: String,
    mediaType: String,
    name: String = DEFAULT_DOWNLOAD_NAME,
    resume: JmapResume? = null,
    receive: suspend (ByteArray) -> Unit,
): String = JmapDownloads(http, urls, policy).stream(session, auth, accountId, blobId, mediaType, name, resume, receive)

/**
 * Streams through [JmapClient.downloadStream] with this connection's session and credentials;
 * [receive] gets each piece as it arrives, and [resume] continues an earlier transfer. A failure
 * drops the session as [JmapConnection.download] does.
 */
public suspend fun JmapConnection.downloadStream(
    accountId: String,
    blobId: String,
    mediaType: String,
    name: String = DEFAULT_DOWNLOAD_NAME,
    resume: JmapResume? = null,
    receive: suspend (ByteArray) -> Unit,
): String =
    withSession {
        session,
        auth,
        ->
        client.downloadStream(session, auth, accountId, blobId, mediaType, name, resume, receive)
    }
