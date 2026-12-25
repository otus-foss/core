package com.otusfoss.core.settings.domain

/**
 * Someone who contributed to Otus, by their GitHub [login], with their [contributions] to all of its
 * repositories. [picture] is the address of their avatar, or null without one.
 */
public data class Contributor(
    val login: String,
    val contributions: Int,
    val picture: String?,
)

/** The page of this contributor on GitHub. */
public val Contributor.profile: String get() = "https://github.com/$login"
