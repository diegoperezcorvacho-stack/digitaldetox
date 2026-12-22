package com.tuusuario.digitaldetox

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.statsDataStore: DataStore<Preferences> by preferencesDataStore(name = "stats_preferences")

data class AppStats(
    val totalSessions: Int,
    val bestStreak: Int,
    val totalHours: Float,
    val weeklyHours: List<Float>,
    val unlockedAchievements: Set<String>
)

class StatsRepository(private val context: Context) {

    private object Keys {
        val TOTAL_SESSIONS = intPreferencesKey("total_sessions")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val TOTAL_HOURS = floatPreferencesKey("total_hours")
        val WEEKLY_HOURS = stringPreferencesKey("weekly_hours") // Comma separated: "1.2,5.0,8.0,..."
        val UNLOCKED_ACHIEVEMENTS = stringSetPreferencesKey("unlocked_achievements")
    }

    val statsFlow: Flow<AppStats> = context.statsDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            val weeklyString = prefs[Keys.WEEKLY_HOURS] ?: "0,0,0,0,0,0,0"
            val weeklyList = weeklyString.split(",").map { it.toFloatOrNull() ?: 0f }
            
            AppStats(
                totalSessions = prefs[Keys.TOTAL_SESSIONS] ?: 0,
                bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
                totalHours = prefs[Keys.TOTAL_HOURS] ?: 0f,
                weeklyHours = weeklyList,
                unlockedAchievements = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet()
            )
        }

    suspend fun recordCompletion(hours: Float, streak: Int) {
        context.statsDataStore.edit { prefs ->
            val currentTotal = prefs[Keys.TOTAL_SESSIONS] ?: 0
            prefs[Keys.TOTAL_SESSIONS] = currentTotal + 1
            
            val currentHours = prefs[Keys.TOTAL_HOURS] ?: 0f
            prefs[Keys.TOTAL_HOURS] = currentHours + hours
            
            val currentBest = prefs[Keys.BEST_STREAK] ?: 0
            if (streak > currentBest) {
                prefs[Keys.BEST_STREAK] = streak
            }

            // Update weekly activity based on day of week (0=Mon, ..., 6=Sun)
            val calendar = java.util.Calendar.getInstance()
            // Calendar.DAY_OF_WEEK: Sunday=1, Monday=2...
            val dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK)
            val index = when(dayOfWeek) {
                java.util.Calendar.MONDAY -> 0
                java.util.Calendar.TUESDAY -> 1
                java.util.Calendar.WEDNESDAY -> 2
                java.util.Calendar.THURSDAY -> 3
                java.util.Calendar.FRIDAY -> 4
                java.util.Calendar.SATURDAY -> 5
                java.util.Calendar.SUNDAY -> 6
                else -> 0
            }

            val weeklyString = prefs[Keys.WEEKLY_HOURS] ?: "0,0,0,0,0,0,0"
            val weeklyList = weeklyString.split(",").map { it.toFloatOrNull() ?: 0f }.toMutableList()
            
            // Ensure list has 7 elements
            while (weeklyList.size < 7) weeklyList.add(0f)
            
            weeklyList[index] = (weeklyList[index] + hours).coerceAtMost(24f)
            prefs[Keys.WEEKLY_HOURS] = weeklyList.joinToString(",")
        }
    }

    suspend fun unlockAchievement(id: String) {
        context.statsDataStore.edit { prefs ->
            val current = prefs[Keys.UNLOCKED_ACHIEVEMENTS] ?: emptySet()
            prefs[Keys.UNLOCKED_ACHIEVEMENTS] = current + id
        }
    }
}
