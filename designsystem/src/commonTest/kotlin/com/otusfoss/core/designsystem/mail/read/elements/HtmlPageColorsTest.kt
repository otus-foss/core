package com.otusfoss.core.designsystem.mail.read.elements

import androidx.compose.ui.graphics.Color
import com.otusfoss.core.designsystem.mail.read.html.HtmlQuote
import com.otusfoss.core.designsystem.mail.read.html.RenderKey
import com.otusfoss.core.designsystem.mail.read.html.css
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HtmlPageColorsTest {
    private val key = RenderKey("k1")

    @Test
    fun aPlainDocumentTakesThePickedThemesColors() {
        val dark = renderHtml("<p>Hi</p>")
        assertContains(dark, ":root{color-scheme:dark}body{color:#f4f4f5}a{color:#83b4f3}")
        val light = OtusPalette.Otus.copy(text1 = Color(0xFF151515), isLight = true)
        assertContains(
            renderHtml("<p>Hi</p>", palette = light),
            "color-scheme:light}body{color:#151515}",
        )
    }

    @Test
    fun aDocumentWithItsOwnColorsKeepsAWhitePage() {
        listOf(
            "<td bgcolor=\"#eee\">Hi</td>",
            "<font color=red>Hi</font>",
            "<p style=\"color: #333\">Hi</p>",
            "<style>body{background-color:#fafafa}</style>",
        ).forEach {
            assertTrue(hasOwnColors(it), it)
            assertContains(
                renderHtml(it),
                "body{color:#000;background:#fff}",
            )
        }
        assertFalse(hasOwnColors("<p>Pick a color: blue</p><a href=\"https://otus.example/colors\">Colors</a>"))
    }

    @Test
    fun aDarkThemeGivesADesignedMailThePagesBackground() {
        val newsletter = "<body style=\"background:#f4f4f4\"><table bgcolor=\"#fff\"><td>Hi</td></table>"
        assertContains(darkened(newsletter), "html,body{background:#0e0e10!important}")
        val light = OtusPalette.Otus.copy(isLight = true)
        assertFalse("html,body{" in darkened(newsletter, palette = light))
    }

    @Test
    fun aDarkThemeKeepsTheWhitePageWhereTheViewCannotDarkenIt() {
        val signed = "<p>Hi</p><p style=\"color:green\">Ada</p>"
        val page = sandboxedPage(signed, false, OtusPalette.Otus, key, PageParts(darkens = false)).document
        assertContains(page, "body{color:#000;background:#fff}")
        assertFalse("html,body{" in page)
    }

    @Test
    fun aDesignedMailOnACardTakesTheCardsColor() {
        val newsletter = "<body style=\"background:#f4f4f4\">Hi</body>"
        val page = sandboxedPage(newsletter, false, OtusPalette.Otus, key, PageParts(onCard = true, darkens = true))
        assertContains(page.document, "html,body{background:${OtusPalette.Otus.bgDark.css()}!important}")
    }

    @Test
    fun aQuoteThatSetsColorsKeepsAWhitePage() {
        val quote = HtmlQuote(name = "", initials = "", date = "", html = "<p style=\"color:#333\">Earlier</p>")
        assertContains(
            renderHtml("<p>Reply</p>", quote = quote),
            "body{color:#000;background:#fff}",
        )
    }

    private fun darkened(
        html: String,
        palette: OtusPalette = OtusPalette.Otus,
    ): String = sandboxedPage(html, false, palette, key, PageParts(darkens = true)).document

    private fun renderHtml(
        html: String,
        palette: OtusPalette = OtusPalette.Otus,
        quote: HtmlQuote? = null,
    ): String = sandboxedHtml(html, loadRemote = false, palette, key, quote = quote)
}
