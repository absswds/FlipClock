package com.binbi.flipclock.timers

import com.binbi.flipclock.productivity.PomodoroMode
import com.binbi.flipclock.productivity.PomodoroSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

class TimerCenterTest {

    private var now = 1_000_000L
    private val clock = object : Clock() {
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = this
        override fun instant(): Instant = Instant.ofEpochMilli(now)
    }
    private val storage = object : TimerStorage {
        var saved: SavedTimers? = null
        override fun load() = saved
        override fun save(timers: SavedTimers) {
            saved = timers
        }
    }
    private val finished = mutableListOf<TimerKind>()
    private val effects = object : TimerEffects {
        override fun onChanged(timers: SavedTimers) = Unit
        override fun onFinished(kind: TimerKind, timers: SavedTimers) {
            finished += kind
        }
    }

    private fun center() = TimerCenter(storage, effects, clock)

    @Test
    fun timerFinishesInANewProcess() {
        center().startTimer(MINUTE)
        now += 20_000L

        val afterRestart = center()
        afterRestart.tick()
        assertEquals(40_000L, afterRestart.state.value.timer.remainingMillis)
        assertTrue(finished.isEmpty())

        now += 40_000L
        afterRestart.tick()
        afterRestart.tick()
        assertTrue(afterRestart.state.value.timer.isComplete)
        assertEquals(listOf(TimerKind.TIMER), finished)
    }

    @Test
    fun dueTimeDoesNotMoveWhileTicking() {
        val center = center()
        center.startTimer(MINUTE)
        now += 12_345L
        center.tick()

        assertEquals(1_000_000L + MINUTE, center.state.value.timer.dueAtMillis)
    }

    @Test
    fun pausingATimerThatJustEndedStillAnnouncesIt() {
        val center = center()
        center.startTimer(MINUTE)
        now += MINUTE

        center.pauseTimer()

        assertTrue(center.state.value.timer.isComplete)
        assertEquals(listOf(TimerKind.TIMER), finished)
    }

    @Test
    fun anExtraMinuteDoesNotChangeWhatResetGoesBackTo() {
        val center = center()
        center.startTimer(MINUTE)
        center.addTimerMinute()
        assertEquals(2 * MINUTE, center.state.value.timer.remainingMillis)

        center.resetTimer()
        assertEquals(MINUTE, center.state.value.timer.remainingMillis)
    }

    @Test
    fun anExtraMinuteRevivesAFinishedTimer() {
        val center = center()
        center.startTimer(5 * MINUTE)
        now += 6 * MINUTE
        center.tick()

        center.addTimerMinute()

        assertTrue(center.state.value.timer.isRunning)
        assertEquals(MINUTE, center.state.value.timer.remainingMillis)
    }

    @Test
    fun finishingFocusMovesOnToABreakAndWaits() {
        val center = center()
        center.togglePomodoro()
        now += 25 * MINUTE

        // A tap on pause that comes a moment too late.
        center.togglePomodoro()

        val pomodoro = center.state.value.pomodoro
        assertEquals(PomodoroMode.SHORT_BREAK, pomodoro.mode)
        assertFalse(pomodoro.timer.isRunning)
        assertTrue(pomodoro.showCompletionAlert)
        assertEquals(listOf(TimerKind.FOCUS), finished)
    }

    @Test
    fun onlyARunningFocusSessionIsFocusing() {
        val center = center()
        assertFalse(center.state.value.isFocusing)
        center.togglePomodoro()
        assertTrue(center.state.value.isFocusing)
        center.togglePomodoro()
        assertFalse("paused", center.state.value.isFocusing)

        center.togglePomodoro()
        now += PomodoroSettings().focusMinutes * MINUTE
        center.tick()
        center.togglePomodoro()
        assertTrue(center.state.value.pomodoro.timer.isRunning)
        assertFalse("on a break", center.state.value.isFocusing)
    }

    @Test
    fun skippingIsSilent() {
        val center = center()
        center.skipPomodoro()

        assertEquals(PomodoroMode.SHORT_BREAK, center.state.value.pomodoro.mode)
        assertFalse(center.state.value.pomodoro.showCompletionAlert)
        assertTrue(finished.isEmpty())
    }

    @Test
    fun changingTheFocusLengthKeepsFinishedSessionsAndLeavesARunningOneAlone() {
        val center = center()
        center.skipPomodoro()
        center.skipPomodoro()
        center.setPomodoroSettings(PomodoroSettings(focusMinutes = 45))
        assertEquals(1, center.state.value.pomodoro.completedFocusSessions)
        assertEquals(45 * MINUTE, center.state.value.pomodoro.timer.remainingMillis)

        center.togglePomodoro()
        center.setPomodoroSettings(PomodoroSettings(focusMinutes = 5))
        assertEquals(45 * MINUTE, center.state.value.pomodoro.timer.remainingMillis)
    }

    @Test
    fun stopwatchKeepsRunningInANewProcess() {
        center().toggleStopwatch()
        now += 90_000L

        val afterRestart = center()
        afterRestart.lapStopwatch()

        assertEquals(listOf(90_000L), afterRestart.state.value.stopwatch.lapsMillis)
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}
