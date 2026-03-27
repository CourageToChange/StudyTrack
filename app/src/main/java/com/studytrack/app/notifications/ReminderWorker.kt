package com.studytrack.app.notifications

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.studytrack.app.data.datastore.SettingsDataStore
import com.studytrack.app.data.repository.StudyRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: StudyRepository,
    private val settingsDataStore: SettingsDataStore
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val settings = settingsDataStore.settings.first()

            if (!settings.notificationsEnabled) {
                scheduleNext(settings.reminderHour, settings.reminderMinute)
                return Result.success()
            }

            // Daily reminder
            val remaining = repository.getTodayRemainingTaskCount()
            NotificationHelper.showDailyReminder(applicationContext, remaining)

            // Weekly reminder on Fridays
            if (settings.weeklyReminderEnabled && LocalDate.now().dayOfWeek == DayOfWeek.FRIDAY) {
                val currentWeek = repository.getCurrentWeekPlan().first()
                if (currentWeek != null) {
                    val summary = "This week: ${currentWeek.completedTasks}/${currentWeek.totalTasks} tasks done across ${currentWeek.days.size} days."
                    NotificationHelper.showWeeklyReminder(applicationContext, summary)
                }
            }

            // Schedule next day's reminder
            scheduleNext(settings.reminderHour, settings.reminderMinute)

            Result.success()
        } catch (e: Exception) {
            Log.e("ReminderWorker", "Error in doWork", e)
            Result.failure()
        }
    }

    private fun scheduleNext(hour: Int, minute: Int) {
        scheduleNextReminder(applicationContext, hour, minute)
    }

    companion object {
        const val WORK_TAG = "daily_reminder"

        /**
         * Schedule a one-time WorkRequest that fires at the next occurrence
         * of [hour]:[minute]. After firing, the worker reschedules itself.
         */
        fun scheduleNextReminder(context: Context, hour: Int, minute: Int) {
            val now = LocalDateTime.now()
            var target = LocalDateTime.of(LocalDate.now(), LocalTime.of(hour, minute))
            if (!now.isBefore(target)) {
                target = target.plusDays(1)
            }

            val delayMillis = target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() -
                    System.currentTimeMillis()

            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .addTag(WORK_TAG)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiresBatteryNotLow(false)
                        .build()
                )
                .build()

            WorkManager.getInstance(context)
                .enqueueUniqueWork(WORK_TAG, ExistingWorkPolicy.REPLACE, request)
        }

        fun cancelReminder(context: Context) {
            WorkManager.getInstance(context).cancelAllWorkByTag(WORK_TAG)
        }
    }
}
