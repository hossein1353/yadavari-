package com.example.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.ThemeMode
import com.example.data.UserPreferences
import com.example.ui.theme.SuccessEmerald
import com.example.util.PersianFormat
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    hasNotificationPermission: Boolean,
    hasExactAlarmPermission: Boolean,
    isExportingApk: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onRequestExactAlarmPermission: () -> Unit,
    onPickAlarmRingtone: () -> Unit,
    onResetAlarmRingtone: () -> Unit,
    onAlarmVolumeChange: (Int) -> Unit,
    onTestAlarm: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onPersianDigitsChange: (Boolean) -> Unit,
    onDefaultAlarmChange: (Boolean) -> Unit,
    onDefaultSoundChange: (Boolean) -> Unit,
    onDefaultVibrateChange: (Boolean) -> Unit,
    onFullScreenAlarmChange: (Boolean) -> Unit,
    onDefaultSnoozeChange: (Int) -> Unit,
    onAlarmDurationChange: (Int) -> Unit,
    onShowOccasionsChange: (Boolean) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onShareApk: () -> Unit,
    onSaveApk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val usePersianDigits = preferences.usePersianDigits

    var sliderVolume by remember(preferences.alarmVolumePercent) {
        mutableFloatStateOf(preferences.alarmVolumePercent.toFloat())
    }
    var isPreviewPlaying by remember { mutableStateOf(false) }
    var previewPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val stopPreview: () -> Unit = {
        try {
            previewPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {
        }
        previewPlayer = null
        isPreviewPlaying = false
    }

    val startPreview: () -> Unit = {
        stopPreview()
        val vol = (sliderVolume.roundToInt().coerceIn(0, 100)) / 100f
        val candidates = buildList {
            if (preferences.alarmRingtoneUri.isNotBlank()) {
                runCatching { Uri.parse(preferences.alarmRingtoneUri) }.getOrNull()?.let(::add)
            }
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)?.let(::add)
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)?.let(::add)
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)?.let(::add)
        }.distinct()

        for (uri in candidates) {
            try {
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(context, uri)
                    setVolume(vol, vol)
                    isLooping = true
                    prepare()
                    start()
                }
                previewPlayer = player
                isPreviewPlaying = true
                break
            } catch (_: Exception) {
                // Try next fallback URI
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { stopPreview() }
    }

    val displayRingtoneTitle = remember(preferences.alarmRingtoneUri, preferences.alarmRingtoneTitle) {
        if (preferences.alarmRingtoneTitle.isNotBlank()) {
            preferences.alarmRingtoneTitle
        } else {
            val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            runCatching {
                defaultUri?.let { RingtoneManager.getRingtone(context, it)?.getTitle(context) }
            }.getOrNull().takeUnless { it.isNullOrBlank() } ?: "زنگ پیش‌فرض آلارم گوشی"
        }
    }

    val volumePercentInt = sliderVolume.roundToInt().coerceIn(0, 100)
    val volumeIcon = when {
        volumePercentInt == 0 -> Icons.AutoMirrored.Rounded.VolumeOff
        volumePercentInt < 50 -> Icons.AutoMirrored.Rounded.VolumeDown
        else -> Icons.AutoMirrored.Rounded.VolumeUp
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen-off alarm health & test card
        item {
            SettingsCard(title = "وضعیت آلارم در صفحه خاموش") {
                PermissionRow(
                    title = "مجوز اعلان‌ها",
                    granted = hasNotificationPermission,
                    onFix = onRequestNotificationPermission
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PermissionRow(
                    title = "مجوز آلارم‌های دقیق (Doze)",
                    granted = hasExactAlarmPermission,
                    onFix = onRequestExactAlarmPermission
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "برای اطمینان، دکمه زیر را بزنید و بلافاصله صفحه گوشی را خاموش کنید؛ آلارم ۵ ثانیه دیگر به صدا درمی‌آید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = {
                        stopPreview()
                        onTestAlarm()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("settings_test_alarm_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("آزمایش آلارم (۵ ثانیه دیگر)")
                }
            }
        }

        // Alarm Ringtone & Volume Settings Card
        item {
            SettingsCard(title = "زنگ و بلندی صدای آلارم") {
                // Ringtone selector row
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            stopPreview()
                            onPickAlarmRingtone()
                        }
                        .testTag("pick_alarm_ringtone_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "انتخاب زنگ از آلارم‌های گوشی",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = displayRingtoneTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "انتخاب زنگ",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Preview & reset buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = { if (isPreviewPlaying) stopPreview() else startPreview() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("preview_alarm_ringtone_button")
                    ) {
                        Icon(
                            imageVector = if (isPreviewPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPreviewPlaying) "توقف پخش" else "پخش آزمایشی زنگ")
                    }

                    if (preferences.alarmRingtoneUri.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                stopPreview()
                                onResetAlarmRingtone()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reset_alarm_ringtone_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("پیش‌فرض")
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Volume Slider & Quick +/- Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = volumeIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "میزان صدای آلارم",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "${PersianFormat.formatNumber(volumePercentInt, usePersianDigits)}٪",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                .testTag("alarm_volume_value_text")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            val next = (volumePercentInt - 10).coerceAtLeast(0)
                            sliderVolume = next.toFloat()
                            val v = next / 100f
                            previewPlayer?.setVolume(v, v)
                            onAlarmVolumeChange(next)
                        },
                        modifier = Modifier.testTag("alarm_volume_decrease_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeDown, contentDescription = "کاهش صدا")
                    }

                    Slider(
                        value = sliderVolume,
                        onValueChange = { newVal ->
                            sliderVolume = newVal
                            val v = (newVal.roundToInt().coerceIn(0, 100)) / 100f
                            previewPlayer?.setVolume(v, v)
                        },
                        onValueChangeFinished = {
                            onAlarmVolumeChange(sliderVolume.roundToInt().coerceIn(0, 100))
                        },
                        valueRange = 0f..100f,
                        steps = 9,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("alarm_volume_slider")
                    )

                    FilledTonalIconButton(
                        onClick = {
                            val next = (volumePercentInt + 10).coerceAtMost(100)
                            sliderVolume = next.toFloat()
                            val v = next / 100f
                            previewPlayer?.setVolume(v, v)
                            onAlarmVolumeChange(next)
                        },
                        modifier = Modifier.testTag("alarm_volume_increase_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "افزایش صدا")
                    }
                }

                Text(
                    text = if (volumePercentInt == 0) {
                        "صدا روی صفر است؛ آلارم فقط با لرزش و نمایش تمام‌صفحه هشدار می‌دهد."
                    } else {
                        "شدت صدای انتخاب‌شده هنگام پخش زنگ آلارم در یادآوری‌ها و صفحه قفل اعمال می‌شود."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Default alarm settings
        item {
            SettingsCard(title = "تنظیمات پیش‌فرض آلارم") {
                SwitchRow(
                    icon = Icons.Rounded.Alarm,
                    title = "فعال بودن آلارم برای یادآوری‌های جدید",
                    checked = preferences.defaultAlarmEnabled,
                    onCheckedChange = onDefaultAlarmChange
                )
                SwitchRow(
                    icon = Icons.Rounded.VolumeUp,
                    title = "پخش صدا",
                    checked = preferences.defaultSoundEnabled,
                    onCheckedChange = onDefaultSoundChange
                )
                SwitchRow(
                    icon = Icons.Rounded.Vibration,
                    title = "لرزش گوشی",
                    checked = preferences.defaultVibrateEnabled,
                    onCheckedChange = onDefaultVibrateChange
                )
                SwitchRow(
                    icon = Icons.Rounded.Alarm,
                    title = "نمایش تمام‌صفحه روی صفحه قفل",
                    checked = preferences.fullScreenAlarmEnabled,
                    onCheckedChange = onFullScreenAlarmChange
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text("مدت تعویق پیش‌فرض", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 15, 30).forEach { mins ->
                        FilterChip(
                            selected = preferences.defaultSnoozeMinutes == mins,
                            onClick = { onDefaultSnoozeChange(mins) },
                            label = { Text("${PersianFormat.formatNumber(mins, usePersianDigits)} دقیقه") }
                        )
                    }
                }

                Text("حداکثر مدت پخش آلارم", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30 to "۳۰ ثانیه", 60 to "۱ دقیقه", 120 to "۲ دقیقه").forEach { (sec, label) ->
                        FilterChip(
                            selected = preferences.alarmDurationSeconds == sec,
                            onClick = { onAlarmDurationChange(sec) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        // Display & Calendar
        item {
            SettingsCard(title = "ظاهر و تقویم هجری شمسی") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("پوسته نرم‌افزار", style = MaterialTheme.typography.titleSmall)
                }
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { idx, mode ->
                        SegmentedButton(
                            selected = preferences.themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = ThemeMode.entries.size)
                        ) {
                            Text(mode.label, maxLines = 1)
                        }
                    }
                }
                SwitchRow(
                    icon = Icons.Rounded.Numbers,
                    title = "نمایش اعداد فارسی (۰۱۲۳...)",
                    checked = preferences.usePersianDigits,
                    onCheckedChange = onPersianDigitsChange
                )
                SwitchRow(
                    icon = Icons.Rounded.Celebration,
                    title = "نمایش مناسبت‌های تقویم ایرانی",
                    checked = preferences.showIranianOccasions,
                    onCheckedChange = onShowOccasionsChange
                )
            }
        }

        // Backup & Restore (SAF JSON)
        item {
            SettingsCard(title = "پشتیبان‌گیری و بازیابی اطلاعات") {
                Text(
                    text = "می‌توانید از تمام کارها و قرارهای خود فایل پشتیبان (JSON) ذخیره کرده و در زمان نیاز بازیابی کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = onExportBackup,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_backup_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("خروجی پشتیبان")
                    }
                    FilledTonalButton(
                        onClick = onImportBackup,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("import_backup_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("بازیابی فایل")
                    }
                }
            }
        }

        // Export / Share Installed APK Card
        item {
            SettingsCard(title = "ایجاد و ارسال فایل APK") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Android,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = "فایل نصب (APK) همین نسخه از برنامه را ایجاد کرده و روی گوشی ذخیره کنید یا مستقیماً برای دوستانتان بفرستید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = onShareApk,
                    enabled = !isExportingApk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("create_and_share_apk_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (isExportingApk) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("در حال آماده‌سازی فایل APK...")
                    } else {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ایجاد و ارسال فایل APK")
                    }
                }

                FilledTonalButton(
                    onClick = onSaveApk,
                    enabled = !isExportingApk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_apk_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ذخیره فایل APK در گوشی")
                }
            }
        }

        // About & Designer Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = "یادآوری",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "نسخه ${PersianFormat.toPersianDigits(BuildConfig.VERSION_NAME)} • تقویم هجری شمسی با آلارم دقیق",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = "طراح:حسین اسدی",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

@Composable
private fun PermissionRow(
    title: String,
    granted: Boolean,
    onFix: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = if (granted) SuccessEmerald else MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
        }
        if (granted) {
            Text(
                text = "فعال",
                style = MaterialTheme.typography.labelMedium,
                color = SuccessEmerald
            )
        } else {
            TextButton(onClick = onFix) {
                Text("فعال‌سازی")
            }
        }
    }
}

@Composable
private fun SwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
