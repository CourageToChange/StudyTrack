package com.studytrack.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.app.data.datastore.AppSettings
import com.studytrack.app.data.datastore.SettingsDataStore
import com.studytrack.app.data.repository.StudyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val repository: StudyRepository
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsDataStore.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    private val _clearDataDone = MutableStateFlow(false)
    val clearDataDone: StateFlow<Boolean> = _clearDataDone.asStateFlow()

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setNotificationsEnabled(enabled)
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsDataStore.setReminderTime(hour, minute)
        }
    }

    fun setWeeklyReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setWeeklyReminderEnabled(enabled)
        }
    }

    fun setDarkModeOption(option: Int) {
        viewModelScope.launch {
            settingsDataStore.setDarkModeOption(option)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _clearDataDone.value = true
        }
    }

    fun acknowledgedClear() {
        _clearDataDone.value = false
    }
}
