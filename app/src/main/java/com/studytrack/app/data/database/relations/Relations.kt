package com.studytrack.app.data.database.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.studytrack.app.data.database.entities.DayPlanEntity
import com.studytrack.app.data.database.entities.TaskItemEntity
import com.studytrack.app.data.database.entities.WeekPlanEntity

data class DayPlanWithTasks(
    @Embedded val dayPlan: DayPlanEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "dayPlanId"
    )
    val tasks: List<TaskItemEntity>
)

data class WeekPlanWithDays(
    @Embedded val weekPlan: WeekPlanEntity,
    @Relation(
        entity = DayPlanEntity::class,
        parentColumn = "id",
        entityColumn = "weekPlanId"
    )
    val days: List<DayPlanWithTasks>
)
