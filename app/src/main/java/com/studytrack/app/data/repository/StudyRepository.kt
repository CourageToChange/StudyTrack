package com.studytrack.app.data.repository

import com.studytrack.app.data.database.dao.DayPlanDao
import com.studytrack.app.data.database.dao.TaskItemDao
import com.studytrack.app.data.database.dao.WeekPlanDao
import com.studytrack.app.data.database.entities.DayPlanEntity
import com.studytrack.app.data.database.entities.TaskItemEntity
import com.studytrack.app.data.database.entities.WeekPlanEntity
import com.studytrack.app.data.database.relations.WeekPlanWithDays
import com.studytrack.app.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudyRepository @Inject constructor(
    private val weekPlanDao: WeekPlanDao,
    private val dayPlanDao: DayPlanDao,
    private val taskItemDao: TaskItemDao
) {

    // ── Mapping helpers ──────────────────────────────────────────────────────

    private fun Long.toLocalDate(): LocalDate =
        Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

    private fun LocalDate.toEpochMilli(): Long =
        atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun WeekPlanWithDays.toDomain(): WeekPlan {
        val sortedDays = days.sortedBy { it.dayPlan.orderIndex }
        return WeekPlan(
            id = weekPlan.id,
            weekStartDate = weekPlan.weekStartDate.toLocalDate(),
            title = weekPlan.title,
            createdAt = weekPlan.createdAt,
            days = sortedDays.map { dayWithTasks ->
                DayPlan(
                    id = dayWithTasks.dayPlan.id,
                    weekPlanId = dayWithTasks.dayPlan.weekPlanId,
                    dayName = dayWithTasks.dayPlan.dayName,
                    date = dayWithTasks.dayPlan.date.toLocalDate(),
                    orderIndex = dayWithTasks.dayPlan.orderIndex,
                    tasks = dayWithTasks.tasks.sortedBy { it.orderIndex }.map { it.toDomain() }
                )
            }
        )
    }

    private fun TaskItemEntity.toDomain() = TaskItem(
        id = id,
        dayPlanId = dayPlanId,
        weekPlanId = weekPlanId,
        title = title,
        notes = notes,
        isCompleted = isCompleted,
        orderIndex = orderIndex,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    // ── Week plan queries ────────────────────────────────────────────────────

    fun getCurrentWeekPlan(): Flow<WeekPlan?> {
        val monday = mondayOfCurrentWeek()
        return weekPlanDao.getWeekPlanWithDaysByStartDate(monday.toEpochMilli())
            .map { it?.toDomain() }
    }

    fun getAllWeekPlans(): Flow<List<WeekPlan>> =
        weekPlanDao.getAllWeekPlansWithDays()
            .map { list -> list.map { it.toDomain() } }

    fun getWeekPlanById(id: Long): Flow<WeekPlan?> =
        weekPlanDao.getWeekPlanWithDaysById(id).map { it?.toDomain() }

    // ── Today queries ────────────────────────────────────────────────────────

    fun getTodayPlan(): Flow<DayPlan?> {
        val today = LocalDate.now()
        val startOfDay = today.toEpochMilli()
        val endOfDay = today.plusDays(1).toEpochMilli()
        return dayPlanDao.getDayWithTasksByDate(startOfDay, endOfDay)
            .map { dayWithTasks ->
                dayWithTasks?.let {
                    DayPlan(
                        id = it.dayPlan.id,
                        weekPlanId = it.dayPlan.weekPlanId,
                        dayName = it.dayPlan.dayName,
                        date = it.dayPlan.date.toLocalDate(),
                        orderIndex = it.dayPlan.orderIndex,
                        tasks = it.tasks.sortedBy { t -> t.orderIndex }.map { t -> t.toDomain() }
                    )
                }
            }
    }

    // ── Saving a parsed weekly plan ──────────────────────────────────────────

    suspend fun saveParsedWeekPlan(parsed: ParsedWeekPlan) {
        val monday = mondayOfCurrentWeek()
        val epochMonday = monday.toEpochMilli()

        // Remove existing week plan for this week (cascade deletes days + tasks)
        val existing = weekPlanDao.getWeekPlanByStartDate(epochMonday)
        if (existing != null) {
            weekPlanDao.delete(existing)
        }

        val title = "Week of ${monday.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${monday.dayOfMonth}"
        val weekPlanId = weekPlanDao.insert(
            WeekPlanEntity(weekStartDate = epochMonday, title = title)
        )

        parsed.days.forEachIndexed { dayIndex, parsedDay ->
            val dayPlanId = dayPlanDao.insert(
                DayPlanEntity(
                    weekPlanId = weekPlanId,
                    dayName = parsedDay.dayName,
                    date = parsedDay.date.toEpochMilli(),
                    orderIndex = dayIndex
                )
            )
            taskItemDao.insertAll(
                parsedDay.tasks.mapIndexed { taskIndex, title ->
                    TaskItemEntity(
                        dayPlanId = dayPlanId,
                        weekPlanId = weekPlanId,
                        title = title,
                        orderIndex = taskIndex
                    )
                }
            )
        }
    }

    // ── Task operations ──────────────────────────────────────────────────────

    suspend fun toggleTask(taskId: Long, completed: Boolean) {
        taskItemDao.setCompleted(taskId, completed)
    }

    suspend fun addTask(dayPlanId: Long, weekPlanId: Long, title: String, notes: String? = null) {
        val maxIndex = taskItemDao.maxOrderIndexForDay(dayPlanId) ?: -1
        taskItemDao.insert(
            TaskItemEntity(
                dayPlanId = dayPlanId,
                weekPlanId = weekPlanId,
                title = title,
                notes = notes,
                orderIndex = maxIndex + 1
            )
        )
    }

    suspend fun updateTask(taskId: Long, title: String, notes: String?) {
        taskItemDao.updateContent(taskId, title, notes)
    }

    suspend fun deleteTask(task: TaskItem) {
        taskItemDao.delete(
            TaskItemEntity(
                id = task.id,
                dayPlanId = task.dayPlanId,
                weekPlanId = task.weekPlanId,
                title = task.title,
                notes = task.notes,
                isCompleted = task.isCompleted,
                orderIndex = task.orderIndex,
                createdAt = task.createdAt,
                updatedAt = task.updatedAt
            )
        )
    }

    suspend fun getTodayRemainingTaskCount(): Int {
        val today = LocalDate.now()
        val startOfDay = today.toEpochMilli()
        val endOfDay = today.plusDays(1).toEpochMilli()
        val dayPlan = dayPlanDao.getDayPlanByDate(startOfDay, endOfDay) ?: return 0
        return taskItemDao.countRemainingForDay(dayPlan.id)
    }

    suspend fun clearAllData() {
        weekPlanDao.deleteAll()
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun mondayOfCurrentWeek(): LocalDate {
        var date = LocalDate.now()
        while (date.dayOfWeek.value != 1) {  // 1 = MONDAY
            date = date.minusDays(1)
        }
        return date
    }
}
