package com.marwadiuniversity.speaklabelrx1

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.marwadiuniversity.speaklabelrx1.data.UserMedicineStore
import com.marwadiuniversity.speaklabelrx1.databinding.ActivityReminderNotificationBinding
import com.marwadiuniversity.speaklabelrx1.utils.AlarmSchedulerHelper
import com.marwadiuniversity.speaklabelrx1.utils.AlarmSoundManager
import com.marwadiuniversity.speaklabelrx1.utils.AlarmToneService
import com.marwadiuniversity.speaklabelrx1.utils.AnimationHelper
import com.marwadiuniversity.speaklabelrx1.utils.TtsManager
import com.marwadiuniversity.speaklabelrx1.utils.applyBouncyClick
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReminderNotificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReminderNotificationBinding
    private var medName: String = "Medication Reminder"
    private var dose: String = "Take as prescribed"
    private var medId: String = ""
    private var isReceiverRegistered = false

    private val timeTickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            updateDeviceTimeAndDate()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Allow activity to show over lockscreen and turn screen on
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        binding = ActivityReminderNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        medName = intent.getStringExtra("med_name") ?: "Medication Reminder"
        dose = intent.getStringExtra("dose") ?: "Take as prescribed"
        medId = intent.getStringExtra("med_id") ?: ""
        binding.tvNotificationBody.text = "$medName\n$dose"

        // Initialize clock, date, and notification timestamps from the device
        updateDeviceTimeAndDate()

        startLockscreenEntranceAnimations()
        setupButtons()

        // Start continuous alarm tone and vibration if not already active
        if (!AlarmToneService.isRinging && !AlarmSoundManager.isRinging) {
            AlarmToneService.startAlarm(this, medName, dose, medId)
        }

        // Read aloud with AI voice assistant
        binding.root.postDelayed({
            val reminderVoiceText = TtsManager.formatReminderSpeech(medName, dose)
            TtsManager.speak(this, reminderVoiceText)
        }, 600)
    }

    override fun onResume() {
        super.onResume()
        updateDeviceTimeAndDate()
        if (!isReceiverRegistered) {
            registerReceiver(timeTickReceiver, IntentFilter(Intent.ACTION_TIME_TICK))
            isReceiverRegistered = true
        }
    }

    override fun onPause() {
        super.onPause()
        if (isReceiverRegistered) {
            unregisterReceiver(timeTickReceiver)
            isReceiverRegistered = false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Ensure alarm sound is stopped if activity finishes
        AlarmToneService.stopAlarm(this)
        AlarmSoundManager.stopRinging()
    }

    /**
     * Dynamically synchronizes lockscreen clock, lockscreen date,
     * and reminder card timestamps with the device's current time and date.
     */
    private fun updateDeviceTimeAndDate() {
        val now = Date()

        // 1. Lockscreen Clock (Respects device 12-hour vs 24-hour setting)
        val is24Hour = android.text.format.DateFormat.is24HourFormat(this)
        val clockPattern = if (is24Hour) "HH:mm" else "h:mm"
        val clockFormatter = SimpleDateFormat(clockPattern, Locale.getDefault())
        binding.tvClock.text = clockFormatter.format(now)

        // 2. Lockscreen Date (Matches device date, e.g. "Wed, 30 Sep")
        val dateFormatter = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
        binding.tvDate.text = dateFormatter.format(now)

        // 3. Notification Card Header Timestamp (e.g. "11:05 PM" or "now")
        val time12hFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())
        val formattedTime = time12hFormatter.format(now)
        binding.tvNotifTimestamp.text = formattedTime

        // 4. Scheduled Time subtitle inside notification card
        binding.tvNotificationScheduledTime.text = "Scheduled for today • $formattedTime"
    }

    private fun setupButtons() {
        binding.btnClose.applyBouncyClick {
            AlarmToneService.stopAlarm(this)
            AlarmSoundManager.stopRinging()
            finish()
        }

        binding.btnSnooze.applyBouncyClick {
            // Stop continuous ringtone & vibration immediately
            AlarmToneService.snoozeAlarm(this, medName, dose, medId, 10)
            AlarmSoundManager.stopRinging()

            Toast.makeText(this, "⏰ Reminder Snoozed for 10 minutes", Toast.LENGTH_SHORT).show()
            TtsManager.speak(this, "Reminder snoozed for 10 minutes.")

            binding.cardNotification.animate()
                .translationX(1000f)
                .alpha(0f)
                .setDuration(300)
                .withEndAction { finish() }
                .start()
        }

        binding.btnTaken.applyBouncyClick {
            // Stop continuous ringtone & vibration immediately
            AlarmToneService.markTaken(this, medName, medId)
            AlarmSoundManager.stopRinging()

            Toast.makeText(this, "✓ Marked as Taken! Dose recorded successfully.", Toast.LENGTH_SHORT).show()
            val takenVoiceText = TtsManager.formatDoseTakenSpeech(medName)
            TtsManager.speak(this, takenVoiceText)

            binding.cardNotification.animate()
                .scaleX(0.85f)
                .scaleY(0.85f)
                .alpha(0f)
                .setDuration(350)
                .withEndAction { finish() }
                .start()
        }
    }

    private fun startLockscreenEntranceAnimations() {
        // Clock & Date fade in
        binding.ivLock.alpha = 0f
        binding.tvClock.alpha = 0f
        binding.tvDate.alpha = 0f

        binding.ivLock.animate().alpha(1f).setDuration(400).start()
        binding.tvClock.animate().alpha(1f).setDuration(450).setStartDelay(100).start()
        binding.tvDate.animate().alpha(1f).setDuration(450).setStartDelay(150).start()

        // Notification Banner drops down from top with realistic spring overshoot
        binding.cardNotification.alpha = 0f
        binding.cardNotification.translationY = -180f
        binding.cardNotification.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(550)
            .setStartDelay(200)
            .setInterpolator(OvershootInterpolator(1.6f))
            .withEndAction {
                // Subtle pulse on the 3D capsule icon
                AnimationHelper.startPulse(binding.ivNotifCapsule, targetScale = 1.08f, durationMs = 800L)
            }
            .start()

        // Action buttons pop in
        binding.buttonsRow.alpha = 0f
        binding.buttonsRow.translationY = 30f
        binding.buttonsRow.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(400)
            .setStartDelay(450)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }
}
