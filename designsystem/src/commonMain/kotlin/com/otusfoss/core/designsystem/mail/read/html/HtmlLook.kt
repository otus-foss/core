package com.otusfoss.core.designsystem.mail.read.html

import com.otusfoss.core.text.findAllWithOneMatcher

/** Whether nothing inside an element with [declared] can show, whatever the elements inside say. */
internal fun removes(declared: Map<String, Declaration>): Boolean {
    fun value(name: String) = declared[name]?.value.orEmpty()
    val clips = listOf("overflow", "overflow-y").any { value(it).substringBefore(' ') in CLIPPING }
    val positioned = value("position") in MOVING
    return value("display") == "none" ||
        NOTHING.matches(value("opacity")) ||
        NOTHING.matches(value("max-height")) ||
        (clips && NOTHING.matches(value("height"))) ||
        (positioned && (isFarOff(value("left")) || isFarOff(value("top")))) ||
        isFarOff(value("margin-left"))
}

/** What the content of an element takes from around it, and each element inside can set anew. */
internal data class Look(
    val invisible: Boolean = false,
    val tiny: Boolean = false,
    val indented: Boolean = false,
    val color: String? = null,
    val background: String = WHITE,
) {
    /** Whether text that looks like this can be read. */
    val seen: Boolean
        get() = !invisible && !tiny && !indented && (background == PICTURE || (color != background && color != CLEAR))

    /** The look inside [tag], which declares [declared]. */
    fun inside(
        tag: HtmlTag,
        declared: Map<String, Declaration>,
    ): Look {
        // A link takes the browser's link color, not the one around it.
        val around = color.takeUnless { tag.name == "a" && "href" in tag.attributes }
        return Look(
            invisible =
                when (declared["visibility"]?.value) {
                    "hidden", "collapse" -> true
                    "visible" -> false
                    else -> invisible
                },
            tiny = isTiny(fontSize(declared)),
            indented = declared["text-indent"]?.let { isFarOff(it.value) } ?: indented,
            color = declared["color"]?.let { cssColor(it.value) } ?: around,
            background = backgroundOf(declared),
        )
    }

    private fun isTiny(size: String?): Boolean =
        when {
            size == null -> tiny

            NOTHING.matches(size) -> true

            // A share of nothing is nothing.
            size.endsWith('%') || (size.endsWith("em") && !size.endsWith("rem")) || size in RELATIVE -> tiny

            else -> false
        }

    private fun backgroundOf(declared: Map<String, Declaration>): String {
        val written = listOfNotNull(declared["background"], declared["background-color"], declared["background-image"])
        if (written.any { declaration -> PICTURES.any { it in declaration.value } }) return PICTURE
        val last = written.filterNot { it.name == "background-image" }.maxByOrNull { it.weight }
        val named =
            if (last?.name == "background") {
                BACKGROUND_TOKEN.findAllWithOneMatcher(last.value).map { it.value }.firstOrNull { it !in NOT_COLORS }
            } else {
                last?.value
            }
        return named?.let(::cssColor)?.takeUnless { it == CLEAR } ?: background
    }
}

/** The size that `font-size` or the `font` shorthand gives, whichever counts. */
private fun fontSize(declared: Map<String, Declaration>): String? {
    val last = listOfNotNull(declared["font-size"], declared["font"]).maxByOrNull { it.weight }
    return if (last?.name == "font") {
        last.value.split(' ').firstNotNullOfOrNull { SHORTHAND_SIZE.find(it)?.groupValues?.get(1) }
    } else {
        last?.value
    }
}

private fun isFarOff(length: String): Boolean {
    val number = length.takeWhile { it == '-' || it == '.' || it.isDigit() }.toFloatOrNull() ?: return false
    return number <= FAR_OFF
}

/** [value] as one spelling for each color, so two can be compared, or null when it takes the one around. */
private fun cssColor(value: String): String? {
    val color = value.trim()
    val channels = RGB.matchEntire(color)?.groupValues?.get(1)
    return when {
        color in INHERITED -> null
        channels != null -> rgbColor(channels)
        else -> namedColor(color)
    }
}

/** A color written by name or in hex, with or without the `#` of an attribute such as `bgcolor`. */
private fun namedColor(color: String): String {
    val hex = color.removePrefix("#").takeIf { digits -> digits.all { it in HEX } }
    val written = color.startsWith('#') || hex?.length == LONG_HEX
    return when {
        color == "transparent" -> CLEAR
        color == "white" -> WHITE
        color == "black" -> "#000000"
        hex == null || !written -> color
        hex.length <= SHORT_HEX -> hexColor(hex.map { "$it$it" }.joinToString(""))
        else -> hexColor(hex)
    }
}

private fun hexColor(digits: String): String {
    val opacity = digits.drop(LONG_HEX)
    return when (opacity) {
        "00" -> CLEAR
        "ff" -> "#" + digits.take(LONG_HEX)
        else -> "#$digits"
    }
}

private fun rgbColor(channels: String): String? {
    val numbers =
        NUMBER
            .findAllWithOneMatcher(channels)
            .map { match ->
                val number = match.value.removeSuffix("%").toFloatOrNull() ?: 0f
                if (match.value.endsWith('%')) number * PERCENT_OF_CHANNEL else number
            }.toList()
    val colors = numbers.take(CHANNELS).map { it.toInt().coerceIn(0, BRIGHTEST) }
    return when {
        colors.size < CHANNELS -> null
        numbers.getOrNull(CHANNELS) == 0f -> CLEAR
        else -> "#" + colors.joinToString("") { it.toString(HEX_RADIX).padStart(2, '0') }
    }
}

private const val WHITE = "#ffffff"
private const val CLEAR = "clear"
private const val PICTURE = "picture"
private const val FAR_OFF = -999f
private const val PERCENT_OF_CHANNEL = 2.55f
private const val CHANNELS = 3
private const val BRIGHTEST = 255
private const val HEX_RADIX = 16
private const val SHORT_HEX = 4
private const val LONG_HEX = 6
private const val HEX = "0123456789abcdef"

private val NOTHING = Regex("""(?:0*\.0+|0+)(?:px|pt|em|rem|%)?""")
private val CLIPPING = setOf("hidden", "clip")
private val MOVING = setOf("absolute", "fixed", "relative")
private val RELATIVE = setOf("inherit", "unset", "smaller", "larger")
private val INHERITED = setOf("", "inherit", "initial", "unset", "currentcolor", "none")
private val PICTURES = listOf("url(", "gradient(")
private val RGB = Regex("""rgba?\((.*)\)""")
private val NUMBER = Regex("""\d*\.?\d+%?""")
private val BACKGROUND_TOKEN = Regex("""(?:rgba?|hsla?)\([^)]*\)|#[0-9a-f]+|[a-z-]+""")
private val NOT_COLORS =
    setOf("no-repeat", "repeat", "repeat-x", "repeat-y", "center", "top", "left", "right", "bottom", "scroll") +
        setOf("fixed", "local", "cover", "contain", "none", "border-box", "padding-box", "content-box", "auto")

/** The size in a `font` shorthand, with the line height that may follow it; a weight has no unit. */
private val SHORTHAND_SIZE = Regex("""^(0|[\d.]+(?:px|pt|em|rem|%))(?:/|$)""")
