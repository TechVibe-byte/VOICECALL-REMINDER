package com.pocketdev.voicecall_reminder.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.pocketdev.voicecall_reminder.MainActivity
import com.pocketdev.voicecall_reminder.R
import com.pocketdev.voicecall_reminder.ReminderCallActivity
import com.pocketdev.voicecall_reminder.alarm.ReminderActionReceiver
import com.pocketdev.voicecall_reminder.alarm.ReminderScheduler

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_CALLS_ID = "voicecall_reminder_calls_channel"
        const val CHANNEL_GENERAL_ID = "voicecall_reminder_general_channel"

        const val ACTION_ANSWER = "com.pocketdev.voicecall_reminder.ACTION_ANSWER"
        const val ACTION_SNOOZE = "com.pocketdev.voicecall_reminder.ACTION_SNOOZE"
        const val ACTION_DISMISS = "com.pocketdev.voicecall_reminder.ACTION_DISMISS"

        @Volatile
        private var INSTANCE: NotificationHelper? = null

        fun getInstance(context: Context): NotificationHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NotificationHelper(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)

            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build()

            // High importance reminder call channel with full-screen heads-up capability
            val callChannel = NotificationChannel(
                CHANNEL_CALLS_ID,
                context.getString(R.string.channel_reminder_calls_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_reminder_calls_description)
                setSound(alarmSound, audioAttributes)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 500)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setShowBadge(true)
            }

            // General notification channel
            val generalChannel = NotificationChannel(
                CHANNEL_GENERAL_ID,
                context.getString(R.string.channel_reminder_notifications_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.channel_reminder_notifications_description)
                enableVibration(true)
            }

            notificationManager.createNotificationChannel(callChannel)
            notificationManager.createNotificationChannel(generalChannel)
        }
    }

    fun buildCallNotification(
        reminderId: Long,
        title: String,
        description: String,
        sound: String = "Default",
        vibrate: Boolean = true,
        voice: Boolean = true,
        category: String = "GENERAL",
        callerPersona: String = "ASSISTANT",
        customRingtone: String? = null,
        vibrationPattern: String = "STANDARD",
        voiceMemo: String? = null,
        isNag: Boolean = false,
        contactName: String? = null,
        contactPhone: String? = null
    ): Notification {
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

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            if (reminderId > 0) reminderId.toInt() else 9999,
            callIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action: Answer
        val answerIntent = Intent(context, ReminderCallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            action = ACTION_ANSWER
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
        val answerPendingIntent = PendingIntent.getActivity(
            context,
            if (reminderId > 0) (reminderId + 1000).toInt() else 10999,
            answerIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action: Snooze
        val snoozeIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(ReminderScheduler.EXTRA_REMINDER_ID, reminderId)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            if (reminderId > 0) (reminderId + 2000).toInt() else 11999,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action: Dismiss
        val dismissIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = ACTION_DISMISS
            putExtra(ReminderScheduler.EXTRA_REMINDER_ID, reminderId)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            if (reminderId > 0) (reminderId + 3000).toInt() else 12999,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val callerTitle = when (callerPersona) {
            "HEALTH_COACH" -> "Dr. Clinic"
            "FITNESS_COACH" -> "Fitness Coach"
            "WORK_OFFICE" -> "Work Boss"
            "FUTURE_SELF" -> "Future Self"
            else -> "Personal Assistant"
        }

        return NotificationCompat.Builder(context, CHANNEL_CALLS_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Incoming Call: $callerTitle")
            .setContentText(title)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(if (description.isNotBlank()) "$title\n$description" else title)
                    .setSummaryText(callerTitle)
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(false)
            .setOngoing(true)
            .setContentIntent(fullScreenPendingIntent)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .addAction(
                android.R.drawable.ic_media_play,
                "Answer & Listen",
                answerPendingIntent
            )
            .addAction(
                android.R.drawable.ic_menu_recent_history,
                "Snooze 5m",
                snoozePendingIntent
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Dismiss",
                dismissPendingIntent
            )
            .build()
    }

    fun showCallNotification(
        reminderId: Long,
        title: String,
        description: String,
        sound: String = "Default",
        vibrate: Boolean = true,
        voice: Boolean = true,
        category: String = "GENERAL",
        callerPersona: String = "ASSISTANT",
        customRingtone: String? = null,
        vibrationPattern: String = "STANDARD",
        voiceMemo: String? = null,
        isNag: Boolean = false,
        contactName: String? = null,
        contactPhone: String? = null
    ) {
        val notification = buildCallNotification(
            reminderId = reminderId,
            title = title,
            description = description,
            sound = sound,
            vibrate = vibrate,
            voice = voice,
            category = category,
            callerPersona = callerPersona,
            customRingtone = customRingtone,
            vibrationPattern = vibrationPattern,
            voiceMemo = voiceMemo,
            isNag = isNag,
            contactName = contactName,
            contactPhone = contactPhone
        )

        val notificationId = if (reminderId > 0) reminderId.toInt() else 9999
        notificationManager.notify(notificationId, notification)
    }

    fun showPreReminderNotification(
        reminderId: Long,
        title: String,
        description: String,
        category: String,
        callerPersona: String,
        minutesBefore: Int = 15
    ) {
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            (reminderId + 6000).toInt(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val headerTitle = when (category.uppercase()) {
            "BIRTHDAY" -> "🎂 Upcoming Birthday Notice"
            "WEDDING" -> "💍 Upcoming Wedding Notice"
            "ANNIVERSARY" -> "🥂 Upcoming Anniversary Notice"
            "CELEBRATION" -> "🎉 Upcoming Celebration Notice"
            else -> "⏰ Upcoming Reminder Call"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_GENERAL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(headerTitle)
            .setContentText(title)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(if (description.isNotBlank()) "$title\n$description" else title)
                    .setSummaryText(headerTitle)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify((reminderId + 7000).toInt(), notification)
    }

    fun dismissNotification(reminderId: Long) {
        if (reminderId > 0) {
            notificationManager.cancel(reminderId.toInt())
            notificationManager.cancel((reminderId + 7000).toInt())
        }
        notificationManager.cancel(9999)
    }

    fun showMissedNotification(reminderId: Long, title: String) {
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            (reminderId + 4000).toInt(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_GENERAL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Missed Reminder Call")
            .setContentText(title)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify((reminderId + 5000).toInt(), notification)
    }
}
