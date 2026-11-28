package com.pocketdev.voicecall_reminder.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

enum class VoiceCallCommand {
    DONE,
    SNOOZE,
    DISMISS,
    UNKNOWN
}

class VoiceCommandRecognizer(
    private val context: Context,
    private val onCommandRecognized: (VoiceCallCommand, String) -> Unit,
    private val onListeningStateChanged: (Boolean) -> Unit
) {

    companion object {
        private const val TAG = "VoiceCommandRecognizer"
    }

    private var speechRecognizer: SpeechRecognizer? = null
    var isListening: Boolean = false
        private set

    fun startListening() {
        if (isListening) return
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            Log.d(TAG, "Speech recognition not available on this device")
            return
        }

        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        isListening = true
                        onListeningStateChanged(true)
                    }

                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        isListening = false
                        onListeningStateChanged(false)
                    }

                    override fun onError(error: Int) {
                        Log.d(TAG, "Speech recognition error: $error")
                        isListening = false
                        onListeningStateChanged(false)
                    }

                    override fun onResults(results: Bundle?) {
                        isListening = false
                        onListeningStateChanged(false)
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        if (!matches.isNullOrEmpty()) {
                            val recognized = matches[0].lowercase().trim()
                            Log.d(TAG, "Voice command heard: '$recognized'")
                            val command = when {
                                recognized.contains("done") || recognized.contains("complete") ||
                                recognized.contains("finished") || recognized.contains("check") ||
                                recognized.contains("yes") -> VoiceCallCommand.DONE

                                recognized.contains("snooze") || recognized.contains("later") ||
                                recognized.contains("wait") -> VoiceCallCommand.SNOOZE

                                recognized.contains("dismiss") || recognized.contains("cancel") ||
                                recognized.contains("stop") || recognized.contains("close") -> VoiceCallCommand.DISMISS

                                else -> VoiceCallCommand.UNKNOWN
                            }
                            onCommandRecognized(command, recognized)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Error starting speech recognizer", e)
            isListening = false
            onListeningStateChanged(false)
        }
    }

    fun stopListening() {
        if (!isListening) return
        try {
            speechRecognizer?.stopListening()
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping speech recognizer", e)
        } finally {
            isListening = false
            onListeningStateChanged(false)
        }
    }

    fun destroy() {
        try {
            speechRecognizer?.destroy()
        } catch (_: Exception) {}
        speechRecognizer = null
        isListening = false
    }
}
