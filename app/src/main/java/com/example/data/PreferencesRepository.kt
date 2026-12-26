package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "yadavari_preferences")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val usePersianDigits: Boolean = true,
    val defaultAlarmEnabled: Boolean = true,
    val defaultSoundEnabled: Boolean = true,
    val defaultVibrateEnabled: Boolean = true,
    val defaultSnoozeMinutes: Int = 10,
    val showIranianOccasions: Boolean = true,
    val alarmDurationSeconds: Int = 60,
    val fullScreenAlarmEnabled: Boolean = true,
    val alarmRingtoneUri: String = "",
    val alarmRingtoneTitle: String = "",
    val alarmVolumePercent: Int = 85
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_PERSIAN_DIGITS = booleanPreferencesKey("use_persian_digits")
        val DEFAULT_ALARM = booleanPreferencesKey("default_alarm")
        val DEFAULT_SOUND = booleanPreferencesKey("default_sound")
        val DEFAULT_VIBRATE = booleanPreferencesKey("default_vibrate")
        val DEFAULT_SNOOZE = intPreferencesKey("default_snooze")
        val SHOW_OCCASIONS = booleanPreferencesKey("show_occasions")
        val ALARM_DURATION = intPreferencesKey("alarm_duration")
        val FULL_SCREEN_ALARM = booleanPreferencesKey("full_screen_alarm")
        val ALARM_RINGTONE_URI = stringPreferencesKey("alarm_ringtone_uri")
        val ALARM_RINGTONE_TITLE = stringPreferencesKey("alarm_ringtone_title")
        val ALARM_VOLUME_PERCENT = intPreferencesKey("alarm_volume_percent")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name),
            usePersianDigits = prefs[Keys.USE_PERSIAN_DIGITS] ?: true,
            defaultAlarmEnabled = prefs[Keys.DEFAULT_ALARM] ?: true,
            defaultSoundEnabled = prefs[Keys.DEFAULT_SOUND] ?: true,
            defaultVibrateEnabled = prefs[Keys.DEFAULT_VIBRATE] ?: true,
            defaultSnoozeMinutes = prefs[Keys.DEFAULT_SNOOZE] ?: 10,
            showIranianOccasions = prefs[Keys.SHOW_OCCASIONS] ?: true,
            alarmDurationSeconds = prefs[Keys.ALARM_DURATION] ?: 60,
            fullScreenAlarmEnabled = prefs[Keys.FULL_SCREEN_ALARM] ?: true,
            alarmRingtoneUri = prefs[Keys.ALARM_RINGTONE_URI] ?: "",
            alarmRingtoneTitle = prefs[Keys.ALARM_RINGTONE_TITLE] ?: "",
            alarmVolumePercent = (prefs[Keys.ALARM_VOLUME_PERCENT] ?: 85).coerceIn(0, 100)
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setUsePersianDigits(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_PERSIAN_DIGITS] = enabled }
    }

    suspend fun setDefaultAlarmEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DEFAULT_ALARM] = enabled }
    }

    suspend fun setDefaultSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DEFAULT_SOUND] = enabled }
    }

    suspend fun setDefaultVibrateEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DEFAULT_VIBRATE] = enabled }
    }

    suspend fun setDefaultSnoozeMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.DEFAULT_SNOOZE] = minutes }
    }

    suspend fun setShowIranianOccasions(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_OCCASIONS] = enabled }
    }

    suspend fun setFullScreenAlarmEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FULL_SCREEN_ALARM] = enabled }
    }

    suspend fun setAlarmDurationSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.ALARM_DURATION] = seconds }
    }

    suspend fun setAlarmRingtone(uri: String, title: String) {
        context.dataStore.edit {
            it[Keys.ALARM_RINGTONE_URI] = uri
            it[Keys.ALARM_RINGTONE_TITLE] = title
        }
    }

    suspend fun setAlarmVolumePercent(percent: Int) {
        context.dataStore.edit { it[Keys.ALARM_VOLUME_PERCENT] = percent.coerceIn(0, 100) }
    }
}
