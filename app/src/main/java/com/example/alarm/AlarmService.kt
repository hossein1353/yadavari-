package com.example.alarm

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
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
import android.os.VibratorManager
import com.example.YadavariApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlarmService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var autoStopRunnable: Runnable? = null
    private var activeReminderId: Long = -1L

    @Volatile
    private var isStopped: Boolean = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == AlarmConstants.ACTION_STOP_ALARM) {
            stopAlarmAndSelf()
            return START_NOT_STICKY
        }

        isStopped = false
        NotificationHelper.createChannels(this)

        val reminderId = intent?.getLongExtra(AlarmConstants.EXTRA_REMINDER_ID, -1L) ?: -1L
        val title = intent?.getStringExtra(AlarmConstants.EXTRA_TITLE) ?: "یادآوری"
        val description = intent?.getStringExtra(AlarmConstants.EXTRA_DESCRIPTION) ?: ""
        val location = intent?.getStringExtra(AlarmConstants.EXTRA_LOCATION) ?: ""
        val category = intent?.getStringExtra(AlarmConstants.EXTRA_CATEGORY) ?: "PERSONAL"
        val jalaliDateStr = intent?.getStringExtra(AlarmConstants.EXTRA_JALALI_DATE_STR) ?: ""
        val timeStr = intent?.getStringExtra(AlarmConstants.EXTRA_TIME_STR) ?: ""
        val soundEnabled = intent?.getBooleanExtra(AlarmConstants.EXTRA_SOUND_ENABLED, true) ?: true
        val vibrateEnabled = intent?.getBooleanExtra(AlarmConstants.EXTRA_VIBRATE_ENABLED, true) ?: true
        val snoozeMinutes = intent?.getIntExtra(AlarmConstants.EXTRA_SNOOZE_MINUTES, 10) ?: 10
        val isTest = intent?.getBooleanExtra(AlarmConstants.EXTRA_IS_TEST, false) ?: false

        activeReminderId = reminderId

        val notification = NotificationHelper.buildAlarmNotification(
            context = this,
            reminderId = reminderId,
            title = title,
            description = description,
            location = location,
            category = category,
            jalaliDateStr = jalaliDateStr,
            timeStr = timeStr,
            snoozeMinutes = snoozeMinutes,
            fullScreen = true,
            isTest = isTest
        )

        val notifId = NotificationHelper.notificationIdFor(reminderId)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(notifId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(notifId, notification)
        }

        acquireWakeLock()
        stopAudioAndVibration()

        if (vibrateEnabled) {
            startAlarmVibration()
        }

        // Launch full-screen AlarmActivity as well if possible
        try {
            val activityIntent = Intent(this, AlarmActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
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
            startActivity(activityIntent)
        } catch (_: Exception) {
            // Android 10+ background activity launch restrictions are handled by fullScreenIntent
        }

        serviceScope.launch {
            val prefs = try {
                (application as YadavariApp).preferencesRepository.preferences.first()
            } catch (_: Exception) {
                null
            }
            val durationSec = prefs?.alarmDurationSeconds ?: 60
            val ringtoneUri = prefs?.alarmRingtoneUri ?: ""
            val volumePercent = prefs?.alarmVolumePercent ?: 85

            mainHandler.post {
                if (isStopped) return@post
                if (soundEnabled && volumePercent > 0) {
                    startAlarmSound(ringtoneUri, volumePercent)
                }
                autoStopRunnable?.let { mainHandler.removeCallbacks(it) }
                autoStopRunnable = Runnable { stopAlarmAndSelf() }
                mainHandler.postDelayed(autoStopRunnable!!, durationSec.coerceIn(20, 300) * 1_000L)
            }
        }

        return START_NOT_STICKY
    }

    private fun acquireWakeLock() {
        val pm = getSystemService(PowerManager::class.java) ?: return
        if (wakeLock?.isHeld == true) return
        @Suppress("DEPRECATION")
        wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "yadavari:alarm_service_wakelock"
        ).apply {
            setReferenceCounted(false)
            acquire(3 * 60_000L)
        }
    }

    private fun resolveAlarmUri(customUriString: String): Uri? {
        if (customUriString.isNotBlank()) {
            try {
                return Uri.parse(customUriString)
            } catch (_: Exception) {
            }
        }
        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
    }

    private fun startAlarmSound(customUriString: String, volumePercent: Int) {
        val volume = (volumePercent.coerceIn(0, 100) / 100f)
        val candidates = buildList {
            if (customUriString.isNotBlank()) {
                runCatching { Uri.parse(customUriString) }.getOrNull()?.let(::add)
            }
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)?.let(::add)
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)?.let(::add)
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)?.let(::add)
        }.distinct()

        for (alarmUri in candidates) {
            try {
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(applicationContext, alarmUri)
                    setVolume(volume, volume)
                    isLooping = true
                    prepare()
                    start()
                }
                mediaPlayer = player
                return
            } catch (_: Exception) {
                // Try next fallback alarm URI
            }
        }
    }

    private fun startAlarmVibration() {
        try {
            val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Vibrator::class.java)
            } ?: return

            vibrator = vib
            val pattern = longArrayOf(0, 700, 350, 700, 500)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(pattern, 0)
            }
        } catch (_: Exception) {
            // Vibration unavailable
        }
    }

    private fun stopAudioAndVibration() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }

        try {
            vibrator?.cancel()
        } catch (_: Exception) {
        } finally {
            vibrator = null
        }
    }

    private fun stopAlarmAndSelf() {
        isStopped = true
        autoStopRunnable?.let { mainHandler.removeCallbacks(it) }
        stopAudioAndVibration()
        if (activeReminderId != -1L) {
            NotificationHelper.cancelNotification(this, activeReminderId)
        }
        releaseWakeLock()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releaseWakeLock() {
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (_: Exception) {
        } finally {
            wakeLock = null
        }
    }

    override fun onDestroy() {
        isStopped = true
        autoStopRunnable?.let { mainHandler.removeCallbacks(it) }
        stopAudioAndVibration()
        releaseWakeLock()
        serviceScope.cancel()
        super.onDestroy()
    }
}
