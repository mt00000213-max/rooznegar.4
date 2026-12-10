package com.rooznegar.app.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.rooznegar.app.R

object TickFeedback {
    const val PREFS_UI = "rooznegar_ui_prefs"
    const val KEY_TICK_SOUND = "tick_sound_enabled"

    @Volatile
    private var soundPool: SoundPool? = null
    @Volatile
    private var soundId: Int = 0
    @Volatile
    private var loaded: Boolean = false

    private fun ensurePool(context: Context) {
        if (soundPool != null) return
        synchronized(this) {
            if (soundPool != null) return
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(2)
                .setAudioAttributes(attrs)
                .build()
            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0 && sampleId == soundId) {
                    loaded = true
                }
            }
            soundId = pool.load(context.applicationContext, R.raw.tick_chime, 1)
            soundPool = pool
        }
    }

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
                vibrator.vibrate(VibrationEffect.createOneShot(12, 80))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(12)
            }
        } catch (_: Exception) {}

        val enabled = context.getSharedPreferences(PREFS_UI, Context.MODE_PRIVATE)
            .getBoolean(KEY_TICK_SOUND, true)
        if (!enabled) return

        try {
            ensurePool(context)
            if (loaded && soundId != 0) {
                soundPool?.play(soundId, 0.55f, 0.55f, 1, 0, 1.0f)
            }
        } catch (_: Exception) {}
    }
}
