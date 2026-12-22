package com.binbi.flipclock.timers

import com.binbi.flipclock.productivity.PomodoroEngine
import com.binbi.flipclock.productivity.PomodoroSettings
import com.binbi.flipclock.productivity.PomodoroState
import com.binbi.flipclock.productivity.StopwatchCalculator
import com.binbi.flipclock.productivity.StopwatchState
import com.binbi.flipclock.productivity.TimerCalculator
import com.binbi.flipclock.productivity.TimerState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.Clock

enum class TimerKind { TIMER, FOCUS }

/** Everything that has to survive the process being killed. */
data class SavedTimers(
    val timer: TimerState = TimerState(durationMillis = 5 * 60_000L),
    /** What reset goes back to; the running timer may have been extended. */
    val timerDefaultMillis: Long = 5 * 60_000L,
    val pomodoro: PomodoroState = PomodoroState(),
    val pomodoroSettings: PomodoroSettings = PomodoroSettings(),
    val stopwatch: StopwatchState = StopwatchState(),
)

interface TimerStorage {
    /** null when nothing was ever saved. */
    fun load(): SavedTimers?
    fun save(timers: SavedTimers)
}

/** The outside world: alarms, notifications and sound. */
interface TimerEffects {
    /** Something was started, stopped or changed; not called for the passing of time. */
    fun onChanged(timers: SavedTimers)
    fun onFinished(kind: TimerKind, timers: SavedTimers)
}

/**
 * The one owner of the timer, the focus session and the stopwatch. The screens, the notification
 * buttons, the quick settings tile and the alarm all act on this, so they never disagree.
 *
 * Times are stored as "this much was left at that moment", so nothing has to run in the
 * background: an alarm calls [tick] when a timer is due. Call it from the main thread only.
 */
