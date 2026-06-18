package com.example.myapplication.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.local.entity.CheckIn
import kotlinx.coroutines.flow.Flow

@Dao
interface CheckInDao {

    @Query("SELECT * FROM check_in")
    fun observeAll(): Flow<List<CheckIn>>

    @Query("SELECT * FROM check_in WHERE habitId = :habitId ORDER BY epochDay DESC")
    fun observeForHabit(habitId: Long): Flow<List<CheckIn>>

    @Query("SELECT epochDay FROM check_in WHERE habitId = :habitId")
    suspend fun getDaysForHabit(habitId: Long): List<Long>

    @Query("SELECT COUNT(*) FROM check_in WHERE habitId = :habitId AND epochDay = :epochDay")
    suspend fun countForDay(habitId: Long, epochDay: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(checkIn: CheckIn)

    @Query("DELETE FROM check_in WHERE habitId = :habitId AND epochDay = :epochDay")
    suspend fun deleteDay(habitId: Long, epochDay: Long)
}
