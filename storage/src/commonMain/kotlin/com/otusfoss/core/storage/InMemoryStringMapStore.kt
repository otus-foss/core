package com.otusfoss.core.storage

/**
 * A [StringMapStore] that keeps [saved] in memory only, for previews and tests. It is open, so a
 * test's store can extend it with the store type the code under test takes.
 */
public open class InMemoryStringMapStore(
    public var saved: Map<String, String> = emptyMap(),
) : StringMapStore {
    override fun read(): Map<String, String> = saved

    override fun write(values: Map<String, String>) {
        saved = values
    }
}
