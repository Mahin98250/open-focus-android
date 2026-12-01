package org.openfocus.app.ui

import android.content.Context

/**
 * Tracks pro subscription state locally.
 * In production this would verify a purchase token with Google Play Billing.
 * Free features: focus timer, stopwatch, app blocking, screen-time insights, basic themes.
 * Pro features: Pomodoro, Strict Mode, premium themes, focus sounds, exam countdown,
 *               reels/shorts blocking, uninstall prevention, split-screen block,
 *               advanced analytics, focus groups leaderboard, website filtering.
 */
class ProStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("pro_state", Context.MODE_PRIVATE)

    fun isPro(): Boolean = prefs.getBoolean("is_pro", false)

    /** Call after a successful Google Play purchase verification. */
    fun grantPro() = prefs.edit().putBoolean("is_pro", true).apply()

    /** For testing: unlock all pro features without payment. */
    fun grantProForTesting() = prefs.edit().putBoolean("is_pro", true)
        .putBoolean("is_test_unlock", true).apply()

    fun revokePro() = prefs.edit().putBoolean("is_pro", false).apply()

    fun isTestUnlock(): Boolean = prefs.getBoolean("is_test_unlock", false)

    companion object {
        /** All features that require Pro. */
        val PRO_FEATURES = listOf(
            "pomodoro",
            "strict_mode",
            "premium_themes",
            "focus_sounds",
            "exam_countdown",
            "reels_blocking",
            "uninstall_prevention",
            "split_screen_block",
            "advanced_analytics",
            "focus_groups_leaderboard",
            "website_filtering",
        )

        val FREE_FEATURES = listOf(
            "focus_timer",
            "stopwatch",
            "app_blocking",
            "screen_time_insights",
            "basic_themes",
            "planner",
            "schedules",
            "youtube_study_mode",
        )
    }
}
