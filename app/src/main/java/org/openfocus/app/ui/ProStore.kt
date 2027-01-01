package org.openfocus.app.ui

import android.content.Context

/** Compatibility for earlier screens. Open Focus has no billing or subscription state. */
@Suppress("UNUSED_PARAMETER")
class ProStore(context: Context) {
    fun isPro() = true
    fun isTestUnlock() = false
    fun grantPro() = Unit
    fun grantProForTesting() = Unit
    fun revokePro() = Unit

    companion object {
        val PRO_FEATURES = emptyList<String>()
        val FREE_FEATURES = listOf(
            "focus_timer", "stopwatch", "app_blocking", "screen_time_insights", "basic_themes",
            "planner", "schedules", "youtube_study_mode", "pomodoro", "strict_mode", "premium_themes",
            "focus_sounds", "exam_countdown", "reels_blocking", "advanced_analytics", "focus_groups_leaderboard"
        )
    }
}
