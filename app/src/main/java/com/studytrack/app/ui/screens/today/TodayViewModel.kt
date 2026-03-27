package com.studytrack.app.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.app.data.repository.StudyRepository
import com.studytrack.app.domain.model.DayPlan
import com.studytrack.app.domain.model.TaskItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class TodayUiState(
    val dayPlan: DayPlan? = null,
    val isLoading: Boolean = true,
    val dateLabel: String = ""
)

private val dateFormat = DateTimeFormatter.ofPattern("EEEE, d MMMM")

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val repository: StudyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodayUiState())
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    init {
        val dateLabel = LocalDate.now().format(dateFormat)
        viewModelScope.launch {
            repository.getTodayPlan()
                .onEach { plan ->
                    _uiState.update {
                        it.copy(dayPlan = plan, isLoading = false, dateLabel = dateLabel)
                    }
                }
                .collect()
        }
    }

    fun toggleTask(task: TaskItem, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleTask(task.id, completed)
        }
    }

    fun markAllComplete() {
        val plan = _uiState.value.dayPlan ?: return
        viewModelScope.launch {
            plan.tasks.filter { !it.isCompleted }.forEach { task ->
                repository.toggleTask(task.id, true)
            }
        }
    }
}
