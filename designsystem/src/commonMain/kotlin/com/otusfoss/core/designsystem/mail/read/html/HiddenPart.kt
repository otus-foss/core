package com.otusfoss.core.designsystem.mail.read.html

/**
 * A part of a link that [tag] hides by its name, its `hidden` attribute, or what is [declared] for it. A
 * browser can show such a part all the same: another declaration or an element inside it overrides
 * the style, or a tag closes the hidden element early or counts for nothing where it stands. Rather
 * than rebuild what a browser does then, the part is [unsure] and ends.
 */
internal class HiddenPart(
    private val tag: HtmlTag,
    private val declared: List<Declaration>,
) {
    /** The names of the elements open in this part, itself first. */
    private val open = mutableListOf(tag.name)

    /** Whether some of this part may show. */
    var unsure = tag.name !in NEVER_SHOWN && (tag.name !in HIDEABLE || overridesItself(tag, declared))
        private set

    val ended: Boolean get() = unsure || open.isEmpty()

    private val inherited = tag.name !in NEVER_SHOWN && isInherited(tag, declared)

    /** Passes [next], a tag after the one that opened this part. */
    fun pass(next: HtmlTag) {
        when {
            // What an unseen element holds never shows, so only its own end counts.
            tag.name in NEVER_SHOWN && next.name != tag.name -> Unit

            next.name in VOID -> unsure = next.name == "hr"

            !next.closing -> enter(next)

            open.last() == next.name -> open.removeAt(open.lastIndex)

            else -> unsure = true
        }
    }

    private fun enter(next: HtmlTag) {
        open += next.name
        val nests = next.name in INLINE || tag.name in NEVER_SHOWN
        unsure = !nests || (inherited && (next.name == "font" || "style" in next.attributes))
    }
}

/** Whether nothing inside [tag] shows, unless its [HiddenPart] is unsure. */
internal fun hides(
    tag: HtmlTag,
    declared: List<Declaration>,
): Boolean = tag.name in NEVER_SHOWN || "hidden" in tag.attributes || declared.any { it.hides }

/** Whether the elements inside [tag] inherit what hides it, so each can show itself again. */
private fun isInherited(
    tag: HtmlTag,
    declared: List<Declaration>,
): Boolean = "hidden" !in tag.attributes && declared.none { it.hides && it.name in HIDES_ALL_INSIDE }

/** Whether [tag] also says that it shows, or writes its style in a way that [declared] cannot tell. */
private fun overridesItself(
    tag: HtmlTag,
    declared: List<Declaration>,
): Boolean {
    val hiding =
        (declared.filter { it.hides }.map { it.name } + listOfNotNull("display".takeIf { "hidden" in tag.attributes }))
            .toSet()
    return declared.any { it.odd || it.name == "all" || (!it.hides && it.name in hiding) } ||
        ("font-size" in hiding && declared.any { it.name == "font" })
}

/** The properties that hide everything inside an element, whatever the elements inside say. */
private val HIDES_ALL_INSIDE = setOf("display", "opacity")

/** Elements whose content never shows. */
internal val NEVER_SHOWN = setOf("style", "script", "title", "template", "noembed", "noframes")

/** Elements that never close one that is open around them. */
private val INLINE =
    setOf("span", "b", "i", "u", "s", "em", "strong", "small", "big", "sub", "sup", "strike", "font", "code", "tt")

/** Elements that a browser hides as it is told to. It drops the parts of a table that stand outside one. */
private val HIDEABLE = INLINE + BREAKS - TABLE_PARTS - VOID - "tr"
