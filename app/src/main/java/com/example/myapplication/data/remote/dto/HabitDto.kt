package com.example.myapplication.data.remote.dto

import com.example.myapplication.data.local.entity.Habit
import com.example.myapplication.data.model.Category
import com.google.gson.annotations.SerializedName

/**
 * 后端的习惯数据传输对象。
 * id 是后端分配的字符串主键；category 是分类 key；checkedDays 是该习惯已打卡的 epochDay 列表。
 */
data class HabitDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String,
    @SerializedName("category") val category: String = Category.DEFAULT.key,
    @SerializedName("note") val note: String = "",
    @SerializedName("checkedDays") val checkedDays: List<Long> = emptyList()
)

/** 本地实体 -> DTO（上传用）。 */
fun Habit.toDto(checkedDays: List<Long> = emptyList()): HabitDto = HabitDto(
    id = serverId,
    name = name,
    category = category,
    note = note,
    checkedDays = checkedDays
)

/** DTO -> 本地实体（拉取用）。localId 用于复用已有本地行。 */
fun HabitDto.toEntity(localId: Long = 0L): Habit = Habit(
    id = localId,
    name = name,
    category = category,
    note = note,
    serverId = id
)
