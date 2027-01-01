package com.childhoodsave.app

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Tiny bridge used by the embedded Bounce runtime for the 12ms touch-key
 * pulse. Called from Rust through JNI (`BounceHaptics.shortPulse()`), so the
 * methods are @JvmStatic and the class name/signature must stay stable.
 * Only the application context is retained; no system service is queried on
 * the native input thread.
 */
internal object BounceHaptics {
    @Volatile
    private var vibrator: Vibrator? = null

    @JvmStatic
    fun attach(context: Context) {
        val app = context.applicationContext
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            app.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    @JvmStatic
    fun shortPulse() {
        val current = vibrator ?: return
        if (!current.hasVibrator()) return
        runCatching {
            current.vibrate(VibrationEffect.createOneShot(12, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }
}
