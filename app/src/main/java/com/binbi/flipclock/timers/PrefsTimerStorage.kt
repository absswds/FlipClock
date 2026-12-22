package com.binbi.flipclock.timers

import android.content.Context
import android.content.SharedPreferences
import com.binbi.flipclock.productivity.PomodoroMode
import com.binbi.flipclock.productivity.PomodoroSettings
import com.binbi.flipclock.productivity.PomodoroState
import com.binbi.flipclock.productivity.StopwatchState
import com.binbi.flipclock.productivity.TimerState

/** SharedPreferences rather than DataStore: alarms and notification buttons need the state at once. */
class PrefsTimerStorage(context: Context) : TimerStorage {

    private val prefs = context.getSharedPreferences("timers", Context.MODE_PRIVATE)

    override fun load(): SavedTimers? {
        if (!prefs.contains("timer_duration")) return null
        val mode = PomodoroMode.entries.firstOrNull { it.name == prefs.getString("focus_mode", null) }
        return SavedTimers(
            timer = prefs.timer("timer"),
            timerDefaultMillis = prefs.getLong("timer_default", 5 * 60_000L),
            pomodoro = PomodoroState(
                mode = mode ?: PomodoroMode.FOCUS,
                completedFocusSessions = prefs.getInt("focus_sessions", 0),
                timer = prefs.timer("focus"),
                showCompletionAlert = prefs.getBoolean("focus_alert", false),
            ),
            pomodoroSettings = PomodoroSettings(
                focusMinutes = prefs.getInt("focus_minutes", 25),
                shortBreakMinutes = prefs.getInt("short_break_minutes", 5),
                longBreakMinutes = prefs.getInt("long_break_minutes", 15),
            ),
            stopwatch = StopwatchState(
                elapsedMillis = prefs.getLong("stopwatch_elapsed", 0L),
                isRunning = prefs.contains("stopwatch_started_at"),
                startedAtMillis = prefs.longOrNull("stopwatch_started_at"),
                lapsMillis = prefs.getString("stopwatch_laps", "").orEmpty().split(",").mapNotNull(String::toLongOrNull),
            ),
        )
    }

    override fun save(timers: SavedTimers) {
        prefs.edit().apply {
            putTimer("timer", timers.timer)
            putLong("timer_default", timers.timerDefaultMillis)
            putString("focus_mode", timers.pomodoro.mode.name)
            putInt("focus_sessions", timers.pomodoro.completedFocusSessions)
            putTimer("focus", timers.pomodoro.timer)
            putBoolean("focus_alert", timers.pomodoro.showCompletionAlert)
            putInt("focus_minutes", timers.pomodoroSettings.focusMinutes)
            putInt("short_break_minutes", timers.pomodoroSettings.shortBreakMinutes)
            putInt("long_break_minutes", timers.pomodoroSettings.longBreakMinutes)
            putLong("stopwatch_elapsed", timers.stopwatch.elapsedMillis)
            putLongOrRemove("stopwatch_started_at", timers.stopwatch.startedAtMillis.takeIf { timers.stopwatch.isRunning })
            putString("stopwatch_laps", timers.stopwatch.lapsMillis.joinToString(","))
        }.apply()
    }

    private fun SharedPreferences.timer(key: String) = TimerState(
        durationMillis = getLong("${key}_duration", 1_000L).coerceAtLeast(1_000L),
        remainingMillis = getLong("${key}_remaining", 0L),
        isRunning = contains("${key}_started_at"),
        startedAtMillis = longOrNull("${key}_started_at"),
        isComplete = getBoolean("${key}_complete", false),
    )

    private fun SharedPreferences.Editor.putTimer(key: String, timer: TimerState) {
        putLong("${key}_duration", timer.durationMillis)
        putLong("${key}_remaining", timer.remainingMillis)
        putLongOrRemove("${key}_started_at", timer.startedAtMillis.takeIf { timer.isRunning })
        putBoolean("${key}_complete", timer.isComplete)
    }

    private fun SharedPreferences.longOrNull(key: String): Long? = if (contains(key)) getLong(key, 0L) else null

    private fun SharedPreferences.Editor.putLongOrRemove(key: String, value: Long?) {
        if (value == null) remove(key) else putLong(key, value)
    }
}
