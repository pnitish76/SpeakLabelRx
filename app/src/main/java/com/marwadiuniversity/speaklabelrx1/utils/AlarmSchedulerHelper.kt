package com.marwadiuniversity.speaklabelrx1.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.marwadiuniversity.speaklabelrx1.ReminderNotificationActivity
import com.marwadiuniversity.speaklabelrx1.data.Medicine
import com.marwadiuniversity.speaklabelrx1.data.UserMedicineStore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

/**
 * Handles scheduling exact system alarms via Android AlarmManager.
 * Uses AlarmClockInfo for maximum reliability across Doze mode and lock screens.
 */
object AlarmSchedulerHelper {

    private const val TAG = "AlarmSchedulerHelper"

    const val ACTION_TRIGGER_ALARM = "com.marwadiuniversity.speaklabelrx1.ACTION_TRIGGER_ALARM"
    const val EXTRA_MED_NAME = "extra_med_name"
    const val EXTRA_DOSE = "extra_dose"
    const val EXTRA_MED_ID = "extra_med_id"

    /**
     * Schedules all reminder times for a medicine.
     */
    fun scheduleMedicineAlarms(context: Context, medicine: Medicine) {
        if (!medicine.isActive || medicine.isCompleted) return

        val times = if (medicine.reminderTimes.isNotEmpty()) {
            medicine.reminderTimes
        } else {
            listOf("08:00 AM", "08:00 PM")
        }

        for ((index, timeStr) in times.withIndex()) {
            val reqCode = abs((medicine.id.hashCode() * 31) + index)
            scheduleAlarmAtTime(
                context = context,
                medId = medicine.id,
                medName = medicine.name,
                dose = if (medicine.instructions.isNotBlank()) "${medicine.dose} (${medicine.instructions})" else medicine.dose,
                timeString = timeStr,
                requestCode = reqCode
            )
        }
    }

