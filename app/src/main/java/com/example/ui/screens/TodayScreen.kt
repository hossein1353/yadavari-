package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.IranianOccasions
import com.example.data.ReminderEntity
import com.example.data.UserPreferences
import com.example.ui.components.ReminderCard
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.PersianFormat

@Composable
fun TodayScreen(
    reminders: List<ReminderEntity>,
    nowMillis: Long,
    preferences: UserPreferences,
    needsNotificationPermission: Boolean,
    needsExactAlarmPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onRequestExactAlarmPermission: () -> Unit,
    onAddTask: () -> Unit,
    onAddAppointment: () -> Unit,
    onOpenDateInCalendar: (JalaliDate) -> Unit,
    onToggleComplete: (ReminderEntity) -> Unit,
    onToggleAlarm: (ReminderEntity) -> Unit,
    onEditReminder: (ReminderEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { JalaliCalendar.today() }
    val usePersianDigits = preferences.usePersianDigits

    val todayItems = remember(reminders, today) {
        reminders.filter { it.isDueOn(today) }
            .sortedWith(compareBy({ it.isCompleted }, { it.triggerAtMillis }))
    }
    val overdueItems = remember(reminders, today, nowMillis) {
        reminders.filter { !it.isCompleted && it.jalaliDate < today }
            .sortedBy { it.triggerAtMillis }
    }
    val upcomingAlarm = remember(reminders, nowMillis) {
        reminders.filter { !it.isCompleted && it.hasAlarm && it.alarmTriggerMillis > nowMillis }
            .minByOrNull { it.alarmTriggerMillis }
    }
    val completedTodayCount = todayItems.count { it.isCompleted }
    val totalTodayCount = todayItems.size
    val progress = if (totalTodayCount == 0) 0f else completedTodayCount.toFloat() / totalTodayCount

    val todayOccasions = remember(today, preferences.showIranianOccasions) {
        if (preferences.showIranianOccasions) IranianOccasions.occasionsForDate(today) else emptyList()
    }

    val weekDays = remember(today) {
        (0..6).map { JalaliCalendar.addDays(today, it) }
    }

    val heroPreviewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_jalali) else null
    val emptyPreviewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_empty_tasks) else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Solar Hijri Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .height(176.dp)
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_jalali,
                    contentDescription = "بنر تقویم هجری شمسی",
                    placeholder = heroPreviewPainter,
                    error = heroPreviewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0x88084546),
                                    Color(0xCC064E4F)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "${PersianFormat.greetingForHour()} • ${today.seasonName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = today.formatDayMonth(usePersianDigits),
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${today.dayOfWeekName()}، ${PersianFormat.formatNumber(today.year, usePersianDigits)} هجری شمسی",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFD6F0EE)
                        )
                        if (todayOccasions.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Celebration,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD166),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = todayOccasions.first().title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFE5A3),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Daily completion circular progress badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(12.dp)
                                .size(66.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxSize(),
                                color = Color(0xFFFFC857),
                                trackColor = Color.White.copy(alpha = 0.25f),
                                strokeWidth = 6.dp
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${PersianFormat.formatNumber(completedTodayCount, usePersianDigits)}/${PersianFormat.formatNumber(totalTodayCount, usePersianDigits)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "امروز",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFD6F0EE)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Permission alert banner for screen-off alarms
        if (needsNotificationPermission || needsExactAlarmPermission) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "فعال‌سازی آلارم هنگام خاموش بودن صفحه",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            text = if (needsNotificationPermission) {
                                "برای دریافت اعلان‌ها و به صدا درآمدن آلارم در صفحه قفل، مجوز اعلان را فعال کنید."
                            } else {
                                "برای دقت ثانیه‌ای آلارم‌ها حتی در حالت خواب گوشی، مجوز «آلارم‌های دقیق» را فعال کنید."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (needsNotificationPermission) {
                                Button(
                                    onClick = onRequestNotificationPermission,
                                    modifier = Modifier.testTag("grant_notification_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary
                                    )
                                ) {
                                    Text("اجازه اعلان")
                                }
                            }
                            if (needsExactAlarmPermission) {
                                FilledTonalButton(
                                    onClick = onRequestExactAlarmPermission,
                                    modifier = Modifier.testTag("grant_exact_alarm_button")
                                ) {
                                    Text("مجوز آلارم دقیق")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Action Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onAddTask,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("quick_add_task"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ثبت کار روزانه")
                }
                FilledTonalButton(
                    onClick = onAddAppointment,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("quick_add_appointment"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(Icons.Rounded.Event, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ثبت قرار ملاقات")
                }
            }
        }

        // Next Upcoming Alarm Card
        if (upcomingAlarm != null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onEditReminder(upcomingAlarm) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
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
                                Icons.Rounded.Alarm,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "آلارم بعدی • ${PersianFormat.formatCountdownCompact(upcomingAlarm.triggerAtMillis, nowMillis, usePersianDigits)} مانده",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = upcomingAlarm.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = PersianFormat.formatTime(
                                    upcomingAlarm.hour,
                                    upcomingAlarm.minute,
                                    usePersianDigits
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = PersianFormat.relativeDayLabel(upcomingAlarm.jalaliDate, today),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Next 7 Solar Hijri Days Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "هفته پیش رو",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "مشاهده تقویم",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenDateInCalendar(today) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    weekDays.forEach { dayDate ->
                        val isToday = dayDate == today
                        val dayCount = reminders.count { !it.isCompleted && it.isDueOn(dayDate) }
                        val isHoliday = IranianOccasions.isHoliday(dayDate)

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenDateInCalendar(dayDate) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isToday) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = if (!isToday) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            } else null
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = JalaliCalendar.WEEKDAY_SHORT[dayDate.dayOfWeekIndex()],
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        isToday -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                        isHoliday -> MaterialTheme.colorScheme.tertiary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Text(
                                    text = PersianFormat.formatNumber(dayDate.day, usePersianDigits),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        isToday -> MaterialTheme.colorScheme.onPrimary
                                        isHoliday -> MaterialTheme.colorScheme.tertiary
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                dayCount == 0 -> Color.Transparent
                                                isToday -> Color(0xFFFFD166)
                                                else -> MaterialTheme.colorScheme.secondary
                                            }
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Overdue Section
        if (overdueItems.isNotEmpty()) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "عقب‌افتاده (${PersianFormat.formatNumber(overdueItems.size, usePersianDigits)})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            items(overdueItems, key = { "overdue_${it.id}" }) { item ->
                ReminderCard(
                    item = item,
                    nowMillis = nowMillis,
                    usePersianDigits = usePersianDigits,
                    showDateBadge = true,
                    onToggleComplete = { onToggleComplete(item) },
                    onToggleAlarm = { onToggleAlarm(item) },
                    onClick = { onEditReminder(item) }
                )
            }
        }

        // Today Section Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "برنامه امروز",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (todayItems.isNotEmpty()) {
                    Text(
                        text = "${PersianFormat.formatNumber(todayItems.size, usePersianDigits)} مورد",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (todayItems.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AsyncImage(
                            model = R.drawable.img_empty_tasks,
                            contentDescription = "هیچ یادآوری برای امروز ثبت نشده",
                            placeholder = emptyPreviewPainter,
                            error = emptyPreviewPainter,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(150.dp)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "امروز هنوز کاری ثبت نکرده‌اید",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "اولین کار روزانه یا قرار ملاقات شمسی خود را با آلارم دقیق اضافه کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onAddTask,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("empty_add_task_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ثبت اولین یادآوری")
                        }
                    }
                }
            }
        } else {
            items(todayItems, key = { "today_${it.id}" }) { item ->
                ReminderCard(
                    item = item,
                    nowMillis = nowMillis,
                    usePersianDigits = usePersianDigits,
                    showDateBadge = false,
                    onToggleComplete = { onToggleComplete(item) },
                    onToggleAlarm = { onToggleAlarm(item) },
                    onClick = { onEditReminder(item) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(76.dp)) }
    }
}
