package com.example.myapplication.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "profile_prefs")

/** 个人资料 / 偏好持久化，用 DataStore（替代 SharedPreferences）。 */
class ProfilePreferences(private val context: Context) {

    private val keyDisplayName = stringPreferencesKey("display_name")
    private val keyReminder = booleanPreferencesKey("reminder_enabled")

    val displayName: Flow<String> = context.dataStore.data
        .map { it[keyDisplayName] ?: "" }

    val reminderEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[keyReminder] ?: false }

    suspend fun setDisplayName(value: String) {
        context.dataStore.edit { it[keyDisplayName] = value }
    }

    suspend fun setReminderEnabled(value: Boolean) {
        context.dataStore.edit { it[keyReminder] = value }
    }
}
