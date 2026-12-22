package com.binbi.flipclock.productivity

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MoreTime
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.binbi.flipclock.R
import com.binbi.flipclock.core.settings.AppLanguage
import com.binbi.flipclock.core.settings.labelFor
import com.binbi.flipclock.settings.open
import com.binbi.flipclock.timers.DoNotDisturb
import com.binbi.flipclock.ui.theme.ClockTheme

private const val MINUTE = 60_000L
private const val SESSIONS_PER_ROUND = 4

private val TimerLabels = listOf(1, 5, 10, 15, 20, 30, 45, 60).map { RulerLabel(it / 60f, "$it") }
private val StopwatchLabels = (0..60 step 10).map { RulerLabel(it / 60f, "$it") }
private val FocusLabels = listOf(5, 15, 25, 30, 45, 60).map { RulerLabel(it / 60f, "$it") }

private val ToolSize.stageHeight: Dp
    get() = when {
        // What the header and the ruler leave.
        isSideBySide -> maxOf(height - 160.dp, height * 0.36f)
        isShort -> height * 0.36f
        else -> height * 0.42f
    }

@Composable
fun TimerScreen(
    viewModel: TimerViewModel,
    theme: ClockTheme,
    language: AppLanguage,
    /** Called when something starts that may finish while the app is out of sight. */
    onStarted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val timer = state.timer
    // A paused timer is not an idle one.
    val isEditing = !timer.isRunning && !timer.isComplete && timer.remainingMillis == timer.durationMillis

    ToolSurface(modifier) { size ->
        val editorMillis = state.editor.toMillis()

        ToolBody(
            size = size,
            header = {
                ToolHeader(size, if (timer.isComplete) HeaderText(labelFor(language, "time_up"), isAlert = true) else null)
            },
            stage = {
                FlipStage(
                    text = formatDuration(if (isEditing) editorMillis else timer.remainingMillis, showHours = true),
                    theme = theme,
                    stageHeight = size.stageHeight,
                    modifier = if (timer.isComplete) Modifier.pulsing() else Modifier,
                    cardModifier = { index ->
                        if (isEditing) Modifier.adjustable(TimerSegment.entries[index], viewModel::adjustEditor) else Modifier
                    },
                ) {
                    if (isEditing) {
                        TickRuler(
                            value = editorMillis / (60f * MINUTE),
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
                        RemainingRuler(timer, formatDuration(timer.durationMillis, timer.durationMillis >= 60 * MINUTE))
                    }
                }
            },
            controls = {
                Controls(
                    icon = when {
                        timer.isComplete -> Icons.Rounded.Replay
                        timer.isRunning -> Icons.Rounded.Pause
                        else -> Icons.Rounded.PlayArrow
                    },
                    label = labelFor(
                        language,
                        if (isEditing) "start" else if (timer.isComplete) "restart" else if (timer.isRunning) "pause" else "resume",
                    ),
                    isRunning = timer.isRunning,
                    size = size,
                    onClick = {
                        when {
                            timer.isRunning -> viewModel.pause()
                            isEditing -> viewModel.start()
                            timer.isComplete -> viewModel.restart()
                            else -> viewModel.resume()
                        }
                        if (!timer.isRunning) onStarted()
                    },
                    enabled = !isEditing || editorMillis > 0,
                    left = if (isEditing) {
                        null
                    } else {
                        // Next to "restart", the same arrow would be a riddle.
                        val icon = if (timer.isComplete) Icons.Rounded.Close else Icons.Rounded.Replay
                        SideAction(icon, labelFor(language, "reset"), onClick = viewModel::reset)
                    },
                    right = if (isEditing) null else SideAction(Icons.Rounded.MoreTime, labelFor(language, "add_minute"), onClick = viewModel::addMinute),
                )
            },
        )
    }
}

@Composable
fun StopwatchScreen(
    viewModel: StopwatchViewModel,
    theme: ClockTheme,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val stopwatch by viewModel.uiState.collectAsStateWithLifecycle()
    val elapsed = stopwatch.elapsedMillis
    val laps = stopwatch.lapsMillis

    ToolSurface(modifier) { size ->
        val body = @Composable {
            ToolBody(
                size = size,
                stage = {
                    FlipStage(formatLap(elapsed), theme, size.stageHeight) {
                        // The hand sweeps once a minute; laps taken during this minute leave a notch.
                        TickRuler(
                            value = (elapsed % MINUTE) / MINUTE.toFloat(),
                            labels = StopwatchLabels,
                            notches = laps.filter { it / MINUTE == elapsed / MINUTE }.map { (it % MINUTE) / MINUTE.toFloat() },
                        )
                    }
                },
                controls = {
                    Controls(
                        icon = if (stopwatch.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        label = labelFor(language, if (stopwatch.isRunning) "pause" else if (elapsed > 0) "resume" else "start"),
                        isRunning = stopwatch.isRunning,
                        size = size,
                        onClick = viewModel::startOrPause,
                        left = if (elapsed == 0L) null else SideAction(Icons.Rounded.Replay, labelFor(language, "reset"), onClick = viewModel::reset),
                        right = if (!stopwatch.isRunning) null else SideAction(Icons.Rounded.Flag, labelFor(language, "lap"), onClick = viewModel::lap),
                    )
                },
                end = {
                    if (laps.isNotEmpty()) {
                        val width = (size.width * 0.28f).coerceIn(160.dp, 240.dp)
                        LapList(laps, language, Modifier.width(width).height(size.height * 0.7f), showSplit = width >= 200.dp)
                    }
                },
            )
        }

        if (size.isSideBySide) {
            body()
        } else {
            Column(
                modifier = Modifier.animateContentSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (size.isShort) 8.dp else 32.dp),
            ) {
                body()
                if (laps.isNotEmpty()) {
                    LapList(laps, language, Modifier.widthIn(max = 400.dp).fillMaxWidth().height(152.dp))
                }
            }
        }
    }
}

/** Lap number, split and total, newest first like [StopwatchState.lapsMillis]. */
@Composable
private fun LapList(laps: List<Long>, language: AppLanguage, modifier: Modifier, showSplit: Boolean = true) {
    val style = MaterialTheme.typography.bodyLarge.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontFeatureSettings = "tnum",
    )
    val listState = rememberLazyListState()
    LaunchedEffect(laps.size) { listState.animateScrollToItem(0) }

    LazyColumn(modifier, state = listState) {
        itemsIndexed(laps, key = { index, _ -> laps.size - index }) { index, lap ->
            Column(Modifier.animateItem()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 9.dp)) {
                    Text("${labelFor(language, "lap")} ${laps.size - index}", Modifier.weight(1f).alignByBaseline(), style = style)
                    if (showSplit) {
                        Text("+${formatLap(lap - (laps.getOrNull(index + 1) ?: 0L))}", Modifier.alignByBaseline(), style = style)
                    }
                    Text(
                        formatLap(lap),
                        Modifier.weight(1f).alignByBaseline(),
                        style = style.copy(color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.End),
                    )
                }
                if (index < laps.lastIndex) HorizontalDivider()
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
    onStarted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val timer = state.timer
    val isFocus = state.mode == PomodoroMode.FOCUS
    val isPaused = !timer.isRunning && timer.remainingMillis < timer.durationMillis
    val isEditing = isFocus && !timer.isRunning && !isPaused
    val minutes = (timer.durationMillis / MINUTE).toInt()

    ToolSurface(modifier) { size ->
        ToolBody(
            size = size,
            header = {
                ToolHeader(
                    size,
                    if (state.showCompletionAlert) {
                        // The mode has already moved on: now in focus means a break just ended.
                        HeaderText(labelFor(language, if (isFocus) "break_done" else "focus_done"), isAlert = true, onClick = viewModel::dismissAlert)
                    } else {
                        when (state.mode) {
                            // The name of the page says it already.
                            PomodoroMode.FOCUS -> null
                            PomodoroMode.SHORT_BREAK -> HeaderText(labelFor(language, "short_break"))
                            PomodoroMode.LONG_BREAK -> HeaderText(labelFor(language, "long_break"))
                        }
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        SessionMarks(state, "${state.completedFocusSessions} ${labelFor(language, "focus")}")
                        // On a phone's side there is no room below the buttons, nor for a third line here.
                        if (size.isShort && isFocus && !state.showCompletionAlert) DoNotDisturbChip(viewModel, language)
                    }
                }
            },
            stage = {
                FlipStage(formatDuration(timer.remainingMillis, showHours = false), theme, size.stageHeight) {
                    if (isEditing) {
                        TickRuler(
                            value = minutes / 60f,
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
                        RemainingRuler(timer, "$minutes")
                    }
                }
            },
            controls = {
                Controls(
                    icon = if (timer.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    label = labelFor(language, if (timer.isRunning) "pause" else if (isPaused) "resume" else "start"),
                    isRunning = timer.isRunning,
                    size = size,
                    onClick = {
                        viewModel.startOrPause()
                        if (!timer.isRunning) onStarted()
                    },
                    left = SideAction(Icons.Rounded.Replay, labelFor(language, "reset"), onClick = viewModel::reset),
                    right = SideAction(Icons.Rounded.SkipNext, labelFor(language, "skip"), onClick = viewModel::skip),
                )
            },
        )

        if (!size.isShort) DoNotDisturbChip(viewModel, language)
    }
}

/** Whether the phone goes quiet during focus. */
@Composable
private fun DoNotDisturbChip(viewModel: PomodoroViewModel, language: AppLanguage) {
    if (!DoNotDisturb.isSupported) return
    val isOn by viewModel.isDoNotDisturbOn.collectAsStateWithLifecycle()
    var isAsking by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    FilterChip(
        selected = isOn,
        onClick = { if (isOn || viewModel.canUseDoNotDisturb) viewModel.setDoNotDisturb(!isOn) else isAsking = true },
        label = { Text(labelFor(language, "dnd")) },
        leadingIcon = {
            Icon(
                if (isOn) Icons.Rounded.DoNotDisturbOn else Icons.Outlined.DoNotDisturbOn,
                contentDescription = null,
                modifier = Modifier.size(FilterChipDefaults.IconSize),
            )
        },
        shape = CircleShape,
    )

    if (isAsking) {
        AlertDialog(
            onDismissRequest = { isAsking = false },
            icon = { Icon(Icons.Outlined.DoNotDisturbOn, contentDescription = null) },
            title = { Text(labelFor(language, "dnd_title")) },
            text = { Text(labelFor(language, "dnd_access").format(stringResource(R.string.app_name))) },
            confirmButton = {
                TextButton(onClick = {
                    isAsking = false
                    // Takes effect as soon as the user comes back with the access.
                    viewModel.setDoNotDisturb(true)
                    context.open(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                }) { Text(labelFor(language, "settings")) }
            },
            dismissButton = {
                TextButton(onClick = { isAsking = false }) { Text(labelFor(language, "cancel")) }
            },
        )
    }
}

/** Focus sessions until the long break; the current one is wider. */
@Composable
private fun SessionMarks(state: PomodoroState, description: String) {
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
            val isCurrent = isFocus && index == done
            val color by animateColorAsState(
                when {
                    index < done -> MaterialTheme.colorScheme.tertiary
                    isCurrent -> MaterialTheme.colorScheme.onSurfaceVariant
                    else -> MaterialTheme.colorScheme.outlineVariant
                },
                label = "session",
            )
            Box(
                Modifier
                    .animateContentSize()
                    .size(width = if (isCurrent) 32.dp else 16.dp, height = 6.dp)
                    .background(color, CircleShape),
            )
        }
    }
}

private data class HeaderText(val text: String, val isAlert: Boolean = false, val onClick: (() -> Unit)? = null)

/** Keeps its height when empty, so the cards don't jump when a message appears. */
@Composable
private fun ToolHeader(size: ToolSize, header: HeaderText?, below: @Composable () -> Unit = {}) {
    Column(
        modifier = Modifier.heightIn(min = if (size.isShort) 32.dp else 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (size.isShort) 6.dp else 14.dp, Alignment.Bottom),
    ) {
        AnimatedContent(
            targetState = header,
            // The message, not the lambda, decides whether anything changed.
            contentKey = { it?.text },
            transitionSpec = {
                (fadeIn(tween(220, delayMillis = 60)) + slideInVertically { it / 2 }) togetherWith
                    (fadeOut(tween(90)) + slideOutVertically { -it / 2 })
            },
            contentAlignment = Alignment.Center,
            label = "header",
        ) { shown ->
            if (shown != null) {
                Text(
                    shown.text,
                    modifier = Modifier
                        .then(if (shown.isAlert) Modifier.semantics { liveRegion = LiveRegionMode.Assertive } else Modifier)
                        .then(if (shown.onClick != null) Modifier.clickable(onClick = shown.onClick) else Modifier),
                    color = if (shown.isAlert) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
            }
        }
        below()
    }
}

@Composable
private fun RemainingRuler(timer: TimerState, total: String) {
    TickRuler(
        value = timer.remainingMillis / timer.durationMillis.toFloat(),
        labels = listOf(RulerLabel(0f, "0"), RulerLabel(1f, total)),
    )
}

/** Draws attention to a finished timer. */
@Composable
private fun Modifier.pulsing(): Modifier {
    val scale by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Top half +1, bottom half -1; swiping up or down works too. */
private fun Modifier.adjustable(segment: TimerSegment, onAdjust: (TimerSegment, Int) -> Unit): Modifier =
    pointerInput(segment) {
        detectTapGestures { offset -> onAdjust(segment, if (offset.y < size.height / 2f) 1 else -1) }
    }.pointerInput(segment) {
        // Every step of the way counts, like turning a wheel.
        val step = 28.dp.toPx()
        var total = 0f
        detectVerticalDragGestures(onDragStart = { total = 0f }) { change, amount ->
            change.consume()
            total += amount
            while (total <= -step) {
                total += step
                onAdjust(segment, 1)
            }
            while (total >= step) {
                total -= step
                onAdjust(segment, -1)
            }
        }
    }
