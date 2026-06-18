package com.example.myapplication.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.HabitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: HabitRepository) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    /** 仅供「下拉刷新」转圈用；定时静默刷新不会触发它。 */
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    /** 静默刷新：进入页面、前台定时轮询用，不显示下拉转圈。 */
    fun refresh() {
        viewModelScope.launch { repository.refresh() }
    }

    /** 手动下拉刷新：带转圈状态，完成后自动收起。 */
    fun refreshManual() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                repository.refresh()
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    val items: StateFlow<List<HomeListItem>> = repository.observeHabitsWithStats()
        .map { habits ->
            buildList {
                add(
                    HomeListItem.Header(
                        doneToday = habits.count { it.checkedToday },
                        totalHabits = habits.size
                    )
                )
                addAll(habits.map { HomeListItem.HabitRow(it) })
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun toggleCheck(habitId: Long) {
        viewModelScope.launch { repository.toggleCheck(habitId) }
    }
}
