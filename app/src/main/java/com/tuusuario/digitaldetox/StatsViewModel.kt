package com.tuusuario.digitaldetox

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StatsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StatsRepository(application)

    val stats: StateFlow<AppStats> = repository.statsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppStats(0, 0, 0f, listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f), emptySet())
    )

    fun unlockAchievement(id: String) {
        viewModelScope.launch {
            repository.unlockAchievement(id)
        }
    }
}
