package com.example.myapplication.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.R
import com.example.myapplication.data.datastore.ProfilePreferences
import com.example.myapplication.data.repository.HabitRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileStats(
    val totalHabits: Int = 0,
    val totalCheckIns: Int = 0,
    val bestStreak: Int = 0
)

class ProfileViewModel(
    private val repository: HabitRepository,
    private val preferences: ProfilePreferences
) : ViewModel() {

    val displayName: StateFlow<String> = preferences.displayName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    val reminderEnabled: StateFlow<Boolean> = preferences.reminderEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val stats: StateFlow<ProfileStats> = repository.observeHabitsWithStats()
        .map { habits ->
            ProfileStats(
                totalHabits = habits.size,
                totalCheckIns = habits.sumOf { it.totalCheckIns },
                bestStreak = habits.maxOfOrNull { it.longestStreak } ?: 0
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileStats())

    val badges: StateFlow<List<Badge>> = stats
        .map { buildBadges(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), buildBadges(ProfileStats()))

    private fun buildBadges(s: ProfileStats): List<Badge> = listOf(
        Badge("first", R.drawable.ic_badge_first, "初来乍到", R.string.badge_desc_first, s.totalHabits >= 1),
        Badge("week", R.drawable.ic_badge_week, "7天连胜", R.string.badge_desc_week, s.bestStreak >= 7),
        Badge("fire", R.drawable.ic_badge_fire, "热力四射", R.string.badge_desc_fire, s.bestStreak >= 14),
        Badge("c30", R.drawable.ic_badge_check, "30次签到", R.string.badge_desc_c30, s.totalCheckIns >= 30),
        Badge("master", R.drawable.ic_badge_master, "习惯达人", R.string.badge_desc_master, s.totalHabits >= 5),
        Badge("persist", R.drawable.ic_badge_gem, "坚持到底", R.string.badge_desc_persist, s.bestStreak >= 30),
        Badge("early", R.drawable.ic_badge_peak, "百次先锋", R.string.badge_desc_early, s.totalCheckIns >= 100),
        Badge("king", R.drawable.ic_badge_king, "终极环主", R.string.badge_desc_king, s.totalCheckIns >= 200)
    )

    fun saveName(name: String) {
        viewModelScope.launch { preferences.setDisplayName(name.trim()) }
    }

    fun setReminder(enabled: Boolean) {
        viewModelScope.launch { preferences.setReminderEnabled(enabled) }
    }
}
