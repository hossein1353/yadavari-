package com.example.data

import com.example.alarm.AlarmScheduler
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class ReminderRepository(
    private val dao: ReminderDao,
    private val alarmScheduler: AlarmScheduler
) {
    val allReminders: Flow<List<ReminderEntity>> = dao.observeAll()

    suspend fun getById(id: Long): ReminderEntity? = dao.getById(id)

    suspend fun getPending(): List<ReminderEntity> = dao.getPendingReminders()

    suspend fun save(reminder: ReminderEntity): Long {
        val id = dao.insert(reminder)
        val saved = reminder.copy(id = id)
        if (!saved.isCompleted && saved.alarmTriggerMillis > System.currentTimeMillis() - 60_000L) {
            alarmScheduler.schedule(saved)
        } else {
            alarmScheduler.cancel(id)
        }
        return id
    }

    suspend fun delete(reminder: ReminderEntity) {
        alarmScheduler.cancel(reminder.id)
        dao.delete(reminder)
    }

    suspend fun deleteCompleted() {
        val all = dao.getAllSnapshot()
        all.filter { it.isCompleted }.forEach { alarmScheduler.cancel(it.id) }
        dao.deleteAllCompleted()
    }

    suspend fun toggleCompleted(reminder: ReminderEntity) {
        val newCompleted = !reminder.isCompleted
        val completedAt = if (newCompleted) System.currentTimeMillis() else null
        dao.setCompleted(reminder.id, newCompleted, completedAt)
        if (newCompleted) {
            alarmScheduler.cancel(reminder.id)
            // If recurring, schedule the next Solar Hijri occurrence automatically
            val next = RepeatCalculator.nextOccurrence(
                currentDate = reminder.jalaliDate,
                hour = reminder.hour,
                minute = reminder.minute,
                rule = reminder.repeatEnum
            )
            if (next != null) {
                val nextReminder = reminder.copy(
                    id = 0,
                    jalaliYear = next.first.year,
                    jalaliMonth = next.first.month,
                    jalaliDay = next.first.day,
                    triggerAtMillis = next.second,
                    isCompleted = false,
                    completedAtMillis = null,
                    createdAtMillis = System.currentTimeMillis()
                )
                val newId = dao.insert(nextReminder)
                alarmScheduler.schedule(nextReminder.copy(id = newId))
            }
        } else {
            if (reminder.alarmTriggerMillis > System.currentTimeMillis()) {
                alarmScheduler.schedule(reminder.copy(isCompleted = false, completedAtMillis = null))
            }
        }
    }

    suspend fun markCompletedById(id: Long) {
        val reminder = dao.getById(id) ?: return
        if (!reminder.isCompleted) {
            toggleCompleted(reminder)
        }
    }

    suspend fun rescheduleAllPending() {
        val pending = dao.getPendingReminders()
        val now = System.currentTimeMillis()
        pending.forEach { reminder ->
            if (reminder.alarmTriggerMillis > now) {
                alarmScheduler.schedule(reminder)
            }
        }
    }

    suspend fun exportToJson(): String {
        val items = dao.getAllSnapshot()
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject().apply {
                put("title", item.title)
                put("description", item.description)
                put("location", item.location)
                put("jalaliYear", item.jalaliYear)
                put("jalaliMonth", item.jalaliMonth)
                put("jalaliDay", item.jalaliDay)
                put("hour", item.hour)
                put("minute", item.minute)
                put("triggerAtMillis", item.triggerAtMillis)
                put("category", item.category)
                put("priority", item.priority)
                put("repeatRule", item.repeatRule)
                put("hasAlarm", item.hasAlarm)
                put("soundEnabled", item.soundEnabled)
                put("vibrateEnabled", item.vibrateEnabled)
                put("snoozeMinutes", item.snoozeMinutes)
                put("remindBeforeMinutes", item.remindBeforeMinutes)
                put("isAppointment", item.isAppointment)
                put("isCompleted", item.isCompleted)
                put("createdAtMillis", item.createdAtMillis)
            }
            array.put(obj)
        }
        return JSONObject().apply {
            put("app", "Yadavari")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("reminders", array)
        }.toString(2)
    }

    suspend fun importFromJson(json: String): Int {
        val root = JSONObject(json)
        val array = root.getJSONArray("reminders")
        val entities = mutableListOf<ReminderEntity>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            entities.add(
                ReminderEntity(
                    title = obj.getString("title"),
                    description = obj.optString("description", ""),
                    location = obj.optString("location", ""),
                    jalaliYear = obj.getInt("jalaliYear"),
                    jalaliMonth = obj.getInt("jalaliMonth"),
                    jalaliDay = obj.getInt("jalaliDay"),
                    hour = obj.getInt("hour"),
                    minute = obj.getInt("minute"),
                    triggerAtMillis = obj.getLong("triggerAtMillis"),
                    category = obj.optString("category", ReminderCategory.PERSONAL.name),
                    priority = obj.optString("priority", ReminderPriority.MEDIUM.name),
                    repeatRule = obj.optString("repeatRule", RepeatRule.NONE.name),
                    hasAlarm = obj.optBoolean("hasAlarm", true),
                    soundEnabled = obj.optBoolean("soundEnabled", true),
                    vibrateEnabled = obj.optBoolean("vibrateEnabled", true),
                    snoozeMinutes = obj.optInt("snoozeMinutes", 10),
                    remindBeforeMinutes = obj.optInt("remindBeforeMinutes", 0),
                    isAppointment = obj.optBoolean("isAppointment", false),
                    isCompleted = obj.optBoolean("isCompleted", false),
                    createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis())
                )
            )
        }
        val ids = dao.insertAll(entities)
        val now = System.currentTimeMillis()
        entities.forEachIndexed { index, entity ->
            if (!entity.isCompleted && entity.alarmTriggerMillis > now) {
                alarmScheduler.schedule(entity.copy(id = ids[index]))
            }
        }
        return entities.size
    }
}
