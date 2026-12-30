package com.otusfoss.core.designsystem.shared.sidebar.elements

import android.os.Looper
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// No compose test rule: it cancels endless animations and replaces Android's recomposer.
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class SidebarOwlTest {
    @Test
    fun removedAnimationsRestTheIdleLoopUntilTheyReturn() =
        runTest {
            val scale =
                object : MotionDurationScale {
                    override var scaleFactor by mutableFloatStateOf(0f)
                }
            val clock = BroadcastFrameClock()
            val recomposer = Recomposer(coroutineContext + clock + scale)
            val runner = launch(clock) { recomposer.runRecomposeAndApplyChanges() }
            val view = owl { setParentCompositionContext(recomposer) }
            var time = 0L

            fun settle() {
                Snapshot.sendApplyNotifications()
                runCurrent()
                shadowOf(Looper.getMainLooper()).idle()
            }

            // How many of the next 60 frames anything asked for.
            fun frames(): Int =
                (1..60).count {
                    settle()
                    time += 16_000_000
                    clock.hasAwaiters.also { asked -> if (asked) clock.sendFrame(time) }
                }

            frames()
            assertEquals(0, frames())

            view.tap()
            assertTrue(frames() in 1..3, "a tap still runs the smile, which ends at once")
            assertEquals(0, frames())

            scale.scaleFactor = 1f
            assertEquals(60, frames())

            scale.scaleFactor = 0f
            frames()
            assertEquals(0, frames())

            view.disposeComposition()
            recomposer.cancel()
            runner.join()
        }

    // Android's own scale writes state the first time it is read, which throws inside a snapshotFlow.
    // runTest reports what an effect throws, which would otherwise only be printed.
    @Test
    fun removedAnimationsDoNotCrashAnOwlThatReadsThemFirst() =
        runTest {
            val resolver = RuntimeEnvironment.getApplication().contentResolver
            Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)

            owl()
        }

    private fun owl(configure: ComposeView.() -> Unit = {}): ComposeView {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val view = ComposeView(activity).apply(configure)
        view.setContent { SidebarOwl(Modifier.height(96.dp)) }
        activity.setContentView(view)
        shadowOf(Looper.getMainLooper()).idle()
        return view
    }

    private fun ComposeView.tap() {
        (getChildAt(0) as RootForTest)
            .semanticsOwner
            .getAllSemanticsNodes(mergingEnabled = true)
            .firstNotNullOf { it.config.getOrNull(SemanticsActions.OnClick) }
            .action
            ?.invoke()
    }
}
