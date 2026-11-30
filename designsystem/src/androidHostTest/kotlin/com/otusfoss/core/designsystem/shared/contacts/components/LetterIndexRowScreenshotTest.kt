package com.otusfoss.core.designsystem.shared.contacts.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/**
 * The open [LetterIndex]: its letter rows with their counts, and the current letter on its
 * highlight showing the first names under it, on either side.
 */
@RunWith(RobolectricTestRunner::class)
class LetterIndexRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun startSide() =
        compose.screenScreenshot("letter_index_open_start", act = { open() }) { Index(LetterIndexSide.Start) }

    @Test
    fun endSide() = compose.screenScreenshot("letter_index_open_end", act = { open() }) { Index(LetterIndexSide.End) }

    private fun open() {
        compose.onNode(hasClickLabel("Show letters") and hasText("B")).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    private fun hasClickLabel(label: String): SemanticsMatcher =
        SemanticsMatcher("has click label $label") { it.config.getOrNull(SemanticsActions.OnClick)?.label == label }

    @Composable
    private fun Index(side: LetterIndexSide) =
        WithBackDispatcher {
            val state = rememberLetterIndexState()
            LetterIndex(state, side, {}, Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                    LETTERS.forEach { letter ->
                        Text(letter.letter, Modifier.letterIndexHandle(state, letter.letter, LETTERS) {})
                        letter.names.forEach { Text(it) }
                    }
                }
            }
        }

    private companion object {
        val LETTERS =
            listOf(
                IndexLetter("A", 2, listOf("Ada Lovelace", "Alan Kay")),
                IndexLetter("B", 1, listOf("Barbara Liskov")),
                IndexLetter("G", 1, listOf("Grace Hopper")),
                IndexLetter("M", 3, listOf("Mira Chen", "Margaret Knuth", "Marie Curie")),
            )
    }
}
