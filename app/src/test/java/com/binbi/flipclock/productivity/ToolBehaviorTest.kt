package com.binbi.flipclock.productivity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolBehaviorTest {

    @Test
    fun rulerSnapsToStepsAndNeverReachesZero() {
        assertEquals(25, rulerValueAt(25 / 60f, step = 1, min = 1))
        assertEquals(25, rulerValueAt(26 / 60f, step = 5, min = 5))
        assertEquals(1, rulerValueAt(-0.2f, step = 1, min = 1))
        assertEquals(5, rulerValueAt(0f, step = 5, min = 5))
        assertEquals(60, rulerValueAt(1.3f, step = 5, min = 5))
    }

    @Test
    fun changingTheFocusLengthKeepsFinishedSessions() {
        val state = PomodoroUiState(PomodoroState(completedFocusSessions = 2))

        val next = state.withSettings(PomodoroSettings(focusMinutes = 45))

        assertEquals(2, next.state.completedFocusSessions)
        assertEquals(45 * 60_000L, next.state.timer.remainingMillis)
    }

    @Test
    fun changingTheFocusLengthLeavesARunningSessionAlone() {
        val timer = TimerState(durationMillis = 25 * 60_000L, remainingMillis = 60_000L, isRunning = true, startedAtMillis = 0L)

        val next = PomodoroUiState(PomodoroState(timer = timer)).withSettings(PomodoroSettings(focusMinutes = 45))

        assertEquals(timer, next.state.timer)
        assertTrue(next.settings.focusMinutes == 45)
    }
}
