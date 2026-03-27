package com.studytrack.app.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.studytrack.app.data.database.dao.DayPlanDao
import com.studytrack.app.data.database.dao.TaskItemDao
import com.studytrack.app.data.database.dao.WeekPlanDao
import com.studytrack.app.data.database.entities.DayPlanEntity
import com.studytrack.app.data.database.entities.TaskItemEntity
import com.studytrack.app.data.database.entities.WeekPlanEntity

@Database(
    entities = [WeekPlanEntity::class, DayPlanEntity::class, TaskItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class StudyTrackDatabase : RoomDatabase() {
    abstract fun weekPlanDao(): WeekPlanDao
    abstract fun dayPlanDao(): DayPlanDao
    abstract fun taskItemDao(): TaskItemDao
}
