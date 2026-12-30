package com.otusfoss.core.designsystem.shared.pages.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupPositionProvider
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import com.otusfoss.core.designsystem.shared.actionbar.components.ActionBarHost
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.feedback.components.ToastHost
import com.otusfoss.core.designsystem.shared.feedback.components.ToastMessage
import com.otusfoss.core.designsystem.shared.feedback.components.ToastState
import com.otusfoss.core.designsystem.shared.feedback.components.captureWindow
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.shared.selection.components.BelowAnchor
import com.otusfoss.core.designsystem.shared.selection.components.rememberBelowAnchor
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.MenuTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Toasts and lists of suggestions end at the bottom of a page without a bar, and above the bar of a page with one. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class BottomClearanceTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var withBar by mutableStateOf(true)

    @Test
    fun aToastRisesAboveABarAndDropsToTheBottomWithoutOne() {
        val state = ToastState().apply { show(ToastMessage("Sent")) }
        // A clock that runs on its own would let the toast expire between the checks.
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(
                LocalNavigationEventDispatcherOwner provides rememberNavigationEventDispatcherOwner(parent = null),
                LocalBottomClearance provides remember { BottomClearance() },
            ) {
                Box(Modifier.fillMaxSize()) {
                    val bar = @Composable { Box(Modifier.width(200.dp).height(BAR)) }
                    // Padded like a page that keeps clear of the system bars itself.
                    ActionBarHost(bar.takeIf { withBar }, Modifier.fillMaxSize().padding(bottom = HOST_PADDING)) {}
                    ToastHost(state, Modifier.align(Alignment.BottomCenter))
                }
            }
        }
        compose.mainClock.advanceTimeBy(SETTLE)
        val aboveBar = textBottom()
        withBar = false
        compose.mainClock.advanceTimeBy(SETTLE)
        // Over the bar it keeps the bar's inset above it; without one, the same inset from the edge.
        assertEquals(BAR + ActionBarTokens.barInset + HOST_PADDING, textBottom() - aboveBar)
    }

    @Test
    fun aToastRisesAboveAPagesFooter() {
        val state = ToastState().apply { show(ToastMessage("Sent")) }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            OtusTheme {
                CompositionLocalProvider(
                    LocalNavigationEventDispatcherOwner provides rememberNavigationEventDispatcherOwner(parent = null),
                    LocalBottomClearance provides remember { BottomClearance() },
                ) {
                    Box(Modifier.fillMaxSize()) {
                        val footer: @Composable ColumnScope.() -> Unit = { Box(Modifier.fillMaxWidth().height(BAR)) }
                        Subpage("Calendars", onBack = {}, footer = footer.takeIf { withBar }) {}
                        ToastHost(state, Modifier.align(Alignment.BottomCenter))
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(SETTLE)
        val aboveFooter = textBottom()
        withBar = false
        compose.mainClock.advanceTimeBy(SETTLE)
        assertEquals(BAR + PageTokens.floatInset, textBottom() - aboveFooter)
    }

    @Test
    fun aToastMovesWithABarThatGrows() {
        val state = ToastState().apply { show(ToastMessage("Sent")) }
        var bar by mutableStateOf(BAR)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            WithBackDispatcher {
                CompositionLocalProvider(LocalBottomClearance provides remember { BottomClearance() }) {
                    Box(Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .reportClearance()
                                .fillMaxWidth()
                                .height(bar),
                        )
                        ToastHost(state, Modifier.align(Alignment.BottomCenter))
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(SETTLE)
        val before = textBottom()
        bar = BAR * 2
        repeat(FOLLOW_FRAMES) { compose.mainClock.advanceTimeByFrame() }
        assertEquals(BAR, before - textBottom())
    }

    @Test
    fun undoSinksTheToastBehindTheBar() {
        val state = ToastState().apply { show(ToastMessage("Email deleted", UiAction("Undo") {})) }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            OtusTheme {
                CompositionLocalProvider(
                    LocalNavigationEventDispatcherOwner provides rememberNavigationEventDispatcherOwner(parent = null),
                    LocalBottomClearance provides remember { BottomClearance() },
                ) {
                    Box(Modifier.fillMaxSize().background(OtusColors.bgRegular)) {
                        val shape = RoundedCornerShape(ActionBarTokens.radius)
                        ActionBarHost(
                            { Box(Modifier.fillMaxWidth().height(BAR).background(OtusColors.bgLight, shape)) },
                            Modifier.fillMaxSize(),
                        ) {}
                        ToastHost(state, Modifier.align(Alignment.BottomCenter))
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(SETTLE)
        compose.captureWindow("toast-shown")
        compose.onNodeWithText("Undo").performClick()
        listOf(60L, 60L, 60L).forEachIndexed { step, millis ->
            compose.mainClock.advanceTimeBy(millis)
            compose.captureWindow("toast-leaving-${step + 1}")
        }
        compose.mainClock.advanceTimeBy(SETTLE)
        assertTrue(state.entries.isEmpty())
    }

    @Test
    fun draggingUncoversDismissAndStretchesThePill() {
        val state = ToastState().apply { show(ToastMessage("Email deleted", UiAction("Undo") {})) }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            OtusTheme {
                WithBackDispatcher {
                    Box(Modifier.fillMaxSize().background(OtusColors.bgRegular)) {
                        ToastHost(state, Modifier.align(Alignment.Center))
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(SETTLE)
        val toast = compose.onNodeWithText("Email deleted")
        toast.performTouchInput { down(center) }
        listOf(20.dp, 60.dp, 60.dp).forEachIndexed { step, by ->
            toast.performTouchInput { moveBy(Offset(-by.toPx(), 0f)) }
            compose.mainClock.advanceTimeBy(FRAME)
            compose.captureWindow("toast-drag-${step + 1}")
        }
        toast.performTouchInput { up() }
        repeat(3) { step ->
            compose.mainClock.advanceTimeBy(FRAME / 2)
            compose.captureWindow("toast-away-${step + 1}")
        }
        compose.mainClock.advanceTimeBy(SETTLE)
        assertTrue(state.entries.isEmpty())
    }

    @Test
    fun suggestionsEndAboveTheBar() {
        lateinit var suggestions: BelowAnchor
        lateinit var position: PopupPositionProvider
        var density = 0f
        compose.setContent {
            density = LocalDensity.current.density
            CompositionLocalProvider(LocalBottomClearance provides remember { BottomClearance() }) {
                val bar = @Composable { Box(Modifier.fillMaxWidth().height(BAR)) }
                ActionBarHost(bar.takeIf { withBar }, Modifier.fillMaxSize().padding(bottom = HOST_PADDING)) {}
                suggestions = rememberBelowAnchor(alignEnd = false)
                position = suggestions.aboveBottomBars()
            }
        }

        // The lowest point a long list under a field at the top may reach.
        fun listEnd(): Dp {
            compose.waitForIdle()
            val screen =
                compose.activity.window.decorView
                    .let { IntSize(it.width, it.height) }
            val field = IntRect(0, 0, screen.width, 100)
            val top = position.calculatePosition(field, screen, LayoutDirection.Ltr, IntSize(screen.width, 1)).y
            return ((screen.height - top - suggestions.room) / density).dp
        }
        assertEquals(HOST_PADDING + ActionBarTokens.barInset + BAR + MenuTokens.edge, listEnd())
        withBar = false
        assertEquals(MenuTokens.edge, listEnd())
    }

    private fun textBottom() = compose.onNodeWithText("Sent", useUnmergedTree = true).getBoundsInRoot().bottom

    private companion object {
        val BAR = 80.dp
        val HOST_PADDING = 24.dp
        const val SETTLE = 1_000L
        const val FRAME = 100L

        /** One to draw the bar at its new height, and one for the toast to follow. */
        const val FOLLOW_FRAMES = 2
    }
}
