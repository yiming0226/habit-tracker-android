package com.example.myapplication.util

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {

    private val MONTH_DAY: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MM-dd", Locale.getDefault())

    private val WEEK_DAYS = arrayOf("星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日")

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun format(epochDay: Long): String =
        LocalDate.ofEpochDay(epochDay).format(MONTH_DAY)

    /** 最近 n 天（含今天），从早到晚返回 epochDay 列表。 */
    fun lastNDays(n: Int, today: Long = todayEpochDay()): List<Long> =
        (today - (n - 1)..today).toList()

    /** 例：10月24日 · 星期四 */
    fun todayPretty(): String {
        val d = LocalDate.now()
        val week = WEEK_DAYS[d.dayOfWeek.value - 1]
        return "${d.monthValue}月${d.dayOfMonth}日 · $week"
    }

    /** 按时段问候。 */
    fun greeting(): String = when (LocalTime.now().hour) {
        in 5..10 -> "早安"
        in 11..13 -> "午安"
        in 14..18 -> "下午好"
        else -> "晚安"
    }
}
