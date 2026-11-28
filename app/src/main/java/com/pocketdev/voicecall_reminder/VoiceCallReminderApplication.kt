package com.pocketdev.voicecall_reminder

import android.app.Application
import com.pocketdev.voicecall_reminder.data.database.ReminderDatabaseHelper
import com.pocketdev.voicecall_reminder.data.repository.ReminderRepository
import com.pocketdev.voicecall_reminder.data.repository.SettingsRepository
import com.pocketdev.voicecall_reminder.notification.NotificationHelper

class VoiceCallReminderApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // 1. Initialize notification channels
        NotificationHelper.getInstance(this).createNotificationChannels()

        // 2. Initialize database & repositories
        ReminderDatabaseHelper.getInstance(this)
        ReminderRepository.getInstance(this)
        SettingsRepository.getInstance(this)
    }
}
