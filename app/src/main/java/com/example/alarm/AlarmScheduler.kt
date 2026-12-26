package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.example.MainActivity
import com.example.data.ReminderEntity
import com.example.util.JalaliCalendar
import com.example.util.PersianFormat

class AlarmScheduler(private val context: Context) {

    private val alarmManager: AlarmManager? =
        context.getSystemService(AlarmManager::class.java)

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager?.canScheduleExactAlarms() ?: false
        } else {
            true
        }
    }

    fun buildExactAlarmSettingsIntent(): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        } else {
            null
        }
    }

    fun schedule(reminder: ReminderEntity) {
        val triggerAt = reminder.alarmTriggerMillis
        if (triggerAt <= System.currentTimeMillis() - 5_000L) return

        val effectiveTrigger = maxOf(triggerAt, System.currentTimeMillis() + 1_500L)
        scheduleRaw(
            reminderId = reminder.id,
            triggerAtMillis = effectiveTrigger,
            title = reminder.title,
            description = reminder.description,
            location = reminder.location,
            category = reminder.category,
            jalaliDateStr = reminder.jalaliDate.formatLong(true),
            timeStr = PersianFormat.formatTime(reminder.hour, reminder.minute, true),
            hasAlarm = reminder.hasAlarm,
            soundEnabled = reminder.soundEnabled,
            vibrateEnabled = reminder.vibrateEnabled,
            snoozeMinutes = reminder.snoozeMinutes,
            isTest = false
        )
    }

    fun scheduleSnooze(
        reminderId: Long,
        title: String,
        description: String,
        location: String,
        category: String,
        jalaliDateStr: String,
        snoozeMinutes: Int,
        hasAlarm: Boolean,
        isTest: Boolean = false
    ) {
        val triggerAt = System.currentTimeMillis() + snoozeMinutes * 60_000L
        val timeStr = PersianFormat.formatTimeFromMillis(triggerAt, true)
        scheduleRaw(
            reminderId = reminderId,
            triggerAtMillis = triggerAt,
            title = title,
            description = description,
            location = location,
            category = category,
            jalaliDateStr = jalaliDateStr,
            timeStr = timeStr,
            hasAlarm = hasAlarm,
            soundEnabled = true,
            vibrateEnabled = true,
            snoozeMinutes = snoozeMinutes,
            isTest = isTest
        )
    }

    fun scheduleTestAlarm(delaySeconds: Int = 5) {
        val triggerAt = System.currentTimeMillis() + delaySeconds * 1_000L
        val today = JalaliCalendar.today()
        scheduleRaw(
            reminderId = AlarmConstants.TEST_ALARM_ID,
            triggerAtMillis = triggerAt,
            title = "آزمایش آلارم یادآوری",
            description = "این آلارم آزمایشی نشان می‌دهد که گوشی حتی هنگام خاموش بودن صفحه نمایش به درستی زنگ می‌زند.",
            location = "تنظیمات یادآوری",
            category = "PERSONAL",
            jalaliDateStr = today.formatFull(true),
            timeStr = PersianFormat.formatTimeFromMillis(triggerAt, true),
            hasAlarm = true,
            soundEnabled = true,
            vibrateEnabled = true,
            snoozeMinutes = 5,
            isTest = true
        )
    }

    private fun scheduleRaw(
        reminderId: Long,
        triggerAtMillis: Long,
        title: String,
        description: String,
        location: String,
        category: String,
        jalaliDateStr: String,
        timeStr: String,
        hasAlarm: Boolean,
        soundEnabled: Boolean,
        vibrateEnabled: Boolean,
        snoozeMinutes: Int,
        isTest: Boolean
    ) {
        val manager = alarmManager ?: return
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmConstants.ACTION_TRIGGER_ALARM
            putExtra(AlarmConstants.EXTRA_REMINDER_ID, reminderId)
            putExtra(AlarmConstants.EXTRA_TITLE, title)
            putExtra(AlarmConstants.EXTRA_DESCRIPTION, description)
            putExtra(AlarmConstants.EXTRA_LOCATION, location)
            putExtra(AlarmConstants.EXTRA_CATEGORY, category)
            putExtra(AlarmConstants.EXTRA_JALALI_DATE_STR, jalaliDateStr)
            putExtra(AlarmConstants.EXTRA_TIME_STR, timeStr)
            putExtra(AlarmConstants.EXTRA_HAS_ALARM, hasAlarm)
            putExtra(AlarmConstants.EXTRA_SOUND_ENABLED, soundEnabled)
            putExtra(AlarmConstants.EXTRA_VIBRATE_ENABLED, vibrateEnabled)
            putExtra(AlarmConstants.EXTRA_SNOOZE_MINUTES, snoozeMinutes)
            putExtra(AlarmConstants.EXTRA_IS_TEST, isTest)
        }

        val requestCode = NotificationHelper.notificationIdFor(reminderId)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (hasAlarm && canScheduleExactAlarms()) {
                // setAlarmClock wakes the device out of Doze mode even when screen is off
                val showIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val showPendingIntent = PendingIntent.getActivity(
                    context,
                    requestCode + 50_000,
                    showIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showPendingIntent)
                manager.setAlarmClock(info, pendingIntent)
            } else if (canScheduleExactAlarms()) {
                manager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                manager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            manager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun cancel(reminderId: Long) {
        val manager = alarmManager ?: return
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmConstants.ACTION_TRIGGER_ALARM
        }
        val requestCode = NotificationHelper.notificationIdFor(reminderId)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            manager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
        NotificationHelper.cancelNotification(context, reminderId)
    }
}
