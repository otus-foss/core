package com.otusfoss.core.designsystem.mail.quickview.components

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.mail.attachments.components.AttachmentKind
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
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
            ScrollingFaces(FACES + MORE, Modifier.width(344.dp))
        }

    private companion object {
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
