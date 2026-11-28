package com.pocketdev.voicecall_reminder.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.util.Log
import com.pocketdev.voicecall_reminder.ReminderCallActivity
import com.pocketdev.voicecall_reminder.notification.NotificationHelper

class ReminderAlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "ReminderAlarmReceiver"
        private const val WAKELOCK_TAG = "VoiceCallReminder:AlarmWakeLock"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1L)
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_TITLE) ?: "Reminder"
        val description = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_DESCRIPTION) ?: ""
        val sound = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_SOUND) ?: "Default"
        val vibrate = intent.getBooleanExtra(ReminderScheduler.EXTRA_REMINDER_VIBRATE, true)
        val voice = intent.getBooleanExtra(ReminderScheduler.EXTRA_REMINDER_VOICE, true)
        val isPreReminder = intent.getBooleanExtra(ReminderScheduler.EXTRA_IS_PRE_REMINDER, false)
        val category = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CATEGORY) ?: "GENERAL"
        val callerPersona = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CALLER) ?: "ASSISTANT"
        val customRingtone = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CUSTOM_RINGTONE)
        val vibrationPattern = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_VIBRATION_PATTERN) ?: "STANDARD"
        val voiceMemo = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_VOICE_MEMO)
        val isNag = intent.getBooleanExtra(ReminderScheduler.EXTRA_REMINDER_IS_NAG, false)
        val contactName = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CONTACT_NAME)
        val contactPhone = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CONTACT_PHONE)

        Log.d(TAG, "Alarm received for reminder $reminderId: '$title' (isPre=$isPreReminder, nag=$isNag, contact=$contactName)")

        if (reminderId == -1L) return

        if (isPreReminder) {
            val notificationHelper = NotificationHelper.getInstance(context)
            notificationHelper.showPreReminderNotification(
                reminderId = reminderId,
                title = title,
                description = description,
                category = category,
                callerPersona = callerPersona
            )
            return
        }

        // Acquire a short wake lock to guarantee CPU remains active while starting UI/notification
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        @Suppress("DEPRECATION")
        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            WAKELOCK_TAG
        )
        wakeLock.acquire(10_000L) // 10 seconds max

        try {
            // 1. Start foreground alarm service (Google Clock style: ongoing audio + persistent notification)
            ReminderAlarmService.startAlarm(context, intent)

            // 2. Launch full-screen ReminderCallActivity
            val callIntent = Intent(context, ReminderCallActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(ReminderScheduler.EXTRA_REMINDER_ID, reminderId)
                putExtra(ReminderScheduler.EXTRA_REMINDER_TITLE, title)
                putExtra(ReminderScheduler.EXTRA_REMINDER_DESCRIPTION, description)
                putExtra(ReminderScheduler.EXTRA_REMINDER_SOUND, sound)
                putExtra(ReminderScheduler.EXTRA_REMINDER_VIBRATE, vibrate)
                putExtra(ReminderScheduler.EXTRA_REMINDER_VOICE, voice)
                putExtra(ReminderScheduler.EXTRA_REMINDER_CATEGORY, category)
                putExtra(ReminderScheduler.EXTRA_REMINDER_CALLER, callerPersona)
                putExtra(ReminderScheduler.EXTRA_REMINDER_CUSTOM_RINGTONE, customRingtone)
                putExtra(ReminderScheduler.EXTRA_REMINDER_VIBRATION_PATTERN, vibrationPattern)
                putExtra(ReminderScheduler.EXTRA_REMINDER_VOICE_MEMO, voiceMemo)
                putExtra(ReminderScheduler.EXTRA_REMINDER_IS_NAG, isNag)
                putExtra(ReminderScheduler.EXTRA_REMINDER_CONTACT_NAME, contactName)
                putExtra(ReminderScheduler.EXTRA_REMINDER_CONTACT_PHONE, contactPhone)
            }
            context.startActivity(callIntent)
        } catch (e: Exception) {
            Log.e(TAG, "Error handling reminder alarm", e)
        }
    }
}
