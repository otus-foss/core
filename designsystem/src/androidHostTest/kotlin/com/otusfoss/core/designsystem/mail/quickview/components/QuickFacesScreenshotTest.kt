package com.otusfoss.core.designsystem.mail.quickview.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.mail.attachments.components.AttachmentKind
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class QuickFacesScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** People with a count badge and an unread dot, and a file face. */
    @Test
    fun fullRow() = compose.screenshot("quick_faces") { QuickFaces(FACES, Modifier.width(344.dp)) }

    /** Two faces keep a fifth of the row each and start at the left. */
    @Test
    fun fewFaces() =
        compose.screenshot("quick_faces_few") { QuickFaces(FACES.take(2), Modifier.width(344.dp), slots = 5) }

    /** More faces than fit: the row fades at its end and counts the rest. */
    @Test
    fun scrolling() =
        compose.screenshot("quick_faces_scrolling") {
            ScrollingFaces(FACES + MORE, Modifier.width(344.dp).padding(top = 8.dp))
        }

    /** A search folds its faces away as its mail scrolls. */
    @Test
    fun foldsToNothing() {
        compose.setContent { ScrollingFaces(FACES, Modifier.height(0.dp).testTag(ROW)) }
        compose.onNodeWithTag(ROW).assertHeightIsEqualTo(0.dp)
    }

    /** Seven faces in 392 px hold four whole ones, at a density where a face's width is not whole pixels. */
    @Test
    fun thePillCountsTheFacesAsTheyAreLaidOut() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1.25f)) {
                OtusTheme { ScrollingFaces((FACES + MORE).take(7), Modifier.width(313.6.dp)) }
            }
        }
        // The pill rolls its sign and its digit apart.
        compose.onNodeWithText("3", useUnmergedTree = true).assertExists()
    }

    @Test
    fun aNewSearchStartsTheRowAtItsFirstFace() {
        var search by mutableStateOf("a")
        compose.setContent {
            val faces = if (search == "a") FACES + MORE else MORE + FACES
            OtusTheme { ScrollingFaces(faces, Modifier.width(344.dp), search) }
        }
        compose.onNodeWithContentDescription("Grace Hopper").performScrollTo()
        search = "b"
        compose.onNodeWithContentDescription("Noor Haddad").assertIsDisplayed()
    }

    private companion object {
        const val ROW = "row"
        val FACES =
            listOf(
                QuickFace("Mira", "Mira Chen, 3 new", QuickFaceLook.Person(DemoPeople.mira.avatar), {}, count = 3),
                QuickFace(
                    "Tomas",
                    "Tomas Berg, unread",
                    QuickFaceLook.Person(DemoPeople.tomas.avatar),
                    {},
                    unread = true,
                ),
                QuickFace("Lena", "Lena Park", QuickFaceLook.Person(DemoPeople.lena.avatar), {}),
                QuickFace("Sam Ortiz-Delgado", "Sam Ortiz-Delgado", QuickFaceLook.Person(DemoPeople.sam.avatar), {}),
                QuickFace("Q4 plan", "Q4 plan, PDF", QuickFaceLook.File(AttachmentKind.Pdf), {}),
            )
        val MORE =
            listOf(
                QuickFace("Noor", "Noor Haddad", QuickFaceLook.Person(DemoPeople.noor.avatar), {}),
                QuickFace("Ada", "Ada Lovelace", QuickFaceLook.Person(DemoPeople.ada), {}),
                QuickFace("Grace", "Grace Hopper", QuickFaceLook.Person(DemoPeople.grace), {}),
            )
    }
}
