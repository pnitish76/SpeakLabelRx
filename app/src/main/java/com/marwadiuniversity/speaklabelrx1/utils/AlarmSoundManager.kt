package com.marwadiuniversity.speaklabelrx1.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import android.util.Log

/**
 * Singleton Audio & Vibration manager that provides instant, continuous looping
 * alarm playback until action (Taken / Snooze) is triggered.
 */
object AlarmSoundManager {
    private const val TAG = "AlarmSoundManager"

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    @Volatile
    var isRinging: Boolean = false
        private set

    @Synchronized
    fun startRinging(context: Context, medName: String = "", dose: String = "") {
        if (isRinging) return
        isRinging = true

        try {
            var alarmUri: Uri? = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            }
            if (alarmUri == null) {
                alarmUri = Settings.System.DEFAULT_ALARM_ALERT_URI
            }

            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(context.applicationContext, alarmUri!!)
                val audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setLegacyStreamType(AudioManager.STREAM_ALARM)
                    .build()
                setAudioAttributes(audioAttributes)
                isLooping = true // RING CONTINUOUSLY!
                prepare()
                start()
            }
            Log.d(TAG, "AlarmSoundManager: Continuous ringtone started.")
        } catch (e: Exception) {
            Log.e(TAG, "AlarmSoundManager: Failed to play audio: ${e.message}")
        }

        try {
            vibrator = context.applicationContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            val pattern = longArrayOf(0, 1000, 600, 1000, 600)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        } catch (e: Exception) {
            Log.e(TAG, "AlarmSoundManager: Failed to vibrate: ${e.message}")
        }
    }

    @Synchronized
    fun stopRinging() {
        isRinging = false
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.reset()
                it.release()
            }
        } catch (e: Exception) {
            Log.e(TAG, "AlarmSoundManager: Failed to stop media: ${e.message}")
        } finally {
            mediaPlayer = null
        }

        try {
            vibrator?.cancel()
        } catch (_: Exception) {}
        vibrator = null
    }
}
