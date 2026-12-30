package com.otusfoss.core.settings.domain

/** Where the people who contributed to Otus come from. */
public interface ContributorSource {
    /** Everyone, from the most contributions to the fewest and then by login; null when it can't be read. */
    public suspend fun contributors(): List<Contributor>?

    /** The encoded picture of [contributor], [size] pixels wide, or null without one. */
    public suspend fun picture(
        contributor: Contributor,
        size: Int,
    ): ByteArray?
}
