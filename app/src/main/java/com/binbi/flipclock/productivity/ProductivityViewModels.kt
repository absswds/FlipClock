package com.binbi.flipclock.productivity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class TimerUiState(
    val timer: TimerState = TimerState(durationMillis = 5 * 60_000L),
    val defaultMillis: Long = 5 * 60_000L,
    val editor: TimerEditState = TimerEditState(hours = 0, minutes = 5, seconds = 0),
    val showCompletionAlert: Boolean = false,
)

class TimerViewModel(
    private val repository: ProductivityRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Only this class writes the default, so reading it once is enough. Following every
            // change would undo an unsaved edit whenever another tool saves something.
            val duration = repository.settings.first().timerDefaultMillis
            _uiState.value = _uiState.value.let { current ->
                if (current.timer.isRunning) current else TimerUiState(
                    timer = TimerCalculator.reset(duration),
                    defaultMillis = duration,
                    editor = timerEditStateFromMillis(duration),
                )
            }
        }
        viewModelScope.launch { runTicker() }
    }

    fun setEditorMinutes(minutes: Int) {
        _uiState.value = _uiState.value.copy(
            editor = timerEditStateFromMillis(minutes.coerceAtLeast(1) * 60_000L),
        )
    }

    fun adjustEditor(segment: TimerSegment, delta: Int) {
        _uiState.value = _uiState.value.let { current ->
            current.copy(editor = current.editor.adjust(segment, delta))
        }
    }

    fun startOrResume() {
        val now = clock.millis()
        _uiState.value = _uiState.value.let { current ->
            if (current.timer.remainingMillis == current.timer.durationMillis) {
                val duration = current.editor.toMillis().coerceAtLeast(1_000L)
                current.copy(
                    timer = TimerCalculator.start(duration, now),
                    defaultMillis = duration,
                    showCompletionAlert = false,
                )
            } else {
                current.copy(timer = TimerCalculator.resume(current.timer, now), showCompletionAlert = false)
            }
        }
        val duration = _uiState.value.defaultMillis
        viewModelScope.launch { repository.setTimerDefaultMillis(duration) }
    }

    fun restart() {
        _uiState.value = _uiState.value.let {
            it.copy(
                timer = TimerCalculator.start(it.timer.durationMillis, clock.millis()),
                showCompletionAlert = false,
            )
        }
    }

    fun pause() {
        _uiState.value = _uiState.value.let {
            val paused = TimerCalculator.pause(it.timer, clock.millis())
            it.copy(
                timer = paused,
                editor = timerEditStateFromMillis(paused.remainingMillis),
            )
        }
    }

    fun reset() {
        _uiState.value = _uiState.value.let {
            it.copy(
                timer = TimerCalculator.reset(it.defaultMillis),
                editor = timerEditStateFromMillis(it.defaultMillis),
                showCompletionAlert = false,
            )
        }
    }

    fun dismissAlert() {
        _uiState.value = _uiState.value.copy(showCompletionAlert = false)
    }

    private suspend fun runTicker() {
        while (true) {
            delay(250L)
            val current = _uiState.value
            if (current.timer.isRunning) {
                val ticked = TimerCalculator.tick(current.timer, clock.millis())
                _uiState.value = current.copy(
                    timer = ticked,
                    editor = if (ticked.isComplete) timerEditStateFromMillis(current.defaultMillis) else current.editor,
                    showCompletionAlert = ticked.isComplete || current.showCompletionAlert,
                )
            }
        }
    }
}

private fun timerEditStateFromMillis(millis: Long): TimerEditState {
    val totalSeconds = (millis.coerceAtLeast(0L) / 1_000L).toInt()
    val hours = (totalSeconds / 3_600).coerceIn(0, 99)
    val minutes = (totalSeconds % 3_600) / 60
    val seconds = totalSeconds % 60
    return TimerEditState(hours, minutes, seconds)
}

data class StopwatchUiState(
    val stopwatch: StopwatchState = StopwatchState(),
)

class StopwatchViewModel(
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(StopwatchUiState())
    val uiState: StateFlow<StopwatchUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { runTicker() }
    }

    fun startOrPause() {
        val now = clock.millis()
        _uiState.value = _uiState.value.let { current ->
            val next = if (current.stopwatch.isRunning) {
                StopwatchCalculator.pause(current.stopwatch, now)
            } else {
                StopwatchCalculator.start(current.stopwatch, now)
            }
            current.copy(stopwatch = next)
        }
    }

    fun lap() {
        _uiState.value = _uiState.value.let {
            it.copy(stopwatch = StopwatchCalculator.lap(it.stopwatch, clock.millis()))
        }
    }

    fun reset() {
        _uiState.value = StopwatchUiState(StopwatchCalculator.reset())
    }

    private suspend fun runTicker() {
        while (true) {
            delay(100L)
            val current = _uiState.value
            if (current.stopwatch.isRunning) {
                _uiState.value = current.copy(
                    stopwatch = StopwatchCalculator.tick(current.stopwatch, clock.millis()),
                )
            }
        }
    }
}

