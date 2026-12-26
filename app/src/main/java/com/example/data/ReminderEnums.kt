package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.CategoryFamily
import com.example.ui.theme.CategoryFinance
import com.example.ui.theme.CategoryHealth
import com.example.ui.theme.CategoryMeeting
import com.example.ui.theme.CategoryPersonal
import com.example.ui.theme.CategoryWork
import com.example.ui.theme.PriorityHigh
import com.example.ui.theme.PriorityLow
import com.example.ui.theme.PriorityMedium
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate

enum class ReminderCategory(
    val label: String,
    val icon: ImageVector,
    val color: Color
) {
    WORK("کاری", Icons.Rounded.Work, CategoryWork),
    MEETING("قرار ملاقات", Icons.Rounded.Event, CategoryMeeting),
    PERSONAL("شخصی", Icons.Rounded.Person, CategoryPersonal),
    HEALTH("سلامت", Icons.Rounded.Favorite, CategoryHealth),
    FINANCE("مالی", Icons.Rounded.AccountBalanceWallet, CategoryFinance),
    FAMILY("خانواده", Icons.Rounded.Home, CategoryFamily);

    companion object {
        fun fromKey(key: String): ReminderCategory =
            entries.firstOrNull { it.name == key } ?: PERSONAL
    }
}

enum class ReminderPriority(
    val label: String,
    val color: Color,
    val sortWeight: Int
) {
    LOW("عادی", PriorityLow, 1),
    MEDIUM("مهم", PriorityMedium, 2),
    HIGH("فوری", PriorityHigh, 3);

    companion object {
        fun fromKey(key: String): ReminderPriority =
            entries.firstOrNull { it.name == key } ?: MEDIUM
    }
}

enum class RepeatRule(val label: String) {
    NONE("بدون تکرار"),
    DAILY("هر روز"),
    WEEKLY("هر هفته"),
    MONTHLY_JALALI("هر ماه (شمسی)"),
    YEARLY_JALALI("هر سال (شمسی)");

    companion object {
        fun fromKey(key: String): RepeatRule =
            entries.firstOrNull { it.name == key } ?: NONE
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("پیروی از سیستم"),
    LIGHT("روشن"),
    DARK("تاریک");

    companion object {
        fun fromKey(key: String): ThemeMode =
            entries.firstOrNull { it.name == key } ?: SYSTEM
    }
}

object RepeatCalculator {
    fun nextOccurrence(
        currentDate: JalaliDate,
        hour: Int,
        minute: Int,
        rule: RepeatRule,
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<JalaliDate, Long>? {
        if (rule == RepeatRule.NONE) return null
        var candidate = currentDate
        var safety = 0
        while (safety < 1000) {
            candidate = when (rule) {
                RepeatRule.DAILY -> JalaliCalendar.addDays(candidate, 1)
                RepeatRule.WEEKLY -> JalaliCalendar.addDays(candidate, 7)
                RepeatRule.MONTHLY_JALALI -> JalaliCalendar.addMonths(candidate, 1)
                RepeatRule.YEARLY_JALALI -> JalaliCalendar.addYears(candidate, 1)
                RepeatRule.NONE -> return null
            }
            val millis = JalaliCalendar.toMillis(candidate, hour, minute)
            if (millis > nowMillis + 5_000L) {
                return candidate to millis
            }
            safety++
        }
        val fallbackMillis = JalaliCalendar.toMillis(candidate, hour, minute)
        return candidate to fallbackMillis
    }
}
