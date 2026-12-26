package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.ReminderEditorSheet
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DateConverterScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.YearOverviewScreen
import com.example.util.ApkExporter
import com.example.util.JalaliCalendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YadavariRoot(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showExitDialog by remember { mutableStateOf(false) }
    var isExportingApk by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    var hasNotificationPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hasExactAlarmPermission by remember {
        mutableStateOf(viewModel.alarmScheduler.canScheduleExactAlarms())
    }

    // Re-check permissions whenever user returns from system settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission =
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                        PackageManager.PERMISSION_GRANTED
                hasExactAlarmPermission = viewModel.alarmScheduler.canScheduleExactAlarms()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
        viewModel.showMessage(
            if (granted) "مجوز اعلان‌ها فعال شد" else "برای دریافت آلارم، مجوز اعلان لازم است"
        )
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = viewModel.exportBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                    viewModel.showMessage("فایل پشتیبان با موفقیت ذخیره شد")
                } catch (_: Exception) {
                    viewModel.showMessage("خطا در ذخیره فایل پشتیبان")
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }
                    if (!json.isNullOrBlank()) {
                        viewModel.importBackupJson(json)
                    } else {
                        viewModel.showMessage("فایل انتخاب‌شده خالی است")
                    }
                } catch (_: Exception) {
                    viewModel.showMessage("خطا در خواندن فایل پشتیبان")
                }
            }
        }
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val pickedUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            if (pickedUri != null) {
                val title = runCatching {
                    RingtoneManager.getRingtone(context, pickedUri)?.getTitle(context)
                }.getOrNull().takeUnless { it.isNullOrBlank() } ?: "زنگ انتخاب‌شده"
                viewModel.setAlarmRingtone(pickedUri.toString(), title)
            } else {
                viewModel.setAlarmRingtone("", "")
            }
        }
    }

    val launchRingtonePicker: () -> Unit = {
        val defaultAlarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        val existingUri = state.preferences.alarmRingtoneUri
            .takeIf { it.isNotBlank() }
            ?.let { runCatching { Uri.parse(it) }.getOrNull() }
            ?: defaultAlarmUri

        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "انتخاب زنگ آلارم")
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
            putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, defaultAlarmUri)
            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
        }
        try {
            ringtonePickerLauncher.launch(intent)
        } catch (_: Exception) {
            viewModel.showMessage("امکان باز کردن لیست زنگ‌های گوشی وجود ندارد")
        }
    }

    val saveApkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isExportingApk = true
                try {
                    ApkExporter.copyInstalledApkToUri(context, uri)
                    viewModel.showMessage("فایل APK با موفقیت ذخیره شد")
                } catch (_: com.example.util.SplitApkException) {
                    viewModel.showMessage("این نسخه از فروشگاه به‌صورت چندتکه نصب شده است؛ لطفاً از فایل APK کامل استفاده کنید")
                } catch (_: Exception) {
                    viewModel.showMessage("خطا در ذخیره فایل APK")
                } finally {
                    isExportingApk = false
                }
            }
        }
    }

    val shareApk: () -> Unit = {
        scope.launch {
            isExportingApk = true
            try {
                val shareIntent = ApkExporter.createShareApkIntent(context)
                context.startActivity(shareIntent)
            } catch (_: com.example.util.SplitApkException) {
                viewModel.showMessage("این نسخه از فروشگاه به‌صورت چندتکه نصب شده است؛ لطفاً از فایل APK کامل استفاده کنید")
            } catch (_: Exception) {
                viewModel.showMessage("خطا در آماده‌سازی یا ارسال فایل APK")
            } finally {
                isExportingApk = false
            }
        }
    }

    // Back button returns to Today tab from secondary tabs
    BackHandler(enabled = state.currentTab != AppTab.TODAY) {
        viewModel.selectTab(AppTab.TODAY)
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearMessage()
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val requestExactAlarmPermission: () -> Unit = {
        viewModel.alarmScheduler.buildExactAlarmSettingsIntent()?.let { intent ->
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                viewModel.showMessage("تنظیمات آلارم دقیق در این دستگاه در دسترس نیست")
            }
        }
    }

    val tabIcons = remember {
        mapOf(
            AppTab.TODAY to (Icons.Rounded.Today to Icons.Outlined.Today),
            AppTab.CALENDAR to (Icons.Rounded.CalendarMonth to Icons.Outlined.CalendarMonth),
            AppTab.TASKS to (Icons.Rounded.Checklist to Icons.Outlined.Checklist),
            AppTab.CONVERTER to (Icons.Rounded.SwapHoriz to Icons.Rounded.SwapHoriz),
            AppTab.SETTINGS to (Icons.Rounded.Settings to Icons.Outlined.Settings)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWideScreen) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                            AppTab.entries.forEach { tab ->
                                val selected = state.currentTab == tab
                                val (activeIcon, inactiveIcon) = tabIcons.getValue(tab)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            if (selected) activeIcon else inactiveIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.designer_credit),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Box(
                                        modifier = Modifier.padding(6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.NotificationsActive,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = when (state.currentTab) {
                                            AppTab.TODAY -> stringResource(R.string.app_name)
                                            else -> state.currentTab.label
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showExitDialog = true },
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .testTag("exit_app_button")
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                                            contentDescription = "خروج از برنامه",
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        )
                    )
                },
                floatingActionButton = {
                    if (state.currentTab != AppTab.SETTINGS &&
                        state.currentTab != AppTab.CONVERTER &&
                        state.yearOverviewYear == null
                    ) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                val targetDate = if (state.currentTab == AppTab.CALENDAR) {
                                    state.selectedCalendarDate
                                } else {
                                    JalaliCalendar.today()
                                }
                                viewModel.openNewReminder(date = targetDate)
                            },
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("یادآوری جدید") },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_add_reminder")
                        )
                    }
                },
                bottomBar = {
                    if (!isWideScreen) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp,
                            shadowElevation = 6.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                            ) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 0.dp,
                                    windowInsets = WindowInsets(0, 0, 0, 0)
                                ) {
                                    AppTab.entries.forEach { tab ->
                                        val selected = state.currentTab == tab
                                        val (activeIcon, inactiveIcon) = tabIcons.getValue(tab)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(tab) },
                                            icon = {
                                                Icon(
                                                    if (selected) activeIcon else inactiveIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                        )
                                    }
                                }
                                // Persistent required designer credit footer at bottom of app
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .padding(vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.designer_credit),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.testTag("designer_credit_footer")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Crossfade(
                        targetState = state.currentTab,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp),
                        label = "tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            AppTab.TODAY -> TodayScreen(
                                reminders = state.allReminders,
                                nowMillis = nowMillis,
                                preferences = state.preferences,
                                needsNotificationPermission = !hasNotificationPermission,
                                needsExactAlarmPermission = !hasExactAlarmPermission,
                                onRequestNotificationPermission = requestNotificationPermission,
                                onRequestExactAlarmPermission = requestExactAlarmPermission,
                                onAddTask = { viewModel.openNewReminder(isAppointment = false) },
                                onAddAppointment = { viewModel.openNewReminder(isAppointment = true) },
                                onOpenDateInCalendar = { date ->
                                    viewModel.selectCalendarDate(date)
                                    viewModel.selectTab(AppTab.CALENDAR)
                                },
                                onToggleComplete = viewModel::toggleCompleted,
                                onToggleAlarm = viewModel::toggleAlarm,
                                onEditReminder = viewModel::openEditReminder
                            )

                            AppTab.CALENDAR -> {
                                val overviewYear = state.yearOverviewYear
                                if (overviewYear != null) {
                                    YearOverviewScreen(
                                        year = overviewYear,
                                        reminders = state.allReminders,
                                        usePersianDigits = state.preferences.usePersianDigits,
                                        onSelectYear = viewModel::openYearOverview,
                                        onBackToMonth = viewModel::closeYearOverview,
                                        onDayClick = viewModel::selectDateFromYearOverview
                                    )
                                } else {
                                    CalendarScreen(
                                        reminders = state.allReminders,
                                        selectedDate = state.selectedCalendarDate,
                                        displayedMonth = state.displayedCalendarMonth,
                                        nowMillis = nowMillis,
                                        preferences = state.preferences,
                                        onSelectDate = viewModel::selectCalendarDate,
                                        onShiftMonth = viewModel::shiftCalendarMonth,
                                        onJumpToToday = viewModel::jumpCalendarToToday,
                                        onOpenYearOverview = viewModel::openYearOverview,
                                        onAddOnDate = { date -> viewModel.openNewReminder(date = date) },
                                        onToggleComplete = viewModel::toggleCompleted,
                                        onToggleAlarm = viewModel::toggleAlarm,
                                        onEditReminder = viewModel::openEditReminder
                                    )
                                }
                            }

                            AppTab.TASKS -> TasksScreen(
                                reminders = state.allReminders,
                                nowMillis = nowMillis,
                                searchQuery = state.searchQuery,
                                activeFilter = state.taskFilter,
                                selectedCategory = state.selectedCategoryFilter,
                                preferences = state.preferences,
                                onSearchChange = viewModel::updateSearchQuery,
                                onSelectFilter = viewModel::selectTaskFilter,
                                onSelectCategory = viewModel::selectCategoryFilter,
                                onToggleComplete = viewModel::toggleCompleted,
                                onToggleAlarm = viewModel::toggleAlarm,
                                onEditReminder = viewModel::openEditReminder,
                                onDeleteReminder = viewModel::deleteReminder,
                                onClearCompleted = viewModel::deleteAllCompleted
                            )

                            AppTab.CONVERTER -> DateConverterScreen(
                                preferences = state.preferences,
                                onCreateReminderOnDate = { date ->
                                    viewModel.openNewReminder(date = date)
                                },
                                onCopyMessage = viewModel::showMessage
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                preferences = state.preferences,
                                hasNotificationPermission = hasNotificationPermission,
                                hasExactAlarmPermission = hasExactAlarmPermission,
                                isExportingApk = isExportingApk,
                                onRequestNotificationPermission = requestNotificationPermission,
                                onRequestExactAlarmPermission = requestExactAlarmPermission,
                                onPickAlarmRingtone = launchRingtonePicker,
                                onResetAlarmRingtone = { viewModel.setAlarmRingtone("", "") },
                                onAlarmVolumeChange = viewModel::setAlarmVolumePercent,
                                onTestAlarm = {
                                    if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    viewModel.scheduleTestAlarm()
                                },
                                onThemeModeChange = viewModel::setThemeMode,
                                onPersianDigitsChange = viewModel::setUsePersianDigits,
                                onDefaultAlarmChange = viewModel::setDefaultAlarmEnabled,
                                onDefaultSoundChange = viewModel::setDefaultSoundEnabled,
                                onDefaultVibrateChange = viewModel::setDefaultVibrateEnabled,
                                onFullScreenAlarmChange = viewModel::setFullScreenAlarmEnabled,
                                onDefaultSnoozeChange = viewModel::setDefaultSnoozeMinutes,
                                onAlarmDurationChange = viewModel::setAlarmDurationSeconds,
                                onShowOccasionsChange = viewModel::setShowIranianOccasions,
                                onExportBackup = {
                                    val stamp = JalaliCalendar.today().toIsoString().replace("/", "-")
                                    exportLauncher.launch("yadavari-backup-$stamp.json")
                                },
                                onImportBackup = {
                                    importLauncher.launch(arrayOf("application/json", "*/*"))
                                },
                                onShareApk = shareApk,
                                onSaveApk = {
                                    saveApkLauncher.launch(ApkExporter.defaultFileName())
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary
                )
            },
            title = { Text("خروج از برنامه") },
            text = {
                Text("آیا می‌خواهید از نرم‌افزار یادآوری خارج شوید؟ آلارم‌های ثبت‌شده همچنان فعال باقی می‌مانند.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        activity?.finishAffinity()
                    },
                    modifier = Modifier.testTag("confirm_exit_app_button")
                ) {
                    Text("خروج", color = MaterialTheme.colorScheme.tertiary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }

    if (state.editorState.isOpen) {
        val editing = state.editorState.editingItem
        ReminderEditorSheet(
            existingItem = editing,
            initialDate = state.editorState.initialDate,
            initialIsAppointment = state.editorState.initialIsAppointment,
            preferences = state.preferences,
            onDismiss = viewModel::closeEditor,
            onDelete = { item -> viewModel.deleteReminder(item) },
            onSave = { id, title, desc, loc, date, hour, min, cat, prio, repeat, alarm, sound, vibrate, snooze, before, isApp ->
                viewModel.saveReminder(
                    existingId = id,
                    title = title,
                    description = desc,
                    location = loc,
                    date = date,
                    hour = hour,
                    minute = min,
                    category = cat,
                    priority = prio,
                    repeatRule = repeat,
                    hasAlarm = alarm,
                    soundEnabled = sound,
                    vibrateEnabled = vibrate,
                    snoozeMinutes = snooze,
                    remindBeforeMinutes = before,
                    isAppointment = isApp,
                    isCompleted = editing?.isCompleted ?: false,
                    completedAtMillis = editing?.completedAtMillis,
                    createdAtMillis = editing?.createdAtMillis ?: System.currentTimeMillis()
                )
            }
        )
    }
}
