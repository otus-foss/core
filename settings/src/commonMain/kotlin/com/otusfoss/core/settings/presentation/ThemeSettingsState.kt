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
    override fun parse(text: String): ThemeChoice? = if (namesTheme(text)) super.parse(text) else null

    /** Every color of [choice], worked out again only when it changes. */
    public val palette: OtusPalette by derivedStateOf { value.palette }
}

/** Whether [value] starts with a theme this version knows, so [decodeThemeChoice] does not fall back for it. */
private fun namesTheme(value: String): Boolean = entryNamed<ThemeBase>(value.trim().substringBefore(' ')) != null
