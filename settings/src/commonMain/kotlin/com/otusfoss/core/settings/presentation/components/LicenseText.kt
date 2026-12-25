package com.otusfoss.core.settings.presentation.components

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import com.otusfoss.core.designsystem.shared.pages.elements.DocumentHeading
import com.otusfoss.core.designsystem.shared.pages.elements.DocumentParagraph
import com.otusfoss.core.designsystem.shared.pages.elements.DocumentTitle
import com.otusfoss.core.settings.domain.LicenseBlock

/** The parts of a license, each its own item, so a page composes only the ones in view. */
internal fun LazyListScope.licenseText(blocks: List<LicenseBlock>) {
    items(blocks, contentType = { it.kind }) { block ->
        when (block.kind) {
            LicenseBlock.Kind.Title -> DocumentTitle(block.text)
            LicenseBlock.Kind.Heading -> DocumentHeading(block.text)
            LicenseBlock.Kind.Paragraph -> DocumentParagraph(block.text)
            LicenseBlock.Kind.Point -> DocumentParagraph(block.text, indented = true)
        }
    }
}
