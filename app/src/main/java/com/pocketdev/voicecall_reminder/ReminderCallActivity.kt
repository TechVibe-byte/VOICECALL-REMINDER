package com.pocketdev.voicecall_reminder

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.pocketdev.voicecall_reminder.alarm.ReminderActionReceiver
import com.pocketdev.voicecall_reminder.alarm.ReminderAlarmService
import com.pocketdev.voicecall_reminder.alarm.ReminderScheduler
import com.pocketdev.voicecall_reminder.data.model.SubTask
import com.pocketdev.voicecall_reminder.data.repository.ReminderRepository
import com.pocketdev.voicecall_reminder.data.repository.SettingsRepository
import com.pocketdev.voicecall_reminder.notification.NotificationHelper
import com.pocketdev.voicecall_reminder.ringtone.ReminderRingtonePlayer
import com.pocketdev.voicecall_reminder.tts.SpeechState
import com.pocketdev.voicecall_reminder.tts.VoiceAnnouncementManager
import com.pocketdev.voicecall_reminder.ui.screens.call.ReminderCallScreen
import com.pocketdev.voicecall_reminder.ui.theme.VoiceCallReminderTheme
import com.pocketdev.voicecall_reminder.util.AudioRecordingHelper
import com.pocketdev.voicecall_reminder.util.ContactActionHelper
import com.pocketdev.voicecall_reminder.util.VoiceCallCommand
import com.pocketdev.voicecall_reminder.util.VoiceCommandRecognizer
import kotlinx.coroutines.launch

class ReminderCallActivity : ComponentActivity() {

    private var ringtonePlayer: ReminderRingtonePlayer? = null
    private var ttsManager: VoiceAnnouncementManager? = null
    private var voiceCommandRecognizer: VoiceCommandRecognizer? = null
    private var audioRecordingHelper: AudioRecordingHelper? = null

    private var reminderId: Long = -1L
    private var title: String = "Reminder"
    private var description: String = ""
    private var sound: String = "Default"
    private var vibrate: Boolean = true
    private var isVoiceEnabled: Boolean = true
    private var category: String = "GENERAL"
    private var callerPersona: String = "ASSISTANT"
    private var customRingtoneUri: String? = null
    private var vibrationPattern: String = "STANDARD"
    private var voiceMemoPath: String? = null
    private var isNagMode: Boolean = false
    private var contactName by mutableStateOf<String?>(null)
    private var contactPhoneNumber by mutableStateOf<String?>(null)

    private var isAnsweredState by mutableStateOf(false)
    private var isVoiceListeningState by mutableStateOf(false)
    private var voiceStatusTextState by mutableStateOf("")
    private var subtasksState by mutableStateOf<List<SubTask>>(emptyList())