class TimerCenter(
    private val storage: TimerStorage,
    private val effects: TimerEffects,
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    private val loaded = storage.load()

    /** False on the first run, when the defaults still have to come from the user's settings. */
    val hasSavedTimers: Boolean = loaded != null

    private val _state = MutableStateFlow(loaded ?: SavedTimers())
    val state: StateFlow<SavedTimers> = _state.asStateFlow()

    /** Brings everything up to date, and finishes what is due. */
    fun tick() {
        val now = clock.millis()
        val before = _state.value
        var next = before
        val finished = mutableListOf<TimerKind>()

        if (before.timer.isRunning) {
            next = next.copy(timer = TimerCalculator.tick(before.timer, now))
            if (next.timer.isComplete) finished += TimerKind.TIMER
        }
        if (before.pomodoro.timer.isRunning) {
            val ticked = before.pomodoro.copy(timer = TimerCalculator.tick(before.pomodoro.timer, now))
            next = if (ticked.timer.isComplete) {
                finished += TimerKind.FOCUS
                next.copy(pomodoro = PomodoroEngine.completeCurrent(ticked, before.pomodoroSettings))
            } else {
                next.copy(pomodoro = ticked)
            }
        }
        if (before.stopwatch.isRunning) {
            next = next.copy(stopwatch = StopwatchCalculator.tick(before.stopwatch, now))
        }

        if (finished.isEmpty()) {
            _state.value = next
        } else {
            commit(next)
            finished.forEach { effects.onFinished(it, next) }
        }
    }

    /** Keeps the time moving while someone is looking. */
    suspend fun run() {
        state.map { it.timer.isRunning || it.pomodoro.timer.isRunning || it.stopwatch.isRunning }
            .distinctUntilChanged()
            .collectLatest { isRunning ->
                while (isRunning) {
                    tick()
                    delay(100)
                }
            }
    }

    // Timer

    fun setTimerDefault(millis: Long) = update {
        if (it.timer.isRunning) it else it.copy(timer = TimerCalculator.reset(millis), timerDefaultMillis = millis)
    }

    fun startTimer(durationMillis: Long) = update {
        it.copy(timer = TimerCalculator.start(durationMillis, clock.millis()), timerDefaultMillis = durationMillis)
    }

    fun restartTimer() = startTimer(_state.value.timerDefaultMillis)

    fun pauseTimer() = update { it.copy(timer = TimerCalculator.pause(it.timer, clock.millis())) }

    fun resumeTimer() = update { it.copy(timer = TimerCalculator.resume(it.timer, clock.millis())) }

    fun resetTimer() = update { it.copy(timer = TimerCalculator.reset(it.timerDefaultMillis)) }

    /** Also brings a finished timer back for one more minute. */
    fun addTimerMinute() = update {
        val timer = it.timer
        it.copy(
            timer = if (timer.isComplete) {
                TimerCalculator.start(MINUTE, clock.millis())
            } else {
                timer.copy(
                    durationMillis = timer.durationMillis + MINUTE,
                    remainingMillis = timer.remainingMillis + MINUTE,
                )
            },
        )
    }

    /** What a single button for the timer does. */
    fun toggleTimer() {
        val timer = _state.value.timer
        when {
            timer.isRunning -> pauseTimer()
            timer.isComplete -> restartTimer()
            else -> resumeTimer()
        }
    }

    // Focus

    fun togglePomodoro() {
        val wasRunning = _state.value.pomodoro.timer.isRunning
        update {
            val timer = it.pomodoro.timer
            when {
                timer.isRunning -> it.withPomodoroTimer(TimerCalculator.pause(timer, clock.millis()))
                // It ended just before the tap on pause; that must not start the next phase.
                wasRunning -> it
                else -> it.withPomodoroTimer(TimerCalculator.resume(timer, clock.millis()))
            }
        }
    }

    /** Skipping is not finishing, so it says nothing. */
    fun skipPomodoro() = update {
        it.copy(pomodoro = PomodoroEngine.completeCurrent(it.pomodoro, it.pomodoroSettings).copy(showCompletionAlert = false))
    }

    fun resetPomodoro() = update { it.copy(pomodoro = PomodoroEngine.reset(it.pomodoroSettings)) }

    fun dismissPomodoroAlert() = update { it.copy(pomodoro = it.pomodoro.copy(showCompletionAlert = false)) }

    /** Keeps the current phase and the finished sessions. */
    fun setPomodoroSettings(settings: PomodoroSettings) = update {
        val pomodoro = if (it.pomodoro.timer.isRunning) {
            it.pomodoro
        } else {
            it.pomodoro.copy(timer = TimerState(PomodoroEngine.durationFor(it.pomodoro.mode, settings)))
        }
        it.copy(pomodoro = pomodoro, pomodoroSettings = settings)
    }

    // Stopwatch

    fun toggleStopwatch() = update {
        it.copy(
            stopwatch = if (it.stopwatch.isRunning) {
                StopwatchCalculator.pause(it.stopwatch, clock.millis())
            } else {
                StopwatchCalculator.start(it.stopwatch, clock.millis())
            },
        )
    }

    fun lapStopwatch() = update {
        if (it.stopwatch.isRunning) it.copy(stopwatch = StopwatchCalculator.lap(it.stopwatch, clock.millis())) else it
    }

    fun resetStopwatch() = update { it.copy(stopwatch = StopwatchCalculator.reset()) }

    private fun SavedTimers.withPomodoroTimer(timer: TimerState) =
        copy(pomodoro = pomodoro.copy(timer = timer, showCompletionAlert = false))

    private fun update(change: (SavedTimers) -> SavedTimers) {
        // What was due before this has to be announced first.
        tick()
        commit(change(_state.value))
    }

    private fun commit(next: SavedTimers) {
        _state.value = next
        storage.save(next)
        effects.onChanged(next)
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}

/** The moment a running timer is due, in wall-clock time. */
val TimerState.dueAtMillis: Long?
    get() = startedAtMillis?.takeIf { isRunning }?.let { it + remainingMillis }
