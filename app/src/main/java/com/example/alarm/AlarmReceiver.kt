package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val powerManager = context.getSystemService(PowerManager::class.java)
        val wakeLock = powerManager?.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "yadavari:alarm_receiver_wakelock"
        )
        wakeLock?.acquire(15_000L)

        try {
            NotificationHelper.createChannels(context)

            val reminderId = intent.getLongExtra(AlarmConstants.EXTRA_REMINDER_ID, -1L)
            val title = intent.getStringExtra(AlarmConstants.EXTRA_TITLE) ?: "یادآوری"
            val description = intent.getStringExtra(AlarmConstants.EXTRA_DESCRIPTION) ?: ""
            val location = intent.getStringExtra(AlarmConstants.EXTRA_LOCATION) ?: ""
            val category = intent.getStringExtra(AlarmConstants.EXTRA_CATEGORY) ?: "PERSONAL"
            val jalaliDateStr = intent.getStringExtra(AlarmConstants.EXTRA_JALALI_DATE_STR) ?: ""
            val timeStr = intent.getStringExtra(AlarmConstants.EXTRA_TIME_STR) ?: ""
            val hasAlarm = intent.getBooleanExtra(AlarmConstants.EXTRA_HAS_ALARM, true)
            val soundEnabled = intent.getBooleanExtra(AlarmConstants.EXTRA_SOUND_ENABLED, true)
            val vibrateEnabled = intent.getBooleanExtra(AlarmConstants.EXTRA_VIBRATE_ENABLED, true)
            val snoozeMinutes = intent.getIntExtra(AlarmConstants.EXTRA_SNOOZE_MINUTES, 10)
            val isTest = intent.getBooleanExtra(AlarmConstants.EXTRA_IS_TEST, false)

            if (hasAlarm) {
                val serviceIntent = Intent(context, AlarmService::class.java).apply {
                    action = AlarmConstants.ACTION_TRIGGER_ALARM
                    putExtra(AlarmConstants.EXTRA_REMINDER_ID, reminderId)
                    putExtra(AlarmConstants.EXTRA_TITLE, title)
                    putExtra(AlarmConstants.EXTRA_DESCRIPTION, description)
                    putExtra(AlarmConstants.EXTRA_LOCATION, location)
                    putExtra(AlarmConstants.EXTRA_CATEGORY, category)
                    putExtra(AlarmConstants.EXTRA_JALALI_DATE_STR, jalaliDateStr)
                    putExtra(AlarmConstants.EXTRA_TIME_STR, timeStr)
                    putExtra(AlarmConstants.EXTRA_SOUND_ENABLED, soundEnabled)
                    putExtra(AlarmConstants.EXTRA_VIBRATE_ENABLED, vibrateEnabled)
                    putExtra(AlarmConstants.EXTRA_SNOOZE_MINUTES, snoozeMinutes)
                    putExtra(AlarmConstants.EXTRA_IS_TEST, isTest)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ContextCompat.startForegroundService(context, serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            } else {
                NotificationHelper.showGeneralReminderNotification(
                    context = context,
                    reminderId = reminderId,
                    title = title,
                    description = description,
                    location = location,
                    jalaliDateStr = jalaliDateStr,
                    timeStr = timeStr,
                    snoozeMinutes = snoozeMinutes,
                    isTest = isTest
                )
            }
        } finally {
            if (wakeLock?.isHeld == true) {
                wakeLock.release()
            }
        }
    }
}
