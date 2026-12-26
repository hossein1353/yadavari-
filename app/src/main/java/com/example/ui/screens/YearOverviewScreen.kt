package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IranianOccasions
import com.example.data.ReminderEntity
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.util.PersianFormat

private val HolidayRed = Color(0xFFD32F2F)
private val SeasonSpringBg = Color(0xFFFCE4EC)
private val SeasonSpringBorder = Color(0xFFF48FB1)
private val SeasonSpringAccent = Color(0xFFAD1457)

private val SeasonSummerBg = Color(0xFFE8F5E9)
private val SeasonSummerBorder = Color(0xFF81C784)
private val SeasonSummerAccent = Color(0xFF2E7D32)

private val SeasonAutumnBg = Color(0xFFFFF9C4)
private val SeasonAutumnBorder = Color(0xFFFBC02D)
private val SeasonAutumnAccent = Color(0xFF8A6800)

private val SeasonWinterBg = Color(0xFFFFFFFF)
private val SeasonWinterBorder = Color(0xFFCFD8DC)
private val SeasonWinterAccent = Color(0xFF37474F)

private val CompactDarkInk = Color(0xFF1A2222)
private val CompactMutedInk = Color(0xFF4A5959)

@Composable
fun YearOverviewScreen(
    year: Int,
    reminders: List<ReminderEntity>,
    usePersianDigits: Boolean,
    onSelectYear: (Int) -> Unit,
    onBackToMonth: () -> Unit,
    onDayClick: (JalaliDate) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToMonth)

    val today = remember { JalaliCalendar.today() }
    val reminderKeys = remember(reminders, year) {
        reminders.filter { it.jalaliYear == year && !it.isCompleted }
            .map { it.jalaliDate.toStorageKey() }
            .toSet()
    }

    val seasonRows = remember {
        listOf(
            listOf(1, 2, 3),   // بهار (صورتی)
            listOf(4, 5, 6),   // تابستان (سبز)
            listOf(7, 8, 9),   // پاییز (زرد)
            listOf(10, 11, 12) // زمستان (سفید)
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Top Header: Back to Month Calendar + Year Switcher (1404 / 1405 / 1406)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FilledTonalButton(
                onClick = onBackToMonth,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(42.dp)
                    .testTag("year_overview_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "برگشت به تقویم ماه",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(1404, 1405, 1406).forEach { y ->
                    val selected = y == year
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectYear(y) }
                            .testTag("year_overview_pill_$y"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = PersianFormat.formatNumber(y, usePersianDigits),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Single-screen legend bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "نمای کلی سال ${PersianFormat.formatNumber(year, usePersianDigits)}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LegendSwatch("بهار", SeasonSpringBg, SeasonSpringBorder)
                LegendSwatch("تابستان", SeasonSummerBg, SeasonSummerBorder)
                LegendSwatch("پاییز", SeasonAutumnBg, SeasonAutumnBorder)
                LegendSwatch("زمستان", SeasonWinterBg, SeasonWinterBorder)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(10.dp)
                            .height(2.dp)
                            .background(HolidayRed)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "تعطیل",
                        fontSize = 8.5.sp,
                        color = HolidayRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 4 Seasonal rows x 3 Months = all 12 months fit on ONE screen
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            seasonRows.forEachIndexed { seasonIdx, months ->
                val (bg, border, accent) = when (seasonIdx) {
                    0 -> Triple(SeasonSpringBg, SeasonSpringBorder, SeasonSpringAccent)
                    1 -> Triple(SeasonSummerBg, SeasonSummerBorder, SeasonSummerAccent)
                    2 -> Triple(SeasonAutumnBg, SeasonAutumnBorder, SeasonAutumnAccent)
                    else -> Triple(SeasonWinterBg, SeasonWinterBorder, SeasonWinterAccent)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    months.forEach { month ->
                        CompactMonthCard(
                            year = year,
                            month = month,
                            today = today,
                            reminderKeys = reminderKeys,
                            backgroundColor = bg,
                            borderColor = border,
                            accentColor = accent,
                            usePersianDigits = usePersianDigits,
                            onDayClick = onDayClick,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendSwatch(label: String, bg: Color, border: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(bg, CircleShape)
                .border(0.8.dp, border, CircleShape)
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = label,
            fontSize = 8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CompactMonthCard(
    year: Int,
    month: Int,
    today: JalaliDate,
    reminderKeys: Set<Int>,
    backgroundColor: Color,
    borderColor: Color,
    accentColor: Color,
    usePersianDigits: Boolean,
    onDayClick: (JalaliDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val monthName = JalaliCalendar.MONTH_NAMES[month - 1]
    val monthLength = remember(year, month) { JalaliCalendar.monthLength(year, month) }
    val startOffset = remember(year, month) {
        JalaliCalendar.dayOfWeekIndex(JalaliDate(year, month, 1))
    }

    val holidaySet = remember(year, month) {
        (1..monthLength).filter { d ->
            IranianOccasions.isHoliday(JalaliDate(year, month, d))
        }.toSet()
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 3.dp, vertical = 3.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = monthName,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Weekday mini headers
            Row(modifier = Modifier.fillMaxWidth()) {
                JalaliCalendar.WEEKDAY_SHORT.forEachIndexed { idx, label ->
                    Text(
                        text = label,
                        fontSize = 7.5.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (idx == 6) HolidayRed else CompactMutedInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Always render 6 slots so all 12 months align harmoniously
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                for (row in 0 until 6) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNum = cellIndex - startOffset + 1
                            if (dayNum in 1..monthLength) {
                                val cellDate = JalaliDate(year, month, dayNum)
                                val isToday = cellDate == today
                                val isHoliday = holidaySet.contains(dayNum)
                                val hasReminder = reminderKeys.contains(cellDate.toStorageKey())

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            when {
                                                isToday -> Color(0xFF0B6E6E)
                                                hasReminder -> accentColor.copy(alpha = 0.16f)
                                                else -> Color.Transparent
                                            }
                                        )
                                        .clickable { onDayClick(cellDate) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = PersianFormat.formatNumber(dayNum, usePersianDigits),
                                            fontSize = 8.2.sp,
                                            lineHeight = 9.sp,
                                            fontWeight = if (isToday || isHoliday) FontWeight.Bold else FontWeight.Medium,
                                            color = when {
                                                isToday -> Color.White
                                                isHoliday -> HolidayRed
                                                else -> CompactDarkInk
                                            },
                                            textAlign = TextAlign.Center
                                        )
                                        if (isHoliday) {
                                            Box(
                                                modifier = Modifier
                                                    .width(9.dp)
                                                    .height(1.5.dp)
                                                    .background(if (isToday) Color(0xFFFFCDD2) else HolidayRed)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
