package com.binbi.flipclock.productivity

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.binbi.flipclock.core.settings.AppLanguage
import com.binbi.flipclock.core.settings.labelFor
import com.binbi.flipclock.ui.theme.ClockTheme

private const val MINUTE = 60_000L
private const val SESSIONS_PER_ROUND = 4

private val TimerLabels = listOf(1, 5, 10, 15, 20, 30, 45, 60).map { RulerLabel(it / 60f, "$it") }
private val StopwatchLabels = (0..60 step 10).map { RulerLabel(it / 60f, "$it") }
private val FocusLabels = listOf(5, 15, 25, 30, 45, 60).map { RulerLabel(it / 60f, "$it") }

/** On a phone's side, header, cards, ruler and buttons only just fit above the mode bar. */
private val ToolSize.stageHeight: Dp get() = height * if (isShort) 0.28f else 0.36f

@Composable
fun TimerScreen(
    viewModel: TimerViewModel,
    theme: ClockTheme,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val timer = state.timer
    // A paused timer is not an idle one.
    val isEditing = !timer.isRunning && !timer.isComplete && timer.remainingMillis == timer.durationMillis

    // Dismissed once played, so coming back to this screen doesn't play it again.
    Chime(state.showCompletionAlert, onPlayed = viewModel::dismissAlert)

    ToolSurface(theme, modifier) { size, colors ->
        ToolHeader(size) {
            if (timer.isComplete) HeaderText(labelFor(language, "time_up"), colors.mark)
        }

        val editorMillis = state.editor.toMillis()
        FlipStage(
            text = formatDuration(if (isEditing) editorMillis else timer.remainingMillis, showHours = true),
            theme = theme,
            stageHeight = size.stageHeight,
            cardModifier = { index ->
                if (isEditing) Modifier.adjustable(TimerSegment.entries[index], viewModel::adjustEditor) else Modifier
            },
        ) {
            if (isEditing) {
                TickRuler(
                    value = editorMillis / (60f * MINUTE),
                    colors = colors,
                    labels = TimerLabels,
                    input = RulerInput(
                        label = labelFor(language, "timer"),
                        value = (editorMillis / MINUTE).toInt(),
                        step = 1,
                        min = 1,
                        onChange = viewModel::setEditorMinutes,
                    ),
                )
            } else {
                RemainingRuler(timer, colors, formatDuration(timer.durationMillis, timer.durationMillis >= 60 * MINUTE))
            }
        }

        val reset = SideAction(labelFor(language, "reset"), onClick = viewModel::reset)
        when {
            isEditing -> Controls(
                Icons.Filled.PlayArrow, labelFor(language, "start"), colors, size,
                onClick = viewModel::startOrResume,
                enabled = editorMillis > 0,
            )
            timer.isComplete -> Controls(
                Icons.Filled.Refresh, labelFor(language, "restart"), colors, size,
                onClick = viewModel::restart,
                right = reset,
            )
            timer.isRunning -> Controls(
                Icons.Filled.Pause, labelFor(language, "pause"), colors, size,
                onClick = viewModel::pause,
                right = reset,
            )
            else -> Controls(
                Icons.Filled.PlayArrow, labelFor(language, "resume"), colors, size,
                onClick = viewModel::startOrResume,
                right = reset,
            )
        }
    }
}

@Composable
fun StopwatchScreen(
    viewModel: StopwatchViewModel,
    theme: ClockTheme,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val stopwatch = state.stopwatch
    val elapsed = stopwatch.elapsedMillis
    val laps = stopwatch.lapsMillis

    ToolSurface(theme, modifier) { size, colors ->
        val main = @Composable {
            FlipStage(formatLap(elapsed), theme, size.stageHeight) {
                // The hand sweeps once a minute; laps taken during this minute leave a notch.
                TickRuler(
                    value = (elapsed % MINUTE) / MINUTE.toFloat(),
                    colors = colors,
                    labels = StopwatchLabels,
                    notches = laps.filter { it / MINUTE == elapsed / MINUTE }.map { (it % MINUTE) / MINUTE.toFloat() },
                )
            }
            Controls(
                icon = if (stopwatch.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                label = labelFor(language, if (stopwatch.isRunning) "pause" else if (elapsed > 0) "resume" else "start"),
                colors = colors,
                size = size,
                onClick = viewModel::startOrPause,
                left = SideAction(labelFor(language, "lap"), stopwatch.isRunning, viewModel::lap),
                right = SideAction(labelFor(language, "reset"), elapsed > 0, viewModel::reset),
            )
        }

        if (laps.isEmpty()) {
            main()
        } else if (size.isShort && size.isWide) {
            // No room below on a phone's side.
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) { main() }
                LapList(laps, language, colors, Modifier.width(240.dp).height(size.height * 0.6f))
            }
        } else {
            main()
            LapList(laps, language, colors, Modifier.widthIn(max = 400.dp).fillMaxWidth().height(152.dp))
        }
    }
}

