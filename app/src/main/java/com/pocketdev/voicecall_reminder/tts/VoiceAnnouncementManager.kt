package com.pocketdev.voicecall_reminder.tts

import android.content.Context
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class SpeechState {
    IDLE,
    INITIALIZING,
    SPEAKING,
    PAUSED,
    COMPLETED,
    ERROR
}

class VoiceAnnouncementManager(
    private val context: Context,
    private val onCompletedCallback: (() -> Unit)? = null
) : TextToSpeech.OnInitListener {

    companion object {
        private const val TAG = "VoiceAnnouncementMgr"
        private const val UTTERANCE_ID_TITLE = "utterance_title"
        private const val UTTERANCE_ID_DESC = "utterance_description"
        private const val UTTERANCE_ID_TEST = "utterance_test"
    }

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _speechState = MutableStateFlow(SpeechState.IDLE)
    val speechState: StateFlow<SpeechState> = _speechState.asStateFlow()

    private val _currentPhrase = MutableStateFlow("")
    val currentPhrase: StateFlow<String> = _currentPhrase.asStateFlow()

    private var cachedTitle: String = ""
    private var cachedDescription: String = ""
    private var cachedRate: Float = 1.0f
    private var cachedPitch: Float = 1.0f
    private var cachedLang: String = "default"
    private var cachedCategory: String = "GENERAL"
    private var pendingSpeechAction: (() -> Unit)? = null

    init {
        _speechState.value = SpeechState.INITIALIZING
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            Log.e(TAG, "Error instantiating TextToSpeech", e)
            _speechState.value = SpeechState.ERROR
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            _speechState.value = SpeechState.IDLE
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _speechState.value = SpeechState.SPEAKING
                    _currentPhrase.value = when (utteranceId) {
                        UTTERANCE_ID_TITLE -> "Reading reminder title..."
                        UTTERANCE_ID_DESC -> "Reading reminder details..."
                        else -> "Speaking..."
                    }
                }

                override fun onDone(utteranceId: String?) {
                    if (utteranceId == UTTERANCE_ID_DESC || 
                        (utteranceId == UTTERANCE_ID_TITLE && cachedDescription.isBlank()) ||
                        utteranceId == UTTERANCE_ID_TEST) {
                        _speechState.value = SpeechState.COMPLETED
                        _currentPhrase.value = "Announcement complete."
                        onCompletedCallback?.invoke()
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _speechState.value = SpeechState.ERROR
                    _currentPhrase.value = "Error during voice announcement."
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _speechState.value = SpeechState.ERROR
                    _currentPhrase.value = "Voice error (code: $errorCode)"
                }
            })

            // Execute pending speech if invoked before init finished
            pendingSpeechAction?.invoke()
            pendingSpeechAction = null
        } else {
            isInitialized = false
            _speechState.value = SpeechState.ERROR
            _currentPhrase.value = "TTS initialization failed."
            Log.e(TAG, "TextToSpeech init failed with code: $status")
        }
    }

    fun speakReminder(
        title: String,
        description: String,
        rate: Float = 1.0f,
        pitch: Float = 1.0f,
        langTag: String = "default",
        category: String = "GENERAL"
    ) {
        cachedTitle = title
        cachedDescription = description
        cachedRate = rate
        cachedPitch = pitch
        cachedLang = langTag
        cachedCategory = category

        if (!isInitialized) {
            pendingSpeechAction = { speakReminder(title, description, rate, pitch, langTag, category) }
            return
        }

        applySettings(rate, pitch, langTag)

        tts?.stop()

        // 1. Speak Title with celebratory prefix when applicable
        val titlePrefix = when (category.uppercase()) {
            "BIRTHDAY" -> "Happy Birthday reminder: "
            "WEDDING" -> "Wedding reminder: "
            "ANNIVERSARY" -> "Happy Anniversary reminder: "
            "CELEBRATION" -> "Celebration reminder: "
            else -> "Reminder: "
        }
        val titleText = "$titlePrefix$title"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            tts?.speak(titleText, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID_TITLE)
        } else {
            @Suppress("DEPRECATION")
            val params = HashMap<String, String>().apply {
                put(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, UTTERANCE_ID_TITLE)
            }
            tts?.speak(titleText, TextToSpeech.QUEUE_FLUSH, params)
        }

        // 2. Speak Description (if available)
        if (description.isNotBlank()) {
            val descText = description
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                tts?.speak(descText, TextToSpeech.QUEUE_ADD, null, UTTERANCE_ID_DESC)
            } else {
                @Suppress("DEPRECATION")
                val params = HashMap<String, String>().apply {
                    put(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, UTTERANCE_ID_DESC)
                }
                tts?.speak(descText, TextToSpeech.QUEUE_ADD, params)
            }
        }
    }

    fun replay() {
        if (cachedTitle.isNotBlank()) {
            speakReminder(cachedTitle, cachedDescription, cachedRate, cachedPitch, cachedLang, cachedCategory)
        }
    }

    fun pause() {
        if (_speechState.value == SpeechState.SPEAKING) {
            tts?.stop()
            _speechState.value = SpeechState.PAUSED
            _currentPhrase.value = "Announcement paused."
        }
    }

    fun resume() {
        if (_speechState.value == SpeechState.PAUSED) {
            replay()
        }
    }

    fun stop() {
        tts?.stop()
        _speechState.value = SpeechState.IDLE
        _currentPhrase.value = "Announcement stopped."
    }

    fun testSpeech(
        sampleText: String,
        rate: Float = 1.0f,
        pitch: Float = 1.0f,
        langTag: String = "default"
    ) {
        if (!isInitialized) return
        applySettings(rate, pitch, langTag)
        tts?.stop()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            tts?.speak(sampleText, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID_TEST)
        } else {
            @Suppress("DEPRECATION")
            tts?.speak(sampleText, TextToSpeech.QUEUE_FLUSH, null)
        }
    }

    private fun applySettings(rate: Float, pitch: Float, langTag: String) {
        tts?.setSpeechRate(rate.coerceIn(0.5f, 2.0f))
        tts?.setPitch(pitch.coerceIn(0.5f, 2.0f))

        if (langTag != "default") {
            try {
                val locale = Locale.forLanguageTag(langTag)
                val result = tts?.setLanguage(locale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.language = Locale.getDefault()
                }
            } catch (_: Exception) {
                tts?.language = Locale.getDefault()
            }
        } else {
            tts?.language = Locale.getDefault()
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            Log.e(TAG, "Error shutting down TextToSpeech", e)
        } finally {
            tts = null
            isInitialized = false
        }
    }
}
