package com.tuusuario.digitaldetox

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SettingsRepository(application)

    val settings: StateFlow<AppSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppSettings(75, true, false, false, 23, 0)
    )

    fun updateSoundLevel(level: Int) {
        viewModelScope.launch {
            repository.updateSoundLevel(level)
        }
    }

    fun toggleDarkMode(isDark: Boolean) {
        viewModelScope.launch {
            repository.updateDarkMode(isDark)
        }
    }

    fun toggleStrictMode(isStrict: Boolean) {
        viewModelScope.launch {
            repository.updateStrictMode(isStrict)
        }
    }

    fun toggleNightReminder(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateNightReminder(enabled)
            if (enabled) {
                ReminderWorker.schedule(getApplication(), settings.value.reminderHour, settings.value.reminderMinute)
            } else {
                ReminderWorker.cancel(getApplication())
            }
        }
    }

    fun updateReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.updateReminderTime(hour, minute)
            if (settings.value.isNightReminderEnabled) {
                ReminderWorker.schedule(getApplication(), hour, minute)
            }
        }
    }
}
