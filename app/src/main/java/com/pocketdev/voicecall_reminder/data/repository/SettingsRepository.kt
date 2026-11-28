package com.pocketdev.voicecall_reminder.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.pocketdev.voicecall_reminder.data.model.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {

    companion object {
        private const val PREFS_NAME = "voicecall_reminder_prefs"
        private const val KEY_THEME = "key_theme"
        private const val KEY_DYNAMIC_COLOR = "key_dynamic_color"
        private const val KEY_SPEECH_RATE = "key_speech_rate"
        private const val KEY_PITCH = "key_pitch"
        private const val KEY_LANGUAGE = "key_language"
        private const val KEY_SNOOZE = "key_snooze"
        private const val KEY_SOUND = "key_sound"
        private const val KEY_VIBRATION = "key_vibration"
        private const val KEY_ONBOARDING = "key_onboarding"

        @Volatile
        private var INSTANCE: SettingsRepository? = null

        fun getInstance(context: Context): SettingsRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _settingsFlow = MutableStateFlow(loadSettings())
    val settingsFlow: StateFlow<AppSettings> = _settingsFlow.asStateFlow()

    private fun loadSettings(): AppSettings {
        return AppSettings(
            darkThemePreference = prefs.getString(KEY_THEME, "system") ?: "system",
            dynamicColorEnabled = prefs.getBoolean(KEY_DYNAMIC_COLOR, true),
            ttsSpeechRate = prefs.getFloat(KEY_SPEECH_RATE, 1.0f),
            ttsPitch = prefs.getFloat(KEY_PITCH, 1.0f),
            ttsLanguageTag = prefs.getString(KEY_LANGUAGE, "default") ?: "default",
            defaultSnoozeMinutes = prefs.getInt(KEY_SNOOZE, 5),
            defaultSound = prefs.getString(KEY_SOUND, "Default") ?: "Default",
            defaultVibration = prefs.getBoolean(KEY_VIBRATION, true),
            hasCompletedOnboarding = prefs.getBoolean(KEY_ONBOARDING, false)
        )
    }

    fun updateTheme(theme: String) {
        prefs.edit().putString(KEY_THEME, theme).apply()
        _settingsFlow.value = _settingsFlow.value.copy(darkThemePreference = theme)
    }

    fun updateDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
        _settingsFlow.value = _settingsFlow.value.copy(dynamicColorEnabled = enabled)
    }

    fun updateSpeechRate(rate: Float) {
        prefs.edit().putFloat(KEY_SPEECH_RATE, rate).apply()
        _settingsFlow.value = _settingsFlow.value.copy(ttsSpeechRate = rate)
    }

    fun updatePitch(pitch: Float) {
        prefs.edit().putFloat(KEY_PITCH, pitch).apply()
        _settingsFlow.value = _settingsFlow.value.copy(ttsPitch = pitch)
    }

    fun updateLanguage(lang: String) {
        prefs.edit().putString(KEY_LANGUAGE, lang).apply()
        _settingsFlow.value = _settingsFlow.value.copy(ttsLanguageTag = lang)
    }

    fun updateDefaultSnoozeMinutes(minutes: Int) {
        prefs.edit().putInt(KEY_SNOOZE, minutes).apply()
        _settingsFlow.value = _settingsFlow.value.copy(defaultSnoozeMinutes = minutes)
    }

    fun updateDefaultSound(sound: String) {
        prefs.edit().putString(KEY_SOUND, sound).apply()
        _settingsFlow.value = _settingsFlow.value.copy(defaultSound = sound)
    }

    fun updateDefaultVibration(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VIBRATION, enabled).apply()
        _settingsFlow.value = _settingsFlow.value.copy(defaultVibration = enabled)
    }

    fun setOnboardingCompleted() {
        prefs.edit().putBoolean(KEY_ONBOARDING, true).apply()
        _settingsFlow.value = _settingsFlow.value.copy(hasCompletedOnboarding = true)
    }
}
