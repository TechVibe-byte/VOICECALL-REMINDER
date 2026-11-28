package com.pocketdev.voicecall_reminder.ringtone

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log

class ReminderRingtonePlayer(private val context: Context) {

    companion object {
        private const val TAG = "ReminderRingtonePlayer"
    }

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var isPlaying = false
    private val handler = Handler(Looper.getMainLooper())
    private var volumeLevel = 0.25f

    private val crescendoRunnable = object : Runnable {
        override fun run() {
            if (!isPlaying || mediaPlayer == null) return
            volumeLevel = (volumeLevel + 0.15f).coerceAtMost(1.0f)
            try {
                mediaPlayer?.setVolume(volumeLevel, volumeLevel)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to adjust volume: ${e.message}")
            }
            if (volumeLevel < 1.0f) {
                handler.postDelayed(this, 1200L)
            }
        }
    }

    init {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun playAlert(
        soundName: String = "Default",
        customUri: String? = null,
        vibrate: Boolean = true,
        vibrationPatternName: String = "STANDARD",
        isNag: Boolean = false
    ) {
        if (isPlaying) return
        isPlaying = true
        volumeLevel = if (isNag) 0.9f else 0.25f

        // Play Sound
        try {
            val alertUri: Uri = when {
                !customUri.isNullOrBlank() -> {
                    try {
                        Uri.parse(customUri)
                    } catch (_: Exception) {
                        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    }
                }
                soundName == "Gentle Chime" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                soundName == "Radar" || soundName == "Classic Ring" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                else -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            }

            mediaPlayer = MediaPlayer().apply {
                setDataSource(context, alertUri)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                isLooping = true
                setVolume(volumeLevel, volumeLevel)
                prepare()
                start()
            }

            // Ramp volume gradually (crescendo) unless in nag mode
            if (!isNag) {
                handler.postDelayed(crescendoRunnable, 1200L)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start alert media player", e)
        }

        // Start Vibration
        if (vibrate) {
            try {
                val pattern = when (vibrationPatternName) {
                    "HEARTBEAT" -> longArrayOf(0, 120, 150, 250, 800)
                    "URGENT_PULSE" -> longArrayOf(0, 80, 80, 80, 80, 80, 500)
                    "GENTLE_WAVE" -> longArrayOf(0, 100, 200, 200, 200, 400)
                    "SOS" -> longArrayOf(0, 150, 100, 150, 100, 150, 300, 400, 100, 400, 100, 400, 300, 150, 100, 150, 100, 150)
                    else -> longArrayOf(0, 800, 400, 800, 400, 1000)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val effect = VibrationEffect.createWaveform(pattern, 0)
                    vibrator?.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(pattern, 0)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start vibration", e)
            }
        }
    }

    fun stopAlert() {
        if (!isPlaying) return
        isPlaying = false
        handler.removeCallbacks(crescendoRunnable)

        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.reset()
                it.release()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping media player", e)
        } finally {
            mediaPlayer = null
        }

        try {
            vibrator?.cancel()
        } catch (e: Exception) {
            Log.e(TAG, "Error cancelling vibrator", e)
        }
    }
}
