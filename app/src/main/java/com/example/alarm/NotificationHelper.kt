package com.example.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.util.PersianFormat

object NotificationHelper {

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val alarmChannel = NotificationChannel(
            AlarmConstants.CHANNEL_ALARM_ID,
            context.getString(R.string.notification_channel_alarm_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_alarm_desc)
            enableLights(true)
            lightColor = ContextCompat.getColor(context, android.R.color.holo_orange_light)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 600, 350, 600)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setBypassDnd(true)
            // Sound is played directly by AlarmService with USAGE_ALARM so it loops smoothly
            setSound(null, null)
        }

        val generalSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val generalAudioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val generalChannel = NotificationChannel(
            AlarmConstants.CHANNEL_GENERAL_ID,
            context.getString(R.string.notification_channel_general_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_general_desc)
            enableLights(true)
            enableVibration(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(generalSound, generalAudioAttributes)
        }

        manager.createNotificationChannel(alarmChannel)
        manager.createNotificationChannel(generalChannel)
    }

    fun notificationIdFor(reminderId: Long): Int {
        return ((reminderId and 0x7FFFFFFFL) % 1_000_000L).toInt() + 1000
    }

    fun buildAlarmNotification(
        context: Context,
        reminderId: Long,
        title: String,
        description: String,
        location: String,
        category: String,
        jalaliDateStr: String,
        timeStr: String,
        snoozeMinutes: Int,
        fullScreen: Boolean,
        isTest: Boolean
    ): Notification {
        val reqBase = notificationIdFor(reminderId) * 10

        val fullScreenIntent = Intent(context, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(AlarmConstants.EXTRA_REMINDER_ID, reminderId)
            putExtra(AlarmConstants.EXTRA_TITLE, title)
            putExtra(AlarmConstants.EXTRA_DESCRIPTION, description)
            putExtra(AlarmConstants.EXTRA_LOCATION, location)
            putExtra(AlarmConstants.EXTRA_CATEGORY, category)
            putExtra(AlarmConstants.EXTRA_JALALI_DATE_STR, jalaliDateStr)
            putExtra(AlarmConstants.EXTRA_TIME_STR, timeStr)
            putExtra(AlarmConstants.EXTRA_SNOOZE_MINUTES, snoozeMinutes)
            putExtra(AlarmConstants.EXTRA_IS_TEST, isTest)
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            reqBase + 1,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(context, AlarmActionReceiver::class.java).apply {
            action = AlarmConstants.ACTION_STOP_ALARM
            putExtra(AlarmConstants.EXTRA_REMINDER_ID, reminderId)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            reqBase + 2,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, AlarmActionReceiver::class.java).apply {
            action = AlarmConstants.ACTION_SNOOZE_ALARM
            putExtra(AlarmConstants.EXTRA_REMINDER_ID, reminderId)
            putExtra(AlarmConstants.EXTRA_TITLE, title)
            putExtra(AlarmConstants.EXTRA_DESCRIPTION, description)
            putExtra(AlarmConstants.EXTRA_LOCATION, location)
            putExtra(AlarmConstants.EXTRA_CATEGORY, category)
            putExtra(AlarmConstants.EXTRA_JALALI_DATE_STR, jalaliDateStr)
            putExtra(AlarmConstants.EXTRA_SNOOZE_MINUTES, snoozeMinutes)
            putExtra(AlarmConstants.EXTRA_IS_TEST, isTest)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            reqBase + 3,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeLabel = "تعویق ${PersianFormat.formatNumber(snoozeMinutes)} دقیقه"

        val bodyText = buildString {
            if (jalaliDateStr.isNotBlank()) append(jalaliDateStr)
            if (timeStr.isNotBlank()) {
                if (isNotEmpty()) append(" • ")
                append(timeStr)
            }
            if (location.isNotBlank()) {
                if (isNotEmpty()) append(" • ")
                append(location)
            }
            if (description.isNotBlank()) {
                if (isNotEmpty()) append("\n")
                append(description)
            }
        }.ifBlank { "زمان یادآوری شما فرا رسیده است" }

        val builder = NotificationCompat.Builder(context, AlarmConstants.CHANNEL_ALARM_ID)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(title.ifBlank { "یادآوری" })
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(fullScreenPendingIntent)
            .addAction(0, "خاموش کردن", dismissPendingIntent)
            .addAction(0, snoozeLabel, snoozePendingIntent)

        if (fullScreen) {
            builder.setFullScreenIntent(fullScreenPendingIntent, true)
        }

        if (!isTest) {
            val completeIntent = Intent(context, AlarmActionReceiver::class.java).apply {
                action = AlarmConstants.ACTION_COMPLETE_ALARM
                putExtra(AlarmConstants.EXTRA_REMINDER_ID, reminderId)
            }
            val completePendingIntent = PendingIntent.getBroadcast(
                context,
                reqBase + 4,
                completeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "انجام شد", completePendingIntent)
        }

        return builder.build()
    }

    fun showGeneralReminderNotification(
        context: Context,
        reminderId: Long,
        title: String,
        description: String,
        location: String,
        jalaliDateStr: String,
        timeStr: String,
        snoozeMinutes: Int,
        isTest: Boolean = false
    ) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val reqBase = notificationIdFor(reminderId) * 10

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            reqBase + 5,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, AlarmActionReceiver::class.java).apply {
            action = AlarmConstants.ACTION_SNOOZE_ALARM
            putExtra(AlarmConstants.EXTRA_REMINDER_ID, reminderId)
            putExtra(AlarmConstants.EXTRA_TITLE, title)
            putExtra(AlarmConstants.EXTRA_DESCRIPTION, description)
            putExtra(AlarmConstants.EXTRA_LOCATION, location)
            putExtra(AlarmConstants.EXTRA_JALALI_DATE_STR, jalaliDateStr)
            putExtra(AlarmConstants.EXTRA_SNOOZE_MINUTES, snoozeMinutes)
            putExtra(AlarmConstants.EXTRA_HAS_ALARM, false)
            putExtra(AlarmConstants.EXTRA_IS_TEST, isTest)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            reqBase + 6,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = buildString {
            if (jalaliDateStr.isNotBlank()) append(jalaliDateStr)
            if (timeStr.isNotBlank()) {
                if (isNotEmpty()) append(" • ")
                append(timeStr)
            }
            if (location.isNotBlank()) {
                if (isNotEmpty()) append("\n")
                append("مکان: $location")
            }
            if (description.isNotBlank()) {
                if (isNotEmpty()) append("\n")
                append(description)
            }
        }.ifBlank { "یادآوری شما سر رسید" }

        val builder = NotificationCompat.Builder(context, AlarmConstants.CHANNEL_GENERAL_ID)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(title.ifBlank { "یادآوری" })
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(0, "تعویق ${PersianFormat.formatNumber(snoozeMinutes)} دقیقه", snoozePendingIntent)

        if (!isTest) {
            val completeIntent = Intent(context, AlarmActionReceiver::class.java).apply {
                action = AlarmConstants.ACTION_COMPLETE_ALARM
                putExtra(AlarmConstants.EXTRA_REMINDER_ID, reminderId)
            }
            val completePendingIntent = PendingIntent.getBroadcast(
                context,
                reqBase + 7,
                completeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "انجام شد", completePendingIntent)
        }

        try {
            manager.notify(notificationIdFor(reminderId), builder.build())
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted yet on Android 13+
        }
    }

    fun cancelNotification(context: Context, reminderId: Long) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.cancel(notificationIdFor(reminderId))
    }
}