    /**
     * Schedules an exact alarm for a specific time string (e.g. "08:00 AM", "2:30 PM").
     */
    fun scheduleAlarmAtTime(
        context: Context,
        medId: String,
        medName: String,
        dose: String,
        timeString: String,
        requestCode: Int = abs(medName.hashCode())
    ) {
        val calendar = parseTimeStringToCalendar(timeString) ?: run {
            Log.e(TAG, "Failed to parse reminder time: $timeString")
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerTimeMs = calendar.timeInMillis

        // PendingIntent delivered to MedicineAlarmReceiver
        val receiverIntent = Intent(context, MedicineAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_ALARM
            putExtra(EXTRA_MED_ID, medId)
            putExtra(EXTRA_MED_NAME, medName)
            putExtra(EXTRA_DOSE, dose)
        }

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        val pendingIntent = PendingIntent.getBroadcast(context, requestCode, receiverIntent, flags)

        // Show Intent for AlarmClockInfo (shows in lockscreen & status bar)
        val showIntent = Intent(context, ReminderNotificationActivity::class.java).apply {
            putExtra("med_name", medName)
            putExtra("dose", dose)
        }
        val showPendingIntent = PendingIntent.getActivity(context, requestCode + 50000, showIntent, flags)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                val clockInfo = AlarmManager.AlarmClockInfo(triggerTimeMs, showPendingIntent)
                alarmManager.setAlarmClock(clockInfo, pendingIntent)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMs, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTimeMs, pendingIntent)
            }
            val formatted = SimpleDateFormat("EEE, d MMM yyyy 'at' h:mm a", Locale.getDefault()).format(calendar.time)
            Log.d(TAG, "Scheduled alarm for '$medName' at $formatted (ReqCode: $requestCode)")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set exact alarm: ${e.message}")
        }
    }

    /**
     * Snooze an alarm for the given minutes (default 10 minutes).
     */
    fun snoozeAlarm(
        context: Context,
        medId: String,
        medName: String,
        dose: String,
        snoozeMinutes: Int = 10
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerTimeMs = System.currentTimeMillis() + (snoozeMinutes * 60 * 1000L)
        val requestCode = abs((medName.hashCode() * 37) + 999)

        val receiverIntent = Intent(context, MedicineAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_ALARM
            putExtra(EXTRA_MED_ID, medId)
            putExtra(EXTRA_MED_NAME, medName)
            putExtra(EXTRA_DOSE, dose)
        }

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        val pendingIntent = PendingIntent.getBroadcast(context, requestCode, receiverIntent, flags)

        val showIntent = Intent(context, ReminderNotificationActivity::class.java).apply {
            putExtra("med_name", medName)
            putExtra("dose", dose)
        }
        val showPendingIntent = PendingIntent.getActivity(context, requestCode + 50000, showIntent, flags)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                val clockInfo = AlarmManager.AlarmClockInfo(triggerTimeMs, showPendingIntent)
                alarmManager.setAlarmClock(clockInfo, pendingIntent)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMs, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTimeMs, pendingIntent)
            }
            Log.d(TAG, "Snoozed alarm for '$medName' +$snoozeMinutes min")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set snooze alarm: ${e.message}")
        }
    }

    /**
     * Instantly schedule a test alarm (e.g. 5 seconds from now) so the user can verify
     * the notification, continuous ringing tone, and Taken/Snooze action flow.
     */
    fun scheduleTestAlarm(context: Context, medName: String, dose: String, delaySeconds: Int = 5) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerTimeMs = System.currentTimeMillis() + (delaySeconds * 1000L)
        val requestCode = 77777

        val receiverIntent = Intent(context, MedicineAlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER_ALARM
            putExtra(EXTRA_MED_ID, "test_id")
            putExtra(EXTRA_MED_NAME, medName)
            putExtra(EXTRA_DOSE, dose)
        }

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        val pendingIntent = PendingIntent.getBroadcast(context, requestCode, receiverIntent, flags)

        val showIntent = Intent(context, ReminderNotificationActivity::class.java).apply {
            putExtra("med_name", medName)
            putExtra("dose", dose)
        }
        val showPendingIntent = PendingIntent.getActivity(context, requestCode + 50000, showIntent, flags)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                val clockInfo = AlarmManager.AlarmClockInfo(triggerTimeMs, showPendingIntent)
                alarmManager.setAlarmClock(clockInfo, pendingIntent)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMs, pendingIntent)
            }
            Log.d(TAG, "Test alarm scheduled for $delaySeconds seconds from now.")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule test alarm: ${e.message}")
        }
    }

    /**
     * Reschedules all active medicine reminders (called on device boot).
     */
    fun rescheduleAll(context: Context) {
        val medicines = UserMedicineStore.getMedicines(context)
        for (med in medicines) {
            if (med.isActive && !med.isCompleted) {
                scheduleMedicineAlarms(context, med)
            }
        }
        Log.d(TAG, "Rescheduled ${medicines.size} medicine alarms successfully.")
    }

    private fun parseTimeStringToCalendar(timeString: String): Calendar? {
        val formats = arrayOf("h:mm a", "hh:mm a", "H:mm", "HH:mm")
        for (format in formats) {
            try {
                val sdf = SimpleDateFormat(format, Locale.getDefault())
                sdf.isLenient = false
                val parsedDate = sdf.parse(timeString.trim())
                if (parsedDate != null) {
                    val parsedCal = Calendar.getInstance().apply { time = parsedDate }
                    val hour = parsedCal.get(Calendar.HOUR_OF_DAY)
                    val minute = parsedCal.get(Calendar.MINUTE)

                    val now = Calendar.getInstance()
                    val target = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }

                    // If time has already passed today, schedule for tomorrow
                    if (target.before(now)) {
                        target.add(Calendar.DAY_OF_YEAR, 1)
                    }
                    return target
                }
            } catch (_: Exception) {}
        }
        return null
    }
}
