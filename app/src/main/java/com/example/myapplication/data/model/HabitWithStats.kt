package com.example.myapplication.data.model

import com.example.myapplication.data.local.entity.Habit

/** 习惯 + 计算出来的统计信息，供 UI 直接展示。 */
data class HabitWithStats(
    val habit: Habit,
    val checkedToday: Boolean,
    val currentStreak: Int,
    val longestStreak: Int,
    val totalCheckIns: Int
)
