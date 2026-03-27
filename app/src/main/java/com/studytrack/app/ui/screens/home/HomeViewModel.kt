package com.studytrack.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.app.data.repository.StudyRepository
import com.studytrack.app.domain.model.TaskItem
import com.studytrack.app.domain.model.WeekPlan
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val weekPlan: WeekPlan? = null,
    val isLoading: Boolean = true,
    val taskDialogTask: TaskItem? = null,
    val showAddTaskDialog: Boolean = false,
    val addTaskDayId: Long? = null,
    val addTaskWeekId: Long? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: StudyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getCurrentWeekPlan()
                .onEach { plan ->
                    _uiState.update { it.copy(weekPlan = plan, isLoading = false) }
                }
                .collect()
        }
    }

    fun toggleTask(task: TaskItem, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleTask(task.id, completed)
        }
    }

    fun showTaskOptions(task: TaskItem) {
        _uiState.update { it.copy(taskDialogTask = task) }
    }

    fun dismissTaskOptions() {
        _uiState.update { it.copy(taskDialogTask = null) }
    }

    fun deleteTask(task: TaskItem) {
        viewModelScope.launch {
            repository.deleteTask(task)
            _uiState.update { it.copy(taskDialogTask = null) }
        }
    }

    fun showAddTaskDialog(dayPlanId: Long, weekPlanId: Long) {
        _uiState.update { it.copy(showAddTaskDialog = true, addTaskDayId = dayPlanId, addTaskWeekId = weekPlanId) }
    }

    fun dismissAddTaskDialog() {
        _uiState.update { it.copy(showAddTaskDialog = false, addTaskDayId = null, addTaskWeekId = null) }
    }

    fun addTask(title: String, notes: String) {
        val dayId = _uiState.value.addTaskDayId ?: return
        val weekId = _uiState.value.addTaskWeekId ?: return
        viewModelScope.launch {
            repository.addTask(dayId, weekId, title, notes.ifBlank { null })
            _uiState.update { it.copy(showAddTaskDialog = false, addTaskDayId = null, addTaskWeekId = null) }
        }
    }
}
