package com.example.myapplication.util

import java.time.LocalDate

/**
 * 连续打卡天数计算（纯函数，方便单测）。
 * epochDays 是 LocalDate.toEpochDay() 的集合。
 */
object StreakCalculator {

    /**
     * 当前连续天数：从今天（或昨天）往回数连续打卡的天数。
     * 允许"今天还没打但昨天打了"时仍把昨天算作连续的起点。
     */
    fun currentStreak(
        epochDays: Collection<Long>,
        today: Long = LocalDate.now().toEpochDay()
    ): Int {
        if (epochDays.isEmpty()) return 0
        val set = epochDays.toHashSet()
        var anchor = when {
            set.contains(today) -> today
            set.contains(today - 1) -> today - 1
            else -> return 0
        }
        var streak = 0
        while (set.contains(anchor)) {
            streak++
            anchor--
        }
        return streak
    }

    /** 历史最长连续天数。 */
    fun longestStreak(epochDays: Collection<Long>): Int {
        if (epochDays.isEmpty()) return 0
        val sorted = epochDays.toSortedSet()
        var longest = 1
        var run = 1
        var prev: Long? = null
        for (day in sorted) {
            prev?.let { if (day == it + 1) run++ else run = 1 }
            longest = maxOf(longest, run)
            prev = day
        }
        return longest
    }
}
