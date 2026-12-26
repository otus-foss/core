package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.controls.elements.RollingWords
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * What else there is to know about a mail, a [MailWord] each, in one quiet row at the end of its [MailDock].
 * Where the words do not fit, their short labels take over and a word that yields fades out; large
 * text wraps the row instead, so nothing is cut. A word that changes rolls in place, and one that
 * leaves fades while its neighbors slide.
 */
@Composable
public fun MailWords(
    words: List<MailWord>,
    modifier: Modifier = Modifier,
) {
    val row = remember { WordRow(words) }
    val shown = row.follow(words)
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .padding(horizontal = ReadTokens.wordRowInset)
            .semantics { isTraversalGroup = true },
    ) {
        val fit = rememberWordFit(words, maxWidth)
        shown.forEach { it.fit(fit) }
        if (fit == WordFit.Wrapped) {
            FlowRow { shown.forEach { key(it.word.key) { ShownWord(it, Modifier) } } }
        } else {
            Row { shown.forEach { key(it.word.key) { ShownWord(it, yielding(it.word)) } } }
        }
    }
}

private fun RowScope.yielding(word: MailWord): Modifier =
    if (word.yields) Modifier.weight(1f, fill = false) else Modifier

@Composable
private fun ShownWord(
    entry: WordEntry,
    modifier: Modifier,
) {
    AnimatedVisibility(
        entry.visible,
        modifier,
        enter = expandHorizontally(motionTween(), Alignment.Start) + fadeIn(motionTween()),
        exit = shrinkHorizontally(motionTween(), Alignment.Start) + fadeOut(motionTween()),
        label = "Word",
    ) { Word(entry.word, entry.label) }
}

@Composable
private fun Word(
    word: MailWord,
    label: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier
                .weight(1f, fill = false)
                .then(word.click())
                .heightIn(min = ReadTokens.lineHeight)
                .padding(start = halfGap, end = if (word.end == null) halfGap else ReadTokens.wordIconGap),
            horizontalArrangement = Arrangement.spacedBy(ReadTokens.wordIconGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val color = if (word.strong) OtusColors.text1 else OtusColors.text2
            CompositionLocalProvider(LocalContentColor provides color) {
                Symbol(word.icon, size = ReadTokens.wordIconSize)
            }
            RollingWords(label, Modifier.weight(1f, fill = false).says(word), wordStyle(word))
        }
        word.end?.let { WordAction(it) }
    }
}

private fun MailWord.click(): Modifier =
    onClick?.let { Modifier.clickable(onClickLabel = onClickLabel, role = Role.Button, onClick = it) } ?: Modifier

/** Screen readers hear the word whole, also where it shows short, and hear when it changes. */
private fun Modifier.says(word: MailWord): Modifier =
    clearAndSetSemantics {
        text = AnnotatedString(word.label)
        if (word.spoken != word.label) contentDescription = word.spoken
        liveRegion = LiveRegionMode.Polite
    }

@Composable
private fun WordAction(action: UiAction) {
    Box(
        Modifier
            .padding(end = halfGap)
            .size(ReadTokens.wordActionWidth, ReadTokens.lineHeight)
            .clickable(onClickLabel = null, role = Role.Button, onClick = action.onClick)
            .semantics { contentDescription = action.label },
        contentAlignment = Alignment.Center,
    ) {
        action.symbol?.let { Symbol(it, size = ReadTokens.wordIconSize) }
    }
}

@Composable
private fun wordStyle(word: MailWord): TextStyle =
    panelTextStyle().copy(
        color = if (word.strong) OtusColors.text1 else OtusColors.text2,
        fontSize = ReadTokens.lineTextSize,
        lineHeight = ReadTokens.lineTextLineHeight,
        fontWeight = if (word.strong) FontWeight.SemiBold else FontWeight.Normal,
    )

/** How a row's words fit: with their full labels, with their short ones, or on several lines. */
private enum class WordFit { Full, Short, Wrapped }

@Composable
private fun rememberWordFit(
    words: List<MailWord>,
    room: Dp,
): WordFit {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val styles = words.map { wordStyle(it) }

    fun width(label: (MailWord) -> String): Dp =
        with(density) {
            words
                .mapIndexed { index, word ->
                    val text =
                        measurer
                            .measure(label(word), styles[index], softWrap = false)
                            .size.width
                            .toDp()
                    val least = if (word.yields) minOf(text, ReadTokens.wordYieldWidth.toDp()) else text
                    word.frame + least
                }.fold(0.dp, Dp::plus)
        }
    return when {
        width { it.label } <= room -> WordFit.Full
        width { it.short ?: it.label } <= room -> WordFit.Short
        else -> WordFit.Wrapped
    }
}

/** What a word takes besides its label. */
private val MailWord.frame: Dp
    get() {
        val icon = halfGap + ReadTokens.wordIconSize + ReadTokens.wordIconGap + halfGap
        return if (end == null) icon else icon + ReadTokens.wordIconGap + ReadTokens.wordActionWidth
    }

/** A word in the row, which stays until it has faded out, with the [label] it had. */
private class WordEntry(
    word: MailWord,
    shown: Boolean,
) {
    var word by mutableStateOf(word)
    var label by mutableStateOf(word.label)
        private set
    val visible = MutableTransitionState(shown)

    fun fit(fit: WordFit) {
        if (visible.targetState) label = word.short?.takeIf { fit == WordFit.Short } ?: word.label
    }
}

/** The words on screen: the current ones, and those still leaving, in the place they had. */
private class WordRow(
    words: List<MailWord>,
) {
    private var entries = words.map { WordEntry(it, shown = true) }

    fun follow(words: List<MailWord>): List<WordEntry> {
        val current =
            words.map { word ->
                val entry = entries.firstOrNull { it.word.key == word.key } ?: WordEntry(word, shown = false)
                entry.apply {
                    this.word = word
                    visible.targetState = true
                }
            }
        entries =
            entries.foldIndexed(current) { index, row, entry ->
                if (entry in row) return@foldIndexed row
                entry.visible.targetState = false
                val gone = entry.visible.isIdle && !entry.visible.currentState
                val place = index.coerceAtMost(row.size)
                if (gone) row else row.take(place) + entry + row.drop(place)
            }
        return entries
    }
}

/** Each word's tap area reaches into half of the gaps beside it. */
private val halfGap = ReadTokens.wordGap / 2
