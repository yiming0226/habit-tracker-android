package com.example.myapplication.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.HabitWithStats
import com.example.myapplication.data.repository.HabitRepository
import com.example.myapplication.util.DateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HabitDetailViewModel(
    private val repository: HabitRepository,
    private val habitId: Long
) : ViewModel() {

    val habit: StateFlow<HabitWithStats?> =
        repository.observeHabitWithStats(habitId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val days: StateFlow<List<DayCell>> =
        repository.observeCheckedDays(habitId)
            .map { checked ->
                DateUtils.lastNDays(RECENT_DAYS).map { day ->
                    DayCell(epochDay = day, checked = checked.contains(day))
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun toggleToday() {
        viewModelScope.launch { repository.toggleCheck(habitId) }
    }

    fun delete() {
        viewModelScope.launch { repository.deleteHabit(habitId) }
    }

    companion object {
        private const val RECENT_DAYS = 30
    }
}
