package com.otusfoss.core.avatar

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.contentOrNull

/**
 * An avatar the user built in Otus instead of a photo: a color and what sits on it. [color] is the
 * [AvatarColor.id] of a preset, such as `Blue`, or a custom `#RRGGBB`. The names in [mark] are keys
 * each app maps to its own symbols, so this type holds no UI values.
 */
public data class AvatarStyle(
    val color: String,
    val mark: AvatarMark,
)

/**
 * The preset colors of an [AvatarStyle]. A card stores the [id], which never changes, so the colors
 * of saved avatars do not follow renames in the design system. The ids are the capitalized names
 * older builds wrote and still read, such as `Blue`.
 */
public enum class AvatarColor(
    public val id: String,
) {
    Red("Red"),
    Orange("Orange"),
    Yellow("Yellow"),
    Green("Green"),
    Teal("Teal"),
    Blue("Blue"),
    Purple("Purple"),
    Pink("Pink"),
    ;

    public companion object {
        /** The preset [stored] names, in any case, or null for a custom color. */
        public fun of(stored: String): AvatarColor? = entries.firstOrNull { it.id.equals(stored, ignoreCase = true) }
    }
}

/** What an [AvatarStyle] draws on its color. */
public sealed interface AvatarMark {
    /** Up to [MAX_AVATAR_LETTERS] letters, such as initials. */
    public data class Letters(
        val text: String,
    ) : AvatarMark

    public data class Icon(
        val name: String,
    ) : AvatarMark

    /**
     * The website icon of the address's domain instead of a mark; the color is the fallback while
     * there is none. With [AvatarOptions.styleIcons] it shows even with website icons off, because
     * the user chose it for their own address.
     */
    public data object Website : AvatarMark
}

public const val MAX_AVATAR_LETTERS: Int = 3

/**
 * The vCard property that holds an [AvatarStyle] on a contact card, as an RFC 6350 extension
 * property. JSContact carries it in `vCard.properties` (RFC 9555, section 2.15), the form a server
 * that stores vCards, such as Stalwart, keeps; Stalwart rejects unknown top-level card properties.
 * Other contact apps keep the property but ignore it.
 */
internal const val AVATAR_STYLE_PROPERTY: String = "x-otus-avatar"

/** The style in the `vCard` value of a card, or null when it holds none Otus can read. */
internal fun avatarStyleIn(vCard: JsonElement?): AvatarStyle? =
    vCard
        .avatarProperties()
        .firstOrNull { it.isAvatarStyle() }
        ?.getOrNull(VALUE_INDEX)
        ?.let { (it as? JsonPrimitive)?.contentOrNull }
        ?.let(::decodedAvatarStyle)

/**
 * The `vCard.properties` of a card after setting [style] in [vCard], keeping its other properties.
 * A null [style] removes it.
 */
internal fun avatarPropertiesWith(
    vCard: JsonElement?,
    style: AvatarStyle?,
): JsonArray {
    val kept = vCard.avatarProperties().filterNot { it.isAvatarStyle() }
    if (style == null) return JsonArray(kept)
    // A jCard property: its name, no parameters, its value type, and its value.
    val property =
        buildJsonArray {
            add(JsonPrimitive(AVATAR_STYLE_PROPERTY))
            add(JsonObject(emptyMap()))
            add(JsonPrimitive("text"))
            add(JsonPrimitive(style.encoded()))
        }
    return JsonArray(kept + listOf(property))
}

/** Whether the `vCard` value of a card holds a style. */
internal fun hasAvatarStyle(vCard: JsonElement?): Boolean = vCard.avatarProperties().any { it.isAvatarStyle() }

private fun JsonElement?.avatarProperties(): List<JsonArray> =
    ((this as? JsonObject)?.get(VCARD_PROPERTIES) as? JsonArray).orEmpty().filterIsInstance<JsonArray>()

private fun JsonArray.isAvatarStyle(): Boolean =
    (firstOrNull() as? JsonPrimitive)?.contentOrNull.equals(AVATAR_STYLE_PROPERTY, ignoreCase = true)

private const val VALUE_INDEX = 3

/**
 * Letters keep their case but lose spaces, and stop at [MAX_AVATAR_LETTERS]. A letter keeps its accents,
 * and one that takes two UTF-16 units stays whole.
 */
public fun avatarLetters(text: String): String {
    val kept = text.filterNot(Char::isWhitespace)
    val starts = kept.indices.filter { !kept[it].isLowSurrogate() && kept[it].category !in COMBINING_MARKS }
    return kept.take(starts.getOrElse(MAX_AVATAR_LETTERS) { kept.length })
}

private val COMBINING_MARKS =
    setOf(CharCategory.NON_SPACING_MARK, CharCategory.COMBINING_SPACING_MARK, CharCategory.ENCLOSING_MARK)

internal fun AvatarStyle.encoded(): String = StyleJson.encodeToString(AvatarStyleDto.serializer(), toDto())

internal fun decodedAvatarStyle(text: String): AvatarStyle? =
    runCatching { StyleJson.decodeFromString(AvatarStyleDto.serializer(), text) }.getOrNull()?.toStyle()

@Serializable
private data class AvatarStyleDto(
    val color: String,
    val letters: String? = null,
    val icon: String? = null,
    val website: Boolean? = null,
)

private fun AvatarStyle.toDto(): AvatarStyleDto =
    when (mark) {
        is AvatarMark.Letters -> AvatarStyleDto(color, letters = mark.text)
        is AvatarMark.Icon -> AvatarStyleDto(color, icon = mark.name)
        AvatarMark.Website -> AvatarStyleDto(color, website = true)
    }

private fun AvatarStyleDto.toStyle(): AvatarStyle? {
    val mark =
        when {
            website == true -> AvatarMark.Website
            letters != null -> avatarLetters(letters).takeIf { it.isNotEmpty() }?.let(AvatarMark::Letters)
            icon != null -> AvatarMark.Icon(icon)
            else -> null
        }
    return mark?.takeIf { color.isNotBlank() }?.let { AvatarStyle(AvatarColor.of(color)?.id ?: color, it) }
}

private val StyleJson = Json { ignoreUnknownKeys = true }
