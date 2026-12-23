package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextOverflow
import com.otusfoss.core.designsystem.shared.rows.components.RowDensity
import com.otusfoss.core.designsystem.shared.selection.components.PersonPickRow
import com.otusfoss.core.designsystem.shared.selection.components.PickMark
import com.otusfoss.core.designsystem.shared.selection.components.PickRow
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

private const val PILL = "Alexandra Rossi-Baumgartner of the print studio"
private const val ROW = "Bartholomew Baum-Oberholzer of the west gallery"
private const val ROW_ADDRESS = "bartholomew.baum-oberholzer@exhibitions.studio.test"
private const val CHOICE = "Maximiliane König-Weissenbach of the catalogue desk"
private const val CHOICE_DETAIL = "Looks after the loans, the fairs and the printed proofs"
private const val PERSON = "Nikolaus Rossi-Oberholzer of the framing workshop"
private const val PERSON_ADDRESS = "nikolaus.rossi-oberholzer@workshop.studio.test"

/** A person's name and address come from them or a server, and can be longer than any line. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w240dp-h892dp-mdpi")
class LongPeopleNamesTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun whatDoesNotFitFadesAndIsNeverEllipsized() {
        compose.setContent { OtusTheme { People() } }

        listOf(PILL, ROW, ROW_ADDRESS, CHOICE, CHOICE_DETAIL, PERSON, PERSON_ADDRESS).forEach(::assertFades)
    }

    @Composable
    private fun People() =
        Column {
            val avatar = ChipAvatar("AR", colorIndex = 0)
            PersonPill(PILL, avatar, PersonPillSize.Regular)
            PersonRow(ROW, ROW_ADDRESS, onClick = {}) {}
            PickRow(CHOICE, CHOICE_DETAIL, PickMark(selected = false), onClick = {}, density = RowDensity.Compact)
            PersonPickRow(PERSON, PERSON_ADDRESS, PickMark(selected = false), onClick = {}) {}
        }

    private fun assertFades(text: String) {
        val layouts = mutableListOf<TextLayoutResult>()
        compose
            .onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertTrue(layouts.single().hasVisualOverflow, "$text fits")
        // Asked of the input: the layout the semantics rebuild does not always show an ellipsis.
        assertNotEquals(TextOverflow.Ellipsis, layouts.single().layoutInput.overflow, text)
    }
}
