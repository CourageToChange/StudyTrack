package com.studytrack.app.domain.model

import java.time.LocalDate

data class TaskItem(
    val id: Long = 0,
    val dayPlanId: Long = 0,
    val weekPlanId: Long = 0,
    val title: String,
    val notes: String? = null,
    val isCompleted: Boolean = false,
    val orderIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class DayPlan(
    val id: Long = 0,
    val weekPlanId: Long = 0,
    val dayName: String,
    val date: LocalDate,
    val orderIndex: Int = 0,
    val tasks: List<TaskItem> = emptyList()
) {
    val totalTasks: Int get() = tasks.size
    val completedTasks: Int get() = tasks.count { it.isCompleted }
    val progress: Float get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks
}

data class WeekPlan(
    val id: Long = 0,
    val weekStartDate: LocalDate,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val days: List<DayPlan> = emptyList()
) {
    val totalTasks: Int get() = days.sumOf { it.totalTasks }
    val completedTasks: Int get() = days.sumOf { it.completedTasks }
    val progress: Float get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks
}

// Used by the parser before saving to DB
data class ParsedDay(
    val dayName: String,
    val date: LocalDate,
    val tasks: List<String>  // raw task titles from parsing
)

data class ParsedWeekPlan(
    val days: List<ParsedDay>
)
