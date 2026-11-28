package com.pocketdev.voicecall_reminder.data.repository

import android.content.Context
import com.pocketdev.voicecall_reminder.alarm.ReminderScheduler
import com.pocketdev.voicecall_reminder.data.database.ReminderDao
import com.pocketdev.voicecall_reminder.data.database.ReminderDatabaseHelper
import com.pocketdev.voicecall_reminder.data.model.Reminder
import com.pocketdev.voicecall_reminder.data.model.ReminderStatus
import com.pocketdev.voicecall_reminder.data.model.RepeatInterval
import com.pocketdev.voicecall_reminder.data.model.SubTask
import com.pocketdev.voicecall_reminder.widget.ReminderAppWidgetProvider
import kotlinx.coroutines.flow.Flow

class ReminderRepository(
    private val dao: ReminderDao,
    private val scheduler: ReminderScheduler,
    private val appContext: Context? = null
) {

    companion object {
        @Volatile
        private var INSTANCE: ReminderRepository? = null

        fun getInstance(context: Context): ReminderRepository {
            return INSTANCE ?: synchronized(this) {
                val dbHelper = ReminderDatabaseHelper.getInstance(context)
                val scheduler = ReminderScheduler.getInstance(context)
                INSTANCE ?: ReminderRepository(dbHelper, scheduler, context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private fun notifyWidget() {
        appContext?.let {
            ReminderAppWidgetProvider.updateAllWidgets(it)
        }
    }

    val remindersFlow: Flow<List<Reminder>> = dao.getAllFlow()

    suspend fun getAllReminders(): List<Reminder> = dao.getAll()

    suspend fun getReminderById(id: Long): Reminder? = dao.getById(id)

    suspend fun getNextUpcomingReminder(): Reminder? = dao.getNextUpcoming()

    suspend fun saveReminder(reminder: Reminder): Long {
        val resultId = if (reminder.id == 0L) {
            val newId = dao.insert(reminder)
            val saved = reminder.copy(id = newId)
            scheduler.schedule(saved)
            newId
        } else {
            dao.update(reminder)
            scheduler.cancel(reminder.id)
            if (reminder.status == ReminderStatus.SCHEDULED || reminder.status == ReminderStatus.SNOOZED) {
                scheduler.schedule(reminder)
            }
            reminder.id
        }
        notifyWidget()
        return resultId
    }

    suspend fun deleteReminder(id: Long) {
        scheduler.cancel(id)
        dao.delete(id)
        notifyWidget()
    }

    suspend fun markCompleted(id: Long) {
        val reminder = dao.getById(id) ?: return
        scheduler.cancel(id)

        if (reminder.repeatInterval != RepeatInterval.NONE) {
            val nextTime = scheduler.calculateNextOccurrence(reminder)
            if (nextTime != null) {
                val updatedRecurring = reminder.copy(
                    scheduledTimeEpochMillis = nextTime,
                    status = ReminderStatus.SCHEDULED,
                    lastTriggeredEpochMillis = System.currentTimeMillis()
                )
                dao.update(updatedRecurring)
                scheduler.schedule(updatedRecurring)
                notifyWidget()
                return
            }
        }

        dao.updateStatus(id, ReminderStatus.COMPLETED)
        notifyWidget()
    }

    suspend fun snoozeReminder(id: Long, snoozeMinutes: Int? = null) {
        val reminder = dao.getById(id) ?: return
        val duration = snoozeMinutes ?: reminder.snoozeDurationMinutes
        scheduler.cancel(id)
        val newTime = scheduler.snooze(reminder, duration)
        dao.snooze(id, newTime)
        notifyWidget()
    }

    suspend fun markMissed(id: Long) {
        scheduler.cancel(id)
        dao.updateStatus(id, ReminderStatus.MISSED)
        notifyWidget()
    }

    suspend fun updateSubtasks(id: Long, subtasks: List<SubTask>) {
        dao.updateSubtasks(id, subtasks)
        notifyWidget()
    }

    suspend fun toggleSubtask(reminderId: Long, subtaskId: String) {
        val reminder = dao.getById(reminderId) ?: return
        val updatedSubtasks = reminder.subtasks.map {
            if (it.id == subtaskId) it.copy(isCompleted = !it.isCompleted) else it
        }
        dao.updateSubtasks(reminderId, updatedSubtasks)
        notifyWidget()
    }

    suspend fun handleNagEscalation(id: Long): Boolean {
        val reminder = dao.getById(id) ?: return false
        if (reminder.isNagMode && reminder.nagRemainingCount > 0) {
            val nextNagTime = System.currentTimeMillis() + (reminder.nagIntervalMinutes * 60_000L)
            dao.triggerNagSnooze(id, nextNagTime, reminder.nagRemainingCount - 1)
            val updated = reminder.copy(
                scheduledTimeEpochMillis = nextNagTime,
                status = ReminderStatus.SNOOZED,
                nagRemainingCount = reminder.nagRemainingCount - 1
            )
            scheduler.schedule(updated)
            notifyWidget()
            return true
        }
        return false
    }

    suspend fun rescheduleAllActive() {
        val active = dao.getActiveScheduled()
        val now = System.currentTimeMillis()
        for (reminder in active) {
            if (reminder.scheduledTimeEpochMillis > now) {
                scheduler.schedule(reminder)
            } else if (reminder.repeatInterval != RepeatInterval.NONE) {
                val nextTime = scheduler.calculateNextOccurrence(reminder)
                if (nextTime != null && nextTime > now) {
                    val updated = reminder.copy(
                        scheduledTimeEpochMillis = nextTime,
                        status = ReminderStatus.SCHEDULED
                    )
                    dao.update(updated)
                } else {
                    dao.updateStatus(reminder.id, ReminderStatus.MISSED)
                }
            } else {
                dao.updateStatus(reminder.id, ReminderStatus.MISSED)
            }
        }
        notifyWidget()
    }

    suspend fun exportRemindersToJson(): String = dao.exportToJson()

    suspend fun importRemindersFromJson(jsonString: String): Int {
        val count = dao.importFromJson(jsonString)
        rescheduleAllActive()
        notifyWidget()
        return count
    }
}
