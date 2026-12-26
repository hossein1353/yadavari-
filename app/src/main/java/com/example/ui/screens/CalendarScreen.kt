package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarViewMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.IranianOccasions
import com.example.data.OccasionCalendarType
import com.example.data.ReminderEntity
import com.example.data.UserPreferences
import com.example.ui.components.ReminderCard
import com.example.util.HijriCalendar
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.PersianFormat

private val OfficialHolidayRed = Color(0xFFD32F2F)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(
    reminders: List<ReminderEntity>,
    selectedDate: JalaliDate,
    displayedMonth: JalaliDate,
    nowMillis: Long,
    preferences: UserPreferences,
    onSelectDate: (JalaliDate) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onOpenYearOverview: (Int) -> Unit,
    onAddOnDate: (JalaliDate) -> Unit,
    onToggleComplete: (ReminderEntity) -> Unit,
    onToggleAlarm: (ReminderEntity) -> Unit,
    onEditReminder: (ReminderEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { JalaliCalendar.today() }
    val usePersianDigits = preferences.usePersianDigits
    var occasionFilter by remember { mutableStateOf(OccasionCalendarType.ALL) }

    val monthLength = remember(displayedMonth) {
        JalaliCalendar.monthLength(displayedMonth.year, displayedMonth.month)
    }
    val startWeekdayOffset = remember(displayedMonth) {
        JalaliCalendar.dayOfWeekIndex(displayedMonth.copy(day = 1))
    }

    val hijriMonthSpan = remember(displayedMonth, usePersianDigits) {
        HijriCalendar.hijriSpanForJalaliMonth(displayedMonth.year, displayedMonth.month, usePersianDigits)
    }
    val gregorianMonthSpan = remember(displayedMonth, usePersianDigits) {
        HijriCalendar.gregorianSpanForJalaliMonth(displayedMonth.year, displayedMonth.month, usePersianDigits)
    }

    val selectedGreg = remember(selectedDate) {
        JalaliCalendar.jalaliToGregorian(selectedDate.year, selectedDate.month, selectedDate.day)
    }
    val selectedHijri = remember(selectedGreg) {
        HijriCalendar.gregorianToHijri(selectedGreg.year, selectedGreg.month, selectedGreg.day)
    }

    val remindersByDay = remember(reminders, displayedMonth) {
        reminders.filter {
            it.jalaliYear == displayedMonth.year && it.jalaliMonth == displayedMonth.month
        }.groupBy { it.jalaliDay }
    }

    val selectedDayReminders = remember(reminders, selectedDate) {
        reminders.filter { it.isDueOn(selectedDate) }
            .sortedWith(compareBy({ it.isCompleted }, { it.triggerAtMillis }))
    }

    val monthlyOccasions = remember(displayedMonth, occasionFilter) {
        IranianOccasions.monthOccasionsByDay(displayedMonth.year, displayedMonth.month, occasionFilter)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Selected Day Tri-Calendar Header Card (Shamsi + Qamari + Miladi both numeric & named)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedDate.formatFull(usePersianDigits),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (IranianOccasions.isHoliday(selectedDate)) {
                                    OfficialHolidayRed
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Text(
                                text = "هجری شمسی: ${selectedDate.formatNumeric(usePersianDigits)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        FilledTonalButton(
                            onClick = { onAddOnDate(selectedDate) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("calendar_add_on_selected_date")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ثبت در این روز", maxLines = 1)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "هجری قمری",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = selectedHijri.formatLong(usePersianDigits),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = selectedHijri.formatNumeric(usePersianDigits),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = Color(0xFF2667B8),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "میلادی",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF2667B8),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = HijriCalendar.formatGregorianLongFa(selectedGreg, usePersianDigits),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = HijriCalendar.formatGregorianNumeric(selectedGreg, usePersianDigits),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Year Overview Shortcut Buttons: 1404 / 1405 / 1406
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.CalendarViewMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                listOf(1404, 1405, 1406).forEach { targetYear ->
                    FilledTonalButton(
                        onClick = { onOpenYearOverview(targetYear) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("year_overview_button_$targetYear")
                    ) {
                        Text(
                            text = "نمای کلی ${PersianFormat.formatNumber(targetYear, usePersianDigits)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Month Calendar Card with TWO Qamari & TWO Miladi month spans
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { onShiftMonth(-1) },
                            modifier = Modifier.testTag("calendar_prev_month")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "ماه قبل"
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "${displayedMonth.monthName} ${PersianFormat.formatNumber(displayedMonth.year, usePersianDigits)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = hijriMonthSpan,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = gregorianMonthSpan,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF2667B8),
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }

                        IconButton(
                            onClick = { onShiftMonth(1) },
                            modifier = Modifier.testTag("calendar_next_month")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "ماه بعد"
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = displayedMonth.seasonName + if (JalaliCalendar.isLeapYear(displayedMonth.year)) " • سال کبیسه" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                        TextButton(
                            onClick = onJumpToToday,
                            modifier = Modifier.testTag("calendar_jump_today")
                        ) {
                            Text("برو به امروز")
                        }
                    }

                    // Weekday headers (Saturday .. Friday)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        JalaliCalendar.WEEKDAY_SHORT.forEachIndexed { idx, label ->
                            Text(
                                text = label,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (idx == 6) OfficialHolidayRed else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val totalCells = startWeekdayOffset + monthLength
                    val rows = (totalCells + 6) / 7
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (row in 0 until rows) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                for (col in 0 until 7) {
                                    val cellIndex = row * 7 + col
                                    val dayNum = cellIndex - startWeekdayOffset + 1
                                    if (dayNum in 1..monthLength) {
                                        val cellDate = displayedMonth.copy(day = dayNum)
                                        val isSelected = cellDate == selectedDate
                                        val isToday = cellDate == today
                                        val isHoliday = IranianOccasions.isHoliday(cellDate)
                                        val dayItems = remindersByDay[dayNum].orEmpty()
                                        val hasPending = dayItems.any { !it.isCompleted }
                                        val hasAlarm = dayItems.any { !it.isCompleted && it.hasAlarm }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(
                                                    when {
                                                        isSelected -> if (isHoliday) OfficialHolidayRed else MaterialTheme.colorScheme.primary
                                                        isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .then(
                                                    if (isToday && !isSelected) {
                                                        Modifier.border(
                                                            1.5.dp,
                                                            MaterialTheme.colorScheme.primary,
                                                            RoundedCornerShape(14.dp)
                                                        )
                                                    } else Modifier
                                                )
                                                .clickable { onSelectDate(cellDate) }
                                                .testTag("calendar_day_${dayNum}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = PersianFormat.formatNumber(dayNum, usePersianDigits),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isSelected || isToday || isHoliday) FontWeight.Bold else FontWeight.Medium,
                                                    color = when {
                                                        isSelected -> Color.White
                                                        isHoliday -> OfficialHolidayRed
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    if (hasPending) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .background(
                                                                    if (isSelected) Color(0xFFFFD166)
                                                                    else if (hasAlarm) MaterialTheme.colorScheme.secondary
                                                                    else MaterialTheme.colorScheme.primary,
                                                                    CircleShape
                                                                )
                                                        )
                                                    } else if (dayItems.isNotEmpty()) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .background(
                                                                    if (isSelected) Color.White.copy(alpha = 0.6f)
                                                                    else MaterialTheme.colorScheme.outline,
                                                                    CircleShape
                                                                )
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Day's Reminders
        item {
            Text(
                text = "یادآوری‌های ${selectedDate.formatDayMonth(usePersianDigits)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (selectedDayReminders.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.EventNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "برای این تاریخ یادآوری ثبت نشده است",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(selectedDayReminders, key = { "cal_${it.id}" }) { item ->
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

        // 4 Occasion Filter Buttons & Full Monthly Occasions List
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Rounded.Celebration,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "مناسبت‌های ${displayedMonth.monthName} ${PersianFormat.formatNumber(displayedMonth.year, usePersianDigits)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OccasionCalendarType.entries.forEach { filterType ->
                    FilterChip(
                        selected = occasionFilter == filterType,
                        onClick = { occasionFilter = filterType },
                        label = { Text(filterType.label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("occasion_filter_${filterType.name.lowercase()}")
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp
            ) {
                if (monthlyOccasions.isEmpty()) {
                    Text(
                        text = "مناسبتی در این دسته برای این ماه ثبت نشده است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        textAlign = TextAlign.Center
                    )
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        monthlyOccasions.forEachIndexed { idx, entry ->
                            val hasOfficialHolidayOccasion = entry.occasions.any { it.isHoliday }
                            val isSelectedRow = entry.jalaliDate == selectedDate

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        when {
                                            isSelectedRow -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                            hasOfficialHolidayOccasion -> OfficialHolidayRed.copy(alpha = 0.05f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable { onSelectDate(entry.jalaliDate) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Day badge on right
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (hasOfficialHolidayOccasion) {
                                        OfficialHolidayRed.copy(alpha = 0.14f)
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    }
                                ) {
                                    Text(
                                        text = entry.jalaliDate.formatDayMonth(usePersianDigits),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (hasOfficialHolidayOccasion) OfficialHolidayRed else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        maxLines = 1
                                    )
                                }

                                // All occasions of this day combined into ONE row
                                Text(
                                    text = buildAnnotatedString {
                                        entry.occasions.forEachIndexed { occIdx, occ ->
                                            if (occIdx > 0) append("  •  ")
                                            withStyle(
                                                SpanStyle(
                                                    color = if (occ.isHoliday) {
                                                        OfficialHolidayRed
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface
                                                    },
                                                    fontWeight = if (occ.isHoliday) FontWeight.Bold else FontWeight.Normal
                                                )
                                            ) {
                                                append(occ.title)
                                                if (occ.isHoliday) append(" [تعطیل]")
                                            }
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (idx < monthlyOccasions.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(76.dp)) }
    }
}
