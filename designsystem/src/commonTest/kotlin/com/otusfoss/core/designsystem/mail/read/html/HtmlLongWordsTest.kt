package com.otusfoss.core.designsystem.mail.read.html

import kotlin.test.Test
import kotlin.test.assertEquals

class HtmlLongWordsTest {
    @Test
    fun aLongLinkInTheTextGetsPlacesToBreak() {
        assertEquals(
            "<td>Copy https://sh<wbr>op.example<wbr>/confirm?t<wbr>=12345 now</td>",
            withBreaksInLongWords("<td>Copy https://shop.example/confirm?t=12345 now</td>"),
        )
    }

    @Test
    fun wordsAndEntitiesStayWhole() {
        val html = "<td>Rechnungsempfängerbestätigung &amp;&nbsp;Benachrichtigungseinstellungen</td>"
        assertEquals(html, withBreaksInLongWords(html))
    }

    @Test
    fun onlyTextChanges() {
        val html =
            "<!DOCTYPE html PUBLIC \"-//W3C//DTD\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd\">" +
                "<!-- $LONG --><style>a{background:url($LONG)}</style><a href=\"$LONG\">Open</a>"
        assertEquals(html, withBreaksInLongWords(html))
    }

    private companion object {
        const val LONG = "https://shop.example/confirm/0123456789/abcdefghij"
    }
}
