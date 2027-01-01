package com.example.notificationcenter.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.notificationcenter.notification.EngineSettings
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")

enum class DarkMode { SYSTEM, LIGHT, DARK }

data class AppSettings(val engine: EngineSettings = EngineSettings(), val darkMode: DarkMode = DarkMode.SYSTEM)

class SettingsRepository(private val context: Context) {
    private val sound = booleanPreferencesKey("sound_enabled")
    private val vibrate = booleanPreferencesKey("vibrate")
    private val defaultSound = stringPreferencesKey("default_sound")
    private val darkMode = stringPreferencesKey("dark_mode")

    val settings = context.dataStore.data.map { p ->
        AppSettings(
            EngineSettings(p[sound] ?: true, p[vibrate] ?: true, p[defaultSound]),
            DarkMode.valueOf(p[darkMode] ?: DarkMode.SYSTEM.name),
        )
    }

    suspend fun save(value: AppSettings) {
        context.dataStore.edit { p ->
            p[sound] = value.engine.soundEnabled
            p[vibrate] = value.engine.vibrate
            val s = value.engine.defaultSound
            if (s == null) p.remove(defaultSound) else p[defaultSound] = s
            p[darkMode] = value.darkMode.name
        }
    }
}
