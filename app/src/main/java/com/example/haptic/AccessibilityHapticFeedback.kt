package com.example.haptic

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log

private const val TAG = "AccessibilityHaptics"

/**
 * Distinct tactile patterns designed so users with visual impairments can differentiate
 * camera shutter, freeze/lock state, crosshair sampling, and color detection outcomes.
 */
enum class ScanHapticPattern {
    /** Short tactile click when pressing shutter or switching camera */
    SHUTTER_PRESS,

    /** Crisp double-tap pulse confirming photo capture completed */
    PHOTO_CAPTURED,

    /** Ascending 3-pulse confirmation when color analysis succeeds */
    COLOR_DETECTED,

    /** Distinct heavy double-pulse when color detection includes a confusion/lighting alert */
    COLOR_WARNING_DETECTED,

    /** Solid single pulse when locking/freezing frame or target */
    FREEZE_LOCKED,

    /** Soft short pulse when unlocking frame or target */
    FREEZE_UNLOCKED,

    /** Quick confirmation tap for flashlight or mode toggle */
    TOGGLE_ACTION,

    /** Subtle micro-tick when selecting a crosshair point or crossing into a new color family */
    TARGET_TICK,

    /** Triple short pulse on capture/analysis error */
    ERROR_ALERT
}

interface HapticFeedbackPlayer {
    fun play(pattern: ScanHapticPattern, enabled: Boolean = true)
}

class AndroidHapticFeedbackPlayer(
    context: Context
) : HapticFeedbackPlayer {

    private val appContext = context.applicationContext

    private val vibrator: Vibrator? by lazy {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to access system Vibrator", e)
            null
        }
    }

    override fun play(pattern: ScanHapticPattern, enabled: Boolean) {
        if (!enabled) return
        val vib = vibrator ?: return
        try {
            if (!vib.hasVibrator()) return
        } catch (_: Exception) {
            return
        }

        val spec = specFor(pattern)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (spec.timings.size == 2 && spec.timings[0] == 0L) {
                    val effect = VibrationEffect.createOneShot(
                        spec.timings[1],
                        spec.amplitudes[1]
                    )
                    vib.vibrate(effect)
                } else {
                    val amplitudes = if (vib.hasAmplitudeControl()) {
                        spec.amplitudes
                    } else {
                        IntArray(spec.timings.size) { index ->
                            if (spec.amplitudes[index] > 0) VibrationEffect.DEFAULT_AMPLITUDE else 0
                        }
                    }
                    val effect = VibrationEffect.createWaveform(spec.timings, amplitudes, -1)
                    vib.vibrate(effect)
                }
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(spec.timings, -1)
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "Missing VIBRATE permission", e)
        } catch (e: Exception) {
            Log.w(TAG, "Haptic playback failed for $pattern", e)
        }
    }

    internal data class WaveformSpec(
        val timings: LongArray,
        val amplitudes: IntArray
    )

    companion object {
        internal fun specFor(pattern: ScanHapticPattern): WaveformSpec = when (pattern) {
            ScanHapticPattern.SHUTTER_PRESS -> WaveformSpec(
                timings = longArrayOf(0L, 28L),
                amplitudes = intArrayOf(0, 175)
            )
            ScanHapticPattern.PHOTO_CAPTURED -> WaveformSpec(
                timings = longArrayOf(0L, 35L, 55L, 65L),
                amplitudes = intArrayOf(0, 180, 0, 255)
            )
            ScanHapticPattern.COLOR_DETECTED -> WaveformSpec(
                timings = longArrayOf(0L, 30L, 45L, 45L, 45L, 80L),
                amplitudes = intArrayOf(0, 130, 0, 190, 0, 255)
            )
            ScanHapticPattern.COLOR_WARNING_DETECTED -> WaveformSpec(
                timings = longArrayOf(0L, 75L, 65L, 75L),
                amplitudes = intArrayOf(0, 240, 0, 240)
            )
            ScanHapticPattern.FREEZE_LOCKED -> WaveformSpec(
                timings = longArrayOf(0L, 52L),
                amplitudes = intArrayOf(0, 220)
            )
            ScanHapticPattern.FREEZE_UNLOCKED -> WaveformSpec(
                timings = longArrayOf(0L, 26L),
                amplitudes = intArrayOf(0, 125)
            )
            ScanHapticPattern.TOGGLE_ACTION -> WaveformSpec(
                timings = longArrayOf(0L, 32L),
                amplitudes = intArrayOf(0, 165)
            )
            ScanHapticPattern.TARGET_TICK -> WaveformSpec(
                timings = longArrayOf(0L, 18L),
                amplitudes = intArrayOf(0, 115)
            )
            ScanHapticPattern.ERROR_ALERT -> WaveformSpec(
                timings = longArrayOf(0L, 50L, 45L, 50L, 45L, 50L),
                amplitudes = intArrayOf(0, 230, 0, 230, 0, 230)
            )
        }
    }
}
