package com.otusfoss.core.storage

/** A map of strings kept on the device, read whole and replaced whole on each write. */
public interface StringMapStore {
    public fun read(): Map<String, String>

    public fun write(values: Map<String, String>)

    /**
     * Like [write], but returns whether [values] reached the store, such as false when the device's
     * storage is full. A [write] that fails may go unnoticed.
     */
    public fun commit(values: Map<String, String>): Boolean = runCatching { write(values) }.isSuccess
}
