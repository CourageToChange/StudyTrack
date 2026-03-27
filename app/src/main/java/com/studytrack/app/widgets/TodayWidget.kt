package com.studytrack.app.widgets

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import com.studytrack.app.MainActivity
import com.studytrack.app.di.WidgetEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class TodayWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = EntryPointAccessors
            .fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
            .studyRepository()

        val dayPlan = repo.getTodayPlan().first()
        val dateLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, d MMM"))
        val completed = dayPlan?.completedTasks ?: 0
        val total = dayPlan?.totalTasks ?: 0
        // Show ALL tasks so user can tap to toggle any of them
        val tasks = dayPlan?.tasks ?: emptyList()

        provideContent {
            val bg = ColorProvider(Color(0xFF1A1D2E))
            val textPrimary = ColorProvider(Color(0xFFE8EAED))
            val textSecondary = ColorProvider(Color(0xFF9AA0A6))
            val accent = ColorProvider(Color(0xFFB0C6FF))
            val green = ColorProvider(Color(0xFF4CAF82))
            val track = ColorProvider(Color(0x33B0C6FF))
            val progress = if (total == 0) 0f else completed.toFloat() / total
            val percent = (progress * 100).toInt()
            val progressColor = if (total > 0 && completed == total) green else accent

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(bg)
                    .cornerRadius(16.dp)
                    .clickable(actionStartActivity<MainActivity>())
                    .padding(14.dp),
                contentAlignment = Alignment.TopStart
            ) {
                Column(modifier = GlanceModifier.fillMaxSize()) {

                    // ── Header ────────────────────────────────────────
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                "TODAY",
                                style = TextStyle(color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                dateLabel,
                                style = TextStyle(color = textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                        Box(
                            modifier = GlanceModifier
                                .background(progressColor)
                                .cornerRadius(8.dp)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "$percent%",
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFF0F1117)),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(8.dp))

                    // ── Progress bar ──────────────────────────────────
                    Row(modifier = GlanceModifier.fillMaxWidth().height(6.dp)) {
                        if (progress > 0f) {
                            Box(
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .fillMaxHeight()
                                    .background(progressColor)
                                    .cornerRadius(3.dp)
                            ) {}
                        }
                        if (progress < 1f) {
                            Box(
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .fillMaxHeight()
                                    .background(track)
                                    .cornerRadius(3.dp)
                            ) {}
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(6.dp))
                    Text(
                        "$completed of $total tasks complete",
                        style = TextStyle(color = textSecondary, fontSize = 14.sp)
                    )
                    Spacer(modifier = GlanceModifier.height(10.dp))

                    // ── Task list — each row is tappable ──────────────
                    if (total == 0) {
                        Text(
                            "No tasks today — tap to add a plan",
                            style = TextStyle(color = textSecondary, fontSize = 16.sp)
                        )
                    } else {
                        tasks.forEach { task ->
                            Row(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable(
                                        actionRunCallback<ToggleTaskCallback>(
                                            actionParametersOf(
                                                ToggleTaskCallback.TASK_ID_KEY to task.id,
                                                ToggleTaskCallback.COMPLETED_KEY to !task.isCompleted
                                            )
                                        )
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Circle checkbox
                                Box(
                                    modifier = GlanceModifier
                                        .width(22.dp)
                                        .height(22.dp)
                                        .background(
                                            if (task.isCompleted) green
                                            else ColorProvider(Color(0x55B0C6FF))
                                        )
                                        .cornerRadius(11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (task.isCompleted) {
                                        Text(
                                            "✓",
                                            style = TextStyle(
                                                color = ColorProvider(Color(0xFF0F1117)),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                                Spacer(modifier = GlanceModifier.width(10.dp))
                                Text(
                                    task.title,
                                    style = TextStyle(
                                        color = if (task.isCompleted) textSecondary else textPrimary,
                                        fontSize = 16.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
