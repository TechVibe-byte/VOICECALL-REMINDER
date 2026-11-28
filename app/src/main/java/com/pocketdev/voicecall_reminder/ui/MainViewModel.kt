package com.pocketdev.voicecall_reminder.ui

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketdev.voicecall_reminder.ReminderCallActivity
import com.pocketdev.voicecall_reminder.alarm.ReminderScheduler
import com.pocketdev.voicecall_reminder.data.model.AppSettings
import com.pocketdev.voicecall_reminder.data.model.Reminder
import com.pocketdev.voicecall_reminder.data.model.ReminderCategory
import com.pocketdev.voicecall_reminder.data.model.ReminderStatus
import com.pocketdev.voicecall_reminder.data.model.SubTask
import com.pocketdev.voicecall_reminder.data.repository.ReminderRepository
import com.pocketdev.voicecall_reminder.data.repository.SettingsRepository
import com.pocketdev.voicecall_reminder.tts.VoiceAnnouncementManager
import com.pocketdev.voicecall_reminder.ui.navigation.FilterTab
import com.pocketdev.voicecall_reminder.ui.navigation.Screen
import com.pocketdev.voicecall_reminder.util.ParsedReminderInput
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val reminderRepository: ReminderRepository,
    private val settingsRepository: SettingsRepository,
    private val ttsManager: VoiceAnnouncementManager
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow

    private val _currentScreen = MutableStateFlow<Screen>(
        if (settings.value.hasCompletedOnboarding) Screen.Dashboard else Screen.Onboarding
    )
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val screenBackStack = mutableListOf<Screen>()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilterTab = MutableStateFlow(FilterTab.ALL)
    val selectedFilterTab: StateFlow<FilterTab> = _selectedFilterTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow<ReminderCategory?>(null)
    val selectedCategory: StateFlow<ReminderCategory?> = _selectedCategory.asStateFlow()

    val allReminders: StateFlow<List<Reminder>> = reminderRepository.remindersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredReminders: StateFlow<List<Reminder>> = combine(
        allReminders,
        _searchQuery,
        _selectedFilterTab,
        _selectedCategory
    ) { reminders, query, tab, cat ->
        var list = reminders

        // Apply Tab Filter
        list = when (tab) {
            FilterTab.ALL -> list
            FilterTab.UPCOMING -> list.filter { it.isUpcoming }
            FilterTab.TODAY -> list.filter { it.isToday && !it.isCompleted }
            FilterTab.COMPLETED -> list.filter { it.isCompleted }
            FilterTab.MISSED -> list.filter { it.isMissed }
        }

        // Apply Category Filter
        if (cat != null) {
            list = list.filter { it.category == cat }
        }

        // Apply Search Query Filter
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            list = list.filter {
                it.title.lowercase().contains(q) || it.description.lowercase().contains(q)
            }
        }

        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val nextUpcomingReminder: StateFlow<Reminder?> = allReminders.combine(_currentScreen) { reminders, _ ->
        val now = System.currentTimeMillis() - 60_000L
        reminders.filter {
            (it.status == ReminderStatus.SCHEDULED || it.status == ReminderStatus.SNOOZED) &&
            it.scheduledTimeEpochMillis >= now
        }.minByOrNull { it.scheduledTimeEpochMillis }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val todayRemindersCount: StateFlow<Int> = allReminders.combine(_currentScreen) { reminders, _ ->
        reminders.count { it.isToday }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val upcomingRemindersCount: StateFlow<Int> = allReminders.combine(_currentScreen) { reminders, _ ->
        reminders.count { it.isUpcoming }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedRemindersCount: StateFlow<Int> = allReminders.combine(_currentScreen) { reminders, _ ->
        reminders.count { it.isCompleted }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val streakDays: StateFlow<Int> = allReminders.combine(_currentScreen) { reminders, _ ->
        calculateStreak(reminders)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completionRatePercentage: StateFlow<Int> = allReminders.combine(_currentScreen) { reminders, _ ->
        val total = reminders.size
        if (total == 0) 0
        else {
            val completed = reminders.count { it.isCompleted }
            ((completed.toFloat() / total) * 100).toInt()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun navigateTo(screen: Screen) {
        if (_currentScreen.value != screen) {
            screenBackStack.add(_currentScreen.value)
            _currentScreen.value = screen
        }
    }

    fun navigateBack(): Boolean {
        return if (screenBackStack.isNotEmpty()) {
            _currentScreen.value = screenBackStack.removeAt(screenBackStack.size - 1)
            true
        } else false
    }

    fun completeOnboarding() {
        settingsRepository.setOnboardingCompleted()
        screenBackStack.clear()
        _currentScreen.value = Screen.Dashboard
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterTab(tab: FilterTab) {
        _selectedFilterTab.value = tab
    }

    fun setSelectedCategory(category: ReminderCategory?) {
        _selectedCategory.value = category
    }

    suspend fun exportRemindersJson(): String {
        return reminderRepository.exportRemindersToJson()
    }

    suspend fun importRemindersJson(json: String): Int {
        return reminderRepository.importRemindersFromJson(json)
    }

    fun saveReminder(reminder: Reminder) {
        viewModelScope.launch {
            reminderRepository.saveReminder(reminder)
            navigateBack()
        }
    }

    fun deleteReminder(reminderId: Long) {
        viewModelScope.launch {
            reminderRepository.deleteReminder(reminderId)
            if (_currentScreen.value is Screen.ReminderDetail) {
                navigateBack()
            }
        }
    }

    fun toggleComplete(reminder: Reminder) {
        viewModelScope.launch {
            if (reminder.isCompleted) {
                // Re-activate reminder
                val updated = reminder.copy(
                    status = ReminderStatus.SCHEDULED,
                    scheduledTimeEpochMillis = System.currentTimeMillis() + (10 * 60 * 1000L) // +10m
                )
                reminderRepository.saveReminder(updated)
            } else {
                reminderRepository.markCompleted(reminder.id)
            }
        }
    }

    fun snoozeReminder(reminderId: Long, durationMinutes: Int = 5) {
        viewModelScope.launch {
            reminderRepository.snoozeReminder(reminderId, durationMinutes)
        }
    }

    fun updateTheme(theme: String) {
        settingsRepository.updateTheme(theme)
    }

    fun updateDynamicColor(enabled: Boolean) {
        settingsRepository.updateDynamicColor(enabled)
    }

    fun updateSpeechRate(rate: Float) {
        settingsRepository.updateSpeechRate(rate)
    }

    fun updatePitch(pitch: Float) {
        settingsRepository.updatePitch(pitch)
    }

    fun updateLanguage(lang: String) {
        settingsRepository.updateLanguage(lang)
    }

    fun updateDefaultSnooze(minutes: Int) {
        settingsRepository.updateDefaultSnoozeMinutes(minutes)
    }

    fun updateDefaultSound(sound: String) {
        settingsRepository.updateDefaultSound(sound)
    }

    fun updateDefaultVibration(enabled: Boolean) {
        settingsRepository.updateDefaultVibration(enabled)
    }

    fun testVoiceAnnouncement(sampleText: String? = null) {
        val s = settings.value
        val text = sampleText ?: "This is your Nomatic Remind announcement. Drink water and take a five-minute stretch break!"
        ttsManager.testSpeech(text, s.ttsSpeechRate, s.ttsPitch, s.ttsLanguageTag)
    }

    fun quickAddReminder(parsed: ParsedReminderInput) {
        val preMinutes = when (parsed.category) {
            ReminderCategory.BIRTHDAY -> 1440 // 1 day before
            ReminderCategory.WEDDING -> 2880 // 2 days before
            ReminderCategory.ANNIVERSARY -> 1440 // 1 day before
            ReminderCategory.CELEBRATION -> 60 // 1 hour before
            else -> 0
        }
        val starterSubtasks = when (parsed.category) {
            ReminderCategory.BIRTHDAY -> listOf(
                SubTask(title = "Buy birthday gift & card"),
                SubTask(title = "Order cake or celebratory flowers"),
                SubTask(title = "Call / send birthday wishes")
            )
            ReminderCategory.WEDDING -> listOf(
                SubTask(title = "Confirm RSVP & venue location"),
                SubTask(title = "Prepare wedding gift or envelope"),
                SubTask(title = "Pick up formal attire & shoes"),
                SubTask(title = "Congratulate newlyweds")
            )
            ReminderCategory.ANNIVERSARY -> listOf(
                SubTask(title = "Book special dinner reservation"),
                SubTask(title = "Get anniversary gift & flowers"),
                SubTask(title = "Write anniversary card")
            )
            else -> emptyList()
        }
        val reminder = Reminder(
            title = parsed.title,
            scheduledTimeEpochMillis = parsed.targetEpochMillis,
            repeatInterval = parsed.repeatInterval,
            category = parsed.category,
            callerPersona = parsed.callerPersona,
            preReminderMinutes = preMinutes,
            subtasks = starterSubtasks
        )
        viewModelScope.launch {
            reminderRepository.saveReminder(reminder)
        }
    }

    fun toggleSubtask(reminderId: Long, subtaskId: String) {
        viewModelScope.launch {
            reminderRepository.toggleSubtask(reminderId, subtaskId)
        }
    }

    fun triggerTestCall(context: Context, reminder: Reminder) {
        val intent = Intent(context, ReminderCallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(ReminderScheduler.EXTRA_REMINDER_ID, reminder.id)
            putExtra(ReminderScheduler.EXTRA_REMINDER_TITLE, reminder.title)
            putExtra(ReminderScheduler.EXTRA_REMINDER_DESCRIPTION, reminder.description)
            putExtra(ReminderScheduler.EXTRA_REMINDER_SOUND, reminder.alertSound)
            putExtra(ReminderScheduler.EXTRA_REMINDER_VIBRATE, reminder.isVibrationEnabled)
            putExtra(ReminderScheduler.EXTRA_REMINDER_VOICE, reminder.isVoiceAnnouncementEnabled)
            putExtra(ReminderScheduler.EXTRA_REMINDER_CATEGORY, reminder.category.name)
            putExtra(ReminderScheduler.EXTRA_REMINDER_CALLER, reminder.callerPersona.name)
            putExtra(ReminderScheduler.EXTRA_REMINDER_CUSTOM_RINGTONE, reminder.customRingtoneUri)
            putExtra(ReminderScheduler.EXTRA_REMINDER_VIBRATION_PATTERN, reminder.vibrationPattern.name)
            putExtra(ReminderScheduler.EXTRA_REMINDER_VOICE_MEMO, reminder.voiceMemoPath)
            putExtra(ReminderScheduler.EXTRA_REMINDER_IS_NAG, reminder.isNagMode)
            putExtra(ReminderScheduler.EXTRA_REMINDER_CONTACT_NAME, reminder.contactName)
            putExtra(ReminderScheduler.EXTRA_REMINDER_CONTACT_PHONE, reminder.contactPhoneNumber)
        }
        context.startActivity(intent)
    }

    private fun calculateStreak(reminders: List<Reminder>): Int {
        val completedDates = reminders.filter { it.isCompleted && it.lastTriggeredEpochMillis != null }
            .map {
                val cal = Calendar.getInstance().apply { timeInMillis = it.lastTriggeredEpochMillis!! }
                "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
            }.toSet()
        if (completedDates.isEmpty()) return if (reminders.any { it.isCompleted }) 1 else 0

        var streak = 0
        val checkCal = Calendar.getInstance()
        while (true) {
            val key = "${checkCal.get(Calendar.YEAR)}-${checkCal.get(Calendar.DAY_OF_YEAR)}"
            if (completedDates.contains(key)) {
                streak++
                checkCal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                if (streak == 0) {
                    checkCal.add(Calendar.DAY_OF_YEAR, -1)
                    val yesterdayKey = "${checkCal.get(Calendar.YEAR)}-${checkCal.get(Calendar.DAY_OF_YEAR)}"
                    if (completedDates.contains(yesterdayKey)) {
                        streak++
                        checkCal.add(Calendar.DAY_OF_YEAR, -1)
                        continue
                    }
                }
                break
            }
        }
        return streak.coerceAtLeast(if (reminders.any { it.isCompleted }) 1 else 0)
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
