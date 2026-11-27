package com.marwadiuniversity.speaklabelrx1.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.marwadiuniversity.speaklabelrx1.R
import com.marwadiuniversity.speaklabelrx1.ReminderNotificationActivity
import com.marwadiuniversity.speaklabelrx1.data.UserMedicineStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Foreground Service that plays a continuous alarm ringtone and vibration
 * until the user explicitly takes action (TAKEN or SNOOZE).
 */
class AlarmToneService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    private var currentMedName: String = "Medication Reminder"
    private var currentDose: String = "1 tablet (After food)"
    private var currentMedId: String = ""

    companion object {
        private const val TAG = "AlarmToneService"
        const val CHANNEL_ID = "speaklabel_alarm_tone_channel"
        const val NOTIFICATION_ID = 2026

        const val ACTION_START_ALARM = "com.marwadiuniversity.speaklabelrx1.action.START_ALARM"
        const val ACTION_TAKEN = "com.marwadiuniversity.speaklabelrx1.action.TAKEN"
        const val ACTION_SNOOZE = "com.marwadiuniversity.speaklabelrx1.action.SNOOZE"
        const val ACTION_STOP = "com.marwadiuniversity.speaklabelrx1.action.STOP"

        const val EXTRA_MED_NAME = "extra_med_name"
        const val EXTRA_DOSE = "extra_dose"
        const val EXTRA_MED_ID = "extra_med_id"

        @Volatile
        var isRinging = false
            private set

        fun startAlarm(context: Context, medName: String, dose: String, medId: String = "") {
            val intent = Intent(context, AlarmToneService::class.java).apply {
                action = ACTION_START_ALARM
                putExtra(EXTRA_MED_NAME, medName)
                putExtra(EXTRA_DOSE, dose)
                putExtra(EXTRA_MED_ID, medId)
            }
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error starting foreground service: ${e.message}")
                // Fallback to local audio player if service start is restricted
                AlarmSoundManager.startRinging(context, medName, dose)
            }
        }

        fun markTaken(context: Context, medName: String = "", medId: String = "") {
            val intent = Intent(context, AlarmToneService::class.java).apply {
                action = ACTION_TAKEN
                putExtra(EXTRA_MED_NAME, medName)
                putExtra(EXTRA_MED_ID, medId)
            }
            try {
                context.startService(intent)
            } catch (_: Exception) {}
            AlarmSoundManager.stopRinging()
        }

        fun snoozeAlarm(context: Context, medName: String = "", dose: String = "", medId: String = "", minutes: Int = 10) {
            val intent = Intent(context, AlarmToneService::class.java).apply {
                action = ACTION_SNOOZE
                putExtra(EXTRA_MED_NAME, medName)
                putExtra(EXTRA_DOSE, dose)
                putExtra(EXTRA_MED_ID, medId)
            }
            try {
                context.startService(intent)
            } catch (_: Exception) {}
            AlarmSoundManager.stopRinging()
        }

        fun stopAlarm(context: Context) {
            val intent = Intent(context, AlarmToneService::class.java).apply {
                action = ACTION_STOP
            }
            try {
                context.startService(intent)
            } catch (_: Exception) {}
            AlarmSoundManager.stopRinging()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        acquireWakeLock()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_START_ALARM
        val medName = intent?.getStringExtra(EXTRA_MED_NAME) ?: currentMedName
        val dose = intent?.getStringExtra(EXTRA_DOSE) ?: currentDose
        val medId = intent?.getStringExtra(EXTRA_MED_ID) ?: currentMedId

        currentMedName = medName
        currentDose = dose
        currentMedId = medId

        when (action) {
            ACTION_START_ALARM -> {
                isRinging = true
                val notification = buildAlarmNotification(medName, dose)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    try {
                        startForeground(
                            NOTIFICATION_ID,
                            notification,
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                        )
                    } catch (_: Exception) {
                        startForeground(NOTIFICATION_ID, notification)
                    }
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }

                startContinuousAudio()
                startContinuousVibration()
            }

            ACTION_TAKEN -> {
                stopContinuousAudio()
                stopContinuousVibration()
                isRinging = false

                // Record dose taken
                UserMedicineStore.recordDoseTaken(this, medName)

                mainHandler.post {
                    Toast.makeText(applicationContext, "Great! Dose marked as Taken for $medName.", Toast.LENGTH_LONG).show()
                    val voice = TtsManager.formatDoseTakenSpeech(medName)
                    TtsManager.speak(applicationContext, voice)
                }

                stopForegroundAndDismiss()
                stopSelf()
            }

            ACTION_SNOOZE -> {
                stopContinuousAudio()
                stopContinuousVibration()
                isRinging = false

                // Reschedule for +10 minutes
                AlarmSchedulerHelper.snoozeAlarm(this, medId, medName, dose, 10)

                mainHandler.post {
                    Toast.makeText(applicationContext, "⏰ Reminder snoozed for 10 minutes", Toast.LENGTH_LONG).show()
                    TtsManager.speak(applicationContext, "Reminder snoozed for 10 minutes.")
                }

                stopForegroundAndDismiss()
                stopSelf()
            }

            ACTION_STOP -> {
                stopContinuousAudio()
                stopContinuousVibration()
                isRinging = false
                stopForegroundAndDismiss()
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    private fun acquireWakeLock() {
        if (wakeLock == null) {
            val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
            wakeLock = powerManager?.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "SpeakLabelRx:AlarmToneWakeLock"
            )
            wakeLock?.acquire(10 * 60 * 1000L) // 10 minutes max safety limit
        }
    }

    private fun releaseWakeLock() {
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (_: Exception) {}
        wakeLock = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "SpeakLabel Alarm Tone & Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "High priority continuous alarm ringtone for medicine doses"
                enableLights(true)
                enableVibration(true)
                setBypassDnd(true)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun buildAlarmNotification(medName: String, dose: String): android.app.Notification {
        val timeNow = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

        // 1. Full-Screen Intent to open lockscreen alarm UI
        val fullScreenIntent = Intent(this, ReminderNotificationActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("med_name", medName)
            putExtra("dose", dose)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            101,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        // 2. Action: TAKEN
        val takenIntent = Intent(this, AlarmToneService::class.java).apply {
            action = ACTION_TAKEN
            putExtra(EXTRA_MED_NAME, medName)
            putExtra(EXTRA_MED_ID, currentMedId)
        }
        val takenPendingIntent = PendingIntent.getService(
            this,
            102,
            takenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        // 3. Action: SNOOZE (10m)
        val snoozeIntent = Intent(this, AlarmToneService::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_MED_NAME, medName)
            putExtra(EXTRA_DOSE, dose)
            putExtra(EXTRA_MED_ID, currentMedId)
        }
        val snoozePendingIntent = PendingIntent.getService(
            this,
            103,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_speaklabel_logo)
            .setContentTitle("🚨 Time to take $medName ($timeNow)")
            .setContentText("$dose • Ringing until you take action")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(fullScreenPendingIntent)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .addAction(R.drawable.ic_reminder_check_circle, "✓ TAKEN", takenPendingIntent)
            .addAction(R.drawable.ic_reminder_voice, "⏰ SNOOZE (10m)", snoozePendingIntent)
            .build()
    }

    private fun startContinuousAudio() {
        try {
            stopContinuousAudio()

            // Resolve ringtone URI: ALARM -> RINGTONE -> NOTIFICATION
            var alarmUri: Uri? = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            }
            if (alarmUri == null) {
                alarmUri = Settings.System.DEFAULT_ALARM_ALERT_URI
            }

            mediaPlayer = MediaPlayer().apply {
                setDataSource(applicationContext, alarmUri!!)
                val audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setLegacyStreamType(AudioManager.STREAM_ALARM)
                    .build()
                setAudioAttributes(audioAttributes)
                isLooping = true // RINGS CONTINUOUSLY UNTIL STOPPED!
                prepare()
                start()
            }
            Log.d(TAG, "Continuous alarm ringtone started looping successfully.")
        } catch (e: Exception) {
            Log.e(TAG, "Error playing continuous alarm audio: ${e.message}")
            // Fallback backup player
            AlarmSoundManager.startRinging(applicationContext, currentMedName, currentDose)
        }
    }

    private fun stopContinuousAudio() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.reset()
                it.release()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error releasing audio player: ${e.message}")
        } finally {
            mediaPlayer = null
        }
    }

    private fun startContinuousVibration() {
        try {
            vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            // Pattern: 0ms wait, 1000ms vibrate, 600ms sleep, 1000ms vibrate, 600ms sleep
            val pattern = longArrayOf(0, 1000, 600, 1000, 600)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0)) // 0 = loop infinitely
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error starting vibration: ${e.message}")
        }
    }

    private fun stopContinuousVibration() {
        try {
            vibrator?.cancel()
        } catch (_: Exception) {}
        vibrator = null
    }

    private fun stopForegroundAndDismiss() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notificationManager?.cancel(NOTIFICATION_ID)
    }

    override fun onDestroy() {
        super.onDestroy()
        isRinging = false
        stopContinuousAudio()
        stopContinuousVibration()
        releaseWakeLock()
    }
}
