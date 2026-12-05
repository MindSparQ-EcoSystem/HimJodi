package com.example.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

enum class VibrationSensitivity(
    val wireValue: String,
    val labelNe: String,
    val labelEn: String,
    val amplitudeScale: Float,
    val durationScale: Float
) {
    LIGHT("LIGHT", "हल्का", "Light", 0.45f, 0.72f),
    MEDIUM("MEDIUM", "मध्यम", "Medium", 0.75f, 1.0f),
    STRONG("STRONG", "कडा", "Strong", 1.0f, 1.28f);

    companion object {
        fun fromWire(raw: String?): VibrationSensitivity =
            entries.firstOrNull { it.wireValue == raw } ?: MEDIUM
    }
}

/**
 * Tactile Haptic Engine with configurable On/Off and 3 Sensitivity Levels (Light / Medium / Strong).
 * Uses Android VibratorManager (API 31+) and Vibrator (API 24-30) gracefully.
 */
class HapticFeedbackEngine(context: Context) {

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.applicationContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.applicationContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    @Volatile private var enabled: Boolean = true
    @Volatile private var sensitivity: VibrationSensitivity = VibrationSensitivity.MEDIUM

    fun updateSettings(isEnabled: Boolean, level: VibrationSensitivity) {
        enabled = isEnabled
        sensitivity = level
    }

    fun tileTap() = vibratePulse(baseDurationMs = 18L, baseAmplitude = 90)

    fun mysteryPeek() = vibratePulse(baseDurationMs = 24L, baseAmplitude = 125)

    fun matchSuccess(combo: Int) {
        if (combo >= 2) {
            vibratePattern(
                timings = longArrayOf(0, 26, 45, 34),
                amplitudes = intArrayOf(0, 150, 0, 210)
            )
        } else {
            vibratePulse(baseDurationMs = 28L, baseAmplitude = 150)
        }
    }

    fun blockedBuzz() = vibratePattern(
        timings = longArrayOf(0, 28, 30, 28),
        amplitudes = intArrayOf(0, 130, 0, 130)
    )

    fun trayWarning() = vibratePattern(
        timings = longArrayOf(0, 42, 60, 48),
        amplitudes = intArrayOf(0, 180, 0, 220)
    )

    fun powerUpPulse() = vibratePattern(
        timings = longArrayOf(0, 24, 35, 36),
        amplitudes = intArrayOf(0, 135, 0, 195)
    )

    fun victoryCelebration() = vibratePattern(
        timings = longArrayOf(0, 35, 50, 40, 50, 70),
        amplitudes = intArrayOf(0, 150, 0, 190, 0, 245)
    )

    fun gameOverThud() = vibratePulse(baseDurationMs = 85L, baseAmplitude = 200)

    private fun vibratePulse(baseDurationMs: Long, baseAmplitude: Int) {
        if (!enabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val dur = (baseDurationMs * sensitivity.durationScale).toLong().coerceIn(10L, 200L)
        val amp = (baseAmplitude * sensitivity.amplitudeScale).toInt().coerceIn(1, 255)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(dur, amp))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(dur)
            }
        }
    }

    private fun vibratePattern(timings: LongArray, amplitudes: IntArray) {
        if (!enabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val scaledTimings = LongArray(timings.size) { i ->
            if (i == 0) 0L else (timings[i] * sensitivity.durationScale).toLong().coerceAtLeast(10L)
        }
        val scaledAmps = IntArray(amplitudes.size) { i ->
            if (amplitudes[i] == 0) 0 else (amplitudes[i] * sensitivity.amplitudeScale).toInt().coerceIn(1, 255)
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(scaledTimings, scaledAmps, -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(scaledTimings, -1)
            }
        }
    }
}
