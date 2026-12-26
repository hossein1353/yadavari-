package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.YadavariApp
import com.example.data.ReminderCategory
import com.example.data.ReminderEntity
import com.example.data.ReminderPriority
import com.example.data.RepeatRule
import com.example.data.ThemeMode
import com.example.data.UserPreferences
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    TODAY("امروز"),
    CALENDAR("تقویم"),
    TASKS("کارها"),
    CONVERTER("تبدیل"),
    SETTINGS("تنظیمات")
}

enum class TaskFilter(val label: String) {
    ALL("همه"),
    APPOINTMENTS("قرارها"),
    DAILY_TASKS("کارها"),
    WITH_ALARM("آلارم‌دار"),
    COMPLETED("انجام‌شده")
}

data class EditorState(
    val isOpen: Boolean = false,
    val editingItem: ReminderEntity? = null,
    val initialDate: JalaliDate = JalaliCalendar.today(),
    val initialIsAppointment: Boolean = false
)

data class MainUiState(
    val currentTab: AppTab = AppTab.TODAY,
    val allReminders: List<ReminderEntity> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val selectedCalendarDate: JalaliDate = JalaliCalendar.today(),
    val displayedCalendarMonth: JalaliDate = JalaliCalendar.today(),
    val searchQuery: String = "",
    val taskFilter: TaskFilter = TaskFilter.ALL,
    val selectedCategoryFilter: ReminderCategory? = null,
    val yearOverviewYear: Int? = null,
    val editorState: EditorState = EditorState(),
    val statusMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as YadavariApp
    private val repository = app.repository
    private val prefsRepo = app.preferencesRepository
    val alarmScheduler = app.alarmScheduler

    private val currentTab = MutableStateFlow(AppTab.TODAY)
    private val selectedCalendarDate = MutableStateFlow(JalaliCalendar.today())
    private val displayedCalendarMonth = MutableStateFlow(
        JalaliCalendar.today().copy(day = 1)
    )
    private val searchQuery = MutableStateFlow("")
    private val taskFilter = MutableStateFlow(TaskFilter.ALL)
    private val selectedCategoryFilter = MutableStateFlow<ReminderCategory?>(null)
    private val yearOverviewYear = MutableStateFlow<Int?>(null)
    private val editorState = MutableStateFlow(EditorState())
    private val statusMessage = MutableStateFlow<String?>(null)

    private data class NavigationState(
        val tab: AppTab,
        val selectedDate: JalaliDate,
        val displayedMonth: JalaliDate,
        val query: String,
        val filter: TaskFilter,
        val category: ReminderCategory?,
        val yearOverview: Int?,
        val editor: EditorState,
        val message: String?
    )

    private val navFlow = combine(
        currentTab,
        selectedCalendarDate,
        displayedCalendarMonth,
        searchQuery,
        taskFilter
    ) { tab, selDate, dispMonth, query, filter ->
        NavigationState(tab, selDate, dispMonth, query, filter, null, null, EditorState(), null)
    }.combine(selectedCategoryFilter) { s, cat -> s.copy(category = cat) }
        .combine(yearOverviewYear) { s, year -> s.copy(yearOverview = year) }
        .combine(editorState) { s, editor -> s.copy(editor = editor) }
        .combine(statusMessage) { s, msg -> s.copy(message = msg) }

    val uiState: StateFlow<MainUiState> = combine(
        repository.allReminders,
        prefsRepo.preferences,
        navFlow
    ) { reminders, prefs, nav ->
        MainUiState(
            currentTab = nav.tab,
            allReminders = reminders,
            preferences = prefs,
            selectedCalendarDate = nav.selectedDate,
            displayedCalendarMonth = nav.displayedMonth,
            searchQuery = nav.query,
            taskFilter = nav.filter,
            selectedCategoryFilter = nav.category,
            yearOverviewYear = nav.yearOverview,
            editorState = nav.editor,
            statusMessage = nav.message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    fun selectTab(tab: AppTab) {
        currentTab.value = tab
        if (tab != AppTab.CALENDAR) {
            yearOverviewYear.value = null
        }
    }

    fun openYearOverview(year: Int) {
        yearOverviewYear.value = year
    }

    fun closeYearOverview() {
        yearOverviewYear.value = null
    }

    fun selectDateFromYearOverview(date: JalaliDate) {
        selectedCalendarDate.value = date
        displayedCalendarMonth.value = date.copy(day = 1)
        yearOverviewYear.value = null
    }

    fun selectCalendarDate(date: JalaliDate) {
        selectedCalendarDate.value = date
        displayedCalendarMonth.value = date.copy(day = 1)
    }

    fun shiftCalendarMonth(delta: Int) {
        displayedCalendarMonth.value = JalaliCalendar.addMonths(displayedCalendarMonth.value, delta).copy(day = 1)
    }

    fun jumpCalendarToToday() {
        val today = JalaliCalendar.today()
        selectedCalendarDate.value = today
        displayedCalendarMonth.value = today.copy(day = 1)
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectTaskFilter(filter: TaskFilter) {
        taskFilter.value = filter
    }

    fun selectCategoryFilter(category: ReminderCategory?) {
        selectedCategoryFilter.value = if (selectedCategoryFilter.value == category) null else category
    }

    fun openNewReminder(date: JalaliDate = JalaliCalendar.today(), isAppointment: Boolean = false) {
        editorState.value = EditorState(
            isOpen = true,
            editingItem = null,
            initialDate = date,
            initialIsAppointment = isAppointment
        )
    }

    fun openEditReminder(item: ReminderEntity) {
        editorState.value = EditorState(
            isOpen = true,
            editingItem = item,
            initialDate = item.jalaliDate,
            initialIsAppointment = item.isAppointment
        )
    }

    fun closeEditor() {
        editorState.value = EditorState(isOpen = false)
    }

    fun saveReminder(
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
        isAppointment: Boolean,
        isCompleted: Boolean = false,
        completedAtMillis: Long? = null,
        createdAtMillis: Long = System.currentTimeMillis()
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val triggerMillis = JalaliCalendar.toMillis(date, hour, minute)
        val entity = ReminderEntity(
            id = existingId,
            title = cleanTitle,
            description = description.trim(),
            location = location.trim(),
            jalaliYear = date.year,
            jalaliMonth = date.month,
            jalaliDay = date.day,
            hour = hour,
            minute = minute,
            triggerAtMillis = triggerMillis,
            category = category.name,
            priority = priority.name,
            repeatRule = repeatRule.name,
            hasAlarm = hasAlarm,
            soundEnabled = soundEnabled,
            vibrateEnabled = vibrateEnabled,
            snoozeMinutes = snoozeMinutes,
            remindBeforeMinutes = remindBeforeMinutes,
            isAppointment = isAppointment,
            isCompleted = isCompleted,
            completedAtMillis = completedAtMillis,
            createdAtMillis = createdAtMillis
        )
        viewModelScope.launch {
            repository.save(entity)
            closeEditor()
            val countdown = com.example.util.PersianFormat.formatCountdownReadable(
                targetMillis = triggerMillis,
                nowMillis = System.currentTimeMillis(),
                usePersianDigits = uiState.value.preferences.usePersianDigits
            )
            statusMessage.value = if (existingId == 0L) {
                "یادآوری ثبت شد • $countdown"
            } else {
                "تغییرات ذخیره شد • $countdown"
            }
        }
    }

    fun toggleCompleted(item: ReminderEntity) {
        viewModelScope.launch {
            repository.toggleCompleted(item)
        }
    }

    fun toggleAlarm(item: ReminderEntity) {
        viewModelScope.launch {
            val updated = item.copy(hasAlarm = !item.hasAlarm)
            repository.save(updated)
            statusMessage.value = if (updated.hasAlarm) "آلارم تمام‌صفحه فعال شد" else "آلارم به اعلان معمولی تغییر یافت"
        }
    }

    fun deleteReminder(item: ReminderEntity) {
        viewModelScope.launch {
            repository.delete(item)
            closeEditor()
            statusMessage.value = "یادآوری حذف شد"
        }
    }

    fun deleteAllCompleted() {
        viewModelScope.launch {
            repository.deleteCompleted()
            statusMessage.value = "موارد انجام‌شده پاک شدند"
        }
    }

    fun scheduleTestAlarm() {
        alarmScheduler.scheduleTestAlarm(delaySeconds = 5)
        statusMessage.value = "آلارم آزمایشی ۵ ثانیه دیگر به صدا درمی‌آید"
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setUsePersianDigits(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setUsePersianDigits(enabled) }
    }

    fun setDefaultAlarmEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDefaultAlarmEnabled(enabled) }
    }

    fun setDefaultSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDefaultSoundEnabled(enabled) }
    }

    fun setDefaultVibrateEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDefaultVibrateEnabled(enabled) }
    }

    fun setDefaultSnoozeMinutes(minutes: Int) {
        viewModelScope.launch { prefsRepo.setDefaultSnoozeMinutes(minutes) }
    }

    fun setShowIranianOccasions(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowIranianOccasions(enabled) }
    }

    fun setFullScreenAlarmEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setFullScreenAlarmEnabled(enabled) }
    }

    fun setAlarmDurationSeconds(seconds: Int) {
        viewModelScope.launch { prefsRepo.setAlarmDurationSeconds(seconds) }
    }

    fun setAlarmRingtone(uri: String, title: String) {
        viewModelScope.launch {
            prefsRepo.setAlarmRingtone(uri, title)
            statusMessage.value = if (uri.isBlank()) {
                "زنگ آلارم به پیش‌فرض گوشی بازگردانده شد"
            } else {
                "زنگ آلارم روی «$title» تنظیم شد"
            }
        }
    }

    fun setAlarmVolumePercent(percent: Int) {
        viewModelScope.launch { prefsRepo.setAlarmVolumePercent(percent) }
    }

    suspend fun exportBackupJson(): String = repository.exportToJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            try {
                val count = repository.importFromJson(json)
                statusMessage.value = "${com.example.util.PersianFormat.formatNumber(count)} یادآوری بازیابی شد"
            } catch (_: Exception) {
                statusMessage.value = "فایل پشتیبان معتبر نیست"
            }
        }
    }

    fun showMessage(msg: String) {
        statusMessage.value = msg
    }

    fun clearMessage() {
        statusMessage.value = null
    }
}
