package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.otusfoss.core.designsystem.theme.colors.OtusColors

/** How a [RuleSegment] reads. */
public enum class RuleSegmentStyle {
    /** How the rule matches, such as "starts with", "over", or "isn't", in `text2`. */
    Dim,

    /** What the rule matches, such as an address or a quoted subject, in `text1`. */
    Bright,

    /** A wildcard, such as the `*` in a pattern, in `accentLight`. */
    Accent,
}

/** One run of a rule's value, drawn as written; include the spaces between runs in [text]. */
public data class RuleSegment(
    val text: String,
    val style: RuleSegmentStyle = RuleSegmentStyle.Bright,
)

/** The value of one rule condition, such as dim "starts with " then bright "\"[Acme]\"". */
public data class RuleChipValue(
    val segments: List<RuleSegment>,
) {
    /** The whole value as plain text, as screen readers hear it. */
    val text: String get() = segments.joinToString("") { it.text }
}

/** One condition or action of a rule: its [label], such as "From" or "Subject", and its [value]. */
public data class RuleChipLine(
    val label: String,
    val value: RuleChipValue,
) {
    /** The whole line as plain text, such as "Subject contains receipt". */
    val text: String get() = listOf(label, value.text).filter { it.isNotEmpty() }.joinToString(" ")
}

/** The line as one text: its label and dim words in `text2`, the rest in its style's color. A label alone is bright. */
@Composable
internal fun RuleChipLine.sentence(): AnnotatedString {
    val value = value.annotated()
    val labelColor = if (value.isEmpty()) OtusColors.text1 else OtusColors.text2
    return buildAnnotatedString {
        withStyle(SpanStyle(color = labelColor)) { append(label) }
        if (value.isNotEmpty()) append(" ")
        append(value)
    }
}

/** The segments as one text, each in its style's color. */
@Composable
internal fun RuleChipValue.annotated(): AnnotatedString {
    val dim = OtusColors.text2
    val bright = OtusColors.text1
    val accent = OtusColors.accentLight
    return buildAnnotatedString {
        segments.forEach { segment ->
            val color =
                when (segment.style) {
                    RuleSegmentStyle.Dim -> dim
                    RuleSegmentStyle.Bright -> bright
                    RuleSegmentStyle.Accent -> accent
                }
            withStyle(SpanStyle(color = color)) { append(segment.text) }
        }
    }
}
