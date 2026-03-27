package com.studytrack.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.studytrack.app.MainActivity
import com.studytrack.app.R

object NotificationHelper {

    const val CHANNEL_DAILY = "study_track_daily"
    const val CHANNEL_WEEKLY = "study_track_weekly"

    const val NOTIFICATION_ID_DAILY = 1001
    const val NOTIFICATION_ID_WEEKLY = 1002

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val dailyChannel = NotificationChannel(
            CHANNEL_DAILY,
            "Daily Study Reminder",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Morning reminder showing today's tasks"
        }

        val weeklyChannel = NotificationChannel(
            CHANNEL_WEEKLY,
            "Weekly Overview",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Friday overview of the week's goals"
        }

        manager.createNotificationChannel(dailyChannel)
        manager.createNotificationChannel(weeklyChannel)
    }

    fun showDailyReminder(context: Context, remainingCount: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("open_tab", "today")
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = when {
            remainingCount == 0 -> "All tasks complete — great work!"
            remainingCount == 1 -> "1 task remaining today. Keep going!"
            else -> "$remainingCount tasks remaining today. You've got this!"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Good morning!")
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_DAILY, notification)
    }

    fun showWeeklyReminder(context: Context, weekSummary: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("open_tab", "week")
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_WEEKLY)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Weekly Study Overview")
            .setContentText(weekSummary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(weekSummary))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_WEEKLY, notification)
    }
}
