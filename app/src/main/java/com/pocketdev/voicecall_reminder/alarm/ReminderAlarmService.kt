package com.pocketdev.voicecall_reminder.alarm

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.pocketdev.voicecall_reminder.data.repository.ReminderRepository
import com.pocketdev.voicecall_reminder.notification.NotificationHelper
import com.pocketdev.voicecall_reminder.ringtone.ReminderRingtonePlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Foreground service that plays alarm ringtone & vibration and maintains
 * an ongoing notification with Snooze & Dismiss actions (like Google Clock).
 * This ensures the alarm continues alerting without interruption even when the user
 * navigates away, opens another application, or locks the device, until an action is selected.
 */
class ReminderAlarmService : Service() {

    companion object {
        private const val TAG = "ReminderAlarmService"
        private const val WAKELOCK_TAG = "VoiceCallReminder:ServiceWakeLock"
        private const val DEFAULT_NOTIFICATION_ID = 9999
        private const val AUTO_SNOOZE_TIMEOUT_MS = 10 * 60 * 1000L // 10 minutes maximum ringing safety timeout

        const val ACTION_START_ALARM = "com.pocketdev.voicecall_reminder.ACTION_START_ALARM"
        const val ACTION_STOP_ALARM = "com.pocketdev.voicecall_reminder.ACTION_STOP_ALARM"
        const val ACTION_SILENCE_RINGTONE = "com.pocketdev.voicecall_reminder.ACTION_SILENCE_RINGTONE"

        @Volatile
        var isRinging: Boolean = false
            private set

        @Volatile
        var activeReminderId: Long = -1L
            private set

        fun startAlarm(context: Context, intent: Intent) {
            val serviceIntent = Intent(context, ReminderAlarmService::class.java).apply {
                action = ACTION_START_ALARM
                putExtras(intent)
            }
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ContextCompat.startForegroundService(context, serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start ReminderAlarmService", e)
            }
        }

        fun stopAlarm(context: Context) {
            val serviceIntent = Intent(context, ReminderAlarmService::class.java).apply {
                action = ACTION_STOP_ALARM
            }
            try {
                context.startService(serviceIntent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to stop ReminderAlarmService", e)
            }
        }

        fun silenceRingtone(context: Context) {
            val serviceIntent = Intent(context, ReminderAlarmService::class.java).apply {
                action = ACTION_SILENCE_RINGTONE
            }
            try {
                context.startService(serviceIntent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to silence ReminderAlarmService", e)
            }
        }
    }

    private var ringtonePlayer: ReminderRingtonePlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private val timeoutHandler = Handler(Looper.getMainLooper())
    private var currentReminderId: Long = -1L

    private val autoSnoozeRunnable = Runnable {
        Log.d(TAG, "Alarm timed out after 10m without response. Auto-snoozing reminder $currentReminderId...")
        if (currentReminderId != -1L) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val repo = ReminderRepository.getInstance(applicationContext)
                    val wasNagged = repo.handleNagEscalation(currentReminderId)
                    if (!wasNagged) {
                        repo.snoozeReminder(currentReminderId, 5)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error in auto-snooze", e)
                }
            }
        }
        stopAlarmInternal()
    }

    override fun onCreate() {
        super.onCreate()
        ringtonePlayer = ReminderRingtonePlayer(this)
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            WAKELOCK_TAG
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        when (intent.action) {
            ACTION_START_ALARM -> {
                handleStartAlarm(intent)
            }
            ACTION_STOP_ALARM -> {
                stopAlarmInternal()
            }
            ACTION_SILENCE_RINGTONE -> {
                silenceRingtoneInternal()
            }
            else -> {
                stopAlarmInternal()
            }
        }

        return START_STICKY
    }

    private fun handleStartAlarm(intent: Intent) {
        val reminderId = intent.getLongExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1L)
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_TITLE) ?: "Reminder"
        val description = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_DESCRIPTION) ?: ""
        val sound = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_SOUND) ?: "Default"
        val vibrate = intent.getBooleanExtra(ReminderScheduler.EXTRA_REMINDER_VIBRATE, true)
        val voice = intent.getBooleanExtra(ReminderScheduler.EXTRA_REMINDER_VOICE, true)
        val category = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CATEGORY) ?: "GENERAL"
        val callerPersona = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CALLER) ?: "ASSISTANT"
        val customRingtone = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CUSTOM_RINGTONE)
        val vibrationPattern = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_VIBRATION_PATTERN) ?: "STANDARD"
        val voiceMemo = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_VOICE_MEMO)
        val isNag = intent.getBooleanExtra(ReminderScheduler.EXTRA_REMINDER_IS_NAG, false)
        val contactName = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CONTACT_NAME)
        val contactPhone = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CONTACT_PHONE)

        currentReminderId = reminderId
        activeReminderId = reminderId
        isRinging = true

        // Acquire WakeLock to keep CPU active during ringing
        try {
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(AUTO_SNOOZE_TIMEOUT_MS)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not acquire WakeLock", e)
        }

        // Build persistent ongoing notification with full-screen intent & actions
        val notificationHelper = NotificationHelper.getInstance(this)
        val notification = notificationHelper.buildCallNotification(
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

        val notificationId = if (reminderId > 0) reminderId.toInt() else DEFAULT_NOTIFICATION_ID

        // Promote to foreground service
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                notificationId,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(notificationId, notification)
        }

        // Play Alert (looping audio + vibration pattern)
        ringtonePlayer?.playAlert(
            soundName = sound,
            customUri = customRingtone,
            vibrate = vibrate,
            vibrationPatternName = vibrationPattern,
            isNag = isNag
        )

        // Reset and schedule auto-snooze countdown
        timeoutHandler.removeCallbacks(autoSnoozeRunnable)
        timeoutHandler.postDelayed(autoSnoozeRunnable, AUTO_SNOOZE_TIMEOUT_MS)
    }

    private fun silenceRingtoneInternal() {
        Log.d(TAG, "Silencing ringtone")
        ringtonePlayer?.stopAlert()
        isRinging = false
    }

    private fun stopAlarmInternal() {
        Log.d(TAG, "Stopping alarm service for reminder $currentReminderId")
        timeoutHandler.removeCallbacks(autoSnoozeRunnable)
        ringtonePlayer?.stopAlert()
        isRinging = false
        activeReminderId = -1L

        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error releasing WakeLock", e)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }

        if (currentReminderId != -1L) {
            NotificationHelper.getInstance(this).dismissNotification(currentReminderId)
        }

        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAlarmInternal()
        ringtonePlayer = null
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
