package com.studytrack.app.ui.screens.paste

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.app.data.repository.StudyRepository
import com.studytrack.app.domain.model.ParsedWeekPlan
import com.studytrack.app.domain.parser.WeeklyPlanParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class PasteState {
    object Idle : PasteState()
    object Parsing : PasteState()
    data class Preview(val parsed: ParsedWeekPlan) : PasteState()
    object Saving : PasteState()
    object Saved : PasteState()
    data class Error(val message: String) : PasteState()
}

@HiltViewModel
class PasteViewModel @Inject constructor(
    private val parser: WeeklyPlanParser,
    private val repository: StudyRepository
) : ViewModel() {

    private val _state = MutableStateFlow<PasteState>(PasteState.Idle)
    val state: StateFlow<PasteState> = _state.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    fun onInputChange(text: String) {
        _inputText.value = text
        if (_state.value is PasteState.Error) _state.value = PasteState.Idle
    }

    fun parse() {
        val text = _inputText.value.trim()
        if (text.isBlank()) {
            _state.value = PasteState.Error("Please paste your weekly plan first")
            return
        }
        _state.value = PasteState.Parsing
        val result = parser.parse(text)
        _state.value = if (result == null || result.days.isEmpty()) {
            PasteState.Error(
                "Couldn't find any day headings.\n\nMake sure your plan has day names like:\nFriday\n- Task 1"
            )
        } else {
            PasteState.Preview(result)
        }
    }

    fun updateParsedTaskTitle(dayIndex: Int, taskIndex: Int, newTitle: String) {
        val current = (_state.value as? PasteState.Preview) ?: return
        val days = current.parsed.days.toMutableList()
        val day = days[dayIndex]
        val tasks = day.tasks.toMutableList()
        tasks[taskIndex] = newTitle
        days[dayIndex] = day.copy(tasks = tasks)
        _state.value = PasteState.Preview(ParsedWeekPlan(days))
    }

    fun removeTask(dayIndex: Int, taskIndex: Int) {
        val current = (_state.value as? PasteState.Preview) ?: return
        val days = current.parsed.days.toMutableList()
        val day = days[dayIndex]
        val tasks = day.tasks.toMutableList()
        tasks.removeAt(taskIndex)
        days[dayIndex] = day.copy(tasks = tasks)
        _state.value = PasteState.Preview(ParsedWeekPlan(days))
    }

    fun addTaskToDay(dayIndex: Int, taskTitle: String) {
        if (taskTitle.isBlank()) return
        val current = (_state.value as? PasteState.Preview) ?: return
        val days = current.parsed.days.toMutableList()
        val day = days[dayIndex]
        days[dayIndex] = day.copy(tasks = day.tasks + taskTitle.trim())
        _state.value = PasteState.Preview(ParsedWeekPlan(days))
    }

    fun save() {
        val preview = (_state.value as? PasteState.Preview) ?: return
        _state.value = PasteState.Saving
        viewModelScope.launch {
            try {
                repository.saveParsedWeekPlan(preview.parsed)
                _state.value = PasteState.Saved
            } catch (e: Exception) {
                _state.value = PasteState.Error("Failed to save: ${e.message}")
            }
        }
    }

    fun reset() {
        _state.value = PasteState.Idle
        _inputText.value = ""
    }

    fun backToEdit() {
        // Return to input screen; preserve whatever the user typed so they can adjust it
        _state.value = PasteState.Idle
    }
}
