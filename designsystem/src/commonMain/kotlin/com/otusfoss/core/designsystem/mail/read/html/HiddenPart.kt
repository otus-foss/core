package com.otusfoss.core.designsystem.mail.read.html

/**
 * A part of a link that [tag] hides by its name, its `hidden` attribute, or its inline style. A
 * browser can show such a part all the same: another declaration or an element inside it overrides
 * the style, or a tag closes the hidden element early or counts for nothing where it stands. Rather
 * than rebuild what a browser does then, the part is [unsure] and ends.
 */
internal class HiddenPart(
    private val tag: HtmlTag,
) {
    /** The names of the elements open in this part, itself first. */
    private val open = mutableListOf(tag.name)

    /** Whether some of this part may show. */
    var unsure = tag.name !in UNSEEN && (tag.name !in HIDEABLE || overridesItself(tag))
        private set

    val ended: Boolean get() = unsure || open.isEmpty()

    private val inherited = tag.name !in UNSEEN && isInherited(tag)

    /** Passes [next], a tag after the one that opened this part. */
    fun pass(next: HtmlTag) {
        when {
            // What an unseen element holds never shows, so only its own end counts.
            tag.name in UNSEEN && next.name != tag.name -> Unit

            next.name in VOID -> unsure = next.name == "hr"

            !next.closing -> enter(next)

            open.last() == next.name -> open.removeAt(open.lastIndex)

            else -> unsure = true
        }
    }

    private fun enter(next: HtmlTag) {
        open += next.name
        val nests = next.name in INLINE || tag.name in UNSEEN
        unsure = !nests || (inherited && (next.name == "font" || "style" in next.attributes))
    }
}

/** Whether nothing inside [tag] shows, unless its [HiddenPart] is unsure. */
internal fun hides(tag: HtmlTag): Boolean =
    tag.name in UNSEEN || "hidden" in tag.attributes || declarations(tag).any { it.hides }

/** Whether the elements inside [tag] inherit what hides it, so each can show itself again. */
private fun isInherited(tag: HtmlTag): Boolean =
    "hidden" !in tag.attributes && declarations(tag).none { it.hides && it.name in HIDES_ALL_INSIDE }

/** Whether [tag] also says that it shows, or writes its style in a way that [declarations] cannot tell. */
private fun overridesItself(tag: HtmlTag): Boolean {
    val declared = declarations(tag)
    val hiding =
        declared.filter { it.hides }.map { it.name } + if ("hidden" in tag.attributes) listOf("display") else listOf()
    return declared.any { it.odd || it.name == "all" || (!it.hides && it.name in hiding) } ||
        ("font-size" in hiding && declared.any { it.name == "font" })
}

/** One declaration of an inline style, in lower case. */
private class Declaration(
    written: String,
) {
    val name = written.substringBefore(':').trim()
    private val value = written.substringAfter(':', "").substringBefore('!').trim()
    val hides = HIDING[name]?.matches(value) == true

    /** Whether it holds an escape or a comment, or part of a string or function that a `;` split. */
    val odd =
        written.any { it in "\\{[" } || "/*" in written || written.count { it == '(' } != written.count { it == ')' } ||
            "'\"".any { quote -> written.count { it == quote } % 2 == 1 }
}

private fun declarations(tag: HtmlTag): List<Declaration> =
    decodedReferences(tag.attributes["style"].orEmpty()).lowercase().split(';').map(::Declaration)

private val ZERO = Regex("""(?:0*\.0+|0+)(?:px|pt|em|rem|%)?""")

/** The properties that can hide an element, with the values that do. */
private val HIDING =
    mapOf("display" to Regex("none"), "visibility" to Regex("hidden"), "opacity" to ZERO, "font-size" to ZERO)

/** The properties that hide everything inside an element, whatever the elements inside say. */
private val HIDES_ALL_INSIDE = setOf("display", "opacity")

/** Elements whose content never shows. */
private val UNSEEN = setOf("style", "script", "title", "template", "noembed", "noframes")

/** Elements that never close one that is open around them. */
private val INLINE =
    setOf("span", "b", "i", "u", "s", "em", "strong", "small", "big", "sub", "sup", "strike", "font", "code", "tt")

/** Elements that a browser hides as it is told to. It drops the parts of a table that stand outside one. */
private val HIDEABLE = INLINE + BREAKS - TABLE_PARTS - VOID - "tr"
