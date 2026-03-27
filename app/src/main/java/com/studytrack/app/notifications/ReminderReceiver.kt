package com.studytrack.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Placeholder BroadcastReceiver referenced in the manifest.
 * Actual reminder scheduling is handled by WorkManager (ReminderWorker).
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // No-op: WorkManager handles scheduling
    }
}
