package com.studytrack.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.studytrack.app.data.datastore.SettingsDataStore
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// NOTE: @AndroidEntryPoint cannot be used on BroadcastReceiver in Hilt.
// We read DataStore directly instead of injecting SettingsDataStore.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "study_track_settings")

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        CoroutineScope(Dispatchers.IO).launch {
            val prefs = context.dataStore.data.first()
            val notificationsEnabled = prefs[androidx.datastore.preferences.core.booleanPreferencesKey("notifications_enabled")] ?: true
            val reminderHour = prefs[androidx.datastore.preferences.core.intPreferencesKey("reminder_hour")] ?: 8
            val reminderMinute = prefs[androidx.datastore.preferences.core.intPreferencesKey("reminder_minute")] ?: 0

            if (notificationsEnabled) {
                ReminderWorker.scheduleNextReminder(context, reminderHour, reminderMinute)
            }
        }
    }
}
