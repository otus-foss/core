package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.ui.graphics.Color

/** The accent colors offered before a custom one. [OtusBlue] is the default; some themes tune its shades by hand. */
public enum class AccentPreset(
    public val color: Color,
) {
    OtusBlue(Color(0xFF5A7EA4)),
    Sky(Color(0xFF1D9BF0)),
    Blue(Color(0xFF2383E2)),
    Violet(Color(0xFF7C5CC4)),
    Pink(Color(0xFFC05A8F)),
    Orange(Color(0xFFC8613A)),
    Green(Color(0xFF3F8F6B)),
    ;

    public companion object {
        /** The preset whose color is [color], or null for a custom color. */
        public fun of(color: Color): AccentPreset? = entries.firstOrNull { it.color == color }

        /** The preset nearest to [color], for places that offer only presets, such as the app icon. */
        public fun closest(color: Color): AccentPreset =
            OtusBlue.takeIf { ThemeBase.entries.any { base -> base.otusBlue?.regular == color } } ?: nearest(color)

        private fun nearest(color: Color): AccentPreset =
            entries.minBy { preset ->
                val red = preset.color.red - color.red
                val green = preset.color.green - color.green
                val blue = preset.color.blue - color.blue
                red * red + green * green + blue * blue
            }

        /** The accent a saved [color] stands for today, so an earlier Otus blue stays the preset. */
        public fun current(color: Color): Color = if (color == EARLIER_OTUS_BLUE) OtusBlue.color else color

        private val EARLIER_OTUS_BLUE = Color(0xFF4D6F92)
    }
}
