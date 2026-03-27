package com.studytrack.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "study_track_settings")

data class AppSettings(
    val notificationsEnabled: Boolean = true,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val weeklyReminderEnabled: Boolean = true,
    val darkModeOption: Int = 0  // 0=system, 1=light, 2=dark
)

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        private val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        private val WEEKLY_REMINDER_ENABLED = booleanPreferencesKey("weekly_reminder_enabled")
        private val DARK_MODE_OPTION = intPreferencesKey("dark_mode_option")
    }

    val settings: Flow<AppSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences())
            else throw exception
        }
        .map { prefs ->
            AppSettings(
                notificationsEnabled = prefs[NOTIFICATIONS_ENABLED] ?: true,
                reminderHour = prefs[REMINDER_HOUR] ?: 8,
                reminderMinute = prefs[REMINDER_MINUTE] ?: 0,
                weeklyReminderEnabled = prefs[WEEKLY_REMINDER_ENABLED] ?: true,
                darkModeOption = prefs[DARK_MODE_OPTION] ?: 0
            )
        }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[REMINDER_HOUR] = hour
            it[REMINDER_MINUTE] = minute
        }
    }

    suspend fun setWeeklyReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[WEEKLY_REMINDER_ENABLED] = enabled }
    }

    suspend fun setDarkModeOption(option: Int) {
        context.dataStore.edit { it[DARK_MODE_OPTION] = option }
    }
}
