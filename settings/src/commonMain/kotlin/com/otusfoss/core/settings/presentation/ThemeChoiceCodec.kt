package com.otusfoss.core.settings.presentation

import androidx.compose.ui.graphics.Color
import com.otusfoss.core.designsystem.theme.colors.AccentPreset
import com.otusfoss.core.designsystem.theme.colors.CustomTheme
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.colors.ThemeColor
import com.otusfoss.core.designsystem.theme.colors.parseHexColor
import com.otusfoss.core.designsystem.theme.colors.toHex

/**
 * Stores a choice as its built-in theme and accent, then the selected custom theme, each custom
 * theme as its number and the theme it was made from, its name with spaces escaped, its accent,
 * and each changed color, such as
 * `light #2383E2 custom=1 1:ink 1:name=Night%20ink 1:accent=#2383E2 1:page=#101011`. A `system`
 * part selects the device's colors, with the built-in theme as the fallback where it has none.
 * Older versions kept one accent for every theme in the second part; only a custom theme saved
 * without its own accent still reads it.
 */
internal fun ThemeChoice.encode(): String =
    buildList {
        add(base.name.lowercase())
        add(accent.toHex())
        if (customId != null) add("$SELECTED$customId")
        if (systemSelected) add(SYSTEM)
        customThemes.forEach { theme ->
            add("${theme.id}:${theme.base.name.lowercase()}")
            val name = theme.name
            if (name != null) add("${theme.id}:$NAME${name.escaped()}")
            add("${theme.id}:$ACCENT${theme.accent.toHex()}")
            theme.colors.forEach { (color, value) -> add("${theme.id}:${color.name.lowercase()}=${value.toHex()}") }
        }
    }.joinToString(" ")

/** Reads [encode]'s format; an unknown theme or color falls back to the default for that part. */
internal fun decodeThemeChoice(value: String): ThemeChoice {
    val parts = value.trim().split(' ')
    val default = ThemeChoice()
    val rest = parts.drop(2)
    val colors = rest.mapNotNull(::decodeColor).groupBy({ it.first }, { it.second })
    val names = rest.mapNotNull(::decodeName).toMap()
    val accents = rest.mapNotNull(::decodeAccent).toMap()
    val sharedAccent = parts.getOrNull(1)?.let(::readAccent) ?: default.accent
    val themes =
        rest.mapNotNull(::decodeTheme).map { (id, base) ->
            CustomTheme(id, base, colors[id].orEmpty().toMap(), names[id], accents[id] ?: sharedAccent)
        }
    return ThemeChoice(
        base = entryNamed<ThemeBase>(parts.first()) ?: default.base,
        customThemes = themes,
        customId = selectedThemeId(rest, themes),
        systemSelected = SYSTEM in rest,
    )
}

private fun selectedThemeId(
    parts: List<String>,
    themes: List<CustomTheme>,
): Int? =
    parts
        .firstOrNull { it.startsWith(SELECTED) }
        ?.removePrefix(SELECTED)
        ?.toIntOrNull()
        ?.takeIf { id -> themes.any { it.id == id } }

/** Reads a `1:ink` part: a custom theme and the theme it was made from. */
private fun decodeTheme(part: String): Pair<Int, ThemeBase>? {
    val id = part.substringBefore(':').toIntOrNull()
    val base = entryNamed<ThemeBase>(part.substringAfter(':', ""))
    return if (id == null || base == null) null else id to base
}

/** Reads a `1:page=#RRGGBB` part: one changed color of a custom theme. */
private fun decodeColor(part: String): Pair<Int, Pair<ThemeColor, Color>>? {
    val id = part.substringBefore(':').toIntOrNull()
    val name = part.substringAfter(':', "").substringBefore('=')
    val color = entryNamed<ThemeColor>(name)
    val value = parseHexColor(part.substringAfter('=', ""))
    return if (id == null || color == null || value == null) null else id to (color to value)
}

/** Reads a `1:name=Night%20ink` part: the name the user gave a custom theme. */
private fun decodeName(part: String): Pair<Int, String>? {
    val id = part.substringBefore(':').toIntOrNull()
    val name =
        part
            .substringAfter(':', "")
            .takeIf { it.startsWith(NAME) }
            ?.removePrefix(NAME)
            ?.unescaped()
    return if (id == null || name.isNullOrBlank()) null else id to name
}

/** Reads a `1:accent=#2383E2` part: a custom theme's accent. */
private fun decodeAccent(part: String): Pair<Int, Color>? {
    val id = part.substringBefore(':').toIntOrNull()
    val accent =
        part
            .substringAfter(':', "")
            .takeIf { it.startsWith(ACCENT) }
            ?.removePrefix(ACCENT)
            ?.let(::readAccent)
    return if (id == null || accent == null) null else id to accent
}

/** A saved accent as today's color, so an earlier Otus blue stays the preset. */
private fun readAccent(hex: String): Color? = parseHexColor(hex)?.let(AccentPreset::current)

/** Escapes `%` and spaces, which separate the parts of [encode]'s format. */
private fun String.escaped(): String = replace("%", "%25").replace(" ", "%20")

private fun String.unescaped(): String = escapes.replace(this) { if (it.value == "%20") " " else "%" }

private val escapes = Regex("%2[05]")

internal const val SELECTED = "custom="
private const val NAME = "name="
private const val ACCENT = "accent="
private const val SYSTEM = "system"
