package com.example.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object AudioFeedback {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private fun playTone(freqHz: Double, durationMs: Int, volume: Double = 0.25) {
        runCatching {
            val sampleRate = 22050
            val numSamples = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-4.5 * i / numSamples)
                val sample = sin(2.0 * PI * freqHz * t) * env * volume
                buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            scope.launch {
                delay(durationMs.toLong() + 80L)
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrate(context: Context, durationMs: Long) {
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    vibrator.vibrate(durationMs)
                }
            }
        }
    }

    fun tap(context: Context, sound: Boolean, haptics: Boolean) {
        if (sound) scope.launch { playTone(520.0, 45, 0.14) }
        if (haptics) vibrate(context, 15L)
    }

    fun cardReveal(context: Context, sound: Boolean, haptics: Boolean) {
        if (sound) scope.launch { playTone(660.0, 95, 0.2) }
        if (haptics) vibrate(context, 35L)
    }

    fun voteResult(context: Context, sound: Boolean, haptics: Boolean) {
        if (sound) scope.launch { playTone(440.0, 150, 0.22) }
        if (haptics) vibrate(context, 65L)
    }

    fun victory(context: Context, sound: Boolean, haptics: Boolean) {
        if (sound) {
            scope.launch {
                playTone(523.25, 110, 0.22)
                delay(120)
                playTone(659.25, 110, 0.22)
                delay(120)
                playTone(783.99, 260, 0.25)
            }
        }
        if (haptics) vibrate(context, 110L)
    }

    fun hostCue(context: Context, sound: Boolean, haptics: Boolean) {
        if (sound) scope.launch { playTone(587.33, 75, 0.18) }
        if (haptics) vibrate(context, 30L)
    }

    fun voteLocked(context: Context, sound: Boolean, haptics: Boolean) {
        if (sound) scope.launch { playTone(493.88, 65, 0.18) }
        if (haptics) vibrate(context, 28L)
    }

    fun timerTick(context: Context, sound: Boolean, haptics: Boolean) {
        if (sound) scope.launch { playTone(880.0, 35, 0.13) }
        if (haptics) vibrate(context, 14L)
    }

    fun timerEnd(context: Context, sound: Boolean, haptics: Boolean) {
        if (sound) {
            scope.launch {
                playTone(587.33, 140, 0.25)
                delay(150)
                playTone(440.0, 140, 0.25)
                delay(150)
                playTone(349.23, 320, 0.28)
            }
        }
        if (haptics) vibrate(context, 180L)
    }
}
