package com.pocketdev.voicecall_reminder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.pocketdev.voicecall_reminder.data.repository.ReminderRepository
import com.pocketdev.voicecall_reminder.data.repository.SettingsRepository
import com.pocketdev.voicecall_reminder.tts.VoiceAnnouncementManager
import com.pocketdev.voicecall_reminder.ui.MainViewModel
import com.pocketdev.voicecall_reminder.ui.navigation.FilterTab
import com.pocketdev.voicecall_reminder.ui.navigation.Screen
import com.pocketdev.voicecall_reminder.ui.screens.dashboard.DashboardScreen
import com.pocketdev.voicecall_reminder.ui.screens.details.ReminderDetailScreen
import com.pocketdev.voicecall_reminder.ui.screens.editor.ReminderEditorScreen
import com.pocketdev.voicecall_reminder.ui.screens.onboarding.OnboardingScreen
import com.pocketdev.voicecall_reminder.ui.screens.reminders.ReminderListScreen
import com.pocketdev.voicecall_reminder.ui.screens.settings.SettingsScreen
import com.pocketdev.voicecall_reminder.ui.theme.VoiceCallReminderTheme

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val reminderRepo = ReminderRepository.getInstance(this)
        val settingsRepo = SettingsRepository.getInstance(this)
        val ttsManager = VoiceAnnouncementManager(this)

        viewModel = MainViewModel(reminderRepo, settingsRepo, ttsManager)

        setContent {
            val settings by viewModel.settings.collectAsState()

            val isDarkTheme = when (settings.darkThemePreference) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }

            VoiceCallReminderTheme(
                darkTheme = isDarkTheme,
                dynamicColor = settings.dynamicColorEnabled
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val allReminders by viewModel.allReminders.collectAsState()
    val filteredReminders by viewModel.filteredReminders.collectAsState()
    val nextReminder by viewModel.nextUpcomingReminder.collectAsState()
    val todayCount by viewModel.todayRemindersCount.collectAsState()
    val upcomingCount by viewModel.upcomingRemindersCount.collectAsState()
    val completedCount by viewModel.completedRemindersCount.collectAsState()
    val selectedFilter by viewModel.selectedFilterTab.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val settings by viewModel.settings.collectAsState()

    // Handle back button press for sub-screens
    BackHandler(enabled = currentScreen !is Screen.Dashboard && currentScreen !is Screen.Onboarding) {
        viewModel.navigateBack()
    }

    when (val screen = currentScreen) {
        is Screen.Onboarding -> {
            OnboardingScreen(
                onComplete = { viewModel.completeOnboarding() },
                onTestVoice = { viewModel.testVoiceAnnouncement() }
            )
        }

        is Screen.Dashboard -> {
            DashboardScreen(
                nextReminder = nextReminder,
                allReminders = allReminders,
                todayCount = todayCount,
                upcomingCount = upcomingCount,
                completedCount = completedCount,
                onQuickAdd = { parsed -> viewModel.quickAddReminder(parsed) },
                onNavigateToCreate = { category -> viewModel.navigateTo(Screen.CreateReminder(category)) },
                onNavigateToList = { tab ->
                    viewModel.setFilterTab(tab)
                    viewModel.navigateTo(Screen.ReminderList(tab))
                },
                onNavigateToEdit = { id -> viewModel.navigateTo(Screen.EditReminder(id)) },
                onNavigateToDetail = { id -> viewModel.navigateTo(Screen.ReminderDetail(id)) },
                onNavigateToSettings = { viewModel.navigateTo(Screen.Settings) },
                onToggleComplete = { reminder -> viewModel.toggleComplete(reminder) },
                onSnooze = { id -> viewModel.snoozeReminder(id) },
                onDelete = { id -> viewModel.deleteReminder(id) },
                onTriggerTestCall = { context, reminder -> viewModel.triggerTestCall(context, reminder) }
            )
        }

        is Screen.ReminderList -> {
            ReminderListScreen(
                reminders = filteredReminders,
                selectedFilter = selectedFilter,
                searchQuery = searchQuery,
                selectedCategory = selectedCategory,
                onFilterSelected = { tab -> viewModel.setFilterTab(tab) },
                onCategorySelected = { cat -> viewModel.setSelectedCategory(cat) },
                onSearchQueryChanged = { query -> viewModel.setSearchQuery(query) },
                onNavigateToCreate = { viewModel.navigateTo(Screen.CreateReminder(selectedCategory)) },
                onNavigateToEdit = { id -> viewModel.navigateTo(Screen.EditReminder(id)) },
                onNavigateToDetail = { id -> viewModel.navigateTo(Screen.ReminderDetail(id)) },
                onNavigateBack = { viewModel.navigateBack() },
                onToggleComplete = { reminder -> viewModel.toggleComplete(reminder) },
                onSnooze = { id -> viewModel.snoozeReminder(id) },
                onDelete = { id -> viewModel.deleteReminder(id) },
                onTriggerTestCall = { context, reminder -> viewModel.triggerTestCall(context, reminder) }
            )
        }

        is Screen.CreateReminder -> {
            ReminderEditorScreen(
                existingReminder = null,
                initialCategory = screen.category,
                onSave = { reminder -> viewModel.saveReminder(reminder) },
                onCancel = { viewModel.navigateBack() }
            )
        }

        is Screen.EditReminder -> {
            val existing = allReminders.find { it.id == screen.reminderId }
            ReminderEditorScreen(
                existingReminder = existing,
                onSave = { reminder -> viewModel.saveReminder(reminder) },
                onCancel = { viewModel.navigateBack() }
            )
        }

        is Screen.ReminderDetail -> {
            val reminder = allReminders.find { it.id == screen.reminderId }
            ReminderDetailScreen(
                reminder = reminder,
                onNavigateBack = { viewModel.navigateBack() },
                onNavigateToEdit = { id -> viewModel.navigateTo(Screen.EditReminder(id)) },
                onToggleComplete = { r -> viewModel.toggleComplete(r) },
                onToggleSubtask = { subtaskId -> viewModel.toggleSubtask(screen.reminderId, subtaskId) },
                onSnooze = { id -> viewModel.snoozeReminder(id) },
                onDelete = { id -> viewModel.deleteReminder(id) },
                onTriggerTestCall = { context, r -> viewModel.triggerTestCall(context, r) }
            )
        }

        is Screen.Settings -> {
            SettingsScreen(
                settings = settings,
                onUpdateTheme = { theme -> viewModel.updateTheme(theme) },
                onUpdateDynamicColor = { enabled -> viewModel.updateDynamicColor(enabled) },
                onUpdateSpeechRate = { rate -> viewModel.updateSpeechRate(rate) },
                onUpdatePitch = { pitch -> viewModel.updatePitch(pitch) },
                onUpdateLanguage = { lang -> viewModel.updateLanguage(lang) },
                onUpdateDefaultSnooze = { mins -> viewModel.updateDefaultSnooze(mins) },
                onUpdateDefaultSound = { sound -> viewModel.updateDefaultSound(sound) },
                onUpdateDefaultVibration = { enabled -> viewModel.updateDefaultVibration(enabled) },
                onTestVoiceAnnouncement = { viewModel.testVoiceAnnouncement() },
                onExportJson = { viewModel.exportRemindersJson() },
                onImportJson = { json -> viewModel.importRemindersJson(json) },
                onNavigateBack = { viewModel.navigateBack() }
            )
        }
    }
}
