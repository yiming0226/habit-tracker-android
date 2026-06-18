package com.example.myapplication.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.entity.Habit
import com.example.myapplication.data.repository.HabitRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class EditEvent {
    data class Saved(val habitId: Long, val isNew: Boolean) : EditEvent()
    data object EmptyName : EditEvent()
}

class EditHabitViewModel(
    private val repository: HabitRepository,
    private val habitId: Long
) : ViewModel() {

    val isEditing: Boolean = habitId != 0L

    private val _existing = MutableStateFlow<Habit?>(null)
    val existing: StateFlow<Habit?> = _existing.asStateFlow()

    private val _events = MutableSharedFlow<EditEvent>()
    val events: SharedFlow<EditEvent> = _events.asSharedFlow()

    // 防重入：一次保存进行中时，忽略后续点击，避免连点生成多条习惯。
    private var isSaving = false

    init {
        if (isEditing) {
            viewModelScope.launch { _existing.value = repository.getHabit(habitId) }
        }
    }

    fun save(name: String, category: String, note: String) {
        if (isSaving) return
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            viewModelScope.launch { _events.emit(EditEvent.EmptyName) }
            return
        }
        isSaving = true
        viewModelScope.launch {
            val base = _existing.value
            val isNew = base == null
            val habit = base?.copy(name = trimmed, category = category, note = note.trim())
                ?: Habit(name = trimmed, category = category, note = note.trim())
            val savedId = repository.upsertHabit(habit)
            _events.emit(EditEvent.Saved(savedId, isNew))
        }
    }
}
