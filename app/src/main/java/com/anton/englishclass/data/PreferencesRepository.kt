package com.anton.englishclass.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.anton.englishclass.domain.CefrLevel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "english_class_settings")

enum class AppLanguage(val code: String) {
    RU("ru"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLanguage = entries.firstOrNull { it.code == code } ?: systemDefault()

        fun systemDefault(): AppLanguage =
            if (java.util.Locale.getDefault().language.equals("ru", ignoreCase = true)) RU else EN
    }
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class UserPreferences(
    val language: AppLanguage = AppLanguage.systemDefault(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val currentLevel: CefrLevel = CefrLevel.A2_PLUS,
    val dailyGoalMinutes: Int = 15,
    val ttsSpeed: Float = 0.9f,
    val aiEnabled: Boolean = false,
    val aiEndpoint: String = "https://api.openai.com/v1",
    val aiModel: String = "gpt-4o-mini",
    val aiApiKey: String = "",
    val aiTimeoutSeconds: Int = 60,
) {
    val aiReady: Boolean
        get() = aiEnabled && aiEndpoint.isNotBlank() && aiModel.isNotBlank()
}

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val language = stringPreferencesKey("language")
        val theme = stringPreferencesKey("theme")
        val level = stringPreferencesKey("cefr_level")
        val dailyGoal = intPreferencesKey("daily_goal_minutes")
        val ttsSpeed = floatPreferencesKey("tts_speed")
        val aiEnabled = booleanPreferencesKey("ai_enabled")
        val aiEndpoint = stringPreferencesKey("ai_endpoint")
        val aiModel = stringPreferencesKey("ai_model")
        val aiKey = stringPreferencesKey("ai_key")
        val aiTimeout = intPreferencesKey("ai_timeout_seconds")
    }

    val preferences: Flow<UserPreferences> = context.settingsDataStore.data
        .catch { error ->
            if (error is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw error
        }
        .map { stored ->
            UserPreferences(
                language = AppLanguage.fromCode(stored[Keys.language]),
                themeMode = runCatching { ThemeMode.valueOf(stored[Keys.theme] ?: "SYSTEM") }
                    .getOrDefault(ThemeMode.SYSTEM),                currentLevel = CefrLevel.fromKey(stored[Keys.level]),
                dailyGoalMinutes = stored[Keys.dailyGoal] ?: 15,
                ttsSpeed = stored[Keys.ttsSpeed] ?: 0.9f,
                aiEnabled = stored[Keys.aiEnabled] ?: false,
                aiEndpoint = stored[Keys.aiEndpoint] ?: "https://api.openai.com/v1",
                aiModel = stored[Keys.aiModel] ?: "gpt-4o-mini",
                aiApiKey = stored[Keys.aiKey] ?: "",
                aiTimeoutSeconds = stored[Keys.aiTimeout] ?: 60,
            )
        }

    suspend fun current(): UserPreferences = preferences.first()

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[Keys.language] = language.code }
    }

    suspend fun setTheme(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.theme] = mode.name }
    }

    suspend fun setLevel(level: CefrLevel) {
        context.settingsDataStore.edit { it[Keys.level] = level.name }
    }

    suspend fun setDailyGoal(minutes: Int) {
        context.settingsDataStore.edit { it[Keys.dailyGoal] = minutes.coerceIn(5, 60) }
    }

    suspend fun setTtsSpeed(speed: Float) {
        context.settingsDataStore.edit { it[Keys.ttsSpeed] = speed.coerceIn(0.5f, 1.2f) }
    }

    suspend fun setAiEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.aiEnabled] = enabled }
    }

    suspend fun saveAiSettings(
        enabled: Boolean,
        endpoint: String,
        apiKey: String,
        model: String,
        timeoutSeconds: Int,
    ) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.aiEnabled] = enabled
            prefs[Keys.aiEndpoint] = endpoint.trim()
            prefs[Keys.aiKey] = apiKey.trim()
            prefs[Keys.aiModel] = model.trim()
            prefs[Keys.aiTimeout] = timeoutSeconds.coerceIn(10, 180)
        }
    }

    suspend fun clearAiKey() {
        context.settingsDataStore.edit { it[Keys.aiKey] = "" }
    }
}
