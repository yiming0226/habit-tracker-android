package com.example.myapplication.ui.home

import com.example.myapplication.data.model.HabitWithStats

/**
 * 首页列表条目，封闭类用于多 ViewType。
 * Header 是今日汇总卡片，HabitRow 是单个习惯。
 */
sealed class HomeListItem {

    abstract val itemId: String

    data class Header(
        val doneToday: Int,
        val totalHabits: Int
    ) : HomeListItem() {
        override val itemId: String = "header"
    }

    data class HabitRow(
        val data: HabitWithStats
    ) : HomeListItem() {
        override val itemId: String = "habit-${data.habit.id}"
    }
}
