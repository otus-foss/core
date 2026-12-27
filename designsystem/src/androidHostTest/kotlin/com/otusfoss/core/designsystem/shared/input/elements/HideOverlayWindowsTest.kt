package com.otusfoss.core.designsystem.shared.input.elements

import android.Manifest
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class HideOverlayWindowsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var password by mutableStateOf(false)
    private var server by mutableStateOf(false)

    @Test
    @Config(sdk = [35])
    fun otherAppsWindowsAreHiddenWhileAPasswordOrServerFieldShows() {
        // Android grants it on install; Robolectric grants nothing by itself.
        shadowOf(compose.activity.application).grantPermissions(Manifest.permission.HIDE_OVERLAY_WINDOWS)
        show()
        assertFalse(overlaysHidden(), "A plain field asks for nothing")

        password = true
        assertTrue(overlaysHidden())
        server = true
        password = false
        assertTrue(overlaysHidden(), "The server field still asks")
        server = false
        assertFalse(overlaysHidden())
    }

    @Test
    @Config(sdk = [30])
    fun androidElevenAndOlderShowTheFieldAsBefore() {
        password = true
        show()
        compose.waitForIdle()
    }

    private fun show() =
        compose.setContent {
            Column {
                InputField("Subject", "", {})
                if (password) InputField("Password", "", {}, kind = InputKind.Password)
                if (server) HideOverlayWindows()
            }
        }

    /** Reads the hidden flag that `Window.setHideOverlayWindows` sets. */
    private fun overlaysHidden(): Boolean =
        compose.runOnIdle {
            val type = WindowManager.LayoutParams::class.java
            val flag = type.getField("SYSTEM_FLAG_HIDE_NON_SYSTEM_OVERLAY_WINDOWS").getInt(null)
            type.getField("privateFlags").getInt(compose.activity.window.attributes) and flag != 0
        }
}
