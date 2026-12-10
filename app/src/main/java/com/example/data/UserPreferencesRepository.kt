package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import com.example.model.AppLanguage
import com.example.model.CameraVisionMode
import com.example.model.ColorVisionProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.colorMateDataStore: DataStore<Preferences> by preferencesDataStore(name = "colormate_prefs")

data class UserPreferences(
    val hasCompletedLanguageSetup: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val visionProfile: ColorVisionProfile = ColorVisionProfile.DEUTAN,
    val themeProfileOverride: ColorVisionProfile? = null,
    val cameraVisionMode: CameraVisionMode = CameraVisionMode.ORIGINAL,
    val normalVisionFilterEnabled: Boolean = false,
    val severityLevel: Float = 0.70f,
    val voiceEnabled: Boolean = true,
    val autoSpeakResult: Boolean = true,
    val hapticEnabled: Boolean = true,
    val speechRate: Float = 1.0f,
    val fontScale: Float = 1.0f,
    val appLanguage: AppLanguage = AppLanguage.THAI,
    val confusionAlertEnabled: Boolean = true,
    val completedLessons: Set<String> = emptySet(),
    val bestMatchingScore: Int = 0,
    val bestQuizScore: Int = 0,
    val quizAttempts: Int = 0,
    val githubRepo: String = BuildConfig.GITHUB_REPO
) {
    val effectiveThemeProfile: ColorVisionProfile
        get() = if (visionProfile == ColorVisionProfile.NONE) {
            themeProfileOverride ?: ColorVisionProfile.NONE
        } else {
            visionProfile
        }
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val HAS_COMPLETED_LANGUAGE_SETUP = booleanPreferencesKey("has_completed_language_setup")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val VISION_PROFILE = stringPreferencesKey("vision_profile")
        val THEME_PROFILE_OVERRIDE = stringPreferencesKey("theme_profile_override")
        val CAMERA_VISION_MODE = stringPreferencesKey("camera_vision_mode")
        val NORMAL_VISION_FILTER_ENABLED = booleanPreferencesKey("normal_vision_filter_enabled")
        val SEVERITY_LEVEL = floatPreferencesKey("severity_level")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val AUTO_SPEAK_RESULT = booleanPreferencesKey("auto_speak_result")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val CONFUSION_ALERT_ENABLED = booleanPreferencesKey("confusion_alert_enabled")
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val BEST_MATCHING_SCORE = intPreferencesKey("best_matching_score")
        val BEST_QUIZ_SCORE = intPreferencesKey("best_quiz_score")
        val QUIZ_ATTEMPTS = intPreferencesKey("quiz_attempts")
        val GITHUB_REPO = stringPreferencesKey("github_repo")
    }

    val preferencesFlow: Flow<UserPreferences> = context.colorMateDataStore.data.map { prefs ->
        val legacyFilterOn = prefs[Keys.NORMAL_VISION_FILTER_ENABLED] ?: false
        val storedMode = prefs[Keys.CAMERA_VISION_MODE]
        val resolvedMode = when {
            storedMode != null -> CameraVisionMode.fromId(storedMode)
            legacyFilterOn -> CameraVisionMode.DALTONIZE
            else -> CameraVisionMode.ORIGINAL
        }
        val storedOverride = prefs[Keys.THEME_PROFILE_OVERRIDE]
        val resolvedOverride = storedOverride?.let { id ->
            ColorVisionProfile.entries.firstOrNull { it.id == id }
        }
        val hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false
        val hasCompletedLanguageSetup = prefs[Keys.HAS_COMPLETED_LANGUAGE_SETUP] ?: hasCompletedOnboarding
        val resolvedLanguage = prefs[Keys.APP_LANGUAGE]?.let { AppLanguage.fromId(it) }
            ?: AppLanguage.systemDefault()
        UserPreferences(
            hasCompletedLanguageSetup = hasCompletedLanguageSetup,
            hasCompletedOnboarding = hasCompletedOnboarding,
            visionProfile = ColorVisionProfile.fromId(prefs[Keys.VISION_PROFILE]),
            themeProfileOverride = resolvedOverride,
            cameraVisionMode = resolvedMode,
            normalVisionFilterEnabled = resolvedMode == CameraVisionMode.DALTONIZE,
            severityLevel = (prefs[Keys.SEVERITY_LEVEL] ?: 0.70f).coerceIn(0.1f, 1.0f),
            voiceEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
            autoSpeakResult = prefs[Keys.AUTO_SPEAK_RESULT] ?: true,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            speechRate = (prefs[Keys.SPEECH_RATE] ?: 1.0f).coerceIn(0.6f, 1.6f),
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.4f),
            appLanguage = resolvedLanguage,
            confusionAlertEnabled = prefs[Keys.CONFUSION_ALERT_ENABLED] ?: true,
            completedLessons = prefs[Keys.COMPLETED_LESSONS] ?: emptySet(),
            bestMatchingScore = prefs[Keys.BEST_MATCHING_SCORE] ?: 0,
            bestQuizScore = prefs[Keys.BEST_QUIZ_SCORE] ?: 0,
            quizAttempts = prefs[Keys.QUIZ_ATTEMPTS] ?: 0,
            githubRepo = prefs[Keys.GITHUB_REPO]?.ifBlank { BuildConfig.GITHUB_REPO } ?: BuildConfig.GITHUB_REPO
        )
    }

    suspend fun completeLanguageSetup(language: AppLanguage) {
        context.colorMateDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.id
            prefs[Keys.HAS_COMPLETED_LANGUAGE_SETUP] = true
        }
    }

    suspend fun completeOnboarding(
        profile: ColorVisionProfile,
        themeOverride: ColorVisionProfile?
    ) {
        context.colorMateDataStore.edit { prefs ->
            prefs[Keys.HAS_COMPLETED_ONBOARDING] = true
            prefs[Keys.VISION_PROFILE] = profile.id
            if (profile == ColorVisionProfile.NONE && themeOverride != null) {
                prefs[Keys.THEME_PROFILE_OVERRIDE] = themeOverride.id
            } else {
                prefs.remove(Keys.THEME_PROFILE_OVERRIDE)
            }
        }
    }

    suspend fun setVisionProfile(profile: ColorVisionProfile) {
        context.colorMateDataStore.edit { prefs ->
            prefs[Keys.VISION_PROFILE] = profile.id
            if (profile != ColorVisionProfile.NONE) {
                prefs.remove(Keys.THEME_PROFILE_OVERRIDE)
            }
        }
    }

    suspend fun setThemeProfileOverride(themeProfile: ColorVisionProfile?) {
        context.colorMateDataStore.edit { prefs ->
            if (themeProfile == null) {
                prefs.remove(Keys.THEME_PROFILE_OVERRIDE)
            } else {
                prefs[Keys.THEME_PROFILE_OVERRIDE] = themeProfile.id
            }
        }
    }

    suspend fun setCameraVisionMode(mode: CameraVisionMode) {
        context.colorMateDataStore.edit { prefs ->
            prefs[Keys.CAMERA_VISION_MODE] = mode.id
            prefs[Keys.NORMAL_VISION_FILTER_ENABLED] = (mode == CameraVisionMode.DALTONIZE)
        }
    }

    suspend fun setNormalVisionFilterEnabled(enabled: Boolean) {
        setCameraVisionMode(if (enabled) CameraVisionMode.DALTONIZE else CameraVisionMode.ORIGINAL)
    }

    suspend fun setSeverityLevel(severity: Float) {
        context.colorMateDataStore.edit { it[Keys.SEVERITY_LEVEL] = severity.coerceIn(0.1f, 1.0f) }
    }

    suspend fun setVoiceEnabled(enabled: Boolean) {
        context.colorMateDataStore.edit { it[Keys.VOICE_ENABLED] = enabled }
    }

    suspend fun setAutoSpeakResult(enabled: Boolean) {
        context.colorMateDataStore.edit { it[Keys.AUTO_SPEAK_RESULT] = enabled }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.colorMateDataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.colorMateDataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.6f) }
    }

    suspend fun setFontScale(scale: Float) {
        context.colorMateDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.4f) }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.colorMateDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.id
            prefs[Keys.HAS_COMPLETED_LANGUAGE_SETUP] = true
        }
    }

    suspend fun setConfusionAlertEnabled(enabled: Boolean) {
        context.colorMateDataStore.edit { it[Keys.CONFUSION_ALERT_ENABLED] = enabled }
    }

    suspend fun toggleLessonCompleted(lessonId: String) {
        context.colorMateDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_LESSONS]?.toMutableSet() ?: mutableSetOf()
            if (lessonId in current) current.remove(lessonId) else current.add(lessonId)
            prefs[Keys.COMPLETED_LESSONS] = current
        }
    }

    suspend fun recordMatchingScore(score: Int) {
        context.colorMateDataStore.edit { prefs ->
            val best = prefs[Keys.BEST_MATCHING_SCORE] ?: 0
            if (score > best) prefs[Keys.BEST_MATCHING_SCORE] = score
        }
    }

    suspend fun recordQuizResult(score: Int) {
        context.colorMateDataStore.edit { prefs ->
            val best = prefs[Keys.BEST_QUIZ_SCORE] ?: 0
            if (score > best) prefs[Keys.BEST_QUIZ_SCORE] = score
            prefs[Keys.QUIZ_ATTEMPTS] = (prefs[Keys.QUIZ_ATTEMPTS] ?: 0) + 1
        }
    }

    suspend fun setGithubRepo(repoSlug: String) {
        context.colorMateDataStore.edit { prefs ->
            val trimmed = repoSlug.trim()
            if (trimmed.isBlank()) {
                prefs.remove(Keys.GITHUB_REPO)
            } else {
                prefs[Keys.GITHUB_REPO] = trimmed
            }
        }
    }
}
