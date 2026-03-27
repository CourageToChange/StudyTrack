package com.studytrack.app.data.database.dao

import androidx.room.*
import com.studytrack.app.data.database.entities.WeekPlanEntity
import com.studytrack.app.data.database.relations.WeekPlanWithDays
import kotlinx.coroutines.flow.Flow

@Dao
interface WeekPlanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(weekPlan: WeekPlanEntity): Long

    @Update
    suspend fun update(weekPlan: WeekPlanEntity)

    @Delete
    suspend fun delete(weekPlan: WeekPlanEntity)

    @Query("SELECT * FROM week_plans ORDER BY weekStartDate DESC")
    fun getAllWeekPlans(): Flow<List<WeekPlanEntity>>

    @Query("SELECT * FROM week_plans WHERE weekStartDate = :startDate LIMIT 1")
    suspend fun getWeekPlanByStartDate(startDate: Long): WeekPlanEntity?

    @Transaction
    @Query("SELECT * FROM week_plans WHERE weekStartDate = :startDate LIMIT 1")
    fun getWeekPlanWithDaysByStartDate(startDate: Long): Flow<WeekPlanWithDays?>

    @Transaction
    @Query("SELECT * FROM week_plans ORDER BY weekStartDate DESC")
    fun getAllWeekPlansWithDays(): Flow<List<WeekPlanWithDays>>

    @Transaction
    @Query("SELECT * FROM week_plans WHERE id = :id LIMIT 1")
    fun getWeekPlanWithDaysById(id: Long): Flow<WeekPlanWithDays?>

    @Query("DELETE FROM week_plans")
    suspend fun deleteAll()
}
