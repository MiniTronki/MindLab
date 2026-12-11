package com.mindlab.app.data

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Sonido y vibración respetando los ajustes del usuario. Lo usarán todos los módulos. */
class FeedbackManager(
    context: Context,
    settings: SettingsRepository,
    scope: CoroutineScope
) {
    @Volatile private var soundOn = true
    @Volatile private var vibrationOn = true

    private val vibrator: Vibrator? = context.getSystemService(Vibrator::class.java)
    private val handler = Handler(Looper.getMainLooper())

    init {
        scope.launch {
            settings.settings.collect {
                soundOn = it.sound
                vibrationOn = it.vibration
            }
        }
    }

    /** Ignoran el ajuste: sirven para que el usuario compruebe el efecto al activarlo. */
    fun previewVibration(ms: Long = 40) {
        try {
            if (vibrator?.hasVibrator() == true) {
                vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (e: Exception) {
            // Si el dispositivo no permite vibrar, se ignora.
        }
    }

    fun previewSound(tone: Int = ToneGenerator.TONE_PROP_ACK, ms: Int = 150) {
        try {
            val generator = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
            generator.startTone(tone, ms)
            handler.postDelayed({ generator.release() }, ms + 150L)
        } catch (e: Exception) {
            // Si no se puede reproducir, se ignora.
        }
    }

    fun success() {
        if (soundOn) previewSound(ToneGenerator.TONE_PROP_ACK)
        if (vibrationOn) previewVibration(30)
    }

    fun failure() {
        if (soundOn) previewSound(ToneGenerator.TONE_PROP_NACK, 220)
        if (vibrationOn) previewVibration(120)
    }

    fun tap() {
        if (vibrationOn) previewVibration(15)
    }
}
