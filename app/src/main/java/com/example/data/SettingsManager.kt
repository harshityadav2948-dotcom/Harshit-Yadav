package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsManager(private val context: Context) {
    companion object {
        val SCHEDULE_KEY = stringPreferencesKey("revision_schedule")
    }

    val scheduleFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SCHEDULE_KEY] ?: "1, 3, 7, 14"
    }

    suspend fun saveSchedule(schedule: String) {
        context.dataStore.edit { preferences ->
            preferences[SCHEDULE_KEY] = schedule
        }
    }
}
