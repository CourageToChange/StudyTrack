package com.studytrack.app.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.app.data.repository.StudyRepository
import com.studytrack.app.domain.model.WeekPlan
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HistoryUiState(
    val pastWeeks: List<WeekPlan> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: StudyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllWeekPlans()
                .onEach { plans ->
                    // Exclude the current week — show history only
                    val currentMonday = mondayOfCurrentWeek()
                    val past = plans.filter { it.weekStartDate.isBefore(currentMonday) }
                    _uiState.update { it.copy(pastWeeks = past, isLoading = false) }
                }
                .collect()
        }
    }

    private fun mondayOfCurrentWeek(): LocalDate {
        var date = LocalDate.now()
        while (date.dayOfWeek.value != 1) date = date.minusDays(1)
        return date
    }
}
