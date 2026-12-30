package com.otusfoss.core.designsystem.shared.selection.components

/**
 * What a [ChoiceSheet] offers: every option, the [selected] one, and an optional [default], such
 * as "Use device format", which is listed first.
 */
public data class ChoiceOptions<T>(
    val options: List<T>,
    val selected: T,
    val default: T? = null,
) {
    /** Every option in the sheet's order. */
    internal val ordered: List<T>
        get() = if (default == null || default !in options) options else listOf(default) + (options - default)
}
