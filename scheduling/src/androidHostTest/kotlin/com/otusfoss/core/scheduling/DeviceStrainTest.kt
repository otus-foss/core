package com.otusfoss.core.scheduling

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Looper
import android.os.PowerManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DeviceStrainTest {
    private val app: Application = RuntimeEnvironment.getApplication()
    private val power = shadowOf(app.getSystemService(Context.POWER_SERVICE) as PowerManager)
    private val scope = CoroutineScope(Job() + Dispatchers.Unconfined)
    private val told = mutableListOf<Boolean>()

    @After
    fun stop() = scope.cancel()

    private fun follow() = scope.launch { deviceStrain(app).collect { told += it } }

    private fun savePower(on: Boolean) {
        power.setIsPowerSaveMode(on)
        app.sendBroadcast(Intent(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED))
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun batterySaverIsAStrain() {
        follow()
        savePower(on = true)
        savePower(on = false)
        assertEquals(listOf(false, true, false), told.distinctRuns())
    }

    @Test
    fun heatIsAStrainFromModerateOn() {
        follow()
        power.setCurrentThermalStatus(PowerManager.THERMAL_STATUS_LIGHT)
        power.setCurrentThermalStatus(PowerManager.THERMAL_STATUS_MODERATE)
        power.setCurrentThermalStatus(PowerManager.THERMAL_STATUS_NONE)
        assertEquals(listOf(false, true, false), told.distinctRuns())
    }

    @Test
    @Config(sdk = [28])
    fun olderDevicesTellOnlyOfTheBatterySaver() {
        follow()
        savePower(on = true)
        assertEquals(listOf(false, true), told.distinctRuns())
    }

    private fun List<Boolean>.distinctRuns() = filterIndexed { index, value -> getOrNull(index - 1) != value }
}
