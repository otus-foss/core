package com.otusfoss.core.settings.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.otusfoss.core.designsystem.shared.pages.components.ListSubpage
import com.otusfoss.core.settings.domain.LicenseBlock
import com.otusfoss.core.settings.domain.Software
import com.otusfoss.core.settings.domain.licenseBlocks
import com.otusfoss.core.settings.presentation.components.licenseText
import com.otusfoss.core.settings.presentation.components.loaded

/**
 * The license of the software called [name] in full, under its copyright line. [read] gives the
 * same list as for [OtherSoftwareScreen]. The page stays empty for a name an update took off it.
 */
@Composable
public fun SoftwareLicenseScreen(
    name: String,
    read: suspend () -> List<Software>,
    onBack: () -> Unit,
) {
    val blocks by loaded(name) { read().find { it.name == name }?.blocks().orEmpty() }
    ListSubpage(name, onBack, blocks?.let { { licenseText(it) } })
}

private fun Software.blocks(): List<LicenseBlock> =
    listOfNotNull(copyright?.let { LicenseBlock(LicenseBlock.Kind.Paragraph, it) }) + licenseBlocks(text)
