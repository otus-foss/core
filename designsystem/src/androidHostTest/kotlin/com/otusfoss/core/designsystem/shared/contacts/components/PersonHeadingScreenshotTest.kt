package com.otusfoss.core.designsystem.shared.contacts.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_edit
import com.otusfoss.core.designsystem.resources.symbol_person
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PersonHeadingScreenshotTest {
    @get:Rule
    val compose = createComposeRule()
    private val write = UiAction("Write", Res.drawable.symbol_edit) {}
    private val open = UiAction("Open contact", Res.drawable.symbol_person) {}

    @Test
    fun aPersonWithTwoActions() = capture("person_heading", "Grace Hopper", "grace@navy.example", listOf(write, open))

    /** Without a name the address names them, once, and wraps. */
    @Test
    fun aLongAddressAlone() =
        capture("person_heading_address", "notifications.long.address@mail.example.org", null, listOf(write))

    private fun capture(
        picture: String,
        name: String,
        address: String?,
        actions: List<UiAction>,
    ) = compose.screenshot(picture) {
        CompositionLocalProvider(LocalOnSurface provides true) {
            PersonHeading(
                DemoPeople.grace,
                name,
                address,
                actions,
                Modifier.width(390.dp).background(OtusColors.bgDark),
            )
        }
    }
}
