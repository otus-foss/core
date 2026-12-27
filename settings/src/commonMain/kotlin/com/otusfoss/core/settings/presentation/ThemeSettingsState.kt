package com.otusfoss.core.settings.presentation

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.SystemTheme
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.storage.StoredChoice

/**
 * The user's theme and accent. Pass [palette] to `OtusTheme` so every screen follows it; the
 * theme page calls [select]. [system] holds the device's own colors, such as Android's Material
 * You colors, where it has them; they are never stored, so pass the current ones each launch.
 */
public class ThemeSettingsState(
    store: StoredChoice,
    system: SystemTheme? = null,
) : StoredChoiceState<ThemeChoice>(
        store,
        ThemeChoice(system = system),
        { decodeThemeChoice(it).copy(system = system) },
        { it.encode() },
    ) {
    public val choice: ThemeChoice get() = value

    /** Stored text of an unknown theme still opens with its custom themes; from elsewhere it is refused. */
    override fun parse(text: String): ThemeChoice? = if (namesKnownThemes(text)) super.parse(text) else null

    /** Every color of [choice], worked out again only when it changes. */
    public val palette: OtusPalette by derivedStateOf { value.palette }
}

/**
 * Whether this version knows both the built-in theme [value] starts with and the custom theme it selects,
 * so [decodeThemeChoice] falls back for neither.
 */
private fun namesKnownThemes(value: String): Boolean {
    val parts = value.trim().split(' ')
    if (entryNamed<ThemeBase>(parts.first()) == null) return false
    return parts.none { it.startsWith(SELECTED) } || decodeThemeChoice(value).customId != null
}
