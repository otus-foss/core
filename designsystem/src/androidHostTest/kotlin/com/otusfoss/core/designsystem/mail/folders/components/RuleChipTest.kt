package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.otusfoss.core.designsystem.screenshot.ROBOLECTRIC_DEFAULT_DEVICE
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = ROBOLECTRIC_DEFAULT_DEVICE)
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class RuleChipTest {
    @get:Rule
    val compose = createComposeRule()

    private val startsWith =
        RuleChipLine(
            "Subject",
            RuleChipValue(listOf(RuleSegment("starts with ", RuleSegmentStyle.Dim), RuleSegment("\"[Acme]\""))),
        )

    @Test
    fun aChipIsOneButtonThatReadsItsLabelAndValue() {
        var clicks = 0
        compose.setContent { RuleChip(startsWith, onClick = { clicks++ }) }
        compose
            .onNodeWithText("Subject", substring = true)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHeightIsEqualTo(Sizes.touchTarget)
            .performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun aTagReadsAsOneText() {
        compose.setContent { RuleTag(startsWith) }
        compose.onNodeWithText("Subject starts with \"[Acme]\"").assertExists()
    }
}