/** Lap number, split and total, newest first like [StopwatchState.lapsMillis]. */
@Composable
private fun LapList(laps: List<Long>, language: AppLanguage, colors: ToolColors, modifier: Modifier) {
    val style = TextStyle(color = colors.textSoft, fontSize = 15.sp, fontFeatureSettings = "tnum")
    LazyColumn(modifier) {
        itemsIndexed(laps) { index, lap ->
            if (index > 0) HorizontalDivider(color = colors.line)
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 9.dp)) {
                Text("${labelFor(language, "lap")} ${laps.size - index}", Modifier.weight(1f).alignByBaseline(), style = style)
                Text("+${formatLap(lap - (laps.getOrNull(index + 1) ?: 0L))}", Modifier.alignByBaseline(), style = style)
                Text(
                    formatLap(lap),
                    Modifier.weight(1f).alignByBaseline(),
                    style = style.copy(color = colors.text, textAlign = TextAlign.End),
                )
            }
        }
    }
}

private fun formatLap(millis: Long): String = formatDuration(millis, showHours = millis >= 60 * MINUTE)

@Composable
fun PomodoroScreen(
    viewModel: PomodoroViewModel,
    theme: ClockTheme,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val ui by viewModel.uiState.collectAsState()
    val state = ui.state
    val timer = state.timer
    val isFocus = state.mode == PomodoroMode.FOCUS
    val isPaused = !timer.isRunning && timer.remainingMillis < timer.durationMillis
    val isEditing = isFocus && !timer.isRunning && !isPaused
    val minutes = (timer.durationMillis / MINUTE).toInt()

    Chime(state.showCompletionAlert)

    ToolSurface(theme, modifier) { size, colors ->
        ToolHeader(size) {
            if (state.showCompletionAlert) {
                // The mode has already moved on: now in focus means a break just ended.
                HeaderText(
                    labelFor(language, if (isFocus) "break_done" else "focus_done"),
                    colors.mark,
                    Modifier.clickable(onClick = viewModel::dismissAlert),
                )
            } else {
                HeaderText(
                    labelFor(
                        language,
                        when (state.mode) {
                            PomodoroMode.FOCUS -> "focus"
                            PomodoroMode.SHORT_BREAK -> "short_break"
                            PomodoroMode.LONG_BREAK -> "long_break"
                        },
                    ),
                    colors.text,
                )
            }
            SessionMarks(state, "${state.completedFocusSessions} ${labelFor(language, "focus")}", colors)
        }

        FlipStage(formatDuration(timer.remainingMillis, showHours = false), theme, size.stageHeight) {
            if (isEditing) {
                TickRuler(
                    value = minutes / 60f,
                    colors = colors,
                    labels = FocusLabels,
                    input = RulerInput(
                        label = labelFor(language, "focus"),
                        value = minutes,
                        step = 5,
                        min = 5,
                        onChange = viewModel::setFocusMinutes,
                    ),
                )
            } else {
                RemainingRuler(timer, colors, "$minutes")
            }
        }

        Controls(
            icon = if (timer.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            label = labelFor(language, if (timer.isRunning) "pause" else if (isPaused) "resume" else "start"),
            colors = colors,
            size = size,
            onClick = viewModel::startOrPause,
            left = SideAction(labelFor(language, "reset"), onClick = viewModel::reset),
            right = SideAction(labelFor(language, "skip"), onClick = viewModel::skip),
        )
    }
}

/** Focus sessions until the long break. */
@Composable
private fun SessionMarks(state: PomodoroState, description: String, colors: ToolColors) {
    val isFocus = state.mode == PomodoroMode.FOCUS
    // A long break fills the round; the marks start over with the next focus session.
    val done = if (state.mode == PomodoroMode.LONG_BREAK) {
        SESSIONS_PER_ROUND
    } else {
        state.completedFocusSessions % SESSIONS_PER_ROUND
    }
    Row(
        modifier = Modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(SESSIONS_PER_ROUND) { index ->
            val color = when {
                index < done -> colors.mark
                isFocus && index == done -> colors.textSoft
                else -> colors.line
            }
            Box(Modifier.size(width = 28.dp, height = 4.dp).background(color, CircleShape))
        }
    }
}

/** Keeps its height when empty, so the cards don't jump when a message appears. */
@Composable
private fun ToolHeader(size: ToolSize, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.heightIn(min = if (size.isShort) 28.dp else 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (size.isShort) 6.dp else 14.dp, Alignment.Bottom),
    ) { content() }
}

@Composable
private fun HeaderText(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        color = color,
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun RemainingRuler(timer: TimerState, colors: ToolColors, total: String) {
    TickRuler(
        value = timer.remainingMillis / timer.durationMillis.toFloat(),
        colors = colors,
        labels = listOf(RulerLabel(0f, "0"), RulerLabel(1f, total)),
    )
}

@Composable
private fun Chime(visible: Boolean, onPlayed: () -> Unit = {}) {
    val chimePlayer = LocalChimePlayer.current
    LaunchedEffect(visible) {
        if (visible) {
            chimePlayer.play()
            onPlayed()
        }
    }
}

/** Top half +1, bottom half -1; swiping up or down works too. */
private fun Modifier.adjustable(segment: TimerSegment, onAdjust: (TimerSegment, Int) -> Unit): Modifier =
    pointerInput(segment) {
        detectTapGestures { offset -> onAdjust(segment, if (offset.y < size.height / 2f) 1 else -1) }
    }.pointerInput(segment) {
        val threshold = 24.dp.toPx()
        var total = 0f
        detectVerticalDragGestures(
            onDragStart = { total = 0f },
            onDragEnd = {
                if (total <= -threshold) onAdjust(segment, 1) else if (total >= threshold) onAdjust(segment, -1)
            },
        ) { change, amount ->
            change.consume()
            total += amount
        }
    }
