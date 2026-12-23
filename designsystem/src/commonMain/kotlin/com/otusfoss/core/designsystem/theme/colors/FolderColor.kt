package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.pow

/**
 * A color the user gives one of their folders. It tints only the folder's icon. Apps store its
 * [name] and read it back with [named]. [Default] keeps the icon's normal color.
 *
 * Each of the eight base colors has one shade for dark themes and one for light themes, picked by
 * [OtusPalette.isLight], so custom themes follow the kind of theme they were made from. Each base
 * also has [MAX_STEP] [steps], such as "Orange 2", one per folder level below the top, so a
 * subfolder can take the next step of its parent's color. Each step keeps its base's lightness and
 * is a little less vivid than the one before, so a parent folder shows the strongest version of its
 * color and each level below a calmer one.
 *
 * Every color reaches 3:1 contrast on `bgDark`, `bgRegular`, `selectedFill`, and `accentDark`.
 * The hand-tuned bases do so for every built-in theme and accent preset; a step that would fall
 * short moves away from the page until it does.
 */
@Immutable
public class FolderColor private constructor(
    private val base: Base?,
    /** 0 for a base color, 1 to [MAX_STEP] for its steps. */
    public val step: Int,
) {
    /** The name to store, such as "Orange", or "Orange.2" for its second step. */
    public val name: String =
        when {
            base == null -> DEFAULT_NAME
            step == 0 -> base.name
            else -> "${base.name}.$step"
        }

    /** The name to show, such as "Orange" or "Orange 2". */
    public val label: String = (base?.label ?: DEFAULT_NAME) + if (step == 0) "" else " ${step + 1}"

    /** The base color this one is a step of, or itself. */
    public val root: FolderColor get() = if (step == 0) this else FolderColor(base, 0)

    /** This base color's steps, nearest first; none for [Default]. */
    public val steps: List<FolderColor>
        get() = if (base == null) emptyList() else (1..MAX_STEP).map { FolderColor(base, it) }

    /** The step after this one, for a subfolder of a folder in this color; null at the last step and for [Default]. */
    public val next: FolderColor? get() = if (base == null || step == MAX_STEP) null else FolderColor(base, step + 1)

    /** The icon color in [palette], or null for [Default], which keeps the icon's own color. */
    public fun tintIn(palette: OtusPalette): Color? {
        val start = base?.let { if (palette.isLight) it.onLight else it.onDark } ?: return null
        return if (step == 0) start else stepped(start, palette)
    }

    /** The icon color in the current theme; reading it in composition follows theme changes. */
    public val tint: Color?
        get() = tintIn(OtusColors.palette)

    /** [tint], or `text2` for [Default], for a mark that must show, such as a calendar's bar. */
    public val mark: Color
        get() = tint ?: OtusColors.text2

    private fun stepped(
        start: Color,
        palette: OtusPalette,
    ): Color {
        // OKLCH, so only the chroma changes: each step is calmer, as light and as readable as its base.
        val (lightness, chroma, hue) = start.toOklch()
        val calmer = { at: Float -> oklchColor(Oklch(at, chroma * CHROMA_PER_STEP.pow(step), hue)) }
        // Less chroma can shift the luminance a little, so a step that falls short moves away from the page.
        val away = if (palette.isLight) -1f else 1f
        return (0..READABLE_STEPS)
            .map { lightness + away * it * LIGHTNESS_NUDGE }
            .firstOrNull { palette.reads(calmer(it)) }
            ?.let(calmer)
            ?: start
    }

    override fun equals(other: Any?): Boolean = other is FolderColor && other.base == base && other.step == step

    override fun hashCode(): Int = 31 * base.hashCode() + step

    override fun toString(): String = name

    private enum class Base(
        val label: String,
        val onDark: Color,
        val onLight: Color,
    ) {
        Red("Red", Color(0xFFFFB8AC), Color(0xFFE12B2B)),
        Orange("Orange", Color(0xFFFFB973), Color(0xFFC45205)),
        Yellow("Yellow", Color(0xFFF2C200), Color(0xFF996B00)),
        Green("Green", Color(0xFF68DF77), Color(0xFF1D872E)),
        Teal("Teal", Color(0xFF3CDDCD), Color(0xFF07837F)),

        // Bluer and brighter than the Otus blue accent (hue 210), so a blue folder never reads as selected.
        Blue("Blue", Color(0xFFAFC7FD), Color(0xFF3D6FE3)),
        Purple("Purple", Color(0xFFD8BAFF), Color(0xFF9258D5)),
        Pink("Pink", Color(0xFFFFB0E5), Color(0xFFD42594)),
    }

    public companion object {
        /** How many steps each base color has. */
        public const val MAX_STEP: Int = 3

        public val Default: FolderColor = FolderColor(null, 0)
        public val Red: FolderColor = FolderColor(Base.Red, 0)
        public val Orange: FolderColor = FolderColor(Base.Orange, 0)
        public val Yellow: FolderColor = FolderColor(Base.Yellow, 0)
        public val Green: FolderColor = FolderColor(Base.Green, 0)
        public val Teal: FolderColor = FolderColor(Base.Teal, 0)
        public val Blue: FolderColor = FolderColor(Base.Blue, 0)
        public val Purple: FolderColor = FolderColor(Base.Purple, 0)
        public val Pink: FolderColor = FolderColor(Base.Pink, 0)

        /** [Default], then the base colors in the order pickers list them. */
        public val entries: List<FolderColor> = listOf(Default, Red, Orange, Yellow, Green, Teal, Blue, Purple, Pink)

        /** The color stored as [name], or [Default] for null and names it does not know. */
        public fun named(name: String?): FolderColor {
            val base = Base.entries.firstOrNull { it.name == name?.substringBefore('.') } ?: return Default
            val step = if ('.' in name.orEmpty()) name?.substringAfter('.')?.toIntOrNull()?.takeIf { it >= 1 } else 0
            return if (step != null && step <= MAX_STEP) FolderColor(base, step) else Default
        }

        /**
         * The color closest in hue to [css], a hex value such as `#3d6fe3` or one of these colors'
         * names, as a calendar on a server has it; [Default] for grays and what it cannot read.
         */
        public fun nearest(css: String?): FolderColor {
            val exact = css?.let(::parseHexColor)?.toHsl()
            return when {
                exact == null -> entries.firstOrNull { it.name.equals(css, ignoreCase = true) } ?: Default
                exact.saturation < LEAST_SATURATION -> Default
                else -> closestTo(exact.hue)
            }
        }

        /** Compares the dark themes' shades, since darkening orange and yellow for light ones shifts their hue. */
        private fun closestTo(hue: Float): FolderColor =
            entries
                .mapNotNull { color -> color.base?.onDark?.let { color to hueDistance(it.toHsl().hue, hue) } }
                .minBy { (_, distance) -> distance }
                .first

        private const val DEFAULT_NAME = "Default"
        private const val CHROMA_PER_STEP = 0.8f
        private const val LIGHTNESS_NUDGE = 0.01f
        private const val READABLE_STEPS = 60
    }
}

/** Whether a folder icon in [color] stands out at 3:1 on every surface a folder row sits on. */
private fun OtusPalette.reads(color: Color): Boolean =
    listOf(bgDark, bgRegular, accentDark, selectedFill).all { contrast(color, it) >= FOLDER_CONTRAST }

private const val FOLDER_CONTRAST = 3f

/** How far apart two hues are around the color wheel, up to half a turn. */
private fun hueDistance(
    first: Float,
    second: Float,
): Float = abs(first - second).let { minOf(it, FULL_TURN - it) }

private const val FULL_TURN = 360f

/** Below this a color reads as gray, whatever its hue. */
private const val LEAST_SATURATION = 0.15f
