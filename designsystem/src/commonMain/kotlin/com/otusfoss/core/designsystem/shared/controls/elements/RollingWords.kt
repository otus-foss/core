package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale

/**
 * A one-line label that rolls only what changed, as [AnimatedText] does: in a number, each digit
 * that changed slides up when the number grew and down when it shrank, and a digit gained or lost
 * at the front rolls in or out while the words after it ease to their new place. A sign before a
 * number, as in "+5", stays put while its digits roll. A changed word rolls whole. Unchanged digits
 * and words stay still. A label wider than its room fades out where its text is cut, at its end.
 */
@Composable
internal fun RollingWords(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
) {
    val direction = rememberRollDirection(text)
    val words = text.split(' ')
    // The words follow the text's own direction, not the layout's, as one Text would lay them out:
    // English under a right-to-left locale still reads left to right.
    val reading = text.direction()
    Box(modifier.fadeEndWhenCut(reading).clipToBounds()) {
        CompositionLocalProvider(LocalLayoutDirection provides reading) {
            // Every word keeps its full width, so a label that does not fit runs out past its end.
            Row(Modifier.wrapContentWidth(Alignment.Start, unbounded = true)) { RollingRow(words, direction, style) }
        }
    }
}

@Composable
private fun RollingRow(
    words: List<String>,
    direction: Int,
    style: TextStyle,
) {
    words.forEachIndexed { index, word ->
        key(index) {
            val number = word.number()
            if (number != null) {
                // A number reads left to right in every language, so its digits keep their order.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row {
                        if (number.sign.isNotEmpty()) RollingCell(number.sign, direction, style)
                        // Digits line up from the end, so 12 to 15 rolls only the 5; empty places hold no width.
                        val places = number.digits.padStart(DIGIT_PLACES, ' ')
                        places.forEachIndexed { place, digit ->
                            key(places.length - place) { RollingCell(digit.toString().trim(), direction, style) }
                        }
                    }
                }
            } else {
                RollingCell(word, direction, style)
            }
        }
        if (index < words.lastIndex) Text(" ", style = style)
    }
}

/** Right to left when the first letter is Hebrew, Arabic, or another right-to-left script. */
private fun String.direction(): LayoutDirection =
    if (firstOrNull(Char::isLetter)?.isRightToLeft() == true) LayoutDirection.Rtl else LayoutDirection.Ltr

private fun Char.isRightToLeft(): Boolean =
    code in RTL_SCRIPTS_START..RTL_SCRIPTS_END || code in RTL_FORMS_START..RTL_FORMS_END

/** Hebrew, Arabic, Syriac, Thaana, NKo, Samaritan, and Mandaic, among others. */
private const val RTL_SCRIPTS_START = 0x0590
private const val RTL_SCRIPTS_END = 0x08FF

/** Hebrew and Arabic presentation forms. */
private const val RTL_FORMS_START = 0xFB1D
private const val RTL_FORMS_END = 0xFEFF

@Composable
private fun RollingCell(
    text: String,
    direction: Int,
    style: TextStyle,
) {
    val motionScale = LocalMotionScale.current
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            roll(direction, motionScale) using SizeTransform(clip = false) { _, _ -> textEnterSpec(motionScale) }
        },
        label = "Rolling text",
    ) { Text(it, style = style, maxLines = 1, softWrap = false) }
}

/** Down when [text]'s first number is lower than the last text's, up otherwise. */
@Composable
private fun rememberRollDirection(text: String): Int {
    val last = remember { LastText(text) }
    val old = last.text.firstNumber()
    val new = text.firstNumber()
    if (text != last.text) {
        last.direction = if (old != null && new != null && new < old) -1 else 1
        last.text = text
    }
    return last.direction
}

/** Not snapshot state: it only remembers the text the last composition rolled from. */
private class LastText(
    var text: String,
) {
    var direction = 1
}

private fun String.firstNumber(): Long? =
    split(' ')
        .firstNotNullOfOrNull { it.number() }
        ?.digits
        ?.toLongOrNull()

/** A word that is a number, such as "12" or "+5": its [sign] and its [digits]. */
private class WordNumber(
    val sign: String,
    val digits: String,
)

private fun String.number(): WordNumber? {
    val sign = takeWhile { it == '+' || it == '-' }
    val digits = drop(sign.length)
    return WordNumber(sign, digits).takeIf { digits.isNotEmpty() && digits.all(Char::isDigit) }
}

/** Places kept for a number's digits, so a digit gained at the front rolls in instead of popping. */
private const val DIGIT_PLACES = 6
