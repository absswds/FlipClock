package com.binbi.flipclock.timers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.binbi.flipclock.FlipClockApplication

/** Due alarms, the buttons on the notifications, and restarts of the device. */
class TimerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = FlipClockApplication.from(context)
        val timers = app.timers
        when (intent.action) {
            TIMER_DUE, FOCUS_DUE -> Unit
            TIMER_TOGGLE -> timers.toggleTimer()
            TIMER_ADD_MINUTE -> timers.addTimerMinute()
            TIMER_RESTART -> timers.restartTimer()
            TIMER_RESET -> timers.resetTimer()
            FOCUS_TOGGLE -> timers.togglePomodoro()
            FOCUS_SKIP -> timers.skipPomodoro()
            STOPWATCH_TOGGLE -> timers.toggleStopwatch()
            STOPWATCH_LAP -> timers.lapStopwatch()
            // A restart clears all alarms.
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                app.notifier.onChanged(timers.state.value)
                app.doNotDisturb.followAfterRestart(timers.state.value)
            }
        }
        timers.tick()
    }

    companion object {
        const val TIMER_DUE = "com.binbi.flipclock.TIMER_DUE"
        const val FOCUS_DUE = "com.binbi.flipclock.FOCUS_DUE"
        const val TIMER_TOGGLE = "com.binbi.flipclock.TIMER_TOGGLE"
        const val TIMER_ADD_MINUTE = "com.binbi.flipclock.TIMER_ADD_MINUTE"
        const val TIMER_RESTART = "com.binbi.flipclock.TIMER_RESTART"
        const val TIMER_RESET = "com.binbi.flipclock.TIMER_RESET"
        const val FOCUS_TOGGLE = "com.binbi.flipclock.FOCUS_TOGGLE"
        const val FOCUS_SKIP = "com.binbi.flipclock.FOCUS_SKIP"
        const val STOPWATCH_TOGGLE = "com.binbi.flipclock.STOPWATCH_TOGGLE"
        const val STOPWATCH_LAP = "com.binbi.flipclock.STOPWATCH_LAP"
    }
}
