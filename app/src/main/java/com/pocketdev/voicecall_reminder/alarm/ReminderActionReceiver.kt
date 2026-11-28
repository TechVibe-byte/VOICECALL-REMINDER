package com.pocketdev.voicecall_reminder.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pocketdev.voicecall_reminder.data.repository.ReminderRepository
import com.pocketdev.voicecall_reminder.notification.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_DISMISS_CALL_SCREEN = "com.pocketdev.voicecall_reminder.ACTION_DISMISS_CALL_SCREEN"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1L)
        if (reminderId == -1L) return

        // Stop the foreground alarm service and ringtone immediately
        ReminderAlarmService.stopAlarm(context)

        val notificationHelper = NotificationHelper.getInstance(context)
        notificationHelper.dismissNotification(reminderId)

        // Dismiss full-screen call activity if currently active in foreground/background
        context.sendBroadcast(Intent(ACTION_DISMISS_CALL_SCREEN).apply {
            setPackage(context.packageName)
        })

        val pendingResult = goAsync()
        val repository = ReminderRepository.getInstance(context)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    NotificationHelper.ACTION_SNOOZE -> {
                        repository.snoozeReminder(reminderId, 5)
                    }
                    NotificationHelper.ACTION_DISMISS -> {
                        val wasNagged = repository.handleNagEscalation(reminderId)
                        if (!wasNagged) {
                            repository.markMissed(reminderId)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
