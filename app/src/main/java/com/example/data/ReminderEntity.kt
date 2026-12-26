package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val location: String = "",
    val jalaliYear: Int,
    val jalaliMonth: Int,
    val jalaliDay: Int,
    val hour: Int,
    val minute: Int,
    val triggerAtMillis: Long,
    val category: String = ReminderCategory.PERSONAL.name,
    val priority: String = ReminderPriority.MEDIUM.name,
    val repeatRule: String = RepeatRule.NONE.name,
    val hasAlarm: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrateEnabled: Boolean = true,
    val snoozeMinutes: Int = 10,
    val remindBeforeMinutes: Int = 0,
    val isAppointment: Boolean = false,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val jalaliDate: JalaliDate
        get() = JalaliDate(jalaliYear, jalaliMonth, jalaliDay)

    val categoryEnum: ReminderCategory
        get() = ReminderCategory.fromKey(category)

    val priorityEnum: ReminderPriority
        get() = ReminderPriority.fromKey(priority)

    val repeatEnum: RepeatRule
        get() = RepeatRule.fromKey(repeatRule)

    /** Effective timestamp when alarm/notification fires, accounting for remindBeforeMinutes. */
    val alarmTriggerMillis: Long
        get() = triggerAtMillis - (remindBeforeMinutes * 60_000L)

    fun isOverdue(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return !isCompleted && triggerAtMillis < nowMillis
    }

    fun isDueOn(date: JalaliDate): Boolean {
        return jalaliYear == date.year && jalaliMonth == date.month && jalaliDay == date.day
    }

    fun isToday(today: JalaliDate = JalaliCalendar.today()): Boolean = isDueOn(today)
}
