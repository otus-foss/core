package com.otusfoss.core.avatar

import com.otusfoss.core.jmap.login.InMemoryLoginStore
import com.otusfoss.core.jmap.login.JmapLogin

/** A contact source whose cards hold only photos, as [load] returns them. */
internal fun photoSource(load: suspend (AvatarRequest, Boolean) -> AvatarImage?): ContactAvatarSource =
    ContactAvatarSource { request, external -> load(request, external)?.let { ContactAvatar.Photo(it, "image/png") } }

/** The photo [this] finds for [request], or null when it finds none or only a style. */
internal suspend fun ContactAvatarSource.photoOf(
    request: AvatarRequest,
    external: Boolean,
): AvatarImage? = (avatar(request, external) as? ContactAvatar.Photo)?.image

/** An image loader that adds each URL it is asked for to [urls] and answers with [answer]. */
internal fun recordingLoader(
    urls: MutableList<String>,
    answer: (String) -> AvatarImage?,
): AvatarImageLoader =
    AvatarImageLoader { url ->
        urls += url
        answer(url)
    }

/** Ada's saved login, with the password "secret", on the test server. */
internal fun adaLogins(): InMemoryLoginStore =
    InMemoryLoginStore().apply {
        save(JmapLogin("ada", "https://mail.example.org/jmap/session", "ada@example.org", "Ada"), "secret")
    }
