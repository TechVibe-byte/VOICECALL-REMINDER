package com.pocketdev.voicecall_reminder.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.pocketdev.voicecall_reminder.data.model.Reminder
import com.pocketdev.voicecall_reminder.data.model.RepeatInterval
import java.util.Calendar

class ReminderScheduler(private val context: Context) {

    companion object {
        private const val TAG = "ReminderScheduler"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_REMINDER_TITLE = "extra_reminder_title"
        const val EXTRA_REMINDER_DESCRIPTION = "extra_reminder_description"
        const val EXTRA_REMINDER_SOUND = "extra_reminder_sound"
        const val EXTRA_REMINDER_VIBRATE = "extra_reminder_vibrate"
        const val EXTRA_REMINDER_VOICE = "extra_reminder_voice"
        const val EXTRA_REMINDER_CATEGORY = "extra_reminder_category"
        const val EXTRA_REMINDER_CALLER = "extra_reminder_caller"
        const val EXTRA_IS_PRE_REMINDER = "extra_is_pre_reminder"
        const val EXTRA_REMINDER_CUSTOM_RINGTONE = "extra_reminder_custom_ringtone"
        const val EXTRA_REMINDER_VIBRATION_PATTERN = "extra_reminder_vibration_pattern"
        const val EXTRA_REMINDER_VOICE_MEMO = "extra_reminder_voice_memo"
        const val EXTRA_REMINDER_IS_NAG = "extra_reminder_is_nag"
        const val EXTRA_REMINDER_CONTACT_NAME = "extra_reminder_contact_name"
        const val EXTRA_REMINDER_CONTACT_PHONE = "extra_reminder_contact_phone"

        @Volatile
        private var INSTANCE: ReminderScheduler? = null

        fun getInstance(context: Context): ReminderScheduler {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ReminderScheduler(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private val alarmManager: AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun schedule(reminder: Reminder) {
        val triggerTime = reminder.scheduledTimeEpochMillis
        if (triggerTime <= System.currentTimeMillis()) {
            Log.d(TAG, "Not scheduling reminder ${reminder.id}: time is in the past ($triggerTime)")
            return
        }

        val pendingIntent = createPendingIntent(reminder, isPreReminder = false)

        try {
            if (canScheduleExactAlarms()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                } else {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
            Log.d(TAG, "Scheduled reminder ${reminder.id} ('${reminder.title}') for $triggerTime")

            // Schedule pre-reminder heads-up notification if configured (e.g. 15 mins before)
            if (reminder.preReminderMinutes > 0) {
                val preTriggerTime = triggerTime - (reminder.preReminderMinutes * 60 * 1000L)
                if (preTriggerTime > System.currentTimeMillis()) {
                    val preIntent = createPendingIntent(reminder, isPreReminder = true)
                    alarmManager.set(AlarmManager.RTC_WAKEUP, preTriggerTime, preIntent)
                    Log.d(TAG, "Scheduled pre-reminder for reminder ${reminder.id} at $preTriggerTime")
                }
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while scheduling exact alarm for reminder ${reminder.id}", e)
        }
    }

    fun cancel(reminderId: Long) {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }

        // Cancel pre-reminder pending intent
        val prePendingIntent = PendingIntent.getBroadcast(
            context,
            (reminderId + 70000).toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (prePendingIntent != null) {
            alarmManager.cancel(prePendingIntent)
            prePendingIntent.cancel()
        }
        Log.d(TAG, "Cancelled reminder $reminderId alarm & pre-alarms")
    }

    fun snooze(reminder: Reminder, snoozeMinutes: Int): Long {
        val snoozeTime = System.currentTimeMillis() + (snoozeMinutes * 60 * 1000L)
        val snoozedReminder = reminder.copy(scheduledTimeEpochMillis = snoozeTime)
        schedule(snoozedReminder)
        return snoozeTime
    }

    private fun createPendingIntent(reminder: Reminder, isPreReminder: Boolean): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_REMINDER_TITLE, reminder.title)
            putExtra(EXTRA_REMINDER_DESCRIPTION, reminder.description)
            putExtra(EXTRA_REMINDER_SOUND, reminder.alertSound)
            putExtra(EXTRA_REMINDER_VIBRATE, reminder.isVibrationEnabled)
            putExtra(EXTRA_REMINDER_VOICE, reminder.isVoiceAnnouncementEnabled)
            putExtra(EXTRA_REMINDER_CATEGORY, reminder.category.name)
            putExtra(EXTRA_REMINDER_CALLER, reminder.callerPersona.name)
            putExtra(EXTRA_IS_PRE_REMINDER, isPreReminder)
            putExtra(EXTRA_REMINDER_CUSTOM_RINGTONE, reminder.customRingtoneUri)
            putExtra(EXTRA_REMINDER_VIBRATION_PATTERN, reminder.vibrationPattern.name)
            putExtra(EXTRA_REMINDER_VOICE_MEMO, reminder.voiceMemoPath)
            putExtra(EXTRA_REMINDER_IS_NAG, reminder.isNagMode)
            putExtra(EXTRA_REMINDER_CONTACT_NAME, reminder.contactName)
            putExtra(EXTRA_REMINDER_CONTACT_PHONE, reminder.contactPhoneNumber)
        }

        val requestCode = if (isPreReminder) (reminder.id + 70000).toInt() else reminder.id.toInt()

        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun calculateNextOccurrence(reminder: Reminder): Long? {
        val originalCal = Calendar.getInstance().apply { timeInMillis = reminder.scheduledTimeEpochMillis }
        val targetHour = originalCal.get(Calendar.HOUR_OF_DAY)
        val targetMinute = originalCal.get(Calendar.MINUTE)
        val targetSecond = originalCal.get(Calendar.SECOND)

        val now = Calendar.getInstance()

        when (reminder.repeatInterval) {
            RepeatInterval.NONE -> return null

            RepeatInterval.DAILY -> {
                val next = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, targetHour)
                    set(Calendar.MINUTE, targetMinute)
                    set(Calendar.SECOND, targetSecond)
                    set(Calendar.MILLISECOND, 0)
                }
                if (next.timeInMillis <= now.timeInMillis) {
                    next.add(Calendar.DAY_OF_YEAR, 1)
                }
                return next.timeInMillis
            }

            RepeatInterval.WEEKDAYS -> {
                val next = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, targetHour)
                    set(Calendar.MINUTE, targetMinute)
                    set(Calendar.SECOND, targetSecond)
                    set(Calendar.MILLISECOND, 0)
                }
                if (next.timeInMillis <= now.timeInMillis) {
                    next.add(Calendar.DAY_OF_YEAR, 1)
                }
                while (next.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
                       next.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                    next.add(Calendar.DAY_OF_YEAR, 1)
                }
                return next.timeInMillis
            }

            RepeatInterval.WEEKLY -> {
                val next = Calendar.getInstance().apply {
                    timeInMillis = reminder.scheduledTimeEpochMillis
                }
                while (next.timeInMillis <= now.timeInMillis) {
                    next.add(Calendar.WEEK_OF_YEAR, 1)
                }
                return next.timeInMillis
            }

            RepeatInterval.YEARLY -> {
                val next = Calendar.getInstance().apply {
                    timeInMillis = reminder.scheduledTimeEpochMillis
                }
                while (next.timeInMillis <= now.timeInMillis) {
                    next.add(Calendar.YEAR, 1)
                }
                return next.timeInMillis
            }

            RepeatInterval.CUSTOM_DAYS -> {
                if (reminder.customDaysOfWeek.isEmpty()) return null
                
                for (daysAhead in 0..7) {
                    val candidate = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, daysAhead)
                        set(Calendar.HOUR_OF_DAY, targetHour)
                        set(Calendar.MINUTE, targetMinute)
                        set(Calendar.SECOND, targetSecond)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val candidateDayOfWeek = candidate.get(Calendar.DAY_OF_WEEK)
                    if (reminder.customDaysOfWeek.contains(candidateDayOfWeek) && 
                        candidate.timeInMillis > now.timeInMillis) {
                        return candidate.timeInMillis
                    }
                }
                val firstDay = reminder.customDaysOfWeek.minOrNull() ?: Calendar.MONDAY
                val next = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_WEEK, firstDay)
                    set(Calendar.HOUR_OF_DAY, targetHour)
                    set(Calendar.MINUTE, targetMinute)
                    set(Calendar.SECOND, targetSecond)
                    set(Calendar.MILLISECOND, 0)
                    add(Calendar.WEEK_OF_YEAR, 1)
                }
                return next.timeInMillis
            }
        }
    }
}
