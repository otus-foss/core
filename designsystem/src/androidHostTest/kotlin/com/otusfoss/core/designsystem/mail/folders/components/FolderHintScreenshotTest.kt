package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_archive
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class FolderHintScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /**
     * Every name fitting; the rest counted as "+N more"; a first name too wide, which drops the
     * count and the prefix and then shortens; and a system folder with its outlined icon.
     */
    @Test
    fun widths() =
        compose.screenshot("folder_hint") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FolderHint(listOf(INVOICES, FREELANCING), Modifier.width(320.dp), prefix = "Also in")
                FolderHint(listOf(INVOICES, FREELANCING, CLIENTS, ARCHIVE), Modifier.width(290.dp), prefix = "Also in")
                FolderHint(listOf(LONG, FREELANCING), Modifier.width(160.dp), prefix = "Also in")
                FolderHint(listOf(ARCHIVE), Modifier.width(320.dp))
            }
        }

    private companion object {
        val INVOICES = FolderName(listOf("Finance", "Invoices"), FolderColor.Yellow, system = false)
        val FREELANCING = FolderName(listOf("Freelancing"), FolderColor.Pink, system = false)
        val CLIENTS = FolderName(listOf("Clients"), FolderColor.Blue, system = false)
        val ARCHIVE = FolderName(listOf("Archive"), color = null, system = true, icon = Res.drawable.symbol_archive)
        val LONG = FolderName(listOf("Projects", "Analytical Engine Restoration"), FolderColor.Green, system = false)
    }
}
