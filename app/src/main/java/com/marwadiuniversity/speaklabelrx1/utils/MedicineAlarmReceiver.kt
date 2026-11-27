package com.marwadiuniversity.speaklabelrx1.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.marwadiuniversity.speaklabelrx1.ReminderNotificationActivity

/**
 * BroadcastReceiver triggered by AlarmManager when a medicine reminder time is reached,
 * or when the device boots to restore all scheduled reminders.
 */
class MedicineAlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "MedicineAlarmReceiver"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        val action = intent.action
        Log.d(TAG, "MedicineAlarmReceiver received action: $action")

        when (action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                Log.d(TAG, "Device reboot completed. Rescheduling all medicine alarms...")
                AlarmSchedulerHelper.rescheduleAll(context)
            }

            AlarmSchedulerHelper.ACTION_TRIGGER_ALARM -> {
                val medName = intent.getStringExtra(AlarmSchedulerHelper.EXTRA_MED_NAME) ?: "Medication Reminder"
                val dose = intent.getStringExtra(AlarmSchedulerHelper.EXTRA_DOSE) ?: "1 tablet (After food)"
                val medId = intent.getStringExtra(AlarmSchedulerHelper.EXTRA_MED_ID) ?: ""

                Log.d(TAG, "Triggering alarm for: $medName ($dose)")

                // 1. Start continuous alarm ringtone & vibration in Foreground Service
                AlarmToneService.startAlarm(context, medName, dose, medId)

                // 2. Launch full-screen interactive ReminderNotificationActivity
                try {
                    val activityIntent = Intent(context, ReminderNotificationActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        putExtra("med_name", medName)
                        putExtra("dose", dose)
                        putExtra("med_id", medId)
                    }
                    context.startActivity(activityIntent)
                } catch (e: Exception) {
                    Log.e(TAG, "Could not directly start activity from receiver: ${e.message}")
                }
            }
        }
    }
}
