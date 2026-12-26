package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.ReminderCategory
import com.example.data.ReminderEntity
import com.example.data.ReminderPriority
import com.example.data.RepeatRule
import com.example.data.UserPreferences
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.PersianFormat
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReminderEditorSheet(
    existingItem: ReminderEntity?,
    initialDate: JalaliDate,
    initialIsAppointment: Boolean,
    preferences: UserPreferences,
    onDismiss: () -> Unit,
    onDelete: ((ReminderEntity) -> Unit)?,
    onSave: (
        existingId: Long,
        title: String,
        description: String,
        location: String,
        date: JalaliDate,
        hour: Int,
        minute: Int,
        category: ReminderCategory,
        priority: ReminderPriority,
        repeatRule: RepeatRule,
        hasAlarm: Boolean,
        soundEnabled: Boolean,
        vibrateEnabled: Boolean,
        snoozeMinutes: Int,
        remindBeforeMinutes: Int,
        isAppointment: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val nowCal = remember { Calendar.getInstance() }
    val defaultHour = remember { (nowCal.get(Calendar.HOUR_OF_DAY) + 1) % 24 }
    val usePersianDigits = preferences.usePersianDigits

    var title by remember { mutableStateOf(existingItem?.title ?: "") }
    var description by remember { mutableStateOf(existingItem?.description ?: "") }
    var location by remember { mutableStateOf(existingItem?.location ?: "") }
    var isAppointment by remember { mutableStateOf(existingItem?.isAppointment ?: initialIsAppointment) }
    var selectedDate by remember { mutableStateOf(existingItem?.jalaliDate ?: initialDate) }
    var selectedHour by remember { mutableIntStateOf(existingItem?.hour ?: defaultHour) }
    var selectedMinute by remember { mutableIntStateOf(existingItem?.minute ?: 0) }
    var category by remember {
        mutableStateOf(
            existingItem?.categoryEnum
                ?: if (initialIsAppointment) ReminderCategory.MEETING else ReminderCategory.PERSONAL
        )
    }
    var priority by remember { mutableStateOf(existingItem?.priorityEnum ?: ReminderPriority.MEDIUM) }
    var repeatRule by remember { mutableStateOf(existingItem?.repeatEnum ?: RepeatRule.NONE) }
    var hasAlarm by remember { mutableStateOf(existingItem?.hasAlarm ?: preferences.defaultAlarmEnabled) }
    var soundEnabled by remember { mutableStateOf(existingItem?.soundEnabled ?: preferences.defaultSoundEnabled) }
    var vibrateEnabled by remember { mutableStateOf(existingItem?.vibrateEnabled ?: preferences.defaultVibrateEnabled) }
    var snoozeMinutes by remember { mutableIntStateOf(existingItem?.snoozeMinutes ?: preferences.defaultSnoozeMinutes) }
    var remindBeforeMinutes by remember { mutableIntStateOf(existingItem?.remindBeforeMinutes ?: 0) }

    var showTitleError by remember { mutableStateOf(false) }
    var showJalaliPicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val today = remember { JalaliCalendar.today() }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }
    val targetMillis = remember(selectedDate, selectedHour, selectedMinute) {
        JalaliCalendar.toMillis(selectedDate, selectedHour, selectedMinute)
    }
    val isInPast = targetMillis <= nowMillis

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (existingItem == null) "ثبت یادآوری جدید" else "ویرایش یادآوری",
                    style = MaterialTheme.typography.titleLarge
                )
                Row {
                    if (existingItem != null && onDelete != null) {
                        IconButton(
                            onClick = { onDelete(existingItem) },
                            modifier = Modifier.testTag("editor_delete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "حذف یادآوری",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "بستن")
                    }
                }
            }

            // Type toggle: Task vs Appointment
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !isAppointment,
                    onClick = {
                        isAppointment = false
                        if (category == ReminderCategory.MEETING) category = ReminderCategory.PERSONAL
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = { Icon(Icons.Rounded.TaskAlt, contentDescription = null, modifier = Modifier.size(18.dp)) }
                ) {
                    Text("کار روزانه")
                }
                SegmentedButton(
                    selected = isAppointment,
                    onClick = {
                        isAppointment = true
                        category = ReminderCategory.MEETING
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = { Icon(Icons.Rounded.Event, contentDescription = null, modifier = Modifier.size(18.dp)) }
                ) {
                    Text("قرار ملاقات")
                }
            }

            // Title input
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (it.isNotBlank()) showTitleError = false
                },
                label = { Text(if (isAppointment) "عنوان قرار *" else "عنوان کار *") },
                placeholder = { Text(if (isAppointment) "مثلاً: جلسه با دکتر احمدی" else "مثلاً: خرید دارو یا تماس با بانک") },
                isError = showTitleError,
                supportingText = if (showTitleError) {
                    { Text("لطفاً عنوان را وارد کنید") }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_title_input")
            )

            // Description input
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("توضیحات (اختیاری)") },
                placeholder = { Text("جزئیات یا یادداشت بیشتر...") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_description_input")
            )

            if (isAppointment) {
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("مکان یا آدرس قرار (اختیاری)") },
                    leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_location_input")
                )
            }

            // Date & Time Selection Cards
            Text(
                text = "تاریخ هجری شمسی و ساعت",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1.35f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showJalaliPicker = true }
                        .testTag("editor_date_picker_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "تاریخ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = selectedDate.formatLong(usePersianDigits),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showTimePicker = true }
                        .testTag("editor_time_picker_button"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "ساعت",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = PersianFormat.formatTime(selectedHour, selectedMinute, usePersianDigits),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Live countdown timer until the chosen reminder time
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isInPast) {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                },
                border = BorderStroke(
                    1.dp,
                    if (isInPast) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)
                    else MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = if (isInPast) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "شمارنده معکوس:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = PersianFormat.formatCountdownReadable(targetMillis, nowMillis, usePersianDigits),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isInPast) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("editor_countdown_text")
                    )
                }
            }

            // Quick date shortcuts
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "امروز" to today,
                    "فردا" to JalaliCalendar.addDays(today, 1),
                    "پس‌فردا" to JalaliCalendar.addDays(today, 2),
                    "هفته آینده" to JalaliCalendar.addDays(today, 7)
                ).forEach { (label, date) ->
                    FilterChip(
                        selected = selectedDate == date,
                        onClick = { selectedDate = date },
                        label = { Text(label) }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Category
            Text(
                text = "دسته‌بندی",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ReminderCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        leadingIcon = {
                            Icon(
                                cat.icon,
                                contentDescription = null,
                                tint = if (category == cat) cat.color else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text(cat.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cat.color.copy(alpha = 0.16f),
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            // Priority
            Text(
                text = "اولویت",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ReminderPriority.entries.forEachIndexed { idx, prio ->
                    SegmentedButton(
                        selected = priority == prio,
                        onClick = { priority = prio },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = ReminderPriority.entries.size)
                    ) {
                        Text(prio.label)
                    }
                }
            }

            // Repeat rule
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Repeat, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "تکرار یادآوری",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RepeatRule.entries.forEach { rule ->
                    FilterChip(
                        selected = repeatRule == rule,
                        onClick = { repeatRule = rule },
                        label = { Text(rule.label) }
                    )
                }
            }

            // Remind before
            Text(
                text = "زمان هشدار پیش از موعد",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    0 to "سر وقت",
                    5 to "${PersianFormat.formatNumber(5, usePersianDigits)} دقیقه قبل",
                    15 to "${PersianFormat.formatNumber(15, usePersianDigits)} دقیقه قبل",
                    30 to "${PersianFormat.formatNumber(30, usePersianDigits)} دقیقه قبل",
                    60 to "${PersianFormat.formatNumber(1, usePersianDigits)} ساعت قبل"
                ).forEach { (mins, label) ->
                    FilterChip(
                        selected = remindBeforeMinutes == mins,
                        onClick = { remindBeforeMinutes = mins },
                        label = { Text(label) }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Alarm & screen-off ring settings
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Alarm,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("آلارم هنگام خاموش بودن صفحه", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "بیدار کردن صفحه نمایش و پخش زنگ هشدار",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = hasAlarm,
                            onCheckedChange = { hasAlarm = it },
                            modifier = Modifier.testTag("editor_alarm_switch")
                        )
                    }

                    if (hasAlarm) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("پخش صدای آلارم", style = MaterialTheme.typography.bodyMedium)
                            }
                            Switch(checked = soundEnabled, onCheckedChange = { soundEnabled = it })
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Vibration, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("لرزش گوشی", style = MaterialTheme.typography.bodyMedium)
                            }
                            Switch(checked = vibrateEnabled, onCheckedChange = { vibrateEnabled = it })
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("تعویق:", style = MaterialTheme.typography.bodyMedium)
                            listOf(5, 10, 15).forEach { mins ->
                                FilterChip(
                                    selected = snoozeMinutes == mins,
                                    onClick = { snoozeMinutes = mins },
                                    label = { Text("${PersianFormat.formatNumber(mins, usePersianDigits)} د") }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    if (title.isBlank()) {
                        showTitleError = true
                    } else {
                        onSave(
                            existingItem?.id ?: 0L,
                            title,
                            description,
                            location,
                            selectedDate,
                            selectedHour,
                            selectedMinute,
                            category,
                            priority,
                            repeatRule,
                            hasAlarm,
                            soundEnabled,
                            vibrateEnabled,
                            snoozeMinutes,
                            remindBeforeMinutes,
                            isAppointment
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("editor_save_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (existingItem == null) "ثبت یادآوری" else "ذخیره تغییرات",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }

    if (showJalaliPicker) {
        JalaliDatePickerDialog(
            initialDate = selectedDate,
            usePersianDigits = usePersianDigits,
            onDismiss = { showJalaliPicker = false },
            onDateSelected = {
                selectedDate = it
                showJalaliPicker = false
            }
        )
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            is24Hour = true
        )
        Dialog(onDismissRequest = { showTimePicker = false }) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "انتخاب ساعت یادآوری",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val pickerTargetMillis = JalaliCalendar.toMillis(
                        selectedDate,
                        timePickerState.hour,
                        timePickerState.minute
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = PersianFormat.formatCountdownReadable(
                                targetMillis = pickerTargetMillis,
                                nowMillis = nowMillis,
                                usePersianDigits = usePersianDigits
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (pickerTargetMillis <= nowMillis) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                                .testTag("time_picker_countdown_text")
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    TimePicker(state = timePickerState)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showTimePicker = false }) {
                            Text("انصراف")
                        }
                        Button(
                            onClick = {
                                selectedHour = timePickerState.hour
                                selectedMinute = timePickerState.minute
                                showTimePicker = false
                            },
                            modifier = Modifier.testTag("picker_confirm_time")
                        ) {
                            Text("تأیید")
                        }
                    }
                }
            }
        }
    }
}
