package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.components.ButtonPair
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.content.LinkTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/** A web address as [text], whose [site], the part someone had to register, stands out in bold. */
public data class LinkAddress(
    public val text: String,
    public val site: IntRange?,
)

/**
 * Shows where a held link goes: its whole [address], with [onCopy] and [onOpen]. A long address
 * wraps, and scrolls once the sheet is full. The ✕, the scrim, Back, and swiping down close it.
 */
@Composable
public fun LinkSheet(
    address: LinkAddress,
    onCopy: () -> Unit,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
) {
    SheetFrame("Link", onDismiss, done = null, closeButton = true) {
        Addresses(top = SheetTokens.gap) { AddressCard(address) }
        ButtonPair(
            UiAction("Copy", onClick = onCopy),
            UiAction("Open link", onClick = onOpen),
            Modifier.padding(SheetTokens.inset),
        )
    }
}

/**
 * Warns that a link's text [says] one site while the link [opens] another. Not opening it is the
 * main button, so the sheet has no ✕; [onOpen] opens the link all the same.
 */
@Composable
public fun LinkWarningSheet(
    says: LinkAddress,
    opens: LinkAddress,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
) {
    SheetFrame("This link opens another site", onDismiss, done = null) {
        Addresses(top = LinkTokens.headerGap) {
            AddressCard(says, "The text says")
            AddressCard(opens, "It opens")
        }
        ButtonPair(
            UiAction("Open anyway", onClick = onOpen),
            UiAction("Don't open", onClick = onDismiss),
            Modifier.padding(SheetTokens.inset),
        )
    }
}

/** The address cards, [top] under the sheet's header, which scroll while the sheet has no room for them. */
@Composable
private fun ColumnScope.Addresses(
    top: Dp,
    cards: @Composable () -> Unit,
) {
    val scroll = rememberScrollState()
    Column(
        Modifier
            .weight(1f, fill = false)
            .padding(top = top)
            .fadeEdges(scroll)
            .verticalScroll(scroll)
            .sheetInset(),
        verticalArrangement = Arrangement.spacedBy(SheetTokens.gap),
    ) { cards() }
}

/** [address] on a raised card, under its [label] when it needs one; screen readers read both as one item. */
@Composable
private fun AddressCard(
    address: LinkAddress,
    label: String? = null,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(OtusColors.bgRegular, SmoothCornerShape(SheetTokens.rowRadius))
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = LinkTokens.cardInset)
            .padding(top = if (label == null) LinkTokens.cardInset else LinkTokens.labelTop)
            .padding(bottom = LinkTokens.cardInset),
        verticalArrangement = Arrangement.spacedBy(LinkTokens.labelGap),
    ) {
        if (label != null) {
            Text(
                label,
                color = OtusColors.text2,
                fontSize = LinkTokens.labelSize,
                lineHeight = LinkTokens.labelLineHeight,
                style = panelTextStyle(),
            )
        }
        Text(
            address.styled(),
            color = OtusColors.text2,
            lineHeight = LinkTokens.addressLineHeight,
            // An address reads left to right in every language.
            style = panelTextStyle().copy(textDirection = TextDirection.Ltr),
        )
    }
}

@Composable
private fun LinkAddress.styled() =
    buildAnnotatedString {
        append(text)
        val bold = SpanStyle(OtusColors.text1, fontWeight = FontWeight.Bold)
        if (site != null) addStyle(bold, site.first, site.last + 1)
    }
