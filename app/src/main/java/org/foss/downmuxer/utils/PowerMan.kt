package org.foss.downmuxer.utils

import android.content.Context
import android.os.PowerManager

fun Context.batteryMan(): Boolean {
    val power = getSystemService(PowerManager::class.java)
    return power.isIgnoringBatteryOptimizations(packageName)
}