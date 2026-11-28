package com.pocketdev.voicecall_reminder.ui.navigation

import com.pocketdev.voicecall_reminder.data.model.ReminderCategory

sealed class Screen {
    object Onboarding : Screen()
    object Dashboard : Screen()
    data class ReminderList(val initialFilter: FilterTab = FilterTab.ALL) : Screen()
    data class CreateReminder(val category: ReminderCategory? = null) : Screen()
    data class EditReminder(val reminderId: Long) : Screen()
    data class ReminderDetail(val reminderId: Long) : Screen()
    object Settings : Screen()
}

enum class FilterTab(val displayName: String) {
    ALL("All"),
    UPCOMING("Upcoming"),
    TODAY("Today"),
    COMPLETED("Completed"),
    MISSED("Missed")
}
