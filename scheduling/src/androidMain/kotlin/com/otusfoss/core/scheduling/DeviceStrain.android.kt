package com.otusfoss.core.scheduling

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.PowerManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

/**
 * Whether the device has to save power or is getting hot, for [CpuScheduler.easedWhile]. Android tells
 * apps about heat from version 10 on.
 */
public fun deviceStrain(context: Context): Flow<Boolean> {
    val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    return combine(power.saving(context), power.hot()) { saving, hot -> saving || hot }
}

private fun PowerManager.saving(context: Context): Flow<Boolean> =
    callbackFlow {
        val receiver =
            object : BroadcastReceiver() {
                override fun onReceive(
                    context: Context,
                    intent: Intent,
                ) {
                    trySend(isPowerSaveMode)
                }
            }
        context.registerReceiver(receiver, IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED))
        trySend(isPowerSaveMode)
        awaitClose { context.unregisterReceiver(receiver) }
    }

/** Android throws when it takes no listener. Such a device counts as cool, since easing is only a courtesy. */
private fun PowerManager.hot(): Flow<Boolean> {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return flowOf(false)
    return callbackFlow {
        val listener =
            PowerManager.OnThermalStatusChangedListener { trySend(it >= PowerManager.THERMAL_STATUS_MODERATE) }
        trySend(currentThermalStatus >= PowerManager.THERMAL_STATUS_MODERATE)
        addThermalStatusListener(listener)
        awaitClose { removeThermalStatusListener(listener) }
    }.catch { emit(false) }
}
