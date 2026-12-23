package com.otusfoss.core.designsystem.shared.selection.components

/**
 * What a [ChoiceSheet] offers: every option, the [selected] one, and an optional [default], such
 * as "Use device format", which is listed first in a group of its own. Options in a row that
 * share a non-null [bundle] key, such as a color and its steps, get a group of their own.
 */
public data class ChoiceOptions<T>(
    val options: List<T>,
    val selected: T,
    val default: T? = null,
    val bundle: (T) -> Any? = { null },
) {
    /** The groups the sheet shows, in order: the default alone, then the rest. */
    internal val groups: List<List<T>>
        get() =
            if (default == null || default !in options) {
                options.bundled()
            } else {
                listOf(listOf(default)) + (options - default).bundled()
            }.filter { it.isNotEmpty() }

    /** Every option in sheet order, with its group. */
    internal val placed: List<PlacedChoice<T>>
        get() = groups.flatMapIndexed { index, group -> group.map { PlacedChoice(it, index) } }

    /** [this] split wherever the [bundle] key changes, so each bundle and each run between them is one group. */
    private fun List<T>.bundled(): List<List<T>> =
        fold(emptyList<Pair<Any?, List<T>>>()) { runs, option ->
            val key = bundle(option)
            val last = runs.lastOrNull()
            if (last != null && last.first == key) {
                runs.dropLast(1) + (key to last.second + option)
            } else {
                runs + (key to listOf(option))
            }
        }.map { it.second }
}

/** One option as a [ChoiceSheet] lays it out, with its [group]. */
internal data class PlacedChoice<T>(
    val option: T,
    val group: Int,
)
