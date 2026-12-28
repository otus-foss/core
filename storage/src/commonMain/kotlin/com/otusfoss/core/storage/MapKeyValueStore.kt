package com.otusfoss.core.storage

/** A [KeyValueStore] that keeps its values as text in [map], for platforms that keep them in a file. */
public class MapKeyValueStore(
    private val map: StringMapStore,
) : KeyValueStore {
    override fun string(key: String): String? = map.read()[key]

    override fun flag(key: String): Boolean? = string(key)?.toBooleanStrictOrNull()

    override fun int(key: String): Int? = string(key)?.toIntOrNull()

    override fun edit(changes: KeyValueEditor.() -> Unit) {
        map.write(map.read() + buildMap { Editor(this).changes() })
    }

    private class Editor(
        private val changes: MutableMap<String, String>,
    ) : KeyValueEditor {
        override fun put(
            key: String,
            value: String,
        ) {
            changes[key] = value
        }

        override fun put(
            key: String,
            value: Boolean,
        ) {
            changes[key] = value.toString()
        }

        override fun put(
            key: String,
            value: Int,
        ) {
            changes[key] = value.toString()
        }
    }
}
