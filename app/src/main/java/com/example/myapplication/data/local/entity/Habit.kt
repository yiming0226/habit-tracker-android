package com.example.myapplication.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication.data.model.Category

@Entity(tableName = "habit")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** 分类 key（见 [Category]），如 "studying"；emoji 由 App 映射，颜色全 App 统一。 */
    val category: String = Category.DEFAULT.key,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    /** 后端主键；本地新建但还没同步到后端时为 null。 */
    val serverId: String? = null
)
