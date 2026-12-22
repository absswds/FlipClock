package com.binbi.flipclock.productivity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.binbi.flipclock.timers.DoNotDisturb
import com.binbi.flipclock.timers.TimerCenter
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.UUID

data class TimerUiState(val timer: TimerState, val editor: TimerEditState)

class TimerViewModel(
    private val center: TimerCenter,
    private val repository: ProductivityRepository,
) : ViewModel() {

    private val editor = MutableStateFlow(timerEditStateFromMillis(center.state.value.timerDefaultMillis))

    val uiState: StateFlow<TimerUiState> = combine(center.state, editor) { timers, editor ->
        TimerUiState(timers.timer, editor)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, TimerUiState(center.state.value.timer, editor.value))

    init {
        if (!center.hasSavedTimers) {
            viewModelScope.launch { center.setTimerDefault(repository.settings.first().timerDefaultMillis) }
        }
        viewModelScope.launch {
            // Another app may have started a timer of its own length.
            center.state.map { it.timerDefaultMillis }.distinctUntilChanged().collect {
                editor.value = timerEditStateFromMillis(it)
            }
        }
    }

    fun setEditorMinutes(minutes: Int) {
        editor.value = timerEditStateFromMillis(minutes.coerceAtLeast(1) * 60_000L)
    }

    fun adjustEditor(segment: TimerSegment, delta: Int) {
        editor.value = editor.value.adjust(segment, delta)
    }

    fun start() = center.startTimer(editor.value.toMillis().coerceAtLeast(1_000L))
    fun pause() = center.pauseTimer()
    fun resume() = center.resumeTimer()
    fun restart() = center.restartTimer()
    fun addMinute() = center.addTimerMinute()
    fun reset() = center.resetTimer()
}

private fun timerEditStateFromMillis(millis: Long): TimerEditState {
    val totalSeconds = (millis.coerceAtLeast(0L) / 1_000L).toInt()
    val hours = (totalSeconds / 3_600).coerceIn(0, 99)
    val minutes = (totalSeconds % 3_600) / 60
    val seconds = totalSeconds % 60
    return TimerEditState(hours, minutes, seconds)
}

class StopwatchViewModel(private val center: TimerCenter) : ViewModel() {

    val uiState: StateFlow<StopwatchState> = center.state.map { it.stopwatch }
        .stateIn(viewModelScope, SharingStarted.Eagerly, center.state.value.stopwatch)

    fun startOrPause() = center.toggleStopwatch()
    fun lap() = center.lapStopwatch()
    fun reset() = center.resetStopwatch()
}

data class CountdownUiState(
    val targets: List<CountdownTarget> = emptyList(),
    val selectedTarget: CountdownTarget? = null,
    val remaining: CountdownRemaining = CountdownRemaining(0, 0, 0, 0, false),
    /** Days left for each target, by id. */
    val daysLeft: Map<String, Long> = emptyMap(),
    /** False until the saved targets are read, so "no target" doesn't flash up at the start. */
    val isLoaded: Boolean = false,
)

class CountdownViewModel(
    private val repository: ProductivityRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {

    private var settings: ProductivitySettings? = null
    private val _uiState = MutableStateFlow(CountdownUiState())
    val uiState: StateFlow<CountdownUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.settings.collect {
                settings = it
                rebuild()
            }
        }
        viewModelScope.launch {
            // Counts only while the page is on the screen.
            _uiState.subscriptionCount.map { it > 0 }.distinctUntilChanged().collectLatest { isWatched ->
                while (isWatched) {
                    rebuild()
                    delay(1_000L - clock.millis() % 1_000L)
                }
            }
        }
    }

    fun addTarget(title: String, date: LocalDate) {
        val target = CountdownTarget(
            id = "custom_${UUID.randomUUID()}",
            title = title.trim().take(30),
            date = date,
            isPreset = false,
        )
        viewModelScope.launch { repository.saveCountdownTarget(target) }
    }

    fun selectTarget(id: String) {
        viewModelScope.launch { repository.selectCountdownTarget(id) }
    }

    fun deleteTarget(id: String) {
        viewModelScope.launch {
            repository.deleteCountdownTarget(id)
            val baseKey = id.substringBeforeLast("_")
            if (baseKey.isNotEmpty() && baseKey != "custom") {
                repository.hidePreset(baseKey)
            }
        }
    }

    fun restorePresets() {
        viewModelScope.launch { repository.restorePresets() }
    }

    private fun rebuild() {
        // The device may have moved to another time zone since the start.
        val now = LocalDateTime.ofInstant(clock.instant(), ZoneId.systemDefault())
        val (targets, selected) = CountdownSelection.of(settings ?: return, now)
        _uiState.value = CountdownUiState(
            targets = targets,
            selectedTarget = selected,
            remaining = selected?.let { CountdownCalculator.remaining(now, it.date.atStartOfDay()) }
                ?: CountdownRemaining(0, 0, 0, 0, false),
            daysLeft = targets.associate { it.id to CountdownCalculator.remaining(now, it.date.atStartOfDay()).days },
            isLoaded = true,
        )
    }
}

class PomodoroViewModel(
    private val center: TimerCenter,
    private val repository: ProductivityRepository,
    private val doNotDisturb: DoNotDisturb,
) : ViewModel() {

    val uiState: StateFlow<PomodoroState> = center.state.map { it.pomodoro }
        .stateIn(viewModelScope, SharingStarted.Eagerly, center.state.value.pomodoro)

    init {
        if (!center.hasSavedTimers) {
            viewModelScope.launch { center.setPomodoroSettings(repository.settings.first().pomodoroSettings) }
        }
    }

    val isDoNotDisturbOn: StateFlow<Boolean> = doNotDisturb.isOn
    val canUseDoNotDisturb: Boolean get() = doNotDisturb.hasAccess
    fun setDoNotDisturb(wanted: Boolean) = doNotDisturb.setWanted(wanted, center.state.value)

    fun startOrPause() = center.togglePomodoro()
    fun skip() = center.skipPomodoro()
    fun reset() = center.resetPomodoro()
    fun dismissAlert() = center.dismissPomodoroAlert()
    fun setFocusMinutes(minutes: Int) =
        center.setPomodoroSettings(center.state.value.pomodoroSettings.copy(focusMinutes = minutes))
}