    private val dismissReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ReminderActionReceiver.ACTION_DISMISS_CALL_SCREEN) {
                finish()
            }
        }
    }

    private val autoSnoozeHandler = Handler(Looper.getMainLooper())
    private val autoSnoozeRunnable = Runnable {
        if (!isAnsweredState && !isFinishing) {
            Log.d("ReminderCallActivity", "Unanswered call timed out in foreground (45s). Triggering auto-snooze/nag...")
            handleDismissCall()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configureLockScreenVisibility()

        // Register receiver to close this full-screen activity if user acts via notification
        val filter = IntentFilter(ReminderActionReceiver.ACTION_DISMISS_CALL_SCREEN)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(dismissReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(dismissReceiver, filter)
        }

        // Intercept back button while alarm is ringing: move to background instead of stopping the alarm
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!isAnsweredState && ReminderAlarmService.isRinging) {
                    moveTaskToBack(true)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        // Extract intent extras
        reminderId = intent.getLongExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1L)
        title = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_TITLE) ?: "Reminder"
        description = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_DESCRIPTION) ?: ""
        sound = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_SOUND) ?: "Default"
        vibrate = intent.getBooleanExtra(ReminderScheduler.EXTRA_REMINDER_VIBRATE, true)
        isVoiceEnabled = intent.getBooleanExtra(ReminderScheduler.EXTRA_REMINDER_VOICE, true)
        category = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CATEGORY) ?: "GENERAL"
        callerPersona = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CALLER) ?: "ASSISTANT"
        customRingtoneUri = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CUSTOM_RINGTONE)
        vibrationPattern = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_VIBRATION_PATTERN) ?: "STANDARD"
        voiceMemoPath = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_VOICE_MEMO)
        isNagMode = intent.getBooleanExtra(ReminderScheduler.EXTRA_REMINDER_IS_NAG, false)
        contactName = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CONTACT_NAME)
        contactPhoneNumber = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_CONTACT_PHONE)

        ringtonePlayer = ReminderRingtonePlayer(this)
        audioRecordingHelper = AudioRecordingHelper(this)

        voiceCommandRecognizer = VoiceCommandRecognizer(
            context = this,
            onCommandRecognized = { command, text ->
                voiceStatusTextState = "Recognized: \"$text\""
                when (command) {
                    VoiceCallCommand.DONE -> handleMarkCompleted()
                    VoiceCallCommand.SNOOZE -> handleSnoozeCall()
                    VoiceCallCommand.DISMISS -> handleDismissCall()
                    VoiceCallCommand.UNKNOWN -> {
                        // Keep listening
                    }
                }
            },
            onListeningStateChanged = { listening ->
                isVoiceListeningState = listening
                if (listening) {
                    voiceStatusTextState = "Listening... Say 'Done' or 'Snooze'"
                }
            }
        )

        ttsManager = VoiceAnnouncementManager(this) {
            runOnUiThread {
                if (!voiceMemoPath.isNullOrBlank()) {
                    voiceStatusTextState = "Playing voice memo..."
                    audioRecordingHelper?.startPlayback(voiceMemoPath!!) {
                        voiceCommandRecognizer?.startListening()
                    }
                } else {
                    voiceCommandRecognizer?.startListening()
                }
            }
        }

        // Fetch subtasks and check for audio memo from database
        if (reminderId != -1L) {
            lifecycleScope.launch {
                val rem = ReminderRepository.getInstance(this@ReminderCallActivity).getReminderById(reminderId)
                rem?.let {
                    subtasksState = it.subtasks
                    if (voiceMemoPath.isNullOrBlank() && !it.voiceMemoPath.isNullOrBlank()) {
                        voiceMemoPath = it.voiceMemoPath
                    }
                    if (contactName.isNullOrBlank() && !it.contactName.isNullOrBlank()) {
                        contactName = it.contactName
                    }
                    if (contactPhoneNumber.isNullOrBlank() && !it.contactPhoneNumber.isNullOrBlank()) {
                        contactPhoneNumber = it.contactPhoneNumber
                    }
                    if (!isNagMode && it.isNagMode) {
                        isNagMode = it.isNagMode
                    }
                }
            }
        }

        val isFromAnswerAction = intent.action == NotificationHelper.ACTION_ANSWER

        if (isFromAnswerAction) {
            handleAnswerCall()
        } else {
            // Ensure foreground alarm service is running to guarantee sound and persistent notification
            if (!ReminderAlarmService.isRinging) {
                ReminderAlarmService.startAlarm(this, intent)
            }
            // Start 45-second auto-snooze countdown while the full-screen activity is actively viewed
            autoSnoozeHandler.postDelayed(autoSnoozeRunnable, 45_000L)
        }

        setContent {
            VoiceCallReminderTheme(darkTheme = true) {
                val speechState by (ttsManager?.speechState ?: kotlinx.coroutines.flow.MutableStateFlow(SpeechState.IDLE)).collectAsState()
                val currentPhrase by (ttsManager?.currentPhrase ?: kotlinx.coroutines.flow.MutableStateFlow("")).collectAsState()

                ReminderCallScreen(
                    title = title,
                    description = description,
                    isAnswered = isAnsweredState,
                    speechState = speechState,
                    currentSpeechPhrase = currentPhrase,
                    category = category,
                    callerPersona = callerPersona,
                    subtasks = subtasksState,
                    onToggleSubtask = { subtaskId ->
                        val updated = subtasksState.map {
                            if (it.id == subtaskId) it.copy(isCompleted = !it.isCompleted) else it
                        }
                        subtasksState = updated
                        if (reminderId != -1L) {
                            lifecycleScope.launch {
                                ReminderRepository.getInstance(this@ReminderCallActivity).updateSubtasks(reminderId, updated)
                            }
                        }
                    },
                    isVoiceListening = isVoiceListeningState,
                    voiceStatusText = voiceStatusTextState,
                    hasVoiceMemo = !voiceMemoPath.isNullOrBlank(),
                    contactName = contactName,
                    contactPhoneNumber = contactPhoneNumber,
                    onAnswer = { handleAnswerCall() },
                    onDismiss = { handleDismissCall() },
                    onSnooze = { handleSnoozeCall() },
                    onCallContact = { handleCallContact() },
                    onOpenWhatsApp = { handleOpenWhatsApp() },
                    onReplaySpeech = { ttsManager?.replay() },
                    onPauseSpeech = { ttsManager?.pause() },
                    onResumeSpeech = { ttsManager?.resume() },
                    onStopSpeech = { ttsManager?.stop() },
                    onMarkCompleted = { handleMarkCompleted() }
                )
            }
        }
    }

    private fun configureLockScreenVisibility() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == NotificationHelper.ACTION_ANSWER) {
            handleAnswerCall()
        }
    }

    private fun stopAllAlerts() {
        autoSnoozeHandler.removeCallbacks(autoSnoozeRunnable)
        ReminderAlarmService.stopAlarm(this)
        ringtonePlayer?.stopAlert()
        ttsManager?.stop()
        voiceCommandRecognizer?.stopListening()
        audioRecordingHelper?.stopPlayback()
        if (reminderId != -1L) {
            NotificationHelper.getInstance(this).dismissNotification(reminderId)
        }
    }

    private fun handleCallContact() {
        stopAllAlerts()
        val phone = contactPhoneNumber
        if (!phone.isNullOrBlank()) {
            ContactActionHelper.callContact(this, phone)
        }
        if (reminderId != -1L) {
            lifecycleScope.launch {
                ReminderRepository.getInstance(this@ReminderCallActivity).markCompleted(reminderId)
                finish()
            }
        } else {
            finish()
        }
    }

    private fun handleOpenWhatsApp() {
        stopAllAlerts()
        val phone = contactPhoneNumber
        if (!phone.isNullOrBlank()) {
            val defaultMsg = when (category) {
                "BIRTHDAY" -> "Happy Birthday! Wishing you a wonderful day!"
                "WEDDING" -> "Congratulations on your wedding!"
                "ANNIVERSARY" -> "Happy Anniversary!"
                else -> null
            }
            ContactActionHelper.openWhatsApp(this, phone, defaultMsg)
        }
        if (reminderId != -1L) {
            lifecycleScope.launch {
                ReminderRepository.getInstance(this@ReminderCallActivity).markCompleted(reminderId)
                finish()
            }
        } else {
            finish()
        }
    }

    private fun handleAnswerCall() {
        autoSnoozeHandler.removeCallbacks(autoSnoozeRunnable)
        isAnsweredState = true
        ReminderAlarmService.stopAlarm(this)
        ringtonePlayer?.stopAlert()

        if (reminderId != -1L) {
            NotificationHelper.getInstance(this).dismissNotification(reminderId)
        }

        if (isVoiceEnabled) {
            val settings = SettingsRepository.getInstance(this).settingsFlow.value
            ttsManager?.speakReminder(
                title = title,
                description = description,
                rate = settings.ttsSpeechRate,
                pitch = settings.ttsPitch,
                langTag = settings.ttsLanguageTag,
                category = category
            )
        } else if (!voiceMemoPath.isNullOrBlank()) {
            voiceStatusTextState = "Playing voice memo..."
            audioRecordingHelper?.startPlayback(voiceMemoPath!!) {
                voiceCommandRecognizer?.startListening()
            }
        } else {
            voiceCommandRecognizer?.startListening()
        }
    }

    private fun handleDismissCall() {
        stopAllAlerts()
        if (reminderId != -1L) {
            lifecycleScope.launch {
                val wasNagged = ReminderRepository.getInstance(this@ReminderCallActivity).handleNagEscalation(reminderId)
                if (!wasNagged) {
                    ReminderRepository.getInstance(this@ReminderCallActivity).markMissed(reminderId)
                }
                finish()
            }
        } else {
            finish()
        }
    }

    private fun handleSnoozeCall() {
        stopAllAlerts()
        if (reminderId != -1L) {
            lifecycleScope.launch {
                ReminderRepository.getInstance(this@ReminderCallActivity).snoozeReminder(reminderId, 5)
                finish()
            }
        } else {
            finish()
        }
    }

    private fun handleMarkCompleted() {
        stopAllAlerts()
        if (reminderId != -1L) {
            lifecycleScope.launch {
                ReminderRepository.getInstance(this@ReminderCallActivity).markCompleted(reminderId)
                finish()
            }
        } else {
            finish()
        }
    }

    override fun onStop() {
        super.onStop()
        // When user moves this activity to background or opens another app while alarm is ringing:
        // We do NOT stop the alarm service or dismiss the notification!
        // ReminderAlarmService continues ringing in the background with persistent notification like Google Clock.
        // We pause the foreground-only 45s timer so it doesn't auto-dismiss prematurely while in background.
        autoSnoozeHandler.removeCallbacks(autoSnoozeRunnable)

        // If the call was answered and voice is playing, stop audio playback
        if (isAnsweredState) {
            ttsManager?.stop()
            voiceCommandRecognizer?.stopListening()
            audioRecordingHelper?.stopPlayback()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(dismissReceiver)
        } catch (_: Exception) {}
        autoSnoozeHandler.removeCallbacks(autoSnoozeRunnable)
        ttsManager?.shutdown()
        voiceCommandRecognizer?.destroy()
        audioRecordingHelper?.cleanup()
        if (isFinishing) {
            stopAllAlerts()
        }
    }
}
