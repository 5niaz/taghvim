package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "taghvim_settings")

enum class ThemeMode(val labelFa: String) {
    SYSTEM("خودکار سیستم"),
    LIGHT("روشن"),
    DARK("تاریک");

    companion object {
        fun fromRaw(raw: String?): ThemeMode =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

data class CalendarPreferences(
    val showGregorian: Boolean = true,
    val showHijri: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val SHOW_GREGORIAN = booleanPreferencesKey("show_gregorian")
        val SHOW_HIJRI = booleanPreferencesKey("show_hijri")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val preferences: Flow<CalendarPreferences> = context.applicationContext.dataStore.data
        .map { prefs ->
            CalendarPreferences(
                showGregorian = prefs[Keys.SHOW_GREGORIAN] ?: true,
                showHijri = prefs[Keys.SHOW_HIJRI] ?: true,
                themeMode = ThemeMode.fromRaw(prefs[Keys.THEME_MODE])
            )
        }

    suspend fun setShowGregorian(show: Boolean) {
        context.applicationContext.dataStore.edit { prefs ->
            prefs[Keys.SHOW_GREGORIAN] = show
        }
    }

    suspend fun setShowHijri(show: Boolean) {
        context.applicationContext.dataStore.edit { prefs ->
            prefs[Keys.SHOW_HIJRI] = show
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.applicationContext.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }
}
