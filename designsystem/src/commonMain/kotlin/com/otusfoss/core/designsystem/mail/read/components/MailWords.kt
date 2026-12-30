package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.elements.RollingWords
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * What else there is to know about a mail, a [MailWord] each, at the end of its [MailDock]. The words
 * stand in cells of equal width, one line each: one across the card, two or three side by side, and four
 * two by two. Where their shortest labels do not fit, as with large text, fewer share a row. A tap or an
 * upward drag anywhere in a cell reaches its word. A word that changes rolls in place, one that leaves
 * fades, and the others slide to their new places.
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
        val grid = rememberWordGrid(words, maxWidth)
        shown.forEach { entry -> entry.place(grid.cells[entry.word.key]) }
        val height by animateDpAsState(grid.height, motionTween(), label = "Words height")
        Box(Modifier.fillMaxWidth().height(height)) {
            shown.forEach { key(it.word.key) { ShownWord(it, grid.rowHeight) } }
        }
    }
}

@Composable
private fun ShownWord(
    entry: WordEntry,
    height: Dp,
) {
    val cell = entry.cell ?: return
    val x by animateDpAsState(cell.x, motionTween(), label = "Word x")
    val y by animateDpAsState(cell.y, motionTween(), label = "Word y")
    val width by animateDpAsState(cell.width, motionTween(), label = "Word width")
    AnimatedVisibility(
        entry.visible,
        Modifier.offset(x, y).width(width),
        enter = expandHorizontally(motionTween(), Alignment.Start) + fadeIn(motionTween()),
        // Gone before its neighbors reach its place.
        exit =
            shrinkHorizontally(motionTween(MotionSpeed.Quick), Alignment.Start) +
                fadeOut(motionTween(MotionSpeed.Quick)),
        label = "Word",
    ) { Word(entry.word, cell.label, height) }
}

@Composable
private fun Word(
    word: MailWord,
    label: String,
    height: Dp,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier
                .weight(1f)
                .then(word.click())
                .pullsOpen(word.pulls)
                .height(height)
                .padding(start = wordInset, end = if (word.end == null) wordInset else ReadTokens.wordIconGap),
            horizontalArrangement = Arrangement.spacedBy(ReadTokens.wordIconGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val color = if (word.strong) OtusColors.text1 else OtusColors.text2
            CompositionLocalProvider(LocalContentColor provides color) {
                Symbol(word.icon, size = ReadTokens.wordIconSize)
            }
            RollingWords(label, Modifier.weight(1f, fill = false).says(word), wordStyle(word))
        }
        word.end?.let { WordAction(it, height) }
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
private fun WordAction(
    action: UiAction,
    height: Dp,
) {
    Box(
        Modifier
            .padding(end = wordInset)
            .size(ReadTokens.wordActionWidth, height)
            .clickable(onClickLabel = null, role = Role.Button, onClick = action.onClick)
            .semantics { contentDescription = action.label },
        contentAlignment = Alignment.Center,
    ) {
        action.symbol?.let { Symbol(it, size = ReadTokens.wordIconSize) }
    }
}

@Composable
internal fun wordStyle(word: MailWord): TextStyle =
    panelTextStyle().copy(
        color = if (word.strong) OtusColors.text1 else OtusColors.text2,
        fontSize = ReadTokens.lineTextSize,
        lineHeight = ReadTokens.lineTextLineHeight,
        fontWeight = if (word.strong) FontWeight.SemiBold else FontWeight.Normal,
    )

/** A word among the others, which stays until it has faded out, in the cell it had. */
private class WordEntry(
    word: MailWord,
    shown: Boolean,
) {
    var word by mutableStateOf(word)
    var cell by mutableStateOf<WordCell?>(null)
        private set
    val visible = MutableTransitionState(shown)

    fun place(next: WordCell?) {
        if (next != null && visible.targetState) cell = next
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
