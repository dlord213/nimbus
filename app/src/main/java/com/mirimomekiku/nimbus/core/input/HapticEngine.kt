package com.mirimomekiku.nimbus.core.input

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

fun triggerNavigationVibration(context: Context, enabled: Boolean) {
    if (!enabled) return
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createOneShot(12, 45)) // 45 out of 255 intensity
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(12)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
