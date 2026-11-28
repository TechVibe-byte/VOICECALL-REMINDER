package com.pocketdev.voicecall_reminder.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class RepeatInterval {
    NONE,
    DAILY,
    WEEKDAYS,
    WEEKLY,
    YEARLY,
    CUSTOM_DAYS
}

enum class ReminderStatus {
    SCHEDULED,
    COMPLETED,
    MISSED,
    SNOOZED
}

enum class ReminderCategory(val displayName: String, val emoji: String) {
    GENERAL("General", "📝"),
    BIRTHDAY("Birthday", "🎂"),
    WEDDING("Wedding", "💍"),
    ANNIVERSARY("Anniversary", "🥂"),
    CELEBRATION("Celebration", "🎉"),
    HEALTH("Health & Meds", "💊"),
    WORK("Work & Tasks", "💼"),
    PERSONAL("Personal", "🏡"),
    HABITS("Daily Habits", "⚡"),
    FINANCE("Bills & Finance", "💳")
}

enum class CallerPersona(val displayName: String, val callerTitle: String, val emoji: String) {
    ASSISTANT("Personal Assistant", "VoiceCall Assistant", "🤖"),
    CELEBRATION_HOST("Celebration Host", "Party & Celebration Host", "🎉"),
    EVENT_PLANNER("Event Planner", "Wedding & Event Coordinator", "🎩"),
    HEALTH_COACH("Dr. Clinic", "Health & Wellness Clinic", "🩺"),
    FITNESS_COACH("Fitness Coach", "Fitness & Workout Trainer", "🏋️"),
    WORK_OFFICE("Work Boss", "Office Operations", "🏢"),
    FUTURE_SELF("Future Self", "Your Future Self", "🚀")
}

data class SubTask(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val isCompleted: Boolean = false
)

enum class VibrationPattern(val displayName: String, val pattern: LongArray) {
    STANDARD("Standard", longArrayOf(0, 500, 500, 500)),
    HEARTBEAT("Heartbeat", longArrayOf(0, 120, 150, 250, 800)),
    URGENT_PULSE("Urgent Pulse", longArrayOf(0, 80, 80, 80, 80, 80, 500)),
    GENTLE_WAVE("Gentle Wave", longArrayOf(0, 100, 200, 200, 200, 400)),
    SOS("SOS Alert", longArrayOf(0, 150, 100, 150, 100, 150, 300, 400, 100, 400, 100, 400, 300, 150, 100, 150, 100, 150))
}

data class Reminder(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val scheduledTimeEpochMillis: Long,
    val repeatInterval: RepeatInterval = RepeatInterval.NONE,
    val customDaysOfWeek: List<Int> = emptyList(), // Calendar.SUNDAY(1) to Calendar.SATURDAY(7)
    val isVoiceAnnouncementEnabled: Boolean = true,
    val alertSound: String = "Default",
    val isVibrationEnabled: Boolean = true,
    val snoozeDurationMinutes: Int = 5,
    val status: ReminderStatus = ReminderStatus.SCHEDULED,
    val category: ReminderCategory = ReminderCategory.GENERAL,
    val callerPersona: CallerPersona = CallerPersona.ASSISTANT,
    val preReminderMinutes: Int = 0,
    val subtasks: List<SubTask> = emptyList(),
    val isNagMode: Boolean = false,
    val nagIntervalMinutes: Int = 2,
    val nagRemainingCount: Int = 3,
    val customRingtoneUri: String? = null,
    val vibrationPattern: VibrationPattern = VibrationPattern.STANDARD,
    val voiceMemoPath: String? = null,
    val contactName: String? = null,
    val contactPhoneNumber: String? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val lastTriggeredEpochMillis: Long? = null
) {
    val completedSubtasksCount: Int get() = subtasks.count { it.isCompleted }
    val totalSubtasksCount: Int get() = subtasks.size
    val hasSubtasks: Boolean get() = subtasks.isNotEmpty()
    val hasContact: Boolean get() = !contactPhoneNumber.isNullOrBlank() || !contactName.isNullOrBlank()
    val contactDisplayName: String get() = contactName?.takeIf { it.isNotBlank() } ?: contactPhoneNumber ?: ""
    val isCompleted: Boolean
        get() = status == ReminderStatus.COMPLETED

    val isMissed: Boolean
        get() = status == ReminderStatus.MISSED || 
                (status == ReminderStatus.SCHEDULED && scheduledTimeEpochMillis < System.currentTimeMillis() - 60_000L)

    val isUpcoming: Boolean
        get() = (status == ReminderStatus.SCHEDULED || status == ReminderStatus.SNOOZED) && 
                scheduledTimeEpochMillis >= System.currentTimeMillis() - 60_000L

    val isToday: Boolean
        get() {
            val reminderCal = Calendar.getInstance().apply { timeInMillis = scheduledTimeEpochMillis }
            val nowCal = Calendar.getInstance()
            return reminderCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
                   reminderCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)
        }

    val formattedTime: String
        get() = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(scheduledTimeEpochMillis))

    val formattedDate: String
        get() {
            val now = Calendar.getInstance()
            val reminderCal = Calendar.getInstance().apply { timeInMillis = scheduledTimeEpochMillis }
            
            return when {
                isToday -> "Today"
                now.get(Calendar.YEAR) == reminderCal.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) + 1 == reminderCal.get(Calendar.DAY_OF_YEAR) -> "Tomorrow"
                now.get(Calendar.YEAR) == reminderCal.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) - 1 == reminderCal.get(Calendar.DAY_OF_YEAR) -> "Yesterday"
                else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(scheduledTimeEpochMillis))
            }
        }

    val formattedDateTime: String
        get() = "$formattedDate at $formattedTime"

    val repeatLabel: String
        get() = when (repeatInterval) {
            RepeatInterval.NONE -> "One-time"
            RepeatInterval.DAILY -> "Daily"
            RepeatInterval.WEEKDAYS -> "Weekdays"
            RepeatInterval.WEEKLY -> "Weekly"
            RepeatInterval.YEARLY -> "Yearly"
            RepeatInterval.CUSTOM_DAYS -> {
                if (customDaysOfWeek.isEmpty()) "Custom"
                else {
                    val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                    customDaysOfWeek.sorted()
                        .mapNotNull { if (it in 1..7) dayNames[it - 1] else null }
                        .joinToString(", ")
                }
            }
        }

    val preReminderLabel: String
        get() = when (preReminderMinutes) {
            0 -> "At time"
            15 -> "15m before"
            30 -> "30m before"
            60 -> "1h before"
            120 -> "2h before"
            1440 -> "1 day before"
            2880 -> "2 days before"
            10080 -> "1 week before"
            else -> "${preReminderMinutes}m prior"
        }
}
