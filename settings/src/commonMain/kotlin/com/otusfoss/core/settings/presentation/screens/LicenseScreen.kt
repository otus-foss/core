package com.otusfoss.core.settings.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalUriHandler
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_arrow_outward
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.openLink
import com.otusfoss.core.designsystem.shared.pages.components.ListSubpage
import com.otusfoss.core.designsystem.shared.settings.components.SettingPageRow
import com.otusfoss.core.designsystem.shared.settings.components.SettingRow
import com.otusfoss.core.settings.domain.licenseBlocks
import com.otusfoss.core.settings.presentation.components.licenseText
import com.otusfoss.core.settings.presentation.components.loaded

/** The page's title and what stands under it, which the app's settings home and search also show. */
public const val LICENSE_TITLE: String = "License"
public const val LICENSE_SUMMARY: String = "GNU GPL 3.0 or later"

/** The page's row that opens the app's source code in the browser. */
public const val SOURCE_CODE_TITLE: String = "Source code"

/**
 * The license of Otus in full, which [read] gives, under rows that open the app's source code at
 * [sourceUrl] and the [OtherSoftwareScreen]. An app passes
 * [otusLicense][com.otusfoss.core.settings.data.otusLicense].
 */
@Composable
public fun LicenseScreen(
    read: suspend () -> String,
    sourceUrl: String,
    onOtherSoftware: () -> Unit,
    onBack: () -> Unit,
) {
    val links = LocalUriHandler.current
    val blocks by loaded { licenseBlocks(read()) }
    ListSubpage(
        LICENSE_TITLE,
        onBack,
        blocks?.let {
            {
                item {
                    SettingRow(SOURCE_CODE_TITLE, { openLink(links::openUri, sourceUrl) }) {
                        Symbol(Res.drawable.symbol_arrow_outward)
                    }
                }
                item { SettingPageRow(OTHER_SOFTWARE_TITLE, onOtherSoftware) }
                licenseText(it)
            }
        },
    )
}
