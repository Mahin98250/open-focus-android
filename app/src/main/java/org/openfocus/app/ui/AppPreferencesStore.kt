package org.openfocus.app.ui

import android.content.Context

/**
 * Persists user theme and motion preferences.
 * theme: "system" | "dark" | "light"
 * reducedMotion: true = disable animations in composables
 */
class AppPreferencesStore(private val context: Context) {

    private val prefs = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)

    fun theme(): String = prefs.getString("theme", "system") ?: "system"
    fun setTheme(value: String) = prefs.edit().putString("theme", value).apply()

    fun reducedMotion(): Boolean = prefs.getBoolean("reduced_motion", false)
    fun setReducedMotion(value: Boolean) = prefs.edit().putBoolean("reduced_motion", value).apply()

    fun dailyGoalMinutes(): Int = prefs.getInt("daily_goal_minutes", 120)
    fun setDailyGoalMinutes(value: Int) = prefs.edit().putInt("daily_goal_minutes", value).apply()

    fun clearAll() = prefs.edit().clear().apply()
}
