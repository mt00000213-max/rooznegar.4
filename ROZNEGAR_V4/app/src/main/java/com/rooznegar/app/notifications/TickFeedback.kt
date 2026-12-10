package com.rooznegar.app.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object TickFeedback {
    fun play(context: Context) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(14, 90))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(14)
            }
        } catch (_: Exception) {}

        thread(start = true) {
            try {
                val sampleRate = 24000
                val totalMs = 190
                val durationSamples = (sampleRate * totalMs) / 1000
                val buffer = ShortArray(durationSamples)
                val splitT = 0.058

                for (i in 0 until durationSamples) {
                    val t = i.toDouble() / sampleRate
                    val sample = if (t < splitT) {
                        val attack = (t / 0.007).coerceAtMost(1.0)
                        val env = attack * exp(-t * 28.0)
                        (0.85 * sin(2.0 * PI * 783.99 * t) + 0.15 * sin(2.0 * PI * 1567.98 * t)) * env
                    } else {
                        val dt = t - splitT
                        val attack = (dt / 0.006).coerceAtMost(1.0)
                        val env = attack * exp(-dt * 21.0)
                        (0.82 * sin(2.0 * PI * 1174.66 * dt) + 0.18 * sin(2.0 * PI * 2349.32 * dt)) * env
                    }
                    buffer[i] = (sample * Short.MAX_VALUE * 0.28).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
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
                Thread.sleep((totalMs + 40).toLong())
                track.release()
            } catch (_: Exception) {}
        }
    }
}
