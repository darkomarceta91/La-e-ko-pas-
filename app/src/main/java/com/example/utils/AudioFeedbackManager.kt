package com.example.utils

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class AudioFeedbackManager(private val context: Context) {
    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun playTone(toneType: Int, durationMs: Int, volume: Int = 35) {
        runCatching {
            val generator = ToneGenerator(AudioManager.STREAM_MUSIC, volume)
            generator.startTone(toneType, durationMs)
            // Release shortly after tone ends without blocking UI thread
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                runCatching { generator.release() }
            }, durationMs.toLong() + 120L)
        }
    }

    private fun vibrate(durationMs: Long, amplitude: Int = 90) {
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        }
    }

    fun tap(sound: Boolean, haptics: Boolean) {
        if (sound) playTone(ToneGenerator.TONE_PROP_ACK, 40, 20)
        if (haptics) vibrate(18L, 60)
    }

    fun cardReveal(sound: Boolean, haptics: Boolean) {
        if (sound) playTone(ToneGenerator.TONE_PROP_BEEP, 85, 32)
        if (haptics) vibrate(35L, 110)
    }

    fun timerEnded(sound: Boolean, haptics: Boolean) {
        if (sound) playTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 260, 48)
        if (haptics) vibrate(180L, 180)
    }

    fun voteResult(sound: Boolean, haptics: Boolean) {
        if (sound) playTone(ToneGenerator.TONE_PROP_BEEP2, 130, 40)
        if (haptics) vibrate(65L, 140)
    }

    fun victory(sound: Boolean, haptics: Boolean) {
        if (sound) playTone(ToneGenerator.TONE_SUP_CONFIRM, 320, 50)
        if (haptics) vibrate(120L, 170)
    }

    fun hostCue(sound: Boolean, haptics: Boolean) {
        if (sound) playTone(ToneGenerator.TONE_PROP_BEEP, 70, 28)
        if (haptics) vibrate(30L, 95)
    }
}
