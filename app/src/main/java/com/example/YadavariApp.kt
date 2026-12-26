package com.example

import android.app.Application
import com.example.alarm.AlarmScheduler
import com.example.alarm.NotificationHelper
import com.example.data.PreferencesRepository
import com.example.data.ReminderRepository
import com.example.data.YadavariDatabase

class YadavariApp : Application() {

    lateinit var database: YadavariDatabase
        private set

    lateinit var alarmScheduler: AlarmScheduler
        private set

    lateinit var repository: ReminderRepository
        private set

    lateinit var preferencesRepository: PreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        database = YadavariDatabase.getInstance(this)
        alarmScheduler = AlarmScheduler(this)
        repository = ReminderRepository(database.reminderDao(), alarmScheduler)
        preferencesRepository = PreferencesRepository(this)
    }
}
