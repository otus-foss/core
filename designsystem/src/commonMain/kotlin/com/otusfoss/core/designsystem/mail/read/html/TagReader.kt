package com.otusfoss.core.designsystem.mail.read.html

/**
 * Reads a tag from the end of its name, at [index], to past its `>` by the states of an HTML
 * tokenizer, so a tag ends where it ends in a browser. A quote opens a value only right after the
 * `=` that follows a name: in `a=b="c>`, the value is `b="c` and the tag ends at `c>`.
 */
internal class TagReader(
    private val html: String,
    var index: Int,
) {
    val attributes = mutableMapOf<String, String>()
    var selfClosing = false
        private set

    /** Reads to past the tag's `>`, and returns false if the markup ends first. */
    fun read(): Boolean {
        var complete: Boolean? = null
        while (complete == null) {
            skip(::isHtmlSpace)
            complete =
                when (html.getOrNull(index)) {
                    null -> false

                    '>' -> true.also { index++ }

                    // A stray `/` is skipped; right before `>`, it marks the tag self-closing.
                    '/' -> null.also { selfClosing = html.getOrNull(++index) == '>' }

                    else -> if (attribute()) null else false
                }
        }
        return complete
    }

    /** Reads one attribute, whose name may start with `=`, and returns false if the markup ends first. */
    private fun attribute(): Boolean {
        val nameStart = index++
        skip { !isHtmlSpace(it) && it !in "/>=" }
        val name = asciiLowercase(html.substring(nameStart, index))
        skip(::isHtmlSpace)
        val value =
            if (html.getOrNull(index) != '=') {
                ""
            } else {
                index++
                value() ?: return false
            }
        if (name !in attributes) attributes[name] = value
        return true
    }

    /** The value after `=`: in quotes, empty before `>`, or else up to whitespace or `>`; null at the markup's end. */
    private fun value(): String? {
        skip(::isHtmlSpace)
        val start = index
        return when (val first = html.getOrNull(index)) {
            null -> {
                null
            }

            '>' -> {
                ""
            }

            '"', '\'' -> {
                val close = html.indexOf(first, start + 1)
                if (close < 0) null else html.substring(start + 1, close).also { index = close + 1 }
            }

            else -> {
                skip { !isHtmlSpace(it) && it != '>' }
                if (index < html.length) html.substring(start, index) else null
            }
        }
    }

    private fun skip(test: (Char) -> Boolean) {
        while (index < html.length && test(html[index])) index++
    }
}

/**
 * [name] with only `A` to `Z` lowercased, as a browser does. Kotlin's wider lowercasing turns the
 * Kelvin sign into `k`, so `<lin\u212A>` would read as a link that the browser does not see.
 */
internal fun asciiLowercase(name: String): String =
    CharArray(name.length) {
        name[it].let { char ->
            if (char in
                'A'..'Z'
            ) {
                char + ('a' - 'A')
            } else {
                char
            }
        }
    }.concatToString()
