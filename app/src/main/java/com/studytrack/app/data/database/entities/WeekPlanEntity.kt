package com.studytrack.app.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "week_plans")
data class WeekPlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val weekStartDate: Long,   // timestamp for Monday of this week
    val title: String,
    val createdAt: Long = System.currentTimeMillis()
)
