package com.studytrack.app.widgets

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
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

class WeekProgressWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = EntryPointAccessors
            .fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
            .studyRepository()

        val weekPlan = repo.getCurrentWeekPlan().first()
        val completed = weekPlan?.completedTasks ?: 0
        val total = weekPlan?.totalTasks ?: 0
        val progress = if (total == 0) 0f else completed.toFloat() / total
        val percent = (progress * 100).toInt()

        val monday = weekPlan?.weekStartDate ?: LocalDate.now()
        val sunday = monday.plusDays(6)
        val fmt = DateTimeFormatter.ofPattern("d MMM")
        val weekLabel = "${monday.format(fmt)} – ${sunday.format(fmt)}"

        provideContent {
            val bg = ColorProvider(Color(0xFF1A1D2E))
            val textPrimary = ColorProvider(Color(0xFFE8EAED))
            val textSecondary = ColorProvider(Color(0xFF9AA0A6))
            val accent = ColorProvider(Color(0xFFB0C6FF))
            val green = ColorProvider(Color(0xFF4CAF82))
            val track = ColorProvider(Color(0x33B0C6FF))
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
                Column(
                    modifier = GlanceModifier.fillMaxSize(),
                    verticalAlignment = Alignment.Top
                ) {
                    // ── Header ────────────────────────────────────────
                    Text(
                        text = "THIS WEEK",
                        style = TextStyle(
                            color = accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = weekLabel,
                        style = TextStyle(color = textSecondary, fontSize = 13.sp)
                    )

                    Spacer(modifier = GlanceModifier.height(8.dp))

                    // ── Big percentage ────────────────────────────────
                    Text(
                        text = "$percent%",
                        style = TextStyle(
                            color = progressColor,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(modifier = GlanceModifier.height(8.dp))

                    // ── Progress bar (two-box track) ──────────────────
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().height(6.dp)
                    ) {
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

                    Spacer(modifier = GlanceModifier.height(8.dp))

                    // ── Count ─────────────────────────────────────────
                    Text(
                        text = if (total == 0) "No plan this week"
                               else "$completed of $total tasks",
                        style = TextStyle(color = textSecondary, fontSize = 15.sp)
                    )
                }
            }
        }
    }
}
