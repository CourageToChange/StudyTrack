package com.studytrack.app.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "day_plans",
    foreignKeys = [
        ForeignKey(
            entity = WeekPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["weekPlanId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("weekPlanId")]
)
data class DayPlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val weekPlanId: Long,
    val dayName: String,    // "Monday", "Tuesday", etc.
    val date: Long,         // actual calendar date as epoch millis
    val orderIndex: Int = 0
)
