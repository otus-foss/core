package com.otusfoss.core.settings.domain

/** A piece of software or data inside the app, under a [license] by its name and in its full [text]. */
public data class Software(
    val name: String,
    val license: String,
    val copyright: String?,
    val text: String,
)
