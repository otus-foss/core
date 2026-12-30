package com.otusfoss.core.scheduling

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSProcessInfoPowerStateDidChangeNotification
import platform.Foundation.NSProcessInfoThermalState
import platform.Foundation.NSProcessInfoThermalStateDidChangeNotification
import platform.Foundation.isLowPowerModeEnabled
import platform.Foundation.thermalState

/** Whether the device has to save power or is getting hot, for [CpuScheduler.easedWhile]. */
public fun deviceStrain(): Flow<Boolean> =
    callbackFlow {
        val center = NSNotificationCenter.defaultCenter
        val observers =
            listOf(NSProcessInfoPowerStateDidChangeNotification, NSProcessInfoThermalStateDidChangeNotification)
                .map { name -> center.addObserverForName(name, null, null) { trySend(isStrained()) } }
        trySend(isStrained())
        awaitClose { observers.forEach(center::removeObserver) }
    }

private fun isStrained(): Boolean {
    val device = NSProcessInfo.processInfo
    return device.isLowPowerModeEnabled() ||
        device.thermalState == NSProcessInfoThermalState.NSProcessInfoThermalStateSerious ||
        device.thermalState == NSProcessInfoThermalState.NSProcessInfoThermalStateCritical
}
