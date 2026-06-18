package com.example.myapplication.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 一条打卡记录：某个习惯在某一天打了卡。
 * epochDay = LocalDate.toEpochDay()，按天去重（同一天同一习惯只允许一条）。
 */
@Entity(
    tableName = "check_in",
    indices = [Index(value = ["habitId", "epochDay"], unique = true), Index("habitId")],
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CheckIn(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val epochDay: Long,
    val createdAt: Long = System.currentTimeMillis()
)
