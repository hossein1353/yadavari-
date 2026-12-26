package com.example.alarm

object AlarmConstants {
    const val CHANNEL_ALARM_ID = "yadavari_alarm_channel_v1"
    const val CHANNEL_GENERAL_ID = "yadavari_general_channel_v1"

    const val ACTION_TRIGGER_ALARM = "com.aistudio.yadavari.ACTION_TRIGGER_ALARM"
    const val ACTION_STOP_ALARM = "com.aistudio.yadavari.ACTION_STOP_ALARM"
    const val ACTION_SNOOZE_ALARM = "com.aistudio.yadavari.ACTION_SNOOZE_ALARM"
    const val ACTION_COMPLETE_ALARM = "com.aistudio.yadavari.ACTION_COMPLETE_ALARM"

    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_DESCRIPTION = "extra_description"
    const val EXTRA_LOCATION = "extra_location"
    const val EXTRA_CATEGORY = "extra_category"
    const val EXTRA_HAS_ALARM = "extra_has_alarm"
    const val EXTRA_SOUND_ENABLED = "extra_sound_enabled"
    const val EXTRA_VIBRATE_ENABLED = "extra_vibrate_enabled"
    const val EXTRA_SNOOZE_MINUTES = "extra_snooze_minutes"
    const val EXTRA_JALALI_DATE_STR = "extra_jalali_date_str"
    const val EXTRA_TIME_STR = "extra_time_str"
    const val EXTRA_DURATION_SECONDS = "extra_duration_seconds"
    const val EXTRA_FULL_SCREEN = "extra_full_screen"
    const val EXTRA_IS_TEST = "extra_is_test"

    const val TEST_ALARM_ID = -9999L
}