data class CountdownUiState(
    val targets: List<CountdownTarget> = emptyList(),
    val selectedTarget: CountdownTarget? = null,
    val remaining: CountdownRemaining = CountdownRemaining(0, 0, 0, 0, false),
    /** Days left for each target, by id. */
    val daysLeft: Map<String, Long> = emptyMap(),
    val titleDraft: String = "",
    val dateDraft: String = "",
)

class CountdownViewModel(
    private val repository: ProductivityRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {

    private var settings = ProductivitySettings()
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
            while (true) {
                delay(1_000L)
                rebuild()
            }
        }
    }

    fun setTitleDraft(value: String) {
        _uiState.value = _uiState.value.copy(titleDraft = value.take(30))
    }

    fun setDateDraft(value: String) {
        _uiState.value = _uiState.value.copy(dateDraft = value.take(10))
    }

    fun addDraftTarget() {
        val title = _uiState.value.titleDraft.ifBlank { "Custom Event" }
        val date = runCatching { LocalDate.parse(_uiState.value.dateDraft) }.getOrNull() ?: return
        val target = CountdownTarget(
            id = "custom_${UUID.randomUUID()}",
            title = title,
            date = date,
            isPreset = false,
        )
        viewModelScope.launch { repository.saveCountdownTarget(target) }
        _uiState.value = _uiState.value.copy(titleDraft = "", dateDraft = "")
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
        val now = LocalDateTime.now(clock)
        val presets = (CountdownPresets.forYear(now.year) + CountdownPresets.forYear(now.year + 1))
            .distinctBy { it.id }
        val dedupedPresets = presets
            .groupBy { it.id.substringBeforeLast("_") }
            .mapNotNull { (baseKey, list) ->
                if (settings.hiddenPresetKeys.contains(baseKey)) return@mapNotNull null
                list.firstOrNull { !it.date.isBefore(now.toLocalDate()) }
                    ?: list.maxByOrNull { it.date }
            }
            .sortedBy { it.date }
        val allTargets = (dedupedPresets + settings.countdownTargets)
            .distinctBy { it.id }
            .sortedBy { it.date }
        val selected = allTargets.firstOrNull { it.id == settings.selectedCountdownId }
            ?: allTargets.firstOrNull { !it.date.atStartOfDay().isBefore(now) }
            ?: allTargets.firstOrNull()
        val remaining = selected?.let { CountdownCalculator.remaining(now, it.date.atStartOfDay()) }
            ?: CountdownRemaining(0, 0, 0, 0, false)
        _uiState.value = _uiState.value.copy(
            targets = allTargets,
            selectedTarget = selected,
            remaining = remaining,
            daysLeft = allTargets.associate { it.id to CountdownCalculator.remaining(now, it.date.atStartOfDay()).days },
        )
    }
}

data class PomodoroUiState(
    val state: PomodoroState = PomodoroEngine.initial(PomodoroSettings()),
    val settings: PomodoroSettings = PomodoroSettings(),
) {
    /** Applies new durations, keeping the current phase and the finished sessions. */
    fun withSettings(next: PomodoroSettings): PomodoroUiState {
        if (state.timer.isRunning) return copy(settings = next)
        val timer = TimerState(durationMillis = PomodoroEngine.durationFor(state.mode, next))
        return PomodoroUiState(state.copy(timer = timer), next)
    }
}

class PomodoroViewModel(
    private val repository: ProductivityRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(PomodoroUiState())
    val uiState: StateFlow<PomodoroUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Read once, like TimerViewModel: other tools share this store, and their saves must
            // not clear a paused session.
            val saved = repository.settings.first().pomodoroSettings
            _uiState.value = _uiState.value.withSettings(saved)
        }
        viewModelScope.launch { runTicker() }
    }

    fun startOrPause() {
        val now = clock.millis()
        _uiState.value = _uiState.value.let { current ->
            val timer = if (current.state.timer.isRunning) {
                TimerCalculator.pause(current.state.timer, now)
            } else {
                TimerCalculator.resume(current.state.timer, now)
            }
            current.copy(state = current.state.copy(timer = timer, showCompletionAlert = false))
        }
    }

    fun skip() {
        _uiState.value = _uiState.value.let {
            // Skipping is not finishing, so no chime.
            it.copy(state = PomodoroEngine.completeCurrent(it.state, it.settings).copy(showCompletionAlert = false))
        }
    }

    fun reset() {
        _uiState.value = _uiState.value.let {
            it.copy(state = PomodoroEngine.reset(it.settings))
        }
    }

    fun dismissAlert() {
        _uiState.value = _uiState.value.let {
            it.copy(state = it.state.copy(showCompletionAlert = false))
        }
    }

    fun setFocusMinutes(minutes: Int) {
        val settings = _uiState.value.settings.copy(focusMinutes = minutes)
        _uiState.value = _uiState.value.withSettings(settings)
        viewModelScope.launch { repository.setPomodoroSettings(settings) }
    }

    private suspend fun runTicker() {
        while (true) {
            delay(250L)
            val current = _uiState.value
            if (current.state.timer.isRunning) {
                val ticked = TimerCalculator.tick(current.state.timer, clock.millis())
                val nextState = if (ticked.isComplete) {
                    PomodoroEngine.completeCurrent(current.state.copy(timer = ticked), current.settings)
                } else {
                    current.state.copy(timer = ticked)
                }
                _uiState.value = current.copy(state = nextState)
            }
        }
    }
}
