package org.openfocus.app.focus

import android.content.Context

enum class PomodoroPhase { FOCUS, SHORT_BREAK, LONG_BREAK }

data class PomodoroState(
    val enabled: Boolean,
    val focusMinutes: Int,
    val shortBreakMinutes: Int,
    val longBreakMinutes: Int,
    val sessionsUntilLongBreak: Int,
    val completedRoundsThisCycle: Int,
    val currentPhase: PomodoroPhase
)

/**
 * Tracks Pomodoro cycle state independently of the main timer.
 * The FocusRoomScreen reads this to decide what comes next after each
 * timer completes: short break, long break, or back to focus.
 */
class PomodoroStore(context: Context) {
    private val prefs = context.getSharedPreferences("pomodoro", Context.MODE_PRIVATE)

    fun load(): PomodoroState = PomodoroState(
        enabled = prefs.getBoolean(KEY_ENABLED, false),
        focusMinutes = prefs.getInt(KEY_FOCUS_MINS, 25),
        shortBreakMinutes = prefs.getInt(KEY_SHORT_BREAK_MINS, 5),
        longBreakMinutes = prefs.getInt(KEY_LONG_BREAK_MINS, 15),
        sessionsUntilLongBreak = prefs.getInt(KEY_SESSIONS_UNTIL_LONG, 4),
        completedRoundsThisCycle = prefs.getInt(KEY_COMPLETED_ROUNDS, 0),
        currentPhase = PomodoroPhase.valueOf(
            prefs.getString(KEY_PHASE, PomodoroPhase.FOCUS.name) ?: PomodoroPhase.FOCUS.name
        )
    )

    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        if (!enabled) resetCycle()
    }

    fun configure(focusMins: Int, shortBreakMins: Int, longBreakMins: Int, sessionsUntilLong: Int) {
        prefs.edit()
            .putInt(KEY_FOCUS_MINS, focusMins.coerceIn(1, 90))
            .putInt(KEY_SHORT_BREAK_MINS, shortBreakMins.coerceIn(1, 30))
            .putInt(KEY_LONG_BREAK_MINS, longBreakMins.coerceIn(5, 60))
            .putInt(KEY_SESSIONS_UNTIL_LONG, sessionsUntilLong.coerceIn(2, 8))
            .apply()
    }

    /** Called when a focus round completes. Returns the next phase. */
    fun advanceAfterFocusRound(): PomodoroPhase {
        val state = load()
        val newCompleted = state.completedRoundsThisCycle + 1
        val nextPhase = if (newCompleted >= state.sessionsUntilLongBreak) {
            PomodoroPhase.LONG_BREAK
        } else {
            PomodoroPhase.SHORT_BREAK
        }
        prefs.edit()
            .putInt(KEY_COMPLETED_ROUNDS, if (nextPhase == PomodoroPhase.LONG_BREAK) 0 else newCompleted)
            .putString(KEY_PHASE, nextPhase.name)
            .apply()
        return nextPhase
    }

    /** Called when a break completes. Returns to focus. */
    fun advanceAfterBreak() {
        prefs.edit().putString(KEY_PHASE, PomodoroPhase.FOCUS.name).apply()
    }

    fun resetCycle() {
        prefs.edit()
            .putInt(KEY_COMPLETED_ROUNDS, 0)
            .putString(KEY_PHASE, PomodoroPhase.FOCUS.name)
            .apply()
    }

    fun clearForDataDeletion() {
        prefs.edit().clear().commit()
    }

    companion object {
        private const val KEY_ENABLED = "enabled"
        private const val KEY_FOCUS_MINS = "focus_mins"
        private const val KEY_SHORT_BREAK_MINS = "short_break_mins"
        private const val KEY_LONG_BREAK_MINS = "long_break_mins"
        private const val KEY_SESSIONS_UNTIL_LONG = "sessions_until_long"
        private const val KEY_COMPLETED_ROUNDS = "completed_rounds"
        private const val KEY_PHASE = "current_phase"
    }
}
