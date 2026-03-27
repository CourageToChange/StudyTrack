package com.studytrack.app.widgets

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.studytrack.app.di.WidgetEntryPoint
import dagger.hilt.android.EntryPointAccessors

class ToggleTaskCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[TASK_ID_KEY] ?: return
        val newCompleted = parameters[COMPLETED_KEY] ?: return

        val repo = EntryPointAccessors
            .fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
            .studyRepository()

        // Persist the change first, then refresh all widget instances
        repo.toggleTask(taskId, newCompleted)
        TodayWidget().updateAll(context)
    }

    companion object {
        val TASK_ID_KEY = ActionParameters.Key<Long>("task_id")
        val COMPLETED_KEY = ActionParameters.Key<Boolean>("completed")
    }
}
