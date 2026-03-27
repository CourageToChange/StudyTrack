package com.studytrack.app.data.database.dao

import androidx.room.*
import com.studytrack.app.data.database.entities.DayPlanEntity
import com.studytrack.app.data.database.relations.DayPlanWithTasks
import kotlinx.coroutines.flow.Flow

@Dao
interface DayPlanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(dayPlan: DayPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(dayPlans: List<DayPlanEntity>): List<Long>

    @Update
    suspend fun update(dayPlan: DayPlanEntity)

    @Delete
    suspend fun delete(dayPlan: DayPlanEntity)

    @Transaction
    @Query("SELECT * FROM day_plans WHERE weekPlanId = :weekPlanId ORDER BY orderIndex ASC")
    fun getDaysWithTasksForWeek(weekPlanId: Long): Flow<List<DayPlanWithTasks>>

    @Query("SELECT * FROM day_plans WHERE date >= :startOfDay AND date < :endOfDay LIMIT 1")
    suspend fun getDayPlanByDate(startOfDay: Long, endOfDay: Long): DayPlanEntity?

    @Transaction
    @Query("SELECT * FROM day_plans WHERE date >= :startOfDay AND date < :endOfDay LIMIT 1")
    fun getDayWithTasksByDate(startOfDay: Long, endOfDay: Long): Flow<DayPlanWithTasks?>
}
