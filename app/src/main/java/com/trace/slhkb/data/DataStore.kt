package com.trace.slhkb.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "trace_prefs")

class AppDataStore(private val context: Context) {
    
    private val gson = Gson()
    
    companion object {
        val ACCESS_KEY = stringPreferencesKey("access_key")
        val CONTENT_PATH = stringPreferencesKey("content_path")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val HABITS_DATA = stringPreferencesKey("habits_data")
    }
    
    val accessKey: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[ACCESS_KEY]
    }
    
    val contentPath: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[CONTENT_PATH]
    }
    
    val darkMode: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[DARK_MODE] ?: false
    }
    
    val habits: Flow<List<Habit>> = context.dataStore.data.map { preferences ->
        val json = preferences[HABITS_DATA]
        if (json.isNullOrEmpty()) {
            emptyList()
        } else {
            try {
                val type = object : TypeToken<List<Habit>>() {}.type
                gson.fromJson(json, type)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
    
    suspend fun getAccessKey(): String? {
        return context.dataStore.data.first()[ACCESS_KEY]
    }
    
    suspend fun getContentPath(): String? {
        return context.dataStore.data.first()[CONTENT_PATH]
    }
    
    suspend fun saveAccessData(key: String, path: String) {
        context.dataStore.edit { preferences ->
            preferences[ACCESS_KEY] = key
            preferences[CONTENT_PATH] = path
        }
    }
    
    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE] = enabled
        }
    }
    
    suspend fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        context.dataStore.edit { preferences ->
            preferences[HABITS_DATA] = json
        }
    }
    
    suspend fun addHabit(habit: Habit) {
        val currentHabits = context.dataStore.data.first()[HABITS_DATA]?.let {
            try {
                val type = object : TypeToken<List<Habit>>() {}.type
                gson.fromJson<List<Habit>>(it, type)
            } catch (e: Exception) {
                emptyList()
            }
        } ?: emptyList()
        
        saveHabits(currentHabits + habit)
    }
    
    suspend fun toggleHabitCompletion(habitId: String, date: String) {
        val currentHabits = context.dataStore.data.first()[HABITS_DATA]?.let {
            try {
                val type = object : TypeToken<List<Habit>>() {}.type
                gson.fromJson<List<Habit>>(it, type)
            } catch (e: Exception) {
                emptyList()
            }
        } ?: emptyList()
        
        val updatedHabits = currentHabits.map { habit ->
            if (habit.id == habitId) {
                val newCompletedDates = if (habit.completedDates.contains(date)) {
                    habit.completedDates - date
                } else {
                    habit.completedDates + date
                }
                habit.copy(completedDates = newCompletedDates)
            } else {
                habit
            }
        }
        
        saveHabits(updatedHabits)
    }
    
    suspend fun deleteHabit(habitId: String) {
        val currentHabits = context.dataStore.data.first()[HABITS_DATA]?.let {
            try {
                val type = object : TypeToken<List<Habit>>() {}.type
                gson.fromJson<List<Habit>>(it, type)
            } catch (e: Exception) {
                emptyList()
            }
        } ?: emptyList()
        
        saveHabits(currentHabits.filter { it.id != habitId })
    }
    
    suspend fun clearAllData() {
        context.dataStore.edit { preferences ->
            preferences.remove(HABITS_DATA)
        }
    }
}


