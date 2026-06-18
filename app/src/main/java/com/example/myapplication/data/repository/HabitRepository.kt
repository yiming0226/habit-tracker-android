package com.example.myapplication.data.repository

import android.util.Log
import com.example.myapplication.data.local.CheckInDao
import com.example.myapplication.data.local.HabitDao
import com.example.myapplication.data.local.entity.CheckIn
import com.example.myapplication.data.local.entity.Habit
import com.example.myapplication.data.model.HabitWithStats
import com.example.myapplication.data.remote.HabitApi
import com.example.myapplication.data.remote.RemoteConfig
import com.example.myapplication.data.remote.dto.toDto
import com.example.myapplication.data.remote.dto.toEntity
import com.example.myapplication.util.DateUtils
import com.example.myapplication.util.StreakCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 习惯数据仓库（离线优先）。
 * - 读取：永远以本地 Room 为准（UI 立刻有数据）。
 * - 写入：先写本地，再 best-effort 推送到远程后端。
 * - refresh()：从远程拉取并合并进本地。
 * 远程开关见 [RemoteConfig]，关闭时所有网络调用都会跳过。
 *
 * [externalScope] 是 App 级作用域：远程推送在这里「即发即忘」，
 * 既不阻塞写入返回（避免 UI 卡顿），也不会随某个页面的 ViewModel 销毁而被取消。
 */
class HabitRepository(
    private val habitDao: HabitDao,
    private val checkInDao: CheckInDao,
    private val api: HabitApi,
    private val externalScope: CoroutineScope
) {

    fun observeHabitsWithStats(): Flow<List<HabitWithStats>> =
        combine(habitDao.observeHabits(), checkInDao.observeAll()) { habits, checkIns ->
            val today = DateUtils.todayEpochDay()
            val daysByHabit = checkIns.groupBy { it.habitId }
            habits.map { habit ->
                val days = daysByHabit[habit.id]?.map { it.epochDay } ?: emptyList()
                HabitWithStats(
                    habit = habit,
                    checkedToday = days.contains(today),
                    currentStreak = StreakCalculator.currentStreak(days, today),
                    longestStreak = StreakCalculator.longestStreak(days),
                    totalCheckIns = days.size
                )
            }
        }.flowOn(Dispatchers.Default)

    fun observeHabitWithStats(habitId: Long): Flow<HabitWithStats?> =
        combine(
            habitDao.observeHabit(habitId),
            checkInDao.observeForHabit(habitId)
        ) { habit, checkIns ->
            if (habit == null) return@combine null
            val days = checkIns.map { it.epochDay }
            HabitWithStats(
                habit = habit,
                checkedToday = days.contains(DateUtils.todayEpochDay()),
                currentStreak = StreakCalculator.currentStreak(days),
                longestStreak = StreakCalculator.longestStreak(days),
                totalCheckIns = days.size
            )
        }.flowOn(Dispatchers.Default)

    fun observeCheckedDays(habitId: Long): Flow<Set<Long>> =
        checkInDao.observeForHabit(habitId)
            .map { list -> list.map { it.epochDay }.toHashSet() }
            .flowOn(Dispatchers.Default)

    suspend fun getHabit(id: Long): Habit? = withContext(Dispatchers.IO) {
        habitDao.getHabit(id)
    }

    suspend fun upsertHabit(habit: Habit): Long = withContext(Dispatchers.IO) {
        val localId = if (habit.id == 0L) {
            habitDao.insert(habit)
        } else {
            habitDao.update(habit)
            habit.id
        }
        // 远程推送即发即忘，本地写完立刻返回，UI 不必等网络。
        externalScope.launch { pushUpsert(localId) }
        localId
    }

    suspend fun deleteHabit(id: Long) = withContext(Dispatchers.IO) {
        val serverId = habitDao.getHabit(id)?.serverId
        habitDao.deleteById(id)
        if (RemoteConfig.ENABLED && serverId != null) {
            externalScope.launch {
                runCatching { api.deleteHabit(serverId) }
                    .onFailure { Log.w(TAG, "deleteHabit remote failed", it) }
            }
        }
    }

    /** 切换某天打卡状态：已打则取消，未打则补上。 */
    suspend fun toggleCheck(habitId: Long, epochDay: Long = DateUtils.todayEpochDay()) =
        withContext(Dispatchers.IO) {
            val checked = checkInDao.countForDay(habitId, epochDay) > 0
            if (checked) {
                checkInDao.deleteDay(habitId, epochDay)
            } else {
                checkInDao.insert(CheckIn(habitId = habitId, epochDay = epochDay))
            }
            externalScope.launch { pushCheck(habitId, epochDay, nowChecked = !checked) }
        }

    /** 从远程后端拉取并合并进本地（best-effort）：新增/更新，并删掉远端已不存在的。 */
    suspend fun refresh() = withContext(Dispatchers.IO) {
        if (!RemoteConfig.ENABLED) return@withContext
        runCatching {
            val remoteIds = HashSet<String>()
            api.listHabits().forEach { dto ->
                val serverId = dto.id ?: return@forEach
                remoteIds.add(serverId)
                val existing = habitDao.getByServerId(serverId)
                val localId = if (existing == null) {
                    habitDao.insert(dto.toEntity())
                } else {
                    habitDao.update(
                        existing.copy(
                            name = dto.name,
                            category = dto.category,
                            note = dto.note
                        )
                    )
                    existing.id
                }
                reconcileCheckIns(localId, dto.checkedDays)
            }
            // 远端已删除：把「已同步过(serverId 非空)但这次没返回」的本地习惯删掉。
            // serverId 为 null 的是本地新建、还没推送成功的，保留不动。
            // 删习惯会通过外键 CASCADE 连带清掉它的打卡记录。
            habitDao.getAll()
                .filter { it.serverId != null && it.serverId !in remoteIds }
                .forEach { habitDao.deleteById(it.id) }
        }.onFailure { Log.w(TAG, "refresh failed", it) }
    }

    private suspend fun pushUpsert(localId: Long) {
        if (!RemoteConfig.ENABLED) return
        runCatching {
            val habit = habitDao.getHabit(localId) ?: return
            val days = checkInDao.getDaysForHabit(localId)
            val serverId = habit.serverId
            if (serverId == null) {
                val created = api.createHabit(habit.toDto(days))
                created.id?.let { habitDao.update(habit.copy(serverId = it)) }
            } else {
                api.updateHabit(serverId, habit.toDto(days))
            }
        }.onFailure { Log.w(TAG, "pushUpsert failed", it) }
    }

    private suspend fun pushCheck(habitId: Long, epochDay: Long, nowChecked: Boolean) {
        if (!RemoteConfig.ENABLED) return
        runCatching {
            val serverId = habitDao.getHabit(habitId)?.serverId ?: return
            if (nowChecked) api.addCheckIn(serverId, epochDay)
            else api.removeCheckIn(serverId, epochDay)
        }.onFailure { Log.w(TAG, "pushCheck failed", it) }
    }

    private suspend fun reconcileCheckIns(localId: Long, remoteDays: List<Long>) {
        val remote = remoteDays.toHashSet()
        val local = checkInDao.getDaysForHabit(localId).toHashSet()
        (remote - local).forEach { checkInDao.insert(CheckIn(habitId = localId, epochDay = it)) }
        (local - remote).forEach { checkInDao.deleteDay(localId, it) }
    }

    companion object {
        private const val TAG = "HabitRepository"
    }
}
