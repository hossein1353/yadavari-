package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.YadavariApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(AlarmConstants.EXTRA_REMINDER_ID, -1L)
        val app = context.applicationContext as YadavariApp

        // Stop active AlarmService immediately
        val stopIntent = Intent(context, AlarmService::class.java).apply {
            action = AlarmConstants.ACTION_STOP_ALARM
        }
        try {
            context.stopService(stopIntent)
        } catch (_: Exception) {
        }
        if (reminderId != -1L) {
            NotificationHelper.cancelNotification(context, reminderId)
        }

        when (intent.action) {
            AlarmConstants.ACTION_SNOOZE_ALARM -> {
                val title = intent.getStringExtra(AlarmConstants.EXTRA_TITLE) ?: "یادآوری"
                val description = intent.getStringExtra(AlarmConstants.EXTRA_DESCRIPTION) ?: ""
                val location = intent.getStringExtra(AlarmConstants.EXTRA_LOCATION) ?: ""
                val category = intent.getStringExtra(AlarmConstants.EXTRA_CATEGORY) ?: "PERSONAL"
                val jalaliDateStr = intent.getStringExtra(AlarmConstants.EXTRA_JALALI_DATE_STR) ?: ""
                val snoozeMinutes = intent.getIntExtra(AlarmConstants.EXTRA_SNOOZE_MINUTES, 10)
                val hasAlarm = intent.getBooleanExtra(AlarmConstants.EXTRA_HAS_ALARM, true)
                val isTest = intent.getBooleanExtra(AlarmConstants.EXTRA_IS_TEST, false)
                app.alarmScheduler.scheduleSnooze(
                    reminderId = reminderId,
                    title = title,
                    description = description,
                    location = location,
                    category = category,
                    jalaliDateStr = jalaliDateStr,
                    snoozeMinutes = snoozeMinutes,
                    hasAlarm = hasAlarm,
                    isTest = isTest
                )
            }
            AlarmConstants.ACTION_COMPLETE_ALARM -> {
                if (reminderId > 0L) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            app.repository.markCompletedById(reminderId)
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            }
        }
    }
}
