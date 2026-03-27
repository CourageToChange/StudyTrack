package com.studytrack.app.data.database.dao

import androidx.room.*
import com.studytrack.app.data.database.entities.TaskItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<TaskItemEntity>): List<Long>

    @Update
    suspend fun update(task: TaskItemEntity)

    @Delete
    suspend fun delete(task: TaskItemEntity)

    @Query("SELECT * FROM task_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TaskItemEntity?

    @Query("SELECT * FROM task_items WHERE dayPlanId = :dayPlanId ORDER BY orderIndex ASC")
    fun getTasksForDay(dayPlanId: Long): Flow<List<TaskItemEntity>>

    @Query("SELECT * FROM task_items WHERE dayPlanId = :dayPlanId ORDER BY orderIndex ASC")
    suspend fun getTasksForDayOnce(dayPlanId: Long): List<TaskItemEntity>

    @Query("SELECT * FROM task_items WHERE weekPlanId = :weekPlanId ORDER BY dayPlanId ASC, orderIndex ASC")
    fun getTasksForWeek(weekPlanId: Long): Flow<List<TaskItemEntity>>

    @Query("SELECT COUNT(*) FROM task_items WHERE dayPlanId = :dayPlanId AND isCompleted = 0")
    suspend fun countRemainingForDay(dayPlanId: Long): Int

    @Query("SELECT MAX(orderIndex) FROM task_items WHERE dayPlanId = :dayPlanId")
    suspend fun maxOrderIndexForDay(dayPlanId: Long): Int?

    @Query("UPDATE task_items SET isCompleted = :completed, updatedAt = :updatedAt WHERE id = :taskId")
    suspend fun setCompleted(taskId: Long, completed: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE task_items SET title = :title, notes = :notes, updatedAt = :updatedAt WHERE id = :taskId")
    suspend fun updateContent(taskId: Long, title: String, notes: String?, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM task_items WHERE weekPlanId = :weekPlanId")
    suspend fun countTasksForWeek(weekPlanId: Long): Int

    @Query("SELECT COUNT(*) FROM task_items WHERE weekPlanId = :weekPlanId AND isCompleted = 1")
    suspend fun countCompletedTasksForWeek(weekPlanId: Long): Int

    @Query("DELETE FROM task_items WHERE weekPlanId = :weekPlanId")
    suspend fun deleteAllForWeek(weekPlanId: Long)
}
