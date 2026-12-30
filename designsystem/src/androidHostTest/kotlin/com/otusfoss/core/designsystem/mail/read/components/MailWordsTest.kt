package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.width
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_attach_file
import com.otusfoss.core.designsystem.resources.symbol_download
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.resources.symbol_forum
import com.otusfoss.core.designsystem.resources.symbol_hide_image
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import org.jetbrains.compose.resources.DrawableResource
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class MailWordsTest {
    @get:Rule
    val compose = createComposeRule()

    private val taps = mutableListOf<String>()

    private val files = word("files", Res.drawable.symbol_attach_file, "3 files", strong = true)
    private val messages = word("messages", Res.drawable.symbol_forum, "6 messages", short = "6")
    private val invite =
        MailWord("invite", Res.drawable.symbol_event, "6 Jan, 14:00 · Accepted", shorter = listOf("Accepted")) {}
    private val images = word("images", Res.drawable.symbol_hide_image, "Show images")
    private val longFile =
        MailWord(
            "files",
            Res.drawable.symbol_attach_file,
            "Offer-stand-B12-with-all-options-and-prices.pdf",
            strong = true,
            yields = true,
            end = UiAction("Save", Res.drawable.symbol_download) { taps += "save" },
            onClick = { taps += "open" },
        )

    private fun word(
        key: String,
        icon: DrawableResource,
        label: String,
        strong: Boolean = false,
        short: String? = null,
    ) = MailWord(key, icon, label, strong, listOfNotNull(short)) { taps += key }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun rows() = compose.screenshot("mail_words") { Rows() }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun rowsLight() = compose.screenshot("mail_words_light", palette = ThemeChoice(ThemeBase.Light).palette) { Rows() }

    @Test
    @Config(qualifiers = "w320dp-h800dp-xhdpi")
    fun aNarrowScreenKeepsOnlyTheNumberOfMessages() {
        compose.screenshot("mail_words_narrow") { MailWords(listOf(files, messages, images)) }
        // It still reads whole to a screen reader.
        compose
            .onNodeWithText(
                "6 messages",
            ).assertHeightIsAtLeast(Sizes.touchTarget)
            .assertWidthIsAtLeast(Sizes.touchTarget)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun largeTextWrapsAndCutsNothing() {
        compose.screenshot("mail_words_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 1.5f)) {
                MailWords(listOf(files, messages, invite, images))
            }
        }
        assertTrue(top("Show images") > top("3 files"), "the last word is on the first line")
    }

    @Test
    fun aLongNameFadesAndItsArrowStays() {
        compose.screenshot("mail_words_long_name") { MailWords(listOf(longFile, messages)) }
        compose.onNodeWithContentDescription("Save").performClick()
        compose.onNodeWithText(longFile.label).performClick()
        compose.onNodeWithText("6 messages").performClick()
        assertEquals(listOf("save", "open", "messages"), taps)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun aWordThatLeavesFadesWhileItsNeighborsSlide() {
        var words by mutableStateOf(listOf(files, messages, images))
        compose.setContent { MailWords(words) }
        val before = left("Show images")
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { words = listOf(files, images) }
        compose.waitForIdle()
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeBy(MIDWAY_MILLIS)
        val midway = left("Show images")
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        val after = left("Show images")
        assertTrue(after < midway && midway < before, "the word jumped from $before over $midway to $after")
        compose.onNodeWithText("6 messages").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun wordsShareTheRowEvenly() {
        compose.setContent { MailWords(listOf(files, messages, images)) }
        val cells = listOf("3 files", "6 messages", "Show images").map { bounds(it) }
        assertEquals(1, cells.map { it.top }.distinct().size)
        cells.zipWithNext { a, b -> assertEquals(a.width.value, b.width.value, ONE_PIXEL) }
        // A tap far from the label still reaches its word.
        compose.onNodeWithText("3 files").performTouchInput { click(centerRight - Offset(2f, 0f)) }
        assertEquals(listOf("files"), taps)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xhdpi")
    fun fourWordsStandTwoByTwo() {
        compose.setContent { MailWords(listOf(files, messages, invite, images)) }
        assertEquals(top("3 files"), top("6 messages"))
        assertEquals(top("6 Jan, 14:00 · Accepted"), top("Show images"))
        assertTrue(top("Show images") > top("3 files"))
        assertEquals(left("3 files"), left("6 Jan, 14:00 · Accepted"))
    }

    private fun bounds(label: String) = compose.onNodeWithText(label).getUnclippedBoundsInRoot()

    private fun top(label: String): Dp = compose.onNodeWithText(label).getUnclippedBoundsInRoot().top

    private fun left(label: String): Dp = compose.onNodeWithText(label).getUnclippedBoundsInRoot().left

    @Composable
    private fun Rows() =
        Column {
            MailWords(listOf(files))
            MailWords(listOf(files, messages))
            MailWords(listOf(files, messages, invite))
            MailWords(listOf(files, messages, invite, images))
            MailWords(listOf(longFile, messages))
        }

    private companion object {
        /** Partway through the slide, which takes 240 ms. */
        const val MIDWAY_MILLIS = 100L

        /** A width in dp can be off by the rounding to whole pixels. */
        const val ONE_PIXEL = 0.6f
    }
}
