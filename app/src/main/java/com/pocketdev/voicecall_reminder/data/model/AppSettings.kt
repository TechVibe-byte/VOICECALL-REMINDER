package com.pocketdev.voicecall_reminder.data.model

data class AppSettings(
    val darkThemePreference: String = "system", // "system", "light", "dark"
    val dynamicColorEnabled: Boolean = true,
    val ttsSpeechRate: Float = 1.0f,
    val ttsPitch: Float = 1.0f,
    val ttsLanguageTag: String = "default",
    val defaultSnoozeMinutes: Int = 5,
    val defaultSound: String = "Default",
    val defaultVibration: Boolean = true,
    val hasCompletedOnboarding: Boolean = false
)
