package com.otusfoss.core.settings.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.otusfoss.core.storage.StoredChoice

/**
 * One choice of a settings page, such as the theme, kept in [store] between launches. [decode]
 * reads the saved text and gives null for text it does not know, which reads as [default].
 */
public open class StoredChoiceState<T>(
    private val store: StoredChoice,
    default: T,
    private val decode: (String) -> T?,
    private val encode: (T) -> String,
) {
    public var value: T by mutableStateOf(store.read()?.let(decode) ?: default)
        private set

    /** [value] as the store keeps it, such as for a settings file. */
    public val text: String get() = encode(value)

    /** The choice that [text] stands for, or null for text this version does not know. */
    public open fun parse(text: String): T? = decode(text)

    /** Saves [value] first, so a choice the store refuses never shows as made. */
    public fun select(value: T) {
        store.write(encode(value))
        this.value = value
    }
}
